package model;

import java.sql.Timestamp;
import java.util.List;

public class Commande {
    private int id;
    private int numeroTable;
    private String clientNom;
    private String type; // Sur place, À emporter, Livraison
    private double total;
    private String statut; // En attente, En cours, Terminée, Annulée
    private Timestamp createdAt;
    private List<CommandeItem> items;
    
    // Constructeurs
    public Commande() {
        this.statut = "En attente";
    }
    
    public Commande(int numeroTable, String clientNom, String type) {
        this.numeroTable = numeroTable;
        this.clientNom = clientNom;
        this.type = type;
        this.statut = "En attente";
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public int getNumeroTable() { return numeroTable; }
    public void setNumeroTable(int numeroTable) { this.numeroTable = numeroTable; }
    
    public String getClientNom() { return clientNom; }
    public void setClientNom(String clientNom) { this.clientNom = clientNom; }
    
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    
    public double getTotal() { return total; }
    public void setTotal(double total) { this.total = total; }
    
    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    public List<CommandeItem> getItems() { return items; }
    public void setItems(List<CommandeItem> items) { this.items = items; }
    
    // Calculate total from items
    public void calculerTotal() {
        if (items != null) {
            total = items.stream()
                .mapToDouble(item -> item.getQuantite() * item.getPrixUnitaire())
                .sum();
        }
    }
}