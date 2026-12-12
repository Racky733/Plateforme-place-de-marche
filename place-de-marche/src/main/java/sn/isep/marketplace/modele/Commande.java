
package sn.isep.marketplace.modele;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class Commande {

    private long id;
    private String numero;
    private long utilisateur_id;
    private long adresse_id;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private StatutCommande statut;
    private long montant;

    // Une commande possède plusieurs sous-commandes
    private List<SousCommande> sousCommandes = new ArrayList<>();

    public Commande(long id, String numero, long utilisateur_id,
                    long adresse_id, long montant) {

        this.id = id;
        this.numero = numero;
        this.utilisateur_id = utilisateur_id;
        this.adresse_id = adresse_id;
        this.dateCreation = LocalDateTime.now();
        this.dateExpiration = dateCreation.plusDays(7);
        this.statut = StatutCommande.EN_ATTENTE;
        this.montant = montant;
    }

    public class SousCommande {

        private long id;
        private long commandeId;
        private long boutiqueId;
        private StatutCommande statut;
        private long sousTotal;
        private long commission;
        private long montantNet;

        public SousCommande(long id, long boutiqueId,
                            long sousTotal, long commission) {

            this.id = id;
            this.commandeId = Commande.this.id;
            this.boutiqueId = boutiqueId;
            this.sousTotal = sousTotal;
            this.commission = commission;
            this.montantNet = sousTotal - commission;
            this.statut = StatutCommande.EN_ATTENTE;
        }
    }

    // Création d'une sous-commande
    public void ajouterSousCommande(long id, long boutiqueId, long sousTotal, long commission) {
        SousCommande sousCommande =
        new SousCommande(id, boutiqueId, sousTotal, commission);
        sousCommandes.add(sousCommande);
    }

    public void division() {
        // La logique de division sera ajoutée ici
    }
}
