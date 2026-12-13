package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.dao.BoutiqueDao;
import sn.isep.marketplace.dao.JdbcBoutiqueDao;
import sn.isep.marketplace.dao.JdbcOffreDao;
import sn.isep.marketplace.dao.JdbcUtilisateurDao;
import sn.isep.marketplace.dao.OffreDao;
import sn.isep.marketplace.dao.UtilisateurDao;
import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.Caches;
import sn.isep.marketplace.util.ConnexionBD;

public class BoutiqueService {

    private final ConnexionBD bd;
    private final BoutiqueDao boutiqueDao = new JdbcBoutiqueDao();
    private final UtilisateurDao utilisateurDao = new JdbcUtilisateurDao();
    private final OffreDao offreDao = new JdbcOffreDao();

    public BoutiqueService(ConnexionBD bd) {
        this.bd = bd;
    }

    public Boutique demanderOuverture(Utilisateur demandeur, String nom, String description,
                                      String coordonneesReversement) throws SQLException {
        if (nom == null || nom.isBlank()) {
            throw new OperationInterditeException("Le nom de la boutique est obligatoire.");
        }
        if (coordonneesReversement == null || coordonneesReversement.isBlank()) {
            throw new OperationInterditeException("Les coordonnées de reversement sont obligatoires.");
        }
        try (Connection c = bd.ouvrir()) {
            if (boutiqueDao.trouverParProprietaire(c, demandeur).isPresent()) {
                throw new OperationInterditeException("Vous avez déjà une boutique.");
            }
            Boutique b = new Boutique(demandeur, nom, description, coordonneesReversement);
            boutiqueDao.inserer(c, b);
            return b;
        }
    }

    public Optional<Boutique> trouverBoutiqueDe(Utilisateur vendeur) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return boutiqueDao.trouverParProprietaire(c, vendeur);
        }
    }

    public List<Boutique> listerDemandesEnAttente(Utilisateur admin) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            return boutiqueDao.listerParStatut(c, StatutBoutique.EN_ATTENTE);
        }
    }

    public List<Boutique> listerBoutiques(Utilisateur admin, StatutBoutique statut) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            return boutiqueDao.listerParStatut(c, statut);
        }
    }

    public void valider(Utilisateur admin, long boutiqueId) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            Boutique b = chargerBoutique(c, boutiqueId);
            b.valider();
            c.setAutoCommit(false);
            try {
                boutiqueDao.modifierStatut(c, b.getId(), b.getStatut());
                utilisateurDao.modifierRole(c, b.getProprietaire().getId(), Role.VENDEUR);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        Caches.viderRecherches();       // le résultat des recherches change (offres visibles ou non)
        Caches.OFFRES.vider();
    }

    public void rejeter(Utilisateur admin, long boutiqueId) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            Boutique b = chargerBoutique(c, boutiqueId);
            b.rejeter();
            boutiqueDao.modifierStatut(c, b.getId(), b.getStatut());
        }
    }

    public void suspendre(Utilisateur admin, long boutiqueId) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            Boutique b = chargerBoutique(c, boutiqueId);
            b.suspendre();
            c.setAutoCommit(false);
            try {
                boutiqueDao.modifierStatut(c, b.getId(), b.getStatut());
                offreDao.desactiverToutesLesOffres(c, b);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
        Caches.viderRecherches();       // le résultat des recherches change (offres visibles ou non)
        Caches.OFFRES.vider();
    }

    public void reactiver(Utilisateur admin, long boutiqueId) throws SQLException {
        verifierAdmin(admin);
        try (Connection c = bd.ouvrir()) {
            Boutique b = chargerBoutique(c, boutiqueId);
            b.reactiver();
            boutiqueDao.modifierStatut(c, b.getId(), b.getStatut());
        }
        Caches.viderRecherches();       // le résultat des recherches change (offres visibles ou non)
        Caches.OFFRES.vider();
    }

    private Boutique chargerBoutique(Connection c, long boutiqueId) throws SQLException {
        Optional<Boutique> trouvee = boutiqueDao.trouverParId(c, boutiqueId);
        if (trouvee.isEmpty()) {
            throw new OperationInterditeException("Boutique introuvable.");
        }
        return trouvee.get();
    }

    private void verifierAdmin(Utilisateur u) {
        if (u == null || u.getRole() != Role.ADMIN) {
            throw new OperationInterditeException("Action réservée à l'administrateur.");
        }
    }
}
