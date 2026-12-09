package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Types;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Categorie;

public class JdbcCategorieDao implements CategorieDao {
    private static final String SQL_INSERER = "INSERT INTO categorie (nom, parent_id, taux_commission) VALUES (?, ?, ?)";
    private static final String SQL_PAR_ID = "SELECT * FROM categorie WHERE id = ?";
    private static final String SQL_LISTER_TOUTES ="SELECT * FROM categorie ORDER BY nom";
    private static final String SQL_SOUS_CATEGORIE ="SELECT * FROM categorie WHERE parent_id = ? ORDER BY nom";
    private static final String SQL_MODIFIER_CATEGORIE = "UPDATE categorie SET nom = ?, parent_id = ?, taux_commission = ? WHERE id = ?";

    @Override
    public void inserer(Connection c , Categorie categorie) throws SQLException{
        try(PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)){
            ps.setString(1,categorie.getNom());
            if (categorie.getParent() == null){
                ps.setNull(2, Types.BIGINT);
            }else{
                ps.setLong(2,categorie.getParent().getId());
            }
            if (categorie.getTauxCommission() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, categorie.getTauxCommission());
            }
            ps.executeUpdate();
            try(ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    categorie.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public Optional<Categorie> trouverParId(Connection c, long id) throws SQLException{
        try(PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)){
            ps.setLong(1, id);
            return lireUne(ps);
        }
    }

    @Override
    public List<Categorie> listerToutes(Connection c) throws SQLException{
        try(PreparedStatement ps = c.prepareStatement(SQL_LISTER_TOUTES)){
            return lirePlusieurs(ps);
        }
    }
    
    @Override
    public List<Categorie> listerSousCategories(Connection c, Categorie parent) throws SQLException{
        try(PreparedStatement ps = c.prepareStatement(SQL_SOUS_CATEGORIE)){
            ps.setLong(1, parent.getId());
            return lirePlusieurs(ps);
        }
    }

    @Override
    public void modifier(Connection c, Categorie categorie) throws SQLException{
        try(PreparedStatement ps = c.prepareStatement(SQL_MODIFIER_CATEGORIE)){
            ps.setString(1, categorie.getNom());
           if (categorie.getParent() == null) {
                ps.setNull(2, Types.BIGINT);
            } else {
                ps.setLong(2, categorie.getParent().getId());
            }
            if (categorie.getTauxCommission() == null) {
                ps.setNull(3, Types.DECIMAL);
            } else {
                ps.setBigDecimal(3, categorie.getTauxCommission());
            }
            ps.setLong(4, categorie.getId());
            ps.executeUpdate();
        }
    }

    private Optional<Categorie> lireUne(PreparedStatement ps) throws SQLException {
        try (ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }
            return Optional.empty();
        }
    }

    private List<Categorie> lirePlusieurs(PreparedStatement ps) throws SQLException {
        List<Categorie> categories = new ArrayList<>();
        try (ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                categories.add(versObjet(rs));
            }
        }
        return categories;
    }

    private Categorie versObjet(ResultSet rs) throws SQLException {
        Categorie categorie = new Categorie();
        categorie.setId(rs.getLong("id"));
        categorie.setNom(rs.getString("nom"));
        categorie.setTauxCommission(rs.getBigDecimal("taux_commission"));

        long parentId = rs.getLong("parent_id");
        if (!rs.wasNull()) {
            Categorie parent = new Categorie();
            parent.setId(parentId);
            categorie.setParent(parent);
        }
        return categorie;
    }
}
