// UtilisateurDAO.java
package com.logistico.dao;

import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import org.mindrot.jbcrypt.BCrypt;

import com.logistico.common.model.Utilisateur;

public class UtilisateurDAO {
    
    // Créer un utilisateur
    public Utilisateur create(Utilisateur utilisateur, String password) throws SQLException {
        String sql = "INSERT INTO utilisateur (nom, email, phone, password_hash, legal_status, tax_number, address, role) VALUES (?, ?, ?, ?, ?, ?, ?, ?) RETURNING id";
        
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, utilisateur.getNom());
            pstmt.setString(2, utilisateur.getEmail());
            pstmt.setString(3, utilisateur.getPhone());
            pstmt.setString(4, hashedPassword);
            pstmt.setString(5, utilisateur.getLegalStatus());
            pstmt.setString(6, utilisateur.getTaxNumber());
            pstmt.setString(7, utilisateur.getAddress());
            pstmt.setString(8, utilisateur.getRole() != null ? utilisateur.getRole() : "GESTIONNAIRE");
            
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                utilisateur.setId(rs.getInt(1));
            }
            return utilisateur;
        }
    }
    
    // Authentifier un utilisateur
    public Utilisateur authenticate(String email, String password) throws SQLException {
        String sql = "SELECT * FROM utilisateur WHERE email = ?";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                String hashedPassword = rs.getString("password_hash");
                if (BCrypt.checkpw(password, hashedPassword)) {
                    Utilisateur user = new Utilisateur();
                    user.setId(rs.getInt("id"));
                    user.setNom(rs.getString("nom"));
                    user.setEmail(rs.getString("email"));
                    user.setPhone(rs.getString("phone"));
                    user.setLegalStatus(rs.getString("legal_status"));
                    user.setTaxNumber(rs.getString("tax_number"));
                    user.setAddress(rs.getString("address"));
                    user.setRole(rs.getString("role"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    return user;
                }
            }
            return null;
        }
    }
    
    // Vérifier si email existe
    public boolean emailExists(String email) throws SQLException {
        String sql = "SELECT COUNT(*) FROM utilisateur WHERE email = ?";
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return rs.getInt(1) > 0;
            }
            return false;
        }
    }
}