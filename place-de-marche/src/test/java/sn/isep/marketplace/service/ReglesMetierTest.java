package sn.isep.marketplace.service;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import sn.isep.marketplace.dao.JdbcOffreDao;
import sn.isep.marketplace.dao.JdbcUtilisateurDao;
import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.EtatOffre;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.StockInsuffisantException;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.Caches;
import sn.isep.marketplace.util.ConnexionBD;

class ReglesMetierTest {

    private static ConnexionBD bd;

    private CompteService compteService;
    private BoutiqueService boutiqueService;
    private CatalogueService catalogueService;
    private StockService stockService;

    private Utilisateur admin;
    private Utilisateur vendeur;
    private Boutique boutique;
    private Produit produit;

    @BeforeAll
    static void chargerConfiguration() throws IOException {
        bd = ConnexionBD.depuisFichier("config.properties");
    }

    @BeforeEach
    void preparerUneBaseNeuve() throws SQLException {
        compteService = new CompteService(bd);
        boutiqueService = new BoutiqueService(bd);
        catalogueService = new CatalogueService(bd);
        stockService = new StockService(bd);
        Caches.toutVider();          // la base est vidée : ce qui est en cache n'existe plus

        try (Connection c = bd.ouvrir(); Statement s = c.createStatement()) {
            s.execute("SET FOREIGN_KEY_CHECKS = 0");
            String[] tables = {"avis", "evenement_suivi", "expedition", "remboursement", "paiement",
                    "ligne_commande", "sous_commande", "commande", "ligne_panier", "panier",
                    "mouvement_stock", "offre", "attribut_produit", "produit", "categorie",
                    "boutique", "adresse", "utilisateur"};
            for (String t : tables) {
                s.execute("TRUNCATE TABLE " + t);
            }
            s.execute("SET FOREIGN_KEY_CHECKS = 1");
        }

        admin = compteService.inscrire("Admin", "admin@test.sn", "motdepasse", null);
        try (Connection c = bd.ouvrir()) {
            new JdbcUtilisateurDao().modifierRole(c, admin.getId(), Role.ADMIN);
        }
        admin.setRole(Role.ADMIN);

        vendeur = compteService.inscrire("Awa", "awa@test.sn", "motdepasse", null);
        boutique = boutiqueService.demanderOuverture(vendeur, "Chez Awa", null, "SN-IBAN");
        boutiqueService.valider(admin, boutique.getId());
        vendeur.setRole(Role.VENDEUR);

        Categorie categorie = catalogueService.creerCategorie(admin, "Téléphones", null, null);
        produit = catalogueService.creerProduit(vendeur, new Produit(categorie, "iPhone 15", null, "Apple"));
    }

    private Offre relire(Offre o) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return new JdbcOffreDao().trouverParId(c, o.getId()).get();
        }
    }

    @Test
    @DisplayName("RG-01 : une boutique non validée ne peut pas publier d'offre")
    void rg01_boutiqueNonValideeNePeutPasPublier() throws SQLException {
        Utilisateur moussa = compteService.inscrire("Moussa", "moussa@test.sn", "motdepasse", null);
        boutiqueService.demanderOuverture(moussa, "Moussa Shop", null, "x");
        moussa.setRole(Role.VENDEUR);

        assertThrows(OperationInterditeException.class,
                () -> catalogueService.publierOffre(moussa, produit, new BigDecimal("1000"), EtatOffre.NEUF, 5));
    }

    @Test
    @DisplayName("RG-01 : la suspension d'une boutique désactive toutes ses offres")
    void rg01_suspensionDesactiveLesOffres() throws SQLException {
        Offre neuf = catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 5);
        Offre occasion = catalogueService.publierOffre(vendeur, produit, new BigDecimal("400000"), EtatOffre.OCCASION, 2);

        boutiqueService.suspendre(admin, boutique.getId());

        assertFalse(relire(neuf).isActive());
        assertFalse(relire(occasion).isActive());
    }

    @Test
    @DisplayName("RG-02 : une seule offre par produit et par état pour un vendeur")
    void rg02_pasDeDoublonParProduitEtEtat() throws SQLException {
        catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 5);

        assertThrows(OperationInterditeException.class,
                () -> catalogueService.publierOffre(vendeur, produit, new BigDecimal("600000"), EtatOffre.NEUF, 1));

        Offre occasion = catalogueService.publierOffre(vendeur, produit, new BigDecimal("400000"), EtatOffre.OCCASION, 1);
        assertTrue(occasion.getId() > 0);
    }

    @Test
    @DisplayName("RG-03 : on ne peut pas réserver plus que le stock disponible")
    void rg03_reservationLimiteeAuDisponible() throws SQLException {
        Offre offre = catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 3);

        try (Connection c = bd.ouvrir()) {
            stockService.reserver(c, offre.getId(), 2);
            assertThrows(StockInsuffisantException.class, () -> stockService.reserver(c, offre.getId(), 2));
        }

        Offre apres = relire(offre);
        assertEquals(1, apres.getStockDisponible());
        assertEquals(2, apres.getStockReserve());
    }

    @Test
    @DisplayName("RG-03 : le stock physique ne peut pas descendre sous le stock réservé")
    void rg03_ajustementSousLeReserveRefuse() throws SQLException {
        Offre offre = catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 5);
        try (Connection c = bd.ouvrir()) {
            stockService.reserver(c, offre.getId(), 4);
        }

        assertThrows(OperationInterditeException.class,
                () -> stockService.ajuster(vendeur, offre.getId(), 3, "inventaire"));
        assertEquals(5, relire(offre).getStockPhysique());
    }

    @Test
    @DisplayName("RG-07 : 20 clients simultanés pour la dernière unité, un seul l'obtient")
    void rg07_pasDeSurventeEnConcurrence() throws Exception {
        Offre offre = catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 1);
        int nbClients = 20;
        ExecutorService threads = Executors.newFixedThreadPool(nbClients);
        CountDownLatch depart = new CountDownLatch(1);
        AtomicInteger reussites = new AtomicInteger();

        for (int i = 0; i < nbClients; i++) {
            threads.submit(() -> {
                depart.await();
                try (Connection c = bd.ouvrir()) {
                    c.setAutoCommit(false);
                    try {
                        stockService.reserver(c, offre.getId(), 1);
                        c.commit();
                        reussites.incrementAndGet();
                    } catch (RuntimeException e) {
                        c.rollback();
                    }
                }
                return null;
            });
        }
        depart.countDown();
        threads.shutdown();
        assertTrue(threads.awaitTermination(30, TimeUnit.SECONDS));

        assertEquals(1, reussites.get());
        Offre apres = relire(offre);
        assertEquals(1, apres.getStockReserve());
        assertEquals(0, apres.getStockDisponible());
    }

    @Test
    @DisplayName("RG-15 : le mot de passe est stocké haché avec un sel")
    void rg15_motDePasseHacheAvecSel() throws SQLException {
        Utilisateur u = compteService.inscrire("Fatou", "fatou@test.sn", "passer123", null);

        assertNotEquals("passer123", u.getMotDePasseHash());
        assertFalse(u.getSel().isBlank());
        assertEquals(u.getId(), compteService.connecter("fatou@test.sn", "passer123").getId());
        assertThrows(OperationInterditeException.class, () -> compteService.connecter("fatou@test.sn", "mauvais"));
    }

    @Test
    @DisplayName("RG-15 : un vendeur ne peut pas modifier l'offre d'un autre vendeur")
    void rg15_vendeurLimiteASesOffres() throws SQLException {
        Offre offreAwa = catalogueService.publierOffre(vendeur, produit, new BigDecimal("650000"), EtatOffre.NEUF, 5);
        Utilisateur moussa = compteService.inscrire("Moussa", "moussa@test.sn", "motdepasse", null);
        Boutique b = boutiqueService.demanderOuverture(moussa, "Moussa Shop", null, "x");
        boutiqueService.valider(admin, b.getId());
        moussa.setRole(Role.VENDEUR);

        offreAwa.setPrix(new BigDecimal("1"));
        assertThrows(OperationInterditeException.class, () -> catalogueService.modifierOffre(moussa, offreAwa));
        assertThrows(OperationInterditeException.class, () -> stockService.approvisionner(moussa, offreAwa.getId(), 10, null));
    }

    @Test
    @DisplayName("Cache : une catégorie créée apparaît tout de suite (invalidation)")
    void cache_invalidationDesCategories() throws SQLException {
        int avant = catalogueService.listerCategories().size();      // lu en base puis mis en cache
        assertEquals(avant, catalogueService.listerCategories().size()); // servi par le cache
        catalogueService.creerCategorie(admin, "Mode", null, null);   // vide le cache
        assertEquals(avant + 1, catalogueService.listerCategories().size());
    }
}
