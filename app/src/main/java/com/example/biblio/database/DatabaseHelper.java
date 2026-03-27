package com.example.biblio.database;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.biblio.model.Livre;
import com.example.biblio.model.Utilisateur;

import java.util.ArrayList;
import java.util.List;

/**
 * Classe helper pour la gestion de la base de données SQLite.
 * ─────────────────────────────────────────────────────────
 * Hérite de SQLiteOpenHelper pour gérer la création,
 * la mise à jour et les opérations CRUD sur :
 *   - la table "livres"
 *   - la table "utilisateurs"
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    // ── Constantes de la base ──────────────────────────────
    private static final String DATABASE_NAME    = "bibliotheque.db";
    private static final int    DATABASE_VERSION = 1;

    // ── Table LIVRES ───────────────────────────────────────
    private static final String TABLE_LIVRES        = "livres";
    private static final String COL_LIVRE_ID        = "id";
    private static final String COL_LIVRE_TITRE     = "titre";
    private static final String COL_LIVRE_AUTEUR    = "auteur";
    private static final String COL_LIVRE_CATEGORIE = "categorie";
    private static final String COL_LIVRE_DISPO     = "disponible";

    // ── Table UTILISATEURS ─────────────────────────────────
    private static final String TABLE_USERS    = "utilisateurs";
    private static final String COL_USER_ID    = "id";
    private static final String COL_USER_NOM   = "nom";
    private static final String COL_USER_EMAIL = "email";
    private static final String COL_USER_MDP   = "mot_de_passe";
    private static final String COL_USER_ROLE  = "role";

    // ── Constructeur ───────────────────────────────────────
    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    /**
     * Appelée automatiquement lors de la première ouverture de la BD.
     * Crée les tables et insère quelques données de test.
     */
    @Override
    public void onCreate(SQLiteDatabase db) {

        // ── Création table livres ──────────────────────────
        String createLivres =
                "CREATE TABLE " + TABLE_LIVRES + " (" +
                        COL_LIVRE_ID        + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_LIVRE_TITRE     + " TEXT NOT NULL, " +
                        COL_LIVRE_AUTEUR    + " TEXT NOT NULL, " +
                        COL_LIVRE_CATEGORIE + " TEXT, " +
                        COL_LIVRE_DISPO     + " INTEGER DEFAULT 1)"; // 1=disponible, 0=emprunté
        db.execSQL(createLivres);

        // ── Création table utilisateurs ────────────────────
        String createUsers =
                "CREATE TABLE " + TABLE_USERS + " (" +
                        COL_USER_ID    + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                        COL_USER_NOM   + " TEXT NOT NULL, " +
                        COL_USER_EMAIL + " TEXT UNIQUE NOT NULL, " +
                        COL_USER_MDP   + " TEXT NOT NULL, " +
                        COL_USER_ROLE  + " TEXT NOT NULL)";
        db.execSQL(createUsers);

        // ── Données initiales : utilisateurs ──────────────
        // Compte administrateur par défaut
        db.execSQL("INSERT INTO " + TABLE_USERS + " VALUES (1,'Admin','admin@lib.com','admin123','admin')");
        // Compte membre par défaut
        db.execSQL("INSERT INTO " + TABLE_USERS + " VALUES (2,'Ali','ali@lib.com','1234','membre')");

        // ── Données initiales : livres de démonstration ───
        db.execSQL("INSERT INTO " + TABLE_LIVRES + " VALUES (1,'Le Petit Prince','Antoine de Saint-Exupéry','Roman',1)");
        db.execSQL("INSERT INTO " + TABLE_LIVRES + " VALUES (2,'1984','George Orwell','Science-Fiction',1)");
        db.execSQL("INSERT INTO " + TABLE_LIVRES + " VALUES (3,'Clean Code','Robert C. Martin','Informatique',0)");
        db.execSQL("INSERT INTO " + TABLE_LIVRES + " VALUES (4,'Harry Potter T1','J.K. Rowling','Fantasy',1)");
        db.execSQL("INSERT INTO " + TABLE_LIVRES + " VALUES (5,'Le Comte de Monte-Cristo','Alexandre Dumas','Aventure',1)");
    }

    /**
     * Appelée lors d'une mise à jour de la version de la base.
     * Supprime les tables existantes et les recrée.
     */
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_LIVRES);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USERS);
        onCreate(db); // Recrée toutes les tables
    }

    // ══════════════════════════════════════════════════════
    //                  OPÉRATIONS SUR LIVRES
    // ══════════════════════════════════════════════════════

    /**
     * Insère un nouveau livre dans la base de données.
     *
     * @param livre L'objet Livre à insérer.
     * @return L'ID auto-généré du livre, ou -1 si l'insertion échoue.
     */
    public long ajouterLivre(Livre livre) {
        SQLiteDatabase db = this.getWritableDatabase();

        // Préparation des valeurs à insérer
        ContentValues values = new ContentValues();
        values.put(COL_LIVRE_TITRE,     livre.getTitre());
        values.put(COL_LIVRE_AUTEUR,    livre.getAuteur());
        values.put(COL_LIVRE_CATEGORIE, livre.getCategorie());
        values.put(COL_LIVRE_DISPO,     livre.isDisponible() ? 1 : 0);

        long id = db.insert(TABLE_LIVRES, null, values); // Insertion
        db.close();
        return id;
    }

    /**
     * Récupère la liste complète des livres depuis la base.
     *
     * @return Liste de tous les objets Livre.
     */
    public List<Livre> getTousLesLivres() {
        List<Livre> livres = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();

        // Requête : SELECT * FROM livres
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_LIVRES, null);

        // Parcours de chaque ligne du résultat
        if (cursor.moveToFirst()) {
            do {
                int     id        = cursor.getInt(cursor.getColumnIndexOrThrow(COL_LIVRE_ID));
                String  titre     = cursor.getString(cursor.getColumnIndexOrThrow(COL_LIVRE_TITRE));
                String  auteur    = cursor.getString(cursor.getColumnIndexOrThrow(COL_LIVRE_AUTEUR));
                String  categorie = cursor.getString(cursor.getColumnIndexOrThrow(COL_LIVRE_CATEGORIE));
                boolean dispo     = cursor.getInt(cursor.getColumnIndexOrThrow(COL_LIVRE_DISPO)) == 1;

                livres.add(new Livre(id, titre, auteur, categorie, dispo));
            } while (cursor.moveToNext());
        }

        cursor.close();
        db.close();
        return livres;
    }

    /**
     * Supprime un livre de la base par son identifiant.
     *
     * @param id L'identifiant du livre à supprimer.
     * @return Le nombre de lignes affectées (0 = non trouvé, 1 = supprimé).
     */
    public int supprimerLivre(int id) {
        SQLiteDatabase db = this.getWritableDatabase();
        // DELETE FROM livres WHERE id = ?
        int rows = db.delete(TABLE_LIVRES, COL_LIVRE_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
        return rows;
    }

    /**
     * Met à jour le statut de disponibilité d'un livre.
     * Utilisé quand un membre emprunte ou retourne un livre.
     *
     * @param id         L'identifiant du livre.
     * @param disponible true = retourné/disponible, false = emprunté.
     */
    public void mettreAJourDisponibilite(int id, boolean disponible) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COL_LIVRE_DISPO, disponible ? 1 : 0);
        // UPDATE livres SET disponible=? WHERE id=?
        db.update(TABLE_LIVRES, values, COL_LIVRE_ID + "=?",
                new String[]{String.valueOf(id)});
        db.close();
    }

    // ══════════════════════════════════════════════════════
    //               OPÉRATIONS SUR UTILISATEURS
    // ══════════════════════════════════════════════════════

    /**
     * Vérifie les identifiants de connexion d'un utilisateur.
     *
     * @param email L'adresse email saisie.
     * @param mdp   Le mot de passe saisi.
     * @return L'objet Utilisateur si les identifiants sont corrects, null sinon.
     */
    public Utilisateur verifierConnexion(String email, String mdp) {
        SQLiteDatabase db = this.getReadableDatabase();

        // SELECT * FROM utilisateurs WHERE email=? AND mot_de_passe=?
        Cursor cursor = db.query(
                TABLE_USERS,
                null,                                       // toutes les colonnes
                COL_USER_EMAIL + "=? AND " + COL_USER_MDP + "=?",
                new String[]{email, mdp},
                null, null, null
        );

        Utilisateur user = null;
        if (cursor.moveToFirst()) {
            // Un utilisateur trouvé → on le construit
            user = new Utilisateur(
                    cursor.getInt   (cursor.getColumnIndexOrThrow(COL_USER_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_NOM)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_EMAIL)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_MDP)),
                    cursor.getString(cursor.getColumnIndexOrThrow(COL_USER_ROLE))
            );
        }

        cursor.close();
        db.close();
        return user; // null si identifiants incorrects
    }
}

