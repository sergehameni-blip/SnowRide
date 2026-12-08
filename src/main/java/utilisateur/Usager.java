package utilisateur;

import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import enumeration.EtatArc;
import enumeration.NiveauPiste;

import java.util.Collections;
import java.util.List;
import java.util.stream.Collectors;

public class Usager extends Utilisateur {

    private NiveauPiste niveauSkieur;

    public Usager(String profil, NiveauPiste niveauSkieur) {
        super(profil);
        if (niveauSkieur == null) {
            throw new IllegalArgumentException("Le niveau du skieur ne peut pas être nul.");
        }
        this.niveauSkieur = niveauSkieur;
    }

    @Override
    public String getTypeProfil() {
        return "USAGER";
    }

    public NiveauPiste getNiveauSkieur() {
        return niveauSkieur;
    }

    public NiveauPiste getNiveau() {
        return niveauSkieur;
    }

    public void setNiveauSkieur(NiveauPiste niveauSkieur) {
        if (niveauSkieur == null) {
            throw new IllegalArgumentException("Le niveau du skieur ne peut pas être nul.");
        }
        this.niveauSkieur = niveauSkieur;
    }

    public List<Piste> consulterPistesDisponibles() {
        if (getDomaineSelectionne() == null) {
            return Collections.emptyList();
        }
        return getDomaineSelectionne().getGraphe().getArcs().stream()
                .filter(a -> a instanceof Piste)
                .map(a -> (Piste) a)
                .filter(p -> p.getEtat() == EtatArc.OUVERT && p.getNiveau().estAccessiblePour(niveauSkieur))
                .collect(Collectors.toList());
    }

    public List<RemonteeMecanique> consulterRemonteesDisponibles() {
        if (getDomaineSelectionne() == null) {
            return Collections.emptyList();
        }
        return getDomaineSelectionne().getGraphe().getArcs().stream()
                .filter(a -> a instanceof RemonteeMecanique)
                .map(a -> (RemonteeMecanique) a)
                .filter(r -> r.getEtat() == EtatArc.OUVERT)
                .collect(Collectors.toList());
    }
}
