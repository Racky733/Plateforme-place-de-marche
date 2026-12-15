
package sn.isep.marketplace.modele;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class Commande {

    private long id;
    private String numero;
    private long utilisateurId;
    private long adresseId;
    private LocalDateTime dateCreation;
    private LocalDateTime dateExpiration;
    private StatutCommande statut;
    private long montant;

    // Une commande possède plusieurs sous-commandes
    private List<SousCommande> sousCommandes = new ArrayList<>();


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
        public void setId(long id){
            this.id = id;
        }
        public void setCommandeId(long commandeId){
            this.commandeId = commandeId;
        }
        public void setBoutiqueId(long boutiqueId){
            this.boutiqueId = boutiqueId;
        }
        public void setSousTotal(long sousTotal){
            this.sousTotal = sousTotal;
        }
        public void setCommission(long commission){
            this.commission = commission;
        }
        public void setStatut(StatutCommande statut){
            this.statut = statut;
        }
        public long getId(){
            return id;
        }
        public long getCommandeId(){
            return commandeId;
        }
        public long getBoutiqueId(){
            return boutiqueId;
        }
        public long getSousTotal(){
            return sousTotal;
        }
        public long getCommission(){
            return commission;
        }
        public long getMontantNet(){
            return montantNet;
        }
        public StatutCommande getStatut(){
            return statut;
        }
    }
public List<SousCommande> getSousCommandes() {
    return sousCommandes;
}
public void ajouterSousCommande(SousCommande sousCommande) {
    sousCommandes.add(sousCommande);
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
    public void setId(long id){
        this.id = id;
    }
    public void setNumero(String numero){
        this.numero = numero;
    }
    public void setUtilisateurId(long utilisateur){
        this.utilisateurId = utilisateurId;
    }
    public void setAdresseId(long adresseId){
        this.adresseId = adresseId;
    }
    public void setDateCreation(LocalDateTime dateCreation){
        this.dateCreation = LocalDateTime.now();
    }
    public void setDateExpiration(LocalDateTime dateExpiration){
        this.dateExpiration = dateExpiration;
    }
    public void setStatut(StatutCommande statut){
        this.statut = statut.EN_ATTENTE;
    }
    public void setMontant(long montant){
        this.montant = montant;
    }
    public long getId(){
        return id;
    }
    public String getNumero(){
        return numero;
    }
    public long getUtilisateurId(){
        return utilisateurId;
    }
    public long getAdresseId(){
        return adresseId;
    }
    public LocalDateTime getDateCreation(){
        return dateCreation;
    }
    public LocalDateTime getDateExpiration(){
        return dateExpiration;
    }
    public StatutCommande getStatutCommande(){
        return statut;
    }
    public long getMontant(){
        return montant;
    }
}
