/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : data/BaseDeDonnees.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : base SQLite locale de l'application (Partie 1 : pas encore de serveur Django)
 *               Tables : admins, reservations, predictions, rappels
 */
package com.emsi.smartbooking.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.emsi.smartbooking.DonneesFictives;
import com.emsi.smartbooking.Reservation;
import com.emsi.smartbooking.Risque;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class BaseDeDonnees extends SQLiteOpenHelper {

    private static final String NOM = "smartbooking.db";
    private static final int VERSION = 1;
    public static final String VERSION_MODELE = "Régression logistique v1";

    // Compte créé au premier lancement (le mot de passe est haché avant d'être enregistré)
    public static final String ADMIN_DEMO_IDENTIFIANT = "admin";
    public static final String ADMIN_DEMO_EMAIL = "admin@cityhotel.com";
    public static final String ADMIN_DEMO_MOT_DE_PASSE = "Admin2026";

    private static BaseDeDonnees instance;

    public static synchronized BaseDeDonnees get(Context contexte) {
        if (instance == null) instance = new BaseDeDonnees(contexte.getApplicationContext());
        return instance;
    }

    private BaseDeDonnees(Context contexte) {
        super(contexte, NOM, null, VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE admins (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "identifiant TEXT NOT NULL UNIQUE COLLATE NOCASE," +
                "email TEXT NOT NULL UNIQUE COLLATE NOCASE," +
                "nom_complet TEXT NOT NULL," +
                "role TEXT NOT NULL," +
                "hotel INTEGER NOT NULL DEFAULT 0," +
                "mot_de_passe TEXT NOT NULL," +          // "sel:hash" PBKDF2, jamais en clair
                "cree_le TEXT NOT NULL)");

        db.execSQL("CREATE TABLE reservations (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "client TEXT," +
                "hotel INTEGER NOT NULL," +
                "date_arrivee TEXT NOT NULL," +          // jj/mm/aaaa (affichage)
                "date_iso TEXT NOT NULL," +              // aaaa-mm-jj (tri et filtres)
                "mois INTEGER NOT NULL, delai INTEGER NOT NULL," +
                "nuits_weekend INTEGER NOT NULL CHECK (nuits_weekend >= 0)," +
                "nuits_semaine INTEGER NOT NULL CHECK (nuits_semaine >= 0)," +
                "adultes INTEGER NOT NULL, enfants INTEGER NOT NULL," +
                "prix REAL NOT NULL, depot INTEGER NOT NULL, segment INTEGER NOT NULL," +
                "pays INTEGER NOT NULL, demandes INTEGER NOT NULL," +
                "parking INTEGER NOT NULL, fidele INTEGER NOT NULL, deja_annule INTEGER NOT NULL," +
                "statut TEXT NOT NULL," +
                "demo INTEGER NOT NULL DEFAULT 0," +     // 1 = réservation de démonstration
                "cree_le TEXT NOT NULL)");
        db.execSQL("CREATE INDEX idx_resa_hotel ON reservations(hotel)");
        db.execSQL("CREATE INDEX idx_resa_date ON reservations(date_iso)");

        db.execSQL("CREATE TABLE predictions (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "reservation_id INTEGER NOT NULL REFERENCES reservations(id) ON DELETE CASCADE," +
                "probabilite REAL NOT NULL CHECK (probabilite BETWEEN 0 AND 1)," +
                "niveau TEXT NOT NULL," +
                "recommandation TEXT NOT NULL," +
                "version_modele TEXT NOT NULL," +
                "predit_le TEXT NOT NULL)");
        db.execSQL("CREATE INDEX idx_pred_resa ON predictions(reservation_id)");

        db.execSQL("CREATE TABLE rappels (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT," +
                "reservation_id INTEGER NOT NULL REFERENCES reservations(id) ON DELETE CASCADE," +
                "date_rappel TEXT NOT NULL," +
                "heure_rappel TEXT NOT NULL," +
                "statut TEXT NOT NULL DEFAULT 'Planifié'," +
                "cree_le TEXT NOT NULL)");
        db.execSQL("CREATE INDEX idx_rappel_resa ON rappels(reservation_id)");

        remplirDemo(db);
    }

    /** Premier lancement : un administrateur et 30 réservations de démonstration. */
    private void remplirDemo(SQLiteDatabase db) {
        ContentValues a = new ContentValues();
        a.put("identifiant", ADMIN_DEMO_IDENTIFIANT);
        a.put("email", ADMIN_DEMO_EMAIL);
        a.put("nom_complet", "Mahmoud Cheikh");
        a.put("role", "Administrateur");
        a.put("hotel", 0);
        a.put("mot_de_passe", MotDePasse.hacher(ADMIN_DEMO_MOT_DE_PASSE));
        a.put("cree_le", maintenant());
        db.insert("admins", null, a);

        for (String ligne : DonneesFictives.LIGNES) {
            Reservation r = DonneesFictives.lire(ligne);
            long id = db.insert("reservations", null, ReservationRepository.valeurs(r));
            db.insert("predictions", null, ReservationRepository.valeursPrediction(id, r.probabilite));
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int ancienne, int nouvelle) {
        // Version 1 : rien à migrer pour l'instant
    }

    static String maintenant() {
        return new SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.FRANCE).format(new Date());
    }

    static String niveau(double p) {
        return Risque.niveau(p);
    }
}
