package sn.isep.marketplace.service;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.dao.AttributProduitDao;
import sn.isep.marketplace.dao.BoutiqueDao;
import sn.isep.marketplace.dao.CategorieDao;
import sn.isep.marketplace.dao.JdbcAttributProduitDao;
import sn.isep.marketplace.dao.JdbcBoutiqueDao;
import sn.isep.marketplace.dao.JdbcCategorieDao;
import sn.isep.marketplace.dao.JdbcMouvementStockDao;
import sn.isep.marketplace.dao.JdbcOffreDao;
import sn.isep.marketplace.dao.JdbcProduitDao;
import sn.isep.marketplace.dao.MouvementStockDao;
import sn.isep.marketplace.dao.OffreDao;
import sn.isep.marketplace.dao.ProduitDao;
import sn.isep.marketplace.modele.AttributProduit;
import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.EtatOffre;
import sn.isep.marketplace.modele.MouvementStock;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.TypeMouvement;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.Caches;
import sn.isep.marketplace.util.ConnexionBD;

public class CatalogueService {

    private final ConnexionBD bd;
    private final CategorieDao categorieDao = new JdbcCategorieDao();
    private final ProduitDao produitDao = new JdbcProduitDao();
    private final AttributProduitDao attributDao = new JdbcAttributProduitDao();
    private final BoutiqueDao boutiqueDao = new JdbcBoutiqueDao();
    private final OffreDao offreDao = new JdbcOffreDao();
    private final MouvementStockDao mouvementDao = new JdbcMouvementStockDao();

    public CatalogueService(ConnexionBD bd) {
        this.bd = bd;
    }

    // ---------- Catégories (EF-05, admin) ----------

    public Categorie creerCategorie(Utilisateur admin, String nom, Categorie parent, BigDecimal taux) throws SQLException {
        verifierRole(admin, Role.ADMIN);
        if (nom == null || nom.isBlank()) {
            throw new OperationInterditeException("Le nom de la catégorie est obligatoire.");
        }
        Categorie cat = new Categorie(nom, parent, taux);
        try (Connection c = bd.ouvrir()) {
            categorieDao.inserer(c, cat);
        }
        Caches.CATEGORIES.vider();
        Caches.viderRecherches();
        return cat;
    }

    public void modifierCategorie(Utilisateur admin, Categorie cat) throws SQLException {
        verifierRole(admin, Role.ADMIN);
        try (Connection c = bd.ouvrir()) {
            categorieDao.modifier(c, cat);
        }
        Caches.CATEGORIES.vider();
        Caches.viderRecherches();
    }

    public List<Categorie> listerCategories() throws SQLException {
        List<Categorie> categories = Caches.CATEGORIES.lire("toutes");
        if (categories == null) {
            try (Connection c = bd.ouvrir()) {
                categories = categorieDao.listerToutes(c);
            }
            Caches.CATEGORIES.mettre("toutes", categories);
        }
        return categories;
    }

    public List<Categorie> listerSousCategories(Categorie parent) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return categorieDao.listerSousCategories(c, parent);
        }
    }

    // ---------- Produits (EF-06, EF-07) ----------

    public Produit creerProduit(Utilisateur vendeur, Produit produit) throws SQLException {
        verifierRole(vendeur, Role.VENDEUR);
        if (produit.getNom() == null || produit.getNom().isBlank()) {
            throw new OperationInterditeException("Le nom du produit est obligatoire.");
        }
        if (produit.getCategorie() == null) {
            throw new OperationInterditeException("La catégorie est obligatoire.");
        }
        try (Connection c = bd.ouvrir()) {
            c.setAutoCommit(false);
            try {
                produitDao.inserer(c, produit);
                for (AttributProduit a : produit.getAttributs()) {
                    attributDao.inserer(c, a);
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        Caches.viderRecherches();
        return produit;
    }

    public Produit ficheProduit(long produitId) throws SQLException {
        Produit enCache = Caches.FICHES.lire("produit-" + produitId);
        if (enCache != null) {
            return enCache;
        }
        try (Connection c = bd.ouvrir()) {
            Optional<Produit> trouve = produitDao.trouverParId(c, produitId);
            if (trouve.isEmpty()) {
                throw new OperationInterditeException("Produit introuvable.");
            }
            Produit p = trouve.get();
            p.setAttributs(attributDao.listerParProduit(c, p));
            Caches.FICHES.mettre("produit-" + produitId, p);
            return p;
        }
    }

    public List<Produit> rechercherProduits(String nom) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return produitDao.rechercherParNom(c, nom);
        }
    }

    public List<Produit> listerProduits(Categorie categorie) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return produitDao.listerParCategorie(c, categorie);
        }
    }

    // ---------- Offres (EF-07, EF-08, RG-01, RG-02) ----------

    public Offre publierOffre(Utilisateur vendeur, Produit produit, BigDecimal prix,
                              EtatOffre etat, int stockInitial) throws SQLException {
        verifierRole(vendeur, Role.VENDEUR);
        if (prix == null || prix.compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperationInterditeException("Le prix doit être supérieur à 0.");
        }
        if (stockInitial < 0) {
            throw new OperationInterditeException("Le stock ne peut pas être négatif.");
        }
        try (Connection c = bd.ouvrir()) {
            Boutique boutique = chargerBoutiqueDe(c, vendeur);
            if (!boutique.peutPublier()) {
                throw new OperationInterditeException("Votre boutique doit être validée pour publier des offres (RG-01).");
            }
            if (offreDao.trouverParBoutiqueProduitEtat(c, boutique, produit, etat).isPresent()) {
                throw new OperationInterditeException("Vous avez déjà une offre " + etat + " pour ce produit (RG-02).");
            }
            Offre offre = new Offre(produit, boutique, prix, etat, stockInitial);
            c.setAutoCommit(false);
            try {
                offreDao.inserer(c, offre);
                if (stockInitial > 0) {
                    mouvementDao.inserer(c, new MouvementStock(offre, TypeMouvement.ENTREE, stockInitial, "Stock initial"));
                }
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
            Caches.viderRecherches();
            Caches.OFFRES.invalider("offres-" + produit.getId());
            return offre;
        }
    }

    public void modifierOffre(Utilisateur vendeur, Offre offre) throws SQLException {
        verifierRole(vendeur, Role.VENDEUR);
        if (offre.getPrix() == null || offre.getPrix().compareTo(BigDecimal.ZERO) <= 0) {
            throw new OperationInterditeException("Le prix doit être supérieur à 0.");
        }
        try (Connection c = bd.ouvrir()) {
            Boutique boutique = chargerBoutiqueDe(c, vendeur);
            verifierProprietaire(offre, boutique);
            if (offre.isActive() && !boutique.peutPublier()) {
                throw new OperationInterditeException("Votre boutique doit être validée pour activer une offre (RG-01).");
            }
            offreDao.modifier(c, offre);
        }
        Caches.viderRecherches();
        Caches.OFFRES.invalider("offres-" + offre.getProduit().getId());
    }

    public List<Offre> listerMesOffres(Utilisateur vendeur) throws SQLException {
        verifierRole(vendeur, Role.VENDEUR);
        try (Connection c = bd.ouvrir()) {
            List<Offre> offres = offreDao.listerParBoutique(c, chargerBoutiqueDe(c, vendeur));
            for (Offre o : offres) {
                Optional<Produit> produit = produitDao.trouverParId(c, o.getProduit().getId());
                if (produit.isPresent()) {
                    o.setProduit(produit.get());
                }
            }
            return offres;
        }
    }

    public List<Offre> listerOffresDuProduit(Produit produit) throws SQLException {
        String cle = "offres-" + produit.getId();
        List<Offre> offres = Caches.OFFRES.lire(cle);
        if (offres == null) {
            try (Connection c = bd.ouvrir()) {
                offres = offreDao.listerActivesParProduit(c, produit);
            }
            Caches.OFFRES.mettre(cle, offres);
        }
        return offres;
    }

    // ---------- Aides privées ----------

    private Boutique chargerBoutiqueDe(Connection c, Utilisateur vendeur) throws SQLException {
        Optional<Boutique> trouvee = boutiqueDao.trouverParProprietaire(c, vendeur);
        if (trouvee.isEmpty()) {
            throw new OperationInterditeException("Vous n'avez pas de boutique.");
        }
        return trouvee.get();
    }

    private void verifierProprietaire(Offre offre, Boutique boutique) {
        if (!offre.getBoutique().getId().equals(boutique.getId())) {
            throw new OperationInterditeException("Cette offre ne vous appartient pas.");
        }
    }

    private void verifierRole(Utilisateur u, Role attendu) {
        if (u == null || u.getRole() != attendu) {
            throw new OperationInterditeException("Action réservée au rôle " + attendu + ".");
        }
    }
}
