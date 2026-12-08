package view;

import domaineskiable.DomaineSkiable;
import domaineskiable.Arc;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;
import recherche.ResultatAnalyse;

import java.util.List;

public class GestionnaireView {

    public void afficherEtatCompletDomaine(DomaineSkiable domaine) {
        System.out.println();
        System.out.println("=========================================================================================");
        System.out.printf("  ÉTAT GLOBAL DU DOMAINE SKIABLE : %s (%s)%n", domaine.getNom(), domaine.getId());
        System.out.println("=========================================================================================");

        System.out.println("\n--- PISTES DU DOMAINE ---");
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-20s | %-8s | %-8s | %-10s | %-12s | %-12s%n",
                "ID", "Nom", "Niveau", "État", "Longueur", "Départ", "Arrivée");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Arc arc : domaine.getGraphe().getAllArcs()) {
            if (arc instanceof Piste p) {
                String statut = p.getEtat().getLibelle();
                System.out.printf("%-6s | %-20s | %-8s | %-8s | %6.0f m  | %-12s | %-12s%n",
                        p.getId(), p.getNom(), p.getNiveau(), statut, p.getLongueur(),
                        p.getSommetDepart().getNom(), p.getSommetArrivee().getNom());
            }
        }

        System.out.println("\n--- REMONTÉES MÉCANIQUES DU DOMAINE ---");
        System.out.println("-----------------------------------------------------------------------------------------");
        System.out.printf("%-6s | %-22s | %-14s | %-8s | %-10s | %-12s | %-12s%n",
                "ID", "Nom", "Type", "État", "Durée", "Gare départ", "Gare arrivée");
        System.out.println("-----------------------------------------------------------------------------------------");
        for (Arc arc : domaine.getGraphe().getAllArcs()) {
            if (arc instanceof RemonteeMecanique r) {
                String statut = r.getEtat().getLibelle();
                System.out.printf("%-6s | %-22s | %-14s | %-8s | %6.1f min | %-12s | %-12s%n",
                        r.getId(), r.getNom(), r.getTypeRemontee().getLibelle(), statut, r.getPoids(),
                        r.getSommetDepart().getNom(), r.getSommetArrivee().getNom());
            }
        }
        System.out.println("=========================================================================================");
    }

    public void afficherResultatAnalyse(ResultatAnalyse resultat) {
        if (resultat != null) {
            System.out.println(resultat.afficher());
        }
    }

    public void afficherComposantesFortementConnexes(List<List<Sommet>> cfcs) {
        System.out.println();
        System.out.println("==================================================");
        System.out.println("     COMPOSANTES FORTEMENT CONNEXES (TARJAN)");
        System.out.println("==================================================");
        if (cfcs.isEmpty()) {
            System.out.println("Aucune composante trouvée (graphe vide).");
        } else {
            System.out.printf("Total des composantes détectées : %d%n%n", cfcs.size());
            int num = 1;
            for (List<Sommet> cfc : cfcs) {
                boolean estIsolée = (cfc.size() == 1);
                System.out.printf("CFC #%d (%d sommet%s)%s :%n",
                        num++, cfc.size(), cfc.size() > 1 ? "s" : "",
                        estIsolée ? " [Composante triviale / puits potentiel]" : " [Zone fortement interconnectée]");
                for (Sommet s : cfc) {
                    System.out.printf("   - %s (%s, %d m)%n", s.getNom(), s.getId(), s.getAltitude());
                }
                System.out.println();
            }
        }
        System.out.println("==================================================");
    }
}
