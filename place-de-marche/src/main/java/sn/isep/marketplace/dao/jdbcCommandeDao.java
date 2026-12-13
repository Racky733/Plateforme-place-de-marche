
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

import sn.isep.marketplace.modele.Commande;
import sn.isep.marketplace.modele.StatutCommande;

public class jdbcCommandeDao implements CommandeDao {

    private static final String SQL_INSERER =
        "INSERT INTO commande (numero, utilisateur_id, adresse_id, " +
        "date_creation, date_expiration, statut, montant) " +
        "VALUES (?, ?, ?, ?, ?, ?, ?)";

    private static final String SQL_PAR_ID =
        "SELECT * FROM commande WHERE id = ?";

    private static final String SQL_PAR_UTILISATEUR =
        "SELECT * FROM commande WHERE utilisateur_id = ? ORDER BY date_creation DESC";

    private static final String SQL_MODIFIER =
        "UPDATE commande SET numero = ?, utilisateur_id = ?, " +
        "adresse_id = ?, date_expiration = ?, statut = ?, montant = ? " +
        "WHERE id = ?";

    private static final String SQL_MODIFIER_STATUT =
        "UPDATE commande SET statut = ? WHERE id = ?";

    private static final String SQL_SUPPRIMER =
        "DELETE FROM commande WHERE id = ?";


    // INSERER UNE COMMANDE
    @Override
    public void inserer(Connection c, Commande commande) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERER, Statement.RETURN_GENERATED_KEYS)) {

            ps.setString(1, commande.getNumero());
            ps.setLong(2, commande.getUtilisateurId());
            ps.setLong(3, commande.getAdresseId());

            ps.setTimestamp(4, Timestamp.valueOf(commande.getDateCreation()));

            if (commande.getDateExpiration() != null) {
                ps.setTimestamp(5,
                    Timestamp.valueOf(commande.getDateExpiration()));
            } else {
                ps.setTimestamp(5, null);
            }

            ps.setString(6, commande.getStatutCommande().name());
            ps.setLong(7, commande.getMontant());

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    commande.setId(cles.getLong(1));
                }
            }
        }
    }


    // RECHERCHER UNE COMMANDE PAR SON ID
    @Override
    public Optional<Commande> trouverParId(Connection c, long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {

            ps.setLong(1, id);

            return lireUne(ps);
        }
    }


    // LISTER LES COMMANDES D'UN UTILISATEUR
    //@Override
    public List<Commande> listerParUtilisateur(
            Connection c, long utilisateurId) throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_PAR_UTILISATEUR)) {

            ps.setLong(1, utilisateurId);

            return lirePlusieurs(ps);
        }
    }


    // MODIFIER UNE COMMANDE
    @Override
    public void modifier(Connection c, Commande commande)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_MODIFIER)) {

            ps.setString(1, commande.getNumero());
            ps.setLong(2, commande.getUtilisateurId());
            ps.setLong(3, commande.getAdresseId());

            if (commande.getDateExpiration() != null) {
                ps.setTimestamp(4,
                    Timestamp.valueOf(commande.getDateExpiration()));
            } else {
                ps.setTimestamp(4, null);
            }

            ps.setString(5, commande.getStatutCommande().name());
            ps.setLong(6, commande.getMontant());
            ps.setLong(7, commande.getId());

            ps.executeUpdate();
        }
    }


    // MODIFIER UNIQUEMENT LE STATUT
   // @Override
    public void modifierStatut(
            Connection c, long id, StatutCommande statut)
            throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_MODIFIER_STATUT)) {

            ps.setString(1, statut.name());
            ps.setLong(2, id);

            ps.executeUpdate();
        }
    }


    // SUPPRIMER UNE COMMANDE
    //@Override
    public void supprimer(Connection c, long id) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_SUPPRIMER)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }


    // LIRE UNE COMMANDE
    private Optional<Commande> lireUne(PreparedStatement ps)
            throws SQLException {

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }

            return Optional.empty();
        }
    }


    // LIRE PLUSIEURS COMMANDES
    private List<Commande> lirePlusieurs(PreparedStatement ps)
            throws SQLException {

        List<Commande> commandes = new ArrayList<>();

        try (ResultSet rs = ps.executeQuery()) {

            while (rs.next()) {
                commandes.add(versObjet(rs));
            }
        }

        return commandes;
    }


    // CONVERTIR RESULTSET EN OBJET COMMANDE
    private Commande versObjet(ResultSet rs) throws SQLException {

        Commande commande = new Commande();

        commande.setId(rs.getLong("id"));
        commande.setNumero(rs.getString("numero"));
        commande.setUtilisateurId(rs.getLong("utilisateur_id"));
        commande.setAdresseId(rs.getLong("adresse_id"));

        Timestamp creation = rs.getTimestamp("date_creation");
        if (creation != null) {
            commande.setDateCreation(creation.toLocalDateTime());
        }

        Timestamp expiration = rs.getTimestamp("date_expiration");
        if (expiration != null) {
            commande.setDateExpiration(expiration.toLocalDateTime());
        }

        commande.setStatut(
            StatutCommande.valueOf(rs.getString("statut"))
        );

        commande.setMontant(rs.getLong("montant"));

        return commande;
    }
}
