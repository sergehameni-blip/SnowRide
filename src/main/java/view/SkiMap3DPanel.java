package view;

import algorithme.AlgorithmeEdmondsKarp;
import domaineskiable.Arc;
import domaineskiable.DomaineSkiable;
import domaineskiable.Piste;
import domaineskiable.PointInteret;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import enumeration.EtatArc;
import recherche.ResultatFluxCapacite;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultComboBoxModel;
import javax.swing.DefaultListCellRenderer;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JList;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;
import javax.swing.ScrollPaneConstants;
import javax.swing.Timer;
import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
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
import java.awt.geom.AffineTransform;
import java.awt.geom.Line2D;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

public class SkiMap3DPanel extends JPanel {

    private static final Color COULEUR_COUPE_MIN = new Color(0xDC, 0x26, 0x26);
    private static final Color COULEUR_HALO_COUPE = new Color(220, 38, 38, 85);
    private static final Color COULEUR_FLOT_ACTIF = new Color(0x02, 0x84, 0xC7);
    private static final Color COULEUR_SANS_FLOT = new Color(0x94, 0xA3, 0xB8);
    private static final Color COULEUR_SOURCE = new Color(0x16, 0xA3, 0x4A);
    private static final Color COULEUR_PUITS = new Color(0xEA, 0x58, 0x0C);

    private DomaineSkiable domaine;
    private List<Arc> itineraireActif = new ArrayList<>();
    private ResultatFluxCapacite resultatFluxActif;

    // Parametres de camera 3D
    private double yaw = -0.52;
    private double pitch = 0.48;
    private double zoom = 1.05;
    private double panX = 0.0;
    private double panY = 20.0;

    // Coordonnees 3D normalisees des sommets [-1..1, alt 0..1, -1..1]
    private final Map<String, double[]> coords3D = new HashMap<>();
    private final Map<String, Point> projSommets = new HashMap<>();
    private final Map<String, int[]> segmentsArcs = new LinkedHashMap<>();

    // Filtres interactifs (Lumiplan style)
    private boolean filtreOuvertsUniquement = false;
    private boolean filtreVerte = true;
    private boolean filtreBleue = true;
    private boolean filtreRouge = true;
    private boolean filtreNoire = true;
    private boolean filtreRemontees = true;
    private boolean filtrePOI = true;

    // Survol & selection
    private Arc arcSurvole;
    private Arc arcSelectionne;
    private Point derniereSouris;
    private boolean panMode = false;
    private float animPhase = 0.0f;

    // Controles d'analyse de flot 3D
    private JComboBox<Sommet> comboSource;
    private JComboBox<Sommet> comboPuits;
    private JTextField champDemande;
    private JLabel fluxStatutLabel;

    private final JLabel infoDetailLabel;
    private final Canvas3D canvas;

    public SkiMap3DPanel() {
        setLayout(new BorderLayout());
        setBackground(AlpineTheme.GRIS_MONTAGNE);

        canvas = new Canvas3D();
        infoDetailLabel = new JLabel("<html><i>Cliquez ou survolez une piste / remontee sur la carte 3D pour voir ses details.</i></html>");
        infoDetailLabel.setFont(AlpineTheme.FONT_SMALL);
        infoDetailLabel.setForeground(AlpineTheme.BLEU_NUIT);

        JScrollPane sidebarScroll = new JScrollPane(creerSidebarFiltres());
        sidebarScroll.setHorizontalScrollBarPolicy(ScrollPaneConstants.HORIZONTAL_SCROLLBAR_NEVER);
        sidebarScroll.setBorder(BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(0xD0, 0xDB, 0xE5)));
        sidebarScroll.setPreferredSize(new Dimension(285, 0));
        sidebarScroll.getVerticalScrollBar().setUnitIncrement(14);

        add(sidebarScroll, BorderLayout.WEST);
        add(canvas, BorderLayout.CENTER);

        demarrerAnimationCabines();
    }

    private JPanel creerSidebarFiltres() {
        JPanel sidebar = new JPanel();
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBackground(AlpineTheme.BLANC_NEIGE);
        sidebar.setBorder(BorderFactory.createEmptyBorder(14, 14, 14, 14));

        JLabel title = new JLabel(" Carte 3D & Filtres");
        title.setFont(AlpineTheme.FONT_TITLE);
        title.setForeground(AlpineTheme.BLEU_NUIT);
        title.setAlignmentX(LEFT_ALIGNMENT);

        JLabel subtitle = new JLabel("Glisser = Pivoter  |  Molette = Zoom");
        subtitle.setFont(AlpineTheme.FONT_SMALL);
        subtitle.setForeground(AlpineTheme.BLEU_ALPIN);
        subtitle.setAlignmentX(LEFT_ALIGNMENT);

        sidebar.add(title);
        sidebar.add(Box.createVerticalStrut(3));
        sidebar.add(subtitle);
        sidebar.add(Box.createVerticalStrut(10));

        // Section Analyse de Flot Maximal & Goulots (Edmonds-Karp)
        sidebar.add(creerPanneauAnalyseFlot());
        sidebar.add(Box.createVerticalStrut(12));

        // Filtre ouvert uniquement
        JCheckBox cbOuverts = creerCheckbox("Ouverts uniquement", false, e -> {
            filtreOuvertsUniquement = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        });
        sidebar.add(cbOuverts);
        sidebar.add(Box.createVerticalStrut(8));

        JLabel secPistes = new JLabel("PISTES DE SKI");
        secPistes.setFont(AlpineTheme.FONT_SMALL);
        secPistes.setForeground(AlpineTheme.BLEU_ALPIN);
        secPistes.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(secPistes);
        sidebar.add(Box.createVerticalStrut(4));

        sidebar.add(creerCheckbox("o Pistes Vertes (Facile)", true, e -> {
            filtreVerte = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_VERTE));
        sidebar.add(creerCheckbox("o Pistes Bleues (Moyen)", true, e -> {
            filtreBleue = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_BLEUE));
        sidebar.add(creerCheckbox("o Pistes Rouges (Difficile)", true, e -> {
            filtreRouge = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_ROUGE));
        sidebar.add(creerCheckbox("o Pistes Noires (Expert)", true, e -> {
            filtreNoire = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.PISTE_NOIRE));

        sidebar.add(Box.createVerticalStrut(8));
        JLabel secInfra = new JLabel("INFRASTRUCTURES");
        secInfra.setFont(AlpineTheme.FONT_SMALL);
        secInfra.setForeground(AlpineTheme.BLEU_ALPIN);
        secInfra.setAlignmentX(LEFT_ALIGNMENT);
        sidebar.add(secInfra);
        sidebar.add(Box.createVerticalStrut(4));

        sidebar.add(creerCheckbox(" Remontees mecaniques", true, e -> {
            filtreRemontees = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.REMONTEE_OUVERTE));
        sidebar.add(creerCheckbox(" Points d'interet (POI)", true, e -> {
            filtrePOI = ((JCheckBox) e.getSource()).isSelected();
            canvas.repaint();
        }, AlpineTheme.ORANGE_SOLAIRE));

        sidebar.add(Box.createVerticalStrut(8));
        sidebar.add(creerCheckbox(" Animations actives", AlpineTheme.isAnimationsActivees(), e -> {
            AlpineTheme.setAnimationsActivees(((JCheckBox) e.getSource()).isSelected());
            canvas.repaint();
        }));

        sidebar.add(Box.createVerticalStrut(10));
        JPanel camControls = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        camControls.setOpaque(false);
        camControls.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnZoomIn = AlpineTheme.creerBoutonAlpin("+", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnZoomIn.addActionListener(e -> { zoom = Math.min(2.4, zoom + 0.15); canvas.repaint(); });
        JButton btnZoomOut = AlpineTheme.creerBoutonAlpin("-", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnZoomOut.addActionListener(e -> { zoom = Math.max(0.55, zoom - 0.15); canvas.repaint(); });
        JButton btnReset = AlpineTheme.creerBoutonAlpin("Reinitialiser", AlpineTheme.BLEU_NUIT, AlpineTheme.BLANC_NEIGE);
        btnReset.addActionListener(e -> {
            yaw = -0.52; pitch = 0.48; zoom = 1.05; panX = 0; panY = 20;
            canvas.repaint();
        });

        camControls.add(btnZoomIn);
        camControls.add(btnZoomOut);
        camControls.add(btnReset);
        sidebar.add(camControls);

        sidebar.add(Box.createVerticalStrut(12));

        // Carte de details de l'element selectionne
        JPanel detailBox = new JPanel(new BorderLayout());
        detailBox.setBackground(AlpineTheme.GRIS_MONTAGNE);
        detailBox.setBorder(AlpineTheme.bordureCarte());
        detailBox.setAlignmentX(LEFT_ALIGNMENT);
        detailBox.setMaximumSize(new Dimension(250, 260));
        detailBox.add(infoDetailLabel, BorderLayout.CENTER);
        sidebar.add(detailBox);

        return sidebar;
    }

    private JPanel creerPanneauAnalyseFlot() {
        JPanel box = new JPanel();
        box.setLayout(new BoxLayout(box, BoxLayout.Y_AXIS));
        box.setBackground(AlpineTheme.GRIS_MONTAGNE);
        box.setBorder(AlpineTheme.bordureCarte());
        box.setAlignmentX(LEFT_ALIGNMENT);
        box.setMaximumSize(new Dimension(250, 300));

        JLabel titre = new JLabel("ANALYSE CAPACITES (FLOT MAX)");
        titre.setFont(AlpineTheme.FONT_SMALL.deriveFont(Font.BOLD));
        titre.setForeground(AlpineTheme.BLEU_NUIT);
        titre.setAlignmentX(LEFT_ALIGNMENT);

        DefaultListCellRenderer sommetRenderer = new DefaultListCellRenderer() {
            @Override
            public Component getListCellRendererComponent(JList<?> list, Object value, int index,
                                                          boolean isSelected, boolean cellHasFocus) {
                super.getListCellRendererComponent(list, value, index, isSelected, cellHasFocus);
                if (value instanceof Sommet s) {
                    setText(s.getId() + " - " + s.getNom());
                }
                return this;
            }
        };

        comboSource = new JComboBox<>();
        comboSource.setFont(AlpineTheme.FONT_SMALL);
        comboSource.setRenderer(sommetRenderer);
        comboSource.setAlignmentX(LEFT_ALIGNMENT);
        comboSource.setMaximumSize(new Dimension(225, 26));

        comboPuits = new JComboBox<>();
        comboPuits.setFont(AlpineTheme.FONT_SMALL);
        comboPuits.setRenderer(sommetRenderer);
        comboPuits.setAlignmentX(LEFT_ALIGNMENT);
        comboPuits.setMaximumSize(new Dimension(225, 26));

        champDemande = new JTextField();
        champDemande.setFont(AlpineTheme.FONT_SMALL);
        champDemande.setAlignmentX(LEFT_ALIGNMENT);
        champDemande.setMaximumSize(new Dimension(225, 24));
        champDemande.setToolTipText("Optionnel : demande horaire en skieurs/h pour afficher le taux d'utilisation des remontees");

        JPanel boutons = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 0));
        boutons.setOpaque(false);
        boutons.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnCalculer = AlpineTheme.creerBoutonAlpin("Calculer flot", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnCalculer.setFont(AlpineTheme.FONT_SMALL.deriveFont(Font.BOLD));
        btnCalculer.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btnCalculer.addActionListener(e -> lancerAnalyseDepuisControles());

        JButton btnEffacer = AlpineTheme.creerBoutonAlpin("Effacer", AlpineTheme.BLEU_NUIT, AlpineTheme.BLANC_NEIGE);
        btnEffacer.setFont(AlpineTheme.FONT_SMALL.deriveFont(Font.BOLD));
        btnEffacer.setBorder(BorderFactory.createEmptyBorder(6, 10, 6, 10));
        btnEffacer.addActionListener(e -> reinitialiserAnalyseFlot());

        boutons.add(btnCalculer);
        boutons.add(btnEffacer);

        fluxStatutLabel = new JLabel("<html><i>Selectionnez source et destination pour calculer le flot maximal.</i></html>");
        fluxStatutLabel.setFont(AlpineTheme.FONT_SMALL);
        fluxStatutLabel.setForeground(AlpineTheme.BLEU_NUIT);
        fluxStatutLabel.setAlignmentX(LEFT_ALIGNMENT);

        box.add(titre);
        box.add(Box.createVerticalStrut(6));
        box.add(creerEtiquetteChamp("Sommet source :"));
        box.add(comboSource);
        box.add(Box.createVerticalStrut(4));
        box.add(creerEtiquetteChamp("Sommet destination :"));
        box.add(comboPuits);
        box.add(Box.createVerticalStrut(4));
        box.add(creerEtiquetteChamp("Demande (sk/h, optionnel) :"));
        box.add(champDemande);
        box.add(Box.createVerticalStrut(6));
        box.add(boutons);
        box.add(Box.createVerticalStrut(6));
        box.add(fluxStatutLabel);

        return box;
    }

    private JLabel creerEtiquetteChamp(String texte) {
        JLabel lbl = new JLabel(texte);
        lbl.setFont(AlpineTheme.FONT_SMALL);
        lbl.setForeground(AlpineTheme.BLEU_NUIT);
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private void lancerAnalyseDepuisControles() {
        if (domaine == null || domaine.getGraphe() == null) {
            fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Aucun domaine charge.</span></html>");
            return;
        }
        Sommet source = (Sommet) comboSource.getSelectedItem();
        Sommet puits = (Sommet) comboPuits.getSelectedItem();
        Integer demande = null;
        String texteDemande = champDemande.getText().trim();
        if (!texteDemande.isEmpty()) {
            try {
                int val = Integer.parseInt(texteDemande);
                if (val <= 0) {
                    reinitialiserAnalyseFlot();
                    fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Demande invalide : saisir un entier &gt; 0 ou laisser vide.</span></html>");
                    return;
                }
                demande = val;
            } catch (NumberFormatException ex) {
                reinitialiserAnalyseFlot();
                fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Demande invalide : saisir un entier (ex: 1000).</span></html>");
                return;
            }
        }
        analyserFlot(source, puits, demande);
    }

    /**
     * Lance l'analyse de flot maximal (Edmonds-Karp) entre {@code source} et {@code puits},
     * remplace integralement toute analyse precedente et met a jour le graphe 3D et la fiche.
     */
    public ResultatFluxCapacite analyserFlot(Sommet source, Sommet puits, Integer demandeSkieursHeure) {
        this.resultatFluxActif = null;
        if (domaine == null || domaine.getGraphe() == null || source == null || puits == null) {
            fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Source ou destination invalide.</span></html>");
            canvas.mettreAJourDetailsArc(arcSelectionne != null ? arcSelectionne : arcSurvole);
            canvas.repaint();
            return null;
        }

        ResultatFluxCapacite resultat = AlgorithmeEdmondsKarp.calculerFlotMaximal(
                domaine.getGraphe(), source, puits, demandeSkieursHeure, false);
        this.resultatFluxActif = resultat;
        mettreAJourStatutFlux(resultat);
        canvas.mettreAJourDetailsArc(arcSelectionne != null ? arcSelectionne : arcSurvole);
        canvas.repaint();
        return resultat;
    }

    /**
     * Efface l'analyse de flot active pour restaurer l'affichage normal du graphe 3D.
     */
    public void reinitialiserAnalyseFlot() {
        this.resultatFluxActif = null;
        if (fluxStatutLabel != null) {
            fluxStatutLabel.setText("<html><i>Selectionnez source et destination pour calculer le flot maximal.</i></html>");
        }
        canvas.mettreAJourDetailsArc(arcSelectionne != null ? arcSelectionne : arcSurvole);
        canvas.repaint();
    }

    public ResultatFluxCapacite getResultatFluxActif() {
        return resultatFluxActif;
    }

    private void mettreAJourStatutFlux(ResultatFluxCapacite res) {
        if (res == null) {
            fluxStatutLabel.setText("<html><i>Aucune analyse active.</i></html>");
            return;
        }
        if (res.getSource() == null || res.getPuits() == null) {
            fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Source ou destination invalide.</span></html>");
            return;
        }
        if (res.getSource().equals(res.getPuits())) {
            fluxStatutLabel.setText("<html><span style='color:#D9383A;'>Source et destination identiques : aucun flot a calculer.</span></html>");
            return;
        }
        double flotMax = res.getFlotMaximal();
        if (flotMax <= 0.0) {
            fluxStatutLabel.setText(String.format(
                    "<html><span style='color:#D9383A;'><b>Aucun chemin ouvert</b></span> entre %s et %s.<br>Flot maximal total : 0 sk/h.</html>",
                    res.getSource().getId(), res.getPuits().getId()));
        } else if (flotMax >= Integer.MAX_VALUE) {
            fluxStatutLabel.setText(String.format(
                    "<html><b>Flot max total :</b> Virtuellement illimite (pistes uniquement)<br>Aucun goulot de remontee sur %s -&gt; %s.</html>",
                    res.getSource().getId(), res.getPuits().getId()));
        } else {
            fluxStatutLabel.setText(String.format(
                    "<html><b>Flot max total (%s -&gt; %s) :</b> <span style='color:#0284C7;'>%.0f sk/h</span><br>Coupe minimale : %d arc(s) | Goulots : %d</html>",
                    res.getSource().getId(), res.getPuits().getId(), flotMax,
                    res.getCoupeMinimale().size(), res.getGoulotsEtranglement().size()));
        }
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
        this.resultatFluxActif = null;
        peuplerSelecteursSommets();
        reinitialiserAnalyseFlot();
        calculerCoordonnees3D();
        canvas.repaint();
    }

    private void peuplerSelecteursSommets() {
        DefaultComboBoxModel<Sommet> srcModel = new DefaultComboBoxModel<>();
        DefaultComboBoxModel<Sommet> dstModel = new DefaultComboBoxModel<>();
        if (domaine != null && domaine.getGraphe() != null) {
            List<Sommet> sommets = new ArrayList<>(domaine.getGraphe().getSommets());
            sommets.sort(Comparator.comparing(Sommet::getId));
            for (Sommet s : sommets) {
                srcModel.addElement(s);
                dstModel.addElement(s);
            }
        }
        comboSource.setModel(srcModel);
        comboPuits.setModel(dstModel);
        if (dstModel.getSize() > 1) {
            comboSource.setSelectedIndex(0);
            comboPuits.setSelectedIndex(dstModel.getSize() - 1);
        }
    }

    public void surlignerItineraire(List<Arc> arcs) {
        this.itineraireActif = arcs != null ? new ArrayList<>(arcs) : new ArrayList<>();
        canvas.repaint();
    }

    /**
     * Formate la fiche HTML detaillee d'un arc selectionne ou survole.
     * Exige que les pistes affichent l'hypothese de capacite virtuellement illimitee
     * et que les remontees n'affichent un taux d'utilisation que si une demande ou un debit est fourni.
     */
    public String formaterFicheArcHtml(Arc arc) {
        if (arc == null) {
            return "<html><i>Survolez ou cliquez sur une piste ou remontee pour voir ses caracteristiques.</i></html>";
        }
        String etatBadge = arc.getEtat() == EtatArc.OUVERT
                ? "<span style='color:#285943;'><b>Ouvert</b></span>"
                : "<span style='color:#D9383A;'><b>Ferme</b></span>";

        StringBuilder html = new StringBuilder("<html>");
        html.append(String.format("<b>%s</b> (%s)<br>", arc.getNom(), arc.getId()));
        html.append(String.format("Trajet : %s (%s) -&gt; %s (%s)<br>",
                arc.getSommetDepart().getNom(), arc.getSommetDepart().getId(),
                arc.getSommetArrivee().getNom(), arc.getSommetArrivee().getId()));
        html.append(String.format("Etat : %s<br>", etatBadge));

        if (arc instanceof Piste p) {
            html.append(String.format("Type : Piste %s (%.0f m, ~%.1f min)<br>",
                    p.getNiveau(), p.getLongueur(), p.getPoids()));
            if (resultatFluxActif != null) {
                double flotArc = resultatFluxActif.getFlotArc(p.getId());
                String flotStr = flotArc >= Integer.MAX_VALUE
                        ? "Virtuellement illimite"
                        : String.format("%.0f skieurs/h", flotArc);
                html.append(String.format("<b>Flot traversant :</b> %s<br>", flotStr));
            }
            html.append("<b>Capacite :</b> Virtuellement illimitee<br>");
            html.append("<span style='color:#475569;'><i>Hypothese : capacite des pistes non limitee dans le modele (aucune saturation de piste calculee).</i></span><br>");
        } else if (arc instanceof RemonteeMecanique r) {
            html.append(String.format("Type : %s (%.1f min)<br>",
                    r.getTypeRemontee().getLibelle(), r.getDureeEstimee()));
            if (resultatFluxActif != null) {
                double flotArc = resultatFluxActif.getFlotArc(r.getId());
                html.append(String.format("<b>Flot traversant :</b> %.0f skieurs/h<br>", flotArc));
            }
            html.append(String.format("<b>Capacite :</b> %d skieurs/h<br>", r.getCapaciteSkieursHeure()));

            Integer demande = resultatFluxActif != null ? resultatFluxActif.getDemandeSkieursHeure() : null;
            if (demande != null && demande > 0) {
                double taux = (double) demande / r.getCapaciteSkieursHeure() * 100.0;
                html.append(String.format("<b>Taux d'utilisation :</b> %.1f%% (demande %d sk/h)<br>", taux, demande));
            } else if (r.getDebitEstime() > 0) {
                double taux = r.getTauxCharge() * 100.0;
                html.append(String.format("<b>Taux d'utilisation :</b> %.1f%% (debit %d sk/h)<br>", taux, r.getDebitEstime()));
            }
        }

        if (resultatFluxActif != null) {
            boolean dansCoupe = resultatFluxActif.estDansCoupeMinimale(arc);
            boolean estGoulot = resultatFluxActif.estGoulot(arc);
            if (estGoulot) {
                html.append("<b>Analyse flux :</b> <span style='color:#DC2626;'><b>Coupe minimale &amp; Goulot limitant</b></span>");
            } else if (dansCoupe) {
                html.append("<b>Analyse flux :</b> <span style='color:#DC2626;'><b>Coupe minimale (arc limitant)</b></span>");
            } else {
                html.append("<b>Analyse flux :</b> Hors coupe minimale (non limitant)");
            }
        }

        html.append("</html>");
        return html.toString();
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
            double altNorm = (double) (s.getAltitude() - minAlt) / deltaAlt;
            double angle = (n == 1) ? 0.0 : -1.1 + (2.2 * i / (n - 1));
            double x = Math.sin(angle) * (0.45 + 0.45 * (1.0 - altNorm * 0.5));
            double z = -0.65 + altNorm * 1.15 + ((i % 2 == 0) ? -0.15 : 0.15);
            double y = altNorm;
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
                        } else if (hit == null && arcSelectionne == null) {
                            mettreAJourDetailsArc(null);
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
                int[] seg = segmentsArcs.get(arc.getId());
                if (seg == null) continue;
                double d = Line2D.ptSegDist(seg[0], seg[1], seg[2], seg[3], p.x, p.y);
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

        void mettreAJourDetailsArc(Arc arc) {
            infoDetailLabel.setText(formaterFicheArcHtml(arc));
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);

            int w = getWidth();
            int h = getHeight();

            GradientPaint sky = new GradientPaint(0, 0, AlpineTheme.BLEU_GLACIER, 0, h, AlpineTheme.BLANC_NEIGE);
            g2.setPaint(sky);
            g2.fillRect(0, 0, w, h);

            if (domaine == null || domaine.getGraphe() == null) {
                g2.setColor(AlpineTheme.BLEU_NUIT);
                g2.setFont(AlpineTheme.FONT_TITLE);
                g2.drawString("Aucun domaine skiable charge.", 40, 60);
                g2.dispose();
                return;
            }

            // 1. Relief montagneux 3D low-poly
            dessinerMassif3D(g2);

            // 2. Projection des sommets reels du graphe
            projSommets.clear();
            for (Sommet s : domaine.getGraphe().getSommets()) {
                double[] c = coords3D.get(s.getId());
                if (c != null) {
                    projSommets.put(s.getId(), projeter(c[0], c[1], c[2]));
                }
            }

            // 3. Calcul des segments ecran (avec decalage des arcs paralleles)
            calculerSegmentsArcs();

            // 4. Trace des pistes et remontees mecaniques
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (!estVisible(arc)) continue;
                dessinerArc3D(g2, arc);
            }

            // 5. Sommets et Points d'interet
            for (Sommet s : domaine.getGraphe().getSommets()) {
                dessinerSommet3D(g2, s);
            }

            // 6. Bandeau titre & legende
            dessinerBandeauCarte(g2, w);
            dessinerLegendeFlot(g2, h);

            g2.dispose();
        }

        private void calculerSegmentsArcs() {
            segmentsArcs.clear();
            Map<String, List<Arc>> groupes = new LinkedHashMap<>();
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (!estVisible(arc)) continue;
                String u = arc.getSommetDepart().getId();
                String v = arc.getSommetArrivee().getId();
                String minId = u.compareTo(v) <= 0 ? u : v;
                String maxId = u.compareTo(v) <= 0 ? v : u;
                String cat = (arc instanceof RemonteeMecanique) ? "R" : "P";
                String cle = minId + "|" + maxId + "|" + cat;
                groupes.computeIfAbsent(cle, k -> new ArrayList<>()).add(arc);
            }

            for (List<Arc> groupe : groupes.values()) {
                int count = groupe.size();
                for (int i = 0; i < count; i++) {
                    Arc arc = groupe.get(i);
                    Point p1 = projSommets.get(arc.getSommetDepart().getId());
                    Point p2 = projSommets.get(arc.getSommetArrivee().getId());
                    if (p1 == null || p2 == null) continue;

                    int liftOffset = (arc instanceof RemonteeMecanique) ? 14 : 0;
                    double x1 = p1.x;
                    double y1 = p1.y - liftOffset;
                    double x2 = p2.x;
                    double y2 = p2.y - liftOffset;

                    if (count > 1) {
                        String u = arc.getSommetDepart().getId();
                        String v = arc.getSommetArrivee().getId();
                        Point canonA = u.compareTo(v) <= 0 ? p1 : p2;
                        Point canonB = u.compareTo(v) <= 0 ? p2 : p1;
                        double dx = canonB.x - canonA.x;
                        double dy = canonB.y - canonA.y;
                        double len = Math.hypot(dx, dy);
                        if (len > 1.0) {
                            double nx = -dy / len;
                            double ny = dx / len;
                            double dec = (i - (count - 1) / 2.0) * 13.0;
                            x1 += nx * dec;
                            y1 += ny * dec;
                            x2 += nx * dec;
                            y2 += ny * dec;
                        }
                    }

                    segmentsArcs.put(arc.getId(), new int[]{
                            (int) Math.round(x1), (int) Math.round(y1),
                            (int) Math.round(x2), (int) Math.round(y2)
                    });
                }
            }
        }

        private void dessinerMassif3D(Graphics2D g2) {
            int grid = 8;
            Point[][] pts = new Point[grid + 1][grid + 1];
            double[][] alts = new double[grid + 1][grid + 1];

            for (int i = 0; i <= grid; i++) {
                for (int j = 0; j <= grid; j++) {
                    double x = -1.25 + 2.5 * i / grid;
                    double z = -1.1 + 2.2 * j / grid;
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
                        facet = new Color(0xD5, 0xE6, 0xDC);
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
            int[] seg = segmentsArcs.get(arc.getId());
            if (p1 == null || p2 == null || seg == null) return;

            int x1 = seg[0], y1 = seg[1], x2 = seg[2], y2 = seg[3];
            boolean selectOuSurvole = (arc == arcSurvole) || (arc == arcSelectionne);
            boolean highlightItineraire = itineraireActif.contains(arc);

            if (arc instanceof RemonteeMecanique) {
                g2.setColor(AlpineTheme.BLEU_NUIT);
                g2.setStroke(new BasicStroke(1.8f));
                g2.drawLine(p1.x, p1.y, x1, y1);
                g2.drawLine(p2.x, p2.y, x2, y2);
            }

            if (resultatFluxActif != null) {
                dessinerArcAvecAnalyseFlot(g2, arc, x1, y1, x2, y2, selectOuSurvole);
                return;
            }

            boolean highlight = selectOuSurvole || highlightItineraire;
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
                g2.drawLine(x1, y1, x2, y2);

                if (highlight) {
                    g2.setColor(c);
                    g2.setStroke(new BasicStroke(2.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                    g2.drawLine(x1, y1, x2, y2);
                }
            } else if (arc instanceof RemonteeMecanique rm) {
                Color c = AlpineTheme.couleurRemontee(rm.getEtat());
                g2.setColor(highlight ? AlpineTheme.ORANGE_SOLAIRE : c);
                g2.setStroke(new BasicStroke(highlight ? 4.2f : 2.6f));
                g2.drawLine(x1, y1, x2, y2);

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

        private void dessinerArcAvecAnalyseFlot(Graphics2D g2, Arc arc, int x1, int y1, int x2, int y2,
                                                boolean selectOuSurvole) {
            boolean ferme = arc.getEtat() == EtatArc.FERME;
            boolean dansCoupe = resultatFluxActif.estDansCoupeMinimale(arc) || resultatFluxActif.estGoulot(arc);
            double flotArc = resultatFluxActif.getFlotArc(arc.getId());

            if (selectOuSurvole) {
                g2.setColor(AlpineTheme.ORANGE_SOLAIRE);
                g2.setStroke(new BasicStroke(8.5f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);
            }

            if (ferme) {
                float[] dash = {6f, 6f};
                g2.setColor(COULEUR_SANS_FLOT);
                g2.setStroke(new BasicStroke(2.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND, 10f, dash, 0f));
                g2.drawLine(x1, y1, x2, y2);
                return;
            }

            if (dansCoupe) {
                g2.setColor(COULEUR_HALO_COUPE);
                g2.setStroke(new BasicStroke(9.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);

                g2.setColor(COULEUR_COUPE_MIN);
                g2.setStroke(new BasicStroke(4.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);
                dessinerFleche(g2, x1, y1, x2, y2, COULEUR_COUPE_MIN, 9);

                String texte = String.format("%s: %.0f sk/h [GOULOT]", arc.getId(), flotArc);
                dessinerEtiquetteFlot(g2, (x1 + x2) / 2, (y1 + y2) / 2, texte, COULEUR_COUPE_MIN);
            } else if (flotArc > 0.0) {
                g2.setColor(COULEUR_FLOT_ACTIF);
                g2.setStroke(new BasicStroke(3.8f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);
                dessinerFleche(g2, x1, y1, x2, y2, COULEUR_FLOT_ACTIF, 8);

                String flotStr = flotArc >= Integer.MAX_VALUE ? "Illimite" : String.format("%.0f sk/h", flotArc);
                String texte = arc.getId() + ": " + flotStr;
                dessinerEtiquetteFlot(g2, (x1 + x2) / 2, (y1 + y2) / 2, texte, COULEUR_FLOT_ACTIF);
            } else {
                g2.setColor(new Color(COULEUR_SANS_FLOT.getRed(), COULEUR_SANS_FLOT.getGreen(), COULEUR_SANS_FLOT.getBlue(), 165));
                g2.setStroke(new BasicStroke(2.0f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.drawLine(x1, y1, x2, y2);
            }
        }

        private void dessinerFleche(Graphics2D g2, int x1, int y1, int x2, int y2, Color couleur, int taille) {
            double dx = x2 - x1;
            double dy = y2 - y1;
            double dist = Math.hypot(dx, dy);
            if (dist < 12) return;
            double posX = x1 + dx * 0.72;
            double posY = y1 + dy * 0.72;
            double angle = Math.atan2(dy, dx);

            AffineTransform old = g2.getTransform();
            g2.translate(posX, posY);
            g2.rotate(angle);
            g2.setColor(couleur);
            g2.fillPolygon(new int[]{0, -taille, -taille}, new int[]{0, -taille / 2, taille / 2}, 3);
            g2.setTransform(old);
        }

        private void dessinerEtiquetteFlot(Graphics2D g2, int cx, int cy, String texte, Color fond) {
            g2.setFont(new Font("Segoe UI", Font.BOLD, 10));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(texte);
            int bw = tw + 10;
            int bh = 16;
            g2.setColor(new Color(fond.getRed(), fond.getGreen(), fond.getBlue(), 230));
            g2.fillRoundRect(cx - bw / 2, cy - bh / 2, bw, bh, 8, 8);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString(texte, cx - tw / 2, cy + 4);
        }

        private void dessinerSommet3D(Graphics2D g2, Sommet s) {
            Point p = projSommets.get(s.getId());
            if (p == null) return;

            boolean estSource = resultatFluxActif != null && s.equals(resultatFluxActif.getSource());
            boolean estPuits = resultatFluxActif != null && s.equals(resultatFluxActif.getPuits());

            int r = 11;
            if (estSource || estPuits) {
                g2.setColor(estSource ? COULEUR_SOURCE : COULEUR_PUITS);
                g2.setStroke(new BasicStroke(3.2f));
                g2.drawOval(p.x - r - 3, p.y - r - 3, (r + 3) * 2, (r + 3) * 2);
            }

            g2.setColor(estSource ? COULEUR_SOURCE : (estPuits ? COULEUR_PUITS : AlpineTheme.BLEU_NUIT));
            g2.fillOval(p.x - r, p.y - r, r * 2, r * 2);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.setStroke(new BasicStroke(2.2f));
            g2.drawOval(p.x - r, p.y - r, r * 2, r * 2);

            g2.setFont(new Font("Segoe UI", Font.BOLD, 9));
            FontMetrics fm = g2.getFontMetrics();
            int tw = fm.stringWidth(s.getId());
            g2.drawString(s.getId(), p.x - tw / 2, p.y + 3);

            String tag = estSource ? " [SOURCE]" : (estPuits ? " [PUITS]" : "");
            String lbl = s.getNom() + " (" + s.getAltitude() + "m)" + tag;
            g2.setFont(AlpineTheme.FONT_SMALL);
            int lw = g2.getFontMetrics().stringWidth(lbl);
            g2.setColor(new Color(16, 43, 70, 210));
            g2.fillRoundRect(p.x - lw / 2 - 5, p.y - r - 20, lw + 10, 16, 8, 8);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString(lbl, p.x - lw / 2, p.y - r - 8);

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
            String titre = " " + domaine.getNom() + "   |   Vue 3D Interactive du Domaine";
            if (resultatFluxActif != null && resultatFluxActif.getSource() != null && resultatFluxActif.getPuits() != null) {
                if (resultatFluxActif.getSource().equals(resultatFluxActif.getPuits())) {
                    titre += "   |   Source et destination identiques";
                } else if (resultatFluxActif.getFlotMaximal() <= 0.0) {
                    titre += String.format("   |   Aucun chemin ouvert (%s -> %s)",
                            resultatFluxActif.getSource().getId(), resultatFluxActif.getPuits().getId());
                } else if (resultatFluxActif.getFlotMaximal() >= Integer.MAX_VALUE) {
                    titre += String.format("   |   Flot max %s -> %s : Illimite (pistes)",
                            resultatFluxActif.getSource().getId(), resultatFluxActif.getPuits().getId());
                } else {
                    titre += String.format("   |   Flot max %s -> %s : %.0f sk/h",
                            resultatFluxActif.getSource().getId(), resultatFluxActif.getPuits().getId(),
                            resultatFluxActif.getFlotMaximal());
                }
            }
            g2.setFont(AlpineTheme.FONT_SUBTITLE);
            int textW = g2.getFontMetrics().stringWidth(titre);
            g2.setColor(new Color(16, 43, 70, 215));
            g2.fillRoundRect(16, 14, Math.min(w - 32, Math.max(520, textW + 28)), 34, 12, 12);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString(titre, 28, 36);
        }

        private void dessinerLegendeFlot(Graphics2D g2, int h) {
            if (resultatFluxActif == null) {
                return;
            }
            int x = 16;
            int boxW = 295;
            int boxH = 104;
            int y = Math.max(56, h - boxH - 16);

            g2.setColor(new Color(16, 43, 70, 220));
            g2.fillRoundRect(x, y, boxW, boxH, 12, 12);
            g2.setColor(new Color(185, 220, 235, 160));
            g2.setStroke(new BasicStroke(1.2f));
            g2.drawRoundRect(x, y, boxW, boxH, 12, 12);

            g2.setFont(AlpineTheme.FONT_SMALL.deriveFont(Font.BOLD));
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString("Legende Analyse Flot Maximal", x + 12, y + 19);

            g2.setFont(AlpineTheme.FONT_SMALL);
            dessinerEntreeLegende(g2, x + 12, y + 37, COULEUR_COUPE_MIN, "Coupe minimale / Goulot limitant");
            dessinerEntreeLegende(g2, x + 12, y + 55, COULEUR_FLOT_ACTIF, "Arc traverse par un flot (> 0 sk/h)");
            dessinerEntreeLegende(g2, x + 12, y + 73, COULEUR_SANS_FLOT, "Arc sans flot (0 sk/h) ou ferme");

            g2.setColor(COULEUR_SOURCE);
            g2.fillOval(x + 14, y + 83, 10, 10);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString("Source", x + 28, y + 92);

            g2.setColor(COULEUR_PUITS);
            g2.fillOval(x + 92, y + 83, 10, 10);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString("Destination (Puits)", x + 106, y + 92);
        }

        private void dessinerEntreeLegende(Graphics2D g2, int x, int y, Color c, String label) {
            g2.setColor(c);
            g2.setStroke(new BasicStroke(3.2f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
            g2.drawLine(x, y - 4, x + 20, y - 4);
            g2.setColor(AlpineTheme.BLANC_NEIGE);
            g2.drawString(label, x + 28, y);
        }
    }
}
