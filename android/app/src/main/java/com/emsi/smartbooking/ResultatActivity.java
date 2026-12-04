/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : ResultatActivity.java
 * Responsable : MAAROUF Qamar
 * Rôle        : Écran 4 - probabilité calculée par le modèle, niveau de risque, recommandation,
 *               résumé et enregistrement de la réservation
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TableLayout;
import android.widget.TextView;
import android.widget.Toast;

import com.emsi.smartbooking.data.ReservationRepository;
import com.emsi.smartbooking.ui.AnneauView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

public class ResultatActivity extends BaseActivity {

    private Reservation r;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (!session.estOuverte()) return;
        setContentView(R.layout.activity_resultat);
        installerToolbar(getString(R.string.resultat_titre), getString(R.string.app_name), true);

        // Relit la réservation (getStringExtra, getIntExtra, getBooleanExtra...) et applique le modèle
        r = Reservation.depuisIntent(getIntent());
        String niveau = r.niveau();

        ((TextView) findViewById(R.id.tvClient)).setText(r.nomClient);
        ((TextView) findViewById(R.id.tvHotelDate)).setText(Reservation.HOTELS[r.hotel] + " · arrivée le " + r.dateArrivee);
        ((AnneauView) findViewById(R.id.anneau)).setValeur(r.probabilite, Risque.couleur(niveau), savedInstanceState == null);
        Ui.badge(findViewById(R.id.tvRisque), Risque.badge(niveau), Risque.couleur(niveau), Risque.fond(niveau));
        ((TextView) findViewById(R.id.tvRecommandation)).setText(Risque.recommandation(niveau));
        ((TextView) findViewById(R.id.tvRaisonsHausse)).setText(Modele.principalesRaisons(r, true));
        ((TextView) findViewById(R.id.tvRaisonsBaisse)).setText(Modele.principalesRaisons(r, false));

        TableLayout table = findViewById(R.id.tableResume);
        ligne(table, "Hôtel", Reservation.HOTELS[r.hotel]);
        ligne(table, "Date d'arrivée", r.dateArrivee + " (dans " + r.delai + " j)");
        ligne(table, "Nuits en semaine", String.valueOf(r.nuitsSemaine));
        ligne(table, "Nuits de week-end", String.valueOf(r.nuitsWeekend));
        ligne(table, "Adultes", String.valueOf(r.adultes));
        ligne(table, "Enfants", String.valueOf(r.enfants));
        ligne(table, "Prix moyen / nuit", Math.round(r.prix) + " €");
        ligne(table, "Dépôt", Reservation.DEPOTS[r.depot]);
        ligne(table, "Segment", Reservation.SEGMENTS[r.segment]);
        ligne(table, "Pays", Reservation.PAYS[r.pays]);
        ligne(table, "Demandes spéciales", String.valueOf(r.demandes));
        ligne(table, "Client fidèle", r.clientFidele ? "Oui" : "Non");
        ligne(table, "Déjà annulé", r.dejaAnnule ? "Oui" : "Non");
        ligne(table, "Parking", r.parking ? "Oui" : "Non");

        findViewById(R.id.btnEnregistrer).setOnClickListener(v -> confirmerEnregistrement());
        findViewById(R.id.btnModifier).setOnClickListener(v -> finish());   // retour au formulaire rempli
        findViewById(R.id.btnNouvelle).setOnClickListener(v -> {
            Intent i = new Intent(this, PredictionActivity.class);
            i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
            startActivity(i);
            finish();
        });
    }

    private void confirmerEnregistrement() {
        new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.resultat_confirmer_titre)
                .setMessage(getString(R.string.resultat_confirmer_message, r.nomClient, r.pourcentage()))
                .setNegativeButton(R.string.annuler, null)
                .setPositiveButton(R.string.enregistrer, (d, w) -> {
                    r.statut = Statut.EN_ATTENTE;
                    long id = new ReservationRepository(this).enregistrer(r);   // réservation + prédiction
                    r.id = (int) id;
                    Toast.makeText(this, getString(R.string.resultat_enregistree, r.numero()), Toast.LENGTH_LONG).show();
                    Intent i = new Intent(this, ReservationsActivity.class);
                    i.putExtra(ReservationsActivity.EXTRA_NOUVELLE, (int) id);
                    i.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP);
                    startActivity(i);
                    finish();
                })
                .show();
    }

    private void ligne(TableLayout table, String libelle, String valeur) {
        Ui.ligne(table, libelle, valeur);
    }
}
