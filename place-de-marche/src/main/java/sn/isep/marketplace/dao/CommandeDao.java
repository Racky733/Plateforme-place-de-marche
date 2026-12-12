package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;
import sn.isep.marketplace.modele.Commande;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;

public interface CommandeDao {
    
    void inserer(Connection c, Commande commande) throws SQLException;
    
    Optional<Commande> trouverParId(Connection c, long id) throws SQLException;

    List<Commande> listerToutes(Connection c) throws SQLException;

    List<Commande> listerSousCommandes(Connection c, Commande parent) throws SQLException;

    void modifier(Connection c, Commande commande) throws SQLException;
}
