# Vitesse

Application Android de gestion de candidats à destination des équipes RH de **Vitesse**, entreprise du secteur automobile.

Permet de créer, consulter, modifier, supprimer et mettre en favori des candidats, avec conversion automatique des prétentions salariales en livres sterling.

## Fonctionnalités

- Liste des candidats avec recherche par nom/prénom et filtre Tous / Favoris
- Ajout et modification d'un candidat : photo, coordonnées, date de naissance, prétentions salariales, notes
- Fiche détail : calcul de l'âge, rappel d'anniversaire, actions rapides (appel, SMS, e-mail), conversion EUR → GBP en temps réel
- Mise en favori et suppression d'un candidat
- Écran "À propos" (implémenté en XML/View, le reste de l'application étant en Jetpack Compose)
- Application disponible en français et en anglais

## Captures d'écran

| Écran d'accueil | Ajout d'un candidat | Détail d'un candidat |
|---|---|---|
| ![Écran d'accueil](screenshots/home.png) | ![Ajout d'un candidat](screenshots/add_edit.png) | ![Détail d'un candidat](screenshots/detail.png) |

## Stack technique

| Couche | Technologie |
|---|---|
| Langage | Kotlin |
| UI | Jetpack Compose (Material 3) + une vue en XML |
| Architecture | MVVM |
| Base de données locale | Room |
| Appels réseau | Retrofit + Moshi |
| Injection de dépendances | Hilt |
| Navigation | Navigation Compose |
| Asynchrone | Coroutines + Flow |
| Chargement d'images | Coil |
| Tests | JUnit + MockK |

**API externe :** [open.er-api.com](https://open.er-api.com) pour le taux de change EUR → GBP.

## Architecture

```
com.openclassrooms.vitesse/
├── data/
│   ├── local/          # Room : Entity, DAO, Database
│   ├── remote/          # Retrofit : service et DTO de conversion de devise
│   └── repository/      # Source unique de vérité, fait le lien local/remote
├── di/                   # Modules Hilt
├── domain/model/         # Modèle métier (Candidate)
├── ui/
│   ├── theme/            # Couleurs, thème Material 3, typographie
│   ├── home/             # Liste des candidats
│   ├── detail/           # Fiche détail d'un candidat
│   ├── addEdit/          # Ajout / modification d'un candidat
│   └── navigation/       # Navigation Compose
├── AboutActivity.kt      # Écran "À propos" (XML)
├── MainActivity.kt
└── VitesseApplication.kt
```

## Prérequis

- Android Studio (dernière version stable)
- JDK 17
- SDK Android : minSdk 24, compileSdk/targetSdk 35

## Installation

```bash
git clone https://github.com/Cklla/Vitesse-Android
```

Ouvrir le projet dans Android Studio, laisser Gradle synchroniser les dépendances, puis lancer l'application sur un émulateur ou un appareil physique (`Run ▶`).

## Tests

```bash
./gradlew test
```

18 tests unitaires couvrant les ViewModels et le Repository.

## Stratégie Git

- `main` : branche de production
- `develop` : branche d'intégration
- `feature/*` : une branche par fonctionnalité, mergée dans `develop`

## Version

1.0
