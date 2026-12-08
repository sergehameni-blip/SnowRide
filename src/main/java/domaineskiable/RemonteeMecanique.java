package domaineskiable;

import enumeration.EtatArc;
import enumeration.NiveauSaturation;
import enumeration.TypeRemontee;

public class RemonteeMecanique extends Arc {

    private final TypeRemontee typeRemontee;
    private final double dureeEstimee;
    private double tempsAttenteEstime;
    private int capaciteSkieursHeure;
    private int debitEstimeSkieursHeure;

    public RemonteeMecanique(String id, String nom, EtatArc etat, Sommet sommetDepart, Sommet sommetArrivee,
                              TypeRemontee typeRemontee, double dureeEstimee) {
        this(id, nom, sommetDepart, sommetArrivee, typeRemontee, dureeEstimee, etat, 1200);
    }

    public RemonteeMecanique(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                              TypeRemontee typeRemontee, double dureeEstimee) {
        this(id, nom, sommetDepart, sommetArrivee, typeRemontee, dureeEstimee, EtatArc.OUVERT, 1200);
    }

    public RemonteeMecanique(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                              TypeRemontee typeRemontee, double dureeEstimee, EtatArc etat) {
        this(id, nom, sommetDepart, sommetArrivee, typeRemontee, dureeEstimee, etat, 1200);
    }

    public RemonteeMecanique(String id, String nom, Sommet sommetDepart, Sommet sommetArrivee,
                              TypeRemontee typeRemontee, double dureeEstimee, EtatArc etat, int capaciteSkieursHeure) {
        super(id, nom, etat, sommetDepart, sommetArrivee);
        if (typeRemontee == null) {
            throw new IllegalArgumentException("Le type de remontée ne peut pas être nul.");
        }
        if (dureeEstimee <= 0) {
            throw new IllegalArgumentException("La durée de la remontée doit être strictement positive : " + dureeEstimee);
        }
        this.typeRemontee = typeRemontee;
        this.dureeEstimee = dureeEstimee;
        this.tempsAttenteEstime = 0.0;
        this.capaciteSkieursHeure = capaciteSkieursHeure > 0 ? capaciteSkieursHeure : 1200;
        this.debitEstimeSkieursHeure = 0;
    }

    public int getCapaciteSkieursHeure() {
        return capaciteSkieursHeure;
    }

    public void setCapaciteSkieursHeure(int capaciteSkieursHeure) {
        if (capaciteSkieursHeure > 0) {
            this.capaciteSkieursHeure = capaciteSkieursHeure;
        }
    }

    @Override
    public int getCapaciteHoraire() {
        return capaciteSkieursHeure;
    }

    public int getDebitEstime() {
        return debitEstimeSkieursHeure;
    }

    public void setDebitEstime(int debitEstime) {
        this.debitEstimeSkieursHeure = Math.max(0, debitEstime);
    }

    public double getTauxCharge() {
        if (capaciteSkieursHeure <= 0) return 0.0;
        return (double) debitEstimeSkieursHeure / capaciteSkieursHeure;
    }

    public NiveauSaturation evaluerSaturation() {
        return NiveauSaturation.depuisTaux(getTauxCharge());
    }

    public double getTempsAttenteEstime() {
        return tempsAttenteEstime;
    }

    public void setTempsAttenteEstime(double tempsAttenteEstime) {
        this.tempsAttenteEstime = Math.max(0.0, tempsAttenteEstime);
    }

    @Override
    public double getPoids() {
        if (getEtat() == EtatArc.FERME) {
            return Double.MAX_VALUE;
        }
        return dureeEstimee;
    }

    @Override
    public double getDureeEstimee() {
        return dureeEstimee;
    }

    public double getDuree() {
        return dureeEstimee;
    }

    public TypeRemontee getTypeRemontee() {
        return typeRemontee;
    }

    public TypeRemontee getType() {
        return typeRemontee;
    }

    @Override
    public double getLongueur() {
        return dureeEstimee * 200.0;
    }

    @Override
    public String toString() {
        return String.format("RemonteeMecanique[%s (%s), %s -> %s, %.1fmin, %s]",
                getId(), typeRemontee.getLibelle(),
                getSommetDepart().getId(), getSommetArrivee().getId(),
                dureeEstimee, getEtat());
    }
}
