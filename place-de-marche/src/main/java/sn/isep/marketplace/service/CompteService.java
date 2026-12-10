package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.dao.AdresseDao;
import sn.isep.marketplace.dao.JdbcAdresseDao;
import sn.isep.marketplace.dao.JdbcUtilisateurDao;
import sn.isep.marketplace.dao.UtilisateurDao;
import sn.isep.marketplace.modele.Adresse;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.ConnexionBD;
import sn.isep.marketplace.util.MotDePasse;

public class CompteService {

    private final ConnexionBD bd;
    private final UtilisateurDao utilisateurDao = new JdbcUtilisateurDao();
    private final AdresseDao adresseDao = new JdbcAdresseDao();

    public CompteService(ConnexionBD bd) {
        this.bd = bd;
    }

    public Utilisateur inscrire(String nom, String email, String motDePasse, String telephone) throws SQLException {
        if (nom == null || nom.isBlank()) {
            throw new OperationInterditeException("Le nom est obligatoire.");
        }
        if (email == null || !email.contains("@")) {
            throw new OperationInterditeException("L'adresse e-mail n'est pas valide.");
        }
        if (motDePasse == null || motDePasse.length() < 8) {
            throw new OperationInterditeException("Le mot de passe doit contenir au moins 8 caractères.");
        }

        try (Connection c = bd.ouvrir()) {
            if (utilisateurDao.trouverParEmail(c, email).isPresent()) {
                throw new OperationInterditeException("Cet e-mail est déjà utilisé.");
            }
            Utilisateur u = new Utilisateur();
            u.setNom(nom);
            u.setEmail(email);
            u.setTelephone(telephone);
            u.setRole(Role.CLIENT);
            String sel = MotDePasse.genererSel();
            u.setSel(sel);
            u.setMotDePasseHash(MotDePasse.hacher(motDePasse, sel));
            utilisateurDao.inserer(c, u);
            return u;
        }
    }

    public Utilisateur connecter(String email, String motDePasse) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            Optional<Utilisateur> trouve = utilisateurDao.trouverParEmail(c, email);
            if (trouve.isEmpty()) {
                throw new OperationInterditeException("E-mail ou mot de passe incorrect.");
            }
            Utilisateur u = trouve.get();
            if (!MotDePasse.verifier(motDePasse, u.getSel(), u.getMotDePasseHash())) {
                throw new OperationInterditeException("E-mail ou mot de passe incorrect.");
            }
            return u;
        }
    }

    public void ajouterAdresse(Utilisateur client, Adresse adresse) throws SQLException {
        adresse.setUtilisateur(client);
        try (Connection c = bd.ouvrir()) {
            if (adresseDao.listerParUtilisateur(c, client).isEmpty()) {
                adresse.setParDefaut(true);
            }
            adresseDao.inserer(c, adresse);
        }
    }

    public List<Adresse> listerAdresses(Utilisateur client) throws SQLException {
        try (Connection c = bd.ouvrir()) {
            return adresseDao.listerParUtilisateur(c, client);
        }
    }

    public void definirAdresseParDefaut(Utilisateur client, Adresse adresse) throws SQLException {
        if (!adresse.getUtilisateur().getId().equals(client.getId())) {
            throw new OperationInterditeException("Cette adresse ne vous appartient pas.");
        }
        try (Connection c = bd.ouvrir()) {
            c.setAutoCommit(false);
            try {
                adresseDao.retirerParDefaut(c, client);
                adresse.setParDefaut(true);
                adresseDao.modifier(c, adresse);
                c.commit();
            } catch (SQLException | RuntimeException e) {
                c.rollback();
                throw e;
            }
        }
    }
}
