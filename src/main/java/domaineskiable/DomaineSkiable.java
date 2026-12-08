package domaineskiable;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class DomaineSkiable {

    private final String id;
    private String nom;
    private String description;
    private String fichierSource;
    private String cheminFichier;
    private final Graphe graphe;
    private final List<PointInteret> pointsInteret;
    private boolean charge;

    public DomaineSkiable(String id, String nom, String description, Graphe graphe) {
        if (id == null || id.isBlank()) {
            throw new IllegalArgumentException("L'identifiant du domaine ne peut pas être nul ou vide.");
        }
        if (nom == null || nom.isBlank()) {
            throw new IllegalArgumentException("Le nom du domaine ne peut pas être nul ou vide.");
        }
        if (description == null) {
            throw new IllegalArgumentException("La description du domaine ne peut pas être nulle.");
        }
        if (graphe == null) {
            throw new IllegalArgumentException("Le graphe du domaine ne peut pas être nul.");
        }
        this.id = id;
        this.nom = nom;
        this.description = description;
        this.graphe = graphe;
        this.pointsInteret = new ArrayList<>();
        this.charge = true;
    }

    public DomaineSkiable(String id, String nom, String description) {
        this(id, nom, description, new Graphe());
    }

    public void charger(String chemin) {
        this.cheminFichier = chemin;
        this.fichierSource = chemin;
    }

    public void sauvegarder() {
        // Opération de sauvegarde déléguée au repository
    }

    public String getId() {
        return id;
    }

    public String getNom() {
        return nom;
    }

    public void setNom(String nom) {
        this.nom = nom;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getFichierSource() {
        return fichierSource != null ? fichierSource : cheminFichier;
    }

    public void setFichierSource(String fichierSource) {
        this.fichierSource = fichierSource;
        this.cheminFichier = fichierSource;
    }

    public String getCheminFichier() {
        return cheminFichier;
    }

    public void setCheminFichier(String cheminFichier) {
        this.cheminFichier = cheminFichier;
    }

    public String getCheminDossier() {
        return cheminFichier;
    }

    public void setCheminDossier(String cheminDossier) {
        this.cheminFichier = cheminDossier;
    }

    public Graphe getGraphe() {
        return graphe;
    }

    public List<PointInteret> getPointsInteret() {
        return Collections.unmodifiableList(pointsInteret);
    }

    public void ajouterPointInteret(PointInteret point) {
        if (point != null) {
            pointsInteret.add(point);
        }
    }

    public boolean isCharge() {
        return charge;
    }

    public void setCharge(boolean charge) {
        this.charge = charge;
    }

    public int getNombreSommets() {
        return graphe.getNombreSommets();
    }

    public int getNombrePistes() {
        return (int) graphe.getArcs().stream().filter(a -> a instanceof Piste).count();
    }

    public int getNombreRemontees() {
        return (int) graphe.getArcs().stream().filter(a -> a instanceof RemonteeMecanique).count();
    }

    @Override
    public String toString() {
        return "DomaineSkiable[id=" + id + ", nom=" + nom + ", sommets="
                + graphe.getNombreSommets() + ", arcs=" + graphe.getNombreArcs() + "]";
    }
}
