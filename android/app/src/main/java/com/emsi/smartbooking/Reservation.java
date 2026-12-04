/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : Reservation.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : modèle d'une réservation (les colonnes du dataset utilisées par l'application)
 */
package com.emsi.smartbooking;

import android.content.Intent;

public class Reservation {

    // Libellés des choix : l'ordre est le même que les coefficients du Modele
    public static final String[] HOTELS = {"City Hotel (Lisbonne)", "Resort Hotel (Faro)"};
    public static final String[] DEPOTS = {"Sans dépôt", "Non remboursable", "Remboursable"};
    public static final String[] SEGMENTS = {"Agence en ligne", "Agence / tour-opérateur", "Directe",
            "Groupe", "Entreprise", "Offerte (gratuite)", "Aviation"};
    public static final String[] PAYS = {"Portugal", "Royaume-Uni", "France", "Espagne", "Allemagne", "Autre pays"};
    public static final String[] DEMANDES = {"0", "1", "2", "3", "4", "5"};

    public static final String EXTRA_ID = "reservation_id";

    // Clés des extras (Prédiction -> Résultat)
    public static final String EXTRA_NOM = "nom";
    public static final String EXTRA_HOTEL = "hotel_resa";
    public static final String EXTRA_DATE = "date_arrivee";
    public static final String EXTRA_MOIS = "mois";
    public static final String EXTRA_DELAI = "delai";
    public static final String EXTRA_NUITS_WEEKEND = "nuits_weekend";
    public static final String EXTRA_NUITS_SEMAINE = "nuits_semaine";
    public static final String EXTRA_ADULTES = "adultes";
    public static final String EXTRA_ENFANTS = "enfants";
    public static final String EXTRA_PRIX = "prix";
    public static final String EXTRA_DEPOT = "depot";
    public static final String EXTRA_SEGMENT = "segment";
    public static final String EXTRA_PAYS = "pays";
    public static final String EXTRA_DEMANDES = "demandes";
    public static final String EXTRA_PARKING = "parking";
    public static final String EXTRA_FIDELE = "fidele";
    public static final String EXTRA_DEJA_ANNULE = "deja_annule";

    public int id;
    public String nomClient;
    public int hotel;              // 0 = City Hotel, 1 = Resort Hotel
    public String dateArrivee;     // "jj/mm/aaaa"
    public int mois;               // 0 = janvier ... 11 = décembre
    public int delai;              // jours entre la réservation et l'arrivée
    public int nuitsWeekend, nuitsSemaine, adultes, enfants;
    public double prix;            // prix moyen d'une nuit (adr)
    public int depot, segment, pays, demandes;
    public boolean parking, clientFidele, dejaAnnule;
    public double probabilite;     // calculée par le Modele
    public String statut = Statut.EN_ATTENTE;
    public boolean demo;           // true = réservation de démonstration (pas une vraie ligne du dataset)
    public String dateCreation = "";

    /** Faible, Moyen ou Élevé (seuils dans Risque). */
    public String niveau() {
        return Risque.niveau(probabilite);
    }

    public String numero() {
        return String.format(java.util.Locale.FRANCE, "#B%05d", id);
    }

    public String hotelCourt() {
        return hotel == 0 ? "City Hotel" : "Resort Hotel";
    }

    public String voyageurs() {
        String t = adultes + (adultes > 1 ? " adultes" : " adulte");
        if (enfants > 0) t += ", " + enfants + (enfants > 1 ? " enfants" : " enfant");
        return t;
    }

    public int pourcentage() {
        return (int) Math.round(probabilite * 100);
    }

    public int nuits() {
        return nuitsWeekend + nuitsSemaine;
    }

    /** Met les informations dans l'Intent avec putExtra. */
    public void versIntent(Intent intent) {
        intent.putExtra(EXTRA_NOM, nomClient);
        intent.putExtra(EXTRA_HOTEL, hotel);
        intent.putExtra(EXTRA_DATE, dateArrivee);
        intent.putExtra(EXTRA_MOIS, mois);
        intent.putExtra(EXTRA_DELAI, delai);
        intent.putExtra(EXTRA_NUITS_WEEKEND, nuitsWeekend);
        intent.putExtra(EXTRA_NUITS_SEMAINE, nuitsSemaine);
        intent.putExtra(EXTRA_ADULTES, adultes);
        intent.putExtra(EXTRA_ENFANTS, enfants);
        intent.putExtra(EXTRA_PRIX, prix);
        intent.putExtra(EXTRA_DEPOT, depot);
        intent.putExtra(EXTRA_SEGMENT, segment);
        intent.putExtra(EXTRA_PAYS, pays);
        intent.putExtra(EXTRA_DEMANDES, demandes);
        intent.putExtra(EXTRA_PARKING, parking);
        intent.putExtra(EXTRA_FIDELE, clientFidele);
        intent.putExtra(EXTRA_DEJA_ANNULE, dejaAnnule);
    }

    /** Relit les informations avec getStringExtra, getIntExtra, getDoubleExtra, getBooleanExtra. */
    public static Reservation depuisIntent(Intent intent) {
        Reservation r = new Reservation();
        r.nomClient = intent.getStringExtra(EXTRA_NOM);
        r.hotel = intent.getIntExtra(EXTRA_HOTEL, 0);
        r.dateArrivee = intent.getStringExtra(EXTRA_DATE);
        r.mois = intent.getIntExtra(EXTRA_MOIS, 0);
        r.delai = intent.getIntExtra(EXTRA_DELAI, 0);
        r.nuitsWeekend = intent.getIntExtra(EXTRA_NUITS_WEEKEND, 0);
        r.nuitsSemaine = intent.getIntExtra(EXTRA_NUITS_SEMAINE, 0);
        r.adultes = intent.getIntExtra(EXTRA_ADULTES, 0);
        r.enfants = intent.getIntExtra(EXTRA_ENFANTS, 0);
        r.prix = intent.getDoubleExtra(EXTRA_PRIX, 0);
        r.depot = intent.getIntExtra(EXTRA_DEPOT, 0);
        r.segment = intent.getIntExtra(EXTRA_SEGMENT, 0);
        r.pays = intent.getIntExtra(EXTRA_PAYS, 0);
        r.demandes = intent.getIntExtra(EXTRA_DEMANDES, 0);
        r.parking = intent.getBooleanExtra(EXTRA_PARKING, false);
        r.clientFidele = intent.getBooleanExtra(EXTRA_FIDELE, false);
        r.dejaAnnule = intent.getBooleanExtra(EXTRA_DEJA_ANNULE, false);
        r.probabilite = Modele.probabilite(r);
        return r;
    }
}
