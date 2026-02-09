package view;

import controllers.CommandeController;
import java.awt.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import javax.swing.*;
import javax.swing.border.TitledBorder;

public class StatistiqueView {
    private static JLabel totalVentesLabel = new JLabel();
    private static JLabel nombreCommandesLabel = new JLabel();
    private static JLabel moyenneCommandeLabel = new JLabel();
    private static JLabel lastUpdateLabel = new JLabel();
    
    // Function to create the main statistics panel
    public static JPanel createStatsPanel() {
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 240, 240));
        
        // ====== Control Panel ======
        JPanel controlPanel = createControlPanel();
        
        // ====== Charts Panel ======
        JPanel chartsPanel = createChartsPanel();
        
        // ====== Split window ======
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, controlPanel, chartsPanel);
        splitPane.setDividerLocation(300);
        splitPane.setResizeWeight(0.25);
        
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    // Function to create the control panel
    private static JPanel createControlPanel() {
        JPanel panel = new JPanel();
        panel.setBackground(Color.WHITE);
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // ====== Filters Section ======
        JPanel filterPanel = new JPanel(new GridLayout(6, 1, 5, 5));
        filterPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.BLUE, 2),
            "FILTRES",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.BLUE
        ));
        filterPanel.setBackground(Color.WHITE);
        
        filterPanel.add(new JLabel("Période:"));
        String[] periods = {"Aujourd'hui", "Cette semaine", "Ce mois", "Cette année", "Personnalisée"};
        JComboBox<String> periodCombo = new JComboBox<>(periods);
        filterPanel.add(periodCombo);
        
        filterPanel.add(new JLabel("Date début:"));
        JTextField startDateField = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        filterPanel.add(startDateField);
        
        filterPanel.add(new JLabel("Date fin:"));
        JTextField endDateField = new JTextField(new SimpleDateFormat("dd/MM/yyyy").format(new Date()));
        filterPanel.add(endDateField);
        
        filterPanel.add(new JLabel(""));
        JButton applyFilterBtn = new JButton("Appliquer Filtres");
        applyFilterBtn.setBackground(new Color(30, 144, 255));
        applyFilterBtn.setForeground(Color.WHITE);
        filterPanel.add(applyFilterBtn);
        
        // ====== Quick Stats Section ======
        JPanel quickStatsPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        quickStatsPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.GREEN, 2),
            "STATS RAPIDES",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.GREEN.darker()
        ));
        quickStatsPanel.setBackground(Color.WHITE);
        
        // Quick stats placeholders (will be refreshed)
        totalVentesLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        nombreCommandesLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        moyenneCommandeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        totalVentesLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        nombreCommandesLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        moyenneCommandeLabel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));

        quickStatsPanel.add(totalVentesLabel);
        quickStatsPanel.add(nombreCommandesLabel);
        quickStatsPanel.add(moyenneCommandeLabel);
        quickStatsPanel.add(new JLabel("Plat le Plus Vendu: (Mise à jour)"));

        // initialize labels
        updateQuickStatsLabels();
        
        // ====== Reports Section ======
        JPanel reportPanel = new JPanel(new GridLayout(4, 1, 5, 5));
        reportPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.RED, 2),
            "RAPPORTS",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.RED.darker()
        ));
        reportPanel.setBackground(Color.WHITE);
        
        String[] reports = {
            "Générer Rapport Journalier",
            "Rapport Hebdomadaire PDF",
            "Rapport Mensuel Excel",
            "Export Données CSV"
        };
        
        for (String report : reports) {
            JButton btn = new JButton(report);
            btn.setBackground(new Color(178, 34, 34));
            btn.setForeground(Color.WHITE);
            btn.setFont(new Font("Arial", Font.BOLD, 11));
            reportPanel.add(btn);
        }
        
        // ====== KPI Section ======
        JPanel kpiPanel = new JPanel(new GridLayout(3, 1, 5, 5));
        kpiPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(Color.ORANGE, 2),
            "INDICATEURS CLÉS",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            Color.ORANGE.darker()
        ));
        kpiPanel.setBackground(Color.WHITE);
        
        JLabel kpi1 = new JLabel("📈 CA Moyen/Jour: 950 DH");
        JLabel kpi2 = new JLabel("👥 Clients/Jour: 9.2");
        JLabel kpi3 = new JLabel("⭐ Satisfaction: 4.5/5");
        
        kpi1.setFont(new Font("Arial", Font.BOLD, 11));
        kpi2.setFont(new Font("Arial", Font.BOLD, 11));
        kpi3.setFont(new Font("Arial", Font.BOLD, 11));
        
        kpiPanel.add(kpi1);
        kpiPanel.add(kpi2);
        kpiPanel.add(kpi3);
        
        // ====== Add all sections ======
        panel.add(filterPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(quickStatsPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(reportPanel);
        panel.add(Box.createVerticalStrut(15));
        panel.add(kpiPanel);
        
        return panel;
    }
    
    // Function to create the charts panel
    private static JPanel createChartsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Title panel
        JLabel titleLabel = new JLabel("STATISTIQUES & ANALYSE", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(139, 0, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 20, 0));
        panel.add(titleLabel, BorderLayout.NORTH);
        
        // Charts container
        JPanel chartsContainer = new JPanel(new GridLayout(2, 2, 15, 15));
        chartsContainer.setBackground(Color.WHITE);
        
        // Chart 1: Sales by day
        JPanel chart1Panel = createSimpleChartPanel("Ventes par Jour (DH)", 
            new String[]{"Lun", "Mar", "Mer", "Jeu", "Ven", "Sam", "Dim"},
            new double[]{1200, 1850, 2100, 1750, 2450, 3100, 1950});
        
        // Chart 2: Sales by category
        JPanel chart2Panel = createSimpleChartPanel("Ventes par Catégorie",
            new String[]{"Plats", "Entrées", "Desserts", "Boissons", "Salades"},
            new double[]{8500, 3200, 1800, 1500, 1200});
        
        // Chart 3: Top selling dishes
        JPanel chart3Panel = createSimpleChartPanel("Top 5 Plats Vendus",
            new String[]{"Couscous", "Tajine", "Pastilla", "Harira", "Méchoui"},
            new double[]{45, 38, 32, 28, 25});
        
        // Chart 4: Orders statistics
        JPanel chart4Panel = createOrdersStatsPanel();
        
        chartsContainer.add(chart1Panel);
        chartsContainer.add(chart2Panel);
        chartsContainer.add(chart3Panel);
        chartsContainer.add(chart4Panel);
        
        JScrollPane scrollPane = new JScrollPane(chartsContainer);
        scrollPane.getVerticalScrollBar().setUnitIncrement(16);
        
        panel.add(scrollPane, BorderLayout.CENTER);
        
        // Bottom status bar
        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        statusPanel.setBackground(new Color(220, 220, 220));
        statusPanel.setPreferredSize(new Dimension(100, 40));
        
        // last update label (refreshed by stats)
        lastUpdateLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        updateLastUpdateLabel();
        statusPanel.add(lastUpdateLabel);
        
        panel.add(statusPanel, BorderLayout.SOUTH);
        
        return panel;
    }
    
    // Create a simple chart without JFreeChart
    private static JPanel createSimpleChartPanel(String title, String[] labels, double[] values) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel chartTitle = new JLabel(title, SwingConstants.CENTER);
        chartTitle.setFont(new Font("Arial", Font.BOLD, 14));
        chartTitle.setForeground(new Color(0, 100, 0));
        
        JPanel chartPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2d = (Graphics2D) g;
                g2d.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                
                if (values.length == 0) return;
                
                int width = getWidth();
                int height = getHeight();
                int padding = 40;
                int chartWidth = width - 2 * padding;
                int chartHeight = height - 2 * padding;
                
                // Trouver la valeur maximale
                double maxValue = 0;
                for (double v : values) {
                    if (v > maxValue) maxValue = v;
                }
                
                // Dessiner les axes
                g2d.setColor(Color.BLACK);
                g2d.setStroke(new BasicStroke(2));
                g2d.drawLine(padding, height - padding, width - padding, height - padding);
                g2d.drawLine(padding, padding, padding, height - padding);
                
                // Dessiner les barres
                int barWidth = chartWidth / values.length;
                Color[] colors = {
                    new Color(70, 130, 180),
                    new Color(34, 139, 34),
                    new Color(192, 57, 43),
                    new Color(155, 89, 182),
                    new Color(241, 196, 15)
                };
                
                for (int i = 0; i < values.length; i++) {
                    double ratio = values[i] / maxValue;
                    int barHeight = (int) (chartHeight * ratio);
                    int x = padding + i * barWidth + (barWidth - 30) / 2;
                    int y = height - padding - barHeight;
                    
                    g2d.setColor(colors[i % colors.length]);
                    g2d.fillRect(x, y, 30, barHeight);
                    
                    // Draw label
                    g2d.setColor(Color.BLACK);
                    g2d.setFont(new Font("Arial", Font.PLAIN, 10));
                    g2d.drawString(labels[i], x - 10, height - padding + 15);
                }
            }
        };
        chartPanel.setPreferredSize(new Dimension(400, 250));
        chartPanel.setBackground(Color.WHITE);
        
        panel.add(chartTitle, BorderLayout.NORTH);
        panel.add(chartPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    // Create orders statistics panel (without JFreeChart)
    private static JPanel createOrdersStatsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200), 1),
            BorderFactory.createEmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel title = new JLabel("Statistiques des Commandes", SwingConstants.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 14));
        title.setForeground(new Color(0, 100, 0));
        
        JPanel statsPanel = new JPanel(new GridLayout(4, 2, 10, 10));
        statsPanel.setBackground(Color.WHITE);
        
        // Various statistics (taken from the database when available)
        int nombreCommandes = CommandeController.getNombreCommandes();
        double totalVentes = CommandeController.getTotalVentes();
        int enCours = CommandeController.getCommandesEnCours();
        double moyenne = nombreCommandes > 0 ? totalVentes / nombreCommandes : 0;

        addStatRow(statsPanel, "Commandes Totales:", String.valueOf(nombreCommandes));
        addStatRow(statsPanel, "Ventes Totales:", String.format("%.0f DH", totalVentes));
        addStatRow(statsPanel, "Moyenne Commande:", String.format("%.2f DH", moyenne));
        addStatRow(statsPanel, "En cours:", String.valueOf(enCours));
        addStatRow(statsPanel, "Heure Pic:", "13:00-14:00");

        // Top plats (from DB)
        java.util.List<String[]> topPlats = CommandeController.getTopPlats(3);
        if (!topPlats.isEmpty()) {
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < topPlats.size(); i++) {
                String[] t = topPlats.get(i);
                if (i > 0) sb.append(" / ");
                sb.append(t[0]).append(" (").append(t[1]).append(")");
            }
            addStatRow(statsPanel, "Top Plats:", sb.toString());
        } else {
            addStatRow(statsPanel, "Top Plats:", "(Aucune donnée)");
        }
        addStatRow(statsPanel, "Satisfaction:", "92%");
        
        panel.add(title, BorderLayout.NORTH);
        panel.add(statsPanel, BorderLayout.CENTER);
        
        return panel;
    }
    
    private static void addStatRow(JPanel panel, String label, String value) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(new Font("Arial", Font.BOLD, 11));
        
        JLabel val = new JLabel(value);
        val.setFont(new Font("Arial", Font.BOLD, 11));
        val.setForeground(Color.BLUE);
        
        panel.add(lbl);
        panel.add(val);
    }

    private static void updateQuickStatsLabels() {
        double totalVentes = CommandeController.getTotalVentes();
        int nombreCommandes = CommandeController.getNombreCommandes();
        double moyenneCommande = nombreCommandes > 0 ? totalVentes / nombreCommandes : 0;

        totalVentesLabel.setText("Ventes Totales: " + String.format("%.0f DH", totalVentes));
        nombreCommandesLabel.setText("Nombre de Commandes: " + nombreCommandes);
        moyenneCommandeLabel.setText("Commande Moyenne: " + String.format("%.2f DH", moyenneCommande));

        updateLastUpdateLabel();
    }

    private static void updateLastUpdateLabel() {
        lastUpdateLabel.setText("Dernière mise à jour: " + new SimpleDateFormat("dd/MM/yyyy HH:mm").format(new Date()));
    }
    
    // Alternative version without using JFreeChart (if issues occur)
    public static JPanel createStatsPanelSimple() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(Color.WHITE);
        
        JLabel titleLabel = new JLabel("STATISTIQUES - ANALYSE DES PERFORMANCES", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 28));
        titleLabel.setForeground(new Color(139, 0, 0));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(30, 0, 30, 0));
        
        // Main statistics panel
        JPanel statsGrid = new JPanel(new GridLayout(3, 3, 20, 20));
        statsGrid.setBackground(Color.WHITE);
        statsGrid.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
        
        // Add statistic cards
        statsGrid.add(createStatCard("💰 Ventes du Mois", "24,850 DH", Color.GREEN, "📈 +12%"));
        statsGrid.add(createStatCard("📦 Commandes", "312", Color.BLUE, "📈 +8%"));
        statsGrid.add(createStatCard("👥 Clients", "1,245", Color.ORANGE, "📈 +15%"));
        statsGrid.add(createStatCard("🍽️ Plats Vendus", "2,548", Color.RED, "📈 +22%"));
        statsGrid.add(createStatCard("⭐ Satisfaction", "4.7/5", Color.MAGENTA, "→ Stable"));
        statsGrid.add(createStatCard("⏱️ Temps Moyen", "32 min", Color.CYAN, "📉 -5%"));
        statsGrid.add(createStatCard("💺 Occupation", "78%", Color.PINK, "📈 +7%"));
        statsGrid.add(createStatCard("📊 CA Journalier", "950 DH", Color.YELLOW, "📈 +10%"));
        statsGrid.add(createStatCard("🔄 Rotation", "2.3x", Color.GRAY, "📈 +3%"));
        
        mainPanel.add(titleLabel, BorderLayout.NORTH);
        mainPanel.add(statsGrid, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private static JPanel createStatCard(String title, String value, Color color, String trend) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color, 2),
            BorderFactory.createEmptyBorder(15, 15, 15, 15)
        ));
        card.setPreferredSize(new Dimension(200, 150));
        
        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 14));
        titleLabel.setForeground(color.darker());
        
        JLabel valueLabel = new JLabel(value, SwingConstants.CENTER);
        valueLabel.setFont(new Font("Arial", Font.BOLD, 24));
        valueLabel.setForeground(Color.BLACK);
        
        JLabel trendLabel = new JLabel(trend, SwingConstants.CENTER);
        trendLabel.setFont(new Font("Arial", Font.PLAIN, 12));
        trendLabel.setForeground(Color.DARK_GRAY);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(trendLabel, BorderLayout.SOUTH);
        
        return card;
    }
}