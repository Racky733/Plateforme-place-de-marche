package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Adresse;
import sn.isep.marketplace.modele.Utilisateur;

public class JdbcAdresseDao implements AdresseDao {
    private static final String SQL_INSERER =
        "INSERT INTO adresse (utilisateur_id, libelle, rue, ville, pays, telephone, par_defaut) VALUES (?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM adresse WHERE id = ?";
    private static final String SQL_PAR_UTILISATEUR =
        "SELECT * FROM adresse WHERE utilisateur_id = ? ORDER BY par_defaut DESC, id";
    private static final String SQL_MODIFIER =
        "UPDATE adresse SET libelle = ?, rue = ?, ville = ?, pays = ?, telephone = ?, par_defaut = ? WHERE id = ?";
    private static final String SQL_SUPPRIMER = "DELETE FROM adresse WHERE id = ?";
    private static final String SQL_RETIRER_PAR_DEFAUT = "UPDATE adresse SET par_defaut = FALSE WHERE utilisateur_id = ?";

    @Override
    public void inserer(Connection c, Adresse a) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getUtilisateur().getId());
            ps.setString(2, a.getLibelle());
            ps.setString(3, a.getRue());
            ps.setString(4, a.getVille());
            ps.setString(5, a.getPays());
            ps.setString(6, a.getTelephone());
            ps.setBoolean(7, a.isParDefaut());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    a.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Adresse> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(versObjet(rs));
                }
                return Optional.empty();
            }
        }
    }

    @Override
    public List<Adresse> listerParUtilisateur(Connection c, Utilisateur u) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_UTILISATEUR)) {
            ps.setLong(1, u.getId());
            List<Adresse> adresses = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    adresses.add(versObjet(rs));
                }
            }
            return adresses;
        }
    }

    @Override
    public void modifier(Connection c, Adresse a) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER)) {
            ps.setString(1, a.getLibelle());
            ps.setString(2, a.getRue());
            ps.setString(3, a.getVille());
            ps.setString(4, a.getPays());
            ps.setString(5, a.getTelephone());
            ps.setBoolean(6, a.isParDefaut());
            ps.setLong(7, a.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void supprimer(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_SUPPRIMER)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }

    @Override
    public void retirerParDefaut(Connection c, Utilisateur u) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_RETIRER_PAR_DEFAUT)) {
            ps.setLong(1, u.getId());
            ps.executeUpdate();
        }
    }

    private Adresse versObjet(ResultSet rs) throws SQLException {
        Adresse a = new Adresse();
        a.setId(rs.getLong("id"));

        Utilisateur utilisateur = new Utilisateur();
        utilisateur.setId(rs.getLong("utilisateur_id"));
        a.setUtilisateur(utilisateur);

        a.setLibelle(rs.getString("libelle"));
        a.setRue(rs.getString("rue"));
        a.setVille(rs.getString("ville"));
        a.setPays(rs.getString("pays"));
        a.setTelephone(rs.getString("telephone"));
        a.setParDefaut(rs.getBoolean("par_defaut"));
        return a;
    }
}
