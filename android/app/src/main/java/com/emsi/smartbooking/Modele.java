/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : Modele.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : calcul de la probabilité d'annulation (modèle de Machine Learning du projet)
 */
package com.emsi.smartbooking;

import java.util.Locale;

/**
 * Régression logistique entraînée en Python (module Machine Learning, script train_model.py)
 * sur 69 442 réservations de juillet 2015 à avril 2017, testée sur 17 694 réservations
 * de mai à août 2017 : 74 % de bonnes prédictions (AUC 0.81).
 *
 * score = constante + somme(coefficient x valeur) ; probabilité = 1 / (1 + e^(-score))
 * Un coefficient positif augmente le risque d'annulation, un coefficient négatif le diminue.
 */
public class Modele {

    public static final double PRECISION = 74.0;

    static final double CONSTANTE = -1.4460;
    static final double HOTEL_CITY = 0.2618;
    static final double LOG_DELAI = 0.5370;       // sur log(1 + délai), comme dans l'analyse bivariée
    static final double NUITS_WEEKEND = 0.0432;
    static final double NUITS_SEMAINE = 0.0535;
    static final double ADULTES = 0.0193;
    static final double ENFANTS = 0.0524;
    static final double PRIX = 0.0061;                 // par euro
    static final double DEMANDES = -0.8080;        // par demande spéciale
    static final double PARKING = -7.9142;
    static final double CLIENT_FIDELE = -1.8518;
    static final double DEJA_ANNULE = 3.2857;

    // Un coefficient par choix, dans le même ordre que les Spinners (le premier choix vaut 0)
    static final double[] MOIS = {0, 0.0257, -0.2230, -0.1727, -0.4800, -0.5437, -0.7606, -0.6558, -0.4332, -0.2512, -0.1977, -0.1243};
    static final double[] DEPOT = {0, 2.9890, -0.4218};
    static final double[] SEGMENT = {0, -1.9315, -1.3017, -1.4365, -1.6029, -0.8197, -0.6191};
    static final double[] PAYS = {0, -1.8536, -1.8504, -1.0287, -1.9942, -1.4366};

    /** Probabilité d'annulation, entre 0 et 1. */
    public static double probabilite(Reservation r) {
        double score = CONSTANTE;
        for (double effet : effets(r)) {
            score = score + effet;
        }
        return 1.0 / (1.0 + Math.exp(-score));
    }

    /** L'effet de chaque information sur le score (même ordre que libelles). */
    static double[] effets(Reservation r) {
        double[] e = new double[13];
        e[0] = r.hotel == 0 ? HOTEL_CITY : 0;
        e[1] = LOG_DELAI * Math.log(1 + Math.min(r.delai, 500));
        e[2] = NUITS_WEEKEND * Math.min(r.nuitsWeekend, 10) + NUITS_SEMAINE * Math.min(r.nuitsSemaine, 20);
        e[3] = ADULTES * Math.min(r.adultes, 4) + ENFANTS * Math.min(r.enfants, 4);
        e[4] = PRIX * Math.max(0, Math.min(r.prix, 400));
        e[5] = DEMANDES * Math.min(r.demandes, 5);
        e[6] = r.parking ? PARKING : 0;
        e[7] = r.clientFidele ? CLIENT_FIDELE : 0;
        e[8] = r.dejaAnnule ? DEJA_ANNULE : 0;
        e[9] = MOIS[r.mois];
        e[10] = DEPOT[r.depot];
        e[11] = SEGMENT[r.segment];
        e[12] = PAYS[r.pays];
        return e;
    }

    /** Effet moyen de chaque information dans nos données d'entraînement (même ordre). */
    static final double[] EFFET_MOYEN = {0.1582, 1.8115, 0.1801, 0.0430, 0.5958, -0.5402, -0.7038, -0.0757, 0.0721, -0.3099, 0.0355, -0.6816, -1.0423};

    static String[] libelles(Reservation r) {
        return new String[]{
                r.hotel == 0 ? "Hôtel en ville (Lisbonne)" : "Hôtel de vacances (Faro)",
                "Réservé " + r.delai + " jours avant l'arrivée",
                "Séjour de " + r.nuits() + " nuits",
                (r.adultes + r.enfants) + " personne(s)",
                "Prix de " + Math.round(r.prix) + " € la nuit",
                r.demandes == 0 ? "Aucune demande spéciale" : r.demandes + " demande(s) spéciale(s)",
                r.parking ? "Place de parking demandée" : "Pas de place de parking demandée",
                r.clientFidele ? "Client fidèle" : "Nouveau client",
                r.dejaAnnule ? "A déjà annulé une réservation" : "N'a jamais annulé",
                "Arrivée en " + DonneesFictives.NOMS_MOIS[r.mois].toLowerCase(Locale.FRANCE),
                "Dépôt : " + Reservation.DEPOTS[r.depot].toLowerCase(Locale.FRANCE),
                "Réservation : " + Reservation.SEGMENTS[r.segment].toLowerCase(Locale.FRANCE),
                "Client venant de : " + Reservation.PAYS[r.pays]
        };
    }

    /** Les 3 raisons qui augmentent (hausse = true) ou diminuent le plus le risque, par rapport à la moyenne. */
    public static String principalesRaisons(Reservation r, boolean hausse) {
        double[] e = effets(r);
        String[] noms = libelles(r);
        for (int i = 0; i < e.length; i++) {
            e[i] = e[i] - EFFET_MOYEN[i];
        }
        String texte = "";
        for (int n = 0; n < 3; n++) {
            int meilleur = -1;
            for (int i = 0; i < e.length; i++) {
                boolean bonSens = hausse ? e[i] > 0.10 : e[i] < -0.10;
                if (bonSens && (meilleur == -1 || Math.abs(e[i]) > Math.abs(e[meilleur]))) {
                    meilleur = i;
                }
            }
            if (meilleur == -1) break;
            texte = texte + "• " + noms[meilleur] + "\n";
            e[meilleur] = 0;
        }
        return texte.isEmpty() ? "• Rien de marquant" : texte.trim();
    }
}
