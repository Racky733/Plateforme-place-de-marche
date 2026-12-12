package sn.isep.marketplace.modele;

/** Une case à cocher d'une facette : « Couleur : Noir (12) » (EF-11). */
public class ValeurFacette {

    private final String code;
    private final String libelle;
    private final int nombre;

    public ValeurFacette(String code, String libelle, int nombre) {
        this.code = code;
        this.libelle = libelle;
        this.nombre = nombre;
    }

    /** Ce qu'on met dans le critère (id de catégorie, nom de marque, valeur d'attribut...). */
    public String getCode() { return code; }
    /** Ce qu'on affiche à l'écran. */
    public String getLibelle() { return libelle; }
    public int getNombre() { return nombre; }
}
