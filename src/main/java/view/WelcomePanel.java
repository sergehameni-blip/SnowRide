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
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.Timer;
import java.awt.AlphaComposite;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GradientPaint;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.awt.RenderingHints;
import java.awt.event.MouseEvent;
import java.awt.event.MouseMotionAdapter;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import java.util.function.Consumer;

public class WelcomePanel extends JPanel {

    private BufferedImage panoramaImage;
    private BufferedImage emblemImage;
    private float fadeProgress = 0.0f;
    private float parallaxX = 0.0f;
    private float parallaxY = 0.0f;

    private final JLabel domaineNomLabel;
    private final JLabel statSommetsValue;
    private final JLabel statPistesValue;
    private final JLabel statRemonteesValue;
    private final JLabel statOuvertureValue;

    public WelcomePanel(
            Runnable onOuvrirCarte3D,
            Runnable onOuvrirConsole,
            Consumer<String> onCommandeConsole
    ) {
        setLayout(new BorderLayout());
        setBackground(AlpineTheme.BLEU_NUIT);
        chargerImages();

        // Effet parallax léger et fluide sur l'image panoramique
        addMouseMotionListener(new MouseMotionAdapter() {
            @Override
            public void mouseMoved(MouseEvent e) {
                if (!AlpineTheme.isAnimationsActivees() || getWidth() <= 0 || getHeight() <= 0) {
                    parallaxX = 0f;
                    parallaxY = 0f;
                    return;
                }
                parallaxX = ((float) e.getX() / getWidth() - 0.5f) * 20f;
                parallaxY = ((float) e.getY() / getHeight() - 0.5f) * 12f;
                repaint();
            }
        });

        // Contenu superposé sur l'image panoramique
        JPanel overlay = new JPanel(new BorderLayout(20, 20));
        overlay.setOpaque(false);
        overlay.setBorder(BorderFactory.createEmptyBorder(34, 42, 30, 42));

        // 1. Bloc Hero (Titre, sous-titre, boutons d'action)
        JPanel heroBox = new JPanel();
        heroBox.setOpaque(false);
        heroBox.setLayout(new BoxLayout(heroBox, BoxLayout.Y_AXIS));

        JPanel badgeRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        badgeRow.setOpaque(false);
        JLabel badge = new JLabel("  ALPES FRANÇAISES  •  DOMAINE SKIABLE CONNECTÉ  ");
        badge.setFont(AlpineTheme.FONT_SMALL);
        badge.setForeground(AlpineTheme.BLEU_NUIT);
        badge.setOpaque(true);
        badge.setBackground(AlpineTheme.BLEU_GLACIER);
        badge.setBorder(BorderFactory.createEmptyBorder(4, 10, 4, 10));
        badgeRow.add(badge);
        badgeRow.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heroTitle = new JLabel("Bienvenue sur SnowRide");
        heroTitle.setFont(AlpineTheme.FONT_HERO);
        heroTitle.setForeground(AlpineTheme.BLANC_NEIGE);
        heroTitle.setAlignmentX(LEFT_ALIGNMENT);

        JLabel heroSubtitle = new JLabel("<html><div style='width:580px;'>Explorez les sommets, découvrez vos itinéraires et profitez pleinement de votre domaine skiable.</div></html>");
        heroSubtitle.setFont(AlpineTheme.FONT_SUBHERO);
        heroSubtitle.setForeground(AlpineTheme.GRIS_MONTAGNE);
        heroSubtitle.setAlignmentX(LEFT_ALIGNMENT);

        JPanel ctaRow = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 6));
        ctaRow.setOpaque(false);
        ctaRow.setAlignmentX(LEFT_ALIGNMENT);

        JButton btnCarte3D = AlpineTheme.creerBoutonAlpin("🏔️ Explorer la Carte 3D", AlpineTheme.ORANGE_SOLAIRE, AlpineTheme.BLEU_NUIT);
        btnCarte3D.addActionListener(e -> onOuvrirCarte3D.run());

        JButton btnUsager = AlpineTheme.creerBoutonAlpin("🎿 Espace Skieur", AlpineTheme.BLEU_ALPIN, AlpineTheme.BLANC_NEIGE);
        btnUsager.addActionListener(e -> {
            onOuvrirConsole.run();
            onCommandeConsole.accept("2");
        });

        JButton btnGestionnaire = AlpineTheme.creerBoutonAlpin("🛠️ Espace Gestionnaire", AlpineTheme.VERT_SAPIN, AlpineTheme.BLANC_NEIGE);
        btnGestionnaire.addActionListener(e -> {
            onOuvrirConsole.run();
            onCommandeConsole.accept("3");
        });

        JButton btnDomaine = AlpineTheme.creerBoutonAlpin("🗺️ Changer de Domaine", new Color(255, 255, 255, 45), AlpineTheme.BLANC_NEIGE);
        btnDomaine.addActionListener(e -> {
            onOuvrirConsole.run();
            onCommandeConsole.accept("1");
        });

        ctaRow.add(btnCarte3D);
        ctaRow.add(btnUsager);
        ctaRow.add(btnGestionnaire);
        ctaRow.add(btnDomaine);

        heroBox.add(badgeRow);
        heroBox.add(Box.createVerticalStrut(12));
        heroBox.add(heroTitle);
        heroBox.add(Box.createVerticalStrut(8));
        heroBox.add(heroSubtitle);
        heroBox.add(Box.createVerticalStrut(18));
        heroBox.add(ctaRow);

        overlay.add(heroBox, BorderLayout.NORTH);

        // 2. Cartes d'indicateurs du domaine en bas
        JPanel bottomContainer = new JPanel(new BorderLayout(0, 10));
        bottomContainer.setOpaque(false);

        domaineNomLabel = new JLabel("Domaine actif : chargement...");
        domaineNomLabel.setFont(AlpineTheme.FONT_SUBTITLE);
        domaineNomLabel.setForeground(AlpineTheme.BLEU_GLACIER);

        JPanel statsGrid = new JPanel(new GridLayout(1, 4, 14, 0));
        statsGrid.setOpaque(false);

        statSommetsValue = new JLabel("—");
        statPistesValue = new JLabel("—");
        statRemonteesValue = new JLabel("—");
        statOuvertureValue = new JLabel("—");

        statsGrid.add(creerCarteStat("📍 Sommets & POI", statSommetsValue, AlpineTheme.BLEU_GLACIER));
        statsGrid.add(creerCarteStat("⛷️ Pistes du domaine", statPistesValue, AlpineTheme.PISTE_VERTE));
        statsGrid.add(creerCarteStat("🚡 Remontées", statRemonteesValue, AlpineTheme.ORANGE_SOLAIRE));
        statsGrid.add(creerCarteStat("✅ État d'ouverture", statOuvertureValue, AlpineTheme.BLEU_ALPIN));

        bottomContainer.add(domaineNomLabel, BorderLayout.NORTH);
        bottomContainer.add(statsGrid, BorderLayout.CENTER);

        overlay.add(bottomContainer, BorderLayout.SOUTH);
        add(overlay, BorderLayout.CENTER);

        demarrerAnimationApparition();
    }

    private JPanel creerCarteStat(String titre, JLabel valeurLabel, Color accent) {
        JPanel card = new JPanel(new BorderLayout(4, 6)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(16, 43, 70, 205));
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 14, 14);
                g2.setColor(accent);
                g2.fillRoundRect(0, 0, 5, getHeight(), 4, 4);
                g2.dispose();
            }
        };
        card.setOpaque(false);
        card.setBorder(BorderFactory.createEmptyBorder(12, 16, 12, 14));
        card.setPreferredSize(new Dimension(170, 82));

        JLabel titleLbl = new JLabel(titre);
        titleLbl.setFont(AlpineTheme.FONT_SMALL);
        titleLbl.setForeground(AlpineTheme.BLEU_GLACIER);

        valeurLabel.setFont(new Font("Segoe UI", Font.BOLD, 20));
        valeurLabel.setForeground(AlpineTheme.BLANC_NEIGE);

        card.add(titleLbl, BorderLayout.NORTH);
        card.add(valeurLabel, BorderLayout.CENTER);
        return card;
    }

    public void mettreAJourDomaine(DomaineSkiable domaine) {
        if (domaine == null || domaine.getGraphe() == null) {
            return;
        }
        int nbSommets = domaine.getNombreSommets();
        int nbPistes = 0;
        int nbPistesOuvertes = 0;
        int nbRemontees = 0;
        int nbRemonteesOuvertes = 0;

        for (Arc arc : domaine.getGraphe().getArcs()) {
            if (arc instanceof Piste) {
                nbPistes++;
                if (arc.getEtat() == EtatArc.OUVERT) nbPistesOuvertes++;
            } else if (arc instanceof RemonteeMecanique) {
                nbRemontees++;
                if (arc.getEtat() == EtatArc.OUVERT) nbRemonteesOuvertes++;
            }
        }

        int total = nbPistes + nbRemontees;
        int ouverts = nbPistesOuvertes + nbRemonteesOuvertes;
        int pct = total > 0 ? (int) Math.round((ouverts * 100.0) / total) : 100;

        domaineNomLabel.setText("🏔️ Domaine actif : " + domaine.getNom() + " — " + domaine.getDescription());
        statSommetsValue.setText(nbSommets + " sommets");
        statPistesValue.setText(nbPistesOuvertes + " / " + nbPistes + " ouvertes");
        statRemonteesValue.setText(nbRemonteesOuvertes + " / " + nbRemontees + " ouvertes");
        statOuvertureValue.setText(pct + " % ouvert");
        repaint();
    }

    private void chargerImages() {
        panoramaImage = chargerImage("/images/alpes_panorama.png");
        emblemImage = chargerImage("/images/snowride_emblem.png");
    }

    private BufferedImage chargerImage(String resourcePath) {
        try (InputStream is = getClass().getResourceAsStream(resourcePath)) {
            if (is != null) {
                return ImageIO.read(is);
            }
        } catch (IOException ignored) {
        }
        return null;
    }

    private void demarrerAnimationApparition() {
        if (!AlpineTheme.isAnimationsActivees()) {
            fadeProgress = 1.0f;
            return;
        }
        Timer timer = new Timer(25, e -> {
            fadeProgress = Math.min(1.0f, fadeProgress + 0.06f);
            repaint();
            if (fadeProgress >= 1.0f) {
                ((Timer) e.getSource()).stop();
            }
        });
        timer.start();
    }

    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);
        Graphics2D g2 = (Graphics2D) g.create();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

        int w = getWidth();
        int h = getHeight();

        // Fond dégradé alpin
        GradientPaint skyBg = new GradientPaint(0, 0, AlpineTheme.BLEU_NUIT, 0, h, AlpineTheme.BLEU_ALPIN);
        g2.setPaint(skyBg);
        g2.fillRect(0, 0, w, h);

        // Image panoramique avec léger effet parallax et fondu d'apparition
        if (panoramaImage != null && w > 0 && h > 0) {
            float alpha = Math.max(0.15f, Math.min(1.0f, fadeProgress));
            g2.setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER, alpha));

            double scale = Math.max((double) (w + 40) / panoramaImage.getWidth(),
                                    (double) (h + 30) / panoramaImage.getHeight());
            int drawW = (int) (panoramaImage.getWidth() * scale);
            int drawH = (int) (panoramaImage.getHeight() * scale);
            int drawX = (w - drawW) / 2 - (int) parallaxX;
            int drawY = (h - drawH) / 2 - (int) parallaxY;
            g2.drawImage(panoramaImage, drawX, drawY, drawW, drawH, null);
        }

        // Voile dégradé pour garantir un contraste optimal des textes
        g2.setComposite(AlphaComposite.SrcOver);
        GradientPaint veil = new GradientPaint(
                0, 0, new Color(16, 43, 70, 215),
                w, h, new Color(16, 43, 70, 125)
        );
        g2.setPaint(veil);
        g2.fillRect(0, 0, w, h);

        // Emblème discret en haut à droite
        if (emblemImage != null && w > 500) {
            g2.drawImage(emblemImage, w - 108, 28, 66, 66, null);
        }

        g2.dispose();
    }
}
