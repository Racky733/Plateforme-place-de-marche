package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;

public interface BoutiqueDao {

    void inserer(Connection c, Boutique b) throws SQLException;

    Optional<Boutique> trouverParId(Connection c, long id) throws SQLException;

    Optional<Boutique> trouverParProprietaire(Connection c, Utilisateur proprietaire) throws SQLException;

    List<Boutique> listerParStatut(Connection c, StatutBoutique statut) throws SQLException;
    
    void modifierStatut(Connection c, long id, StatutBoutique statut) throws SQLException;
}
