/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : DetailReservationActivity.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : F6 - détail d'une réservation, changement de statut, rappel téléphonique
 */
package com.emsi.smartbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.Calendar;
import java.util.Locale;

public class DetailReservationActivity extends AppCompatActivity {

    private Reservation r;
    private TextView tvStatut, tvRappel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail_reservation);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Réservation choisie dans la liste (booking_id)
        int id = getIntent().getIntExtra(ResultatActivity.EXTRA_BOOKING_ID, -1);
        r = DonneesFictives.trouver(id);
        if (r == null) {          // réservation supprimée entre-temps
            finish();
            return;
        }
        toolbar.setSubtitle(getString(R.string.detail_numero, r.id));

        // Remplir le TableLayout
        texte(R.id.tvValClient, r.nomClient);
        texte(R.id.tvValHotel, Reservation.HOTELS[r.hotel]);
        texte(R.id.tvValDate, r.dateArrivee);
        texte(R.id.tvValDelai, r.delai + " jours avant l'arrivée");
        texte(R.id.tvValNuits, r.nuitsWeekend + " week-end + " + r.nuitsSemaine + " semaine");
        texte(R.id.tvValClients, r.adultes + " adulte(s), " + r.enfants + " enfant(s)");
        texte(R.id.tvValPrix, String.format(Locale.FRANCE, "%.0f € / nuit", r.prix));
        texte(R.id.tvValDepot, Reservation.DEPOTS[r.depot]);
        texte(R.id.tvValSegment, Reservation.SEGMENTS[r.segment]);
        texte(R.id.tvValPays, Reservation.PAYS[r.pays]);
        texte(R.id.tvValProfil, (r.clientFidele ? "fidèle" : "nouveau client")
                + (r.dejaAnnule ? ", a déjà annulé" : "") + (r.parking ? ", parking" : ""));
        texte(R.id.tvValProba, r.pourcentage() + " %");
        TextView tvNiveau = findViewById(R.id.tvValNiveau);
        tvNiveau.setText(r.niveau());
        tvNiveau.setTextColor(ContextCompat.getColor(this, r.niveau().equals("Élevé") ? R.color.risque_eleve
                : r.niveau().equals("Moyen") ? R.color.risque_moyen : R.color.risque_faible));
        tvStatut = findViewById(R.id.tvValStatut);
        tvRappel = findViewById(R.id.tvValRappel);
        afficherStatutEtRappel();

        // Boutons
        Button btnConfirmer = findViewById(R.id.btnConfirmer);
        Button btnAnnuler = findViewById(R.id.btnAnnuler);
        Button btnRappel = findViewById(R.id.btnRappel);
        Button btnRetour = findViewById(R.id.btnRetour);
        btnConfirmer.setOnClickListener(v -> changerStatut(Reservation.CONFIRMEE));
        btnAnnuler.setOnClickListener(v -> changerStatut(Reservation.ANNULEE));
        btnRappel.setOnClickListener(v -> planifierRappel());
        btnRetour.setOnClickListener(v -> finish());
    }

    private void texte(int id, String valeur) {
        ((TextView) findViewById(id)).setText(valeur);
    }

    private void afficherStatutEtRappel() {
        tvStatut.setText(r.statut);
        tvRappel.setText(r.rappel.isEmpty() ? getString(R.string.detail_aucun_rappel) : r.rappel);
    }

    private void changerStatut(String statut) {
        r.statut = statut;   // la liste sera actualisée dans onResume() de ReservationsActivity
        afficherStatutEtRappel();
        Toast.makeText(this, getString(R.string.detail_statut_change, statut), Toast.LENGTH_SHORT).show();
    }

    /** DatePickerDialog puis TimePickerDialog pour planifier l'appel du client. */
    private void planifierRappel() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog dateDialog = new DatePickerDialog(this, (view, annee, mois, jour) -> {
            TimePickerDialog heureDialog = new TimePickerDialog(this, (v, heure, minute) -> {
                r.rappel = String.format(Locale.FRANCE, "Appeler le %02d/%02d/%d à %02dh%02d",
                        jour, mois + 1, annee, heure, minute);
                afficherStatutEtRappel();
                Toast.makeText(this, R.string.detail_rappel_ok, Toast.LENGTH_SHORT).show();
            }, 10, 0, true);
            heureDialog.show();
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        dateDialog.getDatePicker().setMinDate(c.getTimeInMillis());
        dateDialog.show();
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
        return DashboardActivity.gererMenu(this, item, r.hotel + 1) || super.onOptionsItemSelected(item);
    }
}
