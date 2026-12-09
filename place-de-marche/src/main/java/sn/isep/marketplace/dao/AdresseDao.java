package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Adresse;
import sn.isep.marketplace.modele.Utilisateur;

public interface AdresseDao {

    void inserer(Connection c, Adresse a) throws SQLException;

    Optional<Adresse> trouverParId(Connection c, long id) throws SQLException;

    List<Adresse> listerParUtilisateur(Connection c, Utilisateur u) throws SQLException;

    void modifier(Connection c, Adresse a) throws SQLException;

    void supprimer(Connection c, long id) throws SQLException;
    
    void retirerParDefaut(Connection c, Utilisateur u) throws SQLException;
}
