package view;

import domaineskiable.DomaineSkiable;
import domaineskiable.PointInteret;
import enumeration.EtatArc;
import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import recherche.Itineraire;
import recherche.ParcoursGlisse;

import java.util.List;

public class UsagerView {

    public void afficherInfosDomaine(DomaineSkiable domaine) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("          INFORMATIONS SUR LE DOMAINE");
        System.out.println("==================================================");
        System.out.println("Nom         : " + domaine.getNom());
        System.out.println("Identifiant : " + domaine.getId());
        System.out.println("Description : " + domaine.getDescription());
        System.out.printf("Sommets     : %d points géographiques%n", domaine.getGraphe().getNombreSommets());
        System.out.printf("Équipements : %d liaisons (pistes & remontées)%n", domaine.getGraphe().getNombreArcs());
        System.out.printf("Services    : %d points d'intérêt répertoriés%n", domaine.getPointsInteret().size());
        System.out.println("==================================================");
    }

    public void afficherPistes(List<Piste> pistes) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-8s | %-10s | %-10s | %-12s | %-12s%n",
                "ID", "Nom de la piste", "Niveau", "Longueur", "Durée est.", "Départ", "Arrivée");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (pistes.isEmpty()) {
            System.out.println("   Aucune piste correspondant aux critères.");
        } else {
            for (Piste p : pistes) {
                System.out.printf("%-6s | %-20s | %-8s | %6.0f m  | %6.1f min | %-12s | %-12s%n",
                        p.getId(), p.getNom(), p.getNiveau(), p.getLongueur(), p.getPoids(),
                        p.getSommetDepart().getNom(), p.getSommetArrivee().getNom());
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    public void afficherRemontees(List<RemonteeMecanique> remontees) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-22s | %-14s | %-10s | %-12s | %-12s%n",
                "ID", "Nom de la remontée", "Type", "Durée", "Gare départ", "Gare arrivée");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (remontees.isEmpty()) {
            System.out.println("   Aucune remontée mécanique disponible.");
        } else {
            for (RemonteeMecanique r : remontees) {
                System.out.printf("%-6s | %-22s | %-14s | %6.1f min | %-12s | %-12s%n",
                        r.getId(), r.getNom(), r.getTypeRemontee().getLibelle(), r.getPoids(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom());
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    public void afficherPointsInteret(List<PointInteret> points) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-25s | %-25s | %-15s%n",
                "ID", "Infrastructure / Service", "Type", "Sommet associé");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (points.isEmpty()) {
            System.out.println("   Aucun point d'intérêt enregistré.");
        } else {
            for (PointInteret pi : points) {
                System.out.printf("%-6s | %-25s | %-25s | %-15s%n",
                        pi.getId(), pi.getNom(), pi.getTypeInfrastructure().getLibelle(),
                        pi.getSommetAssocie() != null ? pi.getSommetAssocie().getNom() : "N/A");
            }
        }
        System.out.println("-----------------------------------------------------------------------------------------");
    }

    public void afficherItineraire(Itineraire itineraire) {
        System.out.println();
        if (itineraire == null || itineraire.estVide()) {
            System.out.println("[RÉSULTAT] Aucun itinéraire trouvé entre ces deux points avec les critères choisis.");
            return;
        }
        System.out.println(itineraire.afficher());
    }

    public void afficherParcoursGlisse(ParcoursGlisse parcours) {
        System.out.println();
        if (parcours == null || parcours.estVide()) {
            System.out.println("[RÉSULTAT] Aucun parcours de glisse satisfaisant l'ensemble des critères n'a été trouvé.");
            return;
        }
        System.out.println(parcours.afficher());
    }
}
