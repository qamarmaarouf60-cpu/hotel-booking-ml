# Smart-Booking : application Android (Partie 1 : frontend)

**Smart-Booking** est une application mobile de gestion et de prédiction des réservations hôtelières. Elle aide le réceptionniste ou le gestionnaire d'un hôtel à repérer les réservations qui risquent d'être annulées, et à agir avant : rappel du client, confirmation, liste d'attente.

Projet EMSI 4IIR, 2026-2027 · Module Développement Mobile · **Groupe 9** : CHEIKH Mahmoud, MAAROUF Qamar, MOUNTASSIR Ikram.

## Télécharger l'application

**[apk/SmartBooking-v1.0.apk](apk/SmartBooking-v1.0.apk)** : à installer sur un téléphone Android 7.0 ou plus récent (autoriser l'installation depuis des sources inconnues).

Comptes de démonstration :

| Identifiant | Mot de passe |
|---|---|
| `reception` | `hotel2026` |
| `gestionnaire` | `smart2026` |

## Aperçu

| Connexion | Tableau de bord | Prédiction | Résultat |
|---|---|---|---|
| ![Connexion](docs/screenshots/01_login_vide.png) | ![Tableau de bord](docs/screenshots/03_dashboard.png) | ![Prédiction](docs/screenshots/08_prediction_rempli.png) | ![Résultat](docs/screenshots/09_resultat.png) |

| Réservations | Détail | Statistiques |
|---|---|---|
| ![Réservations](docs/screenshots/11_reservations.png) | ![Détail](docs/screenshots/14_detail.png) | ![Statistiques](docs/screenshots/15_statistiques.png) |

## Les 7 activités

| | Activité | Rôle | Responsable |
|---|---|---|---|
| F1 | `LoginActivity` | Connexion, « Se souvenir de moi » | CHEIKH Mahmoud |
| F2 | `DashboardActivity` | Indicateurs par hôtel, Toolbar et menu d'options (Statistiques, À propos, Déconnexion) | CHEIKH Mahmoud |
| F3 | `PredictionActivity` | Formulaire de la réservation, DatePickerDialog, RadioButton, Spinner, CheckBox | MAAROUF Qamar |
| F4 | `ResultatActivity` | Probabilité d'annulation, badge de risque (FrameLayout), recommandation, enregistrement avec AlertDialog | MAAROUF Qamar |
| F5 | `ReservationsActivity` | ListView + ArrayAdapter, filtre par risque, PopupMenu, suppression, cycle de vie | MOUNTASSIR Ikram |
| F6 | `DetailReservationActivity` | Détail (TableLayout), changement de statut, rappel avec DatePicker et TimePicker | MOUNTASSIR Ikram |
| F7 | `StatistiquesActivity` | Tableau mensuel par hôtel et par année : réservations, annulations, météo | CHEIKH Mahmoud |

Classes complémentaires : `Reservation.java` et `DonneesFictives.java` (MOUNTASSIR Ikram), `Modele.java` (CHEIKH Mahmoud). Ressources communes (thème, couleurs, textes, formes) : MAAROUF Qamar. Chaque fichier Java et XML commence par un commentaire d'en-tête avec le nom de son responsable.

## Navigation

| De | Action | Vers | Données transmises |
|---|---|---|---|
| Login | Se connecter | Dashboard | `putExtra("username")` |
| Dashboard | Nouvelle prédiction | Prediction | `putExtra("hotel")` |
| Dashboard | Réservations / case « à risque élevé » | Reservations | `putExtra("hotel")`, `putExtra("risque")` |
| Dashboard | Menu → Statistiques | Statistiques | `putExtra("hotel")` |
| Prediction | Prédire | Resultat | les informations de la réservation (plusieurs `putExtra`) |
| Resultat | Enregistrer → Oui | Reservations | `putExtra("booking_id")` |
| Reservations | Clic ou « Voir le détail » | Detail | `putExtra("booking_id")` |
| Toutes sauf Login | Menu → Déconnexion → Oui | Login | pile d'activités vidée (`FLAG_ACTIVITY_CLEAR_TASK`) |

## Données et calcul du risque

Cette partie 1 est uniquement le **frontend** : l'application fonctionne seule, sans serveur ni Internet.

- Les réservations de démonstration (`DonneesFictives.java`) sont gardées en mémoire dans une `ArrayList`.
- La probabilité d'annulation est calculée sur le téléphone par `Modele.java` : une régression logistique dont les coefficients viennent du module Machine Learning du projet (74 % de bonnes prédictions sur la période de test). Niveaux : faible < 30 %, moyen 30 à 60 %, élevé ≥ 60 %.
- L'écran Statistiques affiche les chiffres mensuels de notre jeu de données (réservations de deux hôtels portugais, 2015-2017, avec la météo de Lisbonne et de Faro).

La partie 2 reliera l'application au backend du projet (API Django) à la place des données de démonstration.

## Ouvrir le projet

1. Android Studio → **Open** → choisir ce dossier `android`.
2. Attendre la fin de la **Gradle sync**.
3. Choisir un émulateur ou un téléphone, puis **Run**.

Configuration : Java, layouts XML (Empty Views Activity), `minSdk 24` (Android 7.0), `compileSdk` et `targetSdk 36`, Android Gradle Plugin 9.5, bibliothèques AppCompat, Material et ConstraintLayout.

## Structure

```
android/
├── apk/SmartBooking-v1.0.apk        application prête à installer
├── docs/screenshots/                captures d'écran
└── app/src/main/
    ├── AndroidManifest.xml          les 7 activités
    ├── java/com/emsi/smartbooking/  activités + Reservation, DonneesFictives, Modele
    └── res/
        ├── layout/                  un layout XML par activité
        ├── menu/                    menu_dashboard.xml, popup_reservation.xml
        ├── drawable/                formes (cartes, champs, badge de risque) et icône
        └── values/                  colors.xml, strings.xml, themes.xml
```
