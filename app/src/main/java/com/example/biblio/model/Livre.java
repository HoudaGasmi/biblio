package com.example.biblio.model;

/**
 * Classe modèle représentant un livre dans la bibliothèque.
 * Chaque livre possède un identifiant, un titre, un auteur,
 * une catégorie et un statut de disponibilité.
 */
public class Livre {

    // ── Attributs ──────────────────────────────────────────
    private int     id;
    private String  titre;
    private String  auteur;
    private String  categorie;
    private boolean disponible; // true = disponible, false = emprunté

    /**
     * Constructeur sans ID (utilisé lors de l'insertion en BD).
     */
    public Livre(String titre, String auteur, String categorie, boolean disponible) {
        this.titre      = titre;
        this.auteur     = auteur;
        this.categorie  = categorie;
        this.disponible = disponible;
    }

    /**
     * Constructeur complet (utilisé lors de la lecture depuis SQLite).
     */
    public Livre(int id, String titre, String auteur, String categorie, boolean disponible) {
        this.id         = id;
        this.titre      = titre;
        this.auteur     = auteur;
        this.categorie  = categorie;
        this.disponible = disponible;
    }

    // ── Getters & Setters ──────────────────────────────────
    public int    getId()        { return id; }
    public void   setId(int id)  { this.id = id; }

    public String getTitre()     { return titre; }
    public String getAuteur()    { return auteur; }
    public String getCategorie() { return categorie; }

    public boolean isDisponible()                    { return disponible; }
    public void    setDisponible(boolean disponible) { this.disponible = disponible; }
}

