package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marketplace.modele.MouvementStock;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.TypeMouvement;

public class JdbcMouvementStockDao implements MouvementStockDao {
    private static final String SQL_INSERER = "INSERT INTO mouvement_stock (offre_id, type, quantite, motif) VALUES (?, ?, ?, ?)";
    private static final String SQL_PAR_OFFRE = "SELECT * FROM mouvement_stock WHERE offre_id = ? ORDER BY date_mouvement DESC, id DESC LIMIT 50";

    @Override
    public void inserer(Connection c, MouvementStock m) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {
            ps.setLong(1, m.getOffre().getId());
            ps.setString(2, m.getType().name());
            ps.setInt(3, m.getQuantite());
            ps.setString(4, m.getMotif());
            ps.executeUpdate();
            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    m.setId(cles.getLong(1));
                }
            }
        }
    }

    @Override
    public List<MouvementStock> listerParOffre(Connection c, Offre o) throws SQLException {
        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_OFFRE)) {
            ps.setLong(1, o.getId());
            List<MouvementStock> mouvements = new ArrayList<>();
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    mouvements.add(versObjet(rs));
                }
            }
            return mouvements;
        }
    }

    private MouvementStock versObjet(ResultSet rs) throws SQLException {
        MouvementStock m = new MouvementStock();
        m.setId(rs.getLong("id"));

        Offre offre = new Offre();
        offre.setId(rs.getLong("offre_id"));
        m.setOffre(offre);

        m.setType(TypeMouvement.valueOf(rs.getString("type")));
        m.setQuantite(rs.getInt("quantite"));
        m.setMotif(rs.getString("motif"));
        Timestamp date = rs.getTimestamp("date_mouvement");
        if (date != null) {
            m.setDateMouvement(date.toLocalDateTime());
        }
        return m;
    }
}