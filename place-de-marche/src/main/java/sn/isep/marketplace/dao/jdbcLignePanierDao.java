
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.LignePanier;

public class jdbcLignePanierDao implements LignePanierDao {

    private static final String SQL_INSERER =
        "INSERT INTO ligne_panier (panier_id, offre_id, quantite) " +
        "VALUES (?, ?, ?)";

    private static final String SQL_PAR_ID =
        "SELECT * FROM ligne_panier WHERE id = ?";

    private static final String SQL_PAR_PANIER =
        "SELECT * FROM ligne_panier WHERE panier_id = ?";

    private static final String SQL_MODIFIER_QUANTITE =
        "UPDATE ligne_panier SET quantite = ? WHERE id = ?";

    private static final String SQL_SUPPRIMER =
        "DELETE FROM ligne_panier WHERE id = ?";


    // AJOUTER UNE LIGNE AU PANIER
    //@Override
    public void inserer(Connection c, LignePanier ligne)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(
                SQL_INSERER,
                PreparedStatement.RETURN_GENERATED_KEYS)) {

            ps.setLong(1, ligne.getPanierId());
            ps.setLong(2, ligne.getOffreId());
            ps.setInt(3, ligne.getQuantite());

            ps.executeUpdate();

            try (ResultSet cles = ps.getGeneratedKeys()) {
                if (cles.next()) {
                    ligne.setId(cles.getLong(1));
                }
            }
        }
    }


    // RECHERCHER UNE LIGNE PAR ID
    //@Override
    public Optional<LignePanier> trouverParId(
            Connection c, long id) throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_ID)) {

            ps.setLong(1, id);

            return lireUne(ps);
        }
    }


    // LISTER LES LIGNES D'UN PANIER
    //@Override
    public List<LignePanier> listerParPanier(
            Connection c, long panierId) throws SQLException {

        List<LignePanier> lignes = new ArrayList<>();

        try (PreparedStatement ps =
                c.prepareStatement(SQL_PAR_PANIER)) {

            ps.setLong(1, panierId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {
                    lignes.add(versObjet(rs));
                }
            }
        }

        return lignes;
    }


    // MODIFIER LA QUANTITE
    //@Override
    public void modifierQuantite(
            Connection c, long id, int quantite)
            throws SQLException {

        try (PreparedStatement ps =
                c.prepareStatement(SQL_MODIFIER_QUANTITE)) {

            ps.setInt(1, quantite);
            ps.setLong(2, id);

            ps.executeUpdate();
        }
    }


    // SUPPRIMER UNE LIGNE
    //@Override
    public void supprimer(Connection c, long id)
            throws SQLException {

        try (PreparedStatement ps = c.prepareStatement(SQL_SUPPRIMER)) {

            ps.setLong(1, id);
            ps.executeUpdate();
        }
    }


    // LIRE UNE LIGNE
    private Optional<LignePanier> lireUne(PreparedStatement ps)
            throws SQLException {

        try (ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                return Optional.of(versObjet(rs));
            }

            return Optional.empty();
        }
    }


    // CONVERTIR RESULTSET EN OBJET LIGNEPANIER
    private LignePanier versObjet(ResultSet rs) throws SQLException {

        LignePanier ligne = new LignePanier();

        ligne.setId(rs.getLong("id"));
        ligne.setPanierId(rs.getLong("panier_id"));
        ligne.setOffreId(rs.getLong("offre_id"));
        ligne.setQuantite(rs.getInt("quantite"));

        return ligne;
    }
}
