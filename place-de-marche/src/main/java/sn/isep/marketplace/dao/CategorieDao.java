package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Categorie;

public interface CategorieDao {
    
    void inserer(Connection c, Categorie categorie) throws SQLException;
    
    Optional<Categorie> trouverParId(Connection c, long id) throws SQLException;

    List<Categorie> listerToutes(Connection c) throws SQLException;

    List<Categorie> listerSousCategories(Connection c, Categorie parent) throws SQLException;

    void modifier(Connection c, Categorie categorie) throws SQLException;
}

