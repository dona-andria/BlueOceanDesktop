# 🌊 BlueOcean — Système Numérique de Gestion Intelligente de la Pêche Artisanale

> **Projet Transversal L2 SIO — ESMIA Innovation**
> Thème : *Imaginer le Numérique Malagasy de 2035*

[![Java](https://img.shields.io/badge/Java-17-blue)](https://openjdk.org/)
[![Tomcat](https://img.shields.io/badge/Apache_Tomcat-9.0-orange)](https://tomcat.apache.org/)
[![MySQL](https://img.shields.io/badge/MySQL-8.0-blue)](https://mysql.com/)
[![JavaFX](https://img.shields.io/badge/JavaFX-21-green)](https://openjfx.io/)

---

## 📋 Description

BlueOcean est une plateforme numérique bimodale (web + desktop) destinée à moderniser la gestion de la pêche artisanale à Madagascar en 2035. Elle intègre :

- **Suivi GPS** en temps réel des bateaux de pêche
- **Alertes météorologiques** via API OpenWeatherMap
- **Optimisation des routes maritimes** — Algorithme de Dijkstra
- **Planning de pêche optimal** — Programmation Dynamique (sac à dos 0/1)
- **Cache GPS haute performance** — Table de hachage O(1)
- **Gestion des captures** et signalements de problèmes en mer

---

## 👤 Auteur

| Champ | Valeur |
|---|---|
| Etudiant | ANDRIANJAKA Pierre Donavan |
| Niveau | Licence 2 Informatique — Parcours SIO |
| Etablissement | Université d'Antananarivo — ESMIA Innovation |
| Encadrant | Monsieur RAZAFINDRAIBE Fabrice |
| Année | 2025/2026 |

---

## 🗂️ Structure du dépôt

```
BlueOcean/
├── docs/
│   ├── cahier_des_charges.odt
│   ├── dossier_architecture.odt
│   └── dossier_algorithmique.odt
├── src/
│   ├── BlueOcean/              ← Application Web (Java EE + Tomcat)
│   │   ├── src/
│   │   │   ├── model/
│   │   │   ├── dao/
│   │   │   ├── service/
│   │   │   ├── servlet/
│   │   │   └── algorithme/
│   │   │       ├── graphe/     ← Dijkstra + GrapheMaritime
│   │   │       ├── optimisation/ ← DP Knapsack
│   │   │       └── structures/ ← MinHeap + TableHachageGPS
│   │   └── WebContent/
│   │       ├── css/
│   │       ├── *.jsp
│   │       └── WEB-INF/web.xml
│   └── BlueOceanDesktop/       ← Application Desktop (JavaFX)
│       ├── src/
│       │   ├── app/
│       │   ├── controller/
│       │   ├── model/          ← (identique au projet web)
│       │   ├── dao/            ← (identique au projet web)
│       │   └── service/        ← (identique au projet web)
│       └── resources/
│           ├── fxml/
│           └── css/
├── data/
│   ├── blueocean.sql           ← Script SQL complet
│   ├── captures_synthetiques.csv
│   ├── positions_gps.csv
│   └── zones_peche.json
├── tests/
│   ├── TestMinHeap.java
│   ├── TestDijkstra.java
│   ├── TestKnapsack.java
│   └── TestTableHachage.java
└── README.md
```

---

## ⚙️ Prérequis

| Outil | Version | Téléchargement |
|---|---|---|
| Java JDK | 17 LTS | https://openjdk.org/projects/jdk/17/ |
| Apache Tomcat | 9.0.x | https://tomcat.apache.org/download-90.cgi |
| MySQL Server | 8.0.x | https://dev.mysql.com/downloads/ |
| JavaFX SDK | 21 LTS | https://gluonhq.com/products/javafx/ |
| Eclipse IDE | 2024.09 | https://www.eclipse.org/downloads/ |
| phpMyAdmin | Optionnel | https://www.phpmyadmin.net/ |

---

## 🚀 Installation et lancement

### Étape 1 — Base de données

```bash
# Ouvrir phpMyAdmin ou MySQL Workbench
# Importer le script SQL :
mysql -u root -p < data/blueocean.sql

# OU via phpMyAdmin :
# Base de données → Importer → data/blueocean.sql
```

Créer le compte administrateur :
```sql
USE blueocean;
INSERT INTO Utilisateur (username, password, role)
VALUES ('admin', 'admin123', 'admin');
```

### Étape 2 — Application Web (Tomcat)

```bash
# 1. Importer BlueOcean dans Eclipse
#    File → Import → Existing Projects into Workspace

# 2. Vérifier la connexion BDD dans :
#    src/dao/DBConnection.java
#    Modifier URL, USER, PASSWORD selon votre configuration

# 3. Déployer sur Tomcat :
#    Clic droit projet → Run As → Run on Server → Tomcat v9.0

# 4. Accéder à l'application :
http://localhost:8080/BlueOcean/login
```

### Étape 3 — Application Desktop (JavaFX)

```bash
# 1. Importer BlueOceanDesktop dans Eclipse

# 2. Configurer JavaFX dans Run Configurations :
#    VM Arguments :
--module-path "/chemin/vers/javafx-sdk-21/lib" --add-modules javafx.controls,javafx.fxml

# 3. Lancer :
#    Clic droit sur Launcher.java → Run As → Java Application

# OU via Maven :
cd BlueOceanDesktop
mvn javafx:run
```

---

## 🔑 Comptes de test

| Rôle | Username | Mot de passe |
|---|---|---|
| Administrateur | admin | admin123 |
| Pêcheur (test) | pecheur1 | pecheur123 |

---

## 🎯 Parcours utilisateurs pour la démo

### Parcours 1 — Pêcheur (application web)
```
1. http://localhost:8080/BlueOcean/login
2. Se connecter avec pecheur1 / pecheur123
3. Dashboard → GPS : activer géolocalisation ou cliquer sur carte
4. Envoyer position → confirmation enregistrement
5. Dashboard → Météo : consulter conditions actuelles
6. Dashboard → Captures : ajouter une capture (Thon, 12.5 kg)
7. Dashboard → Signalement : signaler un problème météo
```

### Parcours 2 — Administrateur (application web)
```
1. Se connecter avec admin / admin123
2. Dashboard Admin : voir statistiques (utilisateurs, bateaux, captures)
3. GPS Global : voir positions de tous les bateaux sur la carte
4. Gestion utilisateurs : liste et suppression
5. Signalements : consulter tous les signalements reçus
```

### Parcours 3 — Desktop JavaFX
```
1. Lancer Launcher.java
2. Se connecter (mêmes identifiants)
3. Dashboard → Captures : ajouter et visualiser
4. Dashboard → Météo : données temps réel
5. Admin : gérer utilisateurs depuis l'interface desktop
```

---

## 🧮 Algorithmes implémentés

### Famille 1 : Graphes — Dijkstra
```
Package  : algorithme.graphe
Classes  : Dijkstra.java, GrapheMaritime.java,
           NoeudMaritime.java, AreteMaritime.java
Problème : Route maritime optimale et sûre
Complexité: O((V+E) log V)
Baseline : BFS exhaustif O(V+E)
```

### Famille 2 : Optimisation — Programmation Dynamique
```
Package  : algorithme.optimisation
Classes  : OptimiseurPlanningPeche.java, ZonePeche.java
Problème : Sac à dos 0/1 — maximiser captures sous budget carburant
Complexité: O(n × B) pseudo-polynomial
Baseline : Algorithme glouton O(n log n)
```

### Structures de données
```
MinHeap.java          → Tas binaire min — O(log n) insert/extract
TableHachageGPS.java  → Table de hachage avec chaînage — O(1) amorti
GrapheMaritime.java   → Liste d'adjacence HashMap — O(V+E) mémoire
```

---

## 🧪 Lancer les tests unitaires

```bash
# Dans Eclipse :
# Clic droit sur le dossier tests/ → Run As → JUnit Test

# Ou individuellement :
# Clic droit TestMinHeap.java → Run As → JUnit Test
# Clic droit TestDijkstra.java → Run As → JUnit Test
# Clic droit TestKnapsack.java → Run As → JUnit Test
# Clic droit TestTableHachage.java → Run As → JUnit Test
```

Résultats attendus : **10 tests — tous VERTS**

---

## 🌐 Configuration API Météo

Pour activer la météo en temps réel :

1. Créer un compte gratuit sur https://openweathermap.org/
2. Copier votre clé API
3. Modifier dans `src/service/MeteoService.java` :
```java
private static final String API_KEY = "VOTRE_CLE_API_ICI";
```
4. Modifier dans `src/servlet/MeteoServlet.java` :
```java
private static final String API_KEY = "VOTRE_CLE_API_ICI";
```

---

## 📊 Données synthétiques

Le dossier `data/` contient :

| Fichier | Description | Lignes |
|---|---|---|
| `blueocean.sql` | Script SQL complet avec tables et données de test | — |
| `captures_synthetiques.csv` | 100 captures simulées sur 6 mois | 100 |
| `positions_gps.csv` | 200 positions GPS de bateaux | 200 |
| `zones_peche.json` | 5 zones de pêche avec coordonnées et données | 5 |

---

## 🏗️ Architecture

```
┌─────────────────────┐     ┌─────────────────────┐
│  Application Web    │     │  Application Desktop │
│  Servlets + JSP     │     │  JavaFX + Controllers│
└────────┬────────────┘     └──────────┬───────────┘
         │                             │
         └──────────┬──────────────────┘
              ┌─────▼──────────────────────┐
              │  Couches partagées         │
              │  model/ dao/ service/      │
              │  algorithme/               │
              └─────────────┬──────────────┘
                            │ JDBC
                    ┌───────▼────────┐
                    │  MySQL 8.0     │
                    │  blueocean     │
                    └────────────────┘
```

---

## 📁 Livrables

| Livrable | Fichier | Statut |
|---|---|---|
| Prototype web exécutable | BlueOcean/ (Eclipse) | ✅ |
| Prototype desktop exécutable | BlueOceanDesktop/ (Eclipse) | ✅ |
| Code source versionné | Git repository | ✅ |
| Cahier des charges | docs/cahier_des_charges.odt | ✅ |
| Dossier d'architecture | docs/dossier_architecture.odt | ✅ |
| Dossier algorithmique | docs/dossier_algorithmique.odt | ✅ |
| Jeu de données | data/ | ✅ |
| Tests unitaires (10) | tests/ | ✅ |
| README | README.md | ✅ |

---

## ⚠️ Contraintes 2035 déclarées

| Contrainte | Solution implémentée |
|---|---|
| Connectivité intermittente | Cache GPS (TableHachageGPS) O(1) — fonctionne offline |
| Sécurité/Confidentialité | PreparedStatement + sessions HTTP + pénalité danger Dijkstra |
| Données bruitées/incomplètes | Validation géographique Madagascar dans GPSService |
| Temps réel / latence | Mise à jour dynamique poids graphe sans reconstruction |

---

*BlueOcean — ESMIA Innovation — Université d'Antananarivo — 2025/2026*
