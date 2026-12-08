package recherche;

import domaineskiable.Arc;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;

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

    public ResultatFluxCapacite(Sommet source, Sommet puits, double flotMaximalSkieursHeure,
                                List<RemonteeMecanique> goulotsEtranglement,
                                List<Arc> coupeMinimale,
                                Map<String, Double> tauxSaturationParRemontee) {
        this.source = source;
        this.puits = puits;
        this.flotMaximalSkieursHeure = flotMaximalSkieursHeure;
        this.goulotsEtranglement = goulotsEtranglement != null ? new ArrayList<>(goulotsEtranglement) : new ArrayList<>();
        this.coupeMinimale = coupeMinimale != null ? new ArrayList<>(coupeMinimale) : new ArrayList<>();
        this.tauxSaturationParRemontee = tauxSaturationParRemontee != null ? new HashMap<>(tauxSaturationParRemontee) : new HashMap<>();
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

    public String afficher() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("       ANALYSE DES FLUX ET CAPACITÉS MAXIMALES    \n");
        sb.append("==================================================\n");
        sb.append(String.format("Origine (Source)  : %s (%s)%n", source != null ? source.getNom() : "N/A", source != null ? source.getId() : ""));
        sb.append(String.format("Destination (Puits): %s (%s)%n", puits != null ? puits.getNom() : "N/A", puits != null ? puits.getId() : ""));
        sb.append(String.format("Débit maximal absorbable : %.0f skieurs/heure%n", flotMaximalSkieursHeure));
        sb.append("--------------------------------------------------\n");

        if (goulotsEtranglement.isEmpty()) {
            sb.append("✓ Aucun goulot d'étranglement critique détecté sur cet axe.\n");
        } else {
            sb.append(String.format("⚠️ GOULOTS D'ÉTRANGLEMENT DÉTECTÉS (%d) :%n", goulotsEtranglement.size()));
            for (RemonteeMecanique r : goulotsEtranglement) {
                sb.append(String.format("   - %s (%s -> %s) : Capacité %d skieurs/h | Saturation: %.1f%%%n",
                        r.getNom(), r.getSommetDepart().getNom(), r.getSommetArrivee().getNom(),
                        r.getCapaciteHoraire(), r.getTauxCharge() * 100));
            }
        }

        if (!coupeMinimale.isEmpty()) {
            sb.append("--------------------------------------------------\n");
            sb.append("Coupe minimale (infrastructures limitantes) :\n");
            for (Arc a : coupeMinimale) {
                sb.append(String.format("   * %s (%d skieurs/h)%n", a.getNom(), a.getCapaciteHoraire()));
            }
        }
        sb.append("==================================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        return afficher();
    }
}
