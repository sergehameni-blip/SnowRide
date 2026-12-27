package controller;

import exception.SnowRideException;
import enumeration.NiveauPiste;
import enumeration.TypeRemontee;
import recherche.CriteresRecherche;
import recherche.Itineraire;
import recherche.ParcoursGlisse;
import service.DomaineService;
import service.RechercheService;
import view.ConsoleView;
import view.UsagerView;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

public class UsagerController {

    private final DomaineService domaineService;
    private final RechercheService rechercheService;
    private final ConsoleView consoleView;
    private final UsagerView usagerView;

    public UsagerController(DomaineService domaineService, RechercheService rechercheService,
                            ConsoleView consoleView, UsagerView usagerView) {
        this.domaineService = domaineService;
        this.rechercheService = rechercheService;
        this.consoleView = consoleView;
        this.usagerView = usagerView;
    }

    public void afficherMenu() {
        String[] options = {
                "Consulter les pistes disponibles",
                "Consulter les remontees mecaniques",
                "Rechercher un itineraire",
                "Rechercher un parcours de glisse",
                "Consulter les points d'interet",
                "Retour au menu principal"
        };

        boolean retour = false;
        while (!retour) {
            consoleView.afficherMenu("ESPACE USAGER - " + domaineService.getDomaineActuel().getNom(), options);
            int choix = consoleView.lireEntier("Votre choix", 1, options.length);

            switch (choix) {
                case 1 -> consulterPistes();
                case 2 -> consulterRemontees();
                case 3 -> rechercherItineraire();
                case 4 -> rechercherParcoursGlisse();
                case 5 -> consulterPointsInteret();
                case 6 -> retour = true;
            }
        }
    }

    private void consulterPistes() {
        consoleView.afficherTitre("CONSULTATION DES PISTES OUVERTES");
        consoleView.afficherMessage("Filtrer par niveau ?");
        consoleView.afficherMessage("1. Toutes les pistes ouvertes");
        consoleView.afficherMessage("2. Vertes uniquement");
        consoleView.afficherMessage("3. Jusqu'a Bleue (Vertes + Bleues)");
        consoleView.afficherMessage("4. Jusqu'a Rouge (Vertes + Bleues + Rouges)");
        consoleView.afficherMessage("5. Toutes (jusqu'a Noire)");

        int f = consoleView.lireEntier("Choix du filtre", 1, 5);
        List<domaineskiable.Piste> pistes = switch (f) {
            case 2 -> domaineService.getPistesOuvertes(NiveauPiste.VERTE);
            case 3 -> domaineService.getPistesOuvertes(NiveauPiste.BLEUE);
            case 4 -> domaineService.getPistesOuvertes(NiveauPiste.ROUGE);
            default -> domaineService.getPistesOuvertes();
        };
        usagerView.afficherPistes(pistes);
    }

    private void consulterRemontees() {
        consoleView.afficherTitre("CONSULTATION DES REMONTEES MECANIQUES OUVERTES");
        usagerView.afficherRemontees(domaineService.getRemonteesOuvertes());
    }

    private void consulterPointsInteret() {
        consoleView.afficherTitre("POINTS D'INTERET ET SERVICES DU DOMAINE");
        usagerView.afficherPointsInteret(domaineService.getPointsInteret());
    }

    private void rechercherItineraire() {
        consoleView.afficherTitre("RECHERCHE DU MEILLEUR ITINERAIRE (DIJKSTRA)");
        String depart = consoleView.lireChaine("Identifiant du sommet de depart (ex: S1, S2)");
        String arrivee = consoleView.lireChaine("Identifiant du sommet d'arrivee (ex: S3, S5)");

        CriteresRecherche criteres = saisirCriteresRecherche(false);

        try {
            consoleView.afficherMessage("\nCalcul de l'itineraire optimal en cours...");
            Itineraire itineraire = rechercheService.rechercherItineraire(depart, arrivee, criteres);
            usagerView.afficherItineraire(itineraire);
        } catch (SnowRideException e) {
            consoleView.afficherErreur(e.getMessage());
        }
    }

    private void rechercherParcoursGlisse() {
        consoleView.afficherTitre("RECHERCHE D'UN PARCOURS DE GLISSE (BFS)");
        String depart = consoleView.lireChaine("Identifiant du sommet de depart");

        CriteresRecherche criteres = saisirCriteresRecherche(true);

        try {
            consoleView.afficherMessage("\nGeneration du parcours de glisse...");
            ParcoursGlisse parcours = rechercheService.rechercherParcoursGlisse(depart, criteres);
            usagerView.afficherParcoursGlisse(parcours);
        } catch (SnowRideException e) {
            consoleView.afficherErreur(e.getMessage());
        }
    }

    private CriteresRecherche saisirCriteresRecherche(boolean modeParcours) {
        consoleView.afficherSeparateur();
        consoleView.afficherMessage("Configuration des criteres (valeurs par defaut disponibles) :");

        boolean configurer = consoleView.lireBooleen("Souhaitez-vous personnaliser les criteres ? (sinon valeurs par defaut)");
        if (!configurer) {
            return new CriteresRecherche();
        }

        // Niveau max
        consoleView.afficherMessage("\nNiveau maximal autorise :");
        consoleView.afficherMessage("1. VERTE (Debutant)");
        consoleView.afficherMessage("2. BLEUE (Intermediaire)");
        consoleView.afficherMessage("3. ROUGE (Confirme)");
        consoleView.afficherMessage("4. NOIRE (Expert - toutes)");
        int n = consoleView.lireEntier("Choix niveau", 1, 4);
        NiveauPiste niveauMax = switch (n) {
            case 1 -> NiveauPiste.VERTE;
            case 2 -> NiveauPiste.BLEUE;
            case 3 -> NiveauPiste.ROUGE;
            default -> NiveauPiste.NOIRE;
        };

        // Duree max
        double dureeMax = Double.MAX_VALUE;
        if (consoleView.lireBooleen("Specifier une duree maximale en minutes ?")) {
            dureeMax = consoleView.lireDecimal("Duree maximale (en minutes)", 1.0);
        }

        int nbDescentes = 1;
        boolean avecRetour = false;

        if (modeParcours) {
            nbDescentes = consoleView.lireEntier("Nombre minimum de descentes souhaite", 1, 20);
            avecRetour = consoleView.lireBooleen("Exiger un circuit avec retour au sommet de depart ?");
        }

        return new CriteresRecherche(niveauMax, new ArrayList<>(Arrays.asList(TypeRemontee.values())),
                dureeMax, Integer.MAX_VALUE, nbDescentes, avecRetour);
    }
}
