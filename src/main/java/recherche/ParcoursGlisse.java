package recherche;

import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ParcoursGlisse {

    private final List<Arc> arcs;
    private double dureeTotal;
    private int longueurTotal;
    private int nbDescentes;
    private final boolean estCircuit;
    private final List<Sommet> sommetsTraverses;

    public ParcoursGlisse(List<Arc> arcs, boolean estCircuit) {
        if (arcs == null) {
            this.arcs = new ArrayList<>();
        } else {
            this.arcs = new ArrayList<>(arcs);
        }
        this.estCircuit = estCircuit;
        this.sommetsTraverses = new ArrayList<>();
        calculerStats();
    }

    public ParcoursGlisse(List<Arc> arcs) {
        this(arcs, false);
    }

    private void calculerStats() {
        this.dureeTotal = 0.0;
        this.longueurTotal = 0;
        this.nbDescentes = 0;
        this.sommetsTraverses.clear();

        if (arcs.isEmpty()) {
            return;
        }

        sommetsTraverses.add(arcs.get(0).getSommetDepart());

        for (Arc arc : arcs) {
            dureeTotal += arc.getPoids();
            if (arc instanceof Piste piste) {
                longueurTotal += (int) piste.getLongueur();
                nbDescentes++;
            }
            sommetsTraverses.add(arc.getSommetArrivee());
        }
    }

    public List<Arc> getArcs() {
        return Collections.unmodifiableList(arcs);
    }

    public List<Arc> getSequence() {
        return Collections.unmodifiableList(arcs);
    }

    public double getDureeTotal() {
        return dureeTotal;
    }

    public double getDureeTotale() {
        return dureeTotal;
    }

    public int getLongueurTotal() {
        return longueurTotal;
    }

    public double getLongueurTotale() {
        return longueurTotal;
    }

    public int getNbDescentes() {
        return nbDescentes;
    }

    public boolean isCircuit() {
        return estCircuit;
    }

    public boolean estCircuit() {
        return estCircuit;
    }

    public List<Sommet> getSommetsTraverses() {
        return Collections.unmodifiableList(sommetsTraverses);
    }

    public boolean estVide() {
        return arcs.isEmpty();
    }

    public String afficher() {
        if (arcs.isEmpty()) {
            return "Aucun parcours de glisse trouvé répondant aux critères demandés.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append(String.format("=== PARCOURS DE GLISSE (%s) ===%n", estCircuit ? "Circuit en boucle" : "Parcours linéaire"));
        sb.append(String.format("Durée estimée : %.1f min | Longueur skiable : %d m | Nombre de descentes : %d%n",
                dureeTotal, longueurTotal, nbDescentes));
        sb.append("--------------------------------------------------\n");
        int etape = 1;
        for (Arc arc : arcs) {
            if (arc instanceof Piste piste) {
                sb.append(String.format("%d. [DESCENTE - %s] %s (%s -> %s) - %.0f m (~%.1f min)%n",
                        etape++, piste.getNiveau(), piste.getNom(),
                        piste.getSommetDepart().getNom(), piste.getSommetArrivee().getNom(),
                        piste.getLongueur(), piste.getPoids()));
            } else if (arc instanceof RemonteeMecanique remontee) {
                sb.append(String.format("%d. [REMONTEE - %s] %s (%s -> %s) - %.1f min%n",
                        etape++, remontee.getTypeRemontee().getLibelle(), remontee.getNom(),
                        remontee.getSommetDepart().getNom(), remontee.getSommetArrivee().getNom(),
                        remontee.getPoids()));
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
