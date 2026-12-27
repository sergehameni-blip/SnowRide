package controller;

import algorithme.AlgorithmeEdmondsKarp;
import domaineskiable.Sommet;
import exception.SnowRideException;
import enumeration.EtatArc;
import recherche.ResultatAnalyse;
import recherche.ResultatFluxCapacite;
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
    
    public boolean authentifier() {
        consoleView.afficherTitre("AUTHENTIFICATION GESTIONNAIRE");
        consoleView.afficherMessage("Note de simulation universitaire : identifiants par defaut [admin / admin123]");

        int tentatives = 0;
        while (tentatives < Gestionnaire.MAX_TENTATIVES) {
            String login = consoleView.lireChaine("Identifiant");
            String mdp = consoleView.lireChaine("Mot de passe");

            if (gestionnaire.authentifier(login, mdp)) {
                consoleView.afficherSucces("Authentification reussie. Bienvenue, administrateur.");
                return true;
            } else {
                tentatives++;
                int restants = Gestionnaire.MAX_TENTATIVES - tentatives;
                if (restants > 0) {
                    consoleView.afficherErreur(String.format("Identifiant ou mot de passe incorrect. %d tentative(s) restante(s).", restants));
                } else {
                    consoleView.afficherErreur("Nombre maximal de tentatives depasse. Acces refuse.");
                }
            }
        }
        return false;
    }

    public void afficherMenu() {
        String[] options = {
                "Consulter le domaine (etat complet)",
                "Modifier l'etat d'une piste (ouvrir / fermer)",
                "Modifier l'etat d'une remontee (ouvrir / fermer)",
                "Analyser l'impact d'une fermeture (Tarjan / Accessibilite)",
                "Consulter les composantes fortement connexes (Tarjan)",
                "Analyser les capacites et goulots d'etranglement (Edmonds-Karp)",
                "Sauvegarder les modifications dans les fichiers",
                "Deconnexion et retour au menu principal"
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
                case 6 -> analyserCapacitesEtGoulots();
                case 7 -> sauvegarderModifications();
                case 8 -> retour = true;
            }
        }
    }

    private void modifierPiste() {
        consoleView.afficherTitre("MODIFICATION DE L'ETAT D'UNE PISTE");
        String idPiste = consoleView.lireChaine("Identifiant de la piste (ex: P1, P2)");
        consoleView.afficherMessage("Nouvel etat :");
        consoleView.afficherMessage("1. OUVERT");
        consoleView.afficherMessage("2. FERME");
        int e = consoleView.lireEntier("Choix", 1, 2);
        EtatArc nouvelEtat = (e == 1) ? EtatArc.OUVERT : EtatArc.FERME;

        try {
            String resultat = gestionService.modifierEtatArc(idPiste, nouvelEtat);
            consoleView.afficherSucces(resultat);
            consoleView.actualiserDomaine(domaineService.getDomaineActuel());
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void modifierRemontee() {
        consoleView.afficherTitre("MODIFICATION DE L'ETAT D'UNE REMONTEE MECANIQUE");
        String idRemontee = consoleView.lireChaine("Identifiant de la remontee (ex: R1, R2)");
        consoleView.afficherMessage("Nouvel etat :");
        consoleView.afficherMessage("1. OUVERT");
        consoleView.afficherMessage("2. FERME");
        int e = consoleView.lireEntier("Choix", 1, 2);
        EtatArc nouvelEtat = (e == 1) ? EtatArc.OUVERT : EtatArc.FERME;

        try {
            String resultat = gestionService.modifierEtatArc(idRemontee, nouvelEtat);
            consoleView.afficherSucces(resultat);
            consoleView.actualiserDomaine(domaineService.getDomaineActuel());
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void analyserImpactFermeture() {
        consoleView.afficherTitre("ANALYSE D'IMPACT D'UNE FERMETURE");
        String idArc = consoleView.lireChaine("Identifiant de l'equipement dont on simule la fermeture (ex: P1, R1)");
        String idSommetRef = consoleView.lireChaine("Identifiant du sommet de reference (point d'acces des usagers, ex: S1)");

        try {
            consoleView.afficherMessage("\nSimulation et analyse de connectivite par l'algorithme de Tarjan...");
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

    private void analyserCapacitesEtGoulots() {
        consoleView.afficherTitre("ANALYSE DES CAPACITES ET GOULOTS (EDMONDS-KARP)");
        consoleView.afficherMessage("Sommets disponibles :");
        for (Sommet s : domaineService.getDomaineActuel().getGraphe().getAllSommets()) {
            consoleView.afficherMessage(String.format("  - %s : %s (%d m)", s.getId(), s.getNom(), s.getAltitude()));
        }
        consoleView.afficherSeparateur();

        String idSource = consoleView.lireChaine("Identifiant du sommet source (ex: S1)");
        String idPuits = consoleView.lireChaine("Identifiant du sommet destination (ex: S3)");

        consoleView.afficherMessage("Optionnel : saisir une demande horaire (skieurs/h) pour calculer le taux de charge.");
        consoleView.afficherMessage(String.format("Appuyez sur Entree pour utiliser l'hypothese de demonstration (%d skieurs/h),",
                AlgorithmeEdmondsKarp.DEMANDE_DEMO_PAR_DEFAUT));
        consoleView.afficherMessage("ou saisissez '0' pour evaluer uniquement le debit maximal theorique.");

        Integer demande = null;
        boolean estHypotheseDemo = false;
        while (true) {
            String saisie = consoleView.lireChaineOptionnelle("Demande horaire (skieurs/h)");
            if (saisie.isEmpty()) {
                demande = AlgorithmeEdmondsKarp.DEMANDE_DEMO_PAR_DEFAUT;
                estHypotheseDemo = true;
                break;
            }
            try {
                int val = Integer.parseInt(saisie);
                if (val == 0) {
                    demande = null;
                    estHypotheseDemo = false;
                    break;
                }
                if (val > 0) {
                    demande = val;
                    estHypotheseDemo = false;
                    break;
                }
                consoleView.afficherErreur("La demande doit etre un entier positif (ou 0 pour ignorer).");
            } catch (NumberFormatException e) {
                consoleView.afficherErreur("Saisie invalide, veuillez entrer un entier (ex: 1200) ou appuyer sur Entree.");
            }
        }

        try {
            consoleView.afficherMessage("\nCalcul du flot maximal et de la coupe minimale en cours...");
            ResultatFluxCapacite resultat = rechercheService.analyserCapaciteEtGoulots(
                    idSource, idPuits, demande, estHypotheseDemo);
            gestionnaireView.afficherResultatFluxCapacite(resultat);
        } catch (SnowRideException ex) {
            consoleView.afficherErreur(ex.getMessage());
        }
    }

    private void sauvegarderModifications() {
        consoleView.afficherTitre("SAUVEGARDE DES MODIFICATIONS");
        try {
            gestionService.sauvegarderModifications();
            consoleView.afficherSucces("Les etats actuels des pistes et remontees ont ete enregistres avec succes.");
        } catch (SnowRideException ex) {
            consoleView.afficherErreur("Echec de la sauvegarde : " + ex.getMessage());
        }
    }
}
