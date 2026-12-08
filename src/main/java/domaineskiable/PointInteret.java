package domaineskiable;

import enumeration.TypeInfrastructure;

public class PointInteret {

    private final String id;
    private final String nom;
    private final TypeInfrastructure typeInfrastructure;
    private final Sommet sommetAssocie;
    private String description;

    public PointInteret(String id, String nom, TypeInfrastructure typeInfrastructure, Sommet sommetAssocie) {
        this(id, nom, typeInfrastructure, sommetAssocie, "");
    }

    public PointInteret(String id, String nom, TypeInfrastructure typeInfrastructure, Sommet sommetAssocie, String description) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du point d'intérêt ne peut pas être nul ou vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du point d'intérêt ne peut pas être nul ou vide.");
        }
        if (typeInfrastructure == null) {
            throw new IllegalArgumentException("Le type d'infrastructure ne peut pas être nul.");
        }
        if (sommetAssocie == null) {
            throw new IllegalArgumentException("Le sommet associé ne peut pas être nul.");
        }
        this.id = id;
        this.nom = nom;
        this.typeInfrastructure = typeInfrastructure;
        this.sommetAssocie = sommetAssocie;
        this.description = description != null ? description : "";
    }

    public PointInteret(String id, String nom, String idSommet, TypeInfrastructure type) {
        this(id, nom, type, new Sommet(idSommet, idSommet, 0));
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public TypeInfrastructure getTypeInfrastructure() {
        return typeInfrastructure;
    }

    public TypeInfrastructure getType() {
        return typeInfrastructure;
    }

    public Sommet getSommetAssocie() {
        return sommetAssocie;
    }

    public Sommet getSommet() {
        return sommetAssocie;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    @Override
    public String toString() {
        return "PointInteret[id=" + id + ", nom=" + nom
                + ", type=" + typeInfrastructure
                + ", sommet=" + (sommetAssocie != null ? sommetAssocie.getId() : "null") + "]";
    }
}
