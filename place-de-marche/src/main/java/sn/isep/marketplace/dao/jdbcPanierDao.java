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

import sn.isep.marketplace.modele.Panier;
//import sn.isep.marketplace.modele.StatutPanier;

public class jdbcPanierDao {
    


    private static final String SQL_INSERER =
        "INSERT INTO panier (numero, utilisateur_id, adresse_id, " +
        "date_creation, date_expiration, statut, montant) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_PAR_ID =
        "SELECT * FROM panier WHERE id = ?";

    private static final String SQL_PAR_UTILISATEUR =
        "SELECT * FROM panier WHERE utilisateur_id = ? ORDER BY date_creation DESC";

    private static final String SQL_MODIFIER =
        "UPDATE panier SET numero = ?, utilisateur_id = ?, " +
        "adresse_id = ?, date_expiration = ?, statut = ?, montant = ? " +
        "WHERE id = ?";

    private static final String SQL_MODIFIER_STATUT =
        "UPDATE Panier SET statut = ? WHERE id = ?";

    private static final String SQL_SUPPRIMER =
        "DELETE FROM Panier WHERE id = ?";


    // INSERER UNE Panier
   // @Override
    public void inserer(Connection c, Panier p) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(2, p.getUtilisateurId());

            ps.setTimestamp(4, Timestamp.valueOf(p.getDateMiseAjour()));

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    p.setId(cles.getLong(1));
                }
            }
        }
    }






    // MODIFIER UNE Panier
    //@Override
    public void modifier(Connection c, Panier Panier)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER)) {
            ps.setLong(2, Panier.getUtilisateurId());
            ps.setLong(7, Panier.getId());
            ps.executeUpdate();
        }
    }



    // CONVERTIR RESULTSET EN OBJET Panier
    private Panier versObjet(ResultSet rs) throws SQLException {

        Panier p = new Panier();

        p.setId(rs.getLong("id"));
        p.setUtilisateurId(rs.getLong("utilisateur_id"));

        Timestamp miseAjour = rs.getTimestamp("date_mise_a_jour");
        if (miseAjour != null) {
            p.setDateMiseAjour
            (miseAjour.toLocalDateTime());
        }

        return p;
    }
}



