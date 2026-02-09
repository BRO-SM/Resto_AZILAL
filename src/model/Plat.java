package model;

import java.sql.Timestamp;

public class Plat {
    private int id;
    private String nom;
    private double prix;
    private String categorie;
    private String description;
    private String imagePath;
    private boolean disponible;
    private Timestamp createdAt;
    
    // Constructeurs
    public Plat() {}
    
    public Plat(String nom, double prix, String categorie, String description) {
        this.nom = nom;
        this.prix = prix;
        this.categorie = categorie;
        this.description = description;
        this.disponible = true;
    }
    
    // Getters et Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }
    
    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }
    
    public double getPrix() { return prix; }
    public void setPrix(double prix) { this.prix = prix; }
    
    public String getCategorie() { return categorie; }
    public void setCategorie(String categorie) { this.categorie = categorie; }
    
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    
    public String getImagePath() { return imagePath; }
    public void setImagePath(String imagePath) { this.imagePath = imagePath; }
    
    public boolean isDisponible() { return disponible; }
    public void setDisponible(boolean disponible) { this.disponible = disponible; }
    
    public Timestamp getCreatedAt() { return createdAt; }
    public void setCreatedAt(Timestamp createdAt) { this.createdAt = createdAt; }
    
    @Override
    public String toString() {
        return nom + " - " + prix + " DH (" + categorie + ")";
    }
}