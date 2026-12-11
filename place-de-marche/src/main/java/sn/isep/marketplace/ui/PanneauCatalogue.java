package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.GridLayout;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sn.isep.marketplace.modele.AttributProduit;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.service.CatalogueService;

public class PanneauCatalogue extends JPanel {

    private static final NumberFormat FORMAT_PRIX = NumberFormat.getInstance(Locale.FRANCE);

    private final CatalogueService catalogueService;

    private final JTextField champRecherche = Theme.champTexte();

    private final DefaultTableModel modeleProduits = new DefaultTableModel(new String[] { "Produit", "Marque" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableProduits = new JTable(modeleProduits);
    private List<Produit> produitsAffiches = new ArrayList<>();

    private final JTextArea zoneFiche = new JTextArea(8, 30);

    private final DefaultTableModel modeleOffres = new DefaultTableModel(
            new String[] { "Boutique", "État", "Prix", "Disponible" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable tableOffres = new JTable(modeleOffres);

    public PanneauCatalogue(CatalogueService catalogueService) {
        super(new BorderLayout(0, 20));
        this.catalogueService = catalogueService;
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        Bouton boutonRechercher = Bouton.principal("Rechercher");
        boutonRechercher.addActionListener(e -> rechercher());
        champRecherche.addActionListener(e -> rechercher());

        JPanel recherche = new JPanel(new BorderLayout(10, 0));
        recherche.add(champRecherche, BorderLayout.CENTER);
        recherche.add(boutonRechercher, BorderLayout.EAST);

        JPanel barre = new JPanel(new BorderLayout(0, 16));
        barre.add(Theme.titrePage("Catalogue"), BorderLayout.NORTH);
        barre.add(recherche, BorderLayout.CENTER);

        Theme.styliser(tableProduits);
        Theme.styliser(tableOffres);
        zoneFiche.setFont(Theme.POLICE);
        tableProduits.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        tableProduits.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting()) {
                afficherFiche();
            }
        });

        zoneFiche.setEditable(false);
        zoneFiche.setLineWrap(true);
        zoneFiche.setWrapStyleWord(true);

        JPanel droite = new JPanel(new GridLayout(2, 1, 16, 16));
        droite.add(Theme.carte("Fiche produit", Theme.defilement(zoneFiche)));
        droite.add(Theme.carte("Offres disponibles", Theme.defilement(tableOffres)));

        JPanel centre = new JPanel(new GridLayout(1, 2, 16, 16));
        centre.add(Theme.carte("Produits", Theme.defilement(tableProduits)));
        centre.add(droite);

        add(barre, BorderLayout.NORTH);
        add(centre, BorderLayout.CENTER);

        rechercher();
    }

    private void rechercher() {
        try {
            produitsAffiches = catalogueService.rechercherProduits(champRecherche.getText().trim());
            modeleProduits.setRowCount(0);
            for (Produit p : produitsAffiches) {
                modeleProduits.addRow(new Object[] { p.getNom(), p.getMarque() });
            }
            zoneFiche.setText("");
            modeleOffres.setRowCount(0);
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void afficherFiche() {
        int ligne = tableProduits.getSelectedRow();
        if (ligne < 0) {
            return;
        }
        try {
            Produit p = catalogueService.ficheProduit(produitsAffiches.get(ligne).getId());

            StringBuilder texte = new StringBuilder();
            texte.append(p.getNom()).append("\n");
            texte.append("Marque : ").append(p.getMarque()).append("\n\n");
            texte.append(p.getDescription() == null ? "" : p.getDescription()).append("\n\n");
            for (AttributProduit a : p.getAttributs()) {
                texte.append("- ").append(a.getNom()).append(" : ").append(a.getValeur()).append("\n");
            }
            zoneFiche.setText(texte.toString());
            zoneFiche.setCaretPosition(0);

            modeleOffres.setRowCount(0);
            for (Offre o : catalogueService.listerOffresDuProduit(p)) {
                modeleOffres.addRow(new Object[] { "Boutique n°" + o.getBoutique().getId(), o.getEtat(),
                        FORMAT_PRIX.format(o.getPrix()) + " FCFA", o.getStockDisponible() });
            }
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
