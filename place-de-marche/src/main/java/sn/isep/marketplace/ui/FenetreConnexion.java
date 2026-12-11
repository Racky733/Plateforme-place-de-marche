package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JComponent;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;

import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.service.CompteService;
import sn.isep.marketplace.util.ConnexionBD;

public class FenetreConnexion extends JFrame {

    private final ConnexionBD bd;
    private final CompteService compteService;

    private final JTextField champEmail = Theme.champTexte();
    private final JPasswordField champMotDePasse = Theme.champMotDePasse();

    private final JTextField champNom = Theme.champTexte();
    private final JTextField champEmailInscription = Theme.champTexte();
    private final JTextField champTelephone = Theme.champTexte();
    private final JPasswordField champMotDePasseInscription = Theme.champMotDePasse();

    private final CardLayout cartes = new CardLayout();
    private final JPanel formulaires = new JPanel(cartes);

    public FenetreConnexion(ConnexionBD bd) {
        super("Place de marché");
        this.bd = bd;
        this.compteService = new CompteService(bd);

        formulaires.setBackground(Color.WHITE);
        formulaires.add(creerFormulaireConnexion(), "connexion");
        formulaires.add(creerFormulaireInscription(), "inscription");

        JPanel droite = new JPanel(new GridBagLayout());
        droite.setBackground(Color.WHITE);
        droite.add(formulaires);

        JPanel contenu = new JPanel(new GridLayout(1, 2));
        contenu.add(creerPanneauMarque());
        contenu.add(droite);
        add(contenu);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 560);
        setLocationRelativeTo(null);
    }

    private JPanel creerPanneauMarque() {
        JLabel logo = new JLabel("◆ Marketplace");
        logo.setFont(Theme.POLICE_GRAS);
        logo.setForeground(Color.WHITE);

        JLabel slogan = new JLabel("<html>Achetez et vendez<br>en toute confiance.</html>");
        slogan.setFont(Theme.POLICE_GEANTE);
        slogan.setForeground(Color.WHITE);

        JLabel detail = new JLabel("<html>Des centaines de boutiques vérifiées,<br>des prix clairs, un stock à jour.</html>");
        detail.setFont(Theme.POLICE);
        detail.setForeground(new Color(0xFC, 0xE7, 0xF3));

        JPanel textes = new JPanel(new BorderLayout(0, 14));
        textes.setOpaque(false);
        textes.add(slogan, BorderLayout.NORTH);
        textes.add(detail, BorderLayout.CENTER);

        JPanel panneau = new JPanel(new BorderLayout());
        panneau.setBackground(Theme.PRINCIPALE);
        panneau.setBorder(BorderFactory.createEmptyBorder(40, 40, 40, 40));
        panneau.add(logo, BorderLayout.NORTH);
        panneau.add(textes, BorderLayout.SOUTH);
        return panneau;
    }

    private JPanel creerFormulaireConnexion() {
        Bouton bouton = Bouton.principal("Se connecter");
        bouton.addActionListener(e -> seConnecter());
        champMotDePasse.addActionListener(e -> seConnecter());

        return creerFormulaire("Bon retour", "Connectez-vous à votre compte.",
                new JComponent[] { Theme.libelle("E-mail"), champEmail,
                        Theme.libelle("Mot de passe"), champMotDePasse },
                bouton, lien("Pas encore de compte ? Créer un compte", "inscription"));
    }

    private JPanel creerFormulaireInscription() {
        Bouton bouton = Bouton.principal("Créer mon compte");
        bouton.addActionListener(e -> sInscrire());

        return creerFormulaire("Créer un compte", "C'est gratuit et rapide.",
                new JComponent[] { Theme.libelle("Nom complet"), champNom,
                        Theme.libelle("E-mail"), champEmailInscription,
                        Theme.libelle("Téléphone"), champTelephone,
                        Theme.libelle("Mot de passe (8 caractères min.)"), champMotDePasseInscription },
                bouton, lien("Déjà inscrit ? Se connecter", "connexion"));
    }

    private JPanel creerFormulaire(String titre, String sousTitre, JComponent[] champs, Bouton bouton, JLabel lien) {
        JPanel formulaire = new JPanel();
        formulaire.setLayout(new BoxLayout(formulaire, BoxLayout.Y_AXIS));
        formulaire.setBackground(Color.WHITE);

        JLabel labelTitre = Theme.titrePage(titre);
        JLabel labelSousTitre = new JLabel(sousTitre);
        labelSousTitre.setForeground(Theme.TEXTE_DOUX);
        ajouter(formulaire, labelTitre, 4);
        ajouter(formulaire, labelSousTitre, 24);

        for (int i = 0; i < champs.length; i++) {
            boolean estLibelle = (i % 2 == 0);
            ajouter(formulaire, champs[i], estLibelle ? 6 : 14);
        }

        bouton.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 44));
        ajouter(formulaire, bouton, 16);
        ajouter(formulaire, lien, 0);
        return formulaire;
    }

    private void ajouter(JPanel panneau, JComponent composant, int espaceApres) {
        composant.setAlignmentX(LEFT_ALIGNMENT);
        if (composant instanceof JTextField) {
            composant.setMaximumSize(new java.awt.Dimension(Integer.MAX_VALUE, 40));
        }
        panneau.add(composant);
        panneau.add(javax.swing.Box.createVerticalStrut(espaceApres));
    }

    private JLabel lien(String texte, String carte) {
        JLabel lien = new JLabel(texte);
        lien.setForeground(Theme.PRINCIPALE);
        lien.setCursor(new Cursor(Cursor.HAND_CURSOR));
        lien.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                cartes.show(formulaires, carte);
            }
        });
        return lien;
    }

    private void seConnecter() {
        String email = champEmail.getText().trim();
        String motDePasse = new String(champMotDePasse.getPassword());
        try {
            Utilisateur u = compteService.connecter(email, motDePasse);
            new FenetrePrincipale(bd, u).setVisible(true);
            dispose();
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void sInscrire() {
        try {
            compteService.inscrire(champNom.getText().trim(),
                    champEmailInscription.getText().trim(),
                    new String(champMotDePasseInscription.getPassword()),
                    champTelephone.getText().trim());
            JOptionPane.showMessageDialog(this, "Compte créé. Vous pouvez vous connecter.");
            champEmail.setText(champEmailInscription.getText().trim());
            cartes.show(formulaires, "connexion");
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
