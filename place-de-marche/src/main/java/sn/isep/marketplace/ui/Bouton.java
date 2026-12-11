package sn.isep.marketplace.ui;

import java.awt.Color;
import java.awt.Cursor;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;

import javax.swing.BorderFactory;
import javax.swing.JButton;

public class Bouton extends JButton {

    private final Color couleur;
    private final Color couleurSurvol;

    public Bouton(String texte, Color couleur, Color couleurSurvol, Color couleurTexte) {
        super(texte);
        this.couleur = couleur;
        this.couleurSurvol = couleurSurvol;
        setForeground(couleurTexte);
        setFont(Theme.POLICE_GRAS);
        setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        setContentAreaFilled(false);
        setFocusPainted(false);
        setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    public static Bouton principal(String texte) {
        return new Bouton(texte, Theme.PRINCIPALE, Theme.PRINCIPALE_SURVOL, Color.WHITE);
    }

    public static Bouton secondaire(String texte) {
        return new Bouton(texte, Theme.BORDURE, new Color(0xD1, 0xD5, 0xDB), Theme.TEXTE);
    }

    @Override
    protected void paintComponent(Graphics g) {
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setColor(getModel().isRollover() ? couleurSurvol : couleur);
        g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
        g2.dispose();
        super.paintComponent(g);
    }
}
