package sn.isep.marketplace.ui;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;

import sn.isep.marketplace.util.ConnexionBD;

public class Application {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> demarrer());
    }

    private static void demarrer() {
        try {
            ConnexionBD bd = ConnexionBD.depuisFichier("config.properties");
            new FenetreConnexion(bd).setVisible(true);
        } catch (Exception e) {
            JOptionPane.showMessageDialog(null, "Impossible de démarrer : " + e.getMessage(),
                    "Erreur", JOptionPane.ERROR_MESSAGE);
        }
    }
}
