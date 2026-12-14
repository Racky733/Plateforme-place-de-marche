
package sn.isep.marketplace.dao;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Optional;

import sn.isep.marketplace.modele.Livraison;
import sn.isep.marketplace.modele.StatutLivraison;

public interface LivraisonDao {

    // Insérer une livraison
    void inserer(Connection c, Livraison livraison)
            throws SQLException;

    // Rechercher une livraison par son ID
    Optional<Livraison> trouverParId(Connection c, long id)
            throws SQLException;

    // Rechercher les livraisons d'une sous-commande
    List<Livraison> listerParSousCommande(
            Connection c, long sousCommandeId)
            throws SQLException;

    // Rechercher les livraisons d'un livreur
    List<Livraison> listerParLivreur(
            Connection c, long livreurId)
            throws SQLException;

    // Modifier le statut d'une livraison
    void modifierStatut(
            Connection c, long id, StatutLivraison statut)
            throws SQLException;

    // Supprimer une livraison
    void supprimer(Connection c, long id)
            throws SQLException;
}
