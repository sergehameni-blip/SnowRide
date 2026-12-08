package algorithme;

import domaineskiable.Arc;
import domaineskiable.Graphe;
import domaineskiable.Sommet;
import recherche.CriteresRecherche;
import recherche.Itineraire;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;

public class AlgorithmeDijkstra {

    private record EtapeDijkstra(Sommet sommet, double tempsCumule) implements Comparable<EtapeDijkstra> {
        @Override
        public int compareTo(EtapeDijkstra autre) {
            return Double.compare(this.tempsCumule, autre.tempsCumule);
        }
    }

    public Itineraire trouverPlusCourtChemin(Graphe graphe, Sommet depart, Sommet arrivee, CriteresRecherche criteres) {
        return calculerPlusCourtChemin(graphe, depart, arrivee, criteres);
    }

    public static Itineraire calculerPlusCourtChemin(Graphe graphe, Sommet depart, Sommet arrivee, CriteresRecherche criteres) {
        if (graphe == null || depart == null || arrivee == null) {
            return new Itineraire(Collections.emptyList());
        }

        if (depart.equals(arrivee)) {
            return new Itineraire(Collections.emptyList());
        }

        CriteresRecherche crit = criteres != null ? criteres : new CriteresRecherche();

        Map<String, Double> distances = new HashMap<>();
        Map<String, Arc> arcPrecedent = new HashMap<>();
        PriorityQueue<EtapeDijkstra> filePriorite = new PriorityQueue<>();

        for (Sommet s : graphe.getSommets()) {
            distances.put(s.getId(), Double.MAX_VALUE);
        }

        distances.put(depart.getId(), 0.0);
        filePriorite.add(new EtapeDijkstra(depart, 0.0));

        while (!filePriorite.isEmpty()) {
            EtapeDijkstra etape = filePriorite.poll();
            Sommet courant = etape.sommet();
            double tempsCourant = etape.tempsCumule();

            if (tempsCourant > distances.get(courant.getId())) {
                continue;
            }

            if (courant.equals(arrivee)) {
                break;
            }

            for (Arc arc : graphe.getArcsDepuis(courant.getId())) {
                if (!crit.accepte(arc)) {
                    continue;
                }

                double poidsArc;
                if (crit.isMinimiserRemontees()) {
                    // Minimiser les remontées mécaniques : poids 1 pour remontée, 0 pour piste
                    poidsArc = (arc instanceof domaineskiable.RemonteeMecanique) ? 1.0 : 0.0;
                } else if (arc instanceof domaineskiable.RemonteeMecanique rm) {
                    // Prise en compte du temps d'attente lié à la saturation
                    poidsArc = rm.getDureeEstimee() + rm.getTempsAttenteEstime();
                } else {
                    poidsArc = arc.getPoids();
                }

                double nouveauTemps = tempsCourant + poidsArc;
                if (nouveauTemps > crit.getDureeMaxMinutes()) {
                    continue;
                }

                Sommet voisin = arc.getSommetArrivee();
                if (nouveauTemps < distances.getOrDefault(voisin.getId(), Double.MAX_VALUE)) {
                    distances.put(voisin.getId(), nouveauTemps);
                    arcPrecedent.put(voisin.getId(), arc);
                    filePriorite.add(new EtapeDijkstra(voisin, nouveauTemps));
                }
            }
        }

        if (!arcPrecedent.containsKey(arrivee.getId())) {
            return new Itineraire(Collections.emptyList());
        }

        List<Arc> cheminInverse = new ArrayList<>();
        String idCourant = arrivee.getId();
        while (arcPrecedent.containsKey(idCourant)) {
            Arc arc = arcPrecedent.get(idCourant);
            cheminInverse.add(arc);
            idCourant = arc.getSommetDepart().getId();
        }

        Collections.reverse(cheminInverse);
        return new Itineraire(cheminInverse);
    }

    /**
     * Recherche le service le plus proche (ex: RESTAURANT, POSTE_SECOURS, SANITAIRES).
     */
    public static java.util.Optional<Itineraire> trouverServicePlusProche(Graphe graphe, Sommet depart,
                                                                         enumeration.TypeInfrastructure type,
                                                                         CriteresRecherche criteres) {
        if (graphe == null || depart == null || type == null) {
            return java.util.Optional.empty();
        }

        Itineraire meilleurItineraire = null;
        double meilleureDuree = Double.MAX_VALUE;

        for (Sommet s : graphe.getSommets()) {
            if (s.getType() == type) {
                Itineraire it = calculerPlusCourtChemin(graphe, depart, s, criteres);
                if (!it.estVide() && it.getDureeTotal() < meilleureDuree) {
                    meilleureDuree = it.getDureeTotal();
                    meilleurItineraire = it;
                }
            }
        }

        return java.util.Optional.ofNullable(meilleurItineraire);
    }
}
