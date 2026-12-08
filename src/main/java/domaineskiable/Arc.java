package domaineskiable;

import enumeration.EtatArc;

import java.util.Objects;

public abstract class Arc {

    private final String id;
    private final String nom;
    private EtatArc etat;
    private final Sommet sommetDepart;
    private final Sommet sommetArrivee;

    protected Arc(String id, String nom, EtatArc etat, Sommet sommetDepart, Sommet sommetArrivee) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant de l'arc ne peut pas être nul ou vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom de l'arc ne peut pas être nul ou vide.");
        }
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'arc ne peut pas être nul.");
        }
        if (sommetDepart == null) {
            throw new IllegalArgumentException("Le sommet de départ ne peut pas être nul.");
        }
        if (sommetArrivee == null) {
            throw new IllegalArgumentException("Le sommet d'arrivée ne peut pas être nul.");
        }
        if (sommetDepart.equals(sommetArrivee)) {
            throw new IllegalArgumentException(
                    "Le sommet de départ et d'arrivée ne peuvent pas être identiques : " + sommetDepart.getId());
        }
        this.id = id;
        this.nom = nom;
        this.etat = etat;
        this.sommetDepart = sommetDepart;
        this.sommetArrivee = sommetArrivee;
    }

    public abstract double getPoids();

    public abstract double getDureeEstimee();

    public abstract double getLongueur();

    public abstract int getCapaciteHoraire();

    public boolean estEmpruntable() {
        return etat == EtatArc.OUVERT && getPoids() < Double.MAX_VALUE;
    }

    public boolean isEmpruntable() {
        return estEmpruntable();
    }

    public boolean estOuvert() {
        return etat == EtatArc.OUVERT;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public EtatArc getEtat() {
        return etat;
    }

    public void setEtat(EtatArc etat) {
        if (etat == null) {
            throw new IllegalArgumentException("L'état de l'arc ne peut pas être nul.");
        }
        this.etat = etat;
    }

    public Sommet getSommetDepart() {
        return sommetDepart;
    }

    public Sommet getDepart() {
        return sommetDepart;
    }

    public Sommet getSommetArrivee() {
        return sommetArrivee;
    }

    public Sommet getArrivee() {
        return sommetArrivee;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Arc arc)) return false;
        return Objects.equals(id, arc.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return getClass().getSimpleName() + "[id=" + id + ", nom=" + nom
                + ", " + sommetDepart.getId() + " -> " + sommetArrivee.getId()
                + ", etat=" + etat + ", poids=" + getPoids() + "]";
    }
}
