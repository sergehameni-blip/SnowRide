package view;

import domaineskiable.Arc;
import domaineskiable.DomaineSkiable;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import enumeration.EtatArc;

import javax.imageio.ImageIO;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.ImageIcon;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTextArea;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.text.DefaultCaret;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.GridLayout;
import java.awt.Image;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.concurrent.BlockingQueue;
import java.util.concurrent.LinkedBlockingQueue;

public class SnowRideGUI extends JFrame {

    private final JTextArea terminalArea;
    private final JTextField inputField;
    private final JButton btnEnvoyer;
    private final JLabel statusLabel;

    private final JTabbedPane tabbedPane;
    private final WelcomePanel welcomePanel;
    private final SkiMap3DPanel skiMap3DPanel;
    private final GraphePanel graphePanel;
    private final JPanel dashboardContentPanel;

    private final BlockingQueue<String> inputQueue = new LinkedBlockingQueue<>();
    private final PrintStream guiPrintStream;

    public SnowRideGUI() {
        super("❄️ SnowRide – Station des Alpes Connectée (ECE ING2)");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1200, 780);
        setMinimumSize(new Dimension(920, 620));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(0, 0));
        getContentPane().setBackground(AlpineTheme.GRIS_MONTAGNE);

        // 1. En-tête Alpin
        JPanel topPanel = new JPanel(new BorderLayout(12, 0));
        topPanel.setBackground(AlpineTheme.BLEU_NUIT);
        topPanel.setBorder(BorderFactory.createEmptyBorder(10, 18, 10, 18));

        JPanel brandBox = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        brandBox.setOpaque(false);
        JLabel emblemLabel = chargerEmblemeLabel();
        if (emblemLabel != null) {
            brandBox.add(emblemLabel);
        }
        JLabel titleLabel = new JLabel("SNOWRIDE GESTION DE DOMAINE SKIABLE");
        titleLabel.setFont(AlpineTheme.FONT_TITLE);
        titleLabel.setForeground(AlpineTheme.BLANC_NEIGE);
        brandBox.add(titleLabel);

        JPanel rightHeader = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 0));
        rightHeader.setOpaque(false);

        statusLabel = new JLabel("Domaine actif : chargement...");
        statusLabel.setFont(AlpineTheme.FONT_BODY);
        statusLabel.setForeground(AlpineTheme.BLEU_GLACIER);

        JButton btnToggleAnim = AlpineTheme.creerBoutonAlpin("⚡ Animations : ON", new Color(40, 120, 168, 140), AlpineTheme.BLANC_NEIGE);
        btnToggleAnim.addActionListener(e -> {
            boolean nouveau = !AlpineTheme.isAnimationsActivees();
            AlpineTheme.setAnimationsActivees(nouveau);
            btnToggleAnim.setText(nouveau ? "⚡ Animations : ON" : "⚡ Animations : OFF");
            repaint();
        });

        rightHeader.add(statusLabel);
        rightHeader.add(btnToggleAnim);

        topPanel.add(brandBox, BorderLayout.WEST);
        topPanel.add(rightHeader, BorderLayout.EAST);
        add(topPanel, BorderLayout.NORTH);

        // 2. Onglets centraux
        tabbedPane = new JTabbedPane();
        tabbedPane.setBackground(AlpineTheme.BLANC_NEIGE);
        tabbedPane.setForeground(AlpineTheme.BLEU_NUIT);
        tabbedPane.setFont(AlpineTheme.FONT_SUBTITLE);

        graphePanel = new GraphePanel();
        skiMap3DPanel = new SkiMap3DPanel();
        dashboardContentPanel = new JPanel();
        dashboardContentPanel.setLayout(new BoxLayout(dashboardContentPanel, BoxLayout.Y_AXIS));
        dashboardContentPanel.setBackground(AlpineTheme.GRIS_MONTAGNE);
        dashboardContentPanel.setBorder(BorderFactory.createEmptyBorder(18, 22, 18, 22));

        // Onglet Console
        JPanel consoleContainer = new JPanel(new BorderLayout(0, 0));
        consoleContainer.setBackground(AlpineTheme.BLEU_NUIT);

        terminalArea = new JTextArea();
        terminalArea.setEditable(false);
        terminalArea.setBackground(new Color(14, 24, 38));
        terminalArea.setForeground(AlpineTheme.BLANC_NEIGE);
        terminalArea.setFont(AlpineTheme.FONT_MONO);
        terminalArea.setCaretColor(AlpineTheme.ORANGE_SOLAIRE);
        terminalArea.setBorder(BorderFactory.createEmptyBorder(12, 14, 12, 14));

        DefaultCaret caret = (DefaultCaret) terminalArea.getCaret();
        caret.setUpdatePolicy(DefaultCaret.ALWAYS_UPDATE);

        JScrollPane scrollPane = new JScrollPane(terminalArea);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(30, 55, 82)));
        consoleContainer.add(scrollPane, BorderLayout.CENTER);

        // Panneau latéral raccourcis dans l'onglet Console
        JPanel sidePanel = new JPanel(new GridLayout(6, 1, 8, 8));
        sidePanel.setBackground(AlpineTheme.BLEU_NUIT);
        sidePanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 1, 0, 0, new Color(40, 70, 100)),
                BorderFactory.createEmptyBorder(15, 12, 15, 12)
        ));
        sidePanel.setPreferredSize(new Dimension(215, 0));

        sidePanel.add(creerBoutonRaccourci("🏔️ Changer Domaine", AlpineTheme.BLEU_ALPIN, "1"));
        sidePanel.add(creerBoutonRaccourci("🎿 Espace Usager", AlpineTheme.VERT_SAPIN, "2"));
        sidePanel.add(creerBoutonRaccourci("🛠️ Gestionnaire", new Color(45, 85, 120), "3"));
        sidePanel.add(creerBoutonRaccourci("ℹ️ Infos Domaine", new Color(55, 95, 130), "4"));

        JButton btnEffacer = AlpineTheme.creerBoutonAlpin("🧹 Effacer Écran", new Color(75, 90, 110), AlpineTheme.BLANC_NEIGE);
        btnEffacer.addActionListener(e -> terminalArea.setText(""));
        sidePanel.add(btnEffacer);

        sidePanel.add(creerBoutonRaccourci("🚪 Quitter (5)", AlpineTheme.PISTE_ROUGE, "5"));
        consoleContainer.add(sidePanel, BorderLayout.EAST);

        // Barre de saisie console
        JPanel bottomPanel = new JPanel(new BorderLayout(8, 8));
        bottomPanel.setBackground(AlpineTheme.BLEU_NUIT);
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(10, 15, 12, 15));

        JLabel promptLabel = new JLabel("Commande > ");
        promptLabel.setFont(AlpineTheme.FONT_SUBTITLE);
        promptLabel.setForeground(AlpineTheme.ORANGE_SOLAIRE);

        inputField = new JTextField();
        inputField.setFont(AlpineTheme.FONT_MONO);
        inputField.setBackground(new Color(14, 24, 38));
        inputField.setForeground(AlpineTheme.BLANC_NEIGE);
        inputField.setCaretColor(AlpineTheme.ORANGE_SOLAIRE);
        inputField.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(AlpineTheme.BLEU_ALPIN),
                BorderFactory.createEmptyBorder(6, 10, 6, 10)
        ));

        btnEnvoyer = AlpineTheme.creerBoutonAlpin("Envoyer ↵", AlpineTheme.ORANGE_SOLAIRE, AlpineTheme.BLEU_NUIT);
        inputField.addActionListener(e -> soumettreEntree());
        btnEnvoyer.addActionListener(e -> soumettreEntree());

        bottomPanel.add(promptLabel, BorderLayout.WEST);
        bottomPanel.add(inputField, BorderLayout.CENTER);
        bottomPanel.add(btnEnvoyer, BorderLayout.EAST);
        consoleContainer.add(bottomPanel, BorderLayout.SOUTH);

        // Page d'accueil immersive
        welcomePanel = new WelcomePanel(
                () -> tabbedPane.setSelectedIndex(1),
                () -> tabbedPane.setSelectedIndex(4),
                this::envoyerCommande
        );

        JScrollPane dashboardScroll = new JScrollPane(dashboardContentPanel);
        dashboardScroll.setBorder(null);
        dashboardScroll.getVerticalScrollBar().setUnitIncrement(14);

        tabbedPane.addTab("🏔️ Accueil", welcomePanel);
        tabbedPane.addTab("🌐 Carte 3D Interactive", skiMap3DPanel);
        tabbedPane.addTab("🗺️ Graphe 2D", graphePanel);
        tabbedPane.addTab("📊 Tableaux de Bord", dashboardScroll);
        tabbedPane.addTab("💻 Console Interactive", consoleContainer);

        add(tabbedPane, BorderLayout.CENTER);

        // Flux de redirection System.out -> Console Swing
        this.guiPrintStream = new PrintStream(new OutputStream() {
            @Override
            public void write(int b) {
                ecrireDansTerminal(String.valueOf((char) b));
            }

            @Override
            public void write(byte[] b, int off, int len) {
                ecrireDansTerminal(new String(b, off, len));
            }
        }, true);
    }

    private JLabel chargerEmblemeLabel() {
        try (InputStream is = getClass().getResourceAsStream("/images/snowride_emblem.png")) {
            if (is != null) {
                Image img = ImageIO.read(is).getScaledInstance(30, 30, Image.SCALE_SMOOTH);
                return new JLabel(new ImageIcon(img));
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private JButton creerBoutonRaccourci(String titre, Color bg, String commande) {
        JButton btn = AlpineTheme.creerBoutonAlpin(titre, bg, AlpineTheme.BLANC_NEIGE);
        btn.addActionListener(e -> envoyerCommande(commande));
        return btn;
    }

    private void envoyerCommande(String commande) {
        inputField.setText(commande);
        soumettreEntree();
    }

    private void soumettreEntree() {
        String texte = inputField.getText();
        inputField.setText("");
        ecrireDansTerminal(texte + "\n");
        inputQueue.offer(texte);
    }

    private void ecrireDansTerminal(String text) {
        SwingUtilities.invokeLater(() -> terminalArea.append(text));
    }

    public String lireLigne() {
        try {
            return inputQueue.take();
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            return "";
        }
    }

    public PrintStream getPrintStream() {
        return guiPrintStream;
    }

    public void mettreAJourStatut(String texte) {
        SwingUtilities.invokeLater(() -> statusLabel.setText(texte));
    }

    public void actualiserGraphe(DomaineSkiable domaine) {
        SwingUtilities.invokeLater(() -> {
            welcomePanel.mettreAJourDomaine(domaine);
            skiMap3DPanel.setDomaine(domaine);
            graphePanel.setDomaine(domaine);
            reconstruireDashboard(domaine);
        });
    }

    private void reconstruireDashboard(DomaineSkiable domaine) {
        dashboardContentPanel.removeAll();
        if (domaine == null || domaine.getGraphe() == null) {
            dashboardContentPanel.revalidate();
            dashboardContentPanel.repaint();
            return;
        }

        JLabel header = new JLabel("📊 Tableau de Bord Temps Réel — " + domaine.getNom());
        header.setFont(AlpineTheme.FONT_TITLE);
        header.setForeground(AlpineTheme.BLEU_NUIT);
        header.setAlignmentX(LEFT_ALIGNMENT);
        dashboardContentPanel.add(header);
        dashboardContentPanel.add(Box.createVerticalStrut(12));

        int[] totalNiv = new int[4];
        int[] ouvNiv = new int[4];
        int totalRem = 0, ouvRem = 0;

        for (Arc arc : domaine.getGraphe().getArcs()) {
            if (arc instanceof Piste p) {
                int idx = switch (p.getNiveau()) {
                    case VERTE -> 0;
                    case BLEUE -> 1;
                    case ROUGE -> 2;
                    case NOIRE -> 3;
                };
                totalNiv[idx]++;
                if (p.getEtat() == EtatArc.OUVERT) ouvNiv[idx]++;
            } else if (arc instanceof RemonteeMecanique) {
                totalRem++;
                if (arc.getEtat() == EtatArc.OUVERT) ouvRem++;
            }
        }

        JPanel niveauxGrid = new JPanel(new GridLayout(1, 5, 12, 0));
        niveauxGrid.setOpaque(false);
        niveauxGrid.setAlignmentX(LEFT_ALIGNMENT);
        niveauxGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE, 105));

        niveauxGrid.add(creerCarteJauge("Pistes Vertes", ouvNiv[0], totalNiv[0], AlpineTheme.PISTE_VERTE));
        niveauxGrid.add(creerCarteJauge("Pistes Bleues", ouvNiv[1], totalNiv[1], AlpineTheme.PISTE_BLEUE));
        niveauxGrid.add(creerCarteJauge("Pistes Rouges", ouvNiv[2], totalNiv[2], AlpineTheme.PISTE_ROUGE));
        niveauxGrid.add(creerCarteJauge("Pistes Noires", ouvNiv[3], totalNiv[3], AlpineTheme.PISTE_NOIRE));
        niveauxGrid.add(creerCarteJauge("Remontées", ouvRem, totalRem, AlpineTheme.REMONTEE_OUVERTE));

        dashboardContentPanel.add(niveauxGrid);
        dashboardContentPanel.add(Box.createVerticalStrut(16));

        JPanel infraCard = new JPanel();
        infraCard.setLayout(new BoxLayout(infraCard, BoxLayout.Y_AXIS));
        infraCard.setBackground(AlpineTheme.BLANC_NEIGE);
        infraCard.setBorder(AlpineTheme.bordureCarte());
        infraCard.setAlignmentX(LEFT_ALIGNMENT);

        JLabel infraTitle = new JLabel("🚡 État des Remontées Mécaniques & Capacités Horaires");
        infraTitle.setFont(AlpineTheme.FONT_SUBTITLE);
        infraTitle.setForeground(AlpineTheme.BLEU_NUIT);
        infraCard.add(infraTitle);
        infraCard.add(Box.createVerticalStrut(8));

        for (Arc arc : domaine.getGraphe().getArcs()) {
            if (arc instanceof RemonteeMecanique r) {
                String badge = r.getEtat() == EtatArc.OUVERT ? "🟢 OUVERT" : "🔴 FERMÉ";
                JLabel row = new JLabel(String.format("%s  |  %s (%s) — %s → %s  •  %.1f min  •  Capacité : %d sk/h",
                        badge, r.getNom(), r.getTypeRemontee().getLibelle(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom(),
                        r.getDureeEstimee(), r.getCapaciteSkieursHeure()));
                row.setFont(AlpineTheme.FONT_BODY);
                row.setForeground(r.getEtat() == EtatArc.OUVERT ? AlpineTheme.BLEU_NUIT : AlpineTheme.PISTE_ROUGE);
                row.setBorder(BorderFactory.createEmptyBorder(3, 0, 3, 0));
                infraCard.add(row);
            }
        }

        dashboardContentPanel.add(infraCard);
        dashboardContentPanel.revalidate();
        dashboardContentPanel.repaint();
    }

    private JPanel creerCarteJauge(String titre, int ouverts, int total, Color couleur) {
        JPanel card = new JPanel(new BorderLayout(4, 6));
        card.setBackground(AlpineTheme.BLANC_NEIGE);
        card.setBorder(AlpineTheme.bordureCarte());

        JLabel lbl = new JLabel(titre);
        lbl.setFont(AlpineTheme.FONT_SMALL);
        lbl.setForeground(AlpineTheme.BLEU_NUIT);

        JLabel val = new JLabel(ouverts + " / " + total);
        val.setFont(new java.awt.Font("Segoe UI", java.awt.Font.BOLD, 18));
        val.setForeground(couleur);

        JProgressBar bar = new JProgressBar(0, Math.max(1, total));
        bar.setValue(ouverts);
        bar.setForeground(couleur);
        bar.setBackground(AlpineTheme.GRIS_MONTAGNE);
        bar.setBorderPainted(false);

        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        card.add(bar, BorderLayout.SOUTH);
        return card;
    }

    public GraphePanel getGraphePanel() {
        return graphePanel;
    }
}
