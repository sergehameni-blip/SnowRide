package service;

import exception.DomaineNonChargeException;
import exception.FichierInvalideException;
import exception.SnowRideException;
import domaineskiable.DomaineSkiable;
import domaineskiable.PointInteret;
import enumeration.EtatArc;
import enumeration.NiveauPiste;
import enumeration.TypeRemontee;
import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import repository.DomaineRepository;

import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

public class DomaineService {

    private final DomaineRepository repository;

    private DomaineSkiable domaineActuel;

    public DomaineService(DomaineRepository repository) {
        this.repository = repository;
        this.domaineActuel = null;
    }

    public List<String> getDominesDisponibles() {
        return repository.listerDominesDisponibles();
    }

    public List<String> getDomainesDisponibles() {
        return getDominesDisponibles();
    }

    public void chargerDomaine(String chemin) throws FichierInvalideException {
        this.domaineActuel = repository.chargerDomaine(chemin);
    }

    public DomaineSkiable getDomaineActuel() {
        if (domaineActuel == null) {
            throw new DomaineNonChargeException();
        }
        return domaineActuel;
    }

    public boolean isDomainCharge() {
        return domaineActuel != null;
    }

    public boolean isDomaineCharge() {
        return isDomainCharge();
    }

    public void sauvegarderModifications() throws SnowRideException {
        repository.sauvegarderDomaine(getDomaineActuel());
    }

    public List<Piste> getPistesOuvertes() {
        return getDomaineActuel().getGraphe().getArcs().stream()
                .filter(a -> a instanceof Piste && a.getEtat() == EtatArc.OUVERT)
                .map(a -> (Piste) a)
                .collect(Collectors.toList());
    }

    public List<Piste> getPistesOuvertes(NiveauPiste niveau) {
        return getDomaineActuel().getGraphe().getArcs().stream()
                .filter(a -> a instanceof Piste p && p.getEtat() == EtatArc.OUVERT && p.getNiveau() == niveau)
                .map(a -> (Piste) a)
                .collect(Collectors.toList());
    }

    public List<RemonteeMecanique> getRemonteesOuvertes() {
        return getDomaineActuel().getGraphe().getArcs().stream()
                .filter(a -> a instanceof RemonteeMecanique && a.getEtat() == EtatArc.OUVERT)
                .map(a -> (RemonteeMecanique) a)
                .collect(Collectors.toList());
    }

    public List<RemonteeMecanique> getRemonteesOuvertes(TypeRemontee type) {
        return getDomaineActuel().getGraphe().getArcs().stream()
                .filter(a -> a instanceof RemonteeMecanique r && r.getEtat() == EtatArc.OUVERT && r.getType() == type)
                .map(a -> (RemonteeMecanique) a)
                .collect(Collectors.toList());
    }

    public List<PointInteret> getPointsInteret() {
        return getDomaineActuel().getPointsInteret();
    }

    public Optional<Arc> getArcParId(String id) {
        return getDomaineActuel().getGraphe().getArcs().stream()
                .filter(a -> a.getId().equals(id))
                .findFirst();
    }

    public Optional<Sommet> getSommetParId(String id) {
        return Optional.ofNullable(getDomaineActuel().getGraphe().getSommetParId(id));
    }

    public Optional<Sommet> getSommetParNom(String nom) {
        return getDomaineActuel().getGraphe().getSommets().stream()
                .filter(s -> s.getNom().equalsIgnoreCase(nom))
                .findFirst();
    }
}
