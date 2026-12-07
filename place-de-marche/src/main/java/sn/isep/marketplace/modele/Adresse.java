package sn.isep.marketplace.modele;

/** Adresse de livraison d'un utilisateur (composition : elle disparaît avec lui). */
public class Adresse {

    private Long id;
    private Utilisateur utilisateur;
    private String libelle;
    private String rue;
    private String ville;
    private String pays = "Sénégal";
    private String telephone;
    private boolean parDefaut;

    public Adresse() {
    }

    public Adresse(Utilisateur utilisateur, String libelle, String rue, String ville, String pays, String telephone) {
        this.utilisateur = utilisateur;
        this.libelle = libelle;
        this.rue = rue;
        this.ville = ville;
        this.pays = pays;
        this.telephone = telephone;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Utilisateur getUtilisateur() {
        return utilisateur;
    }

    public void setUtilisateur(Utilisateur utilisateur) {
        this.utilisateur = utilisateur;
    }

    public String getLibelle() {
        return libelle;
    }

    public void setLibelle(String libelle) {
        this.libelle = libelle;
    }

    public String getRue() {
        return rue;
    }

    public void setRue(String rue) {
        this.rue = rue;
    }

    public String getVille() {
        return ville;
    }

    public void setVille(String ville) {
        this.ville = ville;
    }

    public String getPays() {
        return pays;
    }

    public void setPays(String pays) {
        this.pays = pays;
    }

    public String getTelephone() {
        return telephone;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public boolean isParDefaut() {
        return parDefaut;
    }

    public void setParDefaut(boolean parDefaut) {
        this.parDefaut = parDefaut;
    }
}