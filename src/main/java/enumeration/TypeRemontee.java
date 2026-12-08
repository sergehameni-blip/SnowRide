package enumeration;

public enum TypeRemontee {
    TELESIEGE("Télésiège"),
    TELECABINE("Télécabine"),
    TELEPHERIQUE("Téléphérique"),
    TELESKI("Téléski"),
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
