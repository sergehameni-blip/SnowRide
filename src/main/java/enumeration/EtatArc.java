package enumeration;

public enum EtatArc {
    OUVERT("Ouvert"),
    FERME("Ferme");

    private final String libelle;

    EtatArc(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    public boolean estOuvert() {
        return this == OUVERT;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
