package algorithme;

import domaineskiable.Arc;
import domaineskiable.Graphe;
import domaineskiable.Sommet;
import enumeration.EtatArc;
import recherche.ResultatAnalyse;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public class AlgorithmeTarjan {

    private int index;
    private final Map<String, Integer> ids = new HashMap<>();
    private final Map<String, Integer> lowLink = new HashMap<>();
    private final Set<String> onStack = new HashSet<>();
    private final Deque<Sommet> stack = new ArrayDeque<>();
    private final List<List<Sommet>> sccs = new ArrayList<>();

    public static List<List<Sommet>> calculerCFC(Graphe graphe) {
        if (graphe == null) {
            return new ArrayList<>();
        }
        return new AlgorithmeTarjan().executer(graphe);
    }

    private List<List<Sommet>> executer(Graphe graphe) {
        index = 0;
        ids.clear();
        lowLink.clear();
        onStack.clear();
        stack.clear();
        sccs.clear();

        for (Sommet s : graphe.getSommets()) {
            if (!ids.containsKey(s.getId())) {
                dfs(graphe, s);
            }
        }
        return sccs;
    }

    private void dfs(Graphe graphe, Sommet at) {
        ids.put(at.getId(), index);
        lowLink.put(at.getId(), index);
        index++;
        stack.push(at);
        onStack.add(at.getId());

        for (Arc arc : graphe.getArcsDepuis(at.getId())) {
            if (arc.estEmpruntable()) {
                Sommet to = arc.getSommetArrivee();
                if (!ids.containsKey(to.getId())) {
                    dfs(graphe, to);
                    lowLink.put(at.getId(), Math.min(lowLink.get(at.getId()), lowLink.get(to.getId())));
                } else if (onStack.contains(to.getId())) {
                    lowLink.put(at.getId(), Math.min(lowLink.get(at.getId()), ids.get(to.getId())));
                }
            }
        }

        if (ids.get(at.getId()).equals(lowLink.get(at.getId()))) {
            List<Sommet> scc = new ArrayList<>();
            while (true) {
                Sommet node = stack.pop();
                onStack.remove(node.getId());
                scc.add(node);
                if (node.equals(at)) break;
            }
            sccs.add(scc);
        }
    }

    public ResultatAnalyse analyserImpactFermeture(Graphe graphe, Arc arcFerme, Sommet depart) {
        return analyserAccessibilite(graphe, depart, arcFerme);
    }

    public static ResultatAnalyse analyserAccessibilite(Graphe graphe, Sommet depart, Arc arcFerme) {
        if (graphe == null || depart == null) {
            return new ResultatAnalyse(arcFerme, depart, List.of(), List.of(), List.of(), List.of(), "Paramètres invalides");
        }

        Set<String> accessiblesAvant = AlgorithmeBFS.trouverSommetsAtteignables(graphe, depart.getId());

        EtatArc etatInitial = arcFerme != null ? arcFerme.getEtat() : null;
        if (arcFerme != null) {
            arcFerme.setEtat(EtatArc.FERME);
        }

        Set<String> accessiblesApres;
        List<List<Sommet>> cfcApres;
        List<Sommet> encoreAccessibles = new ArrayList<>();
        List<Sommet> sansRetour = new ArrayList<>();
        try {
            accessiblesApres = AlgorithmeBFS.trouverSommetsAtteignables(graphe, depart.getId());
            cfcApres = calculerCFC(graphe);

            for (String id : accessiblesApres) {
                Sommet s = graphe.getSommetParId(id);
                if (s != null) {
                    encoreAccessibles.add(s);
                    // Vérifier si un chemin orienté existe pour revenir au départ pendant que l'arc est fermé
                    Set<String> atteignablesDepuisS = AlgorithmeBFS.trouverSommetsAtteignables(graphe, s.getId());
                    if (!s.equals(depart) && !atteignablesDepuisS.contains(depart.getId())) {
                        sansRetour.add(s);
                    }
                }
            }
        } finally {
            if (arcFerme != null && etatInitial != null) {
                arcFerme.setEtat(etatInitial);
            }
        }

        List<Sommet> inaccessibles = new ArrayList<>();
        for (String id : accessiblesAvant) {
            if (!accessiblesApres.contains(id)) {
                Sommet s = graphe.getSommetParId(id);
                if (s != null) inaccessibles.add(s);
            }
        }

        String impactDesc = inaccessibles.isEmpty() && sansRetour.isEmpty()
                ? "La fermeture n'isole aucun sommet supplémentaire depuis " + depart.getNom() + "."
                : "Impact de fermeture : " + inaccessibles.size() + " sommet(s) inaccessible(s), "
                + sansRetour.size() + " sommet(s) sans retour possible vers " + depart.getNom() + ".";

        return new ResultatAnalyse(arcFerme, depart, inaccessibles, sansRetour, encoreAccessibles, cfcApres, impactDesc);
    }
}
