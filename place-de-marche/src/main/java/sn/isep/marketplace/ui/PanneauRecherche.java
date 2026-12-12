package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.ListSelectionModel;
import javax.swing.table.DefaultTableModel;

import sn.isep.marketplace.dao.RechercheDao;
import sn.isep.marketplace.modele.AttributProduit;
import sn.isep.marketplace.modele.CritereRecherche;
import sn.isep.marketplace.modele.Offre;
import sn.isep.marketplace.modele.OperationInterditeException;
import sn.isep.marketplace.modele.Produit;
import sn.isep.marketplace.modele.ProduitTrouve;
import sn.isep.marketplace.modele.ResultatRecherche;
import sn.isep.marketplace.modele.ValeurFacette;
import sn.isep.marketplace.service.CatalogueService;
import sn.isep.marketplace.service.RechercheService;

/** Écran de recherche à facettes (EF-30) : filtres à gauche, résultats paginés à droite. */
public class PanneauRecherche extends JPanel {

    private static final NumberFormat FORMAT_PRIX = NumberFormat.getInstance(Locale.FRANCE);

    private final RechercheService rechercheService;
    private final CatalogueService catalogueService;

    private final JTextField champTexte = Theme.champTexte();
    private final JComboBox<String> choixTri = new JComboBox<>(new String[] {
            CritereRecherche.TRI_PERTINENCE, CritereRecherche.TRI_PRIX_CROISSANT,
            CritereRecherche.TRI_PRIX_DECROISSANT, CritereRecherche.TRI_NOUVEAUTE });
    private final JTextField champPrixMin = Theme.champTexte();
    private final JTextField champPrixMax = Theme.champTexte();
    private final JCheckBox caseDisponible = new JCheckBox("Disponible uniquement");
    private final JComboBox<String> choixNote = new JComboBox<>(new String[] {
            "Toutes les notes", "4 étoiles et plus", "3 étoiles et plus", "2 étoiles et plus" });

    private final JPanel zoneFacettes = new JPanel();
    private final Map<String, Set<String>> selection = new LinkedHashMap<>();

    private final DefaultTableModel modele = new DefaultTableModel(
            new String[] { "Produit", "Marque", "À partir de", "Offres", "En stock" }, 0) {
        @Override
        public boolean isCellEditable(int ligne, int colonne) {
            return false;
        }
    };
    private final JTable table = new JTable(modele);
    private List<ProduitTrouve> produitsAffiches = new ArrayList<>();

    private final JLabel labelPage = new JLabel();
    private int page = 1;
    private int nombrePages = 1;

    public PanneauRecherche(RechercheService rechercheService, CatalogueService catalogueService) {
        super(new BorderLayout(20, 20));
        this.rechercheService = rechercheService;
        this.catalogueService = catalogueService;
        setBorder(BorderFactory.createEmptyBorder(28, 32, 28, 32));

        add(creerBarreHaut(), BorderLayout.NORTH);
        add(creerColonneFiltres(), BorderLayout.WEST);
        add(creerZoneResultats(), BorderLayout.CENTER);

        rechercher(1);
    }

    // ---------- Construction de l'écran ----------

    private JPanel creerBarreHaut() {
        Bouton boutonRechercher = Bouton.principal("Rechercher");
        boutonRechercher.addActionListener(e -> rechercher(1));
        champTexte.addActionListener(e -> rechercher(1));
        choixTri.addActionListener(e -> rechercher(1));

        JPanel droite = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        droite.add(new JLabel("Trier par"));
        droite.add(choixTri);
        droite.add(boutonRechercher);

        JPanel recherche = new JPanel(new BorderLayout(10, 0));
        recherche.add(champTexte, BorderLayout.CENTER);
        recherche.add(droite, BorderLayout.EAST);

        JPanel haut = new JPanel(new BorderLayout(0, 16));
        haut.add(Theme.titrePage("Recherche"), BorderLayout.NORTH);
        haut.add(recherche, BorderLayout.CENTER);
        return haut;
    }

    private JComponent creerColonneFiltres() {
        zoneFacettes.setLayout(new BoxLayout(zoneFacettes, BoxLayout.Y_AXIS));
        zoneFacettes.setBackground(Theme.CARTE);

        JScrollPane defilement = Theme.defilement(zoneFacettes);
        defilement.getVerticalScrollBar().setUnitIncrement(16);
        defilement.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        JPanel carte = Theme.carte("Filtres", defilement);
        carte.setPreferredSize(new Dimension(270, 0));

        caseDisponible.setOpaque(false);
        caseDisponible.setFont(Theme.POLICE);
        caseDisponible.addActionListener(e -> rechercher(1));
        choixNote.addActionListener(e -> rechercher(1));
        champPrixMin.addActionListener(e -> rechercher(1));
        champPrixMax.addActionListener(e -> rechercher(1));
        return carte;
    }

    private JPanel creerZoneResultats() {
        Theme.styliser(table);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseClicked(MouseEvent e) {
                if (e.getClickCount() == 2) {
                    afficherFiche();
                }
            }
        });

        Bouton precedent = Bouton.secondaire("< Précédent");
        Bouton suivant = Bouton.secondaire("Suivant >");
        precedent.addActionListener(e -> {
            if (page > 1) {
                rechercher(page - 1);
            }
        });
        suivant.addActionListener(e -> {
            if (page < nombrePages) {
                rechercher(page + 1);
            }
        });

        JPanel pagination = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        pagination.setOpaque(false);
        pagination.add(precedent);
        pagination.add(suivant);

        JLabel aide = new JLabel("Double-cliquez sur un produit pour voir sa fiche et ses offres.");
        aide.setForeground(Theme.TEXTE_DOUX);

        aide.setFont(Theme.POLICE_PETITE);
        labelPage.setForeground(Theme.TEXTE_DOUX);

        JPanel bas = new JPanel(new BorderLayout());
        bas.setOpaque(false);
        bas.add(labelPage, BorderLayout.WEST);
        bas.add(pagination, BorderLayout.EAST);

        JPanel interieur = new JPanel(new BorderLayout(0, 10));
        interieur.setOpaque(false);
        interieur.add(aide, BorderLayout.NORTH);
        interieur.add(Theme.defilement(table), BorderLayout.CENTER);
        interieur.add(bas, BorderLayout.SOUTH);
        return Theme.carte("Résultats", interieur);
    }

    // ---------- Recherche ----------

    private void rechercher(int numeroPage) {
        try {
            CritereRecherche critere = new CritereRecherche();
            critere.setTexte(champTexte.getText());
            critere.setTri((String) choixTri.getSelectedItem());
            critere.setPage(numeroPage);
            critere.setPrixMin(lirePrix(champPrixMin));
            critere.setPrixMax(lirePrix(champPrixMax));
            critere.setDisponibleSeulement(caseDisponible.isSelected());
            if (choixNote.getSelectedIndex() > 0) {
                critere.setNoteMin(5 - choixNote.getSelectedIndex());
            }

            List<Long> categoriesCochees = new ArrayList<>();
            for (Map.Entry<String, Set<String>> facette : selection.entrySet()) {
                for (String code : facette.getValue()) {
                    if (facette.getKey().equals(RechercheDao.FACETTE_CATEGORIE)) {
                        categoriesCochees.add(Long.parseLong(code));
                    } else if (facette.getKey().equals(RechercheDao.FACETTE_MARQUE)) {
                        critere.getMarques().add(code);
                    } else if (facette.getKey().equals(RechercheDao.FACETTE_VENDEUR)) {
                        critere.getBoutiques().add(Long.parseLong(code));
                    } else {
                        critere.cocherAttribut(facette.getKey(), code);
                    }
                }
            }

            ResultatRecherche resultat = rechercheService.rechercher(critere, categoriesCochees);
            afficherResultats(resultat, critere);
            afficherFacettes(resultat);
        } catch (NumberFormatException e) {
            afficherErreur("Les prix doivent être des nombres.");
        } catch (OperationInterditeException e) {
            afficherErreur(e.getMessage());
        } catch (SQLException e) {
            afficherErreur("Problème de base de données : " + e.getMessage());
        }
    }

    private BigDecimal lirePrix(JTextField champ) {
        String texte = champ.getText().trim().replace(" ", "");
        return texte.isEmpty() ? null : new BigDecimal(texte);
    }

    private void afficherResultats(ResultatRecherche resultat, CritereRecherche critere) {
        produitsAffiches = resultat.getProduits();
        modele.setRowCount(0);
        for (ProduitTrouve p : produitsAffiches) {
            modele.addRow(new Object[] { p.getNom(), p.getMarque(),
                    FORMAT_PRIX.format(p.getPrixMin()) + " FCFA", p.getNombreOffres(),
                    p.getStockDisponible() > 0 ? "Oui" : "Rupture" });
        }
        page = critere.getPage();
        nombrePages = Math.max(1, (resultat.getTotal() + critere.getTaillePage() - 1) / critere.getTaillePage());
        labelPage.setText(resultat.getTotal() + " produit(s)  -  page " + page + " / " + nombrePages);
    }

    private void afficherFacettes(ResultatRecherche resultat) {
        zoneFacettes.removeAll();

        for (Map.Entry<String, List<ValeurFacette>> facette : resultat.getFacettes().entrySet()) {
            String nomFacette = facette.getKey();
            Set<String> cochees = selection.containsKey(nomFacette) ? selection.get(nomFacette) : new LinkedHashSet<>();
            if (facette.getValue().isEmpty() && cochees.isEmpty()) {
                continue;
            }
            ajouterTitre(nomFacette);

            Set<String> affichees = new LinkedHashSet<>();
            for (ValeurFacette v : facette.getValue()) {
                ajouterCase(nomFacette, v.getCode(), v.getLibelle() + " (" + v.getNombre() + ")", cochees.contains(v.getCode()));
                affichees.add(v.getCode());
            }
            for (String code : cochees) {
                if (!affichees.contains(code)) {
                    ajouterCase(nomFacette, code, code + " (0)", true);
                }
            }
        }

        ajouterTitre("Prix (FCFA)");
        JPanel prix = new JPanel(new java.awt.GridLayout(1, 2, 8, 0));
        prix.setOpaque(false);
        prix.setAlignmentX(LEFT_ALIGNMENT);
        prix.setMaximumSize(new Dimension(230, 40));
        champPrixMin.setColumns(6);
        champPrixMax.setColumns(6);
        champPrixMin.setToolTipText("Minimum");
        champPrixMax.setToolTipText("Maximum");
        prix.add(champPrixMin);
        prix.add(champPrixMax);
        zoneFacettes.add(prix);
        zoneFacettes.add(Box.createVerticalStrut(4));
        JLabel aidePrix = new JLabel("min / max, puis Entrée");
        aidePrix.setFont(Theme.POLICE_PETITE);
        aidePrix.setForeground(Theme.TEXTE_DOUX);
        aidePrix.setAlignmentX(LEFT_ALIGNMENT);
        zoneFacettes.add(aidePrix);

        ajouterTitre("Disponibilité et avis");
        caseDisponible.setAlignmentX(LEFT_ALIGNMENT);
        zoneFacettes.add(caseDisponible);
        choixNote.setAlignmentX(LEFT_ALIGNMENT);
        choixNote.setMaximumSize(new Dimension(230, 30));
        zoneFacettes.add(choixNote);

        zoneFacettes.add(Box.createVerticalStrut(16));
        Bouton effacer = Bouton.secondaire("Effacer les filtres");
        effacer.setAlignmentX(LEFT_ALIGNMENT);
        effacer.addActionListener(e -> {
            selection.clear();
            champPrixMin.setText("");
            champPrixMax.setText("");
            caseDisponible.setSelected(false);
            choixNote.setSelectedIndex(0);
            rechercher(1);
        });
        zoneFacettes.add(effacer);

        zoneFacettes.revalidate();
        zoneFacettes.repaint();
    }

    private void ajouterTitre(String titre) {
        zoneFacettes.add(Box.createVerticalStrut(12));
        JLabel label = Theme.libelle(titre);
        label.setAlignmentX(LEFT_ALIGNMENT);
        zoneFacettes.add(label);
        zoneFacettes.add(Box.createVerticalStrut(4));
    }

    private void ajouterCase(String facette, String code, String texte, boolean cochee) {
        JCheckBox caseACocher = new JCheckBox(texte, cochee);
        caseACocher.setOpaque(false);
        caseACocher.setFont(Theme.POLICE);
        caseACocher.setAlignmentX(LEFT_ALIGNMENT);
        caseACocher.addActionListener(e -> {
            if (!selection.containsKey(facette)) {
                selection.put(facette, new LinkedHashSet<>());
            }
            if (caseACocher.isSelected()) {
                selection.get(facette).add(code);
            } else {
                selection.get(facette).remove(code);
                if (selection.get(facette).isEmpty()) {
                    selection.remove(facette);
                }
            }
            rechercher(1);
        });
        zoneFacettes.add(caseACocher);
    }

    // ---------- Fiche produit ----------

    private void afficherFiche() {
        int ligne = table.getSelectedRow();
        if (ligne < 0) {
            return;
        }
        try {
            Produit p = catalogueService.ficheProduit(produitsAffiches.get(ligne).getProduitId());
            StringBuilder texte = new StringBuilder();
            texte.append(p.getNom()).append(" - ").append(p.getMarque()).append("\n\n");
            texte.append(p.getDescription() == null ? "" : p.getDescription()).append("\n\n");
            for (AttributProduit a : p.getAttributs()) {
                texte.append("- ").append(a.getNom()).append(" : ").append(a.getValeur()).append("\n");
            }
            texte.append("\nOffres :\n");
            for (Offre o : catalogueService.listerOffresDuProduit(p)) {
                texte.append("- Boutique n°").append(o.getBoutique().getId()).append(", ").append(o.getEtat())
                        .append(", ").append(FORMAT_PRIX.format(o.getPrix())).append(" FCFA, ")
                        .append(o.getStockDisponible()).append(" en stock\n");
            }
            JOptionPane.showMessageDialog(this, texte.toString(), "Fiche produit", JOptionPane.PLAIN_MESSAGE);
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
