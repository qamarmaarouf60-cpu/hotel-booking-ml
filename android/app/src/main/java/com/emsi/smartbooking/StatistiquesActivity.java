/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : StatistiquesActivity.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : F7 - tableau mensuel par hôtel et par année (réservations, annulations, météo)
 */
package com.emsi.smartbooking;

import android.os.Bundle;
import android.view.Gravity;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.Locale;

public class StatistiquesActivity extends AppCompatActivity {

    private static final String[] MOIS_COURTS = {"Janv.", "Févr.", "Mars", "Avr.", "Mai", "Juin",
            "Juil.", "Août", "Sept.", "Oct.", "Nov.", "Déc."};

    private Spinner spHotel, spAnnee;
    private TableLayout tableMois;
    private TextView tvTotal;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_statistiques);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);   // flèche retour

        spHotel = findViewById(R.id.spHotelStats);
        spAnnee = findViewById(R.id.spAnnee);
        tableMois = findViewById(R.id.tableMois);
        tvTotal = findViewById(R.id.tvTotal);

        remplir(spHotel, Reservation.HOTELS);
        remplir(spAnnee, DonneesFictives.ANNEES);

        // Hôtel choisi sur le tableau de bord (0 = tous : on montre le City Hotel)
        int hotel = getIntent().getIntExtra(DashboardActivity.EXTRA_HOTEL, 0);
        spHotel.setSelection(hotel == 2 ? 1 : 0);
        spAnnee.setSelection(1);   // 2016 : la seule année complète

        AdapterView.OnItemSelectedListener ecouteur = new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                afficherTableau();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        };
        spHotel.setOnItemSelectedListener(ecouteur);
        spAnnee.setOnItemSelectedListener(ecouteur);
    }

    private void remplir(Spinner spinner, String[] valeurs) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, valeurs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /** Construit une ligne (TableRow) par mois sous la ligne d'en-tête écrite dans le XML. */
    private void afficherTableau() {
        // on garde seulement la ligne d'en-tête (la première)
        tableMois.removeViews(1, tableMois.getChildCount() - 1);

        String[] mois = DonneesFictives.STATS[spHotel.getSelectedItemPosition()][spAnnee.getSelectedItemPosition()];
        int totalReservations = 0, totalAnnulations = 0;

        for (int m = 0; m < 12; m++) {
            String[] v = mois[m].split(",");
            int reservations = Integer.parseInt(v[0]);
            int annulations = Integer.parseInt(v[1]);

            TableRow ligne = new TableRow(this);
            if (m % 2 == 1) ligne.setBackgroundColor(ContextCompat.getColor(this, R.color.fond_ligne));
            ligne.addView(cellule(MOIS_COURTS[m], Gravity.START));
            if (reservations == 0) {
                for (int i = 0; i < 5; i++) ligne.addView(cellule("—", Gravity.CENTER));
            } else {
                double taux = 100.0 * annulations / reservations;
                ligne.addView(cellule(String.valueOf(reservations), Gravity.END));
                ligne.addView(cellule(String.valueOf(annulations), Gravity.END));
                TextView tvTaux = cellule(String.format(Locale.FRANCE, "%.0f %%", taux), Gravity.END);
                tvTaux.setTextColor(ContextCompat.getColor(this,
                        taux >= 40 ? R.color.risque_eleve : taux >= 30 ? R.color.risque_moyen : R.color.risque_faible));
                ligne.addView(tvTaux);
                ligne.addView(cellule(v[2].replace('.', ',') + " °C", Gravity.END));
                ligne.addView(cellule(v[3] + " %", Gravity.END));
                totalReservations += reservations;
                totalAnnulations += annulations;
            }
            tableMois.addView(ligne);
        }

        if (totalReservations == 0) {
            tvTotal.setText("");
        } else {
            tvTotal.setText(getString(R.string.stats_total, totalReservations, totalAnnulations,
                    String.format(Locale.FRANCE, "%.1f", 100.0 * totalAnnulations / totalReservations)));
        }
    }

    private TextView cellule(String texte, int gravite) {
        TextView tv = new TextView(this);
        tv.setText(texte);
        tv.setGravity(gravite);
        tv.setTextSize(14);
        tv.setTextColor(ContextCompat.getColor(this, R.color.texte));
        int marge = (int) (6 * getResources().getDisplayMetrics().density);
        tv.setPadding(marge, marge, marge, marge);
        return tv;
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_dashboard, menu);
        menu.findItem(R.id.menu_statistiques).setVisible(false);   // on y est déjà
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            finish();
            return true;
        }
        return DashboardActivity.gererMenu(this, item, spHotel.getSelectedItemPosition() + 1)
                || super.onOptionsItemSelected(item);
    }
}
