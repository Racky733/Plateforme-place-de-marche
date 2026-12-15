
package sn.isep.marketplace.service;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

import sn.isep.marketplace.modele.Commande;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.StatutCommande;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.util.ConnexionBD;
import sn.isep.marketplace.dao.*;
import sn.isep.marketplace.dao.jdbcCommandeDao;
public class CommandeService {

    private final ConnexionBD bd;

    private final CommandeDao commandeDao = new jdbcCommandeDao();
    public CommandeService(ConnexionBD bd){
        this.bd = bd;
    }

    public Commande consulter(Utilisateur client, long id) {

        try (Connection c = bd.ouvrir()) {

            // Vérifier que la commande existe
            Optional<Commande> trouve =
                commandeDao.trouverParId(c, id);

            if (trouve.isEmpty()) {
                throw new OperationInterditeException(
                    "Cette commande est introuvable"
                );
            }

            Commande commande = trouve.get();

            // Vérifier que la commande appartient au client
            if (commande.getUtilisateurId() != client.getId()) {
                throw new OperationInterditeException(
                    "Vous ne pouvez pas consulter cette commande"
                );
            }

            // Retourner les détails de la commande
            return commande;

        } catch (SQLException e) {
            throw new RuntimeException( 
                "Erreur de connexion à la base", e
            );
        }
    }


    public String annuler(Utilisateur client, long id) {

        try (Connection c = bd.ouvrir()) {

            c.setAutoCommit(false);

            try {

                // 1. Rechercher la commande
                Optional<Commande> trouve =
                    commandeDao.trouverParId(c, id);

                if (trouve.isEmpty()) {
                    throw new OperationInterditeException(
                        "Cette commande est introuvable"
                    );
                }

                Commande commande = trouve.get();

                // 2. Vérifier que la commande appartient au client
                if (commande.getUtilisateurId() != client.getId()) {
                    throw new OperationInterditeException(
                        "Vous ne pouvez pas annuler cette commande"
                    );
                }

                // 3. Vérifier les sous-commandes
                for (Commande.SousCommande sc :
                    commande.getSousCommandes()) {

                    if (sc.getStatut() == StatutCommande.EXPEDIEE) {
                        throw new OperationInterditeException(
                            "Impossible d'annuler cette commande : " +
                            "une sous-commande a déjà été expédiée"
                        );
                    }
                }

                // 5. Supprimer la commande principale
                commandeDao.supprimer(c, id);

                c.commit();

                return "Commande annulée avec succès";

            } catch (Exception e) {
                c.rollback();
                throw e;
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                "Erreur lors de l'annulation de la commande", e
            );
        }
    }
}
