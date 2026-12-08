package recherche;

import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import enumeration.NiveauPiste;
import enumeration.TypeRemontee;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class CriteresRecherche {

    private NiveauPiste niveauMax;
    private List<TypeRemontee> typesRemonteeAutorises;
    private double dureeMaxMinutes;
    private int longueurMaxMetres;
    private int nbDescentesMin;
    private boolean avecRetour;
    private boolean minimiserRemontees;
    private enumeration.TypeInfrastructure typeServiceRecherche;

    public CriteresRecherche() {
        this.niveauMax = NiveauPiste.NOIRE;
        this.typesRemonteeAutorises = new ArrayList<>(Arrays.asList(TypeRemontee.values()));
        this.dureeMaxMinutes = Double.MAX_VALUE;
        this.longueurMaxMetres = Integer.MAX_VALUE;
        this.nbDescentesMin = 1;
        this.avecRetour = false;
        this.minimiserRemontees = false;
        this.typeServiceRecherche = null;
    }

    public CriteresRecherche(NiveauPiste niveauMax, List<TypeRemontee> typesRemonteeAutorises,
                              double dureeMaxMinutes, int longueurMaxMetres,
                              int nbDescentesMin, boolean avecRetour) {
        if (niveauMax == null) {
            throw new IllegalArgumentException("Le niveau maximum ne peut pas être nul.");
        }
        if (typesRemonteeAutorises == null) {
            throw new IllegalArgumentException("La liste des types de remontées autorisés ne peut pas être nulle.");
        }
        if (dureeMaxMinutes <= 0) {
            throw new IllegalArgumentException("La durée maximale doit être strictement positive.");
        }
        if (longueurMaxMetres <= 0) {
            throw new IllegalArgumentException("La longueur maximale doit être strictement positive.");
        }
        if (nbDescentesMin < 0) {
            throw new IllegalArgumentException("Le nombre minimum de descentes ne peut pas être négatif.");
        }
        this.niveauMax = niveauMax;
        this.typesRemonteeAutorises = new ArrayList<>(typesRemonteeAutorises);
        this.dureeMaxMinutes = dureeMaxMinutes;
        this.longueurMaxMetres = longueurMaxMetres;
        this.nbDescentesMin = nbDescentesMin;
        this.avecRetour = avecRetour;
    }

    public boolean valider() {
        if (niveauMax == null) return false;
        if (typesRemonteeAutorises == null || typesRemonteeAutorises.isEmpty()) return false;
        if (dureeMaxMinutes <= 0) return false;
        if (longueurMaxMetres <= 0) return false;
        if (nbDescentesMin < 0) return false;
        return true;
    }

    public boolean arcEstAutorise(Arc arc) {
        if (arc == null) {
            throw new IllegalArgumentException("L'arc à vérifier ne peut pas être nul.");
        }
        if (!arc.estEmpruntable()) {
            return false;
        }
        if (arc instanceof Piste piste) {
            if (!piste.getNiveau().estAccessiblePour(niveauMax)) {
                return false;
            }
            if (piste.getLongueur() > longueurMaxMetres) {
                return false;
            }
        } else if (arc instanceof RemonteeMecanique remontee) {
            if (!typesRemonteeAutorises.contains(remontee.getTypeRemontee())) {
                return false;
            }
        }
        return true;
    }

    public boolean accepte(Arc arc) {
        return arcEstAutorise(arc);
    }

    public NiveauPiste getNiveauMax() {
        return niveauMax;
    }

    public void setNiveauMax(NiveauPiste niveauMax) {
        if (niveauMax == null) {
            throw new IllegalArgumentException("Le niveau maximum ne peut pas être nul.");
        }
        this.niveauMax = niveauMax;
    }

    public List<TypeRemontee> getTypesRemonteeAutorises() {
        return new ArrayList<>(typesRemonteeAutorises);
    }

    public void setTypesRemonteeAutorises(List<TypeRemontee> typesRemonteeAutorises) {
        if (typesRemonteeAutorises == null || typesRemonteeAutorises.isEmpty()) {
            throw new IllegalArgumentException("La liste des types de remontées autorisés ne peut pas être nulle ou vide.");
        }
        this.typesRemonteeAutorises = new ArrayList<>(typesRemonteeAutorises);
    }

    public double getDureeMaxMinutes() {
        return dureeMaxMinutes;
    }

    public void setDureeMaxMinutes(double dureeMaxMinutes) {
        if (dureeMaxMinutes <= 0) {
            throw new IllegalArgumentException("La durée maximale doit être strictement positive.");
        }
        this.dureeMaxMinutes = dureeMaxMinutes;
    }

    public int getLongueurMaxMetres() {
        return longueurMaxMetres;
    }

    public void setLongueurMaxMetres(int longueurMaxMetres) {
        if (longueurMaxMetres <= 0) {
            throw new IllegalArgumentException("La longueur maximale doit être strictement positive.");
        }
        this.longueurMaxMetres = longueurMaxMetres;
    }

    public int getNbDescentesMin() {
        return nbDescentesMin;
    }

    public void setNbDescentesMin(int nbDescentesMin) {
        if (nbDescentesMin < 0) {
            throw new IllegalArgumentException("Le nombre minimum de descentes ne peut pas être négatif.");
        }
        this.nbDescentesMin = nbDescentesMin;
    }

    public boolean isAvecRetour() {
        return avecRetour;
    }

    public void setAvecRetour(boolean avecRetour) {
        this.avecRetour = avecRetour;
    }

    public boolean isMinimiserRemontees() {
        return minimiserRemontees;
    }

    public void setMinimiserRemontees(boolean minimiserRemontees) {
        this.minimiserRemontees = minimiserRemontees;
    }

    public enumeration.TypeInfrastructure getTypeServiceRecherche() {
        return typeServiceRecherche;
    }

    public void setTypeServiceRecherche(enumeration.TypeInfrastructure typeServiceRecherche) {
        this.typeServiceRecherche = typeServiceRecherche;
    }

    @Override
    public String toString() {
        return "CriteresRecherche[niveauMax=" + niveauMax
                + ", dureeMax=" + (dureeMaxMinutes == Double.MAX_VALUE ? "illimitée" : dureeMaxMinutes + "min")
                + ", longueurMax=" + (longueurMaxMetres == Integer.MAX_VALUE ? "illimitée" : longueurMaxMetres + "m")
                + ", nbDescentesMin=" + nbDescentesMin
                + ", avecRetour=" + avecRetour + "]";
    }
}
