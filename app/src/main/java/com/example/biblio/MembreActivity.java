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
 * Activité réservée aux Membres (lecteurs).
 * ──────────────────────────────────────────────────────────
 * Fonctionnalités disponibles :
 *   - Consulter le catalogue complet des livres (RecyclerView)
 *   - Emprunter un livre disponible
 *   - Retourner un livre emprunté
 *   - Se déconnecter
 */
public class MembreActivity extends AppCompatActivity {

    // ── Vues ───────────────────────────────────────────────
    private RecyclerView recyclerView;
    private LivreAdapter adapter;

    // ── Données ────────────────────────────────────────────
    private DatabaseHelper dbHelper;
    private List<Livre>    listeLivres;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_membre);

        // ── Message de bienvenue ──────────────────────────
        String nomMembre = getIntent().getStringExtra("nomUser");
        TextView tvBienvenue = findViewById(R.id.tvBienvenue);
        tvBienvenue.setText("📖 Bienvenue, " + nomMembre);

        // ── Initialisation de la base de données ──────────
        dbHelper    = new DatabaseHelper(this);
        listeLivres = dbHelper.getTousLesLivres();

        // ── Configuration du RecyclerView ─────────────────
        recyclerView = findViewById(R.id.recyclerView);
        recyclerView.setLayoutManager(new LinearLayoutManager(this));

        // Création de l'adaptateur en mode "membre"
        // Le callback gère l'emprunt ou le retour d'un livre
        adapter = new LivreAdapter(this, listeLivres, "membre",
                (livre, position) -> {
                    // Inverse le statut de disponibilité
                    boolean nouvelleDisponibilite = !livre.isDisponible();

                    // Mise à jour en base SQLite
                    dbHelper.mettreAJourDisponibilite(livre.getId(), nouvelleDisponibilite);

                    // Mise à jour de l'affichage dans le RecyclerView
                    adapter.mettreAJourItem(position, nouvelleDisponibilite);

                    // Message de confirmation
                    String msg = nouvelleDisponibilite
                            ? "📤 Livre retourné avec succès"
                            : "📥 Livre emprunté avec succès";
                    Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                }
        );
        recyclerView.setAdapter(adapter);

        // ── Bouton : Déconnexion ───────────────────────────
        Button btnDeconnexion = findViewById(R.id.btnDeconnexion);
        btnDeconnexion.setOnClickListener(v -> {
            startActivity(new Intent(this, LoginActivity.class));
            finish();
        });
    }
}
