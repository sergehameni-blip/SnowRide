package controller;

import exception.SnowRideException;
import service.DomaineService;
import view.ConsoleView;
import view.UsagerView;

import java.util.List;

public class MenuController {

    private final DomaineService domaineService;
    private final ConsoleView consoleView;
    private final UsagerController usagerController;
    private final GestionnaireController gestionnaireController;
    private final UsagerView usagerView;

    public MenuController(DomaineService domaineService, ConsoleView consoleView,
                          UsagerController usagerController, GestionnaireController gestionnaireController,
                          UsagerView usagerView) {
        this.domaineService = domaineService;
        this.consoleView = consoleView;
        this.usagerController = usagerController;
        this.gestionnaireController = gestionnaireController;
        this.usagerView = usagerView;
    }

    /**
     * Démarre la boucle principale du programme.
     */
    public void demarrer() {
        consoleView.afficherMessage("""
                ==================================================
                                    SNOWRIDE
                          GESTION D'UN DOMAINE SKIABLE
                          ECE Paris - ING2 - 2026-2027
                ==================================================""");

        // Chargement automatique du premier domaine disponible au démarrage si possible
        initialiserDomaineParDefaut();

        String[] options = {
                "Sélectionner un domaine skiable",
                "Espace Usager",
                "Espace Gestionnaire",
                "Informations sur le domaine",
                "Quitter"
        };

        boolean quitter = false;
        while (!quitter) {
            String titre = "MENU PRINCIPAL";
            if (domaineService.isDomaineCharge()) {
                titre += " (Domaine actif : " + domaineService.getDomaineActuel().getNom() + ")";
            } else {
                titre += " (Aucun domaine chargé)";
            }
            consoleView.afficherMenu(titre, options);

            int choix = consoleView.lireEntier("Votre choix", 1, options.length);
            switch (choix) {
                case 1 -> selectionnerDomaine();
                case 2 -> accederEspaceUsager();
                case 3 -> accederEspaceGestionnaire();
                case 4 -> afficherInfosDomaine();
                case 5 -> {
                    consoleView.afficherMessage("\nMerci d'avoir utilisé SnowRide. Bon ski et à bientôt !");
                    quitter = true;
                }
            }
        }
    }

    private void initialiserDomaineParDefaut() {
        List<String> domaines = domaineService.getDomainesDisponibles();
        if (!domaines.isEmpty()) {
            try {
                // Tente de charger alpes_demo ou le premier disponible
                String prefere = domaines.contains("alpes_demo") ? "alpes_demo" : domaines.get(0);
                domaineService.chargerDomaine(prefere);
                consoleView.actualiserDomaine(domaineService.getDomaineActuel());
                consoleView.afficherSucces("Domaine initialisé automatiquement : " + domaineService.getDomaineActuel().getNom());
            } catch (Exception e) {
                consoleView.afficherAvertissement("Veuillez sélectionner un domaine manuellement.");
            }
        }
    }

    private void selectionnerDomaine() {
        consoleView.afficherTitre("SÉLECTION D'UN DOMAINE SKIABLE");
        List<String> domaines = domaineService.getDomainesDisponibles();
        if (domaines.isEmpty()) {
            consoleView.afficherErreur("Aucun domaine skiable trouvé dans le répertoire data/domaines/.");
            return;
        }

        consoleView.afficherMessage("Domaines disponibles :");
        for (int i = 0; i < domaines.size(); i++) {
            System.out.printf("%d. %s%n", (i + 1), domaines.get(i));
        }
        System.out.printf("%d. Annuler%n", domaines.size() + 1);

        int choix = consoleView.lireEntier("Sélectionnez un domaine", 1, domaines.size() + 1);
        if (choix <= domaines.size()) {
            String nomDossier = domaines.get(choix - 1);
            try {
                domaineService.chargerDomaine(nomDossier);
                consoleView.actualiserDomaine(domaineService.getDomaineActuel());
                consoleView.afficherSucces("Domaine '" + domaineService.getDomaineActuel().getNom() + "' chargé avec succès.");
            } catch (SnowRideException e) {
                consoleView.afficherErreur("Impossible de charger le domaine : " + e.getMessage());
            }
        }
    }

    private void accederEspaceUsager() {
        if (!verifierDomaineCharge()) return;
        usagerController.afficherMenu();
    }

    private void accederEspaceGestionnaire() {
        if (!verifierDomaineCharge()) return;
        if (gestionnaireController.authentifier()) {
            gestionnaireController.afficherMenu();
        }
    }

    private void afficherInfosDomaine() {
        if (!verifierDomaineCharge()) return;
        usagerView.afficherInfosDomaine(domaineService.getDomaineActuel());
    }

    private boolean verifierDomaineCharge() {
        if (!domaineService.isDomaineCharge()) {
            consoleView.afficherAvertissement("Aucun domaine n'est actuellement chargé. Veuillez d'abord en sélectionner un (Option 1).");
            return false;
        }
        return true;
    }
}
