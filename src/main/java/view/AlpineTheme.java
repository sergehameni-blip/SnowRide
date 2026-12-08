package view;

import enumeration.EtatArc;
import enumeration.NiveauPiste;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.border.Border;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

public final class AlpineTheme {

    // Palette principale SnowRide
    public static final Color BLEU_GLACIER   = new Color(0xB9, 0xDC, 0xEB); // #B9DCEB
    public static final Color BLEU_ALPIN     = new Color(0x28, 0x78, 0xA8); // #2878A8
    public static final Color BLEU_NUIT      = new Color(0x10, 0x2B, 0x46); // #102B46
    public static final Color BLANC_NEIGE    = new Color(0xF7, 0xFA, 0xFC); // #F7FAFC
    public static final Color GRIS_MONTAGNE  = new Color(0xE7, 0xED, 0xF2); // #E7EDF2
    public static final Color VERT_SAPIN     = new Color(0x28, 0x59, 0x43); // #285943
    public static final Color ORANGE_SOLAIRE = new Color(0xF2, 0xA5, 0x41); // #F2A541

    // Couleurs informatives réglementaires (pistes & remontées)
    public static final Color PISTE_VERTE    = new Color(0x2E, 0xA0, 0x43);
    public static final Color PISTE_BLEUE    = new Color(0x28, 0x78, 0xA8);
    public static final Color PISTE_ROUGE    = new Color(0xD9, 0x38, 0x3A);
    public static final Color PISTE_NOIRE    = new Color(0x1B, 0x24, 0x30);
    public static final Color ARC_FERME      = new Color(0x94, 0xA3, 0xB8);

    public static final Color REMONTEE_OUVERTE = new Color(0x28, 0x8A, 0x56);
    public static final Color REMONTEE_FERMEE  = new Color(0xD9, 0x38, 0x3A);

    // Typographie cohérente
    public static final Font FONT_HERO       = new Font("Segoe UI", Font.BOLD, 30);
    public static final Font FONT_SUBHERO    = new Font("Segoe UI", Font.PLAIN, 15);
    public static final Font FONT_TITLE      = new Font("Segoe UI", Font.BOLD, 17);
    public static final Font FONT_SUBTITLE   = new Font("Segoe UI", Font.BOLD, 13);
    public static final Font FONT_BODY       = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_SMALL      = new Font("Segoe UI", Font.PLAIN, 11);
    public static final Font FONT_MONO       = new Font("Consolas", Font.PLAIN, 13);

    private static volatile boolean animationsActivees = true;

    private AlpineTheme() {}

    public static boolean isAnimationsActivees() {
        return animationsActivees;
    }

    public static void setAnimationsActivees(boolean activees) {
        animationsActivees = activees;
    }

    public static Color couleurPiste(NiveauPiste niveau, EtatArc etat) {
        if (etat == EtatArc.FERME) {
            return ARC_FERME;
        }
        if (niveau == null) {
            return BLEU_ALPIN;
        }
        return switch (niveau) {
            case VERTE -> PISTE_VERTE;
            case BLEUE -> PISTE_BLEUE;
            case ROUGE -> PISTE_ROUGE;
            case NOIRE -> PISTE_NOIRE;
        };
    }

    public static Color couleurRemontee(EtatArc etat) {
        return etat == EtatArc.FERME ? REMONTEE_FERMEE : REMONTEE_OUVERTE;
    }

    public static Border bordureCarte() {
        return BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(0xC9, 0xD6, 0xE2), 1, true),
                BorderFactory.createEmptyBorder(12, 14, 12, 14)
        );
    }

    public static JButton creerBoutonAlpin(String texte, Color fond, Color texteCouleur) {
        JButton btn = new JButton(texte) {
            private boolean hovered = false;
            {
                addMouseListener(new MouseAdapter() {
                    @Override
                    public void mouseEntered(MouseEvent e) {
                        hovered = true;
                        repaint();
                    }
                    @Override
                    public void mouseExited(MouseEvent e) {
                        hovered = false;
                        repaint();
                    }
                });
            }
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color base = isEnabled() ? fond : ARC_FERME;
                Color fill = hovered && isEnabled() ? eclaircir(base, 0.14f) : base;
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 12, 12);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_SUBTITLE);
        btn.setForeground(texteCouleur);
        btn.setContentAreaFilled(false);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setOpaque(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(BorderFactory.createEmptyBorder(9, 16, 9, 16));
        return btn;
    }

    public static Color eclaircir(Color c, float ratio) {
        int r = Math.min(255, (int) (c.getRed() + (255 - c.getRed()) * ratio));
        int g = Math.min(255, (int) (c.getGreen() + (255 - c.getGreen()) * ratio));
        int b = Math.min(255, (int) (c.getBlue() + (255 - c.getBlue()) * ratio));
        return new Color(r, g, b, c.getAlpha());
    }
}
