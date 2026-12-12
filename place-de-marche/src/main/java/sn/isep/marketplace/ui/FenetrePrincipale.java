package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;

import sn.isep.marketplace.modele.Role;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.service.BoutiqueService;
import sn.isep.marketplace.service.CatalogueService;
import sn.isep.marketplace.service.RechercheService;
import sn.isep.marketplace.service.StockService;
import sn.isep.marketplace.util.ConnexionBD;

public class FenetrePrincipale extends JFrame {

    private final Utilisateur utilisateur;

    private final CardLayout cartes = new CardLayout();
    private final JPanel pages = new JPanel(cartes);
    private final JPanel menu = new JPanel();
    private Bouton boutonActif;

    public FenetrePrincipale(ConnexionBD bd, Utilisateur utilisateur) {
        super("Place de marché");
        this.utilisateur = utilisateur;

        menu.setLayout(new BoxLayout(menu, BoxLayout.Y_AXIS));
        menu.setBackground(Theme.MENU);
        menu.setPreferredSize(new Dimension(220, 0));
        menu.setBorder(BorderFactory.createEmptyBorder(24, 14, 20, 14));

        JLabel logo = new JLabel("Marketplace");
        logo.setFont(Theme.POLICE_GRAS.deriveFont(18f));
        logo.setForeground(Color.WHITE);
        logo.setAlignmentX(LEFT_ALIGNMENT);
        menu.add(logo);
        menu.add(Box.createVerticalStrut(30));

        ajouterPage("Recherche", new PanneauRecherche(new RechercheService(bd), new CatalogueService(bd)));
        ajouterPage("Catalogue", new PanneauCatalogue(new CatalogueService(bd)));
        if (utilisateur.getRole() == Role.VENDEUR) {
            ajouterPage("Mes offres", new PanneauMesOffres(utilisateur, new CatalogueService(bd), new StockService(bd)));
        }
        if (utilisateur.getRole() != Role.ADMIN) {
            ajouterPage("Ma boutique", new PanneauMaBoutique(utilisateur, new BoutiqueService(bd)));
        }
        if (utilisateur.getRole() == Role.ADMIN) {
            ajouterPage("Administration", new PanneauAdministration(utilisateur, new BoutiqueService(bd), new CatalogueService(bd)));
        }

        menu.add(Box.createVerticalGlue());
        menu.add(carteUtilisateur());

        add(menu, BorderLayout.WEST);
        add(pages, BorderLayout.CENTER);

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 720);
        setLocationRelativeTo(null);
    }

    private void ajouterPage(String nom, JPanel page) {
        pages.add(page, nom);

        Bouton bouton = new Bouton(nom, Theme.MENU, Theme.MENU_SURVOL, new Color(0xD1, 0xD5, 0xDB));
        bouton.setHorizontalAlignment(SwingConstants.LEFT);
        bouton.setAlignmentX(LEFT_ALIGNMENT);
        bouton.setMaximumSize(new Dimension(Integer.MAX_VALUE, 42));
        bouton.addActionListener(e -> afficher(nom, bouton));
        menu.add(bouton);
        menu.add(Box.createVerticalStrut(6));

        if (boutonActif == null) {
            afficher(nom, bouton);
        }
    }

    private void afficher(String nom, Bouton bouton) {
        if (boutonActif != null) {
            boutonActif.setForeground(new Color(0xD1, 0xD5, 0xDB));
            boutonActif.setFont(Theme.POLICE);
        }
        bouton.setForeground(Color.WHITE);
        bouton.setFont(Theme.POLICE_GRAS);
        boutonActif = bouton;
        cartes.show(pages, nom);
    }

    private JPanel carteUtilisateur() {
        JLabel nom = new JLabel(utilisateur.getNom());
        nom.setFont(Theme.POLICE_GRAS);
        nom.setForeground(Color.WHITE);

        JLabel role = new JLabel(utilisateur.getRole().toString());
        role.setFont(Theme.POLICE_PETITE);
        role.setForeground(new Color(0x9C, 0xA3, 0xAF));

        JPanel carte = new JPanel(new BorderLayout(0, 2));
        carte.setBackground(Theme.MENU_SURVOL);
        carte.setBorder(BorderFactory.createEmptyBorder(10, 12, 10, 12));
        carte.setAlignmentX(LEFT_ALIGNMENT);
        carte.setMaximumSize(new Dimension(Integer.MAX_VALUE, 60));
        carte.add(nom, BorderLayout.NORTH);
        carte.add(role, BorderLayout.SOUTH);
        return carte;
    }
}
