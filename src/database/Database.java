package database;

import java.sql.*;

public class Database {
    private static final String DB_URL = "jdbc:sqlite:restaurant.db";
    
    // Initialize the database and create tables
    public static void initDatabase() {
        try (Connection conn = DriverManager.getConnection(DB_URL)) {
            createTables(conn);
            System.out.println("✅ Base de données connectée avec succès!");
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion à la base de données: " + e.getMessage());
        }
    }

    private static void createTables(Connection conn) throws SQLException {
        String createPlatsTable = """
            CREATE TABLE IF NOT EXISTS plats (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                nom TEXT NOT NULL,
                prix REAL NOT NULL,
                categorie TEXT NOT NULL,
                description TEXT,
                image_path TEXT,
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                disponible BOOLEAN DEFAULT 1
            )
            """;

        String createCommandesTable = """
            CREATE TABLE IF NOT EXISTS commandes (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                numero_table INTEGER NOT NULL,
                client_nom TEXT NOT NULL,
                type TEXT NOT NULL,
                total REAL NOT NULL,
                statut TEXT DEFAULT 'En attente',
                created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
            )
            """;

        String createCommandeItemsTable = """
            CREATE TABLE IF NOT EXISTS commande_items (
                id INTEGER PRIMARY KEY AUTOINCREMENT,
                commande_id INTEGER NOT NULL,
                plat_id INTEGER NOT NULL,
                quantite INTEGER NOT NULL,
                prix_unitaire REAL NOT NULL,
                FOREIGN KEY (commande_id) REFERENCES commandes(id),
                FOREIGN KEY (plat_id) REFERENCES plats(id)
            )
            """;

        try (Statement stmt = conn.createStatement()) {
            stmt.execute(createPlatsTable);
            stmt.execute(createCommandesTable);
            stmt.execute(createCommandeItemsTable);
            System.out.println("✅ Tables créées avec succès!");

            // Add sample data if the tables are empty
            addSampleData(conn);
        }
    }

    private static void addSampleData(Connection conn) throws SQLException {
        String checkPlats = "SELECT COUNT(*) FROM plats";
        try (Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(checkPlats)) {
            if (rs.getInt(1) == 0) {
                String insertPlats = """
                    INSERT INTO plats (nom, prix, categorie, description, image_path) VALUES
                    ('Couscous Royal', 85.0, 'Plat Principal', 'Couscous traditionnel avec viande et légumes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\1.jpg'),
                    ('Tajine d''Agneau', 75.0, 'Plat Principal', 'Tajine d''agneau aux pruneaux et amandes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\2.jpg'),
                    ('Pastilla au Poulet', 65.0, 'Entrée', 'Feuilleté salé au poulet et aux amandes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\3.jpg'),
                    ('Harira Marocaine', 25.0, 'Soupe', 'Soupe traditionnelle marocaine','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\4.jpg'),
                    ('Méchoui', 120.0, 'Plat Principal', 'Agneau rôti aux épices marocaines','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\5.jpg'),
                    ('Salade Marocaine', 30.0, 'Entrée', 'Salade fraîche aux légumes et herbes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\6.jpg'),
                    ('Briouates aux Amandes', 20.0, 'Dessert', 'Feuilletés sucrés aux amandes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\7.jpg'),
                    ('Thé à la Menthe', 10.0, 'Boisson', 'Thé vert à la menthe fraîche','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\8.jpg'),
                    ('Rfissa', 60.0, 'Plat Principal', 'Plat traditionnel à base de msemen et poulet','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\9.jpg'),
                    ('Brochettes Kefta', 50.0, 'Plat Principal', 'Brochettes de viande hachée aux épices','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\10.jpg'),
                    ('Zaalouk', 18.0, 'Entrée', 'Purée d''aubergines épicée','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\11.jpg'),
                    ('Baghrir (Crêpes mille trous)', 12.0, 'Dessert', 'Crêpes légères servies au miel','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\12.jpg'),
                    ('Jus d''Orange Frais', 12.0, 'Boisson', 'Jus pressé naturel','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\13.jpg'),
                    ('Café Marocain', 8.0, 'Boisson', 'Café fort à la marocaine','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\14.jpg'),
                    ('Tajine de Poisson', 70.0, 'Plat Principal', 'Tajine de poisson aux légumes et citron','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\15.jpg'),
                    ('Dessert aux Dattes', 15.0, 'Dessert', 'Douceur traditionnelle aux dattes','C:\\Users\\PLATEFORME18\\Desktop\\JAVA\\RestoAZILAL\\src\\images\\16.jpg')
                    """;
                stmt.executeUpdate(insertPlats);
                System.out.println("📊 Données d'exemple ajoutées!");
                // Add example commandes and their items
                String checkCommandes = "SELECT COUNT(*) FROM commandes";
                try (Statement stmt2 = conn.createStatement();
                     ResultSet rs2 = stmt2.executeQuery(checkCommandes)) {
                    if (rs2.getInt(1) == 0) {
                        String insertCommande = "INSERT INTO commandes (numero_table, client_nom, type, total, statut) VALUES (?, ?, ?, ?, ?)";
                        String insertItem = "INSERT INTO commande_items (commande_id, plat_id, quantite, prix_unitaire) VALUES (?, ?, ?, ?)";

                        try (PreparedStatement pc = conn.prepareStatement(insertCommande, Statement.RETURN_GENERATED_KEYS);
                             PreparedStatement pi = conn.prepareStatement(insertItem)) {
                            // Commande 1
                            pc.setInt(1, 5);
                            pc.setString(2, "Ahmed");
                            pc.setString(3, "Sur place");
                            pc.setDouble(4, 135.0);
                            pc.setString(5, "En cours");
                            pc.executeUpdate();
                            try (ResultSet keys = pc.getGeneratedKeys()) {
                                if (keys.next()) {
                                    long cmdId = keys.getLong(1);
                                    pi.setLong(1, cmdId);
                                    pi.setInt(2, 1); // Couscous Royal
                                    pi.setInt(3, 1);
                                    pi.setDouble(4, 85.0);
                                    pi.executeUpdate();

                                    pi.setLong(1, cmdId);
                                    pi.setInt(2, 4); // Harira Marocaine
                                    pi.setInt(3, 2);
                                    pi.setDouble(4, 25.0);
                                    pi.executeUpdate();
                                }
                            }

                            // Commande 2
                            pc.setInt(1, 2);
                            pc.setString(2, "Fatima");
                            pc.setString(3, "À emporter");
                            pc.setDouble(4, 85.0);
                            pc.setString(5, "En attente");
                            pc.executeUpdate();
                            try (ResultSet keys2 = pc.getGeneratedKeys()) {
                                if (keys2.next()) {
                                    long cmdId2 = keys2.getLong(1);
                                    pi.setLong(1, cmdId2);
                                    pi.setInt(2, 10); // Brochettes Kefta
                                    pi.setInt(3, 1);
                                    pi.setDouble(4, 50.0);
                                    pi.executeUpdate();

                                    pi.setLong(1, cmdId2);
                                    pi.setInt(2, 12); // Baghrir
                                    pi.setInt(3, 1);
                                    pi.setDouble(4, 12.0);
                                    pi.executeUpdate();
                                }
                            }
                            // Commande 3
                            pc.setInt(1, 8);
                            pc.setString(2, "Omar");
                            pc.setString(3, "Sur place");
                            pc.setDouble(4, 15.0);
                            pc.setString(5, "En cours");
                            pc.executeUpdate();
                            try (ResultSet keys3 = pc.getGeneratedKeys()) {
                                if (keys3.next()) {
                                    long cmdId3 = keys3.getLong(1);
                                    pi.setLong(1, cmdId3);
                                    pi.setInt(2, 15); // Tajine de Poisson
                                    pi.setInt(3, 1);
                                    pi.setDouble(4, 70.0);
                                    pi.executeUpdate();
                                }
                            }

                            // Commande 4
                            pc.setInt(1, 4);
                            pc.setString(2, "Amina");
                            pc.setString(3, "Sur place");
                            pc.setDouble(4, 15.0);
                            pc.setString(5, "En cours");
                            pc.executeUpdate();
                            try (ResultSet keys4 = pc.getGeneratedKeys()) {
                                if (keys4.next()) {
                                    long cmdId4 = keys4.getLong(1);
                                    pi.setLong(1, cmdId4);
                                    pi.setInt(2, 16); // Dessert aux Dattes
                                    pi.setInt(3, 1);
                                    pi.setDouble(4, 15.0);
                                    pi.executeUpdate();
                                }
                            }
                        }

                        System.out.println("📦 Commandes d'exemple ajoutées!");
                    }
                }
            }
        }
    }
    
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(DB_URL);
        } catch (SQLException e) {
            System.err.println("❌ Erreur de connexion: " + e.getMessage());
            return null;
        }
    }

    public static void closeConnection() {
        // No-op: connections are created per-call and closed by callers (try-with-resources).
    }
}