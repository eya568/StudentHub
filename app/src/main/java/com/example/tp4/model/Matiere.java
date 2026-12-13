package com.example.tp4.model;

import java.io.Serializable;

public class Matiere implements Serializable {
    private int id;
    private int userId;
    private String nom;
    private String code;
    private String enseignant;
    private String description;

    public Matiere(int userId, String nom, String code, String enseignant, String description) {
        this.userId = userId;
        this.nom = nom;
        this.code = code;
        this.enseignant = enseignant;
        this.description = description;
    }

    public Matiere(int id, int userId, String nom, String code, String enseignant, String description) {
        this.id = id;
        this.userId = userId;
        this.nom = nom;
        this.code = code;
        this.enseignant = enseignant;
        this.description = description;
    }

    public int getId() { return id; }
    public int getUserId() { return userId; }
    public String getNom() { return nom; }
    public String getCode() { return code; }
    public String getEnseignant() { return enseignant; }
    public String getDescription() { return description; }

    public void setNom(String nom) { this.nom = nom; }
    public void setCode(String code) { this.code = code; }
    public void setEnseignant(String enseignant) { this.enseignant = enseignant; }
    public void setDescription(String description) { this.description = description; }
}