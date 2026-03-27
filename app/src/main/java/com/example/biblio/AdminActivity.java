package com.example.biblio;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.example.biblio.adapter.LivreAdapter;
import com.example.biblio.database.DatabaseHelper;
import com.example.biblio.model.Livre;
import java.util.List;

/**
 * Activité réservée à l'Administrateur (bibliothécaire).
 * ──────────────────────────────────────────────────────────
 * Fonctionnalités disponibles :
 *   - Afficher tous les livres du catalogue (RecyclerView)
 *   - Supprimer un livre existant
 *   - Naviguer vers l'écran d'ajout d'un nouveau livre
 *   - Se déconnecter
 */
public class AdminActivity extends AppCompatActivity {

    // ── Vues ───────────────────────────────────────────────
    private RecyclerView  recyclerView;
    private LivreAdapter adapter;

    // ── Données ────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private List<Livre>    listeLivres;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_admin);

        // ── Message de bienvenue ──────────────────────────
        String nomAdmin = getIntent().getStringExtra("nomUser");
        TextView tvBienvenue = findViewById(R.id.tvBienvenue);
        tvBienvenue.setText("👑 Bienvenue, " + nomAdmin);

        // ── Initialisation de la base de données ──────────
        dbHelper    = new DatabaseHelper(this);
        listeLivres = dbHelper.getTousLesLivres(); // Chargement initial

        // ── Configuration du RecyclerView ─────────────────
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Création de l'adaptateur en mode "admin"
        // Le callback gère la suppression d'un livre
        adapter = new LivreAdapter(this, listeLivres, "admin",
                (livre, position) -> {
                    // Suppression en base de données
                    int rows = dbHelper.supprimerLivre(livre.getId());
                    if (rows > 0) {
                        // Suppression de l'item dans la liste affichée
                        adapter.supprimerItem(position);
                        Toast.makeText(this, "✅ Livre supprimé", Toast.LENGTH_SHORT).show();
                    } else {
                        Toast.makeText(this, "Erreur lors de la suppression", Toast.LENGTH_SHORT).show();
                    }
                }
        );
        recyclerView.setAdapter(adapter);

        // ── Bouton : Ajouter un livre ─────────────────────
        Button btnAjouter = findViewById(R.id.btnAjouter);
        btnAjouter.setOnClickListener(v ->
                startActivity(new Intent(this, AjouterLivreActivity.class))
        );

        // ── Bouton : Déconnexion ───────────────────────────
        Button btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnDeconnexion.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish(); // Retour à l'écran de connexion
        });
    }

    /**
     * Recharge automatiquement la liste chaque fois que l'activité
     * redevient visible (par ex. après l'ajout d'un nouveau livre).
     */
    @Override
    protected void onResume() {
        super.onResume();
        listeLivres.clear();
        listeLivres.addAll(dbHelper.getTousLesLivres());
        adapter.notifyDataSetChanged(); // Notifie le RecyclerView
    }
}

