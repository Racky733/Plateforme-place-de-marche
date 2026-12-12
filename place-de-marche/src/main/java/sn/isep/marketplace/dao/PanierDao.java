package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Panier;


    public interface PanierDao {
    
    void inserer(Connection c, Panier Panier) throws SQLException;
    
    Optional<Panier> trouverParId(Connection c, long id) throws SQLException;

    List<Panier> listerToutes(Connection c) throws SQLException;

    List<Panier> listerSousPaniers(Connection c, Panier parent) throws SQLException;

    void modifier(Connection c, Panier Panier) throws SQLException;
}

