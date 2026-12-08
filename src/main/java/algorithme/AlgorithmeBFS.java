package algorithme;

import domaineskiable.Arc;
import domaineskiable.Graphe;
import domaineskiable.Piste;
import domaineskiable.Sommet;
import recherche.CriteresRecherche;
import recherche.ParcoursGlisse;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class AlgorithmeBFS {

    private record EtatBFS(Sommet sommetActuel, List<Arc> arcsEmpruntes, java.util.Map<String, Integer> passagesParArc,
                           int nbDescentes, double dureeCumulee, double longueurCumulee) {
    }

    public static ParcoursGlisse rechercherParcours(Graphe graphe, Sommet depart, CriteresRecherche criteres) {
        return new AlgorithmeBFS().rechercherParcoursGlisse(graphe, depart, criteres);
    }

    public ParcoursGlisse rechercherParcoursGlisse(Graphe graphe, Sommet depart, CriteresRecherche criteres) {
        if (graphe == null || depart == null) {
            return new ParcoursGlisse(Collections.emptyList());
        }

        CriteresRecherche crit = criteres != null ? criteres : new CriteresRecherche();
        Queue<EtatBFS> file = new ArrayDeque<>();
        file.add(new EtatBFS(depart, new ArrayList<>(), new java.util.HashMap<>(), 0, 0.0, 0.0));

        while (!file.isEmpty()) {
            EtatBFS etat = file.poll();

            boolean conditionDescentes = etat.nbDescentes() >= crit.getNbDescentesMin();
            boolean conditionRetour = !crit.isAvecRetour() || (etat.arcsEmpruntes().size() > 0 && etat.sommetActuel().equals(depart));

            if (conditionDescentes && conditionRetour && !etat.arcsEmpruntes().isEmpty()) {
                return new ParcoursGlisse(etat.arcsEmpruntes(), crit.isAvecRetour());
            }

            for (Arc arc : graphe.getArcsDepuis(etat.sommetActuel().getId())) {
                if (!crit.accepte(arc)) {
                    continue;
                }

                // Permet de repasser par un même arc (ex: télésiège) jusqu'à 2 fois, conformément aux remarques du professeur
                int nbPassages = etat.passagesParArc().getOrDefault(arc.getId(), 0);
                if (nbPassages >= 2) {
                    continue;
                }

                double nouvelleDuree = etat.dureeCumulee() + arc.getPoids();
                if (nouvelleDuree > crit.getDureeMaxMinutes()) {
                    continue;
                }

                int nouveauNbDescentes = etat.nbDescentes() + (arc instanceof Piste ? 1 : 0);
                double nouvelleLongueur = etat.longueurCumulee() + (arc instanceof Piste ? arc.getLongueur() : 0.0);

                if (nouvelleLongueur > crit.getLongueurMaxMetres()) {
                    continue;
                }

                List<Arc> nouveauxArcs = new ArrayList<>(etat.arcsEmpruntes());
                nouveauxArcs.add(arc);

                java.util.Map<String, Integer> nouveauxPassages = new java.util.HashMap<>(etat.passagesParArc());
                nouveauxPassages.put(arc.getId(), nbPassages + 1);

                file.add(new EtatBFS(arc.getSommetArrivee(), nouveauxArcs, nouveauxPassages,
                        nouveauNbDescentes, nouvelleDuree, nouvelleLongueur));
            }
        }

        return new ParcoursGlisse(Collections.emptyList());
    }

    public static Set<String> trouverSommetsAtteignables(Graphe graphe, String idDepart) {
        Set<String> accessibles = new HashSet<>();
        if (graphe == null || idDepart == null) {
            return accessibles;
        }
        Queue<String> file = new ArrayDeque<>();
        file.add(idDepart);
        accessibles.add(idDepart);

        while (!file.isEmpty()) {
            String u = file.poll();
            for (Arc arc : graphe.getArcsDepuis(u)) {
                if (arc.estEmpruntable()) {
                    String v = arc.getSommetArrivee().getId();
                    if (accessibles.add(v)) {
                        file.add(v);
                    }
                }
            }
        }
        return accessibles;
    }
}
