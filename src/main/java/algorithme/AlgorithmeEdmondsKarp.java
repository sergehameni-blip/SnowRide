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
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;

public class AlgorithmeEdmondsKarp {

    public static ResultatFluxCapacite calculerFlotMaximal(Graphe graphe, Sommet source, Sommet puits) {
        if (graphe == null || source == null || puits == null || source.equals(puits)) {
            return new ResultatFluxCapacite(source, puits, 0.0, Collections.emptyList(), Collections.emptyList(), Collections.emptyMap());
        }

        // 1. Initialiser le réseau résiduel
        // capacityMap : clé = u -> v, valeur = capacité résiduelle
        Map<String, Map<String, Double>> capaciteResiduelle = new HashMap<>();
        Map<String, Arc> arcMap = new HashMap<>();

        for (Sommet s : graphe.getSommets()) {
            capaciteResiduelle.put(s.getId(), new HashMap<>());
        }

        for (Arc arc : graphe.getArcs()) {
            if (arc.estEmpruntable()) {
                String u = arc.getSommetDepart().getId();
                String v = arc.getSommetArrivee().getId();
                double cap = arc.getCapaciteHoraire();

                capaciteResiduelle.get(u).put(v, capaciteResiduelle.get(u).getOrDefault(v, 0.0) + cap);
                capaciteResiduelle.get(v).putIfAbsent(u, 0.0);
                arcMap.put(u + "->" + v, arc);
            }
        }

        double flotMax = 0.0;
        Map<String, String> parent = new HashMap<>();

        // 2. Recherche itérative de chemins augmentants par BFS (Edmonds-Karp)
        while (bfsCheminAugmentant(capaciteResiduelle, source.getId(), puits.getId(), parent)) {
            // Trouver la capacité résiduelle minimale le long du chemin trouvé
            double flotChemin = Double.MAX_VALUE;
            String v = puits.getId();
            while (!v.equals(source.getId())) {
                String u = parent.get(v);
                flotChemin = Math.min(flotChemin, capaciteResiduelle.get(u).get(v));
                v = u;
            }

            // Mettre à jour les capacités résiduelles
            v = puits.getId();
            while (!v.equals(source.getId())) {
                String u = parent.get(v);
                capaciteResiduelle.get(u).put(v, capaciteResiduelle.get(u).get(v) - flotChemin);
                capaciteResiduelle.get(v).put(u, capaciteResiduelle.get(v).get(u) + flotChemin);
                v = u;
            }

            flotMax += flotChemin;
            parent.clear();
        }

        // 3. Déterminer la coupe minimale (sommets atteignables depuis la source dans le graphe résiduel)
        Set<String> atteignables = new HashSet<>();
        Queue<String> q = new ArrayDeque<>();
        q.add(source.getId());
        atteignables.add(source.getId());

        while (!q.isEmpty()) {
            String u = q.poll();
            for (Map.Entry<String, Double> entry : capaciteResiduelle.get(u).entrySet()) {
                if (entry.getValue() > 0 && atteignables.add(entry.getKey())) {
                    q.add(entry.getKey());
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
                    saturationMap.put(r.getId(), 1.0); // 100% saturé sur la coupe minimale
                }
            }
        }

        return new ResultatFluxCapacite(source, puits, flotMax, goulots, coupeMin, saturationMap);
    }

    private static boolean bfsCheminAugmentant(Map<String, Map<String, Double>> capacite,
                                               String source, String puits,
                                               Map<String, String> parent) {
        Set<String> visites = new HashSet<>();
        Queue<String> file = new ArrayDeque<>();
        file.add(source);
        visites.add(source);

        while (!file.isEmpty()) {
            String u = file.poll();
            if (u.equals(puits)) {
                return true;
            }

            for (Map.Entry<String, Double> entry : capacite.get(u).entrySet()) {
                String v = entry.getKey();
                double capRes = entry.getValue();
                if (capRes > 0 && !visites.contains(v)) {
                    visites.add(v);
                    parent.put(v, u);
                    file.add(v);
                }
            }
        }
        return false;
    }

    /**
     * Identifie les remontées mécaniques dont le taux de charge dépasse le seuil de saturation donné.
     */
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
