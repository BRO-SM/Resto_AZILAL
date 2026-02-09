import database.Database;
import java.awt.*;
import javax.swing.*;
import view.CommandeView;
import view.PlatView;
import view.StatistiqueView;

public class Main {
    private static JPanel panelContent;
    private static JButton platsBtn, commandesBtn, statsBtn;
    private static JFrame frame;
    private static CardLayout cardLayout;
    private static final String PLATS_VIEW = "Plats";
    private static final String COMMANDES_VIEW = "Commandes";
    private static final String STATS_VIEW = "Statistiques";
    
    public static void main(String[] args) {
        // Initialize the database first
        Database.initDatabase();
        
        SwingUtilities.invokeLater(() -> {
            createAndShowGUI();
        });
    }
    
    private static void createAndShowGUI() {
        frame = new JFrame("🍽️ Système de Gestion de Restaurant");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(1400, 900);
        frame.setLocationRelativeTo(null);
        frame.setLayout(new BorderLayout());

        // Add WindowListener to close DB connection on window close
        frame.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override
            public void windowClosing(java.awt.event.WindowEvent windowEvent) {
                Database.closeConnection();
            }
        });

        // ====== Top panel ======
        JPanel panelHeader = createHeaderPanel();
        
        // ====== Main content panel with CardLayout ======
        cardLayout = new CardLayout();
        panelContent = new JPanel(cardLayout);
        
        // Initialize all views in CardLayout
        JPanel platsPanel = createPlatsPanel();
        JPanel commandesPanel = CommandeView.createCommandesPanel();
        JPanel statsPanel = StatistiqueView.createStatsPanel();
        
        panelContent.add(platsPanel, PLATS_VIEW);
        panelContent.add(commandesPanel, COMMANDES_VIEW);
        panelContent.add(statsPanel, STATS_VIEW);
        
        // Show Plats view by default
        cardLayout.show(panelContent, PLATS_VIEW);
        updateButtonState(platsBtn, true);
        
        // ====== Add components to the frame ======
        frame.add(panelHeader, BorderLayout.NORTH);
        frame.add(panelContent, BorderLayout.CENTER);
        
        // Add application icon
        try {
            frame.setIconImage(Toolkit.getDefaultToolkit().getImage(
                Main.class.getResource("/images/restaurant-icon.png")));
        } catch (Exception e) {
            System.out.println("⚠️ Icone non trouvée, utilisation de l'icône par défaut");
        }
        
        frame.setVisible(true);
        
        // Show welcome message
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame,
                "🍽️ Bienvenue dans le Système de Gestion de Restaurant!\n\n" +
                "• Plats: Gestion du menu\n" +
                "• Commandes: Gestion des ordres\n" +
                "• Statistiques: Analyse des performances\n\n" +
                "Base de données connectée avec succès! ✅",
                "Bienvenue",
                JOptionPane.INFORMATION_MESSAGE);
        });
    }
    
    private static JPanel createHeaderPanel() {
        JPanel panelHeader = new JPanel(new BorderLayout());
        panelHeader.setBackground(new Color(30, 30, 30));
        panelHeader.setPreferredSize(new Dimension(1500, 70));
        
        // Buttons panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        buttonPanel.setBackground(new Color(30, 30, 30));
        
        // Create buttons and add events
        platsBtn = createHeaderButton(" Plats");
        commandesBtn = createHeaderButton(" Commandes");
        statsBtn = createHeaderButton(" Statistiques");
        
        // Add ActionListeners
        platsBtn.addActionListener(e -> showPlatsView());
        commandesBtn.addActionListener(e -> showCommandesView());
        statsBtn.addActionListener(e -> showStatsView());
        
        buttonPanel.add(platsBtn);
        buttonPanel.add(commandesBtn);
        buttonPanel.add(statsBtn);
        
        // Title panel
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(new Color(30, 30, 30));
        
        JLabel titleLabel = new JLabel("RestoAZILAL");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 22));
        titleLabel.setForeground(Color.WHITE);
        titleLabel.setHorizontalAlignment(SwingConstants.CENTER);
        
        // User info panel
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 5));
        userPanel.setBackground(new Color(30, 30, 30));
        
        JLabel userLabel = new JLabel(" Admin");
        userLabel.setFont(new Font("Arial", Font.BOLD, 12));
        userLabel.setForeground(Color.WHITE);
        
        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Arial", Font.PLAIN, 11));
        timeLabel.setForeground(Color.LIGHT_GRAY);
        
        // Update time live
        Timer timer = new Timer(1000, e -> {
            timeLabel.setText(new java.text.SimpleDateFormat("dd/MM/yyyy HH:mm:ss").format(new java.util.Date()));
        });
        timer.start();
        
        userPanel.add(userLabel);
        userPanel.add(new JSeparator(SwingConstants.VERTICAL));
        userPanel.add(timeLabel);
        
        titlePanel.add(titleLabel, BorderLayout.CENTER);
        titlePanel.add(userPanel, BorderLayout.EAST);
        
        // Add components to header panel
        panelHeader.add(buttonPanel, BorderLayout.WEST);
        panelHeader.add(titlePanel, BorderLayout.CENTER);
        
        // Add progress bar (loading indicator)
        JProgressBar progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);
        progressBar.setPreferredSize(new Dimension(200, 3));
        progressBar.setBackground(new Color(30, 30, 30));
        progressBar.setForeground(new Color(70, 130, 180));
        
        panelHeader.add(progressBar, BorderLayout.SOUTH);
        
        return panelHeader;
    }
    
    private static JButton createHeaderButton(String text) {
        JButton button = new JButton(text);
        button.setBackground(new Color(70, 130, 180));
        button.setForeground(Color.WHITE);
        button.setFont(new Font("Arial", Font.BOLD, 14));
        button.setPreferredSize(new Dimension(160, 45));
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
            BorderFactory.createEmptyBorder(5, 15, 5, 15)
        ));
        
        // Hover effects
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(new Color(40, 100, 150))) {
                    button.setBackground(new Color(90, 160, 210));
                }
                button.setCursor(new Cursor(Cursor.HAND_CURSOR));
            }
            
            public void mouseExited(java.awt.event.MouseEvent evt) {
                if (!button.getBackground().equals(new Color(40, 100, 150))) {
                    button.setBackground(new Color(70, 130, 180));
                }
                button.setCursor(new Cursor(Cursor.DEFAULT_CURSOR));
            }
        });
        
        return button;
    }
    
    // Helper method to create the Plats panel with SplitPane
    private static JPanel createPlatsPanel() {
        JPanel panelControl = PlatView.createControlPanel();
        JPanel panelMenu = PlatView.createMenuPanel();
        
        JSplitPane splitPane = new JSplitPane(JSplitPane.HORIZONTAL_SPLIT, panelControl, panelMenu);
        splitPane.setDividerLocation(450);
        splitPane.setResizeWeight(0.35);
        splitPane.setOneTouchExpandable(true);
        splitPane.setContinuousLayout(true);
        
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.add(splitPane, BorderLayout.CENTER);
        
        return mainPanel;
    }
    
    private static void showPlatsView() {
        cardLayout.show(panelContent, PLATS_VIEW);
        updateButtonState(platsBtn, true);
        updateButtonState(commandesBtn, false);
        updateButtonState(statsBtn, false);
        
    }
    
    private static void showCommandesView() {
        cardLayout.show(panelContent, COMMANDES_VIEW);
        updateButtonState(platsBtn, false);
        updateButtonState(commandesBtn, true);
        updateButtonState(statsBtn, false);
    }
    
    private static void showStatsView() {
        cardLayout.show(panelContent, STATS_VIEW);
        updateButtonState(platsBtn, false);
        updateButtonState(commandesBtn, false);
        updateButtonState(statsBtn, true);
    }
    
    private static void updateButtonState(JButton button, boolean active) {
        if (active) {
            button.setBackground(new Color(40, 100, 150));
            button.setFont(new Font("Arial", Font.BOLD, 15));
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.YELLOW, 2),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
            ));
        } else {
            button.setBackground(new Color(70, 130, 180));
            button.setFont(new Font("Arial", Font.BOLD, 14));
            button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(100, 150, 200), 1),
                BorderFactory.createEmptyBorder(5, 15, 5, 15)
            ));
        }
    }
    
    private static void showNotification(String message, Color color) {
        // Create floating notification
        JWindow notification = new JWindow(frame);
        notification.setSize(300, 60);
        notification.setLocationRelativeTo(frame);
        notification.setAlwaysOnTop(true);
        
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(color);
        panel.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15));
        
        JLabel label = new JLabel(message);
        label.setForeground(Color.WHITE);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        
        panel.add(label, BorderLayout.CENTER);
        notification.add(panel);
        
        notification.setVisible(true);
        
        // Hide notification after 2 seconds
        Timer timer = new Timer(2000, e -> {
            notification.dispose();
        });
        timer.setRepeats(false);
        timer.start();
    }
    
    // Helper function to show system messages
    public static void showSystemMessage(String title, String message, int messageType) {
        SwingUtilities.invokeLater(() -> {
            JOptionPane.showMessageDialog(frame, message, title, messageType);
        });
    }
    
    // Function to get the main window
    public static JFrame getMainFrame() {
        return frame;
    }
}