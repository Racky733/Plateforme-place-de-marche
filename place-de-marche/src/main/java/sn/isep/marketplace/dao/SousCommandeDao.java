
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import sn.isep.marketplace.modele.Commande.SousCommande;

public interface SousCommandeDao {

    List<SousCommande> trouverParCommande(
        Connection c, long commandeId
    ) throws SQLException;
}
