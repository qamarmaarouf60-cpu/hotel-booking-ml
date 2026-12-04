/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : ResultatActivity.java
 * Responsable : MAAROUF Qamar
 * Rôle        : F4 - probabilité d'annulation, badge de risque, recommandation et enregistrement
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.graphics.drawable.GradientDrawable;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class ResultatActivity extends AppCompatActivity {

    public static final String EXTRA_BOOKING_ID = "booking_id";

    private Reservation reservation;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_resultat);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // 1. Relire la réservation envoyée par PredictionActivity (la probabilité est calculée par le Modele)
        reservation = Reservation.depuisIntent(getIntent());
        String niveau = reservation.niveau();

        int couleur;
        String conseil;
        if (niveau.equals("Faible")) {
            couleur = ContextCompat.getColor(this, R.color.risque_faible);
            conseil = getString(R.string.conseil_faible);
        } else if (niveau.equals("Moyen")) {
            couleur = ContextCompat.getColor(this, R.color.risque_moyen);
            conseil = getString(R.string.conseil_moyen);
        } else {
            couleur = ContextCompat.getColor(this, R.color.risque_eleve);
            conseil = getString(R.string.conseil_eleve);
        }

        // 2. Le badge : un FrameLayout avec le rond coloré (shape) dessous et le pourcentage au-dessus
        View rond = findViewById(R.id.rondBadge);
        GradientDrawable forme = (GradientDrawable) rond.getBackground().mutate();   // mutate : seulement ce rond
        int epaisseur = (int) (10 * getResources().getDisplayMetrics().density);     // 10dp en pixels
        forme.setStroke(epaisseur, couleur);   // le contour prend la couleur du risque
        TextView tvPourcentage = findViewById(R.id.tvPourcentage);
        tvPourcentage.setTextColor(couleur);
        int p = reservation.pourcentage();
        tvPourcentage.setText(p < 1 ? "< 1 %" : p > 99 ? "> 99 %" : p + " %");

        TextView tvClient = findViewById(R.id.tvClient);
        TextView tvNiveau = findViewById(R.id.tvNiveau);
        TextView tvSejour = findViewById(R.id.tvSejour);
        TextView tvConseil = findViewById(R.id.tvConseil);
        TextView tvHausse = findViewById(R.id.tvRaisonsHausse);
        TextView tvBaisse = findViewById(R.id.tvRaisonsBaisse);

        tvClient.setText(reservation.nomClient);
        tvNiveau.setText(getString(R.string.resultat_niveau, niveau.toLowerCase(Locale.FRANCE)));
        tvNiveau.setTextColor(couleur);
        tvSejour.setText(getString(R.string.resultat_sejour, Reservation.HOTELS[reservation.hotel],
                reservation.dateArrivee, reservation.nuits(), reservation.delai));
        tvConseil.setText(conseil);
        tvHausse.setText(Modele.principalesRaisons(reservation, true));
        tvBaisse.setText(Modele.principalesRaisons(reservation, false));

        // 3. Boutons
        Button btnEnregistrer = findViewById(R.id.btnEnregistrer);
        Button btnNouvelleSaisie = findViewById(R.id.btnNouvelleSaisie);
        btnEnregistrer.setOnClickListener(v -> confirmerEnregistrement());
        btnNouvelleSaisie.setOnClickListener(v -> finish());   // retour au formulaire
    }

    /** AlertDialog de confirmation, puis ouverture de la liste des réservations. */
    private void confirmerEnregistrement() {
        new AlertDialog.Builder(this)
                .setTitle(R.string.resultat_enregistrer_titre)
                .setMessage(getString(R.string.resultat_enregistrer_question, reservation.nomClient))
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    int id = DonneesFictives.ajouter(reservation);
                    Intent intent = new Intent(ResultatActivity.this, ReservationsActivity.class);
                    intent.putExtra(EXTRA_BOOKING_ID, id);
                    startActivity(intent);
                    finish();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return DashboardActivity.gererMenu(this, item, reservation.hotel + 1) || super.onOptionsItemSelected(item);
    }
}
