package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sn.isep.marketplace.modele.EtatOffre;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.Utilisateur;
import sn.isep.marketplace.service.CatalogueService;
import sn.isep.marketplace.service.StockService;

public class PanneauMesOffres extends JPanel {

    private static final NumberFormat FORMAT_PRIX = NumberFormat.getInstance(Locale.FRANCE);

    private final Utilisateur vendeur;
    private final CatalogueService catalogueService;
    private final StockService stockService;

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] { "Produit", "État", "Prix", "Stock dispo", "Réservé", "Statut" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);
    private List<Offre> offresAffichees = new ArrayList<>();

    public PanneauMesOffres(Utilisateur vendeur, CatalogueService catalogueService, StockService stockService) {
        super(new BorderLayout(0, 20));
        this.vendeur = vendeur;
        this.catalogueService = catalogueService;
        this.stockService = stockService;
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        Bouton boutonNouvelle = Bouton.principal("+ Nouvelle offre");
        Bouton boutonPrix = Bouton.secondaire("Modifier le prix");
        Bouton boutonStock = Bouton.secondaire("Ajouter du stock");
        Bouton boutonActiver = Bouton.secondaire("Activer / Désactiver");

        boutonNouvelle.addActionListener(e -> nouvelleOffre());
        boutonPrix.addActionListener(e -> modifierPrix());
        boutonStock.addActionListener(e -> ajouterStock());
        boutonActiver.addActionListener(e -> activerOuDesactiver());

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        boutons.add(boutonNouvelle);
        boutons.add(boutonPrix);
        boutons.add(boutonStock);
        boutons.add(boutonActiver);

        JPanel haut = new JPanel(new BorderLayout(0, 16));
        haut.add(Theme.titrePage("Mes offres"), BorderLayout.NORTH);
        haut.add(boutons, BorderLayout.CENTER);

        Theme.styliser(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);

        add(haut, BorderLayout.NORTH);
        add(Theme.carte(null, Theme.defilement(table)), BorderLayout.CENTER);

        rafraichir();
    }

    private void rafraichir() {
        try {
            offresAffichees = catalogueService.listerMesOffres(vendeur);
            modele.setRowCount(0);
            for (Offre o : offresAffichees) {
                modele.addRow(new Object[] {
                        o.getProduit().getNom(),
                        o.getEtat(),
                        FORMAT_PRIX.format(o.getPrix()) + " FCFA",
                        o.getStockDisponible(),
                        o.getStockReserve(),
                        o.isActive() ? "En vente" : "Désactivée" });
            }
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private Offre offreSelectionnee() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            afficherErreur("Sélectionnez d'abord une offre dans le tableau.");
            return null;
        }
        return offresAffichees.get(ligne);
    }

    private void nouvelleOffre() {
        try {
            List<Produit> produits = catalogueService.rechercherProduits("");
            if (produits.isEmpty()) {
                afficherErreur("Aucun produit dans le catalogue.");
                return;
            }
            JComboBox<String> choixProduit = new JComboBox<>();
            for (Produit p : produits) {
                choixProduit.addItem(p.getNom());
            }
            JComboBox<EtatOffre> choixEtat = new JComboBox<>(EtatOffre.values());
            JTextField champPrix = Theme.champTexte();
            JTextField champStock = Theme.champTexte();

            JPanel formulaire = new JPanel(new GridLayout(4, 2, 10, 10));
            formulaire.add(new JLabel("Produit"));
            formulaire.add(choixProduit);
            formulaire.add(new JLabel("État"));
            formulaire.add(choixEtat);
            formulaire.add(new JLabel("Prix (FCFA)"));
            formulaire.add(champPrix);
            formulaire.add(new JLabel("Stock initial"));
            formulaire.add(champStock);

            int reponse = JOptionPane.showConfirmDialog(this, formulaire, "Nouvelle offre",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (reponse != JOptionPane.OK_OPTION) {
                return;
            }

            Produit produit = produits.get(choixProduit.getSelectedIndex());
            EtatOffre etat = (EtatOffre) choixEtat.getSelectedItem();
            BigDecimal prix = new BigDecimal(champPrix.getText().trim());
            int stock = Integer.parseInt(champStock.getText().trim());

            catalogueService.publierOffre(vendeur, produit, prix, etat, stock);
            rafraichir();
        } catch (NumberFormatException e) {
            afficherErreur("Le prix et le stock doivent être des nombres.");
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void modifierPrix() {
        Offre offre = offreSelectionnee();
        if (offre == null) {
            return;
        }
        String saisie = JOptionPane.showInputDialog(this, "Nouveau prix (FCFA) :", offre.getPrix().toPlainString());
        if (saisie == null) {
            return;
        }
        try {
            offre.setPrix(new BigDecimal(saisie.trim()));
            catalogueService.modifierOffre(vendeur, offre);
            rafraichir();
        } catch (NumberFormatException e) {
            afficherErreur("Le prix doit être un nombre.");
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void ajouterStock() {
        Offre offre = offreSelectionnee();
        if (offre == null) {
            return;
        }
        String saisie = JOptionPane.showInputDialog(this, "Quantité à ajouter :");
        if (saisie == null) {
            return;
        }
        try {
            stockService.approvisionner(vendeur, offre.getId(), Integer.parseInt(saisie.trim()), "Réapprovisionnement");
            rafraichir();
        } catch (NumberFormatException e) {
            afficherErreur("La quantité doit être un nombre entier.");
        } catch (IllegalArgumentException e) {
            afficherErreur("La quantité doit être positive.");
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void activerOuDesactiver() {
        Offre offre = offreSelectionnee();
        if (offre == null) {
            return;
        }
        try {
            offre.setActive(!offre.isActive());
            catalogueService.modifierOffre(vendeur, offre);
            rafraichir();
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
            rafraichir();
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private void afficherErreur(String message) {
        JOptionPane.showMessageDialog(this, message, "Erreur", JOptionPane.ERROR_MESSAGE);
    }
}
