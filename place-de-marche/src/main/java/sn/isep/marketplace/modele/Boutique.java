package sn.isep.marketplace.modele;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/** Boutique d'un vendeur. Son statut suit un cycle de vie contrôlé (EF-03, RG-01). */
public class Boutique {

    private Long id;
    private Utilisateur proprietaire;
    private String nom;
    private String description;
    private String coordonneesReversement;
    private StatutBoutique statut = StatutBoutique.EN_ATTENTE;
    private BigDecimal tauxCommission;
    private LocalDateTime dateCreation;

    public Boutique() {
    }

    public Boutique(Utilisateur proprietaire, String nom, String description, String coordonneesReversement) {
        this.proprietaire = proprietaire;
        this.nom = nom;
        this.description = description;
        this.coordonneesReversement = coordonneesReversement;
    }

    public void valider() {
        verifierStatut(StatutBoutique.EN_ATTENTE, "valider");
        statut = StatutBoutique.VALIDEE;
    }

    public void rejeter() {
        verifierStatut(StatutBoutique.EN_ATTENTE, "rejeter");
        statut = StatutBoutique.REJETEE;
    }

    public void suspendre() {
        verifierStatut(StatutBoutique.VALIDEE, "suspendre");
        statut = StatutBoutique.SUSPENDUE;
    }

    public void reactiver() {
        verifierStatut(StatutBoutique.SUSPENDUE, "réactiver");
        statut = StatutBoutique.VALIDEE;
    }

    /** RG-01 : seule une boutique validée peut publier des offres. */
    public boolean peutPublier() {
        return statut == StatutBoutique.VALIDEE;
    }

    private void verifierStatut(StatutBoutique attendu, String action) {
        if (statut != attendu) {
            throw new OperationInterditeException(
                "Impossible de " + action + " la boutique : statut " + statut + " (attendu " + attendu + ")");
        }
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getProprietaire() {
        return proprietaire;
    }

    public void setProprietaire(Utilisateur proprietaire) {
        this.proprietaire = proprietaire;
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

    public String getCoordonneesReversement() {
        return coordonneesReversement;
    }

    public void setCoordonneesReversement(String coordonneesReversement) {
        this.coordonneesReversement = coordonneesReversement;
    }

    public StatutBoutique getStatut() {
        return statut;
    }

    public void setStatut(StatutBoutique statut) {
        this.statut = statut;
    }

    public BigDecimal getTauxCommission() {
        return tauxCommission;
    }

    public void setTauxCommission(BigDecimal tauxCommission) {
        this.tauxCommission = tauxCommission;
    }

    public LocalDateTime getDateCreation() {
        return dateCreation;
    }

    public void setDateCreation(LocalDateTime dateCreation) {
        this.dateCreation = dateCreation;
    }
}