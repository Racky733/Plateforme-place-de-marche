package sn.isep.marketplace.modele;

public class Livraison {
    private long id;
    private long sousCommandeId;
    private StatutLivraison statut;

    public void setId(long id){
        this.id = id;
    }
    public void setSousCommandeId(long sousCommandeId){
        this.sousCommandeId = sousCommandeId;
    }
    public void setStatut(StatutLivraison statut){
        this.statut = statut;
    }
    public long getId(){
        return id;
    }
    public long getSousCommandeId(){
        return sousCommandeId;
    }
    public StatutLivraison getStatut(){
        return statut;
    }
}
