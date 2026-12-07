package sn.isep.marketplace.modele;

import java.math.BigDecimal;

/** Catégorie de produits. parent == null : catégorie racine (auto-association). */
public class Categorie {

    private Long id;
    private String nom;
    private Categorie parent;
    private BigDecimal tauxCommission;

    public Categorie() {
    }

    public Categorie(String nom, Categorie parent, BigDecimal tauxCommission) {
        this.nom = nom;
        this.parent = parent;
        this.tauxCommission = tauxCommission;
    }

    public boolean estRacine() {
        return parent == null;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public Categorie getParent() {
        return parent;
    }

    public void setParent(Categorie parent) {
        this.parent = parent;
    }

    public BigDecimal getTauxCommission() {
        return tauxCommission;
    }

    public void setTauxCommission(BigDecimal tauxCommission) {
        this.tauxCommission = tauxCommission;
    }
}