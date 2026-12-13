package sn.isep.marketplace.modele;
import java.time.*;
import java.util.ArrayList;
import java.util.List;  

public class Panier {
    private long id;
    private long utilisateurId;
    private LocalDateTime dateMiseAjour;
    private ArrayList<LignePanier> Lignes = new ArrayList<>();
    public class LignePanier{
        
    }
    
    public Panier(){
        this.id = id;
        this.utilisateurId = utilisateurId;
        this.dateMiseAjour = dateMiseAjour;
    }
    public void setid(long id){
        this.id = id;
    }
    public void setUtilisateurId(long utilisateurId){
        this.utilisateurId = utilisateurId;
    }
    public void setDateMiseAjour(LocalDateTime dateMiseAjour){
        this.dateMiseAjour = dateMiseAjour;
    }
    public long getId(){
        return id; 
    }
    public long getUtilisateurId(){
        return utilisateurId; 
    }
    public LocalDateTime getDateMiseAjour(){
        return dateMiseAjour; 
    }
    
    //ajouterais les paramètres de la commande
    public void valider(){
        //Commande c = new Commande();
    }
    // j'essaierais d'ajouter l'ID des differentes boutiques au constructeur
    public void ajouter(){
        LignePanier LP =new LignePanier();
        Lignes.add(LP);
    }
    }


