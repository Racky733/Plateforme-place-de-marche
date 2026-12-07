package sn.isep.marketplace.modele;

/** Levée quand on veut réserver plus que le stock disponible (RG-03). */
public class StockInsuffisantException extends RuntimeException {
    private final Long offreId;
    private final int demande;
    private final int disponible;

    public StockInsuffisantException(Long offreId, int demande, int disponible) {
        super("Stock insuffisant pour l'offre " + offreId + " : demandé " + demande + ", disponible " + disponible);
        this.offreId = offreId;
        this.demande = demande;
        this.disponible = disponible;
    }

    public Long getOffreId() {
        return offreId;
    }

    public int getDemande() {
        return demande;
    }

    public int getDisponible() {
        return disponible;
    }
}