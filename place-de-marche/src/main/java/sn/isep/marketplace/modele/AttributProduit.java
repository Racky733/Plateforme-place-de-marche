package sn.isep.marketplace.modele;

/** Caractéristique d'un produit (couleur = rouge, taille = M...). Sert aux facettes. */
public class AttributProduit {

    private Long id;
    private Produit produit;
    private String nom;
    private String valeur;

    public AttributProduit() {
    }

    public AttributProduit(Produit produit, String nom, String valeur) {
        this.produit = produit;
        this.nom = nom;
        this.valeur = valeur;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Produit getProduit() {
        return produit;
    }

    public void setProduit(Produit produit) {
        this.produit = produit;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getValeur() {
        return valeur;
    }

    public void setValeur(String valeur) {
        this.valeur = valeur;
    }
}