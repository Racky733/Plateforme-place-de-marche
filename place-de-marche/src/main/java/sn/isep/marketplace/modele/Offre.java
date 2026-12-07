package sn.isep.marketplace.modele;

import java.math.BigDecimal;

/** Une boutique vend un produit, à un prix, avec un stock (EF-07, EF-14, RG-03). */
public class Offre {

    private Long id;
    private Produit produit;
    private Boutique boutique;
    private BigDecimal prix;
    private EtatOffre etat = EtatOffre.NEUF;
    private int stockPhysique;
    private int stockReserve;
    private int seuilAlerte = 5;
    private boolean active = true;
    private int version;

    public Offre() {
    }

    public Offre(Produit produit, Boutique boutique, BigDecimal prix, EtatOffre etat, int stockPhysique) {
        this.produit = produit;
        this.boutique = boutique;
        this.prix = prix;
        this.etat = etat;
        this.stockPhysique = stockPhysique;
    }

    /** Ce qu'un client peut encore commander. */
    public int getStockDisponible() {
        return stockPhysique - stockReserve;
    }

    /** Ajout de marchandise par le vendeur (mouvement ENTREE). */
    public void approvisionner(int quantite) {
        verifierPositive(quantite);
        stockPhysique += quantite;
    }

    /** RG-03 : on ne réserve jamais plus que le disponible. */
    public void reserver(int quantite) {
        verifierPositive(quantite);
        if (quantite > getStockDisponible()) {
            throw new StockInsuffisantException(id, quantite, getStockDisponible());
        }
        stockReserve += quantite;
    }

    /** Annulation ou expiration : on rend la quantité réservée. */
    public void liberer(int quantite) {
        verifierPositive(quantite);
        if (quantite > stockReserve) {
            throw new OperationInterditeException("Impossible de libérer " + quantite + " : seulement " + stockReserve + " réservés");
        }
        stockReserve -= quantite;
    }

    /** EF-15 : alerte quand le disponible passe sous le seuil. */
    public boolean estSousSeuil() {
        return getStockDisponible() < seuilAlerte;
    }

    private void verifierPositive(int quantite) {
        if (quantite <= 0) {
            throw new IllegalArgumentException("La quantité doit être positive : " + quantite);
        }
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

    public Boutique getBoutique() {
        return boutique;
    }

    public void setBoutique(Boutique boutique) {
        this.boutique = boutique;
    }

    public BigDecimal getPrix() {
        return prix;
    }

    public void setPrix(BigDecimal prix) {
        this.prix = prix;
    }

    public EtatOffre getEtat() {
        return etat;
    }

    public void setEtat(EtatOffre etat) {
        this.etat = etat;
    }

    public int getStockPhysique() {
        return stockPhysique;
    }

    public void setStockPhysique(int stockPhysique) {
        this.stockPhysique = stockPhysique;
    }

    public int getStockReserve() {
        return stockReserve;
    }

    public void setStockReserve(int stockReserve) {
        this.stockReserve = stockReserve;
    }

    public int getSeuilAlerte() {
        return seuilAlerte;
    }

    public void setSeuilAlerte(int seuilAlerte) {
        this.seuilAlerte = seuilAlerte;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }
}