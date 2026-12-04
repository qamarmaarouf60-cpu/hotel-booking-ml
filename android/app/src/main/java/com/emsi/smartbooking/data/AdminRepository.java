/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : data/AdminRepository.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : connexion et création des comptes administrateurs
 *               (à remplacer plus tard par les appels à l'API Django, sans toucher aux écrans)
 */
package com.emsi.smartbooking.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

public class AdminRepository {

    private final BaseDeDonnees base;

    public AdminRepository(Context contexte) {
        base = BaseDeDonnees.get(contexte);
    }

    /** Identifiant OU e-mail + mot de passe. Renvoie null si incorrect. */
    public Admin connexion(String identifiantOuEmail, String motDePasse) {
        try (Cursor c = base.getReadableDatabase().rawQuery(
                "SELECT * FROM admins WHERE identifiant = ? OR email = ?",
                new String[]{identifiantOuEmail, identifiantOuEmail})) {
            if (c.moveToFirst() && MotDePasse.verifier(motDePasse, c.getString(c.getColumnIndexOrThrow("mot_de_passe")))) {
                return lire(c);
            }
        }
        return null;
    }

    public boolean identifiantPris(String identifiant) {
        return compter("identifiant = ?", identifiant) > 0;
    }

    public boolean emailPris(String email) {
        return compter("email = ?", email) > 0;
    }

    public int nombre() {
        return compter("1 = 1");
    }

    /** Crée le compte et renvoie son id. */
    public long creer(Admin a, String motDePasse) {
        ContentValues v = new ContentValues();
        v.put("identifiant", a.identifiant);
        v.put("email", a.email);
        v.put("nom_complet", a.nomComplet);
        v.put("role", a.role);
        v.put("hotel", a.hotel);
        v.put("mot_de_passe", MotDePasse.hacher(motDePasse));
        v.put("cree_le", BaseDeDonnees.maintenant());
        return base.getWritableDatabase().insertOrThrow("admins", null, v);
    }

    public boolean changerMotDePasse(long id, String ancien, String nouveau) {
        SQLiteDatabase db = base.getWritableDatabase();
        try (Cursor c = db.rawQuery("SELECT mot_de_passe FROM admins WHERE id = ?", new String[]{String.valueOf(id)})) {
            if (!c.moveToFirst() || !MotDePasse.verifier(ancien, c.getString(0))) return false;
        }
        ContentValues v = new ContentValues();
        v.put("mot_de_passe", MotDePasse.hacher(nouveau));
        return db.update("admins", v, "id = ?", new String[]{String.valueOf(id)}) == 1;
    }

    private int compter(String condition, String... args) {
        try (Cursor c = base.getReadableDatabase().rawQuery("SELECT COUNT(*) FROM admins WHERE " + condition, args)) {
            return c.moveToFirst() ? c.getInt(0) : 0;
        }
    }

    private static Admin lire(Cursor c) {
        Admin a = new Admin();
        a.id = c.getLong(c.getColumnIndexOrThrow("id"));
        a.identifiant = c.getString(c.getColumnIndexOrThrow("identifiant"));
        a.email = c.getString(c.getColumnIndexOrThrow("email"));
        a.nomComplet = c.getString(c.getColumnIndexOrThrow("nom_complet"));
        a.role = c.getString(c.getColumnIndexOrThrow("role"));
        a.hotel = c.getInt(c.getColumnIndexOrThrow("hotel"));
        a.creeLe = c.getString(c.getColumnIndexOrThrow("cree_le"));
        return a;
    }
}
