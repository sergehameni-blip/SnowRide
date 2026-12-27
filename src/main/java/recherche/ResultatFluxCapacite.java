package recherche;

import domaineskiable.Arc;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import enumeration.NiveauSaturation;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class ResultatFluxCapacite {

    private final Sommet source;
    private final Sommet puits;
    private final double flotMaximalSkieursHeure;
    private final List<RemonteeMecanique> goulotsEtranglement;
    private final List<Arc> coupeMinimale;
    private final Map<String, Double> tauxSaturationParRemontee;
    private final Map<String, Double> flotParArc;
    private final Integer demandeSkieursHeure;
    private final boolean demandeEstHypotheseDemo;

    public ResultatFluxCapacite(Sommet source, Sommet puits, double flotMaximalSkieursHeure,
                                List<RemonteeMecanique> goulotsEtranglement,
                                List<Arc> coupeMinimale,
                                Map<String, Double> tauxSaturationParRemontee) {
        this(source, puits, flotMaximalSkieursHeure, goulotsEtranglement, coupeMinimale,
                tauxSaturationParRemontee, Collections.emptyMap(), null, false);
    }

    public ResultatFluxCapacite(Sommet source, Sommet puits, double flotMaximalSkieursHeure,
                                List<RemonteeMecanique> goulotsEtranglement,
                                List<Arc> coupeMinimale,
                                Map<String, Double> tauxSaturationParRemontee,
                                Integer demandeSkieursHeure,
                                boolean demandeEstHypotheseDemo) {
        this(source, puits, flotMaximalSkieursHeure, goulotsEtranglement, coupeMinimale,
                tauxSaturationParRemontee, Collections.emptyMap(), demandeSkieursHeure, demandeEstHypotheseDemo);
    }

    public ResultatFluxCapacite(Sommet source, Sommet puits, double flotMaximalSkieursHeure,
                                List<RemonteeMecanique> goulotsEtranglement,
                                List<Arc> coupeMinimale,
                                Map<String, Double> tauxSaturationParRemontee,
                                Map<String, Double> flotParArc,
                                Integer demandeSkieursHeure,
                                boolean demandeEstHypotheseDemo) {
        this.source = source;
        this.puits = puits;
        this.flotMaximalSkieursHeure = flotMaximalSkieursHeure;
        this.goulotsEtranglement = goulotsEtranglement != null ? new ArrayList<>(goulotsEtranglement) : new ArrayList<>();
        this.coupeMinimale = coupeMinimale != null ? new ArrayList<>(coupeMinimale) : new ArrayList<>();
        this.tauxSaturationParRemontee = tauxSaturationParRemontee != null ? new HashMap<>(tauxSaturationParRemontee) : new HashMap<>();
        this.flotParArc = flotParArc != null ? new HashMap<>(flotParArc) : new HashMap<>();
        this.demandeSkieursHeure = demandeSkieursHeure;
        this.demandeEstHypotheseDemo = demandeEstHypotheseDemo;
    }

    public Sommet getSource() {
        return source;
    }

    public Sommet getPuits() {
        return puits;
    }

    public double getFlotMaximal() {
        return flotMaximalSkieursHeure;
    }

    public List<RemonteeMecanique> getGoulotsEtranglement() {
        return Collections.unmodifiableList(goulotsEtranglement);
    }

    public List<Arc> getCoupeMinimale() {
        return Collections.unmodifiableList(coupeMinimale);
    }

    public Map<String, Double> getTauxSaturationParRemontee() {
        return Collections.unmodifiableMap(tauxSaturationParRemontee);
    }

    /**
     * Retourne le flot calcule (en skieurs/heure) pour chaque arc identifie par son identifiant.
     */
    public Map<String, Double> getFlotParArc() {
        return Collections.unmodifiableMap(flotParArc);
    }

    /**
     * Retourne le flot (en skieurs/heure) traversant l'arc specifie, ou 0.0 s'il n'est pas traverse.
     */
    public double getFlotArc(String arcId) {
        if (arcId == null) {
            return 0.0;
        }
        return flotParArc.getOrDefault(arcId, 0.0);
    }

    /**
     * Indique si l'arc appartient a la coupe minimale calculee (par identifiant d'arc).
     */
    public boolean estDansCoupeMinimale(Arc arc) {
        if (arc == null) {
            return false;
        }
        return coupeMinimale.stream().anyMatch(a -> a.getId().equals(arc.getId()));
    }

    /**
     * Indique si l'arc est identifie comme remontee mecanique limitante (goulot d'etranglement).
     */
    public boolean estGoulot(Arc arc) {
        if (arc == null) {
            return false;
        }
        return goulotsEtranglement.stream().anyMatch(r -> r.getId().equals(arc.getId()));
    }

    public Integer getDemandeSkieursHeure() {
        return demandeSkieursHeure;
    }

    public boolean isDemandeEstHypotheseDemo() {
        return demandeEstHypotheseDemo;
    }

    /**
     * Retourne le taux de charge global de l'axe (demande / flot maximal),
     * ou {@code null} si aucune demande n'a ete fournie ou si le flot maximal est nul ou illimite.
     */
    public Double getTauxChargeAxe() {
        if (demandeSkieursHeure == null || flotMaximalSkieursHeure <= 0.0 || flotMaximalSkieursHeure >= Integer.MAX_VALUE) {
            return null;
        }
        return demandeSkieursHeure / flotMaximalSkieursHeure;
    }

    /**
     * Calcule le taux de charge (demande / capacite) pour une remontee donnee,
     * ou {@code null} si aucune demande n'a ete fournie.
     */
    public Double calculerTauxChargeRemontee(RemonteeMecanique remontee) {
        if (demandeSkieursHeure == null || remontee == null || remontee.getCapaciteHoraire() <= 0) {
            return null;
        }
        return (double) demandeSkieursHeure / remontee.getCapaciteHoraire();
    }

    public String afficher() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("       ANALYSE DES FLUX ET CAPACITES MAXIMALES    \n");
        sb.append("==================================================\n");
        sb.append(String.format("Origine (Source)   : %s%n", formaterSommet(source)));
        sb.append(String.format("Destination (Puits): %s%n", formaterSommet(puits)));

        if (source == null || puits == null) {
            sb.append("--------------------------------------------------\n");
            sb.append("Analyse impossible : sommet source ou destination invalide.\n");
            sb.append("==================================================");
            return sb.toString();
        }

        if (source.equals(puits)) {
            sb.append("--------------------------------------------------\n");
            sb.append("Source et destination identiques : aucun flux a calculer.\n");
            sb.append("==================================================");
            return sb.toString();
        }

        if (flotMaximalSkieursHeure >= Integer.MAX_VALUE) {
            sb.append("Debit maximal theorique : Virtuellement illimite (passage uniquement via des pistes)\n");
            sb.append("--------------------------------------------------\n");
            sb.append("Aucune remontee mecanique limitante sur cet axe.\n");
            if (demandeSkieursHeure != null) {
                sb.append(String.format("Demande evaluee (%s) : %d skieurs/h -> Taux de charge negligeable.%n",
                        libelleDemande(), demandeSkieursHeure));
            }
            sb.append("==================================================");
            return sb.toString();
        }

        sb.append(String.format("Debit maximal theorique : %.0f skieurs/heure%n", flotMaximalSkieursHeure));

        if (flotMaximalSkieursHeure <= 0.0) {
            sb.append("--------------------------------------------------\n");
            sb.append("Aucun chemin ouvert disponible entre la source et la destination\n");
            sb.append("(sommets inaccessibles, hors graphe ou equipements fermes).\n");
            if (demandeSkieursHeure != null) {
                sb.append(String.format("Demande evaluee (%s) : %d skieurs/h -> Taux de charge non calculable (debit nul).%n",
                        libelleDemande(), demandeSkieursHeure));
            }
            sb.append("==================================================");
            return sb.toString();
        }

        sb.append("--------------------------------------------------\n");
        if (demandeSkieursHeure != null) {
            double tauxAxe = demandeSkieursHeure / flotMaximalSkieursHeure;
            NiveauSaturation niveauAxe = NiveauSaturation.depuisTaux(tauxAxe);
            sb.append(String.format("Demande horaire evaluee (%s) : %d skieurs/heure%n",
                    libelleDemande(), demandeSkieursHeure));
            sb.append(String.format("Taux de charge global de l'axe (demande / debit max) : %.1f%% [%s]%n",
                    tauxAxe * 100.0, niveauAxe.getLibelle()));
        } else {
            sb.append("Aucune demande horaire fournie : taux de charge reel non calcule\n");
            sb.append("(seule la capacite maximale theorique et la coupe minimale sont evaluees).\n");
        }
        sb.append("--------------------------------------------------\n");

        if (goulotsEtranglement.isEmpty()) {
            sb.append("Aucune remontee mecanique dans la coupe minimale.\n");
        } else {
            sb.append(String.format("REMONTEES LIMITANTES SUR LA COUPE MINIMALE (%d) :%n", goulotsEtranglement.size()));
            for (RemonteeMecanique r : goulotsEtranglement) {
                sb.append(String.format("   - %s [%s] (%s -> %s) | Type : %s | Etat : %s | Capacite : %d skieurs/h",
                        r.getNom(), r.getId(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom(),
                        r.getTypeRemontee().getLibelle(),
                        r.getEtat().getLibelle(),
                        r.getCapaciteHoraire()));
                if (demandeSkieursHeure != null) {
                    double tauxRemontee = (double) demandeSkieursHeure / r.getCapaciteHoraire();
                    if (coupeMinimale.size() == 1) {
                        sb.append(String.format(" | Taux de charge : %.1f%% [%s]",
                                tauxRemontee * 100.0, NiveauSaturation.depuisTaux(tauxRemontee).getLibelle()));
                    } else {
                        sb.append(String.format(" | Ratio demande totale / capacite : %.1f%%",
                                tauxRemontee * 100.0));
                    }
                }
                sb.append("\n");
            }
        }

        if (!coupeMinimale.isEmpty()) {
            sb.append("--------------------------------------------------\n");
            sb.append("Coupe minimale (arcs limitants) :\n");
            for (Arc a : coupeMinimale) {
                String capStr = a.getCapaciteHoraire() == Integer.MAX_VALUE
                        ? "Illimitee"
                        : a.getCapaciteHoraire() + " skieurs/h";
                double flotArc = getFlotArc(a.getId());
                String flotStr = flotArc >= Integer.MAX_VALUE
                        ? "Illimite"
                        : String.format("%.0f skieurs/h", flotArc);
                sb.append(String.format("   * %s [%s] (%s -> %s) | Etat : %s | Flot : %s | Capacite : %s%n",
                        a.getNom(), a.getId(),
                        a.getSommetDepart().getNom(), a.getSommetArrivee().getNom(),
                        a.getEtat().getLibelle(), flotStr, capStr));
            }
        }
        sb.append("==================================================");
        return sb.toString();
    }

    private String formaterSommet(Sommet s) {
        if (s == null) {
            return "N/A";
        }
        return String.format("%s (%s)", s.getNom(), s.getId());
    }

    private String libelleDemande() {
        return demandeEstHypotheseDemo ? "hypothese de demonstration" : "demande saisie";
    }

    @Override
    public String toString() {
        return afficher();
    }
}
