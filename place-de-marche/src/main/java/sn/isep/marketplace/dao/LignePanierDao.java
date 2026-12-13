package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.LignePanier;

public interface LignePanierDao {

    // Ajouter une ligne au panier
    void inserer(Connection c, LignePanier ligne)
            throws SQLException;

    // Rechercher une ligne par son ID
    Optional<LignePanier> trouverParId(Connection c, long id)
            throws SQLException;

    // Lister les lignes d'un panier
    List<LignePanier> listerParPanier(
            Connection c, long panierId) throws SQLException;

    // Modifier la quantité d'une ligne
    void modifierQuantite(
            Connection c, long id, int quantite) throws SQLException;

    // Supprimer une ligne
    void supprimer(Connection c, long id) throws SQLException;
}