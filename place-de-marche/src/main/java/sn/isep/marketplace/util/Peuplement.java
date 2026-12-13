package sn.isep.marketplace.util;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Properties;
import java.util.Random;

/*
 * Remplit la base avec un gros jeu de données pour les tests de performance (J4).
 * ATTENTION : vide d'abord toutes les tables de la base de config.properties.
 * Comptes créés (mot de passe : motdepasse1) :
 *   admin@demo.sn, vendeur1@demo.sn ... vendeur50@demo.sn, client1@demo.sn ... client1000@demo.sn
 */
public class Peuplement {

    static final int NB_VENDEURS = 50;
    static final int NB_CLIENTS = 1000;
    static final int NB_PRODUITS = 20_000;
    static final int NB_COMMANDES = 10_000;
    static final int LOT = 1000;
    static final String MOT_DE_PASSE = "motdepasse1";

    static final String[] PRENOMS = {"Fatou", "Moussa", "Awa", "Ibrahima", "Aminata", "Cheikh", "Mariama",
            "Ousmane", "Khady", "Mamadou", "Astou", "Abdoulaye", "Ndeye", "Modou", "Coumba", "Babacar"};
    static final String[] NOMS = {"Diop", "Ndiaye", "Fall", "Sow", "Ba", "Diallo", "Gueye", "Sarr",
            "Faye", "Cissé", "Mbaye", "Seck", "Kane", "Thiam"};
    static final String[] VILLES = {"Dakar", "Thiès", "Saint-Louis", "Ziguinchor", "Kaolack", "Touba",
            "Mbour", "Rufisque", "Diamniadio"};
    static final String[] COULEURS = {"Noir", "Blanc", "Rouge", "Bleu", "Gris", "Vert", "Rose", "Doré"};
    static final String[] TAILLES = {"S", "M", "L", "XL"};
    static final String[] POINTURES = {"38", "39", "40", "41", "42", "43", "44"};
    static final String[] STOCKAGES = {"64 Go", "128 Go", "256 Go", "512 Go"};
    static final String[] RAMS = {"8 Go", "16 Go", "32 Go"};
    static final String[] ECRANS = {"32 pouces", "43 pouces", "55 pouces", "65 pouces"};
    static final String[] MATIERES = {"Cuir", "Coton", "Bois", "Métal", "Plastique", "Inox"};
    static final String[] VOLUMES = {"50 ml", "100 ml", "200 ml"};
    static final String[] POIDS = {"1 kg", "5 kg", "25 kg"};

    // Une sous-catégorie : sa catégorie mère, ses noms de produits, ses marques, ses attributs, ses prix
    static class Rayon {
        String nom; String parent; String[] produits; String[] marques; String[] attributs; int prixMin; int prixMax;
        Rayon(String parent, String nom, String[] produits, String[] marques, String[] attributs, int prixMin, int prixMax) {
            this.parent = parent; this.nom = nom; this.produits = produits; this.marques = marques;
            this.attributs = attributs; this.prixMin = prixMin; this.prixMax = prixMax;
        }
    }

    static final String[] RACINES = {"Électronique", "Mode", "Maison", "Beauté", "Sport", "Alimentation", "Livres"};
    static final BigDecimal[] TAUX_RACINES = {
            new BigDecimal("0.0800"), new BigDecimal("0.1500"), new BigDecimal("0.1200"), new BigDecimal("0.1500"),
            new BigDecimal("0.1000"), new BigDecimal("0.0500"), null};

    static final Rayon[] RAYONS = {
        new Rayon("Électronique", "Téléphones", new String[]{"Smartphone", "Téléphone"},
                new String[]{"Samsung", "Apple", "Xiaomi", "Tecno", "Infinix"}, new String[]{"Couleur", "Stockage"}, 40_000, 900_000),
        new Rayon("Électronique", "Ordinateurs", new String[]{"Ordinateur portable", "PC de bureau"},
                new String[]{"HP", "Dell", "Lenovo", "Asus", "Apple"}, new String[]{"Couleur", "RAM"}, 150_000, 1_500_000),
        new Rayon("Électronique", "Télévisions", new String[]{"Téléviseur", "Smart TV"},
                new String[]{"Samsung", "LG", "Sony", "Hisense"}, new String[]{"Taille écran"}, 120_000, 1_200_000),
        new Rayon("Électronique", "Audio", new String[]{"Casque audio", "Enceinte", "Écouteurs"},
                new String[]{"JBL", "Sony", "Bose", "Oraimo"}, new String[]{"Couleur"}, 5_000, 250_000),
        new Rayon("Mode", "Robes", new String[]{"Robe wax", "Robe longue", "Boubou"},
                new String[]{"Sira", "Wax Dakar", "Kente Style"}, new String[]{"Couleur", "Taille"}, 8_000, 60_000),
        new Rayon("Mode", "Chaussures", new String[]{"Baskets", "Sandales", "Chaussures de ville"},
                new String[]{"Nike", "Adidas", "Bata", "Puma"}, new String[]{"Couleur", "Pointure"}, 7_000, 90_000),
        new Rayon("Mode", "Sacs", new String[]{"Sac à main", "Sac à dos", "Pochette"},
                new String[]{"Sira", "Zara", "Mango"}, new String[]{"Couleur", "Matière"}, 5_000, 80_000),
        new Rayon("Mode", "Chemises", new String[]{"Chemise", "Polo", "Tee-shirt"},
                new String[]{"Lacoste", "Zara", "Wax Dakar"}, new String[]{"Couleur", "Taille"}, 3_000, 40_000),
        new Rayon("Maison", "Électroménager", new String[]{"Ventilateur", "Climatiseur", "Réfrigérateur", "Mixeur"},
                new String[]{"Samsung", "LG", "Astech", "Moulinex"}, new String[]{"Couleur"}, 15_000, 600_000),
        new Rayon("Maison", "Meubles", new String[]{"Chaise", "Table", "Armoire", "Canapé"},
                new String[]{"Ikea", "Ébène Déco", "Maison Teranga"}, new String[]{"Couleur", "Matière"}, 20_000, 500_000),
        new Rayon("Maison", "Cuisine", new String[]{"Marmite", "Poêle", "Service à thé"},
                new String[]{"Tefal", "SEB", "Inox Sénégal"}, new String[]{"Matière"}, 3_000, 60_000),
        new Rayon("Beauté", "Parfums", new String[]{"Parfum", "Eau de toilette"},
                new String[]{"Dior", "Chanel", "Lattafa"}, new String[]{"Volume"}, 10_000, 150_000),
        new Rayon("Beauté", "Soins", new String[]{"Crème hydratante", "Savon noir", "Huile de karité"},
                new String[]{"Nivea", "Karité Bio", "Dove"}, new String[]{"Volume"}, 1_000, 25_000),
        new Rayon("Sport", "Football", new String[]{"Ballon", "Maillot", "Crampons"},
                new String[]{"Nike", "Adidas", "Puma"}, new String[]{"Couleur", "Taille"}, 5_000, 70_000),
        new Rayon("Sport", "Fitness", new String[]{"Haltères", "Tapis de yoga", "Corde à sauter"},
                new String[]{"Decathlon", "Domyos", "Reebok"}, new String[]{"Couleur", "Poids"}, 3_000, 100_000),
        new Rayon("Alimentation", "Épicerie", new String[]{"Riz parfumé", "Huile", "Café Touba", "Bissap"},
                new String[]{"Royal Umbrella", "Jadida", "Teranga Bio"}, new String[]{"Poids"}, 1_000, 30_000),
        new Rayon("Livres", "Romans", new String[]{"Roman", "Recueil de nouvelles"},
                new String[]{"Présence Africaine", "Gallimard", "NEAS"}, new String[]{}, 2_000, 20_000),
        new Rayon("Livres", "Scolaire", new String[]{"Manuel de maths", "Dictionnaire", "Cahier d'exercices"},
                new String[]{"Hachette", "Nathan", "EDICEF"}, new String[]{}, 1_500, 25_000),
    };

    private final Connection c;
    private final Random hasard = new Random(42);

    // Ce qu'on garde en mémoire pour fabriquer les commandes
    private long[] categorieDuProduit;
    private BigDecimal[] tauxCategorie;
    private final List<long[]> offres = new ArrayList<>();          // {offreId, boutiqueId, produitId}
    private final List<BigDecimal> prixOffres = new ArrayList<>();

    public Peuplement(Connection c) {
        this.c = c;
    }

    public static void main(String[] args) throws Exception {
        try (Connection c = ouvrirConnexionRapide()) {
            Peuplement p = new Peuplement(c);
            long debut = System.nanoTime();
            p.toutVider();
            c.setAutoCommit(false);
            long t = System.nanoTime();
            p.utilisateurs();
            t = p.valider("Utilisateurs et adresses", t);
            p.boutiques();
            t = p.valider("Boutiques", t);
            p.categories();
            t = p.valider("Catégories", t);
            p.produits();
            t = p.valider("Produits et attributs", t);
            p.offres();
            t = p.valider("Offres et mouvements de stock", t);
            p.commandes();
            p.valider("Commandes, lignes et avis", t);
            c.setAutoCommit(true);
            try (Statement st = c.createStatement()) {
                st.execute("ANALYZE TABLE utilisateur, boutique, categorie, produit, attribut_produit, offre, commande, sous_commande, ligne_commande, avis");
            }
            System.out.printf("Terminé en %.1f s%n", (System.nanoTime() - debut) / 1e9);
            p.afficherComptes();
        }
    }

    // Comme ConnexionBD.depuisFichier, mais avec rewriteBatchedStatements=true :
    // le pilote envoie chaque lot de 1000 lignes en UNE seule requête INSERT (beaucoup plus rapide)
    static Connection ouvrirConnexionRapide() throws IOException, SQLException {
        Properties p = new Properties();
        try (InputStream in = Peuplement.class.getClassLoader().getResourceAsStream("config.properties")) {
            if (in == null) {
                throw new IOException("Fichier introuvable : config.properties");
            }
            p.load(in);
        }
        String url = p.getProperty("bd.url");
        url += (url.contains("?") ? "&" : "?") + "rewriteBatchedStatements=true";
        return DriverManager.getConnection(url, p.getProperty("bd.username"), p.getProperty("bd.password"));
    }

    // Valide l'étape (commit) et affiche sa durée
    long valider(String nom, long debut) throws SQLException {
        c.commit();
        System.out.printf("%-32s %6.1f s%n", nom, (System.nanoTime() - debut) / 1e9);
        return System.nanoTime();
    }

    void toutVider() throws SQLException {
        String[] tables = {"avis", "evenement_suivi", "expedition", "remboursement", "paiement", "ligne_commande",
                "sous_commande", "commande", "ligne_panier", "panier", "mouvement_stock", "offre", "attribut_produit",
                "produit", "categorie", "boutique", "adresse", "utilisateur"};
        try (Statement st = c.createStatement()) {
            st.execute("SET FOREIGN_KEY_CHECKS = 0");
            for (String t : tables) {
                st.execute("TRUNCATE TABLE " + t);
            }
            st.execute("SET FOREIGN_KEY_CHECKS = 1");
        }
    }

    // ---------- Utilisateurs : id 1 = admin, 2..51 = vendeurs, 52..1051 = clients ----------

    void utilisateurs() throws SQLException {
        // Le hachage PBKDF2 prend ~0,6 s : on le fait UNE fois et tous les comptes de démo partagent le même
        String sel = MotDePasse.genererSel();
        String hache = MotDePasse.hacher(MOT_DE_PASSE, sel);
        String sql = "INSERT INTO utilisateur (id, nom, email, mot_de_passe_hash, sel, telephone, role, date_inscription) VALUES (?,?,?,?,?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            ajouterUtilisateur(ps, 1, "Administrateur", "admin@demo.sn", hache, sel, "ADMIN");
            for (int i = 1; i <= NB_VENDEURS; i++) {
                ajouterUtilisateur(ps, 1 + i, nomAuHasard(), "vendeur" + i + "@demo.sn", hache, sel, "VENDEUR");
            }
            for (int i = 1; i <= NB_CLIENTS; i++) {
                ajouterUtilisateur(ps, 1 + NB_VENDEURS + i, nomAuHasard(), "client" + i + "@demo.sn", hache, sel, "CLIENT");
                if (i % LOT == 0) {
                    ps.executeBatch();
                }
            }
            ps.executeBatch();
        }
        // Une adresse par client : l'adresse n° i appartient au client n° i
        sql = "INSERT INTO adresse (id, utilisateur_id, libelle, rue, ville, telephone, par_defaut) VALUES (?,?,?,?,?,?,TRUE)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 1; i <= NB_CLIENTS; i++) {
                ps.setLong(1, i);
                ps.setLong(2, 1 + NB_VENDEURS + i);
                ps.setString(3, "Maison");
                ps.setString(4, "Rue " + (1 + hasard.nextInt(200)) + ", quartier " + NOMS[hasard.nextInt(NOMS.length)]);
                ps.setString(5, VILLES[hasard.nextInt(VILLES.length)]);
                ps.setString(6, telephone());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    private void ajouterUtilisateur(PreparedStatement ps, long id, String nom, String email, String hache,
                                    String sel, String role) throws SQLException {
        ps.setLong(1, id);
        ps.setString(2, nom);
        ps.setString(3, email);
        ps.setString(4, hache);
        ps.setString(5, sel);
        ps.setString(6, telephone());
        ps.setString(7, role);
        ps.setTimestamp(8, Timestamp.valueOf(LocalDateTime.now().minusDays(200 + hasard.nextInt(300))));
        ps.addBatch();
    }

    // ---------- Boutiques : la boutique n° k appartient au vendeur n° k (utilisateur 1 + k) ----------

    void boutiques() throws SQLException {
        String sql = "INSERT INTO boutique (id, utilisateur_id, nom, description, coordonnees_reversement, statut) VALUES (?,?,?,?,?,'VALIDEE')";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int k = 1; k <= NB_VENDEURS; k++) {
                ps.setLong(1, k);
                ps.setLong(2, 1 + k);
                ps.setString(3, "Boutique " + PRENOMS[k % PRENOMS.length] + " " + k);
                ps.setString(4, "Boutique de démonstration n° " + k);
                ps.setString(5, "Wave " + telephone());
                ps.addBatch();
            }
            ps.executeBatch();
        }
    }

    // ---------- Catégories : 7 racines (id 1..7) puis 18 sous-catégories (id 8..25) ----------

    void categories() throws SQLException {
        tauxCategorie = new BigDecimal[RACINES.length + RAYONS.length + 1];
        String sql = "INSERT INTO categorie (id, nom, parent_id, taux_commission) VALUES (?,?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < RACINES.length; i++) {
                ps.setLong(1, i + 1);
                ps.setString(2, RACINES[i]);
                ps.setNull(3, java.sql.Types.BIGINT);
                ps.setBigDecimal(4, TAUX_RACINES[i]);
                ps.addBatch();
                tauxCategorie[i + 1] = TAUX_RACINES[i];
            }
            for (int j = 0; j < RAYONS.length; j++) {
                int id = RACINES.length + 1 + j;
                int parent = indiceRacine(RAYONS[j].parent) + 1;
                ps.setLong(1, id);
                ps.setString(2, RAYONS[j].nom);
                ps.setLong(3, parent);
                ps.setNull(4, java.sql.Types.DECIMAL);           // pas de taux : on prend celui de la mère
                ps.addBatch();
                tauxCategorie[id] = tauxCategorie[parent];
            }
            ps.executeBatch();
        }
        // RG-08 : sans taux nulle part, c'est le taux de la plateforme (10 %)
        for (int i = 1; i < tauxCategorie.length; i++) {
            if (tauxCategorie[i] == null) {
                tauxCategorie[i] = new BigDecimal("0.1000");
            }
        }
    }

    private int indiceRacine(String nom) {
        for (int i = 0; i < RACINES.length; i++) {
            if (RACINES[i].equals(nom)) {
                return i;
            }
        }
        throw new IllegalArgumentException(nom);
    }

    // ---------- Produits (id 1..20 000) et leurs attributs ----------

    void produits() throws SQLException {
        categorieDuProduit = new long[NB_PRODUITS + 1];
        String sqlProduit = "INSERT INTO produit (id, categorie_id, nom, description, marque, date_creation) VALUES (?,?,?,?,?,?)";
        String sqlAttribut = "INSERT INTO attribut_produit (produit_id, nom, valeur) VALUES (?,?,?)";
        try (PreparedStatement ps = c.prepareStatement(sqlProduit);
             PreparedStatement pa = c.prepareStatement(sqlAttribut)) {
            for (int id = 1; id <= NB_PRODUITS; id++) {
                int j = hasard.nextInt(RAYONS.length);
                Rayon r = RAYONS[j];
                String type = r.produits[hasard.nextInt(r.produits.length)];
                String marque = r.marques[hasard.nextInt(r.marques.length)];
                String modele = (char) ('A' + hasard.nextInt(26)) + "" + (10 + hasard.nextInt(990));
                long categorieId = RACINES.length + 1 + j;
                categorieDuProduit[id] = categorieId;

                ps.setLong(1, id);
                ps.setLong(2, categorieId);
                ps.setString(3, type + " " + marque + " " + modele);
                ps.setString(4, type + " " + marque + " modèle " + modele + ". Article de qualité, rayon "
                        + r.nom.toLowerCase() + ", livré partout au Sénégal.");
                ps.setString(5, marque);
                ps.setTimestamp(6, Timestamp.valueOf(LocalDateTime.now().minusDays(hasard.nextInt(365))));
                ps.addBatch();

                for (String attribut : r.attributs) {
                    pa.setLong(1, id);
                    pa.setString(2, attribut);
                    pa.setString(3, valeurAuHasard(attribut));
                    pa.addBatch();
                }
                if (id % LOT == 0) {
                    ps.executeBatch();
                    pa.executeBatch();
                }
            }
            ps.executeBatch();
            pa.executeBatch();
        }
    }

    private String valeurAuHasard(String attribut) {
        switch (attribut) {
            case "Couleur": return COULEURS[hasard.nextInt(COULEURS.length)];
            case "Taille": return TAILLES[hasard.nextInt(TAILLES.length)];
            case "Pointure": return POINTURES[hasard.nextInt(POINTURES.length)];
            case "Stockage": return STOCKAGES[hasard.nextInt(STOCKAGES.length)];
            case "RAM": return RAMS[hasard.nextInt(RAMS.length)];
            case "Taille écran": return ECRANS[hasard.nextInt(ECRANS.length)];
            case "Matière": return MATIERES[hasard.nextInt(MATIERES.length)];
            case "Volume": return VOLUMES[hasard.nextInt(VOLUMES.length)];
            default: return POIDS[hasard.nextInt(POIDS.length)];
        }
    }

    // ---------- Offres : 2 par produit, 3 pour un produit sur deux => 50 000 offres ----------

    void offres() throws SQLException {
        String sqlOffre = "INSERT INTO offre (id, produit_id, boutique_id, prix, etat, stock_physique, seuil_alerte, active) VALUES (?,?,?,?,?,?,?,?)";
        String sqlMouvement = "INSERT INTO mouvement_stock (offre_id, type, quantite, motif) VALUES (?,'ENTREE',?,'Stock initial')";
        long offreId = 0;
        try (PreparedStatement po = c.prepareStatement(sqlOffre);
             PreparedStatement pm = c.prepareStatement(sqlMouvement)) {
            for (int produitId = 1; produitId <= NB_PRODUITS; produitId++) {
                Rayon r = RAYONS[(int) categorieDuProduit[produitId] - RACINES.length - 1];
                int prixDeBase = r.prixMin + hasard.nextInt(r.prixMax - r.prixMin);
                int nbOffres = (produitId % 2 == 0) ? 3 : 2;
                int premiere = hasard.nextInt(NB_VENDEURS);
                for (int k = 0; k < nbOffres; k++) {
                    // 3 boutiques différentes (écart de 17) : RG-02 respectée
                    long boutiqueId = (premiere + 17 * k) % NB_VENDEURS + 1;
                    // chaque vendeur fait un prix entre -10 % et +10 %, arrondi à 50 FCFA
                    long prix = Math.round(prixDeBase * (0.9 + hasard.nextDouble() * 0.2) / 50) * 50;
                    int stock = hasard.nextInt(100) < 5 ? 0 : 1 + hasard.nextInt(100);
                    offreId++;

                    po.setLong(1, offreId);
                    po.setLong(2, produitId);
                    po.setLong(3, boutiqueId);
                    po.setBigDecimal(4, BigDecimal.valueOf(prix).setScale(2));
                    po.setString(5, hasard.nextInt(10) == 0 ? "OCCASION" : "NEUF");
                    po.setInt(6, stock);
                    po.setInt(7, 5);
                    po.setBoolean(8, hasard.nextInt(100) >= 3);   // 3 % d'offres désactivées
                    po.addBatch();

                    if (stock > 0) {
                        pm.setLong(1, offreId);
                        pm.setInt(2, stock);
                        pm.addBatch();
                    }
                    offres.add(new long[]{offreId, boutiqueId, produitId});
                    prixOffres.add(BigDecimal.valueOf(prix).setScale(2));
                }
                if (produitId % 500 == 0) {
                    po.executeBatch();
                    pm.executeBatch();
                }
            }
            po.executeBatch();
            pm.executeBatch();
        }
    }

    // ---------- Commandes : 10 000, découpées en sous-commandes par boutique (EF-17) ----------

    void commandes() throws SQLException {
        String sqlCommande = "INSERT INTO commande (id, numero, utilisateur_id, adresse_id, date_creation, date_expiration, statut, montant_total) VALUES (?,?,?,?,?,?,?,?)";
        String sqlSous = "INSERT INTO sous_commande (id, commande_id, boutique_id, statut, sous_total, commission, montant_net) VALUES (?,?,?,?,?,?,?)";
        String sqlLigne = "INSERT INTO ligne_commande (id, sous_commande_id, offre_id, quantite, prix_unitaire, taux_commission, commission, montant_net) VALUES (?,?,?,?,?,?,?,?)";
        String sqlAvis = "INSERT INTO avis (utilisateur_id, ligne_commande_id, note, commentaire, date_avis) VALUES (?,?,?,?,?)";
        long sousId = 0;
        long ligneId = 0;
        try (PreparedStatement pc = c.prepareStatement(sqlCommande);
             PreparedStatement ps = c.prepareStatement(sqlSous);
             PreparedStatement pl = c.prepareStatement(sqlLigne);
             PreparedStatement pa = c.prepareStatement(sqlAvis)) {
            for (int id = 1; id <= NB_COMMANDES; id++) {
                int client = 1 + hasard.nextInt(NB_CLIENTS);
                long utilisateurId = 1 + NB_VENDEURS + client;
                String statut = statutAuHasard();
                LocalDateTime date = LocalDateTime.now().minusDays(1 + hasard.nextInt(180)).minusMinutes(hasard.nextInt(1440));

                // 1 à 3 offres différentes, regroupées par boutique
                Map<Long, List<Integer>> parBoutique = new LinkedHashMap<>();
                int nbLignes = 1 + hasard.nextInt(3);
                for (int n = 0; n < nbLignes; n++) {
                    int indice = hasard.nextInt(offres.size());
                    long boutiqueId = offres.get(indice)[1];
                    if (!parBoutique.containsKey(boutiqueId)) {
                        parBoutique.put(boutiqueId, new ArrayList<>());
                    }
                    if (!parBoutique.get(boutiqueId).contains(indice)) {
                        parBoutique.get(boutiqueId).add(indice);
                    }
                }

                BigDecimal total = BigDecimal.ZERO;
                for (Map.Entry<Long, List<Integer>> e : parBoutique.entrySet()) {
                    sousId++;
                    BigDecimal sousTotal = BigDecimal.ZERO;
                    BigDecimal commissionSous = BigDecimal.ZERO;
                    for (int indice : e.getValue()) {
                        ligneId++;
                        long[] offre = offres.get(indice);
                        BigDecimal prix = prixOffres.get(indice);
                        int quantite = 1 + hasard.nextInt(3);
                        BigDecimal taux = tauxCategorie[(int) categorieDuProduit[(int) offre[2]]];
                        BigDecimal montant = prix.multiply(BigDecimal.valueOf(quantite));
                        BigDecimal commission = montant.multiply(taux).setScale(2, RoundingMode.HALF_UP);   // RG-09

                        pl.setLong(1, ligneId);
                        pl.setLong(2, sousId);
                        pl.setLong(3, offre[0]);
                        pl.setInt(4, quantite);
                        pl.setBigDecimal(5, prix);
                        pl.setBigDecimal(6, taux);
                        pl.setBigDecimal(7, commission);
                        pl.setBigDecimal(8, montant.subtract(commission));
                        pl.addBatch();

                        // 40 % des articles livrés reçoivent un avis (RG-14 : un seul par ligne)
                        if (statut.equals("LIVREE") && hasard.nextInt(100) < 40) {
                            pa.setLong(1, utilisateurId);
                            pa.setLong(2, ligneId);
                            pa.setInt(3, noteAuHasard());
                            pa.setString(4, "Avis de démonstration");
                            pa.setTimestamp(5, Timestamp.valueOf(date.plusDays(5)));
                            pa.addBatch();
                        }
                        sousTotal = sousTotal.add(montant);
                        commissionSous = commissionSous.add(commission);
                    }
                    ps.setLong(1, sousId);
                    ps.setLong(2, id);
                    ps.setLong(3, e.getKey());
                    ps.setString(4, statutSousCommande(statut));
                    ps.setBigDecimal(5, sousTotal);
                    ps.setBigDecimal(6, commissionSous);
                    ps.setBigDecimal(7, sousTotal.subtract(commissionSous));
                    ps.addBatch();
                    total = total.add(sousTotal);
                }

                pc.setLong(1, id);
                pc.setString(2, String.format("CMD-%06d", id));
                pc.setLong(3, utilisateurId);
                pc.setLong(4, client);                    // l'adresse n° client est celle du client
                pc.setTimestamp(5, Timestamp.valueOf(date));
                pc.setTimestamp(6, Timestamp.valueOf(date.plusMinutes(15)));   // RG-06
                pc.setString(7, statut);
                pc.setBigDecimal(8, total);
                pc.addBatch();

                // la commande doit exister avant ses sous-commandes, et les sous-commandes avant les lignes
                if (id % LOT == 0) {
                    pc.executeBatch();
                    ps.executeBatch();
                    pl.executeBatch();
                    pa.executeBatch();
                }
            }
            pc.executeBatch();
            ps.executeBatch();
            pl.executeBatch();
            pa.executeBatch();
        }
    }

    private String statutAuHasard() {
        int x = hasard.nextInt(100);
        if (x < 55) return "LIVREE";
        if (x < 70) return "EN_COURS";
        if (x < 80) return "PAYEE";
        if (x < 90) return "ANNULEE";
        return "EXPIREE";
    }

    private String statutSousCommande(String statutCommande) {
        switch (statutCommande) {
            case "LIVREE": return "LIVREE";
            case "EN_COURS": return hasard.nextBoolean() ? "EN_PREPARATION" : "EXPEDIEE";
            case "PAYEE": return "PAYEE";
            default: return "ANNULEE";
        }
    }

    private int noteAuHasard() {
        int x = hasard.nextInt(100);
        if (x < 5) return 1;
        if (x < 12) return 2;
        if (x < 30) return 3;
        if (x < 65) return 4;
        return 5;
    }

    private String nomAuHasard() {
        return PRENOMS[hasard.nextInt(PRENOMS.length)] + " " + NOMS[hasard.nextInt(NOMS.length)];
    }

    private String telephone() {
        String[] prefixes = {"77", "78", "76", "70"};
        return prefixes[hasard.nextInt(prefixes.length)] + " " + (100 + hasard.nextInt(900)) + " "
                + (10 + hasard.nextInt(90)) + " " + (10 + hasard.nextInt(90));
    }

    void afficherComptes() throws SQLException {
        String[] tables = {"utilisateur", "boutique", "categorie", "produit", "attribut_produit", "offre",
                "mouvement_stock", "commande", "sous_commande", "ligne_commande", "avis"};
        try (Statement st = c.createStatement()) {
            for (String t : tables) {
                try (var rs = st.executeQuery("SELECT COUNT(*) FROM " + t)) {
                    rs.next();
                    System.out.printf("  %-18s %,8d%n", t, rs.getLong(1));
                }
            }
        }
    }
}
