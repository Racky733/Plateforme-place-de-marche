package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.Produit;

public class JdbcProduitDao implements ProduitDao {
    private static final String SQL_INSERER = "INSERT INTO produit (categorie_id, nom, description, marque) VALUES (?, ?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM produit WHERE id = ?";
    private static final String SQL_PAR_CATEGORIE = "SELECT * FROM produit WHERE categorie_id = ? ORDER BY nom LIMIT 50";
    private static final String SQL_PAR_NOM = "SELECT * FROM produit WHERE nom LIKE ? ORDER BY nom LIMIT 50";
    // Pagination classique : MySQL lit (et jette) toutes les lignes avant OFFSET -> de plus en plus lent
    private static final String SQL_PAGE_OFFSET = "SELECT * FROM produit ORDER BY id DESC LIMIT ? OFFSET ?";
    // Pagination par curseur (keyset) : on repart du dernier id vu -> même vitesse à la page 1 et à la page 400
    private static final String SQL_PAGE_KEYSET = "SELECT * FROM produit WHERE id < ? ORDER BY id DESC LIMIT ?";
    private static final String SQL_MODIFIER = "UPDATE produit SET categorie_id = ?, nom = ?, description = ?, marque = ? WHERE id = ?";

    @Override
    public void inserer(Connection c, Produit p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, p.getCategorie().getId());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getMarque());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Produit> trouverParId(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {
            ps.setLong(1, id);
            return lireUn(ps);
        }
    }

    @Override
    public List<Produit> listerParCategorie(Connection c, Categorie categorie) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_CATEGORIE)) {
            ps.setLong(1, categorie.getId());
            return lirePlusieurs(ps);
        }
    }

    @Override
    public List<Produit> rechercherParNom(Connection c, String nom) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_NOM)) {
            ps.setString(1, "%" + nom + "%");
            return lirePlusieurs(ps);
        }
    }

    @Override
    public void modifier(Connection c, Produit p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER)) {
            ps.setLong(1, p.getCategorie().getId());
            ps.setString(2, p.getNom());
            ps.setString(3, p.getDescription());
            ps.setString(4, p.getMarque());
            ps.setLong(5, p.getId());
            ps.executeUpdate();
        }
    }

    @Override
    public List<Produit> listerPage(Connection c, int page, int taille) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAGE_OFFSET)) {
            ps.setInt(1, taille);
            ps.setInt(2, (page - 1) * taille);
            return lirePlusieurs(ps);
        }
    }

    // Première page : dernierId = Long.MAX_VALUE ; page suivante : l'id du dernier produit affiché
    @Override
    public List<Produit> listerApres(Connection c, long dernierId, int taille) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAGE_KEYSET)) {
            ps.setLong(1, dernierId);
            ps.setInt(2, taille);
            return lirePlusieurs(ps);
        }
    }

    private Optional<Produit> lireUn(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }
            return Optional.empty();
        }
    }

    private List<Produit> lirePlusieurs(PreparedStatement ps) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                produits.add(versObjet(rs));
            }
        }
        return produits;
    }

    private Produit versObjet(ResultSet rs) throws SQLException {
        Produit p = new Produit();
        p.setId(rs.getLong("id"));

        Categorie categorie = new Categorie();
        categorie.setId(rs.getLong("categorie_id"));
        p.setCategorie(categorie);

        p.setNom(rs.getString("nom"));
        p.setDescription(rs.getString("description"));
        p.setMarque(rs.getString("marque"));
        Timestamp date = rs.getTimestamp("date_creation");
        if (date != null) {
            p.setDateCreation(date.toLocalDateTime());
        }
        return p;
    }
}
