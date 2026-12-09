package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marketplace.modele.AttributProduit;
import sn.isep.marketplace.modele.Produit;

public class JdbcAttributProduitDao implements AttributProduitDao {
    private static final String SQL_INSERER = "INSERT INTO attribut_produit (produit_id, nom, valeur) VALUES (?, ?, ?)";
    private static final String SQL_PAR_PRODUIT = "SELECT * FROM attribut_produit WHERE produit_id = ? ORDER BY nom";
    private static final String SQL_SUPPRIMER = "DELETE FROM attribut_produit WHERE id = ?";

    @Override
    public void inserer(Connection c, AttributProduit a) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, a.getProduit().getId());
            ps.setString(2, a.getNom());
            ps.setString(3, a.getValeur());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    a.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public List<AttributProduit> listerParProduit(Connection c, Produit p) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_PRODUIT)) {
            ps.setLong(1, p.getId());
            List<AttributProduit> attributs = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    AttributProduit a = new AttributProduit();
                    a.setId(rs.getLong("id"));
                    a.setProduit(p);
                    a.setNom(rs.getString("nom"));
                    a.setValeur(rs.getString("valeur"));
                    attributs.add(a);
                }
            }
            return attributs;
        }
    }

    @Override
    public void supprimer(Connection c, long id) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_SUPPRIMER)) {
            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }
}
