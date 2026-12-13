
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.Optional;

import sn.isep.marketplace.modele.Panier;

public class jdbcPanierDao implements PanierDao {

    private static final String SQL_INSERER =
        "INSERT INTO panier (utilisateur_id, date_mise_a_jour) " +
        "VALUES (?, ?)";

    private static final String SQL_PAR_ID =
        "SELECT * FROM panier WHERE id = ?";

    private static final String SQL_PAR_UTILISATEUR =
        "SELECT * FROM panier WHERE utilisateur_id = ?";

    private static final String SQL_SUPPRIMER =
        "DELETE FROM panier WHERE id = ?";


    // INSERER UN PANIER
    //@Override
    public void inserer(Connection c, Panier panier)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, panier.getUtilisateurId());

            ps.setTimestamp(2,
                Timestamp.valueOf(panier.getDateMiseAjour()));

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    panier.setId(cles.getLong(1));
                }
            }
        }
    }


    // RECHERCHER UN PANIER PAR ID
    //@Override
    public Optional<Panier> trouverParId(Connection c, long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {

            ps.setLong(1, id);

            return lireUne(ps);
        }
    }


    // RECHERCHER LE PANIER D'UN UTILISATEUR
   // @Override
    public Optional<Panier> trouverParUtilisateur(
            Connection c, long utilisateurId) throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_PAR_UTILISATEUR)) {

            ps.setLong(1, utilisateurId);

            return lireUne(ps);
        }
    }



    // LIRE UN PANIER
    private Optional<Panier> lireUne(PreparedStatement ps)
            throws SQLException {

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                Panier p = versObjet(rs);
                return Optional.of(p);
            }

            return Optional.empty();
        }
    }


    // CONVERTIR RESULTSET EN OBJET PANIER
    private Panier versObjet(ResultSet rs) throws SQLException {

        Panier p = new Panier();

        p.setId(rs.getLong("id"));
        p.setUtilisateurId(rs.getLong("utilisateur_id"));

        Timestamp date = rs.getTimestamp("date_mise_a_jour");

        if (date != null) {
            p.setDateMiseAjour(date.toLocalDateTime());
        }

        return p;
    }
}
