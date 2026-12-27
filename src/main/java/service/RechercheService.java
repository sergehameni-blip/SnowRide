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
import recherche.ResultatFluxCapacite;
import algorithme.AlgorithmeBFS;
import algorithme.AlgorithmeDijkstra;
import algorithme.AlgorithmeEdmondsKarp;
import algorithme.AlgorithmeTarjan;

import java.util.List;

public class RechercheService {

    private final DomaineService domaineService;

    private final AlgorithmeDijkstra dijkstra;

    private final AlgorithmeBFS bfs;

    private final AlgorithmeTarjan tarjan;


    public RechercheService(DomaineService domaineService) {
        this.domaineService = domaineService;
        this.dijkstra = new AlgorithmeDijkstra();
        this.bfs = new AlgorithmeBFS();
        this.tarjan = new AlgorithmeTarjan();
    }

    public Itineraire rechercherItineraire(String idDepart, String idArrivee, CriteresRecherche criteres) {
        domaineService.getDomaineActuel(); // verifie que le domaine est charge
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

    public ParcoursGlisse rechercherParcoursGlisse(String idDepart, CriteresRecherche criteres) {
        domaineService.getDomaineActuel(); // verifie que le domaine est charge
        Sommet depart = domaineService.getSommetParId(idDepart)
                .orElseThrow(() -> new SommetInexistantException(idDepart));
        return bfs.rechercherParcoursGlisse(
                domaineService.getDomaineActuel().getGraphe(),
                depart,
                criteres);
    }


    public ResultatAnalyse analyserImpactFermeture(String idArc, String idSommetRef) {
        domaineService.getDomaineActuel(); // verifie que le domaine est charge
        Arc arc = domaineService.getArcParId(idArc)
                .orElseThrow(() -> new SnowRideException("Arc avec l'identifiant '" + idArc + "' introuvable."));
        Sommet sommetRef = domaineService.getSommetParId(idSommetRef)
                .orElseThrow(() -> new SommetInexistantException(idSommetRef));
        return tarjan.analyserImpactFermeture(
                domaineService.getDomaineActuel().getGraphe(),
                arc,
                sommetRef);
    }


    public List<List<Sommet>> getComposantesFortementConnexes() {
        domaineService.getDomaineActuel(); // verifie que le domaine est charge
        return tarjan.calculerCFC(domaineService.getDomaineActuel().getGraphe());
    }

    public ResultatFluxCapacite analyserCapaciteEtGoulots(String idSource, String idPuits) {
        return analyserCapaciteEtGoulots(idSource, idPuits, null, false);
    }

    public ResultatFluxCapacite analyserCapaciteEtGoulots(String idSource, String idPuits,
                                                          Integer demandeSkieursHeure,
                                                          boolean demandeEstHypotheseDemo) {
        domaineService.getDomaineActuel(); // verifie que le domaine est charge
        Sommet source = domaineService.getSommetParId(idSource)
                .orElseThrow(() -> new SommetInexistantException(idSource));
        Sommet puits = domaineService.getSommetParId(idPuits)
                .orElseThrow(() -> new SommetInexistantException(idPuits));
        return AlgorithmeEdmondsKarp.calculerFlotMaximal(
                domaineService.getDomaineActuel().getGraphe(),
                source,
                puits,
                demandeSkieursHeure,
                demandeEstHypotheseDemo);
    }
}
