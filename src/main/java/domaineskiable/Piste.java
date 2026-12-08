package domaineskiable;

import enumeration.EtatArc;
import enumeration.NiveauPiste;

public class Piste extends Arc {

    private final NiveauPiste niveau;
    private final int longueur;
    private final double denivele;
    private final double vitesseMoyenne;

    public Piste(String id, String nom, EtatArc etat, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, int longueur) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, longueur, 0.0, etat);
    }

    public Piste(String id, String nom, EtatArc etat, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, double longueur) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, (int) Math.round(longueur), 0.0, etat);
    }

    public Piste(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, int longueur) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, longueur, 0.0, EtatArc.OUVERT);
    }

    public Piste(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, double longueur) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, (int) Math.round(longueur), 0.0, EtatArc.OUVERT);
    }

    public Piste(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, double longueur, EtatArc etat) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, (int) Math.round(longueur), 0.0, etat);
    }

    public Piste(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, int longueur, double denivele, EtatArc etat) {
        super(id, nom, etat, sommetDepart, sommetArrivee);
        if (niveau == null) {
            throw new IllegalArgumentException("Le niveau de la piste ne peut pas être nul.");
        }
        if (longueur <= 0) {
            throw new IllegalArgumentException("La longueur de la piste doit être strictement positive : " + longueur);
        }
        if (denivele < 0) {
            throw new IllegalArgumentException("Le dénivelé ne peut pas être négatif : " + denivele);
        }
        this.niveau = niveau;
        this.longueur = longueur;
        this.denivele = denivele;
        this.vitesseMoyenne = niveau.getVitesseMoyenneKmH();
    }

    public Piste(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                 NiveauPiste niveau, double longueur, double denivele, EtatArc etat) {
        this(id, nom, sommetDepart, sommetArrivee, niveau, (int) Math.round(longueur), denivele, etat);
    }

    @Override
    public double getPoids() {
        if (getEtat() == EtatArc.FERME) {
            return Double.MAX_VALUE;
        }
        return getDureeEstimee();
    }

    @Override
    public double getDureeEstimee() {
        return ((double) longueur / 1000.0) / vitesseMoyenne * 60.0;
    }

    public double getDuree() {
        return getDureeEstimee();
    }

    public boolean isAccessiblePour(NiveauPiste niveauSkieur) {
        if (niveauSkieur == null) return false;
        return niveau.estAccessiblePour(niveauSkieur);
    }

    public NiveauPiste getNiveau() {
        return niveau;
    }

    public int getLongueurInt() {
        return longueur;
    }

    @Override
    public double getLongueur() {
        return longueur;
    }

    @Override
    public int getCapaciteHoraire() {
        return Integer.MAX_VALUE; // Capacité virtuellement illimitée par rapport aux remontées
    }

    public double getDenivele() {
        return denivele;
    }

    public double getVitesseMoyenne() {
        return vitesseMoyenne;
    }

    @Override
    public String toString() {
        return String.format("Piste[%s (%s), %s -> %s, %dm, ~%.1fmin, %s]",
                getId(), niveau.getLibelle(),
                getSommetDepart().getId(), getSommetArrivee().getId(),
                longueur, getDureeEstimee(), getEtat());
    }
}
