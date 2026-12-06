/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : data/ReservationRepository.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : lecture / écriture des réservations, prédictions et rappels dans la base locale.
 *               Les écrans ne parlent qu'à cette classe : pour passer à Django plus tard,
 *               seules ces méthodes changeront (appels à l'API au lieu de SQLite).
 */
package com.emsi.smartbooking.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.emsi.smartbooking.Reservation;
import com.emsi.smartbooking.Risque;
import com.emsi.smartbooking.Statut;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class ReservationRepository {

    // Périodes du filtre par date
    public static final int TOUTES_DATES = 0, AUJOURDHUI = 1, CETTE_SEMAINE = 2, CE_MOIS = 3, DATE_PRECISE = 4;

    private static final String SELECT =
            "SELECT r.*, p.probabilite AS proba FROM reservations r " +
            "LEFT JOIN predictions p ON p.id = (SELECT MAX(id) FROM predictions WHERE reservation_id = r.id) ";

    private final BaseDeDonnees base;

    public ReservationRepository(Context contexte) {
        base = BaseDeDonnees.get(contexte);
    }

    /** Toutes les réservations, de la plus proche date d'arrivée à la plus lointaine. */
    public ArrayList<Reservation> toutes() {
        return lireListe(SELECT + "ORDER BY r.date_iso", null);
    }

    /** Réservations d'un hôtel (0 = tous, 1 = City, 2 = Resort). */
    public ArrayList<Reservation> parHotel(int hotel) {
        if (hotel == 0) return toutes();
        return lireListe(SELECT + "WHERE r.hotel = ? ORDER BY r.date_iso", new String[]{String.valueOf(hotel - 1)});
    }

    /**
     * Recherche + filtres. texte : numéro, hôtel ou nom du client ; niveau / statut : null = tous ;
     * periode : une des constantes ci-dessus ; dateIso : utilisée seulement pour DATE_PRECISE.
     */
    public ArrayList<Reservation> filtrer(String texte, int hotel, String niveau, String statut,
                                          int periode, String dateIso) {
        ArrayList<Reservation> resultat = new ArrayList<>();
        String t = texte == null ? "" : texte.trim().toLowerCase(Locale.FRANCE);
        Calendar aujourdhui = Calendar.getInstance();
        String jour = iso(aujourdhui);
        Calendar finSemaine = (Calendar) aujourdhui.clone();
        finSemaine.add(Calendar.DAY_OF_MONTH, 6);
        String fin = iso(finSemaine);
        String moisCourant = jour.substring(0, 7);

        for (Reservation r : parHotel(hotel)) {
            if (niveau != null && !niveau.equals(r.niveau())) continue;
            if (statut != null && !statut.equals(r.statut)) continue;
            String d = iso(r.dateArrivee);
            if (periode == AUJOURDHUI && !d.equals(jour)) continue;
            if (periode == CETTE_SEMAINE && (d.compareTo(jour) < 0 || d.compareTo(fin) > 0)) continue;
            if (periode == CE_MOIS && !d.startsWith(moisCourant)) continue;
            if (periode == DATE_PRECISE && !d.equals(dateIso)) continue;
            if (!t.isEmpty()) {
                String cible = (r.numero() + " " + r.id + " " + r.hotelCourt() + " "
                        + (r.nomClient == null ? "" : r.nomClient)).toLowerCase(Locale.FRANCE);
                if (!cible.contains(t)) continue;
            }
            resultat.add(r);
        }
        return resultat;
    }

    public Reservation trouver(long id) {
        ArrayList<Reservation> l = lireListe(SELECT + "WHERE r.id = ?", new String[]{String.valueOf(id)});
        return l.isEmpty() ? null : l.get(0);
    }

    /** Enregistre la réservation et sa prédiction dans une seule transaction. Renvoie l'id. */
    public long enregistrer(Reservation r) {
        SQLiteDatabase db = base.getWritableDatabase();
        db.beginTransaction();
        try {
            long id = db.insertOrThrow("reservations", null, valeurs(r));
            db.insertOrThrow("predictions", null, valeursPrediction(id, r.probabilite));
            db.setTransactionSuccessful();
            return id;
        } finally {
            db.endTransaction();
        }
    }

    public void changerStatut(long id, String statut) {
        ContentValues v = new ContentValues();
        v.put("statut", statut);
        base.getWritableDatabase().update("reservations", v, "id = ?", new String[]{String.valueOf(id)});
    }

    /** Supprime la réservation (ses prédictions et rappels partent avec : ON DELETE CASCADE). */
    public void supprimer(long id) {
        base.getWritableDatabase().delete("reservations", "id = ?", new String[]{String.valueOf(id)});
    }

    public long ajouterRappel(long reservationId, String date, String heure) {
        ContentValues v = new ContentValues();
        v.put("reservation_id", reservationId);
        v.put("date_rappel", date);
        v.put("heure_rappel", heure);
        v.put("cree_le", BaseDeDonnees.maintenant());
        return base.getWritableDatabase().insertOrThrow("rappels", null, v);
    }

    /** Rappels d'une réservation, ex. « 14/06/2017 à 10:30 ». */
    public ArrayList<String> rappels(long reservationId) {
        ArrayList<String> l = new ArrayList<>();
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT date_rappel, heure_rappel FROM rappels WHERE reservation_id = ? ORDER BY id",
                new String[]{String.valueOf(reservationId)})) {
            while (c.moveToNext()) l.add(c.getString(0) + " à " + c.getString(1));
        }
        return l;
    }

    /** Tous les rappels planifiés : « #B00012 · Ana Costa · 14/06/2027 à 10:30 ». */
    public ArrayList<String> tousLesRappels() {
        ArrayList<String> l = new ArrayList<>();
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT r.id, r.client, p.date_rappel, p.heure_rappel FROM rappels p " +
                        "JOIN reservations r ON r.id = p.reservation_id ORDER BY p.id DESC", null)) {
            while (c.moveToNext()) {
                l.add(String.format(Locale.FRANCE, "#B%05d · %s · %s à %s",
                        c.getLong(0), c.getString(1), c.getString(2), c.getString(3)));
            }
        }
        return l;
    }

    // ---------- conversions ----------

    static ContentValues valeurs(Reservation r) {
        ContentValues v = new ContentValues();
        v.put("client", r.nomClient);
        v.put("hotel", r.hotel);
        v.put("date_arrivee", r.dateArrivee);
        v.put("date_iso", iso(r.dateArrivee));
        v.put("mois", r.mois);
        v.put("delai", r.delai);
        v.put("nuits_weekend", r.nuitsWeekend);
        v.put("nuits_semaine", r.nuitsSemaine);
        v.put("adultes", r.adultes);
        v.put("enfants", r.enfants);
        v.put("prix", r.prix);
        v.put("depot", r.depot);
        v.put("segment", r.segment);
        v.put("pays", r.pays);
        v.put("demandes", r.demandes);
        v.put("parking", r.parking ? 1 : 0);
        v.put("fidele", r.clientFidele ? 1 : 0);
        v.put("deja_annule", r.dejaAnnule ? 1 : 0);
        v.put("statut", r.statut);
        v.put("demo", r.demo ? 1 : 0);
        v.put("cree_le", BaseDeDonnees.maintenant());
        return v;
    }

    static ContentValues valeursPrediction(long reservationId, double probabilite) {
        String niveau = Risque.niveau(probabilite);
        ContentValues v = new ContentValues();
        v.put("reservation_id", reservationId);
        v.put("probabilite", probabilite);
        v.put("niveau", niveau);
        v.put("recommandation", Risque.recommandation(niveau));
        v.put("version_modele", BaseDeDonnees.VERSION_MODELE);
        v.put("predit_le", BaseDeDonnees.maintenant());
        return v;
    }

    private ArrayList<Reservation> lireListe(String sql, String[] args) {
        ArrayList<Reservation> l = new ArrayList<>();
        try (Cursor c = base.getReadableDatabase().rawQuery(sql, args)) {
            while (c.moveToNext()) l.add(lire(c));
        }
        return l;
    }

    private static Reservation lire(Cursor c) {
        Reservation r = new Reservation();
        r.id = (int) c.getLong(c.getColumnIndexOrThrow("id"));
        r.nomClient = c.getString(c.getColumnIndexOrThrow("client"));
        r.hotel = c.getInt(c.getColumnIndexOrThrow("hotel"));
        r.dateArrivee = c.getString(c.getColumnIndexOrThrow("date_arrivee"));
        r.mois = c.getInt(c.getColumnIndexOrThrow("mois"));
        r.delai = c.getInt(c.getColumnIndexOrThrow("delai"));
        r.nuitsWeekend = c.getInt(c.getColumnIndexOrThrow("nuits_weekend"));
        r.nuitsSemaine = c.getInt(c.getColumnIndexOrThrow("nuits_semaine"));
        r.adultes = c.getInt(c.getColumnIndexOrThrow("adultes"));
        r.enfants = c.getInt(c.getColumnIndexOrThrow("enfants"));
        r.prix = c.getDouble(c.getColumnIndexOrThrow("prix"));
        r.depot = c.getInt(c.getColumnIndexOrThrow("depot"));
        r.segment = c.getInt(c.getColumnIndexOrThrow("segment"));
        r.pays = c.getInt(c.getColumnIndexOrThrow("pays"));
        r.demandes = c.getInt(c.getColumnIndexOrThrow("demandes"));
        r.parking = c.getInt(c.getColumnIndexOrThrow("parking")) == 1;
        r.clientFidele = c.getInt(c.getColumnIndexOrThrow("fidele")) == 1;
        r.dejaAnnule = c.getInt(c.getColumnIndexOrThrow("deja_annule")) == 1;
        r.statut = c.getString(c.getColumnIndexOrThrow("statut"));
        r.demo = c.getInt(c.getColumnIndexOrThrow("demo")) == 1;
        r.dateCreation = c.getString(c.getColumnIndexOrThrow("cree_le"));
        r.probabilite = c.getDouble(c.getColumnIndexOrThrow("proba"));
        return r;
    }

    /** "15/06/2017" -> "2017-06-15" */
    public static String iso(String jjmmaaaa) {
        if (jjmmaaaa == null || jjmmaaaa.length() != 10) return "";
        return jjmmaaaa.substring(6) + "-" + jjmmaaaa.substring(3, 5) + "-" + jjmmaaaa.substring(0, 2);
    }

    public static String iso(Calendar c) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.FRANCE).format(c.getTime());
    }

    /** Petit compteur utile au tableau de bord. */
    public static int compter(ArrayList<Reservation> l, String statut) {
        int n = 0;
        for (Reservation r : l) if (statut.equals(r.statut)) n++;
        return n;
    }

    public static int compterNiveau(ArrayList<Reservation> l, String niveau) {
        int n = 0;
        for (Reservation r : l) if (niveau.equals(r.niveau())) n++;
        return n;
    }

    public static final String[] STATUTS = Statut.TOUS;
}
