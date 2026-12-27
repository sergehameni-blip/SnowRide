package recherche;

import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class Itineraire {

    private final List<Arc> arcs;
    private double dureeTotal;
    private int longueurTotal;
    private final List<Sommet> sommetsTraverses;

    public Itineraire(List<Arc> arcs) {
        if (arcs == null) {
            throw new IllegalArgumentException("La liste des arcs de l'itineraire ne peut pas etre nulle.");
        }
        this.arcs = new ArrayList<>(arcs);
        this.sommetsTraverses = new ArrayList<>();
        calculerDureeEtLongueur();
    }

    public void calculerDureeEtLongueur() {
        this.dureeTotal = 0.0;
        this.longueurTotal = 0;
        this.sommetsTraverses.clear();

        if (!arcs.isEmpty()) {
            sommetsTraverses.add(arcs.get(0).getSommetDepart());
        }

        for (Arc arc : arcs) {
            dureeTotal += arc.getPoids();
            if (arc instanceof Piste piste) {
                longueurTotal += (int) piste.getLongueur();
            }
            sommetsTraverses.add(arc.getSommetArrivee());
        }
    }

    public String afficher() {
        if (estVide()) {
            return "Itineraire vide - aucun trajet disponible.";
        }
        StringBuilder sb = new StringBuilder();
        sb.append("=== ITINERAIRE ===\n");
        sb.append(String.format("Duree totale : %.1f min | Longueur descentes : %d m%n", dureeTotal, longueurTotal));
        sb.append("Etapes :\n");
        for (int i = 0; i < arcs.size(); i++) {
            Arc arc = arcs.get(i);
            sb.append(String.format("  %d. [%s] %s : %s  ->  %s (%.1f min)%n",
                    i + 1,
                    arc.getClass().getSimpleName(),
                    arc.getNom(),
                    arc.getSommetDepart().getNom(),
                    arc.getSommetArrivee().getNom(),
                    arc.getPoids()));
        }
        return sb.toString();
    }

    public boolean estVide() {
        return arcs.isEmpty();
    }

    public List<Arc> getArcs() {
        return Collections.unmodifiableList(arcs);
    }

    public List<Arc> getSequence() {
        return getArcs();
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

    public double getDistanceTotale() {
        return longueurTotal;
    }

    public List<Sommet> getSommetsTraverses() {
        return Collections.unmodifiableList(sommetsTraverses);
    }

    public int getNombreRemontees() {
        int count = 0;
        for (Arc arc : arcs) {
            if (arc instanceof domaineskiable.RemonteeMecanique) {
                count++;
            }
        }
        return count;
    }
}
