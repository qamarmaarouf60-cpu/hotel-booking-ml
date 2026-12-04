/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : DashboardActivity.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : F2 - tableau de bord (indicateurs par hôtel, accès aux écrans, menu d'options)
 */
package com.emsi.smartbooking;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.ArrayList;
import java.util.Locale;

public class DashboardActivity extends AppCompatActivity {

    public static final String EXTRA_HOTEL = "hotel";      // 0 = tous, 1 = City, 2 = Resort
    public static final String EXTRA_RISQUE = "risque";    // "Tous", "Faible", "Moyen", "Élevé"
    public static final String[] CHOIX_HOTELS = {"Tous les hôtels", "City Hotel (Lisbonne)", "Resort Hotel (Faro)"};

    private Spinner spHotel;
    private TextView tvNbReservations, tvTaux, tvNbRisque, tvDetail;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_dashboard);

        // Toolbar avec le nom de l'utilisateur reçu de LoginActivity
        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        String username = getIntent().getStringExtra(LoginActivity.EXTRA_USERNAME);
        toolbar.setSubtitle(getString(R.string.dashboard_bonjour, username == null ? "" : username));

        spHotel = findViewById(R.id.spHotel);
        tvNbReservations = findViewById(R.id.tvNbReservations);
        tvTaux = findViewById(R.id.tvTaux);
        tvNbRisque = findViewById(R.id.tvNbRisque);
        tvDetail = findViewById(R.id.tvDetail);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, CHOIX_HOTELS);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spHotel.setAdapter(adapter);
        spHotel.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                afficherIndicateurs();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        Button btnPrediction = findViewById(R.id.btnPrediction);
        Button btnReservations = findViewById(R.id.btnReservations);
        LinearLayout carteRisque = findViewById(R.id.carteRisque);

        btnPrediction.setOnClickListener(v -> {
            Intent intent = new Intent(DashboardActivity.this, PredictionActivity.class);
            intent.putExtra(EXTRA_HOTEL, spHotel.getSelectedItemPosition());
            startActivity(intent);
        });
        btnReservations.setOnClickListener(v -> ouvrirReservations("Tous"));
        carteRisque.setOnClickListener(v -> ouvrirReservations("Élevé"));
    }

    private void ouvrirReservations(String risque) {
        Intent intent = new Intent(DashboardActivity.this, ReservationsActivity.class);
        intent.putExtra(EXTRA_HOTEL, spHotel.getSelectedItemPosition());
        intent.putExtra(EXTRA_RISQUE, risque);
        startActivity(intent);
    }

    /** Au retour sur le tableau de bord, les chiffres sont recalculés (réservation ajoutée, supprimée…). */
    @Override
    protected void onResume() {
        super.onResume();
        afficherIndicateurs();
    }

    private void afficherIndicateurs() {
        ArrayList<Reservation> liste = DonneesFictives.filtrer(spHotel.getSelectedItemPosition(), "Tous");
        int actives = 0, risqueEleve = 0, confirmees = 0, annulees = 0;
        double sommeProba = 0;
        for (Reservation r : liste) {
            if (r.statut.equals(Reservation.ANNULEE)) {
                annulees++;
                continue;
            }
            if (r.statut.equals(Reservation.CONFIRMEE)) confirmees++;
            actives++;
            sommeProba += r.probabilite;
            if (r.niveau().equals("Élevé")) risqueEleve++;
        }
        double taux = actives == 0 ? 0 : sommeProba / actives * 100;
        tvNbReservations.setText(String.valueOf(liste.size()));
        tvTaux.setText(String.format(Locale.FRANCE, "%.0f %%", taux));
        tvNbRisque.setText(String.valueOf(risqueEleve));
        tvDetail.setText(getString(R.string.dashboard_detail, actives - confirmees, confirmees, annulees));
    }

    // ---------- Menu d'options (utilisé aussi par les autres écrans) ----------

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        return gererMenu(this, item, spHotel.getSelectedItemPosition()) || super.onOptionsItemSelected(item);
    }

    /** Statistiques, À propos et Déconnexion : le même comportement sur tous les écrans. */
    public static boolean gererMenu(Activity activite, MenuItem item, int hotel) {
        int id = item.getItemId();
        if (id == R.id.menu_statistiques) {
            Intent intent = new Intent(activite, StatistiquesActivity.class);
            intent.putExtra(EXTRA_HOTEL, hotel);
            activite.startActivity(intent);
            return true;
        }
        if (id == R.id.menu_a_propos) {
            new AlertDialog.Builder(activite)
                    .setTitle(R.string.a_propos_titre)
                    .setMessage(activite.getString(R.string.a_propos_texte,
                            String.format(Locale.FRANCE, "%.0f", Modele.PRECISION)))
                    .setPositiveButton(R.string.ok, null)
                    .show();
            return true;
        }
        if (id == R.id.menu_deconnexion) {
            new AlertDialog.Builder(activite)
                    .setTitle(R.string.deconnexion_titre)
                    .setMessage(R.string.deconnexion_question)
                    .setPositiveButton(R.string.oui, (dialog, which) -> {
                        Intent intent = new Intent(activite, LoginActivity.class);
                        // vider la pile d'activités : Retour ne ramène pas dans l'application
                        intent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        activite.startActivity(intent);
                    })
                    .setNegativeButton(R.string.non, null)
                    .show();
            return true;
        }
        return false;
    }
}
