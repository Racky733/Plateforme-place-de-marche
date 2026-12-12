package sn.isep.marketplace.modele;

import java.math.BigDecimal;

/** Une ligne de résultat : un produit et un résumé de ses offres actives. */
public class ProduitTrouve {

    private long produitId;
    private String nom;
    private String marque;
    private BigDecimal prixMin;
    private int nombreOffres;
    private int stockDisponible;

    public long getProduitId() { return produitId; }
    public void setProduitId(long produitId) { this.produitId = produitId; }
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    public String getMarque() { return marque; }
    public void setMarque(String marque) { this.marque = marque; }
    public BigDecimal getPrixMin() { return prixMin; }
    public void setPrixMin(BigDecimal prixMin) { this.prixMin = prixMin; }
    public int getNombreOffres() { return nombreOffres; }
    public void setNombreOffres(int nombreOffres) { this.nombreOffres = nombreOffres; }
    public int getStockDisponible() { return stockDisponible; }
    public void setStockDisponible(int stockDisponible) { this.stockDisponible = stockDisponible; }
}
