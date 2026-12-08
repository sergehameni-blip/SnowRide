package domaineskiable;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Queue;
import java.util.Set;

public class Graphe {

    private final Map<String, Sommet> sommets;
    private final Map<String, List<Arc>> listeAdjacence;
    private final Map<String, Arc> arcs;
    private String fichierSource;

    public Graphe() {
        this.sommets = new LinkedHashMap<>();
        this.listeAdjacence = new HashMap<>();
        this.arcs = new HashMap<>();
    }

    public void ajouterSommet(Sommet s) {
        if (s == null) {
            throw new IllegalArgumentException("Le sommet à ajouter ne peut pas être nul.");
        }
        sommets.put(s.getId(), s);
        listeAdjacence.putIfAbsent(s.getId(), new ArrayList<>());
    }

    public void ajouterArc(Arc a) {
        if (a == null) {
            throw new IllegalArgumentException("L'arc à ajouter ne peut pas être nul.");
        }
        if (!sommets.containsKey(a.getSommetDepart().getId())) {
            throw new IllegalArgumentException(
                    "Le sommet de départ n'existe pas dans le graphe : " + a.getSommetDepart().getId());
        }
        if (!sommets.containsKey(a.getSommetArrivee().getId())) {
            throw new IllegalArgumentException(
                    "Le sommet d'arrivée n'existe pas dans le graphe : " + a.getSommetArrivee().getId());
        }
        listeAdjacence.get(a.getSommetDepart().getId()).add(a);
        arcs.put(a.getId(), a);
    }

    public Optional<Sommet> getSommet(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(sommets.get(id));
    }

    public Sommet getSommetParId(String id) {
        if (id == null) {
            return null;
        }
        return sommets.get(id);
    }

    public Optional<Arc> getArc(String id) {
        if (id == null) {
            return Optional.empty();
        }
        return Optional.ofNullable(arcs.get(id));
    }

    public Arc getArcParId(String id) {
        if (id == null) {
            return null;
        }
        return arcs.get(id);
    }

    public List<Arc> getArcsDepuis(String idSommet) {
        if (idSommet == null || !listeAdjacence.containsKey(idSommet)) {
            return Collections.emptyList();
        }
        return Collections.unmodifiableList(listeAdjacence.get(idSommet));
    }

    public List<Sommet> getVoisins(String idSommet) {
        List<Arc> arcsSortants = getArcsDepuis(idSommet);
        List<Sommet> voisins = new ArrayList<>();
        for (Arc arc : arcsSortants) {
            voisins.add(arc.getSommetArrivee());
        }
        return voisins;
    }

    public List<Sommet> getVoisins(Sommet s) {
        if (s == null) return Collections.emptyList();
        return getVoisins(s.getId());
    }

    public boolean supprimerArc(String idArc) {
        Arc a = arcs.remove(idArc);
        if (a == null) {
            return false;
        }
        List<Arc> adj = listeAdjacence.get(a.getSommetDepart().getId());
        if (adj != null) {
            adj.remove(a);
        }
        return true;
    }

    public Collection<Sommet> getAllSommets() {
        return Collections.unmodifiableCollection(sommets.values());
    }

    public Collection<Sommet> getSommets() {
        return getAllSommets();
    }

    public List<Sommet> getListeSommets() {
        return new ArrayList<>(sommets.values());
    }

    public Collection<Arc> getAllArcs() {
        return Collections.unmodifiableCollection(arcs.values());
    }

    public Collection<Arc> getArcs() {
        return getAllArcs();
    }

    public List<Arc> getListeArcs() {
        return new ArrayList<>(arcs.values());
    }

    public Map<String, List<Arc>> getListeAdjacence() {
        return Collections.unmodifiableMap(listeAdjacence);
    }

    public int getNombreSommets() {
        return sommets.size();
    }

    public int getNombreArcs() {
        return arcs.size();
    }

    public String getFichierSource() {
        return fichierSource;
    }

    public void setFichierSource(String fichierSource) {
        this.fichierSource = fichierSource;
    }

    public Set<String> getSommetsAccessiblesDepuis(String idDepart) {
        Set<String> accessibles = new HashSet<>();
        if (idDepart == null || !sommets.containsKey(idDepart)) {
            return accessibles;
        }
        Queue<String> file = new LinkedList<>();
        file.add(idDepart);
        accessibles.add(idDepart);

        while (!file.isEmpty()) {
            String courant = file.poll();
            for (Arc arc : getArcsDepuis(courant)) {
                if (arc.estEmpruntable()) {
                    String destination = arc.getSommetArrivee().getId();
                    if (accessibles.add(destination)) {
                        file.add(destination);
                    }
                }
            }
        }
        return accessibles;
    }

    public boolean estConnexe() {
        return estConnexeFaiblement();
    }

    public boolean estConnexeFaiblement() {
        if (sommets.isEmpty()) {
            return true;
        }
        Map<String, Set<String>> nonOriente = new HashMap<>();
        for (String id : sommets.keySet()) {
            nonOriente.put(id, new HashSet<>());
        }
        for (Arc arc : arcs.values()) {
            nonOriente.get(arc.getSommetDepart().getId()).add(arc.getSommetArrivee().getId());
            nonOriente.get(arc.getSommetArrivee().getId()).add(arc.getSommetDepart().getId());
        }

        Set<String> visites = new HashSet<>();
        Queue<String> file = new LinkedList<>();
        String premier = sommets.keySet().iterator().next();
        file.add(premier);
        visites.add(premier);

        while (!file.isEmpty()) {
            String courant = file.poll();
            for (String voisin : nonOriente.get(courant)) {
                if (visites.add(voisin)) {
                    file.add(voisin);
                }
            }
        }
        return visites.size() == sommets.size();
    }

    @Override
    public String toString() {
        return "Graphe[sommets=" + sommets.size() + ", arcs=" + arcs.size() + "]";
    }
}
