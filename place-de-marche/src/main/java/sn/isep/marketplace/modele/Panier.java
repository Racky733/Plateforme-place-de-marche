
package sn.isep.marketplace.modele;

import java.time.*;
import java.util.ArrayList;
import java.util.List;

public class Panier {

    private long id;
    private long utilisateurId;
    private LocalDateTime dateMiseAjour;

    private ArrayList<LignePanier> lignes = new ArrayList<>();

    public Panier() {
        this.dateMiseAjour = LocalDateTime.now();
    }

    public void setId(long id) {
        this.id = id;
    }

    public void setUtilisateurId(long utilisateurId) {
        this.utilisateurId = utilisateurId;
    }

    public void setDateMiseAjour(LocalDateTime dateMiseAjour) {
        this.dateMiseAjour = dateMiseAjour;
    }

    public long getId() {
        return id;
    }

    public long getUtilisateurId() {
        return utilisateurId;
    }

    public LocalDateTime getDateMiseAjour() {
        return dateMiseAjour;
    }

    public List<LignePanier> getLignes() {
        return lignes;
    }

    // Ajouter une ligne au panier
    public void ajouter(LignePanier ligne) {
        lignes.add(ligne);
        this.dateMiseAjour = LocalDateTime.now();
    }

    // Supprimer une ligne du panier
    public void supprimer(LignePanier ligne) {
        lignes.remove(ligne);
        this.dateMiseAjour = LocalDateTime.now();
    }

    // Afficher le contenu du panier
    public void afficher() {
        for (LignePanier ligne : lignes) {
            System.out.println(ligne);
        }
    }

    // Valider le panier
    public void valider() {
        Commande c = new Commande();
    }
}
