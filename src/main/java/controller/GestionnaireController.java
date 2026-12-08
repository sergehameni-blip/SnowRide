package controller;

import exception.SnowRideException;
import enumeration.EtatArc;
import recherche.ResultatAnalyse;
import utilisateur.Gestionnaire;
import service.DomaineService;
import service.GestionService;
import service.RechercheService;
import view.ConsoleView;
import view.GestionnaireView;

public class GestionnaireController {

    private final DomaineService domaineService;
    private final RechercheService rechercheService;
    private final GestionService gestionService;
    private final ConsoleView consoleView;
    private final GestionnaireView gestionnaireView;
    private final Gestionnaire gestionnaire;

    public GestionnaireController(DomaineService domaineService, RechercheService rechercheService,
                                  GestionService gestionService, ConsoleView consoleView,
                                  GestionnaireView gestionnaireView) {
        this.domaineService = domaineService;
        this.rechercheService = rechercheService;
        this.gestionService = gestionService;
        this.consoleView = consoleView;
        this.gestionnaireView = gestionnaireView;
        this.gestionnaire = new Gestionnaire("Administrateur du domaine");
    }

    /**
     * Tente d'authentifier le gestionnaire (jusqu'à MAX_TENTATIVES).
     *
     * @return true si authentifié avec succès, false sinon
     */
    public boolean authentifier() {
        consoleView.afficherTitre("AUTHENTIFICATION GESTIONNAIRE");
        consoleView.afficherMessage("Note de simulation universitaire : identifiants par défaut [admin / admin123]");

        int tentatives = 0;
        while (tentatives < Gestionnaire.MAX_TENTATIVES) {
            String login = consoleView.lireChaine("Identifiant");
            String mdp = consoleView.lireChaine("Mot de passe");

            if (gestionnaire.authentifier(login, mdp)) {
                consoleView.afficherSucces("Authentification réussie. Bienvenue, administrateur.");
                return true;
            } else {
                tentatives++;
                int restants = Gestionnaire.MAX_TENTATIVES - tentatives;
                if (restants > 0) {
                    consoleView.afficherErreur(String.format("Identifiant ou mot de passe incorrect. %d tentative(s) restante(s).", restants));
                } else {
                    consoleView.afficherErreur("Nombre maximal de tentatives dépassé. Accès refusé.");
                }
            }
        }
        return false;
    }

    /**
     * Affiche et gère le menu d'administration.
     */
    public void afficherMenu() {
        String[] options = {
                "Consulter le domaine (état complet)",
                "Modifier l'état d'une piste (ouvrir / fermer)",
                "Modifier l'état d'une remontée (ouvrir / fermer)",
                "Analyser l'impact d'une fermeture (Tarjan / Accessibilité)",
                "Consulter les composantes fortement connexes (Tarjan)",
                "Sauvegarder les modifications dans les fichiers",
                "Déconnexion et retour au menu principal"
        };

        boolean retour = false;
        while (!retour) {
            consoleView.afficherMenu("ESPACE GESTIONNAIRE - " + domaineService.getDomaineActuel().getNom(), options);
            int choix = consoleView.lireEntier("Votre choix", 1, options.length);

            switch (choix) {
                case 1 -> gestionnaireView.afficherEtatCompletDomaine(domaineService.getDomaineActuel());
                case 2 -> modifierPiste();
                case 3 -> modifierRemontee();
                case 4 -> analyserImpactFermeture();
                case 5 -> consulterCFC();
                case 6 -> sauvegarderModifications();
                case 7 -> retour = true;
            }
        }
    }

    private void modifierPiste() {
        consoleView.afficherTitre("MODIFICATION DE L'ÉTAT D'UNE PISTE");
        String idPiste = consoleView.lireChaine("Identifiant de la piste (ex: P1, P2)");
        consoleView.afficherMessage("Nouvel état :");
        consoleView.afficherMessage("1. OUVERT");
        consoleView.afficherMessage("2. FERMÉ");
        int e = consoleView.lireEntier("Choix", 1, 2);
        EtatArc nouvelEtat = (e == 1) ? EtatArc.OUVERT : EtatArc.FERME;

        try {
            String resultat = gestionService.modifierEtatArc(idPiste, nouvelEtat);
            consoleView.afficherSucces(resultat);
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void modifierRemontee() {
        consoleView.afficherTitre("MODIFICATION DE L'ÉTAT D'UNE REMONTÉE MÉCANIQUE");
        String idRemontee = consoleView.lireChaine("Identifiant de la remontée (ex: R1, R2)");
        consoleView.afficherMessage("Nouvel état :");
        consoleView.afficherMessage("1. OUVERT");
        consoleView.afficherMessage("2. FERMÉ");
        int e = consoleView.lireEntier("Choix", 1, 2);
        EtatArc nouvelEtat = (e == 1) ? EtatArc.OUVERT : EtatArc.FERME;

        try {
            String resultat = gestionService.modifierEtatArc(idRemontee, nouvelEtat);
            consoleView.afficherSucces(resultat);
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void analyserImpactFermeture() {
        consoleView.afficherTitre("ANALYSE D'IMPACT D'UNE FERMETURE");
        String idArc = consoleView.lireChaine("Identifiant de l'équipement dont on simule la fermeture (ex: P1, R1)");
        String idSommetRef = consoleView.lireChaine("Identifiant du sommet de référence (point d'accès des usagers, ex: S1)");

        try {
            consoleView.afficherMessage("\nSimulation et analyse de connectivité par l'algorithme de Tarjan...");
            ResultatAnalyse resultat = rechercheService.analyserImpactFermeture(idArc, idSommetRef);
            gestionnaireView.afficherResultatAnalyse(resultat);
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void consulterCFC() {
        consoleView.afficherTitre("CALCUL DES COMPOSANTES FORTEMENT CONNEXES");
        try {
            var cfcs = rechercheService.getComposantesFortementConnexes();
            gestionnaireView.afficherComposantesFortementConnexes(cfcs);
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void sauvegarderModifications() {
        consoleView.afficherTitre("SAUVEGARDE DES MODIFICATIONS");
        try {
            gestionService.sauvegarderModifications();
            consoleView.afficherSucces("Les états actuels des pistes et remontées ont été enregistrés avec succès.");
        } catch (SnowRideException ex) {
            consoleView.afficherErreur("Échec de la sauvegarde : " + ex.getMessage());
        }
    }
}
