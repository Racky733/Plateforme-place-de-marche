package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Panier;


    public interface PanierDao {
    
    void inserer(Connection c, Panier Panier) throws SQLException;
    
    Optional<Panier> trouverParId(Connection c, long id) throws SQLException;

    public Optional<Panier> trouverParUtilisateur(Connection c, long utilisateurId) throws SQLException;


}

