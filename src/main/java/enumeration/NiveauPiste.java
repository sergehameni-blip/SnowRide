package enumeration;

public enum NiveauPiste {
    VERTE("Verte", 15.0),
    BLEUE("Bleue", 25.0),
    ROUGE("Rouge", 40.0),
    NOIRE("Noire", 60.0);

    private final String libelle;
    private final double vitesseMoyenneKmH;

    NiveauPiste(String libelle, double vitesseMoyenneKmH) {
        this.libelle = libelle;
        this.vitesseMoyenneKmH = vitesseMoyenneKmH;
    }

    public String getLibelle() {
        return libelle;
    }

    public double getVitesseMoyenneKmH() {
        return vitesseMoyenneKmH;
    }

    public int getNiveauHierarchique() {
        return ordinal();
    }

    public boolean estAccessiblePour(NiveauPiste niveauSkieur) {
        if (niveauSkieur == null) return false;
        return this.ordinal() <= niveauSkieur.ordinal();
    }

    @Override
    public String toString() {
        return libelle;
    }
}
