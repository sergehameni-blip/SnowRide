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
        System.out.printf("Sommets     : %d points geographiques%n", domaine.getGraphe().getNombreSommets());
        System.out.printf("Equipements : %d liaisons (pistes & remontees)%n", domaine.getGraphe().getNombreArcs());
        System.out.printf("Services    : %d points d'interet repertories%n", domaine.getPointsInteret().size());
        System.out.println("==================================================");
    }

    public void afficherPistes(List<Piste> pistes) {
        System.out.println();
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-8s | %-10s | %-10s | %-12s | %-12s%n",
                "ID", "Nom de la piste", "Niveau", "Longueur", "Duree est.", "Depart", "Arrivee");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (pistes.isEmpty()) {
            System.out.println("   Aucune piste correspondant aux criteres.");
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
                "ID", "Nom de la remontee", "Type", "Duree", "Gare depart", "Gare arrivee");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (remontees.isEmpty()) {
            System.out.println("   Aucune remontee mecanique disponible.");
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
                "ID", "Infrastructure / Service", "Type", "Sommet associe");
        System.out.println("-----------------------------------------------------------------------------------------");
        if (points.isEmpty()) {
            System.out.println("   Aucun point d'interet enregistre.");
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
            System.out.println("[RESULTAT] Aucun itineraire trouve entre ces deux points avec les criteres choisis.");
            return;
        }
        System.out.println(itineraire.afficher());
    }

    public void afficherParcoursGlisse(ParcoursGlisse parcours) {
        System.out.println();
        if (parcours == null || parcours.estVide()) {
            System.out.println("[RESULTAT] Aucun parcours de glisse satisfaisant l'ensemble des criteres n'a ete trouve.");
            return;
        }
        System.out.println(parcours.afficher());
    }
}
