package com.logistico.dao;

import com.logistico.common.model.Produit;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

public class ProduitDAO {
    
    // CREATE - Ajouter un produit
    public Produit create(Produit produit) throws SQLException {
        String sql = "INSERT INTO produit (nom, reference, description, prix_unitaire) VALUES (?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, produit.getNom());
            
            pstmt.setDouble(4, produit.getPrixUnitaire());  // Correction: setDouble au lieu de setDouble (était déjà correct)
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                produit.setId(rs.getInt("id"));
            }
            return produit;
        }
    }
    
    // READ - Trouver un produit par ID
    public Produit findById(int id) throws SQLException {
        String sql = "SELECT * FROM produit WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Produit produit = new Produit();
                produit.setId(rs.getInt("id"));
                produit.setNom(rs.getString("nom"));
               
                produit.setPrixUnitaire(rs.getDouble("prix_unitaire"));  // Correction: getDouble au lieu de getDouble("prix")
                return produit;
            }
            return null;
        }
    }
    
    // READ - Trouver un produit par référence
    public Produit findByReference(String reference) throws SQLException {
        String sql = "SELECT * FROM produit WHERE reference = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reference);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Produit produit = new Produit();
                produit.setId(rs.getInt("id"));
                produit.setNom(rs.getString("nom"));
                produit.setReference(rs.getString("reference"));
                produit.setDescription(rs.getString("description"));
                produit.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                return produit;
            }
            return null;
        }
    }
    
    // READ - Tous les produits
    public List<Produit> findAll() throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produit ORDER BY id";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Produit produit = new Produit();
                produit.setId(rs.getInt("id"));
                produit.setNom(rs.getString("nom"));
                produit.setReference(rs.getString("reference"));
                produit.setDescription(rs.getString("description"));
                produit.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                produits.add(produit);
            }
        }
        return produits;
    }
    
    // READ - Recherche par nom
    public List<Produit> searchByNom(String searchTerm) throws SQLException {
        List<Produit> produits = new ArrayList<>();
        String sql = "SELECT * FROM produit WHERE LOWER(nom) LIKE ? ORDER BY nom";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, "%" + searchTerm.toLowerCase() + "%");
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Produit produit = new Produit();
                produit.setId(rs.getInt("id"));
                produit.setNom(rs.getString("nom"));
                produit.setReference(rs.getString("reference"));
                produit.setDescription(rs.getString("description"));
                produit.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                produits.add(produit);
            }
        }
        return produits;
    }
    
    // UPDATE - Mettre à jour un produit
    public Produit update(Produit produit) throws SQLException {
        String sql = "UPDATE produit SET nom = ?, reference = ?, description = ?, prix_unitaire = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, produit.getNom());
            pstmt.setString(2, produit.getReference());
            pstmt.setString(3, produit.getDescription());
            pstmt.setDouble(4, produit.getPrixUnitaire());
            pstmt.setInt(5, produit.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return produit;
            }
            return null;
        }
    }
    
    // DELETE - Supprimer un produit
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM produit WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // Vérifier si un produit existe
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produit WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    // Vérifier si une référence existe
    public boolean referenceExists(String reference) throws SQLException {
        String sql = "SELECT COUNT(*) FROM produit WHERE reference = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, reference);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    // Compter le nombre de produits
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM produit";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
}