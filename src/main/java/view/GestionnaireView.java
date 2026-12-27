package view;

import domaineskiable.DomaineSkiable;
import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import recherche.ResultatAnalyse;
import recherche.ResultatFluxCapacite;

import java.util.List;

public class GestionnaireView {

    public void afficherEtatCompletDomaine(DomaineSkiable domaine) {
        System.out.println();
        System.out.println("=========================================================================================");
        System.out.printf("  ETAT GLOBAL DU DOMAINE SKIABLE : %s (%s)%n", domaine.getNom(), domaine.getId());
        System.out.println("=========================================================================================");

        System.out.println("\n--- PISTES DU DOMAINE ---");
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-8s | %-8s | %-10s | %-12s | %-12s%n",
                "ID", "Nom", "Niveau", "Etat", "Longueur", "Depart", "Arrivee");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Arc arc : domaine.getGraphe().getAllArcs()) {
            if (arc instanceof Piste p) {
                String statut = p.getEtat().getLibelle();
                System.out.printf("%-6s | %-20s | %-8s | %-8s | %6.0f m  | %-12s | %-12s%n",
                        p.getId(), p.getNom(), p.getNiveau(), statut, p.getLongueur(),
                        p.getSommetDepart().getNom(), p.getSommetArrivee().getNom());
            }
        }

        System.out.println("\n--- REMONTEES MECANIQUES DU DOMAINE ---");
        System.out.println("-------------------------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-22s | %-14s | %-8s | %-10s | %-11s | %-12s | %-12s%n",
                "ID", "Nom", "Type", "Etat", "Duree", "Capacite", "Gare depart", "Gare arrivee");
        System.out.println("-------------------------------------------------------------------------------------------------------");
        for (Arc arc : domaine.getGraphe().getAllArcs()) {
            if (arc instanceof RemonteeMecanique r) {
                String statut = r.getEtat().getLibelle();
                System.out.printf("%-6s | %-22s | %-14s | %-8s | %6.1f min | %6d sk/h | %-12s | %-12s%n",
                        r.getId(), r.getNom(), r.getTypeRemontee().getLibelle(), statut, r.getPoids(),
                        r.getCapaciteSkieursHeure(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom());
            }
        }
        System.out.println("=======================================================================================================");
    }

    public void afficherResultatAnalyse(ResultatAnalyse resultat) {
        if (resultat != null) {
            System.out.println(resultat.afficher());
        }
    }

    public void afficherResultatFluxCapacite(ResultatFluxCapacite resultat) {
        if (resultat == null) {
            System.out.println("[INFO] Aucun resultat d'analyse de capacite disponible.");
            return;
        }
        System.out.println();
        System.out.println(resultat.afficher());
        System.out.println("Note : cette premiere experimentation mesure la capacite maximale theorique.");
        System.out.println("Les scenarios d'investissement (augmentation de capacite, remplacement ou doublement)");
        System.out.println("pourront etre etudies dans une evolution ulterieure.");
    }

    public void afficherComposantesFortementConnexes(List<List<Sommet>> cfcs) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("     COMPOSANTES FORTEMENT CONNEXES (TARJAN)");
        System.out.println("==================================================");
        if (cfcs.isEmpty()) {
            System.out.println("Aucune composante trouvee (graphe vide).");
        } else {
            System.out.printf("Total des composantes detectees : %d%n%n", cfcs.size());
            int num = 1;
            for (List<Sommet> cfc : cfcs) {
                boolean estIsolee = (cfc.size() == 1);
                System.out.printf("CFC #%d (%d sommet%s)%s :%n",
                        num++, cfc.size(), cfc.size() > 1 ? "s" : "",
                        estIsolee ? " [Composante triviale / puits potentiel]" : " [Zone fortement interconnectee]");
                for (Sommet s : cfc) {
                    System.out.printf("   - %s (%s, %d m)%n", s.getNom(), s.getId(), s.getAltitude());
                }
                System.out.println();
            }
        }
        System.out.println("==================================================");
    }
}
