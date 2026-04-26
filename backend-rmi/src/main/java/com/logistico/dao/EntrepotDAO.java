package com.logistico.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.logistico.common.model.Entrepot;

public class EntrepotDAO {
    
    // CREATE - Ajouter un entrepôt
    public Entrepot create(Entrepot entrepot) throws SQLException {
        String sql = "INSERT INTO entrepot (nom, localisation, capacite_max, utilisateur_id) VALUES (?, ?, ?, ?) RETURNING id";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, entrepot.getNom());
            pstmt.setString(2, entrepot.getLocalisation());
            pstmt.setInt(3, entrepot.getCapaciteMax());
            pstmt.setInt(4, entrepot.getUtilisateurId());
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                entrepot.setId(rs.getInt("id"));
            }
            return entrepot;
        }
    }
    
    // READ - Trouver un entrepôt par ID
    public Entrepot findById(int id) throws SQLException {
        String sql = "SELECT * FROM entrepot WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                return mapResultSetToEntrepot(rs);
            }
            return null;
        }
    }
    
    // READ - Tous les entrepôts
    public List<Entrepot> findAll() throws SQLException {
        List<Entrepot> entrepots = new ArrayList<>();
        String sql = "SELECT * FROM entrepot ORDER BY id";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                entrepots.add(mapResultSetToEntrepot(rs));
            }
        }
        return entrepots;
    }
    
    // READ - Entrepôts par utilisateur
    public List<Entrepot> findByUtilisateurId(int utilisateurId) throws SQLException {
        List<Entrepot> entrepots = new ArrayList<>();
        String sql = "SELECT * FROM entrepot WHERE utilisateur_id = ? ORDER BY id";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, utilisateurId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                entrepots.add(mapResultSetToEntrepot(rs));
            }
        }
        return entrepots;
    }
    
    // UPDATE - Mettre à jour un entrepôt
    public Entrepot update(Entrepot entrepot) throws SQLException {
        String sql = "UPDATE entrepot SET nom = ?, localisation = ?, capacite_max = ? WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, entrepot.getNom());
            pstmt.setString(2, entrepot.getLocalisation());
            pstmt.setInt(3, entrepot.getCapaciteMax());
            pstmt.setInt(4, entrepot.getId());
            
            int affectedRows = pstmt.executeUpdate();
            if (affectedRows > 0) {
                return entrepot;
            }
            return null;
        }
    }
    
    // DELETE - Supprimer un entrepôt
    public boolean delete(int id) throws SQLException {
        String sql = "DELETE FROM entrepot WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            int affectedRows = pstmt.executeUpdate();
            return affectedRows > 0;
        }
    }
    
    // Vérifier si un entrepôt existe
    public boolean exists(int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM entrepot WHERE id = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
    
    // Compter le nombre d'entrepôts
    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM entrepot";
        
        try (Statement stmt = DataBaseConnection.getConnection().createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            if (rs.next()) {
                return rs.getInt(1);
            }
            return 0;
        }
    }
    
    // Mapper ResultSet vers Entrepot
    private Entrepot mapResultSetToEntrepot(ResultSet rs) throws SQLException {
        Entrepot entrepot = new Entrepot();
        entrepot.setId(rs.getInt("id"));
        entrepot.setNom(rs.getString("nom"));
        entrepot.setLocalisation(rs.getString("localisation"));
        entrepot.setCapaciteMax(rs.getInt("capacite_max"));
        entrepot.setUtilisateurId(rs.getInt("utilisateur_id"));
        return entrepot;
    }
}