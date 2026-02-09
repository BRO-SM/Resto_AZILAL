package controllers;

import database.Database;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import model.Commande;
import model.CommandeItem;

public class CommandeController {
    
    // Create new order
    public static int creerCommande(Commande commande) {
        String sql = "INSERT INTO commandes (numero_table, client_nom, type, total, statut) VALUES (?, ?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            
            pstmt.setInt(1, commande.getNumeroTable());
            pstmt.setString(2, commande.getClientNom());
            pstmt.setString(3, commande.getType());
            pstmt.setDouble(4, commande.getTotal());
            pstmt.setString(5, commande.getStatut());
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                ResultSet rs = pstmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1); // Retourner l'ID généré
                }
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de création de commande: " + e.getMessage());
        }
        
        return -1;
    }
    
    // Add item to order
    public static boolean ajouterItemCommande(int commandeId, CommandeItem item) {
        String sql = "INSERT INTO commande_items (commande_id, plat_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, commandeId);
            pstmt.setInt(2, item.getPlatId());
            pstmt.setInt(3, item.getQuantite());
            pstmt.setDouble(4, item.getPrixUnitaire());
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur d'ajout d'item: " + e.getMessage());
            return false;
        }
    }
    
    // Get all orders
    public static List<Commande> getAllCommandes() {
        List<Commande> commandes = new ArrayList<>();
        String sql = "SELECT * FROM commandes ORDER BY created_at DESC";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                Commande cmd = new Commande();
                cmd.setId(rs.getInt("id"));
                cmd.setNumeroTable(rs.getInt("numero_table"));
                cmd.setClientNom(rs.getString("client_nom"));
                cmd.setType(rs.getString("type"));
                cmd.setTotal(rs.getDouble("total"));
                cmd.setStatut(rs.getString("statut"));
                cmd.setCreatedAt(rs.getTimestamp("created_at"));
                
                // Récupérer les items
                cmd.setItems(getCommandeItems(cmd.getId()));
                
                commandes.add(cmd);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération des commandes: " + e.getMessage());
        }
        
        return commandes;
    }
    
    // Get order items
    private static List<CommandeItem> getCommandeItems(int commandeId) {
        List<CommandeItem> items = new ArrayList<>();
        String sql = """
            SELECT ci.*, p.nom as plat_nom 
            FROM commande_items ci 
            JOIN plats p ON ci.plat_id = p.id 
            WHERE ci.commande_id = ?
            """;
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setInt(1, commandeId);
            ResultSet rs = pstmt.executeQuery();
            
            while (rs.next()) {
                CommandeItem item = new CommandeItem();
                item.setId(rs.getInt("id"));
                item.setCommandeId(rs.getInt("commande_id"));
                item.setPlatId(rs.getInt("plat_id"));
                item.setPlatNom(rs.getString("plat_nom"));
                item.setQuantite(rs.getInt("quantite"));
                item.setPrixUnitaire(rs.getDouble("prix_unitaire"));
                
                items.add(item);
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération des items: " + e.getMessage());
        }
        
        return items;
    }
    
    // Update order status
    public static boolean updateStatutCommande(int commandeId, String nouveauStatut) {
        String sql = "UPDATE commandes SET statut = ? WHERE id = ?";
        
        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, nouveauStatut);
            pstmt.setInt(2, commandeId);
            
            int rows = pstmt.executeUpdate();
            return rows > 0;
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de mise à jour du statut: " + e.getMessage());
            return false;
        }
    }
    
    // Get statistics
    public static double getTotalVentes() {
        String sql = "SELECT SUM(total) as total_ventes FROM commandes WHERE statut = 'Terminée'";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                double val = rs.getDouble("total_ventes");
                System.out.println("[DEBUG] getTotalVentes -> " + val);
                return val;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de calcul des ventes: " + e.getMessage());
        }
        
        return 0;
    }
    
    public static int getNombreCommandes() {
        String sql = "SELECT COUNT(*) as total_commandes FROM commandes";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int val = rs.getInt("total_commandes");
                System.out.println("[DEBUG] getNombreCommandes -> " + val);
                return val;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de comptage des commandes: " + e.getMessage());
        }
        
        return 0;
    }
    
    public static int getCommandesEnCours() {
        String sql = "SELECT COUNT(*) as en_cours FROM commandes WHERE statut = 'En cours'";
        
        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            if (rs.next()) {
                int val = rs.getInt("en_cours");
                System.out.println("[DEBUG] getCommandesEnCours -> " + val);
                return val;
            }
            
        } catch (SQLException e) {
            System.err.println("❌ Erreur de comptage des commandes en cours: " + e.getMessage());
        }
        
        return 0;
    }

    // Get counts grouped by statut (En attente, En cours, Terminée, Annulée)
    public static Map<String, Integer> getCountsByStatut() {
        Map<String, Integer> counts = new HashMap<>();
        String sql = "SELECT statut, COUNT(*) as cnt FROM commandes GROUP BY statut";

        try (Connection conn = Database.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                String s = rs.getString("statut");
                int c = rs.getInt("cnt");
                counts.put(s, c);
                System.out.println("[DEBUG] statut=" + s + " count=" + c);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération des comptes par statut: " + e.getMessage());
        }

        return counts;
    }

    // Get top sold plats (name and total quantity) limited by `limit`.
    // Returns a list of string arrays: [plat_nom, quantity]
    public static List<String[]> getTopPlats(int limit) {
        List<String[]> top = new LinkedList<>();
        String sql = "SELECT p.nom as plat_nom, SUM(ci.quantite) as sold " +
                     "FROM commande_items ci JOIN plats p ON ci.plat_id = p.id " +
                     "GROUP BY p.id ORDER BY sold DESC LIMIT ?";

        try (Connection conn = Database.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, limit);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    String name = rs.getString("plat_nom");
                    int sold = rs.getInt("sold");
                    top.add(new String[]{name, String.valueOf(sold)});
                    System.out.println("[DEBUG] TopPlat: " + name + " -> " + sold);
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur de récupération des top plats: " + e.getMessage());
        }

        return top;
    }
}