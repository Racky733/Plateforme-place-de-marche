package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.Utilisateur;

public interface UtilisateurDao {

    void inserer(Connection c, Utilisateur u) throws SQLException;

    Optional<Utilisateur> trouverParId(Connection c, long id) throws SQLException;

    Optional<Utilisateur> trouverParEmail(Connection c, String email) throws SQLException;
    
    void modifierRole(Connection c, long id, Role role) throws SQLException;
}
