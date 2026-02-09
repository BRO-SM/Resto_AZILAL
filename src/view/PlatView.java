package view;

import java.awt.*;
import java.io.File;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.StandardCopyOption;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.Plat;

public class PlatView {
    private static JPanel contentPanel;
    private static CardLayout cardLayout;
    private static JTable searchTable;
    private static DefaultTableModel tableModel;
    private static JPanel menuPanel; // Panel du menu principal (réutilisable pour refresh)
    
    // Helper method to get the images folder path in the project
    private static File getImagesFolderPath() {
        String currentDir = System.getProperty("user.dir");
        File imagesFolder = new File(currentDir, "src/view/images");
        if (!imagesFolder.exists()) {
            imagesFolder.mkdirs();
        }
        return imagesFolder;
    }
    
    // Helper method to copy image to images folder
    private static String copyImageToFolder(File sourceFile) {
        try {
            File imagesFolder = getImagesFolderPath();
            String fileName = sourceFile.getName();
            File destFile = new File(imagesFolder, fileName);
            
            // If file already exists, add a timestamp to make it unique
            if (destFile.exists()) {
                String nameWithoutExt = fileName.substring(0, fileName.lastIndexOf('.'));
                String extension = fileName.substring(fileName.lastIndexOf('.'));
                long timestamp = System.currentTimeMillis();
                fileName = nameWithoutExt + "_" + timestamp + extension;
                destFile = new File(imagesFolder, fileName);
            }
            
            // Copy the file
            Files.copy(sourceFile.toPath(), destFile.toPath(), StandardCopyOption.REPLACE_EXISTING);
            return destFile.getAbsolutePath();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(null,
                "❌ Erreur lors de la copie de l'image: " + e.getMessage(),
                "Erreur de copie",
                JOptionPane.ERROR_MESSAGE);
            return null;
        }
    }
    
    // Helper method to delete image from images folder
    private static void deleteImageFile(String imagePath) {
        if (imagePath == null || imagePath.isEmpty()) {
            return; // No image to delete
        }
        
        try {
            File imageFile = new File(imagePath);
            // Only delete if the file exists and is in the project's images folder
            File imagesFolder = getImagesFolderPath();
            if (imageFile.exists() && imageFile.getAbsolutePath().startsWith(imagesFolder.getAbsolutePath())) {
                if (imageFile.delete()) {
                    System.out.println("✅ Image supprimée: " + imagePath);
                } else {
                    System.err.println("⚠️ Impossible de supprimer l'image: " + imagePath);
                }
            }
        } catch (Exception e) {
            System.err.println("❌ Erreur lors de la suppression de l'image: " + e.getMessage());
        }
    }
    
    // Function to create the control panel
    public static JPanel createControlPanel() {
        JPanel panelControl = new JPanel(new BorderLayout());
        panelControl.setBackground(new Color(245, 245, 245));
        
        // ======= Part 1: Buttons panel =======
        JPanel buttonPanel = createButtonPanel();
        
        // ======= Part 2: Dynamic content panel =======
        contentPanel = new JPanel();
        cardLayout = new CardLayout();
        contentPanel.setLayout(cardLayout);
        contentPanel.setBackground(Color.WHITE);
        
        // Create different panels for each button
        contentPanel.add(createAddPanel(), "ADD");
        contentPanel.add(createModifyPanel(), "MODIFY");
        contentPanel.add(createSearchPanel(), "SEARCH");
        contentPanel.add(createDeletePanel(), "DELETE");
        
        // Add components to the main panel
        panelControl.add(buttonPanel, BorderLayout.NORTH);
        panelControl.add(contentPanel, BorderLayout.CENTER);
        
        return panelControl;
    }
    
    // ======= Function to create button panel =======
    private static JPanel createButtonPanel() {
        JPanel buttonPanel = new JPanel(new GridLayout(1, 5, 5, 0));
        buttonPanel.setBackground(new Color(245, 245, 245));
        buttonPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            "Actions sur les Plats",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            new Color(70, 130, 180)
        ));
        
        // Create buttons with responsive sizes
        JButton ajouterBtn = createActionButton("➕ Ajouter", new Color(46, 204, 113));
        JButton modifierBtn = createActionButton("✏️ Modifier", new Color(52, 152, 219));
        JButton rechercherBtn = createActionButton("🔍 Rechercher", new Color(155, 89, 182));
        JButton supprimerBtn = createActionButton("🗑️ Supprimer", new Color(231, 76, 60));
        
        // Add ActionListeners to buttons
        ajouterBtn.addActionListener(e -> showCard("ADD"));
        modifierBtn.addActionListener(e -> showCard("MODIFY"));
        rechercherBtn.addActionListener(e -> {
            showCard("SEARCH");
            loadAllPlatsInTable(); // Load data when opening the search panel
        });
        supprimerBtn.addActionListener(e -> showCard("DELETE"));
        
        // Add buttons to the panel
        buttonPanel.add(ajouterBtn);
        buttonPanel.add(modifierBtn);
        buttonPanel.add(rechercherBtn);
        buttonPanel.add(supprimerBtn);
        
        return buttonPanel;
    }
    
    // Helper to show the requested card
    private static void showCard(String cardName) {
        if (cardLayout != null && contentPanel != null) {
            cardLayout.show(contentPanel, cardName);
        }
    }
    
    // ======= Function to create a responsive-style button =======
    private static JButton createActionButton(String text, Color bgColor) {
        JButton button = new JButton("<html><center>" + text + "</center></html>");
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 5, 10, 5));
        
        // Make the button responsive to any size
        button.setPreferredSize(new Dimension(80, 50));
        button.setMinimumSize(new Dimension(70, 45));
        button.setMaximumSize(new Dimension(200, 60));
        
        // Interactive effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor);
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
            
            public void mousePressed(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker().darker());
            }
            
            public void mouseReleased(java.awt.event.MouseEvent evt) {
                button.setBackground(bgColor.darker());
            }
        });
        
        return button;
    }
    
    // ======= Add panel (responsive design) - with auto-refresh of the list =======
    private static JPanel createAddPanel() {
        JPanel addPanel = new JPanel(new BorderLayout(10, 10));
        addPanel.setBackground(Color.WHITE);
        
        JPanel formContainer = new JPanel(new GridBagLayout());
        formContainer.setBackground(Color.WHITE);
        formContainer.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 8, 8, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Form title
        gbc.gridx = 0;
        gbc.gridy = 0;
        gbc.gridwidth = 2;
        JLabel titleLabel = new JLabel("➕ Ajouter un nouveau plat", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 16));
        titleLabel.setForeground(new Color(46, 204, 113));
        formContainer.add(titleLabel, gbc);
        
        // Input fields
        gbc.gridwidth = 1;
        gbc.gridy = 1;
        
        // Dish name
        gbc.gridx = 0;
        JLabel nomLabel = new JLabel("Nom du plat *:");
        nomLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formContainer.add(nomLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JTextField nomField = new JTextField();
        formContainer.add(nomField, gbc);
        
        // Price
        gbc.gridy = 2;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel prixLabel = new JLabel("Prix (DH) *:");
        prixLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formContainer.add(prixLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JTextField prixField = new JTextField();
        formContainer.add(prixField, gbc);
        
        // Category
        gbc.gridy = 3;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel categorieLabel = new JLabel("Catégorie *:");
        categorieLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formContainer.add(categorieLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        String[] categories = {"Entrée", "Plat Principal", "Dessert", "Boisson", "Salade"};
        JComboBox<String> categorieCombo = new JComboBox<>(categories);
        categorieCombo.setPreferredSize(new Dimension(150, 25));
        formContainer.add(categorieCombo, gbc);
        
        // Image
        gbc.gridy = 4;
        gbc.gridx = 0;
        gbc.weightx = 0;
        JLabel imageLabel = new JLabel("Image:");
        imageLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formContainer.add(imageLabel, gbc);
        gbc.gridx = 1;
        gbc.weightx = 1.0;
        JPanel imagePanel = new JPanel(new BorderLayout(5, 0));
        JTextField imageField = new JTextField();
        JButton parcourirBtn = new JButton("Parcourir");
        parcourirBtn.setBackground(new Color(52, 152, 219));
        parcourirBtn.setForeground(Color.WHITE);
        parcourirBtn.setPreferredSize(new Dimension(90, 25));
        imagePanel.add(imageField, BorderLayout.CENTER);
        imagePanel.add(parcourirBtn, BorderLayout.EAST);
        formContainer.add(imagePanel, gbc);
        
        // Description
        gbc.gridy = 5;
        gbc.gridx = 0;
        JLabel descLabel = new JLabel("Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 12));
        formContainer.add(descLabel, gbc);
        gbc.gridx = 1;
        gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea descArea = new JTextArea(3, 20);
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        JScrollPane scrollPane = new JScrollPane(descArea);
        scrollPane.setPreferredSize(new Dimension(200, 80));
        formContainer.add(scrollPane, gbc);
        
        // Add button
        gbc.gridy = 6;
        gbc.gridx = 0;
        gbc.gridwidth = 2;
        gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.CENTER;
        JButton ajouterBtn = new JButton("✅ Confirmer l'ajout");
        ajouterBtn.setBackground(new Color(46, 204, 113));
        ajouterBtn.setForeground(Color.WHITE);
        ajouterBtn.setFont(new Font("Arial", Font.BOLD, 13));
        ajouterBtn.setPreferredSize(new Dimension(180, 35));
        formContainer.add(ajouterBtn, gbc);
        
        // Add ActionListener
        ajouterBtn.addActionListener(e -> {
            String nom = nomField.getText().trim();
            String prixText = prixField.getText().trim();
            
            if (nom.isEmpty() || prixText.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez remplir tous les champs obligatoires (*)!",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                double prix = Double.parseDouble(prixText);
                if (prix <= 0) {
                    JOptionPane.showMessageDialog(null,
                        "Le prix doit être supérieur à 0!",
                        "Prix invalide",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String categorie = (String) categorieCombo.getSelectedItem();
                String description = descArea.getText().trim();
                String imagePath = imageField.getText().trim();
                
                // Create Plat object
                Plat plat = new Plat(nom, prix, categorie, description);
                plat.setImagePath(imagePath);
                
                // Use Controller to save data
                boolean success = controllers.PlatController.ajouterPlat(plat);
                
                if (success) {
                    JOptionPane.showMessageDialog(null,
                        "✅ Plat '" + nom + "' ajouté avec succès!\n" +
                        "Prix: " + prix + " DH\n" +
                        "Catégorie: " + categorie,
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Reset fields
                    nomField.setText("");
                    prixField.setText("");
                    categorieCombo.setSelectedIndex(0);
                    imageField.setText("");
                    descArea.setText("");
                    
                    // Refresh menu panel
                    refreshMenuPanel();
                    
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Erreur lors de l'ajout du plat!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "❌ Prix invalide! Veuillez entrer un nombre valide.",
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // Browse button
        parcourirBtn.addActionListener(e -> {
            JFileChooser fileChooser = new JFileChooser();
            fileChooser.setDialogTitle("Sélectionner une image");
            fileChooser.setFileFilter(new javax.swing.filechooser.FileFilter() {
                public boolean accept(File f) {
                    return f.isDirectory() || 
                           f.getName().toLowerCase().endsWith(".jpg") ||
                           f.getName().toLowerCase().endsWith(".jpeg") ||
                           f.getName().toLowerCase().endsWith(".png") ||
                           f.getName().toLowerCase().endsWith(".gif");
                }
                public String getDescription() {
                    return "Images (JPG, JPEG, PNG, GIF)";
                }
            });
            
            int result = fileChooser.showOpenDialog(null);
            if (result == JFileChooser.APPROVE_OPTION) {
                File selectedFile = fileChooser.getSelectedFile();
                String copiedImagePath = copyImageToFolder(selectedFile);
                
                if (copiedImagePath != null) {
                    imageField.setText(copiedImagePath);
                    JOptionPane.showMessageDialog(null,
                        "✅ Image copiée avec succès dans le dossier 'images'!",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                }
            }
        });
        
        addPanel.add(formContainer, BorderLayout.CENTER);
        return addPanel;
    }
    
    // ======= Modify panel (responsive design) - with auto-refresh of the list =======
    private static JPanel createModifyPanel() {
        JPanel modifyPanel = new JPanel(new BorderLayout(10, 10));
        modifyPanel.setBackground(Color.WHITE);
        modifyPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Search panel
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(52, 152, 219), 1),
            "Rechercher un plat à modifier",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            new Color(52, 152, 219)
        ));
        
        JPanel searchInputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        searchInputPanel.setBackground(Color.WHITE);
        searchInputPanel.add(new JLabel("ID du plat:"));
        JTextField searchIdField = new JTextField(10);
        searchInputPanel.add(searchIdField);
        
        JButton searchBtn = new JButton("🔍 Rechercher");
        searchBtn.setBackground(new Color(52, 152, 219));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setPreferredSize(new Dimension(120, 30));
        searchInputPanel.add(searchBtn);
        
        searchPanel.add(searchInputPanel, BorderLayout.CENTER);
        
        // Edit panel (hidden by default)
        JPanel editPanel = new JPanel(new GridBagLayout());
        editPanel.setBackground(Color.WHITE);
        editPanel.setBorder(BorderFactory.createTitledBorder("Modifier les détails du plat"));
        editPanel.setVisible(false);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Edit fields
        gbc.gridx = 0; gbc.gridy = 0;
        editPanel.add(new JLabel("Nom *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField nomField = new JTextField();
        editPanel.add(nomField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0;
        editPanel.add(new JLabel("Prix (DH) *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField prixField = new JTextField();
        editPanel.add(prixField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0;
        editPanel.add(new JLabel("Catégorie *:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JComboBox<String> categorieCombo = new JComboBox<>(new String[]{"Entrée", "Plat Principal", "Dessert", "Boisson", "Salade"});
        editPanel.add(categorieCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0;
        editPanel.add(new JLabel("Image:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0;
        JTextField imageField = new JTextField();
        editPanel.add(imageField, gbc);
        
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0;
        editPanel.add(new JLabel("Description:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0;
        gbc.fill = GridBagConstraints.BOTH;
        JTextArea descArea = new JTextArea(3, 20);
        editPanel.add(new JScrollPane(descArea), gbc);
        
        gbc.gridx = 1; gbc.gridy = 5; gbc.weighty = 0;
        gbc.fill = GridBagConstraints.NONE;
        gbc.anchor = GridBagConstraints.EAST;
        JButton saveBtn = new JButton("💾 Enregistrer les modifications");
        saveBtn.setBackground(new Color(52, 152, 219));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setPreferredSize(new Dimension(200, 30));
        editPanel.add(saveBtn, gbc);
        
        // Variable to store the current dish ID
        int[] currentPlatId = {-1};
        
        // Add ActionListeners
        searchBtn.addActionListener(e -> {
            String idText = searchIdField.getText().trim();
            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez entrer un ID de plat!",
                    "ID manquant",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                int platId = Integer.parseInt(idText);
                Plat plat = controllers.PlatController.getPlatById(platId);
                
                if (plat != null) {
                    currentPlatId[0] = platId;
                    editPanel.setVisible(true);
                    nomField.setText(plat.getNom());
                    prixField.setText(String.valueOf(plat.getPrix()));
                    categorieCombo.setSelectedItem(plat.getCategorie());
                    imageField.setText(plat.getImagePath() != null ? plat.getImagePath() : "");
                    descArea.setText(plat.getDescription() != null ? plat.getDescription() : "");
                    
                    // Request focus on the name field
                    nomField.requestFocus();
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Aucun plat trouvé avec l'ID: " + platId,
                        "Plat non trouvé",
                        JOptionPane.ERROR_MESSAGE);
                    editPanel.setVisible(false);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "❌ ID invalide! Veuillez entrer un nombre.",
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        saveBtn.addActionListener(e -> {
            if (currentPlatId[0] == -1) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez d'abord rechercher un plat!",
                    "Aucun plat sélectionné",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String nom = nomField.getText().trim();
            String prixText = prixField.getText().trim();
            
            if (nom.isEmpty() || prixText.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez remplir tous les champs obligatoires!",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                double prix = Double.parseDouble(prixText);
                if (prix <= 0) {
                    JOptionPane.showMessageDialog(null,
                        "Le prix doit être supérieur à 0!",
                        "Prix invalide",
                        JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                String categorie = (String) categorieCombo.getSelectedItem();
                String description = descArea.getText().trim();
                String imagePath = imageField.getText().trim();
                
                Plat plat = new Plat(nom, prix, categorie, description);
                plat.setId(currentPlatId[0]);
                plat.setImagePath(imagePath);
                
                boolean success = controllers.PlatController.modifierPlat(plat);
                
                if (success) {
                    JOptionPane.showMessageDialog(null,
                        "✅ Plat modifié avec succès!\n" +
                        "Nom: " + nom + "\n" +
                        "Prix: " + prix + " DH",
                        "Succès",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Reset
                    searchIdField.setText("");
                    editPanel.setVisible(false);
                    currentPlatId[0] = -1;
                    
                    // Refresh menu panel
                    refreshMenuPanel();
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Erreur lors de la modification du plat!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "❌ Prix invalide! Veuillez entrer un nombre valide.",
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        modifyPanel.add(searchPanel, BorderLayout.NORTH);
        modifyPanel.add(editPanel, BorderLayout.CENTER);
        
        return modifyPanel;
    }
    
    // ======= Search panel (responsive design) =======
    private static JPanel createSearchPanel() {
        JPanel searchPanel = new JPanel(new BorderLayout(10, 10));
        searchPanel.setBackground(Color.WHITE);
        searchPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Top control panel
        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setBackground(Color.WHITE);
        controlPanel.setBorder(BorderFactory.createTitledBorder("Critères de recherche"));
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        gbc.gridx = 0; gbc.gridy = 0;
        controlPanel.add(new JLabel("Rechercher par:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2;
        JComboBox<String> criteriaCombo = new JComboBox<>(new String[]{"Tous les plats", "Nom", "Catégorie", "Prix max"});
        criteriaCombo.setPreferredSize(new Dimension(150, 25));
        controlPanel.add(criteriaCombo, gbc);
        
        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 1;
        controlPanel.add(new JLabel("Valeur:"), gbc);
        
        gbc.gridx = 1; gbc.gridwidth = 2;
        JTextField searchField = new JTextField(20);
        controlPanel.add(searchField, gbc);
        
        gbc.gridx = 3; gbc.gridy = 0; gbc.gridwidth = 1;
        JButton searchBtn = new JButton("🔍 Rechercher");
        searchBtn.setBackground(new Color(155, 89, 182));
        searchBtn.setForeground(Color.WHITE);
        searchBtn.setPreferredSize(new Dimension(120, 30));
        controlPanel.add(searchBtn, gbc);
        
        gbc.gridx = 3; gbc.gridy = 1;
        JButton clearBtn = new JButton("Effacer");
        clearBtn.setBackground(Color.LIGHT_GRAY);
        clearBtn.setPreferredSize(new Dimension(100, 30));
        controlPanel.add(clearBtn, gbc);
        
        // The table
        String[] columns = {"ID", "Nom", "Catégorie", "Prix (DH)", "Description", "Disponible"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make all cells read-only
            }
        };
        
        searchTable = new JTable(tableModel);
        searchTable.setRowHeight(30);
        searchTable.getTableHeader().setBackground(new Color(70, 130, 180));
        searchTable.getTableHeader().setForeground(Color.WHITE);
        searchTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        
        // Improve column widths
        searchTable.getColumnModel().getColumn(0).setPreferredWidth(50);  // ID
        searchTable.getColumnModel().getColumn(1).setPreferredWidth(150); // Nom
        searchTable.getColumnModel().getColumn(2).setPreferredWidth(100); // Catégorie
        searchTable.getColumnModel().getColumn(3).setPreferredWidth(80);  // Prix
        searchTable.getColumnModel().getColumn(4).setPreferredWidth(200); // Description
        searchTable.getColumnModel().getColumn(5).setPreferredWidth(80);  // Disponible
        
        JScrollPane scrollPane = new JScrollPane(searchTable);
        scrollPane.setBorder(BorderFactory.createTitledBorder("Résultats de la recherche"));
        
        // Bottom toolbar panel
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        bottomPanel.setBackground(Color.WHITE);
        
        JButton exportBtn = new JButton("📥 Exporter Excel");
        exportBtn.setBackground(new Color(52, 152, 219));
        exportBtn.setForeground(Color.WHITE);
        exportBtn.setPreferredSize(new Dimension(140, 30));
        bottomPanel.add(exportBtn);
        
        JButton printBtn = new JButton("🖨️ Imprimer");
        printBtn.setBackground(new Color(46, 204, 113));
        printBtn.setForeground(Color.WHITE);
        printBtn.setPreferredSize(new Dimension(100, 30));
        bottomPanel.add(printBtn);
        
        // Add ActionListener
        searchBtn.addActionListener(e -> {
            String critere = (String) criteriaCombo.getSelectedItem();
            String valeur = searchField.getText().trim();
            
            // Fetch data from the database
            List<Plat> plats = controllers.PlatController.rechercherPlats(critere, valeur);
            
            // Update the table
            updateSearchTable(plats);
            
            // Show number of results
            JOptionPane.showMessageDialog(null,
                "✅ Recherche terminée!\n" +
                "Critère: " + critere + "\n" +
                "Résultats trouvés: " + plats.size(),
                "Résultats",
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        clearBtn.addActionListener(e -> {
            searchField.setText("");
            loadAllPlatsInTable(); // Load all dishes
        });
        
        exportBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(null,
                "Fonctionnalité d'exportation Excel en cours de développement...",
                "Export",
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        printBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(null,
                "Fonctionnalité d'impression en cours de développement...",
                "Impression",
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        // Load all dishes when opening the panel
        loadAllPlatsInTable();
        
        searchPanel.add(controlPanel, BorderLayout.NORTH);
        searchPanel.add(scrollPane, BorderLayout.CENTER);
        searchPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        return searchPanel;
    }
    
    // Function to load all dishes into the table
    private static void loadAllPlatsInTable() {
        List<Plat> plats = controllers.PlatController.getAllPlats();
        updateSearchTable(plats);
    }
    
    // Function to update the search table
    private static void updateSearchTable(List<Plat> plats) {
        tableModel.setRowCount(0); // Clear old data
        
        for (Plat plat : plats) {
            Object[] row = {
                plat.getId(),
                plat.getNom(),
                plat.getCategorie(),
                String.format("%.2f", plat.getPrix()),
                plat.getDescription(),
                plat.isDisponible() ? "✓" : "✗"
            };
            tableModel.addRow(row);
        }
    }
    
    // ======= Update panel (responsive design) =======

    
    // ======= Delete panel (responsive design) - with auto-refresh of the list =======
    private static JPanel createDeletePanel() {
        JPanel deletePanel = new JPanel(new BorderLayout(10, 10));
        deletePanel.setBackground(Color.WHITE);
        deletePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Central content
        JPanel centerPanel = new JPanel(new GridBagLayout());
        centerPanel.setBackground(Color.WHITE);
        
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        
        // Warning
        JLabel warningLabel = new JLabel("⚠️");
        warningLabel.setFont(new Font("Arial", Font.PLAIN, 36));
        warningLabel.setForeground(new Color(231, 76, 60));
        centerPanel.add(warningLabel, gbc);
        
        JLabel warningText = new JLabel("<html><center><b>Suppression définitive</b><br>"
            + "Cette action ne peut pas être annulée</center></html>");
        warningText.setFont(new Font("Arial", Font.BOLD, 16));
        warningText.setForeground(new Color(192, 57, 43));
        centerPanel.add(warningText, gbc);
        
        // Input field
        gbc.gridwidth = 1;
        JLabel idLabel = new JLabel("ID du plat:");
        idLabel.setFont(new Font("Arial", Font.BOLD, 12));
        centerPanel.add(idLabel, gbc);
        
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        JTextField idField = new JTextField();
        idField.setPreferredSize(new Dimension(150, 25));
        centerPanel.add(idField, gbc);
        
        // Buttons
        gbc.gridwidth = 1;
        gbc.fill = GridBagConstraints.NONE;
        
        JButton verifyBtn = new JButton("Vérifier");
        verifyBtn.setBackground(new Color(52, 152, 219));
        verifyBtn.setForeground(Color.WHITE);
        verifyBtn.setPreferredSize(new Dimension(100, 30));
        centerPanel.add(verifyBtn, gbc);
        
        JButton deleteBtn = new JButton("🗑️ Supprimer");
        deleteBtn.setBackground(new Color(231, 76, 60));
        deleteBtn.setForeground(Color.WHITE);
        deleteBtn.setEnabled(false);
        deleteBtn.setPreferredSize(new Dimension(120, 30));
        centerPanel.add(deleteBtn, gbc);
        
        // Dish information
        JPanel infoPanel = new JPanel(new GridLayout(3, 2, 10, 10));
        infoPanel.setBackground(new Color(248, 249, 250));
        infoPanel.setBorder(BorderFactory.createTitledBorder("Informations du plat"));
        infoPanel.setVisible(false);
        
        infoPanel.add(new JLabel("Nom:"));
        JLabel platNom = new JLabel("");
        platNom.setFont(new Font("Arial", Font.BOLD, 11));
        infoPanel.add(platNom);
        
        infoPanel.add(new JLabel("Catégorie:"));
        JLabel platCategorie = new JLabel("");
        platCategorie.setFont(new Font("Arial", Font.BOLD, 11));
        infoPanel.add(platCategorie);
        
        infoPanel.add(new JLabel("Prix:"));
        JLabel platPrix = new JLabel("");
        platPrix.setFont(new Font("Arial", Font.BOLD, 11));
        infoPanel.add(platPrix);
        
        gbc.gridwidth = GridBagConstraints.REMAINDER;
        gbc.insets = new Insets(15, 10, 10, 10);
        centerPanel.add(infoPanel, gbc);
        
        // Variable to store current dish ID
        int[] currentDeletePlatId = {-1};
        Plat[] currentDeletePlat = {null};
        
        // Add ActionListeners
        verifyBtn.addActionListener(e -> {
            String idText = idField.getText().trim();
            if (idText.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez entrer un ID de plat!",
                    "ID manquant",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            try {
                int platId = Integer.parseInt(idText);
                Plat plat = controllers.PlatController.getPlatById(platId);
                
                if (plat != null) {
                    currentDeletePlatId[0] = platId;
                    currentDeletePlat[0] = plat;
                    infoPanel.setVisible(true);
                    platNom.setText(plat.getNom());
                    platCategorie.setText(plat.getCategorie());
                    platPrix.setText(String.format("%.2f DH", plat.getPrix()));
                    deleteBtn.setEnabled(true);
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Aucun plat trouvé avec l'ID: " + platId,
                        "Plat non trouvé",
                        JOptionPane.ERROR_MESSAGE);
                    infoPanel.setVisible(false);
                    deleteBtn.setEnabled(false);
                }
                
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "❌ ID invalide! Veuillez entrer un nombre.",
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        deleteBtn.addActionListener(e -> {
            if (currentDeletePlat[0] == null) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez d'abord vérifier un plat!",
                    "Aucun plat sélectionné",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            String platName = currentDeletePlat[0].getNom();
            int response = JOptionPane.showConfirmDialog(null, 
                "<html><b>Confirmer la suppression?</b><br><br>"
                + "Êtes-vous ABSOLUMENT sûr de vouloir supprimer:<br>"
                + "<font color='red'><b>" + platName + "</b></font><br><br>"
                + "Cette action ne peut PAS être annulée!</html>",
                "Confirmation finale",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.WARNING_MESSAGE);
            
            if (response == JOptionPane.YES_OPTION) {
                // Delete the associated image from the images folder
                if (currentDeletePlat[0] != null && currentDeletePlat[0].getImagePath() != null) {
                    deleteImageFile(currentDeletePlat[0].getImagePath());
                }
                
                boolean success = controllers.PlatController.supprimerPlat(currentDeletePlatId[0]);
                
                if (success) {
                    JOptionPane.showMessageDialog(null,
                        "✅ Plat '" + platName + "' supprimé avec succès!\n" +
                        "Image associée supprimée du serveur.",
                        "Suppression terminée",
                        JOptionPane.INFORMATION_MESSAGE);
                    
                    // Reset
                    idField.setText("");
                    infoPanel.setVisible(false);
                    deleteBtn.setEnabled(false);
                    currentDeletePlatId[0] = -1;
                    currentDeletePlat[0] = null;
                    
                    // Refresh menu panel
                    refreshMenuPanel();
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Erreur lors de la suppression du plat!",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                }
            }
        });
        
        deletePanel.add(centerPanel, BorderLayout.CENTER);
        return deletePanel;
    }
    
    // ======= Function to create the menu panel - now uses a refreshable panel =======
    public static JPanel createMenuPanel() {
        return initializeMenuPanel();
    }
    
    // Function to add dishes by category
    private static void addPlatsByCategory(JPanel panel, List<Plat> plats) {
        String[] categories = {"Plat Principal", "Entrée", "Salade", "Dessert", "Boisson", "Soupe"};
        
        for (String category : categories) {
            List<Plat> categoryPlats = plats.stream()
                .filter(p -> p.getCategorie().equals(category))
                .toList();
            
            if (!categoryPlats.isEmpty()) {
                // Category title
                JPanel categoryPanel = new JPanel(new BorderLayout());
                categoryPanel.setBackground(Color.WHITE);
                
                JLabel categoryLabel = new JLabel("📋 " + category + " (" + categoryPlats.size() + ")");
                categoryLabel.setFont(new Font("Arial", Font.BOLD, 16));
                categoryLabel.setForeground(new Color(70, 130, 180));
                categoryLabel.setBorder(BorderFactory.createEmptyBorder(20, 10, 10, 10));
                categoryPanel.add(categoryLabel, BorderLayout.NORTH);
                
                // Dishes panel within category
                JPanel itemsPanel = new JPanel(new GridLayout(0, 3, 15, 15));
                itemsPanel.setBackground(Color.WHITE);
                itemsPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 20, 10));
                
                for (Plat plat : categoryPlats) {
                    JPanel dishCard = createDishCard(plat);
                    itemsPanel.add(dishCard);
                }
                
                categoryPanel.add(itemsPanel, BorderLayout.CENTER);
                panel.add(categoryPanel);
                
                // Add spacing between categories
                panel.add(Box.createVerticalStrut(10));
            }
        }
    }
    
    private static JPanel createDishCard(Plat plat) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        card.setBackground(Color.WHITE);
        card.setPreferredSize(new Dimension(250, 350));
        
        // Dish image
        JPanel imagePanel = new JPanel(new BorderLayout());
        imagePanel.setPreferredSize(new Dimension(230, 150));
        imagePanel.setBackground(new Color(245, 245, 245));
        
        JLabel imageLabel = new JLabel();
        imageLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        try {
            if (plat.getImagePath() != null && !plat.getImagePath().isEmpty()) {
                File imageFile = new File(plat.getImagePath());
                if (imageFile.exists()) {
                    ImageIcon icon = new ImageIcon(plat.getImagePath());
                    Image img = icon.getImage().getScaledInstance(230, 150, Image.SCALE_SMOOTH);
                    imageLabel.setIcon(new ImageIcon(img));
                } else {
                    imageLabel.setText("<html><center>🍽️<br>" + plat.getNom() + "</center></html>");
                }
            } else {
                // Default image based on category
                String emoji = getCategoryEmoji(plat.getCategorie());
                imageLabel.setText("<html><center>" + emoji + "<br>" + plat.getNom() + "</center></html>");
            }
        } catch (Exception e) {
            imageLabel.setText("<html><center>🍽️<br>" + plat.getNom() + "</center></html>");
        }
        
        imagePanel.add(imageLabel, BorderLayout.CENTER);
        
        // Dish information
        JPanel infoPanel = new JPanel();
        infoPanel.setLayout(new BoxLayout(infoPanel, BoxLayout.Y_AXIS));
        infoPanel.setBackground(Color.WHITE);
        
        JLabel nameLabel = new JLabel("<html><center><b>" + plat.getNom() + "</b></center></html>");
        nameLabel.setFont(new Font("Arial", Font.BOLD, 14));
        nameLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel priceLabel = new JLabel("<html><center><font color='red' size='+1'>" + 
            String.format("%.2f", plat.getPrix()) + " DH</font></center></html>");
        priceLabel.setFont(new Font("Arial", Font.BOLD, 13));
        priceLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JLabel categoryLabel = new JLabel("<html><center><i>" + plat.getCategorie() + "</i></center></html>");
        categoryLabel.setFont(new Font("Arial", Font.ITALIC, 11));
        categoryLabel.setForeground(Color.DARK_GRAY);
        categoryLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
        
        JTextArea descArea = new JTextArea(plat.getDescription() != null ? plat.getDescription() : "Pas de description");
        descArea.setFont(new Font("Arial", Font.PLAIN, 10));
        descArea.setLineWrap(true);
        descArea.setWrapStyleWord(true);
        descArea.setEditable(false);
        descArea.setBackground(Color.WHITE);
        descArea.setMaximumSize(new Dimension(230, 50));
        
        // Order button
        JButton orderBtn = new JButton("📝 Commander");
        orderBtn.setBackground(new Color(46, 204, 113));
        orderBtn.setForeground(Color.WHITE);
        orderBtn.setFont(new Font("Arial", Font.BOLD, 11));
        orderBtn.setAlignmentX(Component.CENTER_ALIGNMENT);
        orderBtn.setPreferredSize(new Dimension(120, 30));
        orderBtn.setMaximumSize(new Dimension(120, 30));
        
        // Add ActionListener to order button
        orderBtn.addActionListener(e -> {
            JOptionPane.showMessageDialog(null,
                "Commande de '" + plat.getNom() + "' ajoutée au panier!\n" +
                "Prix: " + String.format("%.2f", plat.getPrix()) + " DH",
                "Commande",
                JOptionPane.INFORMATION_MESSAGE);
        });
        
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(nameLabel);
        infoPanel.add(Box.createVerticalStrut(5));
        infoPanel.add(priceLabel);
        infoPanel.add(Box.createVerticalStrut(3));
        infoPanel.add(categoryLabel);
        infoPanel.add(Box.createVerticalStrut(8));
        infoPanel.add(descArea);
        infoPanel.add(Box.createVerticalStrut(10));
        infoPanel.add(orderBtn);
        
        card.add(imagePanel, BorderLayout.NORTH);
        card.add(infoPanel, BorderLayout.CENTER);
        
        return card;
    }
    
    private static String getCategoryEmoji(String category) {
        switch (category) {
            case "Plat Principal": return "🍛";
            case "Entrée": return "🥗";
            case "Salade": return "🥬";
            case "Dessert": return "🍰";
            case "Boisson": return "🥤";
            case "Soupe": return "🍲";
            default: return "🍽️";
        }
    }
    
    // Function to automatically refresh the menu panel after any operation (add/edit/delete)
    public static void refreshMenuPanel() {
        if (menuPanel == null) return;
        
        // Clear the old content
        menuPanel.removeAll();
        
        // Refill content from the database
        updateMenuPanelContent();
        
        // Update UI
        menuPanel.revalidate();
        menuPanel.repaint();
    }
    
    // Helper function to update menu panel content
    private static void updateMenuPanelContent() {
        JLabel titleLabel = new JLabel("🍽️ NOTRE MENU", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(139, 0, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(15, 0, 15, 0));
        menuPanel.add(titleLabel, BorderLayout.NORTH);
        
        // Dishes panel with responsive GridLayout
        JPanel menuItemsPanel = new JPanel();
        menuItemsPanel.setLayout(new BoxLayout(menuItemsPanel, BoxLayout.Y_AXIS));
        menuItemsPanel.setBackground(Color.WHITE);
        menuItemsPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        
        // Fetch dishes from the database
        List<Plat> plats = controllers.PlatController.getAllPlats();
        
        if (plats.isEmpty()) {
            JLabel noPlatsLabel = new JLabel("<html><center><h3>Aucun plat disponible</h3>"
                + "<p>Cliquez sur 'Ajouter' pour créer votre premier plat</p></center></html>", 
                SwingConstants.CENTER);
            noPlatsLabel.setForeground(Color.GRAY);
            menuItemsPanel.add(noPlatsLabel);
        } else {
            // Group dishes by category
            addPlatsByCategory(menuItemsPanel, plats);
        }
        
        JScrollPane scrollPane = new JScrollPane(menuItemsPanel);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        menuPanel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom filter panel
        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 10, 5));
        filterPanel.setBackground(new Color(240, 240, 240));
        filterPanel.setBorder(BorderFactory.createEmptyBorder(5, 0, 5, 0));
        
        JLabel countLabel = new JLabel("Total: " + plats.size() + " plats");
        countLabel.setFont(new Font("Arial", Font.BOLD, 12));
        filterPanel.add(countLabel);
        
        menuPanel.add(filterPanel, BorderLayout.SOUTH);
    }
    
    // Function to initialize the menu panel (should be called once in Main)
    public static JPanel initializeMenuPanel() {
        if (menuPanel == null) {
            menuPanel = new JPanel(new BorderLayout());
            menuPanel.setBackground(Color.WHITE);
        }
        updateMenuPanelContent();
        return menuPanel;
    }
    
    // Function to get the menu panel (for backward compatibility)
    public static JPanel getMenuPanel() {
        if (menuPanel == null) {
            return initializeMenuPanel();
        }
        return menuPanel;
    }
}