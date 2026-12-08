package service;

import exception.DomaineNonChargeException;
import exception.SnowRideException;
import enumeration.EtatArc;
import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;

public class GestionService {

    private final DomaineService domaineService;

    public GestionService(DomaineService domaineService) {
        if (domaineService == null) {
            throw new IllegalArgumentException("Le DomaineService ne peut pas être nul.");
        }
        this.domaineService = domaineService;
    }

    public String modifierEtatArc(String idArc, EtatArc nouvelEtat) {
        domaineService.getDomaineActuel(); // Vérifie que le domaine est chargé
        Arc arc = domaineService.getArcParId(idArc)
                .orElseThrow(() -> new SnowRideException("Équipement avec l'identifiant '" + idArc + "' introuvable."));

        if (arc.getEtat() == nouvelEtat) {
            return String.format("L'équipement '%s' (%s) est DÉJÀ %s. Aucune modification effectuée.",
                    arc.getNom(), arc.getId(), nouvelEtat.getLibelle().toLowerCase());
        }

        EtatArc ancienEtat = arc.getEtat();
        arc.setEtat(nouvelEtat);
        return String.format("Modification effectuée : '%s' (%s) est passé de %s à %s.",
                arc.getNom(), arc.getId(), ancienEtat.getLibelle(), nouvelEtat.getLibelle());
    }

    public String ouvrirPiste(String idPiste) {
        return modifierEtatArc(idPiste, EtatArc.OUVERT);
    }

    public String fermerPiste(String idPiste) {
        return modifierEtatArc(idPiste, EtatArc.FERME);
    }

    public String ouvrirRemontee(String idRemontee) {
        return modifierEtatArc(idRemontee, EtatArc.OUVERT);
    }

    public String fermerRemontee(String idRemontee) {
        return modifierEtatArc(idRemontee, EtatArc.FERME);
    }

    public void sauvegarderModifications() {
        domaineService.sauvegarderModifications();
    }
}
