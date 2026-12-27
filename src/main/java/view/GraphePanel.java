package view;

import domaineskiable.Arc;
import domaineskiable.DomaineSkiable;
import domaineskiable.Graphe;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import enumeration.EtatArc;
import enumeration.NiveauPiste;

import javax.swing.JPanel;
import java.awt.BasicStroke;
import java.awt.Color;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.RenderingHints;
import java.awt.geom.AffineTransform;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class GraphePanel extends JPanel {

    private DomaineSkiable domaine;
    private final Map<String, int[]> positionsSommets = new HashMap<>();
    private List<Arc> cheminSurbrillance = new ArrayList<>();

    public GraphePanel() {
        setBackground(AlpineTheme.BLEU_NUIT);
    }

    public void setDomaine(DomaineSkiable domaine) {
        this.domaine = domaine;
        this.cheminSurbrillance.clear();
        calculerLayout();
        repaint();
    }

    public void surlignerItineraire(List<Arc> arcs) {
        this.cheminSurbrillance = arcs != null ? new ArrayList<>(arcs) : new ArrayList<>();
        repaint();
    }

    private void calculerLayout() {
        positionsSommets.clear();
        if (domaine == null || domaine.getGraphe() == null) {
            return;
        }

        List<Sommet> sommets = new ArrayList<>(domaine.getGraphe().getSommets());
        if (sommets.isEmpty()) return;

        int minAlt = sommets.stream().mapToInt(Sommet::getAltitude).min().orElse(1000);
        int maxAlt = sommets.stream().mapToInt(Sommet::getAltitude).max().orElse(3000);
        int altDelta = Math.max(1, maxAlt - minAlt);

        int w = Math.max(600, getWidth() > 0 ? getWidth() : 650);
        int h = Math.max(450, getHeight() > 0 ? getHeight() : 500);

        int paddingX = 80;
        int paddingTop = 60;
        int paddingBottom = 60;
        int innerH = h - paddingTop - paddingBottom;
        int innerW = w - (2 * paddingX);

        int n = sommets.size();
        for (int i = 0; i < n; i++) {
            Sommet s = sommets.get(i);
            // Y inversement proportionnel a l'altitude (plus haute altitude = plus haut sur l'ecran)
            double altRatio = (double) (s.getAltitude() - minAlt) / altDelta;
            int y = paddingTop + (int) ((1.0 - altRatio) * innerH);

            // Repartition X
            int x = paddingX + (int) ((double) i / (Math.max(1, n - 1)) * innerW);
            positionsSommets.put(s.getId(), new int[]{x, y});
        }
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g;
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

        if (domaine == null || domaine.getGraphe() == null) {
            g2.setColor(new Color(150, 165, 185));
            g2.setFont(new Font("Segoe UI", Font.BOLD, 15));
            g2.drawString("Aucun domaine skiable charge.", 30, 40);
            return;
        }

        if (positionsSommets.isEmpty() || getWidth() > 0 && Math.abs(positionsSommets.values().iterator().next()[0] - 80) < 2) {
            calculerLayout();
        }

        Graphe graphe = domaine.getGraphe();

        // 1. Dessiner le titre et la legende
        dessinerLegende(g2);

        // 2. Dessiner les Arcs (Pistes et Remontees)
        for (Arc arc : graphe.getArcs()) {
            boolean enSurbrillance = cheminSurbrillance.contains(arc);
            dessinerArc(g2, arc, enSurbrillance);
        }

        // 3. Dessiner les Sommets
        for (Sommet s : graphe.getSommets()) {
            dessinerSommet(g2, s);
        }
    }

    private void dessinerArc(Graphics2D g2, Arc arc, boolean surbrillance) {
        int[] p1 = positionsSommets.get(arc.getSommetDepart().getId());
        int[] p2 = positionsSommets.get(arc.getSommetArrivee().getId());
        if (p1 == null || p2 == null) return;

        int x1 = p1[0], y1 = p1[1];
        int x2 = p2[0], y2 = p2[1];

        Color couleurArc;
        float epaisseur = surbrillance ? 4.5f : 2.0f;

        if (arc.getEtat() == EtatArc.FERME) {
            couleurArc = AlpineTheme.ARC_FERME;
        } else if (arc instanceof Piste piste) {
            couleurArc = AlpineTheme.couleurPiste(piste.getNiveau(), piste.getEtat());
        } else if (arc instanceof RemonteeMecanique rm) {
            couleurArc = AlpineTheme.couleurRemontee(rm.getEtat());
        } else {
            couleurArc = Color.LIGHT_GRAY;
        }

        if (surbrillance) {
            couleurArc = AlpineTheme.ORANGE_SOLAIRE;
        }

        g2.setColor(couleurArc);

        if (arc instanceof RemonteeMecanique) {
            // Ligne en pointilles pour remontee mecanique
            float[] dash = {6.0f, 4.0f};
            g2.setStroke(new BasicStroke(epaisseur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10.0f, dash, 0.0f));
        } else {
            g2.setStroke(new BasicStroke(epaisseur, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
        }

        // Trace direct
        g2.drawLine(x1, y1, x2, y2);

        // Fleche d'orientation directionnelle
        dessinerFleche(g2, x1, y1, x2, y2, couleurArc, surbrillance ? 8 : 6);
    }

    private void dessinerFleche(Graphics2D g2, int x1, int y1, int x2, int y2, Color color, int taille) {
        double dx = x2 - x1;
        double dy = y2 - y1;
        double dist = Math.hypot(dx, dy);
        if (dist < 1) return;

        // Placer la fleche a 65% du segment
        double posX = x1 + dx * 0.65;
        double posY = y1 + dy * 0.65;
        double angle = Math.atan2(dy, dx);

        AffineTransform old = g2.getTransform();
        g2.translate(posX, posY);
        g2.rotate(angle);
        g2.setColor(color);
        int[] xPoints = {0, -taille, -taille};
        int[] yPoints = {0, -taille / 2, taille / 2};
        g2.fillPolygon(xPoints, yPoints, 3);
        g2.setTransform(old);
    }

    private void dessinerSommet(Graphics2D g2, Sommet s) {
        int[] p = positionsSommets.get(s.getId());
        if (p == null) return;
        int x = p[0];
        int y = p[1];
        int r = 14;

        // Disque exterieur
        g2.setColor(new Color(41, 128, 185));
        g2.fillOval(x - r, y - r, r * 2, r * 2);

        // Disque interieur
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2.0f));
        g2.drawOval(x - r, y - r, r * 2, r * 2);

        // ID du sommet au centre
        g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
        FontMetrics fm = g2.getFontMetrics();
        int textW = fm.stringWidth(s.getId());
        int textH = fm.getAscent() - 2;
        g2.setColor(Color.WHITE);
        g2.drawString(s.getId(), x - textW / 2, y + textH / 2);

        // Nom et Altitude au-dessus
        g2.setColor(new Color(230, 240, 255));
        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        String label = s.getNom() + " (" + s.getAltitude() + "m)";
        int labelW = g2.getFontMetrics().stringWidth(label);
        g2.drawString(label, x - labelW / 2, y - r - 4);
    }

    private void dessinerLegende(Graphics2D g2) {
        g2.setFont(new Font("Segoe UI", Font.BOLD, 13));
        g2.setColor(Color.WHITE);
        g2.drawString(" " + (domaine != null ? domaine.getNom() : "") + " - Vue Graphique du Domaine", 15, 25);

        g2.setFont(new Font("Segoe UI", Font.PLAIN, 10));
        int lx = 15;
        int ly = 45;

        // Legendes
        dessinerPuce(g2, lx, ly, new Color(46, 204, 113), "Piste Verte");
        dessinerPuce(g2, lx + 90, ly, new Color(52, 152, 219), "Piste Bleue");
        dessinerPuce(g2, lx + 180, ly, new Color(231, 76, 60), "Piste Rouge");
        dessinerPuce(g2, lx + 270, ly, new Color(60, 60, 60), "Piste Noire");
        dessinerPuce(g2, lx + 360, ly, AlpineTheme.REMONTEE_OUVERTE, "--- Remontee Mecanique");
    }

    private void dessinerPuce(Graphics2D g2, int x, int y, Color c, String text) {
        g2.setColor(c);
        g2.fillRect(x, y - 8, 12, 10);
        g2.setColor(Color.LIGHT_GRAY);
        g2.drawString(text, x + 16, y);
    }
}
