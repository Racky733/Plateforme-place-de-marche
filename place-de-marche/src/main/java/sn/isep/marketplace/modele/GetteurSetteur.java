package sn.isep.marketplace.modele;

import java.time.LocalDateTime;
import java.util.List;

public class GetteurSetteur {
    /**
     * produitgetset
     */
    public interface produit_getset {
     public Long getId();

    public void setId(Long id);

    public Categorie getCategorie();

    public void setCategorie(Categorie categorie);

    public String getNom();

    public void setNom(String nom);

    public String getDescription();

    public void setDescription(String description);

    public String getMarque();

    public void setMarque(String marque);

    public LocalDateTime getDateCreation();

    public void setDateCreation(LocalDateTime dateCreation);

    public List<AttributProduit> getAttributs();

    public void setAttributs(List<AttributProduit> attributs);
    }
    
}

