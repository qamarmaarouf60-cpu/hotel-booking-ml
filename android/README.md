# Smart-Booking : application Android d'administration (Partie 1 : frontend)

**Smart-Booking** aide les administrateurs d'un hôtel à suivre leurs réservations et à repérer celles qui risquent d'être annulées, grâce à un modèle de Machine Learning. Cette version 2.0 est l'espace **administrateur** (la partie client viendra plus tard).

Projet EMSI 4IIR, 2026-2027 · Module Développement Mobile · **Groupe 9** : CHEIKH Mahmoud, MAAROUF Qamar, MOUNTASSIR Ikram.

## Télécharger l'application

**[apk/SmartBooking-v2.0.apk](apk/SmartBooking-v2.0.apk)** : Android 7.0 ou plus récent (autoriser l'installation depuis des sources inconnues).

Compte créé au premier lancement : **`admin@cityhotel.com`** (ou `admin`) · mot de passe **`Admin2026`**.
Le mot de passe est enregistré haché (PBKDF2 + sel), jamais en clair.

## Aperçu

| Connexion | Tableau de bord | Prédiction | Résultat |
|---|---|---|---|
| ![Connexion](docs/screenshots/01_login.png) | ![Tableau de bord](docs/screenshots/06_dashboard.png) | ![Prédiction](docs/screenshots/09_prediction_rempli.png) | ![Résultat](docs/screenshots/10_resultat.png) |

| Réservations | Détail | Statistiques | Ajout d'un administrateur (écran de connexion) |
|---|---|---|---|
| ![Réservations](docs/screenshots/11_reservations.png) | ![Détail](docs/screenshots/14_detail.png) | ![Statistiques](docs/screenshots/15_statistiques.png) | ![Inscription](docs/screenshots/03_inscription_vide.png) |

## Les écrans

| | Activité | Rôle | Responsable |
|---|---|---|---|
| 1 | `LoginActivity` | Connexion (e-mail ou identifiant), afficher / masquer le mot de passe, « Se souvenir de moi », Toast d'erreur, chargement ; **ajout d'un administrateur sur le même écran**, validé par un administrateur existant | CHEIKH Mahmoud |
| 2 | `DashboardActivity` | Sélecteur d'hôtel, 4 KPI + en attente, graphique des réservations, graphique des annulations, réservations à surveiller, prochaines arrivées, actions rapides, notifications, profil (changer le mot de passe) | CHEIKH Mahmoud |
| 3 | `PredictionActivity` | Formulaire en 6 cartes : client, hôtel (Spinner, DatePickerDialog), séjour, voyageurs (CheckBox), dépôt (RadioButton), marché ; validation de chaque champ | MAAROUF Qamar |
| 4 | `ResultatActivity` | Indicateur circulaire de la probabilité, badge de risque, recommandation, raisons du modèle, résumé (TableLayout), enregistrement avec AlertDialog | MAAROUF Qamar |
| 5 | `ReservationsActivity` | ListView + ArrayAdapter, filtre par risque (Spinner), recherche, filtres hôtel / statut / date, PopupMenu (voir le détail, marquer confirmée, supprimer), cycle de vie redéfini, état vide | MOUNTASSIR Ikram |
| 6 | `DetailReservationActivity` | Aperçu, prédiction, hôtel, informations, changement de statut (Spinner), rappel client (DatePicker + TimePicker) | MOUNTASSIR Ikram |
| 7 | `StatistiquesActivity` | Filtres hôtel / année, 4 KPI, histogramme mensuel, courbe du taux d'annulation, comparaison des hôtels, tableau mensuel avec la météo (TableLayout) | CHEIKH Mahmoud |

**7 activités**, comme dans la fiche de conception. Chaque fichier Java et XML commence par un en-tête avec son responsable.

## Organisation du code

```
com.emsi.smartbooking
├── LoginActivity, DashboardActivity, PredictionActivity, ResultatActivity,
│   ReservationsActivity, DetailReservationActivity, StatistiquesActivity   (7 activités)
├── EcranConnecte       classe mère abstraite : session + Toolbar + menu_dashboard.xml
├── Reservation, Statut, Risque (seuils 30 % / 70 % modifiables), Modele (régression logistique)
├── ReservationAdapter  ArrayAdapter de la ListView
├── DonneesFictives     30 réservations de démonstration + statistiques réelles du dataset
├── Ui                  badges, cartes KPI, Spinners, lignes de tableau
├── data/               BaseDeDonnees (SQLite), AdminRepository, ReservationRepository,
│                       Session (SharedPreferences), MotDePasse (PBKDF2), Admin
└── ui/                 GraphiqueView (courbe / barres), AnneauView (cercle de probabilité)
```

## Navigation (identique à la fiche de conception)

| De | Action | Vers | Données transmises |
|---|---|---|---|
| Login | Se connecter | Dashboard | `putExtra("username")` |
| Dashboard | Nouvelle prédiction | Prediction | `putExtra("hotel")` |
| Dashboard | Réservations / carte « Risque élevé » | Reservations | `putExtra("hotel")`, `putExtra("risque")` |
| Dashboard | Menu → Statistiques | Statistiques | `putExtra("hotel")` |
| Prediction | Prédire | Resultat | les informations saisies (plusieurs `putExtra`) |
| Resultat | Enregistrer → confirmer (AlertDialog) | Reservations | `putExtra("booking_id")` |
| Resultat | Nouvelle saisie / flèche retour | Prediction | aucune (`finish()`) |
| Reservations | Clic ou « Voir le détail » (PopupMenu) | Detail | `putExtra("booking_id")` |
| Detail | Retour / flèche | Reservations | liste actualisée dans `onResume()` (`notifyDataSetChanged()`) |
| Toutes sauf Login | Menu → Déconnexion → confirmer | Login | pile vidée (`FLAG_ACTIVITY_CLEAR_TASK`) |

## Données

Partie 1 = **frontend seul** : l'application fonctionne sans serveur ni Internet.

- Les comptes, réservations, prédictions et rappels sont enregistrés dans une base **SQLite** sur le téléphone (tables `admins`, `reservations`, `predictions`, `rappels`, avec clés étrangères).
- Les 30 réservations marquées **DÉMO** sont des exemples fictifs construits à partir de lignes du dataset (noms et dates inventés). Les réservations ajoutées depuis l'application ne portent pas ce badge.
- Les graphiques et le tableau des statistiques utilisent les **vrais chiffres** du dataset *Hotel Booking Demand* (juillet 2015 à août 2017) et la météo de Lisbonne / Faro.
- La probabilité vient de `Modele.java` : la régression logistique du module Machine Learning (74 % de bonnes prédictions sur 17 694 réservations de test). Aucune valeur aléatoire.
- Les écrans passent par `data/ReservationRepository` et `data/AdminRepository` : pour brancher le backend Django plus tard, seules ces classes changeront.

## Design

Identité « Modern Luxury Hospitality » : bleu nuit `#172B4D`, or `#C6A15B`, ivoire `#F8F6F1`, blanc. Titres en Poppins, texte en Roboto, icônes Material Symbols. Couleurs d'état identiques partout : vert = faible / confirmée, orange = moyen, rouge = élevé / annulée.

## Ouvrir le projet

Android Studio → **Open** → ce dossier `android/` → attendre la synchronisation Gradle → ▶ Run.
Gradle 9.6.0, Android Gradle Plugin 9.4.1, compileSdk 36, minSdk 24, Java 11. Dépendances : appcompat, material, constraintlayout (aucune autre bibliothèque).
