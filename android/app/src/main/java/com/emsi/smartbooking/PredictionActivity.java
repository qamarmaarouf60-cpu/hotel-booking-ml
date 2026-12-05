/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : PredictionActivity.java
 * Responsable : MAAROUF Qamar
 * Rôle        : Écran 3 - formulaire d'une réservation, puis calcul du risque par le modèle ML
 */
package com.emsi.smartbooking;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.Toast;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.Calendar;
import java.util.Locale;

public class PredictionActivity extends EcranConnecte {

    private TextInputLayout tilNom, tilDate, tilNuitsSemaine, tilNuitsWeekend, tilPrix, tilAdultes, tilEnfants;
    private TextInputEditText etNom, etDate, etNuitsSemaine, etNuitsWeekend, etPrix, etAdultes, etEnfants;
    private Spinner spHotel, spDemandes, spSegment, spPays;
    private CheckBox cbFidele, cbDejaAnnule, cbParking;
    private RadioGroup rgDepot;
    private MaterialButton btnPredire;
    private ProgressBar chargement;

    /** Mis à true par le Résultat (« Nouvelle saisie ») : le formulaire est vidé au retour. */
    static boolean viderAuRetour = false;

    // Date d'arrivée choisie (gardée lors de la rotation de l'écran)
    private int annee = -1, mois, jour;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!session.estOuverte()) return;
        setContentView(R.layout.activity_prediction);
        installerToolbar(getString(R.string.prediction_titre), getString(R.string.app_name), true);

        tilNom = findViewById(R.id.tilNom);
        tilDate = findViewById(R.id.tilDate);
        tilNuitsSemaine = findViewById(R.id.tilNuitsSemaine);
        tilNuitsWeekend = findViewById(R.id.tilNuitsWeekend);
        tilPrix = findViewById(R.id.tilPrix);
        tilAdultes = findViewById(R.id.tilAdultes);
        tilEnfants = findViewById(R.id.tilEnfants);
        etNom = findViewById(R.id.etNom);
        etDate = findViewById(R.id.etDate);
        etNuitsSemaine = findViewById(R.id.etNuitsSemaine);
        etNuitsWeekend = findViewById(R.id.etNuitsWeekend);
        etPrix = findViewById(R.id.etPrix);
        etAdultes = findViewById(R.id.etAdultes);
        etEnfants = findViewById(R.id.etEnfants);
        spHotel = findViewById(R.id.spHotel);
        spDemandes = findViewById(R.id.spDemandes);
        spSegment = findViewById(R.id.spSegment);
        spPays = findViewById(R.id.spPays);
        cbFidele = findViewById(R.id.cbFidele);
        cbDejaAnnule = findViewById(R.id.cbDejaAnnule);
        cbParking = findViewById(R.id.cbParking);
        rgDepot = findViewById(R.id.rgDepot);
        btnPredire = findViewById(R.id.btnPredire);
        chargement = findViewById(R.id.chargement);

        // Spinners : mêmes choix et même ordre que les coefficients du Modele
        Ui.remplir(spHotel, Reservation.HOTELS);
        Ui.remplir(spDemandes, Reservation.DEMANDES);
        Ui.remplir(spSegment, Reservation.SEGMENTS);
        Ui.remplir(spPays, Reservation.PAYS);

        // Hôtel choisi sur le tableau de bord (getIntExtra)
        int hotel = getIntent().getIntExtra(DashboardActivity.EXTRA_HOTEL, 0);
        if (savedInstanceState == null && hotel == 2) spHotel.setSelection(1);

        if (savedInstanceState != null) {
            annee = savedInstanceState.getInt("annee", -1);
            mois = savedInstanceState.getInt("mois");
            jour = savedInstanceState.getInt("jour");
        } else {
            etAdultes.setText("2");
            etEnfants.setText("0");
            etNuitsSemaine.setText("2");
            etNuitsWeekend.setText("1");
        }

        Ui.effacerErreurs(this, R.id.tilNom, R.id.tilDate, R.id.tilNuitsSemaine, R.id.tilNuitsWeekend, R.id.tilPrix, R.id.tilAdultes, R.id.tilEnfants);
        etDate.setOnClickListener(v -> choisirDate());
        tilDate.setEndIconOnClickListener(v -> choisirDate());
        btnPredire.setOnClickListener(v -> predire());
    }

    @Override
    protected void onSaveInstanceState(Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt("annee", annee);
        outState.putInt("mois", mois);
        outState.putInt("jour", jour);
    }

    @Override
    protected void onResume() {
        super.onResume();
        attente(false);    // retour depuis « Modifier » : le bouton redevient actif
        if (viderAuRetour) {
            viderAuRetour = false;
            vider();
        }
    }

    /** Remet le formulaire à zéro (après « Nouvelle saisie »). */
    private void vider() {
        etNom.setText("");
        etDate.setText("");
        annee = -1;
        etPrix.setText("");
        etAdultes.setText("2");
        etEnfants.setText("0");
        etNuitsSemaine.setText("2");
        etNuitsWeekend.setText("1");
        spHotel.setSelection(0);
        spDemandes.setSelection(0);
        spSegment.setSelection(0);
        spPays.setSelection(0);
        rgDepot.check(R.id.rbSansDepot);
        cbFidele.setChecked(false);
        cbDejaAnnule.setChecked(false);
        cbParking.setChecked(false);
        etNom.requestFocus();
    }

    private void choisirDate() {
        Calendar c = Calendar.getInstance();
        int a = annee == -1 ? c.get(Calendar.YEAR) : annee;
        int m = annee == -1 ? c.get(Calendar.MONTH) : mois;
        int j = annee == -1 ? c.get(Calendar.DAY_OF_MONTH) : jour;
        DatePickerDialog dialogue = new DatePickerDialog(this, (vue, an, mo, jo) -> {
            annee = an;
            mois = mo;
            jour = jo;
            etDate.setText(String.format(Locale.FRANCE, "%02d/%02d/%04d", jo, mo + 1, an));
            tilDate.setError(null);
        }, a, m, j);
        dialogue.getDatePicker().setMinDate(c.getTimeInMillis() - 1000);   // pas de date passée
        dialogue.show();
    }

    private void predire() {
        boolean ok = true;
        String nom = LoginActivity.texte(etNom);
        ok &= erreur(tilNom, nom.length() < 2 ? getString(R.string.erreur_obligatoire) : null);
        ok &= erreur(tilDate, annee == -1 ? getString(R.string.erreur_date) : null);
        Integer semaine = entier(tilNuitsSemaine, etNuitsSemaine, 0, 60);
        Integer weekend = entier(tilNuitsWeekend, etNuitsWeekend, 0, 30);
        Integer adultes = entier(tilAdultes, etAdultes, 0, 10);
        Integer enfants = entier(tilEnfants, etEnfants, 0, 10);
        ok &= semaine != null && weekend != null && adultes != null && enfants != null;
        if (semaine != null && weekend != null && semaine + weekend == 0) {
            tilNuitsSemaine.setError(getString(R.string.erreur_nuits));
            ok = false;
        }
        if (adultes != null && adultes == 0) {
            tilAdultes.setError(getString(R.string.erreur_adultes));
            ok = false;
        }
        double prix = -1;
        try {
            prix = Double.parseDouble(LoginActivity.texte(etPrix).replace(',', '.'));
        } catch (NumberFormatException ignore) {
            // reste à -1 : erreur affichée juste après
        }
        ok &= erreur(tilPrix, prix < 1 || prix > 1000 ? getString(R.string.erreur_prix) : null);
        if (!ok) {
            Toast.makeText(this, R.string.erreur_formulaire, Toast.LENGTH_SHORT).show();
            return;
        }

        Reservation r = new Reservation();
        r.nomClient = nom;
        r.hotel = spHotel.getSelectedItemPosition();
        r.dateArrivee = LoginActivity.texte(etDate);
        r.mois = mois;
        r.delai = joursAvant(annee, mois, jour);
        r.nuitsSemaine = semaine;
        r.nuitsWeekend = weekend;
        r.adultes = adultes;
        r.enfants = enfants;
        r.prix = prix;
        int idDepot = rgDepot.getCheckedRadioButtonId();
        r.depot = idDepot == R.id.rbNonRemboursable ? 1 : idDepot == R.id.rbRemboursable ? 2 : 0;
        r.segment = spSegment.getSelectedItemPosition();
        r.pays = spPays.getSelectedItemPosition();
        r.demandes = spDemandes.getSelectedItemPosition();
        r.clientFidele = cbFidele.isChecked();
        r.parking = cbParking.isChecked();
        r.dejaAnnule = cbDejaAnnule.isChecked();

        // Bouton désactivé pendant le calcul : pas de double envoi
        attente(true);
        Intent intent = new Intent(this, ResultatActivity.class);
        r.versIntent(intent);           // putExtra de chaque information ; le Résultat appelle le Modele
        startActivity(intent);
    }

    /** Lit un entier entre min et max, sinon affiche l'erreur et renvoie null. */
    private Integer entier(TextInputLayout til, TextInputEditText et, int min, int max) {
        try {
            int v = Integer.parseInt(LoginActivity.texte(et));
            if (v < min || v > max) throw new NumberFormatException();
            til.setError(null);
            return v;
        } catch (NumberFormatException e) {
            til.setError(getString(R.string.erreur_nombre));
            return null;
        }
    }

    private boolean erreur(TextInputLayout til, String message) {
        til.setError(message);
        return message == null;
    }

    private void attente(boolean oui) {
        btnPredire.setEnabled(!oui);
        btnPredire.setText(oui ? "" : getString(R.string.prediction_bouton));
        if (oui) btnPredire.setIcon(null); else btnPredire.setIconResource(R.drawable.ic_insights);
        chargement.setVisibility(oui ? View.VISIBLE : View.GONE);
    }

    /** Nombre de jours entre aujourd'hui et la date d'arrivée (le « lead_time » du dataset). */
    private int joursAvant(int a, int m, int j) {
        Calendar aujourdhui = Calendar.getInstance();
        Calendar arrivee = Calendar.getInstance();
        arrivee.set(a, m, j);
        long ms = arrivee.getTimeInMillis() - aujourdhui.getTimeInMillis();
        return (int) Math.max(0, Math.round(ms / 86400000.0));
    }
}
