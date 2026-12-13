package sn.isep.marketplace.modele;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Ce que le client a saisi et coché sur l'écran de recherche (EF-09, EF-10, EF-12). */
public class CritereRecherche {

    public static final String TRI_PERTINENCE = "Pertinence";
    public static final String TRI_PRIX_CROISSANT = "Prix croissant";
    public static final String TRI_PRIX_DECROISSANT = "Prix décroissant";
    public static final String TRI_NOUVEAUTE = "Nouveauté";

    private String texte = "";
    private List<Long> categories = new ArrayList<>();
    private List<String> marques = new ArrayList<>();
    private List<Long> boutiques = new ArrayList<>();
    private Map<String, List<String>> attributs = new LinkedHashMap<>();
    private BigDecimal prixMin;
    private BigDecimal prixMax;
    private boolean disponibleSeulement;
    private Integer noteMin;
    private String tri = TRI_PERTINENCE;
    private int page = 1;
    private int taillePage = 20;

    public void cocherAttribut(String nom, String valeur) {
        if (!attributs.containsKey(nom)) {
            attributs.put(nom, new ArrayList<>());
        }
        attributs.get(nom).add(valeur);
    }

    public String getTexte() { return texte; }
    public void setTexte(String texte) { this.texte = texte == null ? "" : texte.trim(); }
    public List<Long> getCategories() { return categories; }
    public void setCategories(List<Long> categories) { this.categories = categories; }
    public List<String> getMarques() { return marques; }
    public List<Long> getBoutiques() { return boutiques; }
    public Map<String, List<String>> getAttributs() { return attributs; }
    public BigDecimal getPrixMin() { return prixMin; }
    public void setPrixMin(BigDecimal prixMin) { this.prixMin = prixMin; }
    public BigDecimal getPrixMax() { return prixMax; }
    public void setPrixMax(BigDecimal prixMax) { this.prixMax = prixMax; }
    public boolean isDisponibleSeulement() { return disponibleSeulement; }
    public void setDisponibleSeulement(boolean disponibleSeulement) { this.disponibleSeulement = disponibleSeulement; }
    public Integer getNoteMin() { return noteMin; }
    public void setNoteMin(Integer noteMin) { this.noteMin = noteMin; }
    public String getTri() { return tri; }
    public void setTri(String tri) { this.tri = tri; }
    public int getPage() { return page; }
    public void setPage(int page) { this.page = page; }
    public int getTaillePage() { return taillePage; }
    public void setTaillePage(int taillePage) { this.taillePage = taillePage; }

    // Clé unique de la recherche, pour le cache : deux recherches identiques donnent la même clé
    public String cle() {
        return texte.toLowerCase() + "|" + categories + "|" + marques + "|" + boutiques + "|" + attributs
                + "|" + prixMin + "|" + prixMax + "|" + disponibleSeulement + "|" + noteMin
                + "|" + tri + "|" + page + "|" + taillePage;
    }
}
