package sn.isep.marketplace.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;

import javax.swing.BorderFactory;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.UIManager;
import javax.swing.border.Border;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;

public class Theme {

    public static final Color PRINCIPALE = new Color(0xEC, 0x48, 0x99);
    public static final Color PRINCIPALE_SURVOL = new Color(0xDB, 0x27, 0x77);
    public static final Color MENU = new Color(0x50, 0x07, 0x24);
    public static final Color MENU_SURVOL = new Color(0x83, 0x18, 0x43);
    public static final Color FOND = new Color(0xFD, 0xF2, 0xF8);
    public static final Color CARTE = Color.WHITE;
    public static final Color BORDURE = new Color(0xFB, 0xCF, 0xE8);
    public static final Color TEXTE = new Color(0x11, 0x18, 0x27);
    public static final Color TEXTE_DOUX = new Color(0x6B, 0x72, 0x80);
    public static final Color SELECTION = new Color(0xFC, 0xE7, 0xF3);

    public static final Font POLICE = new Font("Segoe UI", Font.PLAIN, 14);
    public static final Font POLICE_GRAS = new Font("Segoe UI", Font.BOLD, 14);
    public static final Font POLICE_PETITE = new Font("Segoe UI", Font.PLAIN, 12);
    public static final Font POLICE_TITRE = new Font("Segoe UI", Font.BOLD, 24);
    public static final Font POLICE_GEANTE = new Font("Segoe UI", Font.BOLD, 34);

    public static void appliquer() {
        UIManager.put("Label.font", POLICE);
        UIManager.put("Label.foreground", TEXTE);
        UIManager.put("TextField.font", POLICE);
        UIManager.put("PasswordField.font", POLICE);
        UIManager.put("TextArea.font", POLICE);
        UIManager.put("Table.font", POLICE);
        UIManager.put("Panel.background", FOND);
        UIManager.put("OptionPane.messageFont", POLICE);
        UIManager.put("OptionPane.buttonFont", POLICE_GRAS);
        UIManager.put("ScrollBar.width", 10);
    }

    public static Border bordureChamp() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1, true),
                BorderFactory.createEmptyBorder(8, 12, 8, 12));
    }

    public static JTextField champTexte() {
        JTextField champ = new JTextField(22);
        champ.setBorder(bordureChamp());
        return champ;
    }

    public static JPasswordField champMotDePasse() {
        JPasswordField champ = new JPasswordField(22);
        champ.setBorder(bordureChamp());
        return champ;
    }

    public static JLabel titrePage(String texte) {
        JLabel titre = new JLabel(texte);
        titre.setFont(POLICE_TITRE);
        titre.setForeground(TEXTE);
        return titre;
    }

    public static JLabel libelle(String texte) {
        JLabel label = new JLabel(texte);
        label.setFont(POLICE_GRAS);
        label.setForeground(TEXTE_DOUX);
        return label;
    }

    public static JPanel carte(String titre, JComponent contenu) {
        JPanel carte = new JPanel(new BorderLayout(0, 10));
        carte.setBackground(CARTE);
        carte.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDURE, 1, true),
                BorderFactory.createEmptyBorder(16, 18, 16, 18)));
        if (titre != null) {
            JLabel label = new JLabel(titre);
            label.setFont(POLICE_GRAS);
            carte.add(label, BorderLayout.NORTH);
        }
        carte.add(contenu, BorderLayout.CENTER);
        return carte;
    }

    public static JScrollPane defilement(JComponent contenu) {
        JScrollPane defilement = new JScrollPane(contenu);
        defilement.setBorder(BorderFactory.createEmptyBorder());
        defilement.getViewport().setBackground(CARTE);
        return defilement;
    }

    public static void styliser(JTable table) {
        table.setRowHeight(38);
        table.setShowGrid(false);
        table.setShowHorizontalLines(true);
        table.setGridColor(BORDURE);
        table.setIntercellSpacing(new java.awt.Dimension(0, 1));
        table.setSelectionBackground(SELECTION);
        table.setSelectionForeground(TEXTE);
        table.setBackground(CARTE);
        table.setFillsViewportHeight(true);

        DefaultTableCellRenderer cellules = new DefaultTableCellRenderer();
        cellules.setBorder(BorderFactory.createEmptyBorder(0, 12, 0, 12));
        table.setDefaultRenderer(Object.class, cellules);

        JTableHeader entete = table.getTableHeader();
        entete.setReorderingAllowed(false);
        DefaultTableCellRenderer enteteRendu = new DefaultTableCellRenderer();
        enteteRendu.setFont(POLICE_PETITE);
        enteteRendu.setForeground(TEXTE_DOUX);
        enteteRendu.setBackground(CARTE);
        enteteRendu.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDURE),
                BorderFactory.createEmptyBorder(10, 12, 10, 12)));
        entete.setDefaultRenderer((t, valeur, sel, focus, ligne, col) -> {
            JLabel l = (JLabel) enteteRendu.getTableCellRendererComponent(t, valeur, sel, focus, ligne, col);
            l.setText(valeur.toString().toUpperCase());
            l.setFont(new Font("Segoe UI", Font.BOLD, 11));
            return l;
        });
    }
}
