package service;

import exception.DomaineNonChargeException;
import exception.SommetInexistantException;
import exception.SnowRideException;
import domaineskiable.Arc;
import domaineskiable.Sommet;
import recherche.CriteresRecherche;
import recherche.Itineraire;
import recherche.ParcoursGlisse;
import recherche.ResultatAnalyse;
import algorithme.AlgorithmeBFS;
import algorithme.AlgorithmeDijkstra;
import algorithme.AlgorithmeTarjan;

import java.util.List;

/**
 * Service responsable des fonctionnalités de recherche d'itinéraires,
 * de parcours et d'analyse de connectivité du graphe du domaine skiable.
 * Orchestre les appels aux algorithmes de graphe (Dijkstra, BFS, Tarjan).
 *
 * @author Équipe SnowRide - ECE ING2 2026-2027
 * @version 1.0
 */
public class RechercheService {

    /** Service de domaine pour accéder aux données du domaine actuel. */
    private final DomaineService domaineService;

    /** Algorithme de Dijkstra pour le calcul du plus court chemin. */
    private final AlgorithmeDijkstra dijkstra;

    /** Algorithme BFS pour le parcours en largeur et exploration. */
    private final AlgorithmeBFS bfs;

    /** Algorithme de Tarjan pour les composantes fortement connexes. */
    private final AlgorithmeTarjan tarjan;

    /**
     * Construit un RechercheService avec le service de domaine fourni.
     * Les instances d'algorithmes sont créées en interne.
     *
     * @param domaineService le service de domaine
     */
    public RechercheService(DomaineService domaineService) {
        this.domaineService = domaineService;
        this.dijkstra = new AlgorithmeDijkstra();
        this.bfs = new AlgorithmeBFS();
        this.tarjan = new AlgorithmeTarjan();
    }

    /**
     * Recherche le meilleur itinéraire entre deux sommets selon les critères donnés.
     * Utilise l'algorithme de Dijkstra sur le graphe du domaine actuel.
     *
     * @param idDepart  l'identifiant du sommet de départ
     * @param idArrivee l'identifiant du sommet d'arrivée
     * @param criteres  les critères de recherche (niveau max, type transport, etc.)
     * @return l'itinéraire trouvé, ou un itinéraire vide si aucun chemin n'existe
     * @throws DomaineNonChargeException si aucun domaine n'est chargé
     * @throws SommetInexistantException si l'un des sommets n'existe pas
     */
    public Itineraire rechercherItineraire(String idDepart, String idArrivee, CriteresRecherche criteres) {
        domaineService.getDomaineActuel(); // vérifie que le domaine est chargé
        Sommet depart = domaineService.getSommetParId(idDepart)
                .orElseThrow(() -> new SommetInexistantException(idDepart));
        Sommet arrivee = domaineService.getSommetParId(idArrivee)
                .orElseThrow(() -> new SommetInexistantException(idArrivee));
        return dijkstra.calculerPlusCourtChemin(
                domaineService.getDomaineActuel().getGraphe(),
                depart,
                arrivee,
                criteres);
    }

    /**
     * Recherche un parcours glisse (enchaînement de pistes) depuis un sommet de départ
     * selon les critères donnés. Utilise l'algorithme BFS.
     *
     * @param idDepart l'identifiant du sommet de départ
     * @param criteres les critères de recherche (niveau max, longueur minimale, etc.)
     * @return le parcours glisse trouvé, ou un parcours vide si aucun n'est disponible
     * @throws DomaineNonChargeException si aucun domaine n'est chargé
     * @throws SommetInexistantException si le sommet de départ n'existe pas
     */
    public ParcoursGlisse rechercherParcoursGlisse(String idDepart, CriteresRecherche criteres) {
        domaineService.getDomaineActuel(); // vérifie que le domaine est chargé
        Sommet depart = domaineService.getSommetParId(idDepart)
                .orElseThrow(() -> new SommetInexistantException(idDepart));
        return bfs.rechercherParcoursGlisse(
                domaineService.getDomaineActuel().getGraphe(),
                depart,
                criteres);
    }

    /**
     * Analyse l'impact de la fermeture d'un arc sur l'accessibilité du domaine.
     * Utilise l'algorithme de Tarjan pour détecter les sommets devenus inaccessibles.
     *
     * @param idArc        l'identifiant de l'arc dont on simule la fermeture
     * @param idSommetRef  l'identifiant du sommet de référence (point de départ des skieurs)
     * @return le résultat de l'analyse d'impact
     * @throws DomaineNonChargeException si aucun domaine n'est chargé
     * @throws SnowRideException         si l'arc ou le sommet de référence n'existe pas
     */
    public ResultatAnalyse analyserImpactFermeture(String idArc, String idSommetRef) {
        domaineService.getDomaineActuel(); // vérifie que le domaine est chargé
        Arc arc = domaineService.getArcParId(idArc)
                .orElseThrow(() -> new SnowRideException("Arc avec l'identifiant '" + idArc + "' introuvable."));
        Sommet sommetRef = domaineService.getSommetParId(idSommetRef)
                .orElseThrow(() -> new SommetInexistantException(idSommetRef));
        return tarjan.analyserImpactFermeture(
                domaineService.getDomaineActuel().getGraphe(),
                arc,
                sommetRef);
    }

    /**
     * Calcule et retourne toutes les composantes fortement connexes (CFC) du graphe
     * du domaine actuel. Utilise l'algorithme de Tarjan.
     *
     * @return liste des composantes fortement connexes, chaque CFC étant une liste de sommets
     * @throws DomaineNonChargeException si aucun domaine n'est chargé
     */
    public List<List<Sommet>> getComposantesFortementConnexes() {
        domaineService.getDomaineActuel(); // vérifie que le domaine est chargé
        return tarjan.calculerCFC(domaineService.getDomaineActuel().getGraphe());
    }
}
