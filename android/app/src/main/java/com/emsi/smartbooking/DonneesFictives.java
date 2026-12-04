/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : DonneesFictives.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : données partagées par toutes les activités (utilisateurs, réservations, statistiques)
 */
package com.emsi.smartbooking;

import java.util.ArrayList;

public class DonneesFictives {

    /** Comptes de démonstration : { identifiant, mot de passe }. */
    public static final String[][] UTILISATEURS = {
            {"reception", "hotel2026"},
            {"gestionnaire", "smart2026"}
    };

    public static final String[] NOMS_MOIS = {"Janvier", "Février", "Mars", "Avril", "Mai", "Juin",
            "Juillet", "Août", "Septembre", "Octobre", "Novembre", "Décembre"};

    /**
     * 30 réservations à venir, inventées à partir de vraies lignes de notre dataset
     * (mêmes caractéristiques, nouveaux noms et nouvelles dates).
     * Une ligne = nom;hôtel;date;délai;nuits week-end;nuits semaine;adultes;enfants;prix;
     *             dépôt;segment;pays;demandes;parking;fidèle;déjà annulé;statut
     */
    private static final String[] LIGNES = {
            "Oliver Smith;1;16/02/2027;26;0;1;1;0;114;0;0;1;1;0;0;0;En attente",
            "João Silva;1;04/12/2026;104;1;2;1;0;160;1;3;0;0;0;0;0;Annulée",
            "Sara Benali;1;20/01/2027;78;0;2;2;0;153;0;0;5;0;0;0;0;En attente",
            "James Brown;1;29/03/2027;23;2;0;2;0;109;0;0;1;1;0;0;0;Annulée",
            "Youssef Alami;1;15/03/2027;103;2;2;2;0;100;0;0;5;1;0;0;0;En attente",
            "Karim Idrissi;1;14/03/2027;42;2;2;2;0;160;0;0;5;1;0;0;0;En attente",
            "Lucas Martin;1;19/02/2027;155;1;1;2;0;108;0;0;2;0;0;0;0;En attente",
            "Emily Clarke;0;01/12/2026;46;2;5;2;0;106;0;1;1;2;0;0;0;En attente",
            "Harry Wilson;1;28/01/2027;81;1;2;2;0;162;0;0;1;0;0;0;0;En attente",
            "Grace Taylor;1;05/01/2027;22;0;1;2;0;89;0;1;1;0;0;0;0;Confirmée",
            "Ana Costa;0;06/03/2027;82;2;4;3;0;209;0;0;0;1;0;0;0;En attente",
            "Leila Haddad;1;21/03/2027;80;1;1;2;0;126;0;0;5;0;0;0;0;En attente",
            "Thomas Weber;1;22/01/2027;3;2;1;2;0;159;0;0;4;1;0;0;0;En attente",
            "Omar Tazi;0;04/03/2027;164;2;4;2;0;185;0;0;5;1;0;0;0;En attente",
            "Sophie Müller;1;20/03/2027;138;2;3;1;0;90;0;0;4;1;0;0;0;En attente",
            "Nadia Chraibi;0;25/02/2027;97;1;2;2;0;188;0;0;5;2;0;0;0;Confirmée",
            "Mehdi Berrada;1;11/03/2027;31;2;0;2;0;60;0;0;5;1;0;0;0;En attente",
            "Rita Santos;1;28/03/2027;233;1;2;2;0;105;1;3;0;0;0;0;0;Annulée",
            "Jack Evans;1;02/12/2026;114;1;2;2;0;180;0;0;1;3;0;0;0;Confirmée",
            "Miguel Pereira;0;11/02/2027;5;0;1;1;0;45;0;4;0;2;1;0;1;En attente",
            "Salma Fassi;1;04/01/2027;40;1;0;2;0;140;0;0;5;1;0;0;0;Confirmée",
            "Hamza Ouali;0;19/02/2027;159;2;5;2;0;80;0;0;5;1;0;0;0;En attente",
            "Inês Rodrigues;1;24/02/2027;143;0;3;2;0;100;1;3;0;0;0;0;0;En attente",
            "Imane Kettani;1;22/03/2027;69;1;2;2;0;150;0;0;5;0;0;0;0;En attente",
            "Tiago Almeida;0;20/03/2027;19;0;2;2;0;105;0;0;0;1;0;0;0;En attente",
            "Beatriz Sousa;1;08/12/2026;168;1;2;2;0;140;1;3;0;0;0;0;0;En attente",
            "Anna Rossi;1;18/12/2026;2;2;1;1;0;125;0;6;5;0;0;1;0;Annulée",
            "Amelia Hughes;0;10/03/2027;82;1;1;1;0;59;0;0;1;1;0;0;0;En attente",
            "Pedro Oliveira;1;26/03/2027;42;2;0;2;0;130;0;0;0;2;0;0;0;Confirmée",
            "Marta Fernandes;1;14/12/2026;63;0;3;3;0;125;0;1;0;1;0;0;0;Confirmée",
    };

    /** La liste des réservations (ArrayList : on peut ajouter et supprimer). */
    public static final ArrayList<Reservation> reservations = new ArrayList<>();
    private static int prochainId = 1;

    // Bloc exécuté une seule fois, au premier usage de la classe : on remplit la liste
    static {
        for (String ligne : LIGNES) {
            String[] c = ligne.split(";");
            Reservation r = new Reservation();
            r.nomClient = c[0];
            r.hotel = c[1].equals("1") ? 0 : 1;   // 1 dans le fichier = City Hotel
            r.dateArrivee = c[2];
            r.mois = Integer.parseInt(c[2].substring(3, 5)) - 1;
            r.delai = Integer.parseInt(c[3]);
            r.nuitsWeekend = Integer.parseInt(c[4]);
            r.nuitsSemaine = Integer.parseInt(c[5]);
            r.adultes = Integer.parseInt(c[6]);
            r.enfants = Integer.parseInt(c[7]);
            r.prix = Double.parseDouble(c[8]);
            r.depot = Integer.parseInt(c[9]);
            r.segment = Integer.parseInt(c[10]);
            r.pays = Integer.parseInt(c[11]);
            r.demandes = Integer.parseInt(c[12]);
            r.parking = c[13].equals("1");
            r.clientFidele = c[14].equals("1");
            r.dejaAnnule = c[15].equals("1");
            r.statut = c[16];
            r.probabilite = Modele.probabilite(r);
            ajouter(r);
        }
    }

    /** Ajoute une réservation et renvoie son numéro. */
    public static int ajouter(Reservation r) {
        r.id = prochainId;
        prochainId++;
        reservations.add(r);
        return r.id;
    }

    public static Reservation trouver(int id) {
        for (Reservation r : reservations) {
            if (r.id == id) return r;
        }
        return null;
    }

    public static void supprimer(int id) {
        Reservation r = trouver(id);
        if (r != null) reservations.remove(r);
    }

    /**
     * Réservations d'un hôtel (0 = tous, 1 = City, 2 = Resort) et d'un niveau de risque
     * ("Tous", "Faible", "Moyen" ou "Élevé").
     */
    public static ArrayList<Reservation> filtrer(int hotel, String risque) {
        ArrayList<Reservation> resultat = new ArrayList<>();
        for (Reservation r : reservations) {
            boolean bonHotel = hotel == 0 || r.hotel == hotel - 1;
            boolean bonRisque = risque.equals("Tous") || r.niveau().equals(risque);
            if (bonHotel && bonRisque) resultat.add(r);
        }
        return resultat;
    }

    public static boolean verifierConnexion(String identifiant, String motDePasse) {
        for (String[] u : UTILISATEURS) {
            if (u[0].equals(identifiant) && u[1].equals(motDePasse)) return true;
        }
        return false;
    }

    /**
     * Statistiques mensuelles RÉELLES de notre dataset intégré (réservations + météo).
     * STATS[hôtel][année][mois] = "réservations,annulations,température moyenne,% de jours de pluie"
     * hôtel : 0 = City Hotel (météo de Lisbonne), 1 = Resort Hotel (météo de Faro)
     * année : 0 = 2015, 1 = 2016, 2 = 2017 ; "0,0,0,0" = pas de données ce mois-là.
     */
    public static final String[] ANNEES = {"2015", "2016", "2017"};
    public static final String[][][] STATS = {
        { // City Hotel
            { // 2015
                "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "1398,939,21.5,0", "2480,1232,21.7,3", "3529,1543,19.9,7", "3386,1321,18.4,45", "1235,301,15.6,10", "1654,668,14.1,16"
            },
            { // 2016
                "1364,438,13.4,48", "2371,930,12.1,34", "3046,1108,12.0,23", "3561,1539,14.0,40", "3676,1436,16.3,39", "3923,1720,20.1,3", "3131,1043,22.9,6", "3378,1247,23.3,0", "3871,1567,21.6,3", "4219,1947,18.5,29", "3122,1360,14.7,40", "2478,1072,12.6,19"
            },
            { // 2017
                "2372,1044,10.6,23", "2594,971,12.6,36", "3412,1278,13.6,26", "3919,1926,17.2,3", "4556,2217,18.7,23", "3971,1808,21.8,0", "3559,1324,21.9,6", "3125,1123,22.4,3", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0"
            },
        },
        { // Resort Hotel
            { // 2015
                "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0", "1378,320,25.2,0", "1409,366,23.4,0", "1585,551,21.1,3", "1571,411,19.4,45", "1105,185,16.7,10", "1266,305,16.0,16"
            },
            { // 2016
                "884,119,14.6,35", "1520,407,13.6,17", "1778,369,13.4,6", "1867,522,15.6,23", "1802,479,17.8,32", "1369,376,21.9,0", "1441,456,24.9,0", "1685,578,25.3,0", "1523,455,23.4,3", "1984,567,19.8,19", "1332,276,16.0,27", "1382,326,14.7,26"
            },
            { // 2017
                "1309,206,11.5,16", "1583,388,13.4,29", "1558,394,14.4,35", "1742,537,17.2,10", "1757,545,19.6,16", "1676,631,24.2,0", "1754,660,24.9,0", "1800,693,25.6,6", "0,0,0,0", "0,0,0,0", "0,0,0,0", "0,0,0,0"
            },
        }
    };
}
