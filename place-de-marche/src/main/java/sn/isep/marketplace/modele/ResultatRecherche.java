package sn.isep.marketplace.modele;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Réponse complète d'une recherche : une page de produits + les facettes avec leurs comptages. */
public class ResultatRecherche {

    private List<ProduitTrouve> produits = new ArrayList<>();
    private int total;
    private Map<String, List<ValeurFacette>> facettes = new LinkedHashMap<>();

    public List<ProduitTrouve> getProduits() { return produits; }
    public void setProduits(List<ProduitTrouve> produits) { this.produits = produits; }
    public int getTotal() { return total; }
    public void setTotal(int total) { this.total = total; }
    public Map<String, List<ValeurFacette>> getFacettes() { return facettes; }
}
