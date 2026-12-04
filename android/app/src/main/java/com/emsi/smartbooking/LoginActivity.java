/*
 * Projet      : Smart-Booking (Groupe 9)
 * Fichier     : LoginActivity.java
 * Responsable : CHEIKH Mahmoud
 * Rôle        : F1 - authentification du réceptionniste ou du gestionnaire
 */
package com.emsi.smartbooking;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    public static final String EXTRA_USERNAME = "username";
    private static final String PREFS = "connexion";

    private EditText etIdentifiant, etMotDePasse;
    private CheckBox cbSeSouvenir;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        etIdentifiant = findViewById(R.id.etIdentifiant);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        cbSeSouvenir = findViewById(R.id.cbSeSouvenir);
        Button btnConnexion = findViewById(R.id.btnConnexion);

        // « Se souvenir de moi » : on remet l'identifiant enregistré la dernière fois
        SharedPreferences prefs = getSharedPreferences(PREFS, MODE_PRIVATE);
        String identifiantSauve = prefs.getString(EXTRA_USERNAME, "");
        if (!identifiantSauve.isEmpty()) {
            etIdentifiant.setText(identifiantSauve);
            cbSeSouvenir.setChecked(true);
        }

        btnConnexion.setOnClickListener(v -> seConnecter());
    }

    private void seConnecter() {
        String identifiant = etIdentifiant.getText().toString().trim();
        String motDePasse = etMotDePasse.getText().toString();

        if (identifiant.isEmpty() || motDePasse.isEmpty()) {
            Toast.makeText(this, R.string.login_champs_vides, Toast.LENGTH_SHORT).show();
            return;
        }
        if (!DonneesFictives.verifierConnexion(identifiant, motDePasse)) {
            Toast.makeText(this, R.string.login_invalide, Toast.LENGTH_SHORT).show();
            etMotDePasse.setText("");
            return;
        }

        // Garder ou oublier l'identifiant selon la CheckBox
        SharedPreferences.Editor editeur = getSharedPreferences(PREFS, MODE_PRIVATE).edit();
        if (cbSeSouvenir.isChecked()) {
            editeur.putString(EXTRA_USERNAME, identifiant);
        } else {
            editeur.remove(EXTRA_USERNAME);
        }
        editeur.apply();

        // Ouvrir le tableau de bord avec le nom de l'utilisateur
        Intent intent = new Intent(LoginActivity.this, DashboardActivity.class);
        intent.putExtra(EXTRA_USERNAME, identifiant);
        startActivity(intent);
        finish();   // le bouton Retour ne revient pas sur l'écran de connexion
    }
}
