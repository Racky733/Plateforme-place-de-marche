package sn.isep.marketplace.modele;

import java.time.LocalDateTime;

public class Utilisateur {
    private Long id;
    private String nom;
    private String email;
    private String motDePasseHash;
    private String sel;
    private String telephone;
    private Role role;
    private LocalDateTime dateInscription;

    public Utilisateur(Long id, String nom, String email, String motDePasseHash,
    String sel,String telephone, Role role, LocalDateTime dateInscription){

        this.id = id;
        this.nom = nom;
        this.email = email;
        this.motDePasseHash = motDePasseHash;
        this.sel = sel;
        this.telephone = telephone;
        this.role = role;
        this.dateInscription = dateInscription;
    }

    public Utilisateur(){}

    public boolean aLeRole(Role role){
        return this.role == role;
    }
     
    public void setId(Long id) {
        this.id = id;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public void setMotDePasseHash(String motDePasseHash) {
        this.motDePasseHash = motDePasseHash;
    }

    public void setSel(String sel) {
        this.sel = sel;
    }

    public void setTelephone(String telephone) {
        this.telephone = telephone;
    }

    public void setRole(Role role) {
        this.role = role;
    }

    public void setDateInscription(LocalDateTime dateInscription) {
        this.dateInscription = dateInscription;
    }

    public Long getId(){
        return id;
    }
    public String getNom(){
        return nom;
    }
    public String getEmail(){
        return email;
    }
    public String getMotDePasseHash(){
        return motDePasseHash;
    }
    public String getSel(){
        return sel;
    }
    public String getTelephone(){
        return telephone;
    }
    public Role getRole(){
        return role;
    }
    public LocalDateTime getDateInscription(){
        return dateInscription;
    }

}
