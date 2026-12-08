package view;

import java.util.Scanner;

public class ConsoleView {

    private final Scanner scanner;
    private final SnowRideGUI gui;

    public ConsoleView() {
        this(null);
    }

    public ConsoleView(SnowRideGUI gui) {
        this.gui = gui;
        this.scanner = new Scanner(System.in);
    }

    private String lireLigne() {
        if (gui != null) {
            return gui.lireLigne();
        }
        return scanner.nextLine();
    }

    public void afficherTitre(String titre) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("  " + titre.toUpperCase());
        System.out.println("==================================================");
    }

    public void afficherMenu(String titre, String[] options) {
        afficherTitre(titre);
        for (int i = 0; i < options.length; i++) {
            System.out.printf("%d. %s%n", (i + 1), options[i]);
        }
        System.out.println("==================================================");
    }

    public void afficherMessage(String message) {
        System.out.println(message);
    }

    public void afficherSucces(String message) {
        System.out.println("[OK] " + message);
    }

    public void afficherAvertissement(String message) {
        System.out.println("[ATTENTION] " + message);
    }

    public void afficherErreur(String message) {
        System.out.println("[ERREUR] " + message);
    }

    public void afficherSeparateur() {
        System.out.println("--------------------------------------------------");
    }

    public int lireEntier(String prompt, int min, int max) {
        while (true) {
            System.out.printf("%s (%d-%d) : ", prompt, min, max);
            String input = lireLigne().trim();
            try {
                int valeur = Integer.parseInt(input);
                if (valeur >= min && valeur <= max) {
                    return valeur;
                }
                System.out.printf("Veuillez saisir un nombre entre %d et %d.%n", min, max);
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide, veuillez entrer un nombre entier.");
            }
        }
    }

    public String lireChaine(String prompt) {
        while (true) {
            System.out.print(prompt + " : ");
            String input = lireLigne().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Ce champ ne peut pas être vide.");
        }
    }

    public String lireChaineOptionnelle(String prompt) {
        System.out.print(prompt + " : ");
        return lireLigne().trim();
    }

    public double lireDecimal(String prompt, double min) {
        while (true) {
            System.out.print(prompt + " : ");
            String input = lireLigne().trim();
            try {
                double valeur = Double.parseDouble(input);
                if (valeur >= min) {
                    return valeur;
                }
                System.out.printf("La valeur doit être supérieure ou égale à %.1f.%n", min);
            } catch (NumberFormatException e) {
                System.out.println("Saisie invalide, veuillez entrer un nombre décimal.");
            }
        }
    }

    public boolean lireBooleen(String prompt) {
        while (true) {
            System.out.print(prompt + " (O/N) : ");
            String input = lireLigne().trim().toUpperCase();
            if (input.equals("O") || input.equals("OUI")) {
                return true;
            }
            if (input.equals("N") || input.equals("NON")) {
                return false;
            }
            System.out.println("Veuillez répondre par 'O' (Oui) ou 'N' (Non).");
        }
    }

    public void actualiserDomaine(domaineskiable.DomaineSkiable domaine) {
        if (gui != null && domaine != null) {
            gui.actualiserGraphe(domaine);
            gui.mettreAJourStatut("🏔️ Domaine actif : " + domaine.getNom() + " (" + domaine.getNombreSommets() + " sommets, "
                    + domaine.getNombrePistes() + " pistes, " + domaine.getNombreRemontees() + " remontées)");
        }
    }

    public void fermer() {
        // Optionnel : ne ferme pas System.in s'il est réutilisé
    }
}
