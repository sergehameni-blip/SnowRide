package recherche;

import domaineskiable.Arc;
import domaineskiable.Sommet;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class ResultatAnalyse {

    private final Arc arcAnalyse;
    private final Sommet sommetReference;
    private final List<Sommet> sommetsInaccessibles;
    private final List<Sommet> sommetsSansRetour;
    private final List<Sommet> sommetsAccessibles;
    private final List<List<Sommet>> composantesFortementConnexes;
    private final String descriptionImpact;

    public ResultatAnalyse(Arc arcAnalyse, Sommet sommetReference,
                           List<Sommet> sommetsInaccessibles,
                           List<Sommet> sommetsAccessibles,
                           List<List<Sommet>> composantesFortementConnexes,
                           String descriptionImpact) {
        this(arcAnalyse, sommetReference, sommetsInaccessibles, Collections.emptyList(),
                sommetsAccessibles, composantesFortementConnexes, descriptionImpact);
    }

    public ResultatAnalyse(Arc arcAnalyse, Sommet sommetReference,
                           List<Sommet> sommetsInaccessibles,
                           List<Sommet> sommetsSansRetour,
                           List<Sommet> sommetsAccessibles,
                           List<List<Sommet>> composantesFortementConnexes,
                           String descriptionImpact) {
        this.arcAnalyse = arcAnalyse;
        this.sommetReference = sommetReference;
        this.sommetsInaccessibles = sommetsInaccessibles != null ? new ArrayList<>(sommetsInaccessibles) : new ArrayList<>();
        this.sommetsSansRetour = sommetsSansRetour != null ? new ArrayList<>(sommetsSansRetour) : new ArrayList<>();
        this.sommetsAccessibles = sommetsAccessibles != null ? new ArrayList<>(sommetsAccessibles) : new ArrayList<>();
        this.composantesFortementConnexes = composantesFortementConnexes != null ? new ArrayList<>(composantesFortementConnexes) : new ArrayList<>();
        this.descriptionImpact = descriptionImpact != null ? descriptionImpact : "";
    }

    public Arc getArcAnalyse() {
        return arcAnalyse;
    }

    public Sommet getSommetReference() {
        return sommetReference;
    }

    public List<Sommet> getSommetsInaccessibles() {
        return Collections.unmodifiableList(sommetsInaccessibles);
    }

    public List<Sommet> getSommetsSansRetour() {
        return Collections.unmodifiableList(sommetsSansRetour);
    }

    public List<Sommet> getSommetsAccessibles() {
        return Collections.unmodifiableList(sommetsAccessibles);
    }

    public List<List<Sommet>> getComposantesFortementConnexes() {
        return Collections.unmodifiableList(composantesFortementConnexes);
    }

    public String getDescriptionImpact() {
        return descriptionImpact;
    }

    public String afficher() {
        StringBuilder sb = new StringBuilder();
        sb.append("==================================================\n");
        sb.append("       RESULTAT DE L'ANALYSE D'IMPACT\n");
        sb.append("==================================================\n");
        if (arcAnalyse != null) {
            sb.append(String.format("Equipement cible : %s (%s)%n", arcAnalyse.getNom(), arcAnalyse.getId()));
            sb.append(String.format("Liaison : %s -> %s%n",
                    arcAnalyse.getSommetDepart().getNom(), arcAnalyse.getSommetArrivee().getNom()));
        }
        if (sommetReference != null) {
            sb.append(String.format("Point d'acces de reference : %s (%s)%n",
                    sommetReference.getNom(), sommetReference.getId()));
        }
        sb.append("--------------------------------------------------\n");
        sb.append(descriptionImpact).append("\n");
        sb.append("--------------------------------------------------\n");

        if (sommetsInaccessibles.isEmpty()) {
            sb.append("OK Aucun sommet n'est devenu inaccessible. L'impact est nul sur la connectivite globale.\n");
        } else {
            sb.append(String.format("Sommets devenus inaccessibles (%d) :%n", sommetsInaccessibles.size()));
            for (Sommet s : sommetsInaccessibles) {
                sb.append(String.format("   - %s (%s, %d m)%n", s.getNom(), s.getId(), s.getAltitude()));
            }
        }

        if (!sommetsSansRetour.isEmpty()) {
            sb.append(String.format("Sommets sans retour possible (%d) :%n", sommetsSansRetour.size()));
            for (Sommet s : sommetsSansRetour) {
                sb.append(String.format("   - %s (%s, %d m)%n", s.getNom(), s.getId(), s.getAltitude()));
            }
        }

        sb.append(String.format("Sommets toujours accessibles (%d) :%n", sommetsAccessibles.size()));
        for (Sommet s : sommetsAccessibles) {
            sb.append(String.format("   - %s (%s)%n", s.getNom(), s.getId()));
        }

        if (!composantesFortementConnexes.isEmpty()) {
            sb.append("--------------------------------------------------\n");
            sb.append(String.format("Composantes fortement connexes (CFC) : %d%n", composantesFortementConnexes.size()));
            int cfcIndex = 1;
            for (List<Sommet> cfc : composantesFortementConnexes) {
                sb.append(String.format("   CFC %d (%d sommets) : ", cfcIndex++, cfc.size()));
                List<String> noms = cfc.stream().map(Sommet::getId).toList();
                sb.append(String.join(", ", noms)).append("\n");
            }
        }
        sb.append("==================================================");
        return sb.toString();
    }

    @Override
    public String toString() {
        return afficher();
    }
}
