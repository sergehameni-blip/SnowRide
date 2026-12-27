package utilisateur;

import domaineskiable.DomaineSkiable;

public abstract class Utilisateur {

    private String profil;
    private DomaineSkiable domaineSelectionne;

    protected Utilisateur(String profil) {
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil de l'utilisateur ne peut pas etre nul ou vide.");
        }
        this.profil = profil;
        this.domaineSelectionne = null;
    }

    public abstract String getTypeProfil();

    public void selectionnerDomaine(DomaineSkiable domaine) {
        if (domaine == null) {
            throw new IllegalArgumentException("Le domaine skiable selectionne ne peut pas etre nul.");
        }
        this.domaineSelectionne = domaine;
    }

    public String consulterInfosDomaine() {
        if (domaineSelectionne == null) {
            return "Aucun domaine skiable selectionne.";
        }
        return "Domaine : " + domaineSelectionne.getNom()
                + "\nDescription : " + domaineSelectionne.getDescription()
                + "\nSommets : " + domaineSelectionne.getGraphe().getNombreSommets()
                + "\nArcs : " + domaineSelectionne.getGraphe().getNombreArcs()
                + "\nPoints d'interet : " + domaineSelectionne.getPointsInteret().size();
    }

    public String getProfil() {
        return profil;
    }

    public void setProfil(String profil) {
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil ne peut pas etre nul ou vide.");
        }
        this.profil = profil;
    }

    public DomaineSkiable getDomaineSelectionne() {
        return domaineSelectionne;
    }

    public String getId() {
        return profil;
    }

    public String getNom() {
        return profil;
    }

    public String getRole() {
        return getTypeProfil();
    }
}
