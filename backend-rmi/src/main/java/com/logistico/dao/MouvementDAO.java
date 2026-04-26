// MouvementDAO.java
package com.logistico.dao;

import com.logistico.common.model.Mouvement;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MouvementDAO {
    
    // Enregistrer un mouvement
    public void enregistrerMouvement(Mouvement mouvement) throws SQLException {
        String sql = "INSERT INTO mouvement (produit_id, entrepot_source_id, entrepot_destination_id, " +
                     "quantite, type_mouvement, motif, utilisateur_id) VALUES (?, ?, ?, ?, ?, ?, ?)";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, mouvement.getProduitId());
            
            if (mouvement.getEntrepotSourceId() > 0) {
                pstmt.setInt(2, mouvement.getEntrepotSourceId());
            } else {
                pstmt.setNull(2, Types.INTEGER);
            }
            
            if (mouvement.getEntrepotDestinationId() > 0) {
                pstmt.setInt(3, mouvement.getEntrepotDestinationId());
            } else {
                pstmt.setNull(3, Types.INTEGER);
            }
            
            pstmt.setInt(4, mouvement.getQuantite());
            pstmt.setString(5, mouvement.getTypeMouvement());
            pstmt.setString(6, mouvement.getMotif());
            pstmt.setInt(7, mouvement.getUtilisateurId());
            
            pstmt.executeUpdate();
        }
    }
    
    // Historique par produit/entrepot
    public List<Mouvement> getHistorique(int produitId, int entrepotId) throws SQLException {
        List<Mouvement> mouvements = new ArrayList<>();
        String sql = "SELECT * FROM mouvement WHERE produit_id = ? AND (entrepot_source_id = ? OR entrepot_destination_id = ?) " +
                     "ORDER BY date_mouvement DESC LIMIT 100";
        
        try (PreparedStatement pstmt = DataBaseConnection.getConnection().prepareStatement(sql)) {
            pstmt.setInt(1, produitId);
            pstmt.setInt(2, entrepotId);
            pstmt.setInt(3, entrepotId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Mouvement m = new Mouvement();
                m.setId(rs.getInt("id"));
                m.setProduitId(rs.getInt("produit_id"));
                m.setEntrepotSourceId(rs.getInt("entrepot_source_id"));
                m.setEntrepotDestinationId(rs.getInt("entrepot_destination_id"));
                m.setQuantite(rs.getInt("quantite"));
                m.setTypeMouvement(rs.getString("type_mouvement"));
                m.setMotif(rs.getString("motif"));
                m.setUtilisateurId(rs.getInt("utilisateur_id"));
                m.setDateMouvement(rs.getTimestamp("date_mouvement"));
                mouvements.add(m);
            }
        }
        return mouvements;
    }
}