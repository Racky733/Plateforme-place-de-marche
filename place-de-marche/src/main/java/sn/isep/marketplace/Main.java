package sn.isep.marketplace;

//import java.sql.Connection;

//import sn.isep.marketplace.util.ConnexionBD;
import sn.isep.marketplace.util.MotDePasse;

public class Main {
    public static void main(String[] args) throws Exception {
        /*ConnexionBD bd = ConnexionBD.depuisFichier("config.properties");
        try (Connection c = bd.ouvrir()) {
        System.out.println("Connecté : " + c.getMetaData().getDatabaseProductVersion());*/

        String sel = MotDePasse.genererSel();
        String h = MotDePasse.hacher("passer123", sel);
        System.out.println(MotDePasse.verifier("passer123", sel, h)); // true attendu
        System.out.println(MotDePasse.verifier("faux", sel, h));      // false attendu
}
    }
