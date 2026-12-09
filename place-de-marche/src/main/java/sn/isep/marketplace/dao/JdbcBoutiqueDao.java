package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;

public class JdbcBoutiqueDao implements BoutiqueDao {

    private static final String SQL_INSERER =
        "INSERT INTO boutique (utilisateur_id, nom, description, coordonnees_reversement, statut, taux_commission) "
      + "VALUES (?, ?, ?, ?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM boutique WHERE id = ?";
    private static final String SQL_PAR_PROPRIETAIRE = "SELECT * FROM boutique WHERE utilisateur_id = ?";
    private static final String SQL_PAR_STATUT = "SELECT * FROM boutique WHERE statut = ? ORDER BY date_creation";
    private static final String SQL_MODIFIER_STATUT = "UPDATE boutique SET statut = ? WHERE id = ?";

    @Override
    public void inserer(Connection c, Boutique b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, b.getProprietaire().getId());
            ps.setString(2, b.getNom());
            ps.setString(3, b.getDescription());
            ps.setString(4, b.getCoordonneesReversement());
            ps.setString(5, b.getStatut().name());
            if (b.getTauxCommission() == null) {
                ps.setNull(6, Types.DECIMAL);
            } else {
                ps.setBigDecimal(6, b.getTauxCommission());
            }
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    b.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Boutique> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            return lireUne(ps);
        }
    }

    @Override
    public Optional<Boutique> trouverParProprietaire(Connection c, Utilisateur proprietaire) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_PROPRIETAIRE)) {
            ps.setLong(1, proprietaire.getId());
            return lireUne(ps);
        }
    }

    @Override
    public List<Boutique> listerParStatut(Connection c, StatutBoutique statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_STATUT)) {
            ps.setString(1, statut.name());
            return lirePlusieurs(ps);
        }
    }

    @Override
    public void modifierStatut(Connection c, long id, StatutBoutique statut) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER_STATUT)) {
            ps.setString(1, statut.name());
            ps.setLong(2, id);
            ps.executeUpdate();
        }
    }

    private Optional<Boutique> lireUne(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }
            return Optional.empty();
        }
    }

    private List<Boutique> lirePlusieurs(PreparedStatement ps) throws SQLException {
        List<Boutique> boutiques = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                boutiques.add(versObjet(rs));
            }
        }
        return boutiques;
    }

    private Boutique versObjet(ResultSet rs) throws SQLException {
        Boutique b = new Boutique();
        b.setId(rs.getLong("id"));

        Utilisateur proprietaire = new Utilisateur();
        proprietaire.setId(rs.getLong("utilisateur_id"));
        b.setProprietaire(proprietaire);

        b.setNom(rs.getString("nom"));
        b.setDescription(rs.getString("description"));
        b.setCoordonneesReversement(rs.getString("coordonnees_reversement"));
        b.setStatut(StatutBoutique.valueOf(rs.getString("statut")));
        b.setTauxCommission(rs.getBigDecimal("taux_commission"));
        Timestamp date = rs.getTimestamp("date_creation");
        if (date != null) {
            b.setDateCreation(date.toLocalDateTime());
        }
        return b;
    }
}
