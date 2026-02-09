package view;

import controllers.CommandeController;
import controllers.PlatController;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.List;
import javax.swing.*;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import model.Commande;
import model.CommandeItem;
import model.Plat;

public class CommandeView {
    private static List<CommandeItem> selectedItems = new ArrayList<>();
    private static JLabel selectedSummaryLabel = new JLabel("Aucun plat sélectionné");
    private static DefaultTableModel ordersTableModel;
    
    // Function to create the main Commandes panel
    public static JPanel createCommandesPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // ====== Control Panel ======
        JPanel controlPanel = createControlPanel();
        
        // ====== Orders Display Panel ======
        JPanel ordersPanel = createOrdersPanel();
        
        // ====== Split window ======
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, controlPanel, ordersPanel);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.35);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    // Function to create the control panel
    private static JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ====== New Order Section ======
        JPanel newOrderPanel = new JPanel(new GridLayout(6, 2, 10, 10));
        newOrderPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GREEN, 2),
            "NOUVELLE COMMANDE",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.GREEN.darker()
        ));
        newOrderPanel.setBackground(Color.WHITE);
        
        newOrderPanel.add(new JLabel("Numéro Table:"));
        JTextField tableField = new JTextField();
        newOrderPanel.add(tableField);
        
        newOrderPanel.add(new JLabel("Client:"));
        JTextField clientField = new JTextField();
        newOrderPanel.add(clientField);
        
        newOrderPanel.add(new JLabel("Type:"));
        String[] types = {"Sur place", "À emporter", "Livraison"};
        JComboBox<String> typeCombo = new JComboBox<>(types);
        newOrderPanel.add(typeCombo);
        
        newOrderPanel.add(new JLabel("Plats:"));
        JButton selectPlatsBtn = new JButton("Sélectionner");
        selectPlatsBtn.setBackground(new Color(70, 130, 180));
        selectPlatsBtn.setForeground(Color.WHITE);
        newOrderPanel.add(selectPlatsBtn);
        // summary label under the select button
        newOrderPanel.add(new JLabel("") );
        selectedSummaryLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        selectedSummaryLabel.setForeground(Color.DARK_GRAY);
        newOrderPanel.add(selectedSummaryLabel);
        
        newOrderPanel.add(new JLabel(""));
        JButton createOrderBtn = new JButton("Créer Commande");
        createOrderBtn.setBackground(new Color(34, 139, 34));
        createOrderBtn.setForeground(Color.WHITE);
        createOrderBtn.setFont(new Font("Arial", Font.BOLD, 12));
        newOrderPanel.add(createOrderBtn);

        // Action: open selection dialog
        selectPlatsBtn.addActionListener(e -> showPlatsSelectionDialog());

        // Action: create order
        createOrderBtn.addActionListener(e -> {
            String tableText = tableField.getText().trim();
            String client = clientField.getText().trim();
            String type = (String) typeCombo.getSelectedItem();

            if (tableText.isEmpty() || client.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez remplir le numéro de table et le nom du client!",
                    "Champs manquants",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            if (selectedItems.isEmpty()) {
                JOptionPane.showMessageDialog(null,
                    "Veuillez sélectionner au moins un plat pour la commande!",
                    "Aucun plat",
                    JOptionPane.WARNING_MESSAGE);
                return;
            }

            try {
                int numeroTable = Integer.parseInt(tableText);
                double total = 0;
                for (CommandeItem it : selectedItems) total += it.getSousTotal();

                Commande commande = new Commande(numeroTable, client, type);
                commande.setTotal(total);

                int commandeId = CommandeController.creerCommande(commande);
                if (commandeId > 0) {
                    boolean allOk = true;
                    for (CommandeItem it : selectedItems) {
                        boolean ok = CommandeController.ajouterItemCommande(commandeId, it);
                        if (!ok) allOk = false;
                    }

                    if (allOk) {
                        JOptionPane.showMessageDialog(null,
                            "✅ Commande créée avec succès! ID: " + commandeId,
                            "Succès",
                            JOptionPane.INFORMATION_MESSAGE);
                        // reset form
                        tableField.setText("");
                        clientField.setText("");
                        typeCombo.setSelectedIndex(0);
                        selectedItems.clear();
                        updateSelectedSummary();

                        // refresh orders table by reloading data
                        if (ordersTableModel != null) {
                            ordersTableModel.setRowCount(0);
                            loadCommandesData(ordersTableModel);
                        }
                    } else {
                        JOptionPane.showMessageDialog(null,
                            "❌ Erreur lors de l'enregistrement des items de la commande",
                            "Erreur",
                            JOptionPane.ERROR_MESSAGE);
                    }
                } else {
                    JOptionPane.showMessageDialog(null,
                        "❌ Erreur lors de la création de la commande",
                        "Erreur",
                        JOptionPane.ERROR_MESSAGE);
                }

            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(null,
                    "❌ Numéro de table invalide! Veuillez entrer un nombre.",
                    "Erreur de format",
                    JOptionPane.ERROR_MESSAGE);
            }
        });
        
        // ====== Search Command Section ======
        JPanel searchPanel = new JPanel(new BorderLayout(5, 5));
        searchPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE, 2),
            "RECHERCHE COMMANDE",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.BLUE
        ));
        searchPanel.setBackground(Color.WHITE);
        
        JPanel searchFields = new JPanel(new GridLayout(2, 2, 5, 5));
        searchFields.setBackground(Color.WHITE);
        
        searchFields.add(new JLabel("Numéro:"));
        JTextField searchNumField = new JTextField();
        searchFields.add(searchNumField);
        
        searchFields.add(new JLabel("Date:"));
        JTextField searchDateField = new JTextField();
        searchFields.add(searchDateField);
        
        JButton searchBtn = new JButton("Rechercher");
        searchBtn.setBackground(new Color(30, 144, 255));
        searchBtn.setForeground(Color.WHITE);
        
        searchPanel.add(searchFields, BorderLayout.CENTER);
        searchPanel.add(searchBtn, BorderLayout.SOUTH);
        
        // ====== Quick Actions Section ======
        JPanel quickActionsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        quickActionsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.ORANGE, 2),
            "ACTIONS RAPIDES",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.ORANGE.darker()
        ));
        quickActionsPanel.setBackground(Color.WHITE);
        
        String[] quickActions = {
            "Voir Commandes en Cours",
            "Commandes En Attente",
            "Commandes Terminées",
            "Historique Complet"
        };
        
        for (String action : quickActions) {
            JButton btn = new JButton(action);
            btn.setBackground(new Color(255, 140, 0));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 11));
            // Attach listener to apply a status filter when clicked
            btn.addActionListener(e -> {
                if (ordersTableModel != null) {
                    ordersTableModel.setRowCount(0);
                    String filter = null;
                    if (action.equals("Voir Commandes en Cours")) filter = "En cours";
                    else if (action.equals("Commandes En Attente")) filter = "En attente";
                    else if (action.equals("Commandes Terminées")) filter = "Terminée";
                    // "Historique Complet" -> filter stays null (show all)
                    loadCommandesData(ordersTableModel, filter);
                } else {
                    JOptionPane.showMessageDialog(null, "Le tableau des commandes n'est pas encore initialisé.", "Information", JOptionPane.INFORMATION_MESSAGE);
                }
            });
            quickActionsPanel.add(btn);
        }
        
        // ====== Add all sections ======
        panel.add(newOrderPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(searchPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(quickActionsPanel);
        
        return panel;
    }
    
    // Function to create the orders display panel
    private static JPanel createOrdersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Panel title
        JLabel titleLabel = new JLabel("LISTE DES COMMANDES", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(139, 0, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Orders table (added Type column)
        String[] columns = {"ID", "Table", "Client", "Type", "Montant", "Statut", "Date", "Actions"};
        final int actionsIndex = columns.length - 1;
        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return column == actionsIndex; // make Actions column editable only
            }

            @Override
            public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == actionsIndex) return Object.class;
                return String.class;
            }
        };
        ordersTableModel = model;

        // Load data from the database
        loadCommandesData(model);

        JTable ordersTable = new JTable(model);
        // Ensure to disable auto-resize so preferred widths are respected
        ordersTable.setAutoResizeMode(JTable.AUTO_RESIZE_OFF);
        ordersTable.setRowHeight(35);
        ordersTable.getColumn("Actions").setCellRenderer(new ButtonRenderer());
        ordersTable.getColumn("Actions").setCellEditor(new ButtonEditor(new JCheckBox()));

        // Customize table appearance
        ordersTable.getColumn("ID").setPreferredWidth(80);
        ordersTable.getColumn("Table").setPreferredWidth(60);
        ordersTable.getColumn("Client").setPreferredWidth(120);
        ordersTable.getColumn("Type").setPreferredWidth(100);
        ordersTable.getColumn("Montant").setPreferredWidth(80);
        ordersTable.getColumn("Statut").setPreferredWidth(100);
        ordersTable.getColumn("Date").setPreferredWidth(100);
        ordersTable.getColumn("Actions").setPreferredWidth(100);
        
        JScrollPane scrollPane = new JScrollPane(ordersTable);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(220, 220, 220));
        statusPanel.setPreferredSize(new Dimension(100, 40));
        
        int total = CommandeController.getNombreCommandes();
        int enCours = CommandeController.getCommandesEnCours();
        int terminees = total - enCours; // approximate
        
        JLabel statusLabel = new JLabel(String.format(
            "Total: %d commandes | En cours: %d | Terminées: %d", 
            total, enCours, terminees));
        statusLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        statusPanel.add(statusLabel);
        
        panel.add(statusPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Function to load orders data from the database
    private static void loadCommandesData(DefaultTableModel model) {
        loadCommandesData(model, null);
    }

    private static void loadCommandesData(DefaultTableModel model, String statusFilter) {
        List<Commande> commandes = CommandeController.getAllCommandes();
        SimpleDateFormat dateFormat = new SimpleDateFormat("dd/MM/yyyy");

        for (Commande cmd : commandes) {
            if (statusFilter != null && !statusFilter.isEmpty()) {
                if (!cmd.getStatut().equalsIgnoreCase(statusFilter)) continue;
            }
            Object[] row = {
                "CMD" + String.format("%03d", cmd.getId()),
                "T" + cmd.getNumeroTable(),
                cmd.getClientNom(),
                cmd.getType(),
                String.format("%.0f DH", cmd.getTotal()),
                cmd.getStatut(),
                cmd.getCreatedAt() != null ? dateFormat.format(new java.util.Date(cmd.getCreatedAt().getTime())) : "N/A",
                cmd.getStatut().equals("En cours") ? "Modifier" : (cmd.getStatut().equals("Terminée") ? "Facture" : "Annuler")
            };
            model.addRow(row);
        }
    }

    // Function to show the dishes selection dialog
    private static void showPlatsSelectionDialog() {
        List<Plat> plats = PlatController.getAllPlats();
        if (plats.isEmpty()) {
            JOptionPane.showMessageDialog(null, "Aucun plat disponible dans la base.", "Information", JOptionPane.INFORMATION_MESSAGE);
            return;
        }

        JDialog dialog = new JDialog((Frame) null, "Sélectionner des plats", true);
        JPanel content = new JPanel();
        content.setLayout(new BoxLayout(content, BoxLayout.Y_AXIS));
        content.setBorder(BorderFactory.createEmptyBorder(10,10,10,10));

        List<JSpinner> spinners = new ArrayList<>();

        for (Plat plat : plats) {
            JPanel row = new JPanel(new FlowLayout(FlowLayout.LEFT));
            row.setBackground(Color.WHITE);
            JLabel name = new JLabel(plat.getNom() + " — " + String.format("%.2f DH", plat.getPrix()));
            name.setPreferredSize(new Dimension(300, 20));
            row.add(name);
            SpinnerNumberModel snm = new SpinnerNumberModel(0, 0, 100, 1);
            JSpinner qty = new JSpinner(snm);
            row.add(qty);
            spinners.add(qty);
            content.add(row);
        }

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addBtn = new JButton("Ajouter à la commande");
        JButton cancelBtn = new JButton("Annuler");
        actions.add(cancelBtn);
        actions.add(addBtn);
        content.add(Box.createVerticalStrut(8));
        content.add(actions);

        addBtn.addActionListener(e -> {
            selectedItems.clear();
            for (int i = 0; i < plats.size(); i++) {
                int q = (Integer) spinners.get(i).getValue();
                if (q > 0) {
                    Plat p = plats.get(i);
                    CommandeItem item = new CommandeItem(p.getId(), p.getNom(), q, p.getPrix());
                    selectedItems.add(item);
                }
            }
            updateSelectedSummary();
            dialog.dispose();
        });

        cancelBtn.addActionListener(e -> dialog.dispose());

        dialog.getContentPane().add(new JScrollPane(content));
        dialog.setSize(520, Math.min(600, 120 + plats.size() * 40));
        dialog.setLocationRelativeTo(null);
        dialog.setVisible(true);
    }

    private static void updateSelectedSummary() {
        if (selectedItems.isEmpty()) {
            selectedSummaryLabel.setText("Aucun plat sélectionné");
            return;
        }
        int totalQty = 0;
        double total = 0;
        for (CommandeItem it : selectedItems) {
            totalQty += it.getQuantite();
            total += it.getSousTotal();
        }
        selectedSummaryLabel.setText(String.format("%d articles — Total: %.2f DH", totalQty, total));
    }
    
    // ====== Helper classes for the table ======
    static class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }
        
        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            setBackground(new Color(70, 130, 180));
            setForeground(Color.WHITE);
            setFont(new Font("Arial", Font.BOLD, 11));
            return this;
        }
    }
    
    static class ButtonEditor extends DefaultCellEditor {
        private JButton button;
        private String label;
        private boolean isPushed;
        private JTable tableRef;
        private int rowIndex;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped());
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.tableRef = table;
            this.rowIndex = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            button.setBackground(new Color(46, 204, 113));
            button.setForeground(Color.WHITE);
            isPushed = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (isPushed) {
                try {
                    int modelRow = tableRef.convertRowIndexToModel(rowIndex);

                    int idViewCol = tableRef.getColumnModel().getColumnIndex("ID");
                    int idModelCol = tableRef.convertColumnIndexToModel(idViewCol);
                    Object idCell = tableRef.getModel().getValueAt(modelRow, idModelCol); // "CMD###"
                    String idStr = idCell != null ? idCell.toString().replaceAll("\\D+", "") : "";
                    int commandeId = idStr.isEmpty() ? -1 : Integer.parseInt(idStr);

                    int statusViewCol = tableRef.getColumnModel().getColumnIndex("Statut");
                    int statusModelCol = tableRef.convertColumnIndexToModel(statusViewCol);
                    Object statusCell = tableRef.getModel().getValueAt(modelRow, statusModelCol);
                    String currentStatus = statusCell != null ? statusCell.toString() : "";

                    String[] statuses = {"En attente", "En cours", "Terminée", "Annulée"};
                    JComboBox<String> cb = new JComboBox<>(statuses);
                    cb.setSelectedItem(currentStatus);

                    int res = JOptionPane.showConfirmDialog(button, cb, "Changer le statut de la commande", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
                    if (res == JOptionPane.OK_OPTION) {
                        String newStatus = (String) cb.getSelectedItem();
                        if (!newStatus.equals(currentStatus)) {
                            boolean ok = CommandeController.updateStatutCommande(commandeId, newStatus);
                            if (ok) {
                                if (ordersTableModel != null) {
                                    ordersTableModel.setRowCount(0);
                                    loadCommandesData(ordersTableModel);
                                }
                                JOptionPane.showMessageDialog(button, "Statut mis à jour: " + newStatus, "Succès", JOptionPane.INFORMATION_MESSAGE);
                            } else {
                                JOptionPane.showMessageDialog(button, "Échec de la mise à jour du statut", "Erreur", JOptionPane.ERROR_MESSAGE);
                            }
                        }
                    }
                } catch (Exception ex) {
                    ex.printStackTrace();
                    JOptionPane.showMessageDialog(button, "Erreur: " + ex.getMessage(), "Erreur", JOptionPane.ERROR_MESSAGE);
                }
            }
            isPushed = false;
            return label;
        }
    }
}