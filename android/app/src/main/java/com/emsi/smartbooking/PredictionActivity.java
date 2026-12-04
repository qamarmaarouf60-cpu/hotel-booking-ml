/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : PredictionActivity.java
 * Responsable : MAAROUF Qamar
 * Rôle        : F3 - formulaire de saisie d'une réservation avant la prédiction
 */
package com.emsi.smartbooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Calendar;
import java.util.Locale;

public class PredictionActivity extends AppCompatActivity {

    private EditText etNom, etNuitsSemaine, etNuitsWeekend, etAdultes, etEnfants, etPrix;
    private Spinner spHotel, spSegment, spPays, spDemandes;
    private RadioGroup rgDepot;
    private CheckBox cbFidele, cbParking, cbDejaAnnule;
    private Button btnDate;

    // Date d'arrivée choisie (-1 = pas encore choisie)
    private int annee = -1, mois, jour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_prediction);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        etNom = findViewById(R.id.etNom);
        etNuitsSemaine = findViewById(R.id.etNuitsSemaine);
        etNuitsWeekend = findViewById(R.id.etNuitsWeekend);
        etAdultes = findViewById(R.id.etAdultes);
        etEnfants = findViewById(R.id.etEnfants);
        etPrix = findViewById(R.id.etPrix);
        spHotel = findViewById(R.id.spHotel);
        spSegment = findViewById(R.id.spSegment);
        spPays = findViewById(R.id.spPays);
        spDemandes = findViewById(R.id.spDemandes);
        rgDepot = findViewById(R.id.rgDepot);
        cbFidele = findViewById(R.id.cbFidele);
        cbParking = findViewById(R.id.cbParking);
        cbDejaAnnule = findViewById(R.id.cbDejaAnnule);
        btnDate = findViewById(R.id.btnDate);

        remplir(spHotel, Reservation.HOTELS);
        remplir(spSegment, Reservation.SEGMENTS);
        remplir(spPays, Reservation.PAYS);
        remplir(spDemandes, Reservation.DEMANDES);

        // Hôtel choisi sur le tableau de bord (1 = City, 2 = Resort, 0 = tous)
        int hotel = getIntent().getIntExtra(DashboardActivity.EXTRA_HOTEL, 0);
        spHotel.setSelection(hotel == 2 ? 1 : 0);

        btnDate.setOnClickListener(v -> choisirDate());
        Button btnPredire = findViewById(R.id.btnPredire);
        btnPredire.setOnClickListener(v -> predire());
    }

    private void remplir(Spinner spinner, String[] valeurs) {
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, valeurs);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);
    }

    /** DatePickerDialog : on ne peut pas choisir une date passée. */
    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dialog = new DatePickerDialog(this, (view, a, m, j) -> {
            annee = a;
            mois = m;
            jour = j;
            btnDate.setText(String.format(Locale.FRANCE, "%02d/%02d/%d", j, m + 1, a));
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dialog.getDatePicker().setMinDate(c.getTimeInMillis());
        dialog.show();
    }

    private void predire() {
        // 1. Contrôle des champs
        String nom = etNom.getText().toString().trim();
        if (nom.isEmpty()) {
            etNom.setError(getString(R.string.prediction_erreur_nom));
            return;
        }
        if (annee == -1) {
            Toast.makeText(this, R.string.prediction_erreur_date, Toast.LENGTH_SHORT).show();
            return;
        }
        Reservation r = new Reservation();
        try {
            r.nuitsSemaine = Integer.parseInt(etNuitsSemaine.getText().toString());
            r.nuitsWeekend = Integer.parseInt(etNuitsWeekend.getText().toString());
            r.adultes = Integer.parseInt(etAdultes.getText().toString());
            r.enfants = Integer.parseInt(etEnfants.getText().toString());
            r.prix = Double.parseDouble(etPrix.getText().toString());
        } catch (NumberFormatException e) {
            // champ vide, ou un prix écrit "." par exemple
            Toast.makeText(this, R.string.prediction_erreur_nombre, Toast.LENGTH_SHORT).show();
            return;
        }
        if (r.nuits() == 0) {
            Toast.makeText(this, R.string.prediction_erreur_nuits, Toast.LENGTH_SHORT).show();
            return;
        }
        if (r.adultes + r.enfants == 0) {
            Toast.makeText(this, R.string.prediction_erreur_personnes, Toast.LENGTH_SHORT).show();
            return;
        }

        // 2. Les autres informations
        r.nomClient = nom;
        r.hotel = spHotel.getSelectedItemPosition();
        r.dateArrivee = btnDate.getText().toString();
        r.mois = mois;
        r.delai = joursAvant(annee, mois, jour);
        int idDepot = rgDepot.getCheckedRadioButtonId();
        r.depot = idDepot == R.id.rbNonRemboursable ? 1 : idDepot == R.id.rbRemboursable ? 2 : 0;
        r.segment = spSegment.getSelectedItemPosition();
        r.pays = spPays.getSelectedItemPosition();
        r.demandes = spDemandes.getSelectedItemPosition();
        r.clientFidele = cbFidele.isChecked();
        r.parking = cbParking.isChecked();
        r.dejaAnnule = cbDejaAnnule.isChecked();

        // 3. Ouvrir le résultat avec toutes les données (plusieurs putExtra)
        Intent intent = new Intent(PredictionActivity.this, ResultatActivity.class);
        r.versIntent(intent);
        startActivity(intent);
    }

    /** Nombre de jours entre aujourd'hui et la date d'arrivée (le « lead_time » du dataset). */
    private int joursAvant(int a, int m, int j) {
        Calendar aujourdhui = Calendar.getInstance();
        Calendar arrivee = Calendar.getInstance();
        arrivee.set(a, m, j);
        long ms = arrivee.getTimeInMillis() - aujourdhui.getTimeInMillis();
        return (int) Math.max(0, Math.round(ms / 86400000.0));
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
        return DashboardActivity.gererMenu(this, item, spHotel.getSelectedItemPosition() + 1)
                || super.onOptionsItemSelected(item);
    }
}
