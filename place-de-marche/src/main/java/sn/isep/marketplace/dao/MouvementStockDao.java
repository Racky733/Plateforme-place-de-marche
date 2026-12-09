package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

import sn.isep.marketplace.modele.MouvementStock;
import sn.isep.marketplace.modele.Offre;

public interface MouvementStockDao {

    void inserer(Connection c, MouvementStock m) throws SQLException;

    List<MouvementStock> listerParOffre(Connection c, Offre o) throws SQLException;
    
}