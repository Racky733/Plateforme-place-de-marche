package sn.isep.marketplace.modele;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/** Fiche produit commune à toutes les boutiques qui le vendent (EF-06). */
public class Produit {

    private Long id;
    private Categorie categorie;
    private String nom;
    private String description;
    private String marque;
    private LocalDateTime dateCreation;
    private List<AttributProduit> attributs = new ArrayList<>();

    public Produit() {
    }

    public Produit(Categorie categorie, String nom, String description, String marque) {
        this.categorie = categorie;
        this.nom = nom;
        this.description = description;
        this.marque = marque;
    }

    /** Composition : l'attribut appartient à ce produit. */
    public void ajouterAttribut(String nom, String valeur) {
        attributs.add(new AttributProduit(this, nom, valeur));
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Categorie getCategorie() {
        return categorie;
    }

    public void setCategorie(Categorie categorie) {
        this.categorie = categorie;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getMarque() {
        return marque;
    }

    public void setMarque(String marque) {
        this.marque = marque;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }

    public List<AttributProduit> getAttributs() {
        return attributs;
    }

    public void setAttributs(List<AttributProduit> attributs) {
        this.attributs = attributs;
    }
}