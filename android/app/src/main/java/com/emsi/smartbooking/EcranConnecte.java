/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : EcranConnecte.java (classe mère, pas une activité déclarée : elle est abstraite)
 * Responsable : CHEIKH Mahmoud
 * Rôle        : code commun aux écrans connectés : vérification de la session,
 *               Toolbar, menu (Tableau de bord, Statistiques, À propos, Déconnexion)
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.smartbooking.data.Session;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public abstract class EcranConnecte extends AppCompatActivity {

    protected Session session;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        session = new Session(this);
        if (!session.estOuverte()) {        // pas connecté : retour à la connexion
            allerAuLogin();
        }
    }

    /** Toolbar bleu nuit ; retour = flèche (sauf sur le tableau de bord). */
    protected void installerToolbar(String titre, String sousTitre, boolean retour) {
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(titre);
            getSupportActionBar().setSubtitle(sousTitre);
            getSupportActionBar().setDisplayHomeAsUpEnabled(retour);
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        boolean tableauDeBord = this instanceof DashboardActivity;
        menu.findItem(R.id.menu_dashboard).setVisible(!tableauDeBord);
        menu.findItem(R.id.menu_notifications).setVisible(tableauDeBord);
        menu.findItem(R.id.menu_profil).setVisible(tableauDeBord);
        if (this instanceof StatistiquesActivity) menu.findItem(R.id.menu_statistiques).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int id = item.getItemId();
        if (id == android.R.id.home) {
            getOnBackPressedDispatcher().onBackPressed();
            return true;
        }
        if (id == R.id.menu_dashboard) {
            Intent i = new Intent(this, DashboardActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(i);
            return true;
        }
        if (id == R.id.menu_statistiques) {
            Intent i = new Intent(this, StatistiquesActivity.class);
            i.putExtra(DashboardActivity.EXTRA_HOTEL, hotelChoisi());   // putExtra("hotel")
            startActivity(i);
            return true;
        }
        if (id == R.id.menu_a_propos) {
            new MaterialAlertDialogBuilder(this)
                    .setTitle(R.string.a_propos_titre)
                    .setMessage(R.string.a_propos_texte)
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        if (id == R.id.menu_deconnexion) {
            confirmerDeconnexion();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    /** Hôtel à transmettre aux Statistiques (0 = tous) ; le tableau de bord donne celui de son Spinner. */
    protected int hotelChoisi() {
        return 0;
    }

    protected void confirmerDeconnexion() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.deconnexion_titre)
                .setMessage(R.string.deconnexion_message)
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.deconnexion, (d, w) -> {
                    session.fermer();
                    allerAuLogin();
                })
                .show();
    }

    private void allerAuLogin() {
        Intent i = new Intent(this, LoginActivity.class);
        i.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(i);
        finish();
    }
}
