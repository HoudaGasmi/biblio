package com.example.biblio;

import android.os.Bundle;
import android.widget.Button;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;

import com.example.biblio.database.DatabaseHelper;
import com.example.biblio.model.Livre;
import com.google.android.material.textfield.TextInputEditText;

/**
 * Activité réservée à l'Admin pour ajouter un nouveau livre.
 * ──────────────────────────────────────────────────────────
 * L'administrateur saisit le titre, l'auteur et la catégorie.
 * Le livre est inséré dans SQLite avec disponible = true par défaut.
 * Après insertion réussie, l'activité se ferme et retourne à AdminActivity.
 */
public class AjouterLivreActivity extends AppCompatActivity {

    // ── Vues ───────────────────────────────────────────────
    private TextInputEditText etTitre, etAuteur, etCategorie;

    // ── Base de données ────────────────────────────────────
    private DatabaseHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_ajouter_livre);

        // Initialisation de la base
        dbHelper = new DatabaseHelper(this);

        // Liaison avec les champs de saisie
        etTitre     = findViewById(R.id.etTitre);
        etAuteur    = findViewById(R.id.etAuteur);
        etCategorie = findViewById(R.id.etCategorie);

        Button btnSauvegarder = findViewById(R.id.btnSauvegarder);

        // ── Gestion du clic "Sauvegarder" ─────────────────
        btnSauvegarder.setOnClickListener(v -> {
            // Récupération et nettoyage des valeurs saisies
            String titre     = etTitre.getText()     != null ? etTitre.getText().toString().trim()     : "";
            String auteur    = etAuteur.getText()    != null ? etAuteur.getText().toString().trim()    : "";
            String categorie = etCategorie.getText() != null ? etCategorie.getText().toString().trim() : "";

            // Validation : titre et auteur sont obligatoires
            if (titre.isEmpty() || auteur.isEmpty()) {
                Toast.makeText(this, "⚠ Titre et auteur sont obligatoires", Toast.LENGTH_SHORT).show();
                return;
            }

            // Création de l'objet Livre (disponible = true par défaut)
            Livre nouveauLivre = new Livre(titre, auteur, categorie, true);

            // Insertion dans SQLite
            long id = dbHelper.ajouterLivre(nouveauLivre);

            if (id != -1) {
                // Insertion réussie
                Toast.makeText(this, "✅ Livre ajouté avec succès !", Toast.LENGTH_SHORT).show();
                finish(); // Ferme cet écran et retourne à AdminActivity
            } else {
                // Échec de l'insertion
                Toast.makeText(this, "❌ Erreur lors de l'ajout", Toast.LENGTH_SHORT).show();
            }
        });
    }
}

