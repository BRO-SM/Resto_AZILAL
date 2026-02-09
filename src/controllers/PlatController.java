package controllers;

import database.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import model.Plat;

public class PlatController {
    
    // Add new dish
    public static boolean ajouterPlat(Plat plat) {
        String sql = "INSERT INTO plats (nom, prix, categorie, description, image_path, disponible) VALUES (?, ?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, plat.getNom());
            pstmt.setDouble(2, plat.getPrix());
            pstmt.setString(3, plat.getCategorie());
            pstmt.setString(4, plat.getDescription());
            pstmt.setString(5, plat.getImagePath());
            pstmt.setBoolean(6, plat.isDisponible());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur d'ajout de plat: " + e.getMessage());
            return false;
        }
    }
    
    // Modify dish
    public static boolean modifierPlat(Plat plat) {
        String sql = "UPDATE plats SET nom = ?, prix = ?, categorie = ?, description = ?, image_path = ?, disponible = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, plat.getNom());
            pstmt.setDouble(2, plat.getPrix());
            pstmt.setString(3, plat.getCategorie());
            pstmt.setString(4, plat.getDescription());
            pstmt.setString(5, plat.getImagePath());
            pstmt.setBoolean(6, plat.isDisponible());
            pstmt.setInt(7, plat.getId());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de modification de plat: " + e.getMessage());
            return false;
        }
    }
    
    // Delete dish
    public static boolean supprimerPlat(int id) {
        String sql = "DELETE FROM plats WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de suppression de plat: " + e.getMessage());
            return false;
        }
    }
    
    // Get all dishes
    public static List<Plat> getAllPlats() {
        List<Plat> plats = new ArrayList<>();
        String sql = "SELECT * FROM plats ORDER BY id DESC";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Plat plat = new Plat();
                plat.setId(rs.getInt("id"));
                plat.setNom(rs.getString("nom"));
                plat.setPrix(rs.getDouble("prix"));
                plat.setCategorie(rs.getString("categorie"));
                plat.setDescription(rs.getString("description"));
                plat.setImagePath(rs.getString("image_path"));
                plat.setDisponible(rs.getBoolean("disponible"));
                plat.setCreatedAt(rs.getTimestamp("created_at"));
                
                plats.add(plat);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération des plats: " + e.getMessage());
        }
        
        return plats;
    }
    
    // Search dishes
    public static List<Plat> rechercherPlats(String critere, String valeur) {
        List<Plat> plats = new ArrayList<>();
        String sql;
        PreparedStatement pstmt = null;
        ResultSet rs = null;
        
        try (Connection conn = Database.getConnection()) {
            switch (critere) {
                case "Nom":
                    sql = "SELECT * FROM plats WHERE nom LIKE ? ORDER BY nom";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, "%" + valeur + "%");
                    break;
                case "Catégorie":
                    sql = "SELECT * FROM plats WHERE categorie = ? ORDER BY nom";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setString(1, valeur);
                    break;
                case "Prix":
                    sql = "SELECT * FROM plats WHERE prix <= ? ORDER BY prix";
                    pstmt = conn.prepareStatement(sql);
                    pstmt.setDouble(1, Double.parseDouble(valeur));
                    break;
                default: // Tous
                    sql = "SELECT * FROM plats ORDER BY id DESC";
                    pstmt = conn.prepareStatement(sql);
                    break;
            }
            
            rs = pstmt.executeQuery();
            
            while (rs.next()) {
                Plat plat = new Plat();
                plat.setId(rs.getInt("id"));
                plat.setNom(rs.getString("nom"));
                plat.setPrix(rs.getDouble("prix"));
                plat.setCategorie(rs.getString("categorie"));
                plat.setDescription(rs.getString("description"));
                plat.setImagePath(rs.getString("image_path"));
                plat.setDisponible(rs.getBoolean("disponible"));
                plat.setCreatedAt(rs.getTimestamp("created_at"));
                
                plats.add(plat);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de recherche: " + e.getMessage());
        } finally {
            try {
                if (rs != null) rs.close();
                if (pstmt != null) pstmt.close();
            } catch (SQLException e) {
                e.printStackTrace();
            }
        }
        
        return plats;
    }
    
    // Get dish by ID
    public static Plat getPlatById(int id) {
        String sql = "SELECT * FROM plats WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, id);
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                Plat plat = new Plat();
                plat.setId(rs.getInt("id"));
                plat.setNom(rs.getString("nom"));
                plat.setPrix(rs.getDouble("prix"));
                plat.setCategorie(rs.getString("categorie"));
                plat.setDescription(rs.getString("description"));
                plat.setImagePath(rs.getString("image_path"));
                plat.setDisponible(rs.getBoolean("disponible"));
                plat.setCreatedAt(rs.getTimestamp("created_at"));
                return plat;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération du plat: " + e.getMessage());
        }
        
        return null;
    }
}