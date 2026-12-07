package sn.isep.marketplace.modele;

import java.time.LocalDateTime;

/** Une ligne de l'historique de stock d'une offre (EF-13). */
public class MouvementStock {

    private Long id;
    private Offre offre;
    private TypeMouvement type;
    private int quantite;
    private LocalDateTime dateMouvement;
    private String motif;

    public MouvementStock() {
    }

    public MouvementStock(Offre offre, TypeMouvement type, int quantite, String motif) {
        this.offre = offre;
        this.type = type;
        this.quantite = quantite;
        this.motif = motif;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Offre getOffre() {
        return offre;
    }

    public void setOffre(Offre offre) {
        this.offre = offre;
    }

    public TypeMouvement getType() {
        return type;
    }

    public void setType(TypeMouvement type) {
        this.type = type;
    }

    public int getQuantite() {
        return quantite;
    }

    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }

    public LocalDateTime getDateMouvement() {
        return dateMouvement;
    }

    public void setDateMouvement(LocalDateTime dateMouvement) {
        this.dateMouvement = dateMouvement;
    }

    public String getMotif() {
        return motif;
    }

    public void setMotif(String motif) {
        this.motif = motif;
    }
}