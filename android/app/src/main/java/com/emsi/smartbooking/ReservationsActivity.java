/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : ReservationsActivity.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : F5 - liste des réservations, filtre par risque, PopupMenu, cycle de vie
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.ListView;
import android.widget.PopupMenu;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.content.ContextCompat;

import java.util.ArrayList;

public class ReservationsActivity extends AppCompatActivity {

    private static final String TAG = "CYCLE_RESERVATIONS";
    private static final String[] FILTRES = {"Tous", "Faible", "Moyen", "Élevé"};

    private final ArrayList<Reservation> affichees = new ArrayList<>();
    private ArrayAdapter<Reservation> adapter;
    private Spinner spFiltre;
    private TextView tvCompteur;
    private int hotel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reservations);
        Log.d(TAG, "onCreate");

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);

        // Données reçues du tableau de bord
        hotel = getIntent().getIntExtra(DashboardActivity.EXTRA_HOTEL, 0);
        String risque = getIntent().getStringExtra(DashboardActivity.EXTRA_RISQUE);
        toolbar.setSubtitle(DashboardActivity.CHOIX_HOTELS[hotel]);

        tvCompteur = findViewById(R.id.tvCompteur);
        spFiltre = findViewById(R.id.spFiltre);
        ListView listReservations = findViewById(R.id.listReservations);
        listReservations.setEmptyView(findViewById(R.id.tvVide));

        // Spinner du filtre par niveau de risque
        ArrayAdapter<String> adapterFiltre = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, FILTRES);
        adapterFiltre.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spFiltre.setAdapter(adapterFiltre);
        if (savedInstanceState == null && risque != null) {
            for (int i = 0; i < FILTRES.length; i++) {
                if (FILTRES[i].equals(risque)) spFiltre.setSelection(i);
            }
        }
        spFiltre.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                actualiser();
            }

            @Override
            public void onNothingSelected(AdapterView<?> parent) {
            }
        });

        // ListView + ArrayAdapter : deux lignes par réservation (simple_list_item_2)
        adapter = new ArrayAdapter<Reservation>(this, android.R.layout.simple_list_item_2, android.R.id.text1, affichees) {
            @Override
            public View getView(int position, View convertView, ViewGroup parent) {
                View ligne = super.getView(position, convertView, parent);
                Reservation r = affichees.get(position);
                TextView text1 = ligne.findViewById(android.R.id.text1);
                TextView text2 = ligne.findViewById(android.R.id.text2);
                text1.setText(getString(R.string.resa_ligne1, r.id, r.nomClient, r.pourcentage()));
                text2.setText(getString(R.string.resa_ligne2, Reservation.HOTELS[r.hotel].split(" \\(")[0],
                        r.dateArrivee, r.niveau().toLowerCase(java.util.Locale.FRANCE), r.statut));
                text1.setTextColor(couleur(r));
                return ligne;
            }
        };
        listReservations.setAdapter(adapter);

        // Clic : ouvrir le détail
        listReservations.setOnItemClickListener((parent, view, position, id) ->
                ouvrirDetail(affichees.get(position)));

        // Appui long : PopupMenu (Voir le détail, Marquer confirmée, Supprimer)
        listReservations.setOnItemLongClickListener((parent, view, position, id) -> {
            afficherPopup(view, affichees.get(position));
            return true;
        });

        // Arrivée depuis ResultatActivity après un enregistrement
        int nouvelId = getIntent().getIntExtra(ResultatActivity.EXTRA_BOOKING_ID, -1);
        if (nouvelId != -1 && savedInstanceState == null) {
            Toast.makeText(this, getString(R.string.resa_ajoutee, nouvelId), Toast.LENGTH_SHORT).show();
        }
    }

    private int couleur(Reservation r) {
        if (r.statut.equals(Reservation.ANNULEE)) return ContextCompat.getColor(this, R.color.texte_secondaire);
        if (r.niveau().equals("Élevé")) return ContextCompat.getColor(this, R.color.risque_eleve);
        if (r.niveau().equals("Moyen")) return ContextCompat.getColor(this, R.color.risque_moyen);
        return ContextCompat.getColor(this, R.color.risque_faible);
    }

    /** Recalcule la liste affichée puis rafraîchit l'écran. */
    private void actualiser() {
        affichees.clear();
        affichees.addAll(DonneesFictives.filtrer(hotel, FILTRES[spFiltre.getSelectedItemPosition()]));
        adapter.notifyDataSetChanged();
        tvCompteur.setText(getString(R.string.resa_compteur, affichees.size()));
    }

    private void ouvrirDetail(Reservation r) {
        Intent intent = new Intent(ReservationsActivity.this, DetailReservationActivity.class);
        intent.putExtra(ResultatActivity.EXTRA_BOOKING_ID, r.id);
        startActivity(intent);
    }

    private void afficherPopup(View ancre, Reservation r) {
        PopupMenu popup = new PopupMenu(this, ancre);
        popup.getMenuInflater().inflate(R.menu.popup_reservation, popup.getMenu());
        popup.setOnMenuItemClickListener(item -> {
            int id = item.getItemId();
            if (id == R.id.popup_detail) {
                ouvrirDetail(r);
            } else if (id == R.id.popup_confirmer) {
                r.statut = Reservation.CONFIRMEE;
                actualiser();
                Toast.makeText(this, getString(R.string.resa_confirmee, r.nomClient), Toast.LENGTH_SHORT).show();
            } else if (id == R.id.popup_supprimer) {
                confirmerSuppression(r);
            }
            return true;
        });
        popup.show();
    }

    private void confirmerSuppression(Reservation r) {
        new AlertDialog.Builder(this)
                .setTitle(R.string.resa_supprimer_titre)
                .setMessage(getString(R.string.resa_supprimer_question, r.id, r.nomClient))
                .setPositiveButton(R.string.oui, (dialog, which) -> {
                    DonneesFictives.supprimer(r.id);
                    actualiser();
                })
                .setNegativeButton(R.string.non, null)
                .show();
    }

    // ---------- Cycle de vie (Logcat, filtre : CYCLE_RESERVATIONS) ----------

    @Override
    protected void onStart() {
        super.onStart();
        Log.d(TAG, "onStart");
    }

    /** Au retour du détail, le statut a pu changer : on actualise la liste. */
    @Override
    protected void onResume() {
        super.onResume();
        Log.d(TAG, "onResume");
        actualiser();
    }

    @Override
    protected void onPause() {
        super.onPause();
        Log.d(TAG, "onPause");
    }

    @Override
    protected void onStop() {
        super.onStop();
        Log.d(TAG, "onStop");
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        Log.d(TAG, "onDestroy");
    }

    // ---------- Menu d'options ----------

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
        return DashboardActivity.gererMenu(this, item, hotel) || super.onOptionsItemSelected(item);
    }
}
