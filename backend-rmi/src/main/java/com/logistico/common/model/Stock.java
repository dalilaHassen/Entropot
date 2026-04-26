// Stock.java
package com.logistico.common.model;

import java.io.Serializable;
import java.util.Date;

public class Stock implements Serializable {
    private static final long serialVersionUID = 1L;
    
    private int id;
    private int entrepotId;
    private int produitId;
    private int quantite;
    private int seuilAlerte;
    private Date lastUpdate;
    
    // Constructeurs
    public Stock() {}
    
    public Stock(int entrepotId, int produitId, int quantite) {
        this.entrepotId = entrepotId;
        this.produitId = produitId;
        this.quantite = quantite;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getEntrepotId() { return entrepotId; }
    public void setEntrepotId(int entrepotId) { this.entrepotId = entrepotId; }
    
    public int getProduitId() { return produitId; }
    public void setProduitId(int produitId) { this.produitId = produitId; }
    
    public int getQuantite() { return quantite; }
    public void setQuantite(int quantite) { this.quantite = quantite; }
    
    public int getSeuilAlerte() { return seuilAlerte; }
    public void setSeuilAlerte(int seuilAlerte) { this.seuilAlerte = seuilAlerte; }
    
    public Date getLastUpdate() { return lastUpdate; }
    public void setLastUpdate(Date lastUpdate) { this.lastUpdate = lastUpdate; }
}