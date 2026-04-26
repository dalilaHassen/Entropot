// StockDAO.java
package com.logistico.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.logistico.common.model.Stock;

public class StockDAO {
    
    // Mettre à jour le stock (ajouter ou retirer)
    public void updateStock(int produitId, int entrepotId, int quantiteChange) throws SQLException {
        String sql = "INSERT INTO stock (entrepot_id, produit_id, quantite, last_update) VALUES (?, ?, ?, NOW()) " +
                     "ON CONFLICT (entrepot_id, produit_id) DO UPDATE SET " +
                     "quantite = stock.quantite + ?, last_update = NOW()";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, entrepotId);
            pstmt.setInt(2, produitId);
            pstmt.setInt(3, quantiteChange);
            pstmt.setInt(4, quantiteChange);
            pstmt.executeUpdate();
        }
    }
    
    // Consulter le stock actuel
    public int getStock(int produitId, int entrepotId) throws SQLException {
        String sql = "SELECT quantite FROM stock WHERE produit_id = ? AND entrepot_id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, produitId);
            pstmt.setInt(2, entrepotId);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return rs.getInt("quantite");
            }
            return 0;
        }
    }
    
    // Obtenir tous les stocks
    public List<Stock> getAllStocks() throws SQLException {
        List<Stock> stocks = new ArrayList<>();
        String sql = "SELECT * FROM stock";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Stock stock = new Stock();
                stock.setId(rs.getInt("id"));
                stock.setEntrepotId(rs.getInt("entrepot_id"));
                stock.setProduitId(rs.getInt("produit_id"));
                stock.setQuantite(rs.getInt("quantite"));
                stock.setSeuilAlerte(rs.getInt("seuil_alerte"));
                stock.setLastUpdate(rs.getTimestamp("last_update"));
                stocks.add(stock);
            }
        }
        return stocks;
    }
    
    // Obtenir les alertes stock (quantité < seuil)
    public List<Stock> getAlertesStock() throws SQLException {
        List<Stock> alertes = new ArrayList<>();
        String sql = "SELECT * FROM stock WHERE quantite <= seuil_alerte";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Stock stock = new Stock();
                stock.setId(rs.getInt("id"));
                stock.setEntrepotId(rs.getInt("entrepot_id"));
                stock.setProduitId(rs.getInt("produit_id"));
                stock.setQuantite(rs.getInt("quantite"));
                stock.setSeuilAlerte(rs.getInt("seuil_alerte"));
                alertes.add(stock);
            }
        }
        return alertes;
    }
}