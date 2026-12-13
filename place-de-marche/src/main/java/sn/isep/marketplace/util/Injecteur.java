package sn.isep.marketplace.util;

import java.io.FileWriter;
import java.io.IOException;
import java.io.InputStream;
import java.io.PrintWriter;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Properties;
import java.util.Random;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.logging.Level;
import java.util.logging.Logger;

import sn.isep.marketplace.dao.JdbcRechercheDaoAvant;
import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.StockInsuffisantException;
import sn.isep.marketplace.service.CatalogueService;
import sn.isep.marketplace.service.RechercheService;
import sn.isep.marketplace.service.StockService;

/*
 * Injecteur de charge (J4) : 100 threads pendant 5 minutes appellent directement les services.
 *   70 % recherches à facettes, 20 % fiches produit, 10 % passages de commande.
 * Lancer avec « Run » (sans argument) : enchaîne les DEUX campagnes, environ 13 minutes :
 *   Peuplement -> campagne AVANT (sans pool, sans cache, index de départ, anciennes requêtes)
 *   Peuplement -> campagne APRÈS (pool de 20, caches, index J4, requêtes optimisées)
 * Avec des arguments : « avant 300 » ou « apres 300 » pour une seule campagne (sans peuplement).
 * Résultats affichés ET écrits dans perf-avant.txt et perf-apres.txt (pour le rapport).
 */
public class Injecteur {

    static final int NB_THREADS = 100;
    static final Logger LOG_STOCK = Logger.getLogger(StockService.class.getName());
    static final int TAILLE_POOL = Integer.getInteger("pool", 20);

    // Les index ajoutés au J4 (voir sql/index_perf.sql) : chacun justifié par un EXPLAIN.
    // MySQL exige un index sur chaque clé étrangère : il réutilise nos index J4 (qui commencent par la
    // même colonne), ce qui rend inutiles les index simples fk_offre_produit et fk_attribut_produit.
    static final String[] INDEX_J4 = {
        "CREATE INDEX idx_offre_recherche ON offre (produit_id, active, boutique_id, prix, stock_physique, stock_reserve)",
        "CREATE INDEX idx_produit_marque ON produit (marque)",
        "CREATE INDEX idx_attribut_produit_nom_valeur ON attribut_produit (produit_id, nom, valeur)",
        "DROP INDEX idx_attribut_nom_valeur ON attribut_produit",
        "CREATE INDEX idx_attribut_nom_valeur ON attribut_produit (nom, valeur, produit_id)",
        "DROP INDEX fk_offre_produit ON offre",
        "DROP INDEX fk_attribut_produit ON attribut_produit"
    };
    // Retour aux index de départ (schema.sql) pour la campagne « avant »
    static final String[] INDEX_AVANT = {
        "CREATE INDEX fk_offre_produit ON offre (produit_id)",
        "CREATE INDEX fk_attribut_produit ON attribut_produit (produit_id)",
        "DROP INDEX idx_offre_recherche ON offre",
        "DROP INDEX idx_produit_marque ON produit",
        "DROP INDEX idx_attribut_produit_nom_valeur ON attribut_produit",
        "DROP INDEX idx_attribut_nom_valeur ON attribut_produit",
        "CREATE INDEX idx_attribut_nom_valeur ON attribut_produit (nom, valeur)"
    };

    static final String[] TEXTES = {"", "", "", "smartphone", "samsung", "robe", "chaussures", "sac", "parfum",
            "ordinateur", "téléviseur", "casque", "riz", "ventilateur", "ballon", "chemise", "crème"};
    static final String[] MARQUES = {"Samsung", "Apple", "Nike", "Adidas", "Sira", "HP", "LG", "Tecno"};
    static final String[] COULEURS = {"Noir", "Blanc", "Rouge", "Bleu"};

    // Une liste de mesures (en nanosecondes) + compteurs, partagée par les 100 threads
    static class Mesures {
        final String nom;
        final List<Long> durees = Collections.synchronizedList(new ArrayList<>());
        final AtomicInteger erreurs = new AtomicInteger();
        final AtomicInteger refus = new AtomicInteger();     // refus métier normaux (stock insuffisant...)

        Mesures(String nom) {
            this.nom = nom;
        }

        String resume() {
            List<Long> triees = new ArrayList<>(durees);
            Collections.sort(triees);
            int n = triees.size();
            int total = n + erreurs.get();
            double tauxErreur = total == 0 ? 0 : 100.0 * erreurs.get() / total;
            return String.format("%-16s %8d appels | p50 %6d ms | p95 %6d ms | max %6d ms | erreurs %5.2f %% | refus métier %d",
                    nom, n, centile(triees, 50), centile(triees, 95), centile(triees, 100), tauxErreur, refus.get());
        }
    }

    // p95 = la valeur sous laquelle se trouvent 95 % des temps mesurés
    static long centile(List<Long> triees, int pourcentage) {
        if (triees.isEmpty()) {
            return 0;
        }
        int rang = (int) Math.ceil(pourcentage / 100.0 * triees.size()) - 1;
        return triees.get(Math.max(rang, 0)) / 1_000_000;
    }

    public static void main(String[] args) throws Exception {
        if (args.length > 0) {
            boolean apres = !args[0].equalsIgnoreCase("avant");
            int secondes = args.length > 1 ? Integer.parseInt(args[1]) : 300;
            campagne(apres, secondes);
        } else {
            Peuplement.main(args);
            campagne(false, 300);
            Peuplement.main(args);
            campagne(true, 300);
        }
        System.exit(0);
    }

    static void campagne(boolean apres, int secondes) throws Exception {
        String mode = apres ? "apres" : "avant";

        Properties p = new Properties();
        try (InputStream in = Injecteur.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IOException("Fichier introuvable : config.properties");
            }
            p.load(in);
        }
        ConnexionBD bd = new ConnexionBD(p.getProperty("bd.url"), p.getProperty("bd.username"),
                p.getProperty("bd.password"), apres ? TAILLE_POOL : 0);
        preparerIndex(bd, apres);
        // les alertes de stock (EF-15) rempliraient l'écran pendant le test : on ne garde que les erreurs graves
        LOG_STOCK.setLevel(Level.SEVERE);
        Cache.actif = apres;
        Caches.toutVider();

        RechercheService recherche = apres ? new RechercheService(bd)
                : new RechercheService(bd, new JdbcRechercheDaoAvant());
        CatalogueService catalogue = new CatalogueService(bd);
        StockService stock = new StockService(bd);
        long nbOffres = compter(bd, "SELECT MAX(id) FROM offre");
        long nbProduits = compter(bd, "SELECT MAX(id) FROM produit");

        Mesures mRecherche = new Mesures("Recherche");
        Mesures mFiche = new Mesures("Fiche produit");
        Mesures mCommande = new Mesures("Commande");

        System.out.println("Injecteur " + mode + " : " + NB_THREADS + " threads pendant " + secondes + " s...");
        long fin = System.nanoTime() + secondes * 1_000_000_000L;
        ExecutorService executeur = Executors.newFixedThreadPool(NB_THREADS);
        for (int t = 0; t < NB_THREADS; t++) {
            executeur.submit(new Utilisateur(t, fin, recherche, catalogue, stock, bd,
                    nbProduits, nbOffres, mRecherche, mFiche, mCommande));
        }
        executeur.shutdown();
        executeur.awaitTermination(secondes + 900, TimeUnit.SECONDS);   // on attend la fin des requêtes en cours

        long survente = compter(bd, "SELECT COUNT(*) FROM offre WHERE stock_reserve < 0 OR stock_physique < stock_reserve");
        List<String> lignes = new ArrayList<>();
        lignes.add("Campagne " + mode.toUpperCase() + " du " + LocalDateTime.now().withNano(0)
                + " : " + NB_THREADS + " threads, " + secondes + " s, pool = " + (apres ? TAILLE_POOL : "aucun")
                + ", cache = " + (apres ? "oui" : "non") + ", index J4 = " + (apres ? "oui" : "non"));
        lignes.add(mRecherche.resume() + "   (cible p95 < 500 ms)");
        lignes.add(mFiche.resume() + "   (cible p95 < 200 ms)");
        lignes.add(mCommande.resume());
        lignes.add("Survente (stock négatif) : " + survente + " cas   (cible 0)");
        if (apres) {
            lignes.add(Caches.RECHERCHES.statistiques());
            lignes.add(Caches.FICHES.statistiques());
            lignes.add("Connexions MySQL ouvertes par le pool : " + bd.getPool().getCreees());
        }
        try (PrintWriter w = new PrintWriter(new FileWriter("perf-" + mode + ".txt"))) {
            for (String l : lignes) {
                System.out.println(l);
                w.println(l);
            }
        }
        System.out.println();
    }

    // Un « client » simulé : il enchaîne des actions jusqu'à la fin du temps imparti
    static class Utilisateur implements Runnable {
        final Random hasard;
        final long fin;
        final RechercheService recherche;
        final CatalogueService catalogue;
        final StockService stock;
        final ConnexionBD bd;
        final long nbProduits;
        final long nbOffres;
        final Mesures mRecherche;
        final Mesures mFiche;
        final Mesures mCommande;

        Utilisateur(int numero, long fin, RechercheService recherche, CatalogueService catalogue, StockService stock,
                    ConnexionBD bd, long nbProduits, long nbOffres, Mesures mRecherche, Mesures mFiche, Mesures mCommande) {
            this.hasard = new Random(numero);
            this.fin = fin;
            this.recherche = recherche;
            this.catalogue = catalogue;
            this.stock = stock;
            this.bd = bd;
            this.nbProduits = nbProduits;
            this.nbOffres = nbOffres;
            this.mRecherche = mRecherche;
            this.mFiche = mFiche;
            this.mCommande = mCommande;
        }

        @Override
        public void run() {
            while (System.nanoTime() < fin) {
                int tirage = hasard.nextInt(100);
                if (tirage < 70) {
                    mesurer(mRecherche, 1);
                } else if (tirage < 90) {
                    mesurer(mFiche, 2);
                } else {
                    mesurer(mCommande, 3);
                }
            }
        }

        void mesurer(Mesures m, int action) {
            long debut = System.nanoTime();
            try {
                if (action == 1) {
                    recherche.rechercher(critereAuHasard(), null);
                } else if (action == 2) {
                    Produit produit = catalogue.ficheProduit(produitAuHasard());
                    catalogue.listerOffresDuProduit(produit);
                } else {
                    commander();
                }
                m.durees.add(System.nanoTime() - debut);
            } catch (OperationInterditeException | StockInsuffisantException e) {
                m.durees.add(System.nanoTime() - debut);
                m.refus.incrementAndGet();         // ex. stock insuffisant : refus normal, pas une panne
            } catch (Exception e) {
                m.erreurs.incrementAndGet();
            }
        }

        // Comme sur un vrai site : 60 % des recherches sont parmi les 40 recherches « populaires »
        // (toujours les mêmes), les 40 % restantes sont tirées au hasard et très variées
        CritereRecherche critereAuHasard() {
            if (hasard.nextInt(100) < 60) {
                return construireCritere(new Random(1000 + hasard.nextInt(40)));
            }
            return construireCritere(hasard);
        }

        CritereRecherche construireCritere(Random hasard) {
            CritereRecherche c = new CritereRecherche();
            c.setTexte(TEXTES[hasard.nextInt(TEXTES.length)]);
            if (hasard.nextInt(4) == 0) {
                c.getMarques().add(MARQUES[hasard.nextInt(MARQUES.length)]);
            }
            if (hasard.nextInt(5) == 0) {
                c.cocherAttribut("Couleur", COULEURS[hasard.nextInt(COULEURS.length)]);
            }
            if (hasard.nextInt(6) == 0) {
                c.setPrixMax(BigDecimal.valueOf(50_000));
            }
            if (hasard.nextInt(8) == 0) {
                c.setNoteMin(4);
            }
            if (hasard.nextInt(5) == 0) {
                c.setTri(CritereRecherche.TRI_PRIX_CROISSANT);
            }
            c.setPage(hasard.nextInt(10) < 8 ? 1 : 2);
            return c;
        }

        // 80 % des visites portent sur les 2 000 produits les plus populaires
        long produitAuHasard() {
            if (hasard.nextInt(100) < 80) {
                return 1 + hasard.nextInt((int) Math.min(2000, nbProduits));
            }
            return 1 + hasard.nextInt((int) nbProduits);
        }

        // En attendant le CommandeService du binôme : une commande = réserver puis sortir le stock
        // d'une offre, dans UNE transaction (c'est la partie concurrente du passage de commande, RG-07)
        void commander() throws SQLException {
            long offreId = 1 + hasard.nextInt((int) Math.min(500, nbOffres));   // peu d'offres = beaucoup de conflits
            int quantite = 1 + hasard.nextInt(2);
            try (Connection c = bd.ouvrir()) {
                c.setAutoCommit(false);
                try {
                    stock.reserver(c, offreId, quantite);
                    stock.sortir(c, offreId, quantite);
                    c.commit();
                } catch (SQLException | RuntimeException e) {
                    c.rollback();
                    throw e;
                }
            }
        }
    }

    // Ajoute (après) ou retire (avant) les index du J4. Une erreur « existe déjà / n'existe pas » est ignorée.
    static void preparerIndex(ConnexionBD bd, boolean apres) throws SQLException {
        try (Connection c = bd.ouvrir(); Statement st = c.createStatement()) {
            for (String sql : apres ? INDEX_J4 : INDEX_AVANT) {
                try {
                    st.execute(sql);
                } catch (SQLException dejaFait) {
                    // index déjà présent ou déjà retiré : rien à faire
                }
            }
            st.execute("ANALYZE TABLE produit, offre, attribut_produit");
        }
    }

    static long compter(ConnexionBD bd, String sql) throws SQLException {
        try (Connection c = bd.ouvrir(); Statement st = c.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getLong(1);
        }
    }
}
