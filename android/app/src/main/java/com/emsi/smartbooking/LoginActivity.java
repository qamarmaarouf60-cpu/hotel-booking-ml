/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : LoginActivity.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : Écran 1 - connexion de l'administrateur (mot de passe vérifié par hachage PBKDF2)
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.widget.CheckBox;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import com.emsi.smartbooking.data.Admin;
import com.emsi.smartbooking.data.AdminRepository;
import com.emsi.smartbooking.data.Session;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_IDENTIFIANT = "identifiant";

    private TextInputLayout tilIdentifiant, tilMotDePasse;
    private TextInputEditText etIdentifiant, etMotDePasse;
    private CheckBox cbSouvenir;
    private MaterialButton btnConnexion;
    private ProgressBar chargement;
    private TextView tvErreur;
    private Session session;

    // Le hachage du mot de passe prend un peu de temps : on le fait hors du fil principal
    private final ExecutorService travail = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        setTheme(R.style.Theme_SmartBooking_Login);
        super.onCreate(savedInstanceState);

        session = new Session(this);
        if (session.estOuverte()) {           // déjà connecté : directement au tableau de bord
            ouvrirTableauDeBord();
            return;
        }
        setContentView(R.layout.activity_login);

        tilIdentifiant = findViewById(R.id.tilIdentifiant);
        tilMotDePasse = findViewById(R.id.tilMotDePasse);
        etIdentifiant = findViewById(R.id.etIdentifiant);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        cbSouvenir = findViewById(R.id.cbSouvenir);
        btnConnexion = findViewById(R.id.btnConnexion);
        chargement = findViewById(R.id.chargement);
        tvErreur = findViewById(R.id.tvErreur);

        String memorise = session.identifiantMemorise();
        if (savedInstanceState == null && !memorise.isEmpty()) {
            etIdentifiant.setText(memorise);
            cbSouvenir.setChecked(true);
        }

        Ui.effacerErreurs(this, R.id.tilIdentifiant, R.id.tilMotDePasse);
        btnConnexion.setOnClickListener(v -> seConnecter());
        etMotDePasse.setOnEditorActionListener((v, action, e) -> {
            if (action == EditorInfo.IME_ACTION_DONE) {
                seConnecter();
                return true;
            }
            return false;
        });
        findViewById(R.id.tvOublie).setOnClickListener(v -> new MaterialAlertDialogBuilder(this)
                .setTitle(R.string.login_oublie_titre)
                .setMessage(R.string.login_oublie_texte)
                .setPositiveButton(R.string.ok, null)
                .show());
        findViewById(R.id.lienInscription).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private void seConnecter() {
        String identifiant = texte(etIdentifiant);
        String motDePasse = texte(etMotDePasse);
        tilIdentifiant.setError(identifiant.isEmpty() ? getString(R.string.login_erreur_vide) : null);
        tilMotDePasse.setError(motDePasse.isEmpty() ? getString(R.string.login_erreur_vide) : null);
        tvErreur.setVisibility(View.GONE);
        if (identifiant.isEmpty() || motDePasse.isEmpty()) return;

        attente(true);
        AdminRepository depot = new AdminRepository(this);
        travail.execute(() -> {
            Admin admin = depot.connexion(identifiant, motDePasse);
            principal.post(() -> {
                if (isFinishing()) return;
                attente(false);
                if (admin == null) {
                    tvErreur.setVisibility(View.VISIBLE);
                    return;
                }
                session.ouvrir(admin);
                if (cbSouvenir.isChecked()) session.memoriser(identifiant);
                else session.oublier();
                ouvrirTableauDeBord();
            });
        });
    }

    private void ouvrirTableauDeBord() {
        Intent intent = new Intent(this, DashboardActivity.class);
        intent.putExtra(EXTRA_IDENTIFIANT, session.admin().nomComplet);   // putExtra : nom affiché
        startActivity(intent);
        finish();
    }

    private void attente(boolean oui) {
        btnConnexion.setEnabled(!oui);
        btnConnexion.setText(oui ? "" : getString(R.string.login_bouton));
        chargement.setVisibility(oui ? View.VISIBLE : View.GONE);
    }

    static String texte(TextInputEditText et) {
        return et.getText() == null ? "" : et.getText().toString().trim();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        travail.shutdown();
    }
}
