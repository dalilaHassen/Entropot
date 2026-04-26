package com.logistico.common.model;  // ← Ce package est correct si le fichier est dans common/model/

import java.io.Serializable;

public class Entrepot implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private String nom;
    private String localisation;
    private int capaciteMax;
    private int utilisateurId;
    
    public Entrepot() {}
    
    public Entrepot(String nom, String localisation, int capaciteMax) {
        this.nom = nom;
        this.localisation = localisation;
        this.capaciteMax = capaciteMax;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public String getLocalisation() { return localisation; }
    public void setLocalisation(String localisation) { this.localisation = localisation; }
    
    public int getCapaciteMax() { return capaciteMax; }
    public void setCapaciteMax(int capaciteMax) { this.capaciteMax = capaciteMax; }
    
    public int getUtilisateurId() { return utilisateurId; }
    public void setUtilisateurId(int utilisateurId) { this.utilisateurId = utilisateurId; }
    
    @Override
    public String toString() {
        return "Entrepot{id=" + id + ", nom='" + nom + "', localisation='" + localisation + "'}";
    }
}