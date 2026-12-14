
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Livraison;
import sn.isep.marketplace.modele.StatutLivraison;

public class jdbcLivraisonDao implements LivraisonDao {

    private static final String SQL_INSERER =
        "INSERT INTO livraison (sous_commande_id, livreur_id, statut) " +
        "VALUES (?, ?, ?)";

    private static final String SQL_PAR_ID =
        "SELECT * FROM livraison WHERE id = ?";

    private static final String SQL_PAR_SOUS_COMMANDE =
        "SELECT * FROM livraison WHERE sous_commande_id = ?";

    private static final String SQL_PAR_LIVREUR =
        "SELECT * FROM livraison WHERE livreur_id = ?";

    private static final String SQL_MODIFIER_STATUT =
        "UPDATE livraison SET statut = ? WHERE id = ?";

    private static final String SQL_SUPPRIMER =
        "DELETE FROM livraison WHERE id = ?";


    // INSERER UNE LIVRAISON
    //@Override
    public void inserer(Connection c, Livraison l)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, l.getSousCommandeId());
        //   ps.setLong(2, l.getLivreurId());
            ps.setString(3, l.getStatut().name());

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    l.setId(cles.getLong(1));
                }
            }
        }
    }


    // RECHERCHER UNE LIVRAISON PAR ID
    //@Override
    public Optional<Livraison> trouverParId(
            Connection c, long id) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {

            ps.setLong(1, id);

            return lireUne(ps);
        }
    }


    // LISTER LES LIVRAISONS D'UNE SOUS-COMMANDE
    //@Override
    public List<Livraison> listerParSousCommande(
            Connection c, long sousCommandeId)
            throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_PAR_SOUS_COMMANDE)) {

            ps.setLong(1, sousCommandeId);

            return lirePlusieurs(ps);
        }
    }


    // LISTER LES LIVRAISONS D'UN LIVREUR
    //@Override
    public List<Livraison> listerParLivreur(
            Connection c, long livreurId)
            throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_PAR_LIVREUR)) {

            ps.setLong(1, livreurId);

            return lirePlusieurs(ps);
        }
    }


    // MODIFIER LE STATUT D'UNE LIVRAISON
    //@Override
    public void modifierStatut(
            Connection c, long id, StatutLivraison s)
            throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_MODIFIER_STATUT)) {

            ps.setString(1, s.name());
            ps.setLong(2, id);

            ps.executeUpdate();
        }
    }


    // SUPPRIMER UNE LIVRAISON
    //@Override
    public void supprimer(Connection c, long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_SUPPRIMER)) {

            ps.setLong(1, id);

            ps.executeUpdate();
        }
    }


    // LIRE UNE LIVRAISON
    private Optional<Livraison> lireUne(PreparedStatement ps)
            throws SQLException {

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }

            return Optional.empty();
        }
    }


    // LIRE PLUSIEURS LIVRAISONS
    private List<Livraison> lirePlusieurs(PreparedStatement ps)
            throws SQLException {

        List<Livraison> livraisons = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                livraisons.add(versObjet(rs));
            }
        }

        return livraisons;
    }


    // CONVERTIR RESULTSET EN OBJET LIVRAISON
    private Livraison versObjet(ResultSet rs) throws SQLException {

        Livraison l = new Livraison();

        l.setId(rs.getLong("id"));

        l.setSousCommandeId(
            rs.getLong("sous_commande_id")
        );

/*    l.setLivreurId(
            rs.getLong("livreur_id")
        );
*/
        l.setStatut(
            StatutLivraison.valueOf(rs.getString("statut"))
        );

        return l;
    }
}
