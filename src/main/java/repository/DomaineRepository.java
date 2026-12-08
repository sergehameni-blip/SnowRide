package repository;

import exception.FichierInvalideException;
import exception.SnowRideException;
import domaineskiable.DomaineSkiable;

import java.util.List;

public interface DomaineRepository {

    List<String> listerDominesDisponibles();

    DomaineSkiable chargerDomaine(String cheminDossier) throws FichierInvalideException;

    void sauvegarderDomaine(DomaineSkiable domaine) throws SnowRideException;
}
