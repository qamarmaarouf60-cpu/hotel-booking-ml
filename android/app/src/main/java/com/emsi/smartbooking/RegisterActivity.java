/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : RegisterActivity.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : ajout d'un nouvel administrateur depuis l'écran de connexion.
 *               La création doit être validée par un administrateur déjà inscrit.
 */
package com.emsi.smartbooking;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Patterns;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import com.emsi.smartbooking.data.Admin;
import com.emsi.smartbooking.data.AdminRepository;
import com.emsi.smartbooking.data.MotDePasse;
import com.google.android.material.button.MaterialButton;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class RegisterActivity extends AppCompatActivity {

    private TextInputLayout tilNom, tilEmail, tilIdentifiant, tilMdp, tilConfirmation, tilAdminIdentifiant, tilAdminMdp;
    private TextInputEditText etNom, etEmail, etIdentifiant, etMdp, etConfirmation, etAdminIdentifiant, etAdminMdp;
    private Spinner spRole, spHotel;
    private MaterialButton btnCreer;
    private ProgressBar chargement;
    private TextView tvErreur;

    private final ExecutorService travail = Executors.newSingleThreadExecutor();
    private final Handler principal = new Handler(Looper.getMainLooper());

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setTitle(R.string.app_name);
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        tilNom = findViewById(R.id.tilNom);
        tilEmail = findViewById(R.id.tilEmail);
        tilIdentifiant = findViewById(R.id.tilIdentifiant);
        tilMdp = findViewById(R.id.tilMdp);
        tilConfirmation = findViewById(R.id.tilConfirmation);
        tilAdminIdentifiant = findViewById(R.id.tilAdminIdentifiant);
        tilAdminMdp = findViewById(R.id.tilAdminMdp);
        etNom = findViewById(R.id.etNom);
        etEmail = findViewById(R.id.etEmail);
        etIdentifiant = findViewById(R.id.etIdentifiant);
        etMdp = findViewById(R.id.etMdp);
        etConfirmation = findViewById(R.id.etConfirmation);
        etAdminIdentifiant = findViewById(R.id.etAdminIdentifiant);
        etAdminMdp = findViewById(R.id.etAdminMdp);
        spRole = findViewById(R.id.spRole);
        spHotel = findViewById(R.id.spHotel);
        btnCreer = findViewById(R.id.btnCreer);
        chargement = findViewById(R.id.chargement);
        tvErreur = findViewById(R.id.tvErreur);

        Ui.remplir(spRole, Admin.ROLES);
        Ui.remplir(spHotel, Admin.HOTELS);

        Ui.effacerErreurs(this, R.id.tilNom, R.id.tilEmail, R.id.tilIdentifiant, R.id.tilMdp, R.id.tilConfirmation, R.id.tilAdminIdentifiant, R.id.tilAdminMdp);
        btnCreer.setOnClickListener(v -> creer());
    }

    private void creer() {
        tvErreur.setVisibility(View.GONE);
        String nom = LoginActivity.texte(etNom);
        String email = LoginActivity.texte(etEmail);
        String identifiant = LoginActivity.texte(etIdentifiant);
        String mdp = LoginActivity.texte(etMdp);
        String confirmation = LoginActivity.texte(etConfirmation);
        String adminId = LoginActivity.texte(etAdminIdentifiant);
        String adminMdp = LoginActivity.texte(etAdminMdp);

        boolean ok = true;
        ok &= erreur(tilNom, nom.length() < 3 ? "Nom trop court" : null);
        ok &= erreur(tilEmail, !Patterns.EMAIL_ADDRESS.matcher(email).matches() ? "Adresse e-mail invalide" : null);
        ok &= erreur(tilIdentifiant, !identifiant.matches("[A-Za-z0-9._-]{3,30}")
                ? "3 à 30 caractères : lettres, chiffres, . _ -" : null);
        ok &= erreur(tilMdp, !MotDePasse.assezFort(mdp) ? getString(R.string.inscription_mdp_aide) : null);
        ok &= erreur(tilConfirmation, !mdp.equals(confirmation) ? "Les mots de passe ne correspondent pas" : null);
        ok &= erreur(tilAdminIdentifiant, adminId.isEmpty() ? getString(R.string.erreur_obligatoire) : null);
        ok &= erreur(tilAdminMdp, adminMdp.isEmpty() ? getString(R.string.erreur_obligatoire) : null);
        if (!ok) return;

        Admin nouveau = new Admin();
        nouveau.nomComplet = nom;
        nouveau.email = email;
        nouveau.identifiant = identifiant;
        nouveau.role = Admin.ROLES[spRole.getSelectedItemPosition()];
        nouveau.hotel = spHotel.getSelectedItemPosition();

        attente(true);
        AdminRepository depot = new AdminRepository(this);
        travail.execute(() -> {
            String probleme = null;
            if (depot.connexion(adminId, adminMdp) == null) {
                probleme = "La validation a échoué : identifiants de l'administrateur incorrects.";
            } else if (depot.identifiantPris(identifiant)) {
                probleme = "Cet identifiant est déjà utilisé.";
            } else if (depot.emailPris(email)) {
                probleme = "Cette adresse e-mail est déjà utilisée.";
            } else {
                depot.creer(nouveau, mdp);
            }
            String message = probleme;
            principal.post(() -> {
                if (isFinishing()) return;
                attente(false);
                if (message != null) {
                    tvErreur.setText(message);
                    tvErreur.setVisibility(View.VISIBLE);
                } else {
                    Toast.makeText(this, getString(R.string.inscription_ok, nom), Toast.LENGTH_LONG).show();
                    finish();
                }
            });
        });
    }

    private boolean erreur(TextInputLayout til, String message) {
        til.setError(message);
        return message == null;
    }

    private void attente(boolean oui) {
        btnCreer.setEnabled(!oui);
        btnCreer.setText(oui ? "" : getString(R.string.inscription_bouton));
        if (oui) btnCreer.setIcon(null); else btnCreer.setIconResource(R.drawable.ic_person_add);
        chargement.setVisibility(oui ? View.VISIBLE : View.GONE);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        travail.shutdown();
    }
}
