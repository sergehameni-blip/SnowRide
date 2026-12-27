package algorithme;

import domaineskiable.Arc;
import domaineskiable.Graphe;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import recherche.ResultatFluxCapacite;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class AlgorithmeEdmondsKarp {

    /** Demande horaire par defaut utilisee uniquement comme hypothese explicite de demonstration. */
    public static final int DEMANDE_DEMO_PAR_DEFAUT = 1000;

    /**
     * Arete du graphe residuel associee individuellement a un arc du domaine.
     * Permet de distinguer les flots de deux arcs paralleles reliant les memes sommets.
     */
    private static final class AreteResiduelle {
        final String origine;
        final String destination;
        final double capaciteInitiale;
        double capaciteResiduelle;
        AreteResiduelle opposee;

        AreteResiduelle(String origine, String destination, double capaciteInitiale, double capaciteResiduelle) {
            this.origine = origine;
            this.destination = destination;
            this.capaciteInitiale = capaciteInitiale;
            this.capaciteResiduelle = capaciteResiduelle;
        }
    }

    public static ResultatFluxCapacite calculerFlotMaximal(Graphe graphe, Sommet source, Sommet puits) {
        return calculerFlotMaximal(graphe, source, puits, null, false);
    }

    public static ResultatFluxCapacite calculerFlotMaximal(Graphe graphe, Sommet source, Sommet puits,
                                                           Integer demandeSkieursHeure,
                                                           boolean demandeEstHypotheseDemo) {
        if (demandeSkieursHeure != null && demandeSkieursHeure <= 0) {
            throw new IllegalArgumentException(
                    "La demande horaire doit etre strictement positive (obtenu : " + demandeSkieursHeure + ").");
        }

        Map<String, Double> flotParArc = new LinkedHashMap<>();
        if (graphe != null) {
            for (Arc arc : graphe.getArcs()) {
                flotParArc.put(arc.getId(), 0.0);
            }
        }

        if (graphe == null || source == null || puits == null || source.equals(puits)
                || graphe.getSommetParId(source.getId()) == null
                || graphe.getSommetParId(puits.getId()) == null) {
            return new ResultatFluxCapacite(source, puits, 0.0,
                    Collections.emptyList(), Collections.emptyList(), Collections.emptyMap(),
                    flotParArc, demandeSkieursHeure, demandeEstHypotheseDemo);
        }

        // 1. Construire le reseau residuel arc par arc (sans fusionner les arcs paralleles)
        Map<String, List<AreteResiduelle>> adjacence = new HashMap<>();
        Map<String, AreteResiduelle> aretesDirectes = new LinkedHashMap<>();

        for (Sommet s : graphe.getSommets()) {
            adjacence.put(s.getId(), new ArrayList<>());
        }

        // Parcourir les arcs via listeAdjacence pour conserver un ordre deterministe (ordre d'ajout)
        for (Sommet s : graphe.getSommets()) {
            for (Arc arc : graphe.getArcsDepuis(s.getId())) {
                if (arc.estEmpruntable()) {
                    String u = arc.getSommetDepart().getId();
                    String v = arc.getSommetArrivee().getId();
                    double cap = arc.getCapaciteHoraire();

                    if (cap > 0 && adjacence.containsKey(u) && adjacence.containsKey(v)) {
                        AreteResiduelle directe = new AreteResiduelle(u, v, cap, cap);
                        AreteResiduelle retour = new AreteResiduelle(v, u, cap, 0.0);
                        directe.opposee = retour;
                        retour.opposee = directe;

                        adjacence.get(u).add(directe);
                        adjacence.get(v).add(retour);
                        aretesDirectes.put(arc.getId(), directe);
                    }
                }
            }
        }

        double flotMax = 0.0;
        Map<String, AreteResiduelle> parent = new HashMap<>();

        // 2. Recherche iterative de chemins augmentants par BFS (Edmonds-Karp)
        while (bfsCheminAugmentant(adjacence, source.getId(), puits.getId(), parent)) {
            double flotChemin = Double.MAX_VALUE;
            String v = puits.getId();
            while (!v.equals(source.getId())) {
                AreteResiduelle edge = parent.get(v);
                flotChemin = Math.min(flotChemin, edge.capaciteResiduelle);
                v = edge.origine;
            }

            v = puits.getId();
            while (!v.equals(source.getId())) {
                AreteResiduelle edge = parent.get(v);
                edge.capaciteResiduelle -= flotChemin;
                edge.opposee.capaciteResiduelle += flotChemin;
                v = edge.origine;
            }

            flotMax += flotChemin;
            parent.clear();
        }

        // Enregistrer le flot individuel de chaque arc par son identifiant
        for (Map.Entry<String, AreteResiduelle> entry : aretesDirectes.entrySet()) {
            AreteResiduelle directe = entry.getValue();
            double flotArc = Math.max(0.0, directe.opposee.capaciteResiduelle);
            flotParArc.put(entry.getKey(), flotArc);
        }

        // 3. Determiner la coupe minimale (sommets atteignables depuis la source dans le graphe residuel)
        Set<String> atteignables = new HashSet<>();
        Queue<String> q = new ArrayDeque<>();
        q.add(source.getId());
        atteignables.add(source.getId());

        while (!q.isEmpty()) {
            String u = q.poll();
            for (AreteResiduelle edge : adjacence.getOrDefault(u, Collections.emptyList())) {
                if (edge.capaciteResiduelle > 0 && atteignables.add(edge.destination)) {
                    q.add(edge.destination);
                }
            }
        }

        List<Arc> coupeMin = new ArrayList<>();
        List<RemonteeMecanique> goulots = new ArrayList<>();
        Map<String, Double> saturationMap = new HashMap<>();

        for (Arc arc : graphe.getArcs()) {
            String u = arc.getSommetDepart().getId();
            String v = arc.getSommetArrivee().getId();
            if (atteignables.contains(u) && !atteignables.contains(v) && arc.estEmpruntable()) {
                coupeMin.add(arc);
                if (arc instanceof RemonteeMecanique r) {
                    goulots.add(r);
                    double taux = (demandeSkieursHeure != null && r.getCapaciteHoraire() > 0)
                            ? (double) demandeSkieursHeure / r.getCapaciteHoraire()
                            : 1.0;
                    saturationMap.put(r.getId(), taux);
                }
            }
        }

        return new ResultatFluxCapacite(source, puits, flotMax, goulots, coupeMin, saturationMap,
                flotParArc, demandeSkieursHeure, demandeEstHypotheseDemo);
    }

    private static boolean bfsCheminAugmentant(Map<String, List<AreteResiduelle>> adjacence,
                                               String source, String puits,
                                               Map<String, AreteResiduelle> parent) {
        Set<String> visites = new HashSet<>();
        Queue<String> file = new ArrayDeque<>();
        file.add(source);
        visites.add(source);

        while (!file.isEmpty()) {
            String u = file.poll();
            if (u.equals(puits)) {
                return true;
            }

            for (AreteResiduelle edge : adjacence.getOrDefault(u, Collections.emptyList())) {
                if (edge.capaciteResiduelle > 0 && visites.add(edge.destination)) {
                    parent.put(edge.destination, edge);
                    file.add(edge.destination);
                }
            }
        }
        return false;
    }

    public static List<RemonteeMecanique> identifierGoulotsEtranglement(Graphe graphe, double seuilSaturation) {
        List<RemonteeMecanique> goulots = new ArrayList<>();
        if (graphe == null) {
            return goulots;
        }
        for (Arc arc : graphe.getArcs()) {
            if (arc instanceof RemonteeMecanique rm && rm.estEmpruntable()) {
                if (rm.getTauxCharge() >= seuilSaturation) {
                    goulots.add(rm);
                }
            }
        }
        return goulots;
    }
}
