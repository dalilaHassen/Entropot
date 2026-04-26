package com.logistico.common.model;

import java.io.Serializable;
import java.util.Date;

public class Mouvement implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int produitId;
    private int entrepotSourceId;
    private int entrepotDestinationId;
    private int quantite;
    private String typeMouvement; // AJOUT, RETRAIT, TRANSFERT
    private String motif;
    private int utilisateurId;
    private Date dateMouvement;
    
    // Constructeur par défaut
    public Mouvement() {}
    
    // Constructeur pour ajout/retrait
    public Mouvement(int produitId, int entrepotId, int quantite, String typeMouvement, int utilisateurId) {
        this.produitId = produitId;
        this.typeMouvement = typeMouvement;
        this.quantite = quantite;
        this.utilisateurId = utilisateurId;
        
        if (typeMouvement.equals("AJOUT")) {
            this.entrepotDestinationId = entrepotId;
        } else if (typeMouvement.equals("RETRAIT")) {
            this.entrepotSourceId = entrepotId;
        }
    }
    
    // Constructeur pour transfert
    public Mouvement(int produitId, int sourceId, int destId, int quantite, int utilisateurId) {
        this.produitId = produitId;
        this.entrepotSourceId = sourceId;
        this.entrepotDestinationId = destId;
        this.quantite = quantite;
        this.typeMouvement = "TRANSFERT";
        this.utilisateurId = utilisateurId;
    }
    
    // Getters
    public int getId() {
        return id;
    }
    
    public int getProduitId() {
        return produitId;
    }
    
    public int getEntrepotSourceId() {
        return entrepotSourceId;
    }
    
    public int getEntrepotDestinationId() {
        return entrepotDestinationId;
    }
    
    public int getQuantite() {
        return quantite;
    }
    
    public String getTypeMouvement() {
        return typeMouvement;
    }
    
    public String getMotif() {
        return motif;
    }
    
    public int getUtilisateurId() {
        return utilisateurId;
    }
    
    public Date getDateMouvement() {
        return dateMouvement;
    }
    
    // Setters
    public void setId(int id) {
        this.id = id;
    }
    
    public void setProduitId(int produitId) {
        this.produitId = produitId;
    }
    
    public void setEntrepotSourceId(int entrepotSourceId) {
        this.entrepotSourceId = entrepotSourceId;
    }
    
    public void setEntrepotDestinationId(int entrepotDestinationId) {
        this.entrepotDestinationId = entrepotDestinationId;
    }
    
    public void setQuantite(int quantite) {
        this.quantite = quantite;
    }
    
    public void setTypeMouvement(String typeMouvement) {
        this.typeMouvement = typeMouvement;
    }
    
    public void setMotif(String motif) {
        this.motif = motif;
    }
    
    public void setUtilisateurId(int utilisateurId) {
        this.utilisateurId = utilisateurId;
    }
    
    public void setDateMouvement(Date dateMouvement) {
        this.dateMouvement = dateMouvement;
    }
    
    @Override
    public String toString() {
        return "Mouvement{" +
               "id=" + id +
               ", produitId=" + produitId +
               ", quantite=" + quantite +
               ", type='" + typeMouvement + '\'' +
               ", date=" + dateMouvement +
               '}';
    }
}
