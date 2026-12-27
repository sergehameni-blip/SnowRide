package enumeration;

public enum TypeRemontee {
    TELESIEGE("Telesiege"),
    TELECABINE("Telecabine"),
    TELEPHERIQUE("Telepherique"),
    TELESKI("Teleski"),
    TAPIS("Tapis roulant");

    private final String libelle;

    TypeRemontee(String libelle) {
        this.libelle = libelle;
    }

    public String getLibelle() {
        return libelle;
    }

    @Override
    public String toString() {
        return libelle;
    }
}
