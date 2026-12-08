package enumeration;

public enum TypeInfrastructure {
    STATION("Station de ski"),
    RESTAURANT("Restaurant d'altitude"),
    SANITAIRES("Sanitaires"),
    POSTE_SECOURS("Poste de secours"),
    PARKING("Parking"),
    DEPART_PISTE("Départ de piste"),
    POINT_VUE("Point de vue panoramique"),
    ZONE_DEBUTANT("Espace débutant");

    private final String libelle;

    TypeInfrastructure(String libelle) {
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
