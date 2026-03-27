package com.example.biblio.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.biblio.model.Livre;
import com.example.biblio.R;
import java.util.List;

/**
 * Adaptateur RecyclerView pour afficher la liste des livres.
 * ──────────────────────────────────────────────────────────
 * Supporte deux modes d'affichage :
 *   - "admin"  : bouton "Supprimer" (rouge)
 *   - "membre" : bouton "Emprunter" (vert) ou "Retourner" (orange)
 *
 * Utilise le pattern ViewHolder pour de meilleures performances.
 */
public class LivreAdapter extends RecyclerView.Adapter<LivreAdapter.LivreViewHolder> {

    // ── Attributs ──────────────────────────────────────────
    private final List<Livre>          listeLivres;
    private final Context              context;
    private final String               mode;     // "admin" ou "membre"
    private final OnLivreActionListener listener;

    /**
     * Interface de callback déclenchée lors d'un clic sur le bouton d'action.
     * L'activité appelante implémente cette interface pour gérer la logique.
     */
    public interface OnLivreActionListener {
        void onAction(Livre livre, int position);
    }

    /**
     * Constructeur de l'adaptateur.
     *
     * @param ctx      Contexte Android.
     * @param livres   Liste des livres à afficher.
     * @param mode     "admin" ou "membre" — détermine le comportement du bouton.
     * @param listener Callback appelé lors d'un clic sur un bouton.
     */
    public LivreAdapter(Context ctx, List<Livre> livres, String mode, OnLivreActionListener listener) {
        this.context     = ctx;
        this.listeLivres = livres;
        this.mode        = mode;
        this.listener    = listener;
    }

    /**
     * Gonfle (inflate) le layout XML item_livre.xml et crée un ViewHolder.
     * Appelée par le RecyclerView quand il a besoin d'un nouveau holder.
     */
    @NonNull
    @Override
    public LivreViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        // Conversion du layout XML en objet View
        View v = LayoutInflater.from(context).inflate(R.layout.item_livre, parent, false);
        return new LivreViewHolder(v);
    }

    /**
     * Lie les données du livre à la position donnée aux vues du ViewHolder.
     * Appelée par le RecyclerView pour chaque item visible.
     *
     * @param holder   Le ViewHolder à remplir.
     * @param position L'index du livre dans la liste.
     */
    @Override
    public void onBindViewHolder(@NonNull LivreViewHolder holder, int position) {
        Livre livre = listeLivres.get(position);

        // ── Remplissage des champs texte ──────────────────
        holder.tvTitre.setText(livre.getTitre());
        holder.tvAuteur.setText("✍ " + livre.getAuteur());
        holder.tvCategorie.setText("🏷 " + livre.getCategorie());

        // Statut de disponibilité avec couleur
        if (livre.isDisponible()) {
            holder.tvDispo.setText("✅ Disponible");
            holder.tvDispo.setTextColor(0xFF2E7D32); // vert
        } else {
            holder.tvDispo.setText("❌ Emprunté");
            holder.tvDispo.setTextColor(0xFFC62828); // rouge
        }

        // ── Configuration du bouton selon le mode ─────────
        if ("admin".equals(mode)) {
            // Mode Admin → bouton Supprimer
            holder.btnAction.setText("🗑 Supprimer");
            holder.btnAction.setBackgroundColor(0xFFE53935);
        } else {
            // Mode Membre → bouton Emprunter ou Retourner
            if (livre.isDisponible()) {
                holder.btnAction.setText("📥 Emprunter");
                holder.btnAction.setBackgroundColor(0xFF43A047); // vert
            } else {
                holder.btnAction.setText("📤 Retourner");
                holder.btnAction.setBackgroundColor(0xFFEF6C00); // orange
            }
        }

        // ── Clic sur le bouton → délégation au listener ───
        holder.btnAction.setOnClickListener(v -> {
            if (listener != null) {
                listener.onAction(livre, position);
            }
        });
    }

    /** @return le nombre total d'items dans la liste. */
    @Override
    public int getItemCount() {
        return listeLivres.size();
    }

    /**
     * Supprime un item de la liste et notifie le RecyclerView
     * pour déclencher l'animation de suppression.
     *
     * @param position Index de l'item à supprimer.
     */
    public void supprimerItem(int position) {
        listeLivres.remove(position);
        notifyItemRemoved(position);
        notifyItemRangeChanged(position, listeLivres.size());
    }

    /**
     * Met à jour le statut de disponibilité d'un item
     * et notifie le RecyclerView pour rafraîchir l'affichage.
     *
     * @param position   Index du livre dans la liste.
     * @param disponible Nouveau statut.
     */
    public void mettreAJourItem(int position, boolean disponible) {
        listeLivres.get(position).setDisponible(disponible);
        notifyItemChanged(position);
    }

    // ══════════════════════════════════════════════════════
    /**
     * ViewHolder : contient les références aux vues d'un seul item.
     * Évite d'appeler findViewById() à chaque défilement (optimisation).
     */
    static class LivreViewHolder extends RecyclerView.ViewHolder {

        TextView tvTitre, tvAuteur, tvCategorie, tvDispo;
        Button   btnAction;

        public LivreViewHolder(@NonNull View itemView) {
            super(itemView);
            // Liaison avec les IDs définis dans item_livre.xml
            tvTitre     = itemView.findViewById(R.id.tvTitre);
            tvAuteur    = itemView.findViewById(R.id.tvAuteur);
            tvCategorie = itemView.findViewById(R.id.tvCategorie);
            tvDispo     = itemView.findViewById(R.id.tvDispo);
            btnAction   = itemView.findViewById(R.id.btnAction);
        }
    }
}

