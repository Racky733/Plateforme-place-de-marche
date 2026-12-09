package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import sn.isep.marketplace.modele.AttributProduit;
import sn.isep.marketplace.modele.Produit;

public interface AttributProduitDao {
    void inserer(Connection c, AttributProduit a) throws SQLException;

    List<AttributProduit> listerParProduit(Connection c, Produit p) throws SQLException;
    
    void supprimer(Connection c, long id) throws SQLException;
}
