package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.Utilisateur;

public class JdbcUtilisateurDao implements UtilisateurDao {

    private static final String SQL_INSERER =
        "INSERT INTO utilisateur (nom, email, mot_de_passe_hash, sel, telephone, role) "
      + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM utilisateur WHERE id = ?";
    private static final String SQL_PAR_EMAIL = "SELECT * FROM utilisateur WHERE email = ?";
    private static final String SQL_MODIFIER_ROLE = "UPDATE utilisateur SET role = ? WHERE id = ?";

    @Override
    public void inserer(Connection c, Utilisateur u) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, u.getNom());
            ps.setString(2, u.getEmail());
            ps.setString(3, u.getMotDePasseHash());
            ps.setString(4, u.getSel());
            ps.setString(5, u.getTelephone());
            ps.setString(6, u.getRole().name());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    u.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Utilisateur> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            return lireUn(ps);
        }
    }

    @Override
    public Optional<Utilisateur> trouverParEmail(Connection c, String email) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_EMAIL)) {
            ps.setString(1, email);
            return lireUn(ps);
        }
    }

    @Override
    public void modifierRole(Connection c, long id, Role role) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER_ROLE)) {
            ps.setString(1, role.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private Optional<Utilisateur> lireUn(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }
            return Optional.empty();
        }
    }

    private Utilisateur versObjet(ResultSet rs) throws SQLException {
        Utilisateur u = new Utilisateur();
        u.setId(rs.getLong("id"));
        u.setNom(rs.getString("nom"));
        u.setEmail(rs.getString("email"));
        u.setMotDePasseHash(rs.getString("mot_de_passe_hash"));
        u.setSel(rs.getString("sel"));
        u.setTelephone(rs.getString("telephone"));
        u.setRole(Role.valueOf(rs.getString("role")));
        Timestamp date = rs.getTimestamp("date_inscription");
        if (date != null) {
            u.setDateInscription(date.toLocalDateTime());
        }
        return u;
    }
}
