package utilisateur;

import domaineskiable.DomaineSkiable;

public abstract class Utilisateur {

    private String profil;
    private DomaineSkiable domaineSelectionne;

    protected Utilisateur(String profil) {
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil de l'utilisateur ne peut pas être nul ou vide.");
        }
        this.profil = profil;
        this.domaineSelectionne = null;
    }

    public abstract String getTypeProfil();

    public void selectionnerDomaine(DomaineSkiable domaine) {
        if (domaine == null) {
            throw new IllegalArgumentException("Le domaine skiable sélectionné ne peut pas être nul.");
        }
        this.domaineSelectionne = domaine;
    }

    public String consulterInfosDomaine() {
        if (domaineSelectionne == null) {
            return "Aucun domaine skiable sélectionné.";
        }
        return "Domaine : " + domaineSelectionne.getNom()
                + "\nDescription : " + domaineSelectionne.getDescription()
                + "\nSommets : " + domaineSelectionne.getGraphe().getNombreSommets()
                + "\nArcs : " + domaineSelectionne.getGraphe().getNombreArcs()
                + "\nPoints d'intérêt : " + domaineSelectionne.getPointsInteret().size();
    }

    public String getProfil() {
        return profil;
    }

    public void setProfil(String profil) {
        if (profil == null || profil.isBlank()) {
            throw new IllegalArgumentException("Le profil ne peut pas être nul ou vide.");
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
