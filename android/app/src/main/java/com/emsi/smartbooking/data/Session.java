/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : data/Session.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : l'administrateur connecté (SharedPreferences) et « Se souvenir de moi »
 */
package com.emsi.smartbooking.data;

import android.content.Context;
import android.content.SharedPreferences;

public class Session {

    private static final String FICHIER = "session_smartbooking";
    private final SharedPreferences prefs;

    public Session(Context contexte) {
        prefs = contexte.getApplicationContext().getSharedPreferences(FICHIER, Context.MODE_PRIVATE);
    }

    public void ouvrir(Admin a) {
        prefs.edit()
                .putLong("id", a.id)
                .putString("nom", a.nomComplet)
                .putString("identifiant", a.identifiant)
                .putString("email", a.email)
                .putString("role", a.role)
                .putInt("hotel", a.hotel)
                .apply();
    }

    public void fermer() {
        prefs.edit().remove("id").remove("nom").remove("identifiant").remove("email")
                .remove("role").remove("hotel").apply();
    }

    public boolean estOuverte() {
        return prefs.getLong("id", -1) != -1;
    }

    public Admin admin() {
        Admin a = new Admin();
        a.id = prefs.getLong("id", -1);
        a.nomComplet = prefs.getString("nom", "");
        a.identifiant = prefs.getString("identifiant", "");
        a.email = prefs.getString("email", "");
        a.role = prefs.getString("role", "");
        a.hotel = prefs.getInt("hotel", 0);
        return a;
    }

    public void memoriser(String identifiant) {
        prefs.edit().putString("memorise", identifiant).apply();
    }

    public void oublier() {
        prefs.edit().remove("memorise").apply();
    }

    public String identifiantMemorise() {
        return prefs.getString("memorise", "");
    }
}
