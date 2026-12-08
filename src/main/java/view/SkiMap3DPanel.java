package view;

import domaineskiable.Arc;
import domaineskiable.DomaineSkiable;
import domaineskiable.Graphe;
import domaineskiable.Piste;
import domaineskiable.PointInteret;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import enumeration.EtatArc;
import enumeration.NiveauPiste;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Cursor;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.FontMetrics;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.Point;
import java.awt.Polygon;
import java.awt.RenderingHints;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.event.MouseWheelEvent;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class SkiMap3DPanel extends JPanel {

    private DomaineSkiable domaine;
    private List<Arc> itineraireActif = new ArrayList<>();

    // Paramètres de caméra 3D
    private double yaw = -0.52;
    private double pitch = 0.48;
    private double zoom = 1.05;
    private double panX = 0.0;
    private double panY = 20.0;

    // Coordonnées 3D normalisées des sommets [-1..1, alt 0..1, -1..1]
    private final Map<String, double[]> coords3D = new HashMap<>();
    private final Map<String, Point> projSommets = new HashMap<>();

    // Filtres interactifs (Lumiplan style)
    private boolean filtreOuvertsUniquement = false;
    private boolean filtreVerte = true;
    private boolean filtreBleue = true;
    private boolean filtreRouge = true;
    private boolean filtreNoire = true;
    private boolean filtreRemontees = true;
    private boolean filtrePOI = true;

    // Survol & sélection
    private Arc arcSurvole;
    private Arc arcSelectionne;
    private Point derniereSouris;
    private boolean panMode = false;
    private float animPhase = 0.0f;

    private final JLabel infoDetailLabel;
    private final Canvas3D canvas;

    public SkiMap3DPanel() {
        setLayout(new BorderLayout());
        setBackground(AlpineTheme.GRIS_MONTAGNE);

        canvas = new Canvas3D();
        infoDetailLabel = new JLabel("<html><i>Cliquez ou survolez une piste / remontée sur la carte 3D pour voir ses détails.</i></html>");
        infoDetailLabel.setFont(AlpineTheme.FONT_SMALL);
        infoDetailLabel.setForeground(AlpineTheme.BLEU_NUIT);

        add(creerSidebarFiltres(), BorderLayout.WEST);
        add(canvas, BorderLayout.CENTER);

        demarrerAnimationCabines();
    }

    private JPanel creerSidebarFiltres() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AlpineTheme.BLANC_NEIGE);
        sidebar.setPreferredSize(new Dimension(245, 0));
        sidebar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0xD0, 0xDB, 0xE5)),
                BorderFactory.createEmptyBorder(14, 14, 14, 14)
        ));

        JLabel title = new JLabel("🏔️ Carte 3D & Filtres");
        title.setFont(AlpineTheme.FONT_TITLE);
        title.setForeground(AlpineTheme.BLEU_NUIT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Glisser = Pivoter • Molette = Zoom");
        subtitle.setFont(AlpineTheme.FONT_SMALL);
        subtitle.setForeground(AlpineTheme.BLEU_ALPIN);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(12));

        // Filtre ouvert uniquement
        JCheckBox cbOuverts = creerCheckbox("Ouverts uniquement", false, e -> {
            filtreOuvertsUniquement = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        });
        sidebar.add(cbOuverts);
        sidebar.add(Box.createVerticalStrut(10));

        JLabel secPistes = new JLabel("PISTES DE SKI");
        secPistes.setFont(AlpineTheme.FONT_SMALL);
        secPistes.setForeground(AlpineTheme.BLEU_ALPIN);
        secPistes.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(secPistes);
        sidebar.add(Box.createVerticalStrut(4));

        sidebar.add(creerCheckbox("● Pistes Vertes (Facile)", true, e -> {
            filtreVerte = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_VERTE));
        sidebar.add(creerCheckbox("● Pistes Bleues (Moyen)", true, e -> {
            filtreBleue = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_BLEUE));
        sidebar.add(creerCheckbox("● Pistes Rouges (Difficile)", true, e -> {
            filtreRouge = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_ROUGE));
        sidebar.add(creerCheckbox("● Pistes Noires (Expert)", true, e -> {
            filtreNoire = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_NOIRE));

        sidebar.add(Box.createVerticalStrut(10));
        JLabel secInfra = new JLabel("INFRASTRUCTURES");
        secInfra.setFont(AlpineTheme.FONT_SMALL);
        secInfra.setForeground(AlpineTheme.BLEU_ALPIN);
        secInfra.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(secInfra);
        sidebar.add(Box.createVerticalStrut(4));

        sidebar.add(creerCheckbox("🚡 Remontées mécaniques", true, e -> {
            filtreRemontees = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.REMONTEE_OUVERTE));
        sidebar.add(creerCheckbox("📍 Points d'intérêt (POI)", true, e -> {
            filtrePOI = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.ORANGE_SOLAIRE));

        sidebar.add(Box.createVerticalStrut(10));
        sidebar.add(creerCheckbox("⚡ Animations actives", AlpineTheme.isAnimationsActivees(), e -> {
            AlpineTheme.setAnimationsActivees(((JCheckBox) e.getSource()).isSelected());
            canvas.repaint();
        }));

        sidebar.add(Box.createVerticalStrut(12));
        JPanel camControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        camControls.setOpaque(false);
        camControls.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnZoomIn = AlpineTheme.creerBoutonAlpin("+", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnZoomIn.addActionListener(e -> { zoom = Math.min(2.4, zoom + 0.15); canvas.repaint(); });
        JButton btnZoomOut = AlpineTheme.creerBoutonAlpin("-", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnZoomOut.addActionListener(e -> { zoom = Math.max(0.55, zoom - 0.15); canvas.repaint(); });
        JButton btnReset = AlpineTheme.creerBoutonAlpin("Réinitialiser", AlpineTheme.BLEU_NUIT, AlpineTheme.BLANC_NEIGE);
        btnReset.addActionListener(e -> {
            yaw = -0.52; pitch = 0.48; zoom = 1.05; panX = 0; panY = 20;
            canvas.repaint();
        });

        camControls.add(btnZoomIn);
        camControls.add(btnZoomOut);
        camControls.add(btnReset);
        sidebar.add(camControls);

        sidebar.add(Box.createVerticalGlue());

        // Carte de détails de l'élément sélectionné
        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(AlpineTheme.GRIS_MONTAGNE);
        detailBox.setBorder(AlpineTheme.bordureCarte());
        detailBox.setAlignmentX(LEFT_ALIGNMENT);
        detailBox.setMaximumSize(new Dimension(225, 165));
        detailBox.add(infoDetailLabel, BorderLayout.CENTER);
        sidebar.add(detailBox);

        return sidebar;
    }

    private JCheckBox creerCheckbox(String label, boolean selected, java.awt.event.ActionListener listener) {
        return creerCheckbox(label, selected, listener, AlpineTheme.BLEU_NUIT);
    }

    private JCheckBox creerCheckbox(String label, boolean selected, java.awt.event.ActionListener listener, Color fg) {
        JCheckBox cb = new JCheckBox(label, selected);
        cb.setOpaque(false);
        cb.setFont(AlpineTheme.FONT_BODY);
        cb.setForeground(fg);
        cb.setAlignmentX(LEFT_ALIGNMENT);
        cb.setFocusPainted(false);
        cb.addActionListener(listener);
        return cb;
    }

    public void setDomaine(DomaineSkiable domaine) {
        this.domaine = domaine;
        this.itineraireActif.clear();
        this.arcSurvole = null;
        this.arcSelectionne = null;
        calculerCoordonnees3D();
        canvas.repaint();
    }

    public void surlignerItineraire(List<Arc> arcs) {
        this.itineraireActif = arcs != null ? new ArrayList<>(arcs) : new ArrayList<>();
        canvas.repaint();
    }

    private void calculerCoordonnees3D() {
        coords3D.clear();
        if (domaine == null || domaine.getGraphe() == null) return;

        List<Sommet> sommets = new ArrayList<>(domaine.getGraphe().getSommets());
        if (sommets.isEmpty()) return;

        sommets.sort(Comparator.comparing(Sommet::getAltitude).reversed().thenComparing(Sommet::getId));
        int minAlt = sommets.stream().mapToInt(Sommet::getAltitude).min().orElse(1000);
        int maxAlt = sommets.stream().mapToInt(Sommet::getAltitude).max().orElse(2800);
        int deltaAlt = Math.max(1, maxAlt - minAlt);

        int n = sommets.size();
        for (int i = 0; i < n; i++) {
            Sommet s = sommets.get(i);
            double altNorm = (double) (s.getAltitude() - minAlt) / deltaAlt; // 0 (bas) -> 1 (sommet)
            // Répartition spatiale illustrative cohérente en arc de massif alpin
            double angle = (n == 1) ? 0.0 : -1.1 + (2.2 * i / (n - 1));
            double x = Math.sin(angle) * (0.45 + 0.45 * (1.0 - altNorm * 0.5));
            double z = -0.65 + altNorm * 1.15 + ((i % 2 == 0) ? -0.15 : 0.15);
            double y = altNorm; // hauteur 3D proportionnelle à l'altitude réelle
            coords3D.put(s.getId(), new double[]{x, y, z});
        }
    }

    private void demarrerAnimationCabines() {
        Timer t = new Timer(50, e -> {
            if (!AlpineTheme.isAnimationsActivees()) return;
            animPhase = (animPhase + 0.015f) % 1.0f;
            if (isShowing()) {
                canvas.repaint();
            }
        });
        t.start();
    }

    private class Canvas3D extends JPanel {
        Canvas3D() {
            setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
            addMouseListener(new MouseAdapter() {
                @Override
                public void mousePressed(MouseEvent e) {
                    derniereSouris = e.getPoint();
                    panMode = (e.getButton() == MouseEvent.BUTTON3) || e.isShiftDown();
                }

                @Override
                public void mouseClicked(MouseEvent e) {
                    Arc hit = trouverArcProche(e.getPoint());
                    arcSelectionne = hit;
                    mettreAJourDetailsArc(hit);
                    repaint();
                }
            });

            addMouseMotionListener(new MouseMotionAdapter() {
                @Override
                public void mouseDragged(MouseEvent e) {
                    if (derniereSouris == null) return;
                    int dx = e.getX() - derniereSouris.x;
                    int dy = e.getY() - derniereSouris.y;
                    if (panMode) {
                        panX += dx;
                        panY += dy;
                    } else {
                        yaw += dx * 0.008;
                        pitch = Math.max(0.15, Math.min(1.15, pitch + dy * 0.006));
                    }
                    derniereSouris = e.getPoint();
                    repaint();
                }

                @Override
                public void mouseMoved(MouseEvent e) {
                    Arc hit = trouverArcProche(e.getPoint());
                    if (hit != arcSurvole) {
                        arcSurvole = hit;
                        if (hit != null && arcSelectionne == null) {
                            mettreAJourDetailsArc(hit);
                        }
                        repaint();
                    }
                }
            });

            addMouseWheelListener((MouseWheelEvent e) -> {
                zoom = Math.max(0.55, Math.min(2.4, zoom - e.getWheelRotation() * 0.1));
                repaint();
            });
        }

        private Point projeter(double x, double y, double z) {
            int w = getWidth();
            int h = getHeight();
            double cosY = Math.cos(yaw), sinY = Math.sin(yaw);
            double rx = x * cosY - z * sinY;
            double rz = x * sinY + z * cosY;

            double cosP = Math.cos(pitch), sinP = Math.sin(pitch);
            double ry = (y - 0.35) * cosP - rz * sinP;
            double finalZ = (y - 0.35) * sinP + rz * cosP;

            double scale = Math.min(w, h) * 0.38 * zoom;
            double persp = 3.2 / Math.max(1.2, 3.2 - finalZ * 0.6);
            int sx = (int) (w / 2.0 + panX + rx * scale * persp);
            int sy = (int) (h / 2.0 + panY - ry * scale * persp);
            return new Point(sx, sy);
        }

        private Arc trouverArcProche(Point p) {
            if (domaine == null || domaine.getGraphe() == null) return null;
            Arc best = null;
            double bestDist = 11.0;
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (!estVisible(arc)) continue;
                Point a = projSommets.get(arc.getSommetDepart().getId());
                Point b = projSommets.get(arc.getSommetArrivee().getId());
                if (a == null || b == null) continue;
                double d = Line2D.ptSegDist(a.x, a.y, b.x, b.y, p.x, p.y);
                if (d < bestDist) {
                    bestDist = d;
                    best = arc;
                }
            }
            return best;
        }

        private boolean estVisible(Arc arc) {
            if (filtreOuvertsUniquement && arc.getEtat() == EtatArc.FERME) {
                return false;
            }
            if (arc instanceof Piste p) {
                return switch (p.getNiveau()) {
                    case VERTE -> filtreVerte;
                    case BLEUE -> filtreBleue;
                    case ROUGE -> filtreRouge;
                    case NOIRE -> filtreNoire;
                };
            }
            if (arc instanceof RemonteeMecanique) {
                return filtreRemontees;
            }
            return true;
        }

        private void mettreAJourDetailsArc(Arc arc) {
            if (arc == null) {
                infoDetailLabel.setText("<html><i>Survolez ou cliquez sur une piste ou remontée pour voir ses caractéristiques.</i></html>");
                return;
            }
            String etatBadge = arc.getEtat() == EtatArc.OUVERT
                    ? "<span style='color:#285943;'><b>OUVERT</b></span>"
                    : "<span style='color:#D9383A;'><b>FERMÉ</b></span>";

            if (arc instanceof Piste p) {
                infoDetailLabel.setText(String.format(
                        "<html><b>⛷️ %s</b> (%s)<br>Niveau : <b>%s</b> • État : %s<br>Longueur : %.0f m • Durée : %.1f min<br>%s → %s</html>",
                        p.getNom(), p.getId(), p.getNiveau(), etatBadge, p.getLongueur(), p.getPoids(),
                        p.getSommetDepart().getNom(), p.getSommetArrivee().getNom()
                ));
            } else if (arc instanceof RemonteeMecanique r) {
                infoDetailLabel.setText(String.format(
                        "<html><b>🚡 %s</b> (%s)<br>Type : %s • État : %s<br>Durée : %.1f min • Capacité : %d sk/h<br>%s → %s</html>",
                        r.getNom(), r.getId(), r.getTypeRemontee().getLibelle(), etatBadge,
                        r.getDureeEstimee(), r.getCapaciteSkieursHeure(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom()
                ));
            }
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            // Ciel alpin dégradé
            GradientPaint sky = new GradientPaint(0, 0, AlpineTheme.BLEU_GLACIER, 0, h, AlpineTheme.BLANC_NEIGE);
            g2.setPaint(sky);
            g2.fillRect(0, 0, w, h);

            if (domaine == null || domaine.getGraphe() == null) {
                g2.setColor(AlpineTheme.BLEU_NUIT);
                g2.setFont(AlpineTheme.FONT_TITLE);
                g2.drawString("Aucun domaine skiable chargé.", 40, 60);
                g2.dispose();
                return;
            }

            // 1. Relief montagneux 3D low-poly
            dessinerMassif3D(g2);

            // 2. Projection des sommets réels du graphe
            projSommets.clear();
            for (Sommet s : domaine.getGraphe().getSommets()) {
                double[] c = coords3D.get(s.getId());
                if (c != null) {
                    projSommets.put(s.getId(), projeter(c[0], c[1], c[2]));
                }
            }

            // 3. Tracé des pistes et remontées mécaniques
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (!estVisible(arc)) continue;
                dessinerArc3D(g2, arc);
            }

            // 4. Sommets et Points d'intérêt
            for (Sommet s : domaine.getGraphe().getSommets()) {
                dessinerSommet3D(g2, s);
            }

            // 5. Bandeau titre & légende rapide
            dessinerBandeauCarte(g2, w);

            g2.dispose();
        }

        private void dessinerMassif3D(Graphics2D g2) {
            int grid = 8;
            Point[][] pts = new Point[grid + 1][grid + 1];
            double[][] alts = new double[grid + 1][grid + 1];

            for (int i = 0; i <= grid; i++) {
                for (int j = 0; j <= grid; j++) {
                    double x = -1.25 + 2.5 * i / grid;
                    double z = -1.1 + 2.2 * j / grid;
                    // Relief alpin inspiré des altitudes (crête vers l'arrière z > 0)
                    double ridge = Math.max(0.0, (z + 0.9) * 0.45);
                    double peak = 0.25 * Math.exp(-(x * x * 1.6 + (z - 0.5) * (z - 0.5) * 1.4));
                    double y = Math.min(1.05, ridge + peak + 0.06 * Math.sin(x * 3.1) * Math.cos(z * 2.7));
                    alts[i][j] = y;
                    pts[i][j] = projeter(x, y * 0.88, z);
                }
            }

            for (int i = 0; i < grid; i++) {
                for (int j = 0; j < grid; j++) {
                    double avgAlt = (alts[i][j] + alts[i + 1][j] + alts[i + 1][j + 1] + alts[i][j + 1]) / 4.0;
                    Color facet;
                    if (avgAlt > 0.65) {
                        facet = AlpineTheme.BLANC_NEIGE;
                    } else if (avgAlt > 0.38) {
                        facet = AlpineTheme.GRIS_MONTAGNE;
                    } else {
                        facet = new Color(0xD5, 0xE6, 0xDC); // versant boisé enneigé
                    }
                    Polygon poly = new Polygon(
                            new int[]{pts[i][j].x, pts[i + 1][j].x, pts[i + 1][j + 1].x, pts[i][j + 1].x},
                            new int[]{pts[i][j].y, pts[i + 1][j].y, pts[i + 1][j + 1].y, pts[i][j + 1].y},
                            4
                    );
                    g2.setColor(facet);
                    g2.fillPolygon(poly);
                    g2.setColor(new Color(0xBD, 0xCE, 0xDE, 120));
                    g2.drawPolygon(poly);

                    // Petits sapins stylisés sur les pentes basses
                    if (avgAlt < 0.42 && (i + j) % 2 == 0) {
                        int tx = (pts[i][j].x + pts[i + 1][j + 1].x) / 2;
                        int ty = (pts[i][j].y + pts[i + 1][j + 1].y) / 2;
                        g2.setColor(AlpineTheme.VERT_SAPIN);
                        g2.fillPolygon(new int[]{tx, tx - 5, tx + 5}, new int[]{ty - 12, ty, ty}, 3);
                    }
                }
            }
        }

        private void dessinerArc3D(Graphics2D g2, Arc arc) {
            Point p1 = projSommets.get(arc.getSommetDepart().getId());
            Point p2 = projSommets.get(arc.getSommetArrivee().getId());
            if (p1 == null || p2 == null) return;

            boolean highlight = (arc == arcSurvole) || (arc == arcSelectionne) || itineraireActif.contains(arc);

            if (arc instanceof Piste piste) {
                Color c = AlpineTheme.couleurPiste(piste.getNiveau(), piste.getEtat());
                float strokeW = highlight ? 5.5f : 3.2f;
                if (piste.getEtat() == EtatArc.FERME) {
                    float[] dash = {6f, 6f};
                    g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
                } else {
                    g2.setStroke(new BasicStroke(strokeW, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                }
                g2.setColor(highlight ? AlpineTheme.ORANGE_SOLAIRE : c);
                g2.drawLine(p1.x, p1.y, p2.x, p2.y);

                if (highlight) {
                    g2.setColor(c);
                    g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(p1.x, p1.y, p2.x, p2.y);
                }
            } else if (arc instanceof RemonteeMecanique rm) {
                Color c = AlpineTheme.couleurRemontee(rm.getEtat());
                int liftOffset = 14;
                int x1 = p1.x, y1 = p1.y - liftOffset;
                int x2 = p2.x, y2 = p2.y - liftOffset;

                // Pylônes de départ et d'arrivée
                g2.setColor(AlpineTheme.BLEU_NUIT);
                g2.setStroke(new BasicStroke(2.0f));
                g2.drawLine(p1.x, p1.y, x1, y1);
                g2.drawLine(p2.x, p2.y, x2, y2);

                // Câble aérien
                g2.setColor(highlight ? AlpineTheme.ORANGE_SOLAIRE : c);
                g2.setStroke(new BasicStroke(highlight ? 4.2f : 2.6f));
                g2.drawLine(x1, y1, x2, y2);

                // Cabine animée si la remontée est ouverte
                if (rm.getEtat() == EtatArc.OUVERT && AlpineTheme.isAnimationsActivees()) {
                    int cx = (int) (x1 + (x2 - x1) * animPhase);
                    int cy = (int) (y1 + (y2 - y1) * animPhase);
                    g2.setColor(AlpineTheme.BLEU_NUIT);
                    g2.fillRoundRect(cx - 4, cy - 3, 8, 7, 3, 3);
                    g2.setColor(AlpineTheme.ORANGE_SOLAIRE);
                    g2.fillRect(cx - 2, cy - 1, 4, 3);
                }
            }
        }

        private void dessinerSommet3D(Graphics2D g2, Sommet s) {
            Point p = projSommets.get(s.getId());
            if (p == null) return;

            int r = 11;
            g2.setColor(AlpineTheme.BLEU_NUIT);
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(s.getId());
            g2.drawString(s.getId(), p.x - tw / 2, p.y + 3);

            // Étiquette altitude
            String lbl = s.getNom() + " (" + s.getAltitude() + "m)";
            g2.setFont(AlpineTheme.FONT_SMALL);
            int lw = g2.getFontMetrics().stringWidth(lbl);
            g2.setColor(new Color(16, 43, 70, 210));
            g2.fillRoundRect(p.x - lw / 2 - 5, p.y - r - 20, lw + 10, 16, 8, 8);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString(lbl, p.x - lw / 2, p.y - r - 8);

            // Badge POI si activé
            if (filtrePOI && domaine.getPointsInteret() != null) {
                for (PointInteret pi : domaine.getPointsInteret()) {
                    if (pi.getSommet() != null && pi.getSommet().getId().equals(s.getId())) {
                        g2.setColor(AlpineTheme.ORANGE_SOLAIRE);
                        g2.fillOval(p.x + r - 3, p.y - r - 3, 9, 9);
                        break;
                    }
                }
            }
        }

        private void dessinerBandeauCarte(Graphics2D g2, int w) {
            g2.setColor(new Color(16, 43, 70, 210));
            g2.fillRoundRect(16, 14, Math.min(w - 32, 540), 34, 12, 12);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.setFont(AlpineTheme.FONT_SUBTITLE);
            g2.drawString("🗺️ " + domaine.getNom() + "  •  Vue 3D Interactive du Domaine (Modèle Graphe)", 28, 36);
        }
    }
}
