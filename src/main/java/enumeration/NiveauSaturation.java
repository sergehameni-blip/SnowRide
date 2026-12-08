package enumeration;

public enum NiveauSaturation {
    FLUIDE("Fluide (< 70%)"),
    MODERE("Modéré (70% - 85%)"),
    SATURATION_IMMINENTE("Saturation imminente (85% - 100%)"),
    SATURE("Saturé (>= 100%)");

    private final String libelle;

    NiveauSaturation(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public static NiveauSaturation depuisTaux(double taux) {
        if (taux < 0.70) return FLUIDE;
        if (taux < 0.85) return MODERE;
        if (taux < 1.00) return SATURATION_IMMINENTE;
        return SATURE;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
