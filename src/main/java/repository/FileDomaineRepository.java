package repository;

import exception.FichierInvalideException;
import exception.SnowRideException;
import domaineskiable.DomaineSkiable;
import domaineskiable.PointInteret;
import enumeration.EtatArc;
import enumeration.NiveauPiste;
import enumeration.TypeInfrastructure;
import enumeration.TypeRemontee;
import domaineskiable.Arc;
import domaineskiable.Graphe;
import domaineskiable.Piste;
import domaineskiable.RemonteeMecanique;
import domaineskiable.Sommet;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class FileDomaineRepository implements DomaineRepository {

    private static final String SEPARATEUR = ";";
    private static final String ENTETE_REMONTEES_LEGACY = "id;nom;depart;arrivee;type;duree;etat";
    private static final String ENTETE_REMONTEES_AVEC_CAPACITE = "id;nom;depart;arrivee;type;duree;etat;capacite";

    private final Path racineData;

    public FileDomaineRepository() {
        this.racineData = Path.of(System.getProperty("user.dir")).resolve("data/domaines");
    }

    public FileDomaineRepository(Path racineData) {
        this.racineData = racineData;
    }

    @Override
    public List<String> listerDominesDisponibles() {
        List<String> domaines = new ArrayList<>();
        if (!Files.isDirectory(racineData)) {
            return domaines;
        }
        try (DirectoryStream<Path> stream = Files.newDirectoryStream(racineData)) {
            for (Path entry : stream) {
                if (Files.isDirectory(entry)) {
                    domaines.add(entry.getFileName().toString());
                }
            }
        } catch (IOException e) {
            // Si le repertoire est inaccessible, on retourne une liste vide
        }
        domaines.sort(String::compareTo);
        return domaines;
    }

    @Override
    public DomaineSkiable chargerDomaine(String cheminDossier) throws FichierInvalideException {
        Path dossier = racineData.resolve(cheminDossier);
        if (!Files.isDirectory(dossier)) {
            throw new FichierInvalideException("Le dossier du domaine n'existe pas : " + dossier.toAbsolutePath());
        }

        // Lecture domaine
        String[] infoDomaine = lireInfoDomaine(dossier);
        String idDomaine = infoDomaine[0];
        String nomDomaine = infoDomaine[1];
        String descDomaine = infoDomaine[2];

        // Lecture sommets
        List<Sommet> sommets = lireSommets(dossier);
        Set<String> idsSommets = new HashSet<>();
        for (Sommet s : sommets) {
            idsSommets.add(s.getId());
        }

        // Graphe
        Graphe graphe = new Graphe();
        for (Sommet s : sommets) {
            graphe.ajouterSommet(s);
        }

        // Lecture pistes
        List<Piste> pistes = lirePistes(dossier, idsSommets, graphe);

        // Lecture remontees
        List<RemonteeMecanique> remontees = lireRemontees(dossier, idsSommets, graphe);

        // Lecture points d'interet
        List<PointInteret> pointsInteret = lirePointsInteret(dossier, idsSommets);

        // Construction du domaine
        DomaineSkiable domaine = new DomaineSkiable(idDomaine, nomDomaine, descDomaine, graphe);
        for (PointInteret pi : pointsInteret) {
            domaine.ajouterPointInteret(pi);
        }
        domaine.setCheminDossier(dossier.toString());

        return domaine;
    }

    private String[] lireInfoDomaine(Path dossier) throws FichierInvalideException {
        Path fichier = dossier.resolve("domaine.txt");
        verifierExistenceFichier(fichier, "domaine.txt");
        int numLigne = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier.toFile(), StandardCharsets.UTF_8))) {
            // En-tete
            String entete = reader.readLine();
            numLigne = 1;
            if (entete == null || !entete.trim().equalsIgnoreCase("id;nom;description")) {
                throw new FichierInvalideException("domaine.txt", numLigne,
                        "En-tete invalide, attendu : 'id;nom;description', obtenu : '" + entete + "'");
            }
            String ligne = reader.readLine();
            numLigne = 2;
            if (ligne == null || ligne.isBlank()) {
                throw new FichierInvalideException("domaine.txt", numLigne, "Le fichier ne contient pas de donnees.");
            }
            String[] parts = ligne.split(SEPARATEUR, -1);
            if (parts.length < 3) {
                throw new FichierInvalideException("domaine.txt", numLigne,
                        "Format invalide, 3 champs attendus (id;nom;description).");
            }
            return new String[]{parts[0].trim(), parts[1].trim(), parts[2].trim()};
        } catch (IOException e) {
            throw new FichierInvalideException("Erreur de lecture du fichier domaine.txt : " + e.getMessage(), e);
        }
    }

    private List<Sommet> lireSommets(Path dossier) throws FichierInvalideException {
        Path fichier = dossier.resolve("sommets.txt");
        verifierExistenceFichier(fichier, "sommets.txt");
        List<Sommet> sommets = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int numLigne = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier.toFile(), StandardCharsets.UTF_8))) {
            String entete = reader.readLine();
            numLigne = 1;
            if (entete == null || !entete.trim().equalsIgnoreCase("id;nom;altitude")) {
                throw new FichierInvalideException("sommets.txt", numLigne,
                        "En-tete invalide, attendu : 'id;nom;altitude'.");
            }
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                numLigne++;
                if (ligne.isBlank()) continue;
                String[] parts = ligne.split(SEPARATEUR, -1);
                if (parts.length < 3) {
                    throw new FichierInvalideException("sommets.txt", numLigne,
                            "Format invalide, 3 champs attendus (id;nom;altitude).");
                }
                String id = parts[0].trim();
                String nom = parts[1].trim();
                String altStr = parts[2].trim();
                if (id.isEmpty()) throw new FichierInvalideException("sommets.txt", numLigne, "L'ID du sommet est vide.");
                if (nom.isEmpty()) throw new FichierInvalideException("sommets.txt", numLigne, "Le nom du sommet est vide.");
                if (!ids.add(id)) {
                    throw new FichierInvalideException("sommets.txt", numLigne,
                            "ID duplique '" + id + "'.");
                }
                int altitude;
                try {
                    altitude = Integer.parseInt(altStr);
                } catch (NumberFormatException e) {
                    throw new FichierInvalideException("sommets.txt", numLigne,
                            "Altitude invalide '" + altStr + "', un entier est attendu.", e);
                }
                sommets.add(new Sommet(id, nom, altitude));
            }
        } catch (IOException e) {
            throw new FichierInvalideException("Erreur de lecture de sommets.txt : " + e.getMessage(), e);
        }
        if (sommets.isEmpty()) {
            throw new FichierInvalideException("sommets.txt", 2, "Le fichier ne contient aucun sommet.");
        }
        return sommets;
    }

    private List<Piste> lirePistes(Path dossier, Set<String> idsSommets, Graphe graphe) throws FichierInvalideException {
        Path fichier = dossier.resolve("pistes.txt");
        verifierExistenceFichier(fichier, "pistes.txt");
        List<Piste> pistes = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int numLigne = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier.toFile(), StandardCharsets.UTF_8))) {
            String entete = reader.readLine();
            numLigne = 1;
            if (entete == null || !entete.trim().equalsIgnoreCase("id;nom;depart;arrivee;niveau;longueur;etat")) {
                throw new FichierInvalideException("pistes.txt", numLigne,
                        "En-tete invalide, attendu : 'id;nom;depart;arrivee;niveau;longueur;etat'.");
            }
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                numLigne++;
                if (ligne.isBlank()) continue;
                String[] parts = ligne.split(SEPARATEUR, -1);
                if (parts.length < 7) {
                    throw new FichierInvalideException("pistes.txt", numLigne,
                            "Format invalide, 7 champs attendus.");
                }
                String id = parts[0].trim();
                String nom = parts[1].trim();
                String idDepart = parts[2].trim();
                String idArrivee = parts[3].trim();
                String niveauStr = parts[4].trim();
                String longueurStr = parts[5].trim();
                String etatStr = parts[6].trim();

                if (id.isEmpty()) throw new FichierInvalideException("pistes.txt", numLigne, "L'ID de la piste est vide.");
                if (!ids.add(id)) throw new FichierInvalideException("pistes.txt", numLigne, "ID duplique '" + id + "'.");
                if (!idsSommets.contains(idDepart)) throw new FichierInvalideException("pistes.txt", numLigne, "Sommet de depart '" + idDepart + "' inexistant.");
                if (!idsSommets.contains(idArrivee)) throw new FichierInvalideException("pistes.txt", numLigne, "Sommet d'arrivee '" + idArrivee + "' inexistant.");

                NiveauPiste niveau;
                try {
                    niveau = NiveauPiste.valueOf(niveauStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierInvalideException("pistes.txt", numLigne, "Niveau de piste invalide '" + niveauStr + "'. Valeurs acceptees : VERTE, BLEUE, ROUGE, NOIRE.", e);
                }

                double longueur;
                try {
                    longueur = Double.parseDouble(longueurStr);
                } catch (NumberFormatException e) {
                    throw new FichierInvalideException("pistes.txt", numLigne, "Longueur invalide '" + longueurStr + "'.", e);
                }
                if (longueur <= 0) {
                    throw new FichierInvalideException("pistes.txt", numLigne, "La longueur doit etre strictement positive (obtenu : " + longueur + ").");
                }

                EtatArc etat;
                try {
                    etat = EtatArc.valueOf(etatStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierInvalideException("pistes.txt", numLigne, "Etat invalide '" + etatStr + "'. Valeurs acceptees : OUVERT, FERME.", e);
                }

                Sommet depart = graphe.getSommetParId(idDepart);
                Sommet arrivee = graphe.getSommetParId(idArrivee);
                Piste piste = new Piste(id, nom, depart, arrivee, niveau, longueur, etat);
                graphe.ajouterArc(piste);
                pistes.add(piste);
            }
        } catch (IOException e) {
            throw new FichierInvalideException("Erreur de lecture de pistes.txt : " + e.getMessage(), e);
        }
        return pistes;
    }

    private List<RemonteeMecanique> lireRemontees(Path dossier, Set<String> idsSommets, Graphe graphe) throws FichierInvalideException {
        Path fichier = dossier.resolve("remontees.txt");
        verifierExistenceFichier(fichier, "remontees.txt");
        List<RemonteeMecanique> remontees = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int numLigne = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier.toFile(), StandardCharsets.UTF_8))) {
            String entete = reader.readLine();
            numLigne = 1;
            if (entete == null) {
                throw new FichierInvalideException("remontees.txt", numLigne,
                        "En-tete invalide, attendu : '" + ENTETE_REMONTEES_AVEC_CAPACITE + "'.");
            }
            String enteteTrim = entete.trim();
            boolean avecColonneCapacite;
            if (enteteTrim.equalsIgnoreCase(ENTETE_REMONTEES_AVEC_CAPACITE)) {
                avecColonneCapacite = true;
            } else if (enteteTrim.equalsIgnoreCase(ENTETE_REMONTEES_LEGACY)) {
                avecColonneCapacite = false;
            } else {
                throw new FichierInvalideException("remontees.txt", numLigne,
                        "En-tete invalide, attendu : '" + ENTETE_REMONTEES_AVEC_CAPACITE
                                + "' (ou ancien format '" + ENTETE_REMONTEES_LEGACY + "').");
            }
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                numLigne++;
                if (ligne.isBlank()) continue;
                String[] parts = ligne.split(SEPARATEUR, -1);
                int champsAttendus = avecColonneCapacite ? 8 : 7;
                if (parts.length < champsAttendus) {
                    throw new FichierInvalideException("remontees.txt", numLigne,
                            "Format invalide, " + champsAttendus + " champs attendus"
                                    + (avecColonneCapacite ? " (colonne capacite requise)." : "."));
                }
                String id = parts[0].trim();
                String nom = parts[1].trim();
                String idDepart = parts[2].trim();
                String idArrivee = parts[3].trim();
                String typeStr = parts[4].trim();
                String dureeStr = parts[5].trim();
                String etatStr = parts[6].trim();

                if (id.isEmpty()) throw new FichierInvalideException("remontees.txt", numLigne, "L'ID de la remontee est vide.");
                if (!ids.add(id)) throw new FichierInvalideException("remontees.txt", numLigne, "ID duplique '" + id + "'.");
                if (!idsSommets.contains(idDepart)) throw new FichierInvalideException("remontees.txt", numLigne, "Sommet de depart '" + idDepart + "' inexistant.");
                if (!idsSommets.contains(idArrivee)) throw new FichierInvalideException("remontees.txt", numLigne, "Sommet d'arrivee '" + idArrivee + "' inexistant.");

                TypeRemontee type;
                try {
                    type = TypeRemontee.valueOf(typeStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierInvalideException("remontees.txt", numLigne, "Type de remontee invalide '" + typeStr + "'. Valeurs acceptees : TELESIEGE, TELECABINE, TELEPHERIQUE, TELESKI, TAPIS.", e);
                }

                double duree;
                try {
                    duree = Double.parseDouble(dureeStr);
                } catch (NumberFormatException e) {
                    throw new FichierInvalideException("remontees.txt", numLigne, "Duree invalide '" + dureeStr + "', un nombre est attendu.", e);
                }
                if (!Double.isFinite(duree) || duree <= 0) {
                    throw new FichierInvalideException("remontees.txt", numLigne, "La duree doit etre strictement positive (obtenu : " + duree + ").");
                }

                EtatArc etat;
                try {
                    etat = EtatArc.valueOf(etatStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierInvalideException("remontees.txt", numLigne, "Etat invalide '" + etatStr + "'. Valeurs acceptees : OUVERT, FERME.", e);
                }

                int capacite = RemonteeMecanique.CAPACITE_PAR_DEFAUT;
                if (avecColonneCapacite) {
                    capacite = lireCapaciteRemontee(parts[7].trim(), numLigne);
                } else if (parts.length >= 8 && !parts[7].trim().isEmpty()) {
                    capacite = lireCapaciteRemontee(parts[7].trim(), numLigne);
                }

                Sommet depart = graphe.getSommetParId(idDepart);
                Sommet arrivee = graphe.getSommetParId(idArrivee);
                RemonteeMecanique remontee = new RemonteeMecanique(id, nom, depart, arrivee, type, duree, etat, capacite);
                graphe.ajouterArc(remontee);
                remontees.add(remontee);
            }
        } catch (IOException e) {
            throw new FichierInvalideException("Erreur de lecture de remontees.txt : " + e.getMessage(), e);
        }
        return remontees;
    }

    private List<PointInteret> lirePointsInteret(Path dossier, Set<String> idsSommets) throws FichierInvalideException {
        Path fichier = dossier.resolve("points_interet.txt");
        verifierExistenceFichier(fichier, "points_interet.txt");
        List<PointInteret> points = new ArrayList<>();
        Set<String> ids = new HashSet<>();
        int numLigne = 0;
        try (BufferedReader reader = new BufferedReader(new FileReader(fichier.toFile(), StandardCharsets.UTF_8))) {
            String entete = reader.readLine();
            numLigne = 1;
            if (entete == null || !entete.trim().equalsIgnoreCase("id;nom;sommet;type")) {
                throw new FichierInvalideException("points_interet.txt", numLigne,
                        "En-tete invalide, attendu : 'id;nom;sommet;type'.");
            }
            String ligne;
            while ((ligne = reader.readLine()) != null) {
                numLigne++;
                if (ligne.isBlank()) continue;
                String[] parts = ligne.split(SEPARATEUR, -1);
                if (parts.length < 4) {
                    throw new FichierInvalideException("points_interet.txt", numLigne, "Format invalide, 4 champs attendus.");
                }
                String id = parts[0].trim();
                String nom = parts[1].trim();
                String idSommet = parts[2].trim();
                String typeStr = parts[3].trim();

                if (id.isEmpty()) throw new FichierInvalideException("points_interet.txt", numLigne, "L'ID du point d'interet est vide.");
                if (!ids.add(id)) throw new FichierInvalideException("points_interet.txt", numLigne, "ID duplique '" + id + "'.");
                if (!idsSommets.contains(idSommet)) throw new FichierInvalideException("points_interet.txt", numLigne, "Sommet '" + idSommet + "' inexistant.");

                TypeInfrastructure type;
                try {
                    type = TypeInfrastructure.valueOf(typeStr.toUpperCase());
                } catch (IllegalArgumentException e) {
                    throw new FichierInvalideException("points_interet.txt", numLigne, "Type d'infrastructure invalide '" + typeStr + "'.", e);
                }

                points.add(new PointInteret(id, nom, idSommet, type));
            }
        } catch (IOException e) {
            throw new FichierInvalideException("Erreur de lecture de points_interet.txt : " + e.getMessage(), e);
        }
        return points;
    }

    private int lireCapaciteRemontee(String capaciteStr, int numLigne) throws FichierInvalideException {
        if (capaciteStr.isEmpty()) {
            throw new FichierInvalideException("remontees.txt", numLigne,
                    "Capacite manquante, un entier strictement positif (skieurs/h) est attendu.");
        }
        int capacite;
        try {
            capacite = Integer.parseInt(capaciteStr);
        } catch (NumberFormatException e) {
            throw new FichierInvalideException("remontees.txt", numLigne,
                    "Capacite invalide '" + capaciteStr + "', un entier strictement positif (skieurs/h) est attendu.", e);
        }
        if (capacite <= 0) {
            throw new FichierInvalideException("remontees.txt", numLigne,
                    "La capacite doit etre strictement positive (obtenu : " + capacite + ").");
        }
        return capacite;
    }

    @Override
    public void sauvegarderDomaine(DomaineSkiable domaine) throws SnowRideException {
        if (domaine == null || domaine.getCheminDossier() == null || domaine.getCheminDossier().isBlank()) {
            throw new SnowRideException("Impossible de sauvegarder : aucun dossier associe au domaine.");
        }
        Path dossier = Path.of(domaine.getCheminDossier());
        sauvegarderPistes(dossier, domaine);
        sauvegarderRemontees(dossier, domaine);
    }

    private void sauvegarderPistes(Path dossier, DomaineSkiable domaine) throws SnowRideException {
        Path cible = dossier.resolve("pistes.txt");
        Path temp = dossier.resolve("pistes.txt.tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp.toFile(), StandardCharsets.UTF_8))) {
            writer.write("id;nom;depart;arrivee;niveau;longueur;etat");
            writer.newLine();
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (arc instanceof Piste piste) {
                    writer.write(String.join(SEPARATEUR,
                            piste.getId(),
                            piste.getNom(),
                            piste.getDepart().getId(),
                            piste.getArrivee().getId(),
                            piste.getNiveau().name(),
                            String.valueOf(piste.getLongueur()),
                            piste.getEtat().name()));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new SnowRideException("Erreur lors de la sauvegarde de pistes.txt : " + e.getMessage(), e);
        }
        try {
            Files.move(temp, cible, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.move(temp, cible, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new SnowRideException("Erreur lors du renommage du fichier temporaire pistes.txt : " + ex.getMessage(), ex);
            }
        }
    }

    private void sauvegarderRemontees(Path dossier, DomaineSkiable domaine) throws SnowRideException {
        Path cible = dossier.resolve("remontees.txt");
        Path temp = dossier.resolve("remontees.txt.tmp");
        try (BufferedWriter writer = new BufferedWriter(new FileWriter(temp.toFile(), StandardCharsets.UTF_8))) {
            writer.write(ENTETE_REMONTEES_AVEC_CAPACITE);
            writer.newLine();
            for (Arc arc : domaine.getGraphe().getArcs()) {
                if (arc instanceof RemonteeMecanique remontee) {
                    writer.write(String.join(SEPARATEUR,
                            remontee.getId(),
                            remontee.getNom(),
                            remontee.getDepart().getId(),
                            remontee.getArrivee().getId(),
                            remontee.getType().name(),
                            String.valueOf(remontee.getDuree()),
                            remontee.getEtat().name(),
                            String.valueOf(remontee.getCapaciteSkieursHeure())));
                    writer.newLine();
                }
            }
        } catch (IOException e) {
            throw new SnowRideException("Erreur lors de la sauvegarde de remontees.txt : " + e.getMessage(), e);
        }
        try {
            Files.move(temp, cible, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
        } catch (IOException e) {
            try {
                Files.move(temp, cible, StandardCopyOption.REPLACE_EXISTING);
            } catch (IOException ex) {
                throw new SnowRideException("Erreur lors du renommage du fichier temporaire remontees.txt : " + ex.getMessage(), ex);
            }
        }
    }

    private void verifierExistenceFichier(Path fichier, String nomFichier) throws FichierInvalideException {
        if (!Files.exists(fichier)) {
            throw new FichierInvalideException("Le fichier '" + nomFichier + "' est absent : " + fichier.toAbsolutePath());
        }
        if (!Files.isReadable(fichier)) {
            throw new FichierInvalideException("Le fichier '" + nomFichier + "' n'est pas lisible : " + fichier.toAbsolutePath());
        }
    }
}
