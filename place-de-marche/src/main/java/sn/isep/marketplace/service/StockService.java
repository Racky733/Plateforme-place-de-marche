package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import java.util.logging.Logger;

import sn.isep.marketplace.dao.BoutiqueDao;
import sn.isep.marketplace.dao.JdbcBoutiqueDao;
import sn.isep.marketplace.dao.JdbcMouvementStockDao;
import sn.isep.marketplace.dao.JdbcOffreDao;
import sn.isep.marketplace.dao.MouvementStockDao;
import sn.isep.marketplace.dao.OffreDao;
import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.MouvementStock;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.TypeMouvement;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.ConnexionBD;

public class StockService {

    private static final Logger LOG = Logger.getLogger(StockService.class.getName());
    private static final int ESSAIS_MAX = 3;

    private final ConnexionBD bd;
    private final OffreDao offreDao = new JdbcOffreDao();
    private final MouvementStockDao mouvementDao = new JdbcMouvementStockDao();
    private final BoutiqueDao boutiqueDao = new JdbcBoutiqueDao();

    public StockService(ConnexionBD bd) {
        this.bd = bd;
    }

    // ---------- Côté vendeur (EF-13) ----------

    public void approvisionner(Utilisateur vendeur, long offreId, int quantite, String motif) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            c.setAutoCommit(false);
            try {
                for (int essai = 1; essai <= ESSAIS_MAX; essai++) {
                    Offre o = chargerMonOffre(c, vendeur, offreId);
                    o.approvisionner(quantite);
                    if (enregistrer(c, o, TypeMouvement.ENTREE, quantite, motif)) {
                        c.commit();
                        return;
                    }
                }
                throw conflit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public void ajuster(Utilisateur vendeur, long offreId, int nouveauStockPhysique, String motif) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            c.setAutoCommit(false);
            try {
                for (int essai = 1; essai <= ESSAIS_MAX; essai++) {
                    Offre o = chargerMonOffre(c, vendeur, offreId);
                    if (nouveauStockPhysique < o.getStockReserve()) {
                        throw new OperationInterditeException("Le stock ne peut pas descendre sous les "
                                + o.getStockReserve() + " unités déjà réservées (RG-03).");
                    }
                    int difference = nouveauStockPhysique - o.getStockPhysique();
                    o.setStockPhysique(nouveauStockPhysique);
                    if (enregistrer(c, o, TypeMouvement.AJUSTEMENT, difference, motif)) {
                        c.commit();
                        return;
                    }
                }
                throw conflit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }

    public List<MouvementStock> historique(Utilisateur vendeur, long offreId) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            Offre o = chargerMonOffre(c, vendeur, offreId);
            return mouvementDao.listerParOffre(c, o);
        }
    }

    // ---------- Pour les commandes (EF-14, RG-03, RG-06, RG-07) ----------
    // Ces méthodes reçoivent la connexion de la transaction de commande : elles ne font ni commit ni rollback.

    public void reserver(Connection c, long offreId, int quantite) throws SQLException {
        for (int essai = 1; essai <= ESSAIS_MAX; essai++) {
            Offre o = chargerOffre(c, offreId);
            o.reserver(quantite);
            if (enregistrer(c, o, TypeMouvement.RESERVATION, quantite, null)) {
                return;
            }
        }
        throw conflit();
    }

    public void liberer(Connection c, long offreId, int quantite) throws SQLException {
        for (int essai = 1; essai <= ESSAIS_MAX; essai++) {
            Offre o = chargerOffre(c, offreId);
            o.liberer(quantite);
            if (enregistrer(c, o, TypeMouvement.LIBERATION, quantite, null)) {
                return;
            }
        }
        throw conflit();
    }

    public void sortir(Connection c, long offreId, int quantite) throws SQLException {
        for (int essai = 1; essai <= ESSAIS_MAX; essai++) {
            Offre o = chargerOffre(c, offreId);
            o.liberer(quantite);
            o.setStockPhysique(o.getStockPhysique() - quantite);
            if (enregistrer(c, o, TypeMouvement.SORTIE, quantite, null)) {
                return;
            }
        }
        throw conflit();
    }

    // ---------- Aides privées ----------

    private boolean enregistrer(Connection c, Offre o, TypeMouvement type, int quantite, String motif) throws SQLException {
        if (!offreDao.modifierStock(c, o)) {
            return false;
        }
        mouvementDao.inserer(c, new MouvementStock(o, type, quantite, motif));
        if (o.estSousSeuil()) {
            LOG.warning("Alerte stock : offre " + o.getId() + ", disponible " + o.getStockDisponible()
                    + " sous le seuil de " + o.getSeuilAlerte() + " (EF-15)");
        }
        return true;
    }

    private Offre chargerOffre(Connection c, long offreId) throws SQLException {
        Optional<Offre> trouvee = offreDao.trouverParId(c, offreId);
        if (trouvee.isEmpty()) {
            throw new OperationInterditeException("Offre introuvable.");
        }
        return trouvee.get();
    }

    private Offre chargerMonOffre(Connection c, Utilisateur vendeur, long offreId) throws SQLException {
        if (vendeur == null || vendeur.getRole() != Role.VENDEUR) {
            throw new OperationInterditeException("Action réservée au rôle VENDEUR.");
        }
        Offre o = chargerOffre(c, offreId);
        Optional<Boutique> boutique = boutiqueDao.trouverParProprietaire(c, vendeur);
        if (boutique.isEmpty() || !boutique.get().getId().equals(o.getBoutique().getId())) {
            throw new OperationInterditeException("Cette offre ne vous appartient pas.");
        }
        return o;
    }

    private OperationInterditeException conflit() {
        return new OperationInterditeException("Le stock a été modifié en même temps par quelqu'un d'autre. Réessayez.");
    }
}
