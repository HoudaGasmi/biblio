package com.example.biblio.model;

/**
 * Classe modèle représentant un utilisateur de l'application.
 * Deux rôles possibles : "admin" (bibliothécaire) ou "membre" (lecteur).
 */
public class Utilisateur {

    // ── Attributs ──────────────────────────────────────────
    private int    id;
    private String nom;
    private String email;
    private String motDePasse;
    private String role; // "admin" ou "membre"

    /**
     * Constructeur sans ID (pour l'insertion).
     */
    public Utilisateur(String nom, String email, String motDePasse, String role) {
        this.nom        = nom;
        this.email      = email;
        this.motDePasse = motDePasse;
        this.role       = role;
    }

    /**
     * Constructeur complet (pour la lecture depuis SQLite).
     */
    public Utilisateur(int id, String nom, String email, String motDePasse, String role) {
        this.id         = id;
        this.nom        = nom;
        this.email      = email;
        this.motDePasse = motDePasse;
        this.role       = role;
    }

    // ── Getters ────────────────────────────────────────────
    public int    getId()         { return id; }
    public String getNom()        { return nom; }
    public String getEmail()      { return email; }
    public String getMotDePasse() { return motDePasse; }
    public String getRole()       { return role; }
}

