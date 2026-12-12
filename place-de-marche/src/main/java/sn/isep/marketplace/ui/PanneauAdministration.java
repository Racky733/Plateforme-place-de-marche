package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sn.isep.marketplace.modele.Boutique;
import sn.isep.marketplace.modele.Categorie;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.StatutBoutique;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.service.BoutiqueService;
import sn.isep.marketplace.service.CatalogueService;

public class PanneauAdministration extends JPanel {

    private final Utilisateur admin;
    private final BoutiqueService boutiqueService;
    private final CatalogueService catalogueService;

    private final JComboBox<StatutBoutique> filtreStatut = new JComboBox<>(StatutBoutique.values());

    private final DefaultTableModel modeleBoutiques = new DefaultTableModel(
            new String[] { "Boutique", "Description", "Reversement", "Statut" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableBoutiques = new JTable(modeleBoutiques);
    private List<Boutique> boutiquesAffichees = new ArrayList<>();

    private final DefaultTableModel modeleCategories = new DefaultTableModel(
            new String[] { "Catégorie", "Catégorie parente", "Commission" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableCategories = new JTable(modeleCategories);
    private List<Categorie> categoriesAffichees = new ArrayList<>();

    public PanneauAdministration(Utilisateur admin, BoutiqueService boutiqueService, CatalogueService catalogueService) {
        super(new BorderLayout(0, 20));
        this.admin = admin;
        this.boutiqueService = boutiqueService;
        this.catalogueService = catalogueService;
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        JPanel contenu = new JPanel(new GridLayout(2, 1, 0, 16));
        contenu.add(creerCarteBoutiques());
        contenu.add(creerCarteCategories());

        add(Theme.titrePage("Administration"), BorderLayout.NORTH);
        add(contenu, BorderLayout.CENTER);

        rafraichirBoutiques();
        rafraichirCategories();
    }

    private JPanel creerCarteBoutiques() {
        Bouton boutonValider = Bouton.principal("Valider");
        Bouton boutonRejeter = Bouton.secondaire("Rejeter");
        Bouton boutonSuspendre = Bouton.secondaire("Suspendre");
        Bouton boutonReactiver = Bouton.secondaire("Réactiver");

        boutonValider.addActionListener(e -> changerStatut("valider"));
        boutonRejeter.addActionListener(e -> changerStatut("rejeter"));
        boutonSuspendre.addActionListener(e -> changerStatut("suspendre"));
        boutonReactiver.addActionListener(e -> changerStatut("reactiver"));
        filtreStatut.addActionListener(e -> rafraichirBoutiques());

        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        barre.setOpaque(false);
        barre.add(new JLabel("Afficher :"));
        barre.add(filtreStatut);
        barre.add(boutonValider);
        barre.add(boutonRejeter);
        barre.add(boutonSuspendre);
        barre.add(boutonReactiver);

        Theme.styliser(tableBoutiques);
        tableBoutiques.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        JPanel interieur = new JPanel(new BorderLayout(0, 10));
        interieur.setOpaque(false);
        interieur.add(barre, BorderLayout.NORTH);
        interieur.add(Theme.defilement(tableBoutiques), BorderLayout.CENTER);
        return Theme.carte("Boutiques", interieur);
    }

    private JPanel creerCarteCategories() {
        Bouton boutonNouvelle = Bouton.principal("+ Nouvelle catégorie");
        boutonNouvelle.addActionListener(e -> nouvelleCategorie());

        JPanel barre = new JPanel(new FlowLayout(FlowLayout.LEFT, 0, 0));
        barre.setOpaque(false);
        barre.add(boutonNouvelle);

        Theme.styliser(tableCategories);

        JPanel interieur = new JPanel(new BorderLayout(0, 10));
        interieur.setOpaque(false);
        interieur.add(barre, BorderLayout.NORTH);
        interieur.add(Theme.defilement(tableCategories), BorderLayout.CENTER);
        return Theme.carte("Catégories", interieur);
    }

    private void rafraichirBoutiques() {
        try {
            StatutBoutique statut = (StatutBoutique) filtreStatut.getSelectedItem();
            boutiquesAffichees = boutiqueService.listerBoutiques(admin, statut);
            modeleBoutiques.setRowCount(0);
            for (Boutique b : boutiquesAffichees) {
                modeleBoutiques.addRow(new Object[] { b.getNom(), b.getDescription(),
                        b.getCoordonneesReversement(), b.getStatut() });
            }
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void changerStatut(String action) {
        int ligne = tableBoutiques.getSelectedRow();
        if (ligne < 0) {
            afficherErreur("Sélectionnez d'abord une boutique dans le tableau.");
            return;
        }
        long id = boutiquesAffichees.get(ligne).getId();
        try {
            if (action.equals("valider")) {
                boutiqueService.valider(admin, id);
            } else if (action.equals("rejeter")) {
                boutiqueService.rejeter(admin, id);
            } else if (action.equals("suspendre")) {
                boutiqueService.suspendre(admin, id);
            } else {
                boutiqueService.reactiver(admin, id);
            }
            rafraichirBoutiques();
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void rafraichirCategories() {
        try {
            categoriesAffichees = catalogueService.listerCategories();
            modeleCategories.setRowCount(0);
            for (Categorie cat : categoriesAffichees) {
                String taux = cat.getTauxCommission() == null ? "-"
                        : cat.getTauxCommission().multiply(new BigDecimal("100")).stripTrailingZeros().toPlainString() + " %";
                modeleCategories.addRow(new Object[] { cat.getNom(), nomParent(cat), taux });
            }
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private String nomParent(Categorie cat) {
        if (cat.getParent() == null) {
            return "-";
        }
        for (Categorie autre : categoriesAffichees) {
            if (autre.getId().equals(cat.getParent().getId())) {
                return autre.getNom();
            }
        }
        return "-";
    }

    private void nouvelleCategorie() {
        JTextField champNom = Theme.champTexte();
        JTextField champTaux = Theme.champTexte();
        JComboBox<String> choixParent = new JComboBox<>();
        choixParent.addItem("(aucune : catégorie principale)");
        for (Categorie cat : categoriesAffichees) {
            choixParent.addItem(cat.getNom());
        }

        JPanel formulaire = new JPanel(new GridLayout(3, 2, 10, 10));
        formulaire.add(new JLabel("Nom"));
        formulaire.add(champNom);
        formulaire.add(new JLabel("Catégorie parente"));
        formulaire.add(choixParent);
        formulaire.add(new JLabel("Commission (%)"));
        formulaire.add(champTaux);

        int reponse = JOptionPane.showConfirmDialog(this, formulaire, "Nouvelle catégorie",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (reponse != JOptionPane.OK_OPTION) {
            return;
        }
        try {
            Categorie parent = null;
            if (choixParent.getSelectedIndex() > 0) {
                parent = categoriesAffichees.get(choixParent.getSelectedIndex() - 1);
            }
            BigDecimal taux = null;
            if (!champTaux.getText().isBlank()) {
                taux = new BigDecimal(champTaux.getText().trim()).divide(new BigDecimal("100"));
            }
            catalogueService.creerCategorie(admin, champNom.getText().trim(), parent, taux);
            rafraichirCategories();
        } catch (NumberFormatException e) {
            afficherErreur("La commission doit être un nombre, par exemple 8 pour 8 %.");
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
