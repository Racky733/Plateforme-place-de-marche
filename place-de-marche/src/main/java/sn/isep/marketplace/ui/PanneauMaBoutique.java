package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.util.Optional;

import javax.swing.BorderFactory;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.service.BoutiqueService;

public class PanneauMaBoutique extends JPanel {

    private final Utilisateur utilisateur;
    private final BoutiqueService boutiqueService;
    private final JPanel zone = new JPanel(new BorderLayout());

    public PanneauMaBoutique(Utilisateur utilisateur, BoutiqueService boutiqueService) {
        super(new BorderLayout(0, 20));
        this.utilisateur = utilisateur;
        this.boutiqueService = boutiqueService;
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        add(Theme.titrePage("Ma boutique"), BorderLayout.NORTH);
        add(zone, BorderLayout.CENTER);
        afficher();
    }

    private void afficher() {
        zone.removeAll();
        try {
            Optional<Boutique> boutique = boutiqueService.trouverBoutiqueDe(utilisateur);
            if (boutique.isPresent()) {
                zone.add(carteStatut(boutique.get()), BorderLayout.NORTH);
            } else {
                zone.add(formulaireDemande(), BorderLayout.NORTH);
            }
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
        zone.revalidate();
        zone.repaint();
    }

    private JPanel carteStatut(Boutique b) {
        String message;
        if (b.getStatut() == StatutBoutique.EN_ATTENTE) {
            message = "Votre demande est en attente de validation par l'administrateur.";
        } else if (b.getStatut() == StatutBoutique.VALIDEE) {
            message = "Votre boutique est validée. Si le menu « Mes offres » n'apparaît pas, reconnectez-vous.";
        } else if (b.getStatut() == StatutBoutique.SUSPENDUE) {
            message = "Votre boutique est suspendue : vos offres ne sont plus visibles.";
        } else {
            message = "Votre demande a été rejetée.";
        }

        JLabel nom = new JLabel(b.getNom() + "  -  " + b.getStatut());
        nom.setFont(Theme.POLICE_GRAS);
        JLabel texte = new JLabel(message);
        texte.setForeground(Theme.TEXTE_DOUX);

        JPanel contenu = new JPanel(new GridLayout(2, 1, 0, 8));
        contenu.setOpaque(false);
        contenu.add(nom);
        contenu.add(texte);
        return Theme.carte(null, contenu);
    }

    private JPanel formulaireDemande() {
        JTextField champNom = Theme.champTexte();
        JTextField champDescription = Theme.champTexte();
        JTextField champReversement = Theme.champTexte();

        JPanel champs = new JPanel(new GridLayout(6, 1, 0, 6));
        champs.setOpaque(false);
        champs.add(Theme.libelle("Nom de la boutique"));
        champs.add(champNom);
        champs.add(Theme.libelle("Description"));
        champs.add(champDescription);
        champs.add(Theme.libelle("Coordonnées de reversement (ex. Orange Money 77 000 00 00)"));
        champs.add(champReversement);

        Bouton bouton = Bouton.principal("Envoyer ma demande");
        bouton.addActionListener(e -> {
            try {
                boutiqueService.demanderOuverture(utilisateur, champNom.getText().trim(),
                        champDescription.getText().trim(), champReversement.getText().trim());
                JOptionPane.showMessageDialog(this, "Demande envoyée ! L'administrateur va l'examiner.");
                afficher();
            } catch (OperationInterditeException ex) {
                afficherErreur(ex.getMessage());
            } catch (SQLException ex) {
                afficherErreur("Problème de base de données : " + ex.getMessage());
            }
        });

        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(bouton, BorderLayout.WEST);

        JPanel contenu = new JPanel(new BorderLayout(0, 16));
        contenu.setOpaque(false);
        contenu.add(new JLabel("Vous voulez vendre sur la plateforme ? Demandez l'ouverture de votre boutique."), BorderLayout.NORTH);
        contenu.add(champs, BorderLayout.CENTER);
        contenu.add(bas, BorderLayout.SOUTH);
        return Theme.carte("Ouvrir ma boutique", contenu);
    }

    private void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
