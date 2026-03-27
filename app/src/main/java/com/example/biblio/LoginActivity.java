package com.example.biblio;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.biblio.database.DatabaseHelper;
import com.example.biblio.model.Utilisateur;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Activité de connexion — point d'entrée de l'application.
 * ──────────────────────────────────────────────────────────
 * Deux acteurs peuvent s'authentifier :
 *   - Admin  → redirigé vers AdminActivity
 *   - Membre → redirigé vers MembreActivity
 *
 * La vérification des identifiants est effectuée via SQLite.
 */
public class LoginActivity extends AppCompatActivity {

    // ── Vues ───────────────────────────────────────────────
    private TextInputEditText etEmail, etMotDePasse;

    // ── Base de données ────────────────────────────────────
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        // Initialisation du helper SQLite
        dbHelper = new DatabaseHelper(this);

        // Liaison avec les vues du layout XML
        etEmail      = findViewById(R.id.etEmail);
        etMotDePasse = findViewById(R.id.etMotDePasse);
        Button btnConnexion = findViewById(R.id.btnConnexion);

        // ── Gestion du clic "Se connecter" ────────────────
        btnConnexion.setOnClickListener(v -> {
            String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
            String mdp   = etMotDePasse.getText() != null ? etMotDePasse.getText().toString().trim() : "";

            // Validation : champs obligatoires
            if (email.isEmpty() || mdp.isEmpty()) {
                Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
                return;
            }

            // Interrogation de la base SQLite
            Utilisateur user = dbHelper.verifierConnexion(email, mdp);

            if (user == null) {
                // Identifiants incorrects
                Toast.makeText(this, "❌ Email ou mot de passe incorrect", Toast.LENGTH_SHORT).show();

            } else if ("admin".equals(user.getRole())) {
                // Connexion Admin → espace administrateur
                Intent intent = new Intent(this, AdminActivity.class);
                intent.putExtra("nomUser", user.getNom()); // Transmission du nom
                startActivity(intent);
                finish(); // Empêche le retour en arrière vers Login

            } else {
                // Connexion Membre → espace lecteur
                Intent intent = new Intent(this, MembreActivity.class);
                intent.putExtra("nomUser", user.getNom());
                startActivity(intent);
                finish();
            }
        });
    }
}

