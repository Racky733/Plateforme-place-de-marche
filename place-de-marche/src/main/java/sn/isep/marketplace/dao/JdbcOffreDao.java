package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.EtatOffre;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.Produit;

public class JdbcOffreDao implements OffreDao {
    private static final String SQL_INSERER =
        "INSERT INTO offre (produit_id, boutique_id, prix, etat, stock_physique, stock_reserve, seuil_alerte, active) "
      + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM offre WHERE id = ?";
    private static final String SQL_PAR_BOUTIQUE_PRODUIT_ETAT =
        "SELECT * FROM offre WHERE boutique_id = ? AND produit_id = ? AND etat = ?";
    private static final String SQL_ACTIVES_PAR_PRODUIT =
        "SELECT * FROM offre WHERE produit_id = ? AND active = TRUE ORDER BY prix LIMIT 50";
    private static final String SQL_PAR_BOUTIQUE =
        "SELECT * FROM offre WHERE boutique_id = ? ORDER BY id LIMIT 50";
    private static final String SQL_MODIFIER =
        "UPDATE offre SET prix = ?, seuil_alerte = ?, active = ? WHERE id = ?";
    private static final String SQL_DESACTIVER_PAR_BOUTIQUE =
        "UPDATE offre SET active = FALSE WHERE boutique_id = ?";
    private static final String SQL_MODIFIER_STOCK =
        "UPDATE offre SET stock_physique = ?, stock_reserve = ?, version = version + 1 "
      + "WHERE id = ? AND version = ?";

    @Override
    public void inserer(Connection c, Offre o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, o.getProduit().getId());
            ps.setLong(2, o.getBoutique().getId());
            ps.setBigDecimal(3, o.getPrix());
            ps.setString(4, o.getEtat().name());
            ps.setInt(5, o.getStockPhysique());
            ps.setInt(6, o.getStockReserve());
            ps.setInt(7, o.getSeuilAlerte());
            ps.setBoolean(8, o.isActive());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    o.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Offre> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            return lireUne(ps);
        }
    }

    @Override
    public Optional<Offre> trouverParBoutiqueProduitEtat(Connection c, Boutique b, Produit p, EtatOffre etat) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_BOUTIQUE_PRODUIT_ETAT)) {
            ps.setLong(1, b.getId());
            ps.setLong(2, p.getId());
            ps.setString(3, etat.name());
            return lireUne(ps);
        }
    }

    @Override
    public List<Offre> listerActivesParProduit(Connection c, Produit p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_ACTIVES_PAR_PRODUIT)) {
            ps.setLong(1, p.getId());
            return lirePlusieurs(ps);
        }
    }

    @Override
    public List<Offre> listerParBoutique(Connection c, Boutique b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_BOUTIQUE)) {
            ps.setLong(1, b.getId());
            return lirePlusieurs(ps);
        }
    }

    @Override
    public void modifier(Connection c, Offre o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER)) {
            ps.setBigDecimal(1, o.getPrix());
            ps.setInt(2, o.getSeuilAlerte());
            ps.setBoolean(3, o.isActive());
            ps.setLong(4, o.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public void desactiverToutesLesOffres(Connection c, Boutique b) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_DESACTIVER_PAR_BOUTIQUE)) {
            ps.setLong(1, b.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public boolean modifierStock(Connection c, Offre o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER_STOCK)) {
            ps.setInt(1, o.getStockPhysique());
            ps.setInt(2, o.getStockReserve());
            ps.setLong(3, o.getId());
            ps.setInt(4, o.getVersion());
            int lignesModifiees = ps.executeUpdate();
            if (lignesModifiees == 1) {
                o.setVersion(o.getVersion() + 1);
                return true;
            }
            return false;
        }
    }

    private Optional<Offre> lireUne(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }
            return Optional.empty();
        }
    }

    private List<Offre> lirePlusieurs(PreparedStatement ps) throws SQLException {
        List<Offre> offres = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                offres.add(versObjet(rs));
            }
        }
        return offres;
    }

    private Offre versObjet(ResultSet rs) throws SQLException {
        Offre o = new Offre();
        o.setId(rs.getLong("id"));

        Produit produit = new Produit();
        produit.setId(rs.getLong("produit_id"));
        o.setProduit(produit);

        Boutique boutique = new Boutique();
        boutique.setId(rs.getLong("boutique_id"));
        o.setBoutique(boutique);

        o.setPrix(rs.getBigDecimal("prix"));
        o.setEtat(EtatOffre.valueOf(rs.getString("etat")));
        o.setStockPhysique(rs.getInt("stock_physique"));
        o.setStockReserve(rs.getInt("stock_reserve"));
        o.setSeuilAlerte(rs.getInt("seuil_alerte"));
        o.setActive(rs.getBoolean("active"));
        o.setVersion(rs.getInt("version"));
        return o;
    }
}
