package domaineskiable;

import enumeration.TypeInfrastructure;

import java.util.Objects;

public class Sommet {

    private final String id;
    private final String nom;
    private final int altitude;
    private TypeInfrastructure type;

    public Sommet(String id, String nom, int altitude) {
        this(id, nom, altitude, TypeInfrastructure.STATION);
    }

    public Sommet(String id, String nom, double altitude) {
        this(id, nom, (int) Math.round(altitude), TypeInfrastructure.STATION);
    }

    public Sommet(String id, String nom, double altitude, TypeInfrastructure type) {
        this(id, nom, (int) Math.round(altitude), type);
    }

    public Sommet(String id, String nom, int altitude, TypeInfrastructure type) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du sommet ne peut pas être nul ou vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du sommet ne peut pas être nul ou vide.");
        }
        this.id = id;
        this.nom = nom;
        this.altitude = altitude;
        this.type = type != null ? type : TypeInfrastructure.STATION;
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public int getAltitude() {
        return altitude;
    }

    public double getAltitudeDouble() {
        return altitude;
    }

    public TypeInfrastructure getType() {
        return type;
    }

    public void setType(TypeInfrastructure type) {
        this.type = type;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Sommet sommet)) return false;
        return Objects.equals(id, sommet.id);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id);
    }

    @Override
    public String toString() {
        return "Sommet[id=" + id + ", nom=" + nom + ", altitude=" + altitude + "m]";
    }
}
