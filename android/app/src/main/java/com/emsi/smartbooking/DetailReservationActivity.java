/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : DetailReservationActivity.java
 * Responsable : MOUNTASSIR Ikram
 * Rôle        : Écran 6 - toutes les informations d'une réservation, sa prédiction,
 *               le changement de statut et la planification d'un rappel téléphonique
 */
package com.emsi.smartbooking;

import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.os.Bundle;
import android.view.View;
import android.widget.Spinner;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.emsi.smartbooking.data.BaseDeDonnees;
import com.emsi.smartbooking.data.ReservationRepository;
import com.emsi.smartbooking.ui.AnneauView;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Locale;

public class DetailReservationActivity extends EcranConnecte {

    private ReservationRepository depot;
    private Reservation r;
    private Spinner spStatut;
    private TextInputEditText etDate, etHeure;
    private TextInputLayout tilDate, tilHeure;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!session.estOuverte()) return;
        setContentView(R.layout.activity_detail_reservation);
        installerToolbar(getString(R.string.app_name), null, true);
        depot = new ReservationRepository(this);

        int id = getIntent().getIntExtra(Reservation.EXTRA_ID, -1);   // getIntExtra
        r = depot.trouver(id);
        if (r == null) {
            Toast.makeText(this, R.string.detail_introuvable, Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        spStatut = findViewById(R.id.spStatut);
        etDate = findViewById(R.id.etDateRappel);
        etHeure = findViewById(R.id.etHeureRappel);
        tilDate = findViewById(R.id.tilDateRappel);
        tilHeure = findViewById(R.id.tilHeureRappel);
        Ui.remplir(spStatut, Statut.TOUS);
        if (savedInstanceState == null) spStatut.setSelection(Arrays.asList(Statut.TOUS).indexOf(r.statut));

        afficher();

        etDate.setOnClickListener(v -> choisirDate());
        etHeure.setOnClickListener(v -> choisirHeure());
        findViewById(R.id.btnRappel).setOnClickListener(v -> planifierRappel());
        findViewById(R.id.btnEnregistrerStatut).setOnClickListener(v ->
                changerStatut(Statut.TOUS[spStatut.getSelectedItemPosition()]));
        findViewById(R.id.btnConfirmer).setOnClickListener(v -> changerStatut(Statut.CONFIRMEE));
        findViewById(R.id.btnAnnulerResa).setOnClickListener(v -> changerStatut(Statut.ANNULEE));
        findViewById(R.id.btnRetour).setOnClickListener(v -> finish());
    }

    private void afficher() {
        String niveau = r.niveau();
        ((TextView) findViewById(R.id.tvNumero)).setText("Réservation " + r.numero());
        ((TextView) findViewById(R.id.tvClientHotel)).setText(r.nomClient + " · " + Reservation.HOTELS[r.hotel]);
        Ui.badge(findViewById(R.id.tvRisque), Risque.badge(niveau), Risque.couleur(niveau), Risque.fond(niveau));
        Ui.badgeStatut(findViewById(R.id.tvStatut), r.statut);
        findViewById(R.id.tvDemo).setVisibility(r.demo ? View.VISIBLE : View.GONE);

        ((TextView) findViewById(R.id.tvArrivee)).setText(r.dateArrivee.substring(0, 5));
        ((TextView) findViewById(R.id.tvNuits)).setText(String.valueOf(r.nuits()));
        ((TextView) findViewById(R.id.tvAdultes)).setText(String.valueOf(r.adultes));
        ((TextView) findViewById(R.id.tvEnfants)).setText(String.valueOf(r.enfants));

        ((AnneauView) findViewById(R.id.anneau)).setValeur(r.probabilite, Risque.couleur(niveau), false);
        Ui.badge(findViewById(R.id.tvRisqueGrand), Risque.badge(niveau), Risque.couleur(niveau), Risque.fond(niveau));
        ((TextView) findViewById(R.id.tvRecommandation)).setText(Risque.recommandation(niveau));
        ((TextView) findViewById(R.id.tvModele)).setText("Modèle : " + BaseDeDonnees.VERSION_MODELE
                + (r.demo ? " · réservation de démonstration" : " · enregistrée le " + r.dateCreation));

        TableLayout hotel = findViewById(R.id.tableHotel);
        hotel.removeAllViews();
        Ui.ligne(hotel, "Hôtel", r.hotelCourt());
        Ui.ligne(hotel, "Type", r.hotel == 0 ? "Hôtel urbain" : "Hôtel de vacances (resort)");
        Ui.ligne(hotel, "Ville", r.hotel == 0 ? "Lisbonne, Portugal" : "Algarve (Faro), Portugal");

        TableLayout infos = findViewById(R.id.tableInfos);
        infos.removeAllViews();
        Ui.ligne(infos, "Date d'arrivée", r.dateArrivee);
        Ui.ligne(infos, "Réservée", r.delai + " jours avant");
        Ui.ligne(infos, "Nuits en semaine", String.valueOf(r.nuitsSemaine));
        Ui.ligne(infos, "Nuits de week-end", String.valueOf(r.nuitsWeekend));
        Ui.ligne(infos, "Voyageurs", r.voyageurs());
        Ui.ligne(infos, "Prix moyen / nuit", Math.round(r.prix) + " €");
        Ui.ligne(infos, "Dépôt", Reservation.DEPOTS[r.depot]);
        Ui.ligne(infos, "Segment", Reservation.SEGMENTS[r.segment]);
        Ui.ligne(infos, "Pays", Reservation.PAYS[r.pays]);
        Ui.ligne(infos, "Client fidèle", r.clientFidele ? "Oui" : "Non");
        Ui.ligne(infos, "Demandes spéciales", String.valueOf(r.demandes));
        Ui.ligne(infos, "Parking", r.parking ? "Oui" : "Non");

        afficherRappels();
    }

    private void afficherRappels() {
        ArrayList<String> rappels = depot.rappels(r.id);
        TextView tv = findViewById(R.id.tvRappels);
        tv.setText(rappels.isEmpty() ? getString(R.string.detail_rappels_aucun)
                : "Rappels : " + String.join(" · ", rappels));
    }

    private void changerStatut(String statut) {
        depot.changerStatut(r.id, statut);
        r.statut = statut;
        spStatut.setSelection(Arrays.asList(Statut.TOUS).indexOf(statut));
        Ui.badgeStatut(findViewById(R.id.tvStatut), statut);
        Toast.makeText(this, getString(R.string.statut_modifie, statut), Toast.LENGTH_SHORT).show();
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        DatePickerDialog d = new DatePickerDialog(this, (v, a, m, j) -> {
            etDate.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", j, m + 1, a));
            tilDate.setError(null);
        }, c.get(Calendar.YEAR), c.get(Calendar.MONTH), c.get(Calendar.DAY_OF_MONTH));
        d.getDatePicker().setMinDate(c.getTimeInMillis() - 1000);
        d.show();
    }

    private void choisirHeure() {
        new TimePickerDialog(this, (v, h, m) -> {
            etHeure.setText(String.format(Locale.FRANCE, "%02d:%02d", h, m));
            tilHeure.setError(null);
        }, 10, 30, true).show();
    }

    private void planifierRappel() {
        String date = LoginActivity.texte(etDate);
        String heure = LoginActivity.texte(etHeure);
        tilDate.setError(date.isEmpty() ? getString(R.string.erreur_obligatoire) : null);
        tilHeure.setError(heure.isEmpty() ? getString(R.string.erreur_obligatoire) : null);
        if (date.isEmpty() || heure.isEmpty()) return;
        depot.ajouterRappel(r.id, date, heure);
        Toast.makeText(this, getString(R.string.detail_rappel_ok, date, heure), Toast.LENGTH_LONG).show();
        etDate.setText("");
        etHeure.setText("");
        afficherRappels();
    }
}
