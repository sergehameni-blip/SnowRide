package enumeration;

public enum EtatArc {
    OUVERT("Ouvert"),
    FERME("Fermé");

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
