
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import sn.isep.marketplace.modele.Commande;
import sn.isep.marketplace.modele.Commande.SousCommande;
import sn.isep.marketplace.modele.StatutCommande;

public class jdbcSousCommandeDao implements SousCommandeDao {

    private static final String SQL_PAR_COMMANDE =
        "SELECT * FROM sous_commande WHERE commande_id = ?";

    //@Override
    public List<SousCommande> trouverParCommande(
            Connection c, long commandeId) throws SQLException {

        List<SousCommande> liste = new ArrayList<>();

        try (PreparedStatement ps = c.prepareStatement(SQL_PAR_COMMANDE)) {

            ps.setLong(1, commandeId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    // Le constructeur est interne à Commande.
                    // On crée donc une instance temporaire de Commande.
                    Commande commande = new Commande();

                    SousCommande sc = commande.new SousCommande(
                        rs.getLong("id"),
                        rs.getLong("boutique_id"),
                        rs.getLong("sous_total"),
                        rs.getLong("commission")
                    );

                    sc.setCommandeId(rs.getLong("commande_id"));

                    sc.setStatut(
                        StatutCommande.valueOf(rs.getString("statut"))
                    );

                    liste.add(sc);
                }
            }
        }

        return liste;
    }
}
