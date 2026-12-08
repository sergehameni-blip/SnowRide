# ❄️ SnowRide

```
  ____  _   _  _____  _    _  ____  _____  _____  ____
 / ___|| \ | ||  _  || |  | ||  _ \|_   _||  _  ||  __|
 \___ \|  \| || | | || |/\| || |_) | | |  | | | || |__
  ___) | |\  || |_| |\  /\  /|  _ <  | |  | |_| ||  __|
 |____/|_| \_| \___/  \/  \/ |_| \_\ |_|  |_____||____|
```

> **Gestion d'un domaine skiable par la Théorie des Graphes**

![Java](https://img.shields.io/badge/Java-17-orange?logo=java)
![Maven](https://img.shields.io/badge/Maven-3.8%2B-blue?logo=apachemaven)
![JUnit](https://img.shields.io/badge/JUnit-5-green?logo=junit5)
![ECE Paris](https://img.shields.io/badge/ECE%20Paris-ING2%20Groupe%2013-red)

---

## 📖 Présentation

SnowRide est une application Java de gestion de domaine skiable modélisé sous la forme d'un graphe orienté pondéré. Les sommets représentent les points clés du domaine (stations, refuges, points de départ) et les arêtes modélisent les pistes de ski et les remontées mécaniques. L'application permet à un usager de rechercher des itinéraires optimaux et des parcours de glisse, et à un gestionnaire d'administrer l'état du domaine, d'analyser la connectivité du graphe et de simuler l'impact de la fermeture d'infrastructures.

---

## 👥 Équipe de développement

| Prénom & Nom                        | Rôle         |
|-------------------------------------|--------------|
| Laura AGUILAR                       | Développeuse |
| Shola KOUMAKPAYI                    | Développeuse |
| Jade LOPEZ                          | Développeuse |
| Serge André TCHOUAMENI HAMENI       | Développeur  |

**Établissement :** ECE Paris — ING2 — Groupe 13 — 2026-2027

---

## ✨ Fonctionnalités

### 👤 Usager
- Afficher la liste de tous les sommets (stations, départs, refuges) du domaine
- Afficher la liste de toutes les pistes et remontées mécaniques
- Rechercher l'**itinéraire le plus rapide** entre deux points (algorithme de Dijkstra)
- Rechercher un **parcours de glisse** personnalisé selon des critères multiples (niveau de piste, nombre de pistes, durée maximale — algorithme BFS)
- Consulter les informations détaillées d'un sommet ou d'un arc

### 🛠️ Gestionnaire
- Toutes les fonctionnalités usager
- **Authentification sécurisée** (login : `admin`, mot de passe : `admin123`)
- Changer l'**état** (OUVERT / FERMÉ) d'une piste ou d'une remontée mécanique
- Analyser la **connectivité** du graphe (Composantes Fortement Connexes — algorithme de Tarjan)
- Simuler l'**impact d'une fermeture** : identifier les sommets rendus inaccessibles
- Charger un **domaine skiable** depuis des fichiers CSV
- Sauvegarder les modifications apportées au domaine

---

## 🏗️ Architecture

L'application suit le patron de conception **MVC (Modèle-Vue-Contrôleur)** et est organisée en packages Java distincts :

```
fr.ece.snowride
├── Main.java                      ← Point d'entrée
├── model/
│   ├── enums/                     ← NiveauPiste, TypeRemontee, EtatArc, TypeInfrastructure
│   ├── graphe/                    ← Sommet, Arc (abstraite), Piste, RemonteeMecanique, Graphe
│   ├── domaine/                   ← DomaineSkiable, PointInteret
│   ├── utilisateur/               ← Utilisateur, Gestionnaire, Usager
│   └── recherche/                 ← CriteresRecherche, Itineraire, ParcoursGlisse, ResultatAnalyse
├── algorithms/
│   ├── AlgorithmeDijkstra.java    ← Plus court chemin O((V+E) log V)
│   ├── AlgorithmeBFS.java         ← Parcours de glisse O(V+E)
│   └── AlgorithmeTarjan.java      ← Composantes fortement connexes O(V+E)
├── repository/
│   ├── DomaineRepository.java     ← Interface de persistance
│   └── CsvDomaineRepository.java  ← Chargement/sauvegarde CSV
├── service/
│   ├── DomaineService.java        ← Logique métier usager
│   └── GestionnaireService.java   ← Logique métier gestionnaire
├── controller/
│   ├── UsagerController.java      ← Coordination vue ↔ service (usager)
│   └── GestionnaireController.java← Coordination vue ↔ service (gestionnaire)
├── view/
│   ├── MenuPrincipal.java         ← Menu console principal
│   ├── MenuUsager.java            ← Interface usager
│   └── MenuGestionnaire.java      ← Interface gestionnaire
└── exception/
    ├── DomaineFichierException.java
    ├── SommetInexistantException.java
    └── CheminIntrouvableException.java
```

**Flux de données :** `View → Controller → Service → Repository → Model`

---

## 🛠️ Technologies

| Technologie         | Version  | Usage                              |
|---------------------|----------|------------------------------------|
| Java                | 17 LTS   | Langage principal                  |
| Maven               | 3.8+     | Gestion des dépendances et build   |
| JUnit 5 (Jupiter)   | 5.10.0   | Tests unitaires et d'intégration   |
| Maven Surefire      | 3.1.2    | Exécution des tests via Maven      |
| PlantUML            | —        | Diagrammes UML                     |
| CSV                 | —        | Format de persistance des données  |

---

## 📋 Prérequis

- **Java Development Kit (JDK) 17** ou supérieur  
  Vérifier : `java -version`
- **Apache Maven 3.8** ou supérieur  
  Vérifier : `mvn -version`
- Git (optionnel, pour cloner le dépôt)

---

## 🚀 Installation et compilation

```bash
# 1. Cloner le dépôt
git clone https://github.com/ece-paris-ing2/snowride-groupe13.git

# 2. Se placer dans le répertoire du projet
cd SnowRide

# 3. Compiler et packager (génère target/snowride-1.0.0.jar)
mvn clean package
```

---

## ▶️ Exécution

### Depuis la ligne de commande
```bash
java -jar target/snowride-1.0.0.jar
```

### Depuis un IDE (Eclipse / IntelliJ IDEA)
1. Importer le projet en tant que projet Maven existant
2. Ouvrir `src/main/java/fr/ece/snowride/Main.java`
3. Clic droit → **Run As → Java Application** (Eclipse) ou **Run 'Main'** (IntelliJ)

---

## 🧪 Exécution des tests

```bash
# Lancer tous les tests JUnit 5
mvn clean test

# Lancer les tests et générer un rapport Surefire
mvn clean verify
```

Les rapports de tests sont générés dans `target/surefire-reports/`.

---

## 🗂️ Jeux de données

Trois domaines skiables complets sont fournis dans `data/domaines/` :

| Domaine | Répertoire | Sommets | Pistes | Remontées | Points d'intérêt | Caractéristiques |
|---|---|:---:|:---:|:---:|:---:|---|
| **Alpes Démo** | `data/domaines/alpes_demo/` | 5 | 5 | 4 | 3 | Domaine compact idéal pour la vérification manuelle et la démonstration |
| **Domaine Test** | `data/domaines/domaine_test/` | 6 | 6 | 5 | 2 | Cas limites : cycles isolés ($T_5 \leftrightarrow T_6$), piste fermée par défaut (`TP6`) |
| **Domaine Complexe** | `data/domaines/domaine_complexe/` | 8 | 10 | 8 | 5 | Multi-niveaux, topologies étagées, alternatives multiples pour Dijkstra et BFS |

Chaque répertoire de domaine contient 4 fichiers CSV standard (séparateur `;`) :
- `sommets.csv` — Identifiants, désignations, altitudes et types d'infrastructures
- `pistes.csv` — Départs, arrivées, longueurs, dénivelés, niveaux de difficulté (`VERTE`, `BLEUE`, `ROUGE`, `NOIRE`) et états
- `remontees.csv` — Départs, arrivées, durées en minutes, types d'appareils et états
- `points_interet.csv` — Services, restaurants, postes de secours et panoramas associés aux sommets

---

## 📁 Structure du projet

```
SnowRide/
├── pom.xml
├── README.md
├── .gitignore
├── data/
│   └── domaines/
│       ├── alpes_demo/
│       │   ├── sommets.csv
│       │   ├── pistes.csv
│       │   ├── remontees.csv
│       │   └── points_interet.csv
│       ├── domaine_test/
│       │   └── ...
│       └── domaine_complexe/
│           └── ...
├── docs/
│   ├── livrable3/
│   │   ├── LIVRABLE_3.md
│   │   ├── architecture.md
│   │   ├── choix_algorithmiques.md
│   │   ├── formats_donnees.md
│   │   ├── planning_repartition.md
│   │   └── diagramme_classes_implementation.puml
│   ├── livrable4/
│   │   └── PLAN_DE_TESTS.md
│   └── uml/
│       └── diagramme_classes.puml
└── src/
    ├── main/
    │   └── java/fr/ece/snowride/
    │       ├── Main.java
    │       ├── model/
    │       │   ├── enums/
    │       │   ├── graphe/
    │       │   ├── domaine/
    │       │   ├── utilisateur/
    │       │   └── recherche/
    │       ├── algorithms/
    │       ├── repository/
    │       ├── service/
    │       ├── controller/
    │       ├── view/
    │       └── exception/
    └── test/
        └── java/fr/ece/snowride/
            ├── model/
            ├── algorithms/
            ├── repository/
            └── integration/
```

---

## 🔬 Algorithmes implémentés

| Algorithme  | Problème résolu                                     | Complexité temporelle | Complexité spatiale |
|-------------|-----------------------------------------------------|-----------------------|---------------------|
| **Dijkstra**| Plus court chemin dans un graphe orienté pondéré    | O((V+E) log V)        | O(V+E)              |
| **BFS**     | Parcours de glisse avec critères multiples          | O(V+E) ×états         | O(V×états)          |
| **Tarjan**  | Composantes Fortement Connexes (CFC)                | O(V+E)                | O(V)                |

- **V** = nombre de sommets, **E** = nombre d'arêtes (arcs)
- Référence : Cormen, T.H. et al. (2009). *Introduction to Algorithms* (3rd ed.). MIT Press.

---

## 🔐 Credentials Gestionnaire

| Champ         | Valeur     |
|---------------|------------|
| Login         | `admin`    |
| Mot de passe  | `admin123` |

---

## 📄 Licence

Projet universitaire — ECE Paris ING2 Groupe 13, 2026-2027.  
Tous droits réservés à l'équipe de développement.
