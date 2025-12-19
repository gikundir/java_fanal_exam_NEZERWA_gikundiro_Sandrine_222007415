package dashboard;

import com.utils.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.plaf.basic.BasicTabbedPaneUI;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Map;

/**
 * MainDashboard - Admin overview with working CRUD operations for all tables
 */
public class MainDashboard extends JFrame {

    private final JTabbedPane tabbedPane;
    private final JLabel statusLabel;
    private final ResearchPlatformManager manager;

    public MainDashboard() {
        manager = new ResearchPlatformManager();

        setTitle("Research Platform System - Admin");
        setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        setSize(1200, 800);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        add(createHeaderPanel(), BorderLayout.NORTH);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        tabbedPane.addTab("📊 Dashboard", createDashboardPanel());
        tabbedPane.addTab("👨‍🔬 Researchers", createResearcherPanel());
        tabbedPane.addTab("📁 Projects", createProjectPanel());
        tabbedPane.addTab("📚 Publications", createPublicationPanel());
        tabbedPane.addTab("💾 Datasets", createDatasetPanel());
        tabbedPane.addTab("🔬 Experiments", createExperimentPanel());
        tabbedPane.addTab("💰 Funding", createFundingPanel());

        tabbedPane.setUI(new BasicTabbedPaneUI() {
            @Override
            protected void installDefaults() {
                super.installDefaults();
                tabAreaInsets.left = 20;
                tabAreaInsets.right = 20;
            }
        });
        add(tabbedPane, BorderLayout.CENTER);

        statusLabel = new JLabel(" Ready - Research Platform System v1.0");
        add(createStatusBar(), BorderLayout.SOUTH);

        setJMenuBar(createMenuBar());
    }

    private JPanel createHeaderPanel() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(new Color(33, 102, 172));
        headerPanel.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel titleLabel = new JLabel("Research Platform System");
        titleLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        titleLabel.setForeground(Color.WHITE);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setBackground(new Color(33, 102, 172));

        JLabel userLabel = new JLabel("Welcome, Admin User (ADMIN)");
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        userLabel.setForeground(Color.WHITE);

        JButton logoutButton = new JButton("Logout");
        logoutButton.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutButton.setBackground(new Color(220, 53, 69));
        logoutButton.setForeground(Color.WHITE);
        logoutButton.setFocusPainted(false);
        logoutButton.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        logoutButton.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutButton.addActionListener(e -> handleLogout());

        userPanel.add(userLabel);
        userPanel.add(logoutButton);

        headerPanel.add(titleLabel, BorderLayout.WEST);
        headerPanel.add(userPanel, BorderLayout.EAST);

        return headerPanel;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(16, 16));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        // Dashboard title
        JLabel dashboardTitle = new JLabel("Dashboard Overview", SwingConstants.CENTER);
        dashboardTitle.setFont(new Font("Segoe UI Semibold", Font.BOLD, 24));
        dashboardTitle.setForeground(new Color(33, 102, 172));
        dashboardTitle.setBorder(new EmptyBorder(0, 0, 20, 0));
        panel.add(dashboardTitle, BorderLayout.NORTH);

        JPanel cards = new JPanel(new GridLayout(1, 6, 12, 12));
        cards.setBackground(panel.getBackground());

        cards.add(buildStatCard("👨‍🔬 Researchers", String.valueOf(getCount("researcher")), new Color(33, 102, 172)));
        cards.add(buildStatCard("📁 Projects", String.valueOf(getCount("project")), new Color(40, 167, 69)));
        cards.add(buildStatCard("🔬 Experiments", String.valueOf(getCount("experiment")), new Color(220, 53, 69)));
        cards.add(buildStatCard("💾 Datasets", String.valueOf(getCount("dataset")), new Color(255, 193, 7)));
        cards.add(buildStatCard("📚 Publications", String.valueOf(getCount("publication")), new Color(111, 66, 193)));
        cards.add(buildStatCard("💰 Total Funding", String.format("$%,.2f", getFundingTotal()), new Color(23, 162, 184)));

        panel.add(cards, BorderLayout.CENTER);

        JPanel recentPanel = new JPanel(new GridLayout(2, 3, 12, 12));
        recentPanel.setBorder(new EmptyBorder(12, 0, 0, 0));
        recentPanel.setBackground(panel.getBackground());

        recentPanel.add(buildRecentTablePanel("📁 Recent Projects", "project",
                new String[]{"project_id", "title", "status", "created_at"}));
        recentPanel.add(buildRecentTablePanel("🔬 Recent Experiments", "experiment",
                new String[]{"experiment_id", "title", "project_id", "started_at"}));
        recentPanel.add(buildRecentTablePanel("📚 Recent Publications", "publication",
                new String[]{"publication_id", "title", "doi", "published_date"}));
        recentPanel.add(buildRecentTablePanel("💾 Recent Datasets", "dataset",
                new String[]{"dataset_id", "name", "category", "access_type"}));
        recentPanel.add(buildRecentTablePanel("💰 Recent Funding", "funding",
                new String[]{"funding_id", "funder_name", "amount", "currency"}));
        recentPanel.add(buildRecentTablePanel("👨‍🔬 Recent Researchers", "researcher",
                new String[]{"researcher_id", "username", "full_name", "role"}));

        JButton refresh = new JButton("🔄 Refresh Dashboard");
        refresh.setBackground(new Color(0, 123, 255));
        refresh.setForeground(Color.WHITE);
        refresh.setFocusPainted(false);
        refresh.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refresh.addActionListener(e -> {
            tabbedPane.setComponentAt(0, createDashboardPanel());
            statusLabel.setText(" Dashboard refreshed at " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
        });

        JPanel bottom = new JPanel(new BorderLayout());
        bottom.setBackground(panel.getBackground());
        bottom.add(recentPanel, BorderLayout.CENTER);

        JPanel refreshWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        refreshWrap.setBackground(panel.getBackground());
        refreshWrap.add(refresh);
        bottom.add(refreshWrap, BorderLayout.SOUTH);

        panel.add(bottom, BorderLayout.SOUTH);

        return panel;
    }

    private JPanel buildStatCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel lblValue = new JLabel(value, SwingConstants.CENTER);
        lblValue.setFont(new Font("Segoe UI Semibold", Font.BOLD, 20));
        lblValue.setForeground(color);

        JLabel lblTitle = new JLabel(title, SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblTitle.setForeground(Color.DARK_GRAY);

        card.add(lblValue, BorderLayout.CENTER);
        card.add(lblTitle, BorderLayout.SOUTH);

        return card;
    }

    private JPanel buildRecentTablePanel(String title, String tableName, String[] displayColumns) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(Color.WHITE);

        // Create a titled border with better styling
        TitledBorder border = BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(200, 200, 200)),
                title
        );
        border.setTitleFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        border.setTitleColor(new Color(33, 102, 172));
        panel.setBorder(BorderFactory.createCompoundBorder(
                border,
                new EmptyBorder(8, 8, 8, 8)
        ));

        DefaultTableModel model = new DefaultTableModel();
        JTable table = new JTable(model);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 11));

        // Center align content
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);

        loadRecentRows(tableName, model, displayColumns);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setPreferredSize(new Dimension(300, 150));
        panel.add(scroll, BorderLayout.CENTER);

        return panel;
    }

    private int getCount(String table) {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            statusLabel.setText(" Error querying count for " + table + ": " + e.getMessage());
        }
        return 0;
    }

    private double getFundingTotal() {
        String sql = "SELECT SUM(amount) FROM funding WHERE currency = 'USD'";
        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            if (rs.next()) return rs.getDouble(1);
        } catch (SQLException e) {
            statusLabel.setText(" Error querying funding total: " + e.getMessage());
        }
        return 0.0;
    }

    private void loadRecentRows(String tableName, DefaultTableModel model, String[] displayColumns) {
        model.setRowCount(0);
        model.setColumnCount(0);

        StringBuilder sql = new StringBuilder("SELECT ");
        for (int i = 0; i < displayColumns.length; i++) {
            sql.append(displayColumns[i]);
            if (i < displayColumns.length - 1) sql.append(", ");
        }
        sql.append(" FROM ").append(tableName).append(" ORDER BY created_at DESC LIMIT 5");

        try (Connection conn = DBConnection.getConnection();
             Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql.toString())) {

            // Set column names
            for (String column : displayColumns) {
                model.addColumn(column.toUpperCase().replace("_", " "));
            }

            while (rs.next()) {
                Object[] row = new Object[displayColumns.length];
                for (int i = 0; i < displayColumns.length; i++) {
                    Object value = rs.getObject(i + 1);
                    // Format the value for better display
                    if (value instanceof java.sql.Date) {
                        value = new SimpleDateFormat("MMM dd, yyyy").format(value);
                    } else if (value instanceof java.sql.Timestamp) {
                        value = new SimpleDateFormat("MMM dd, yyyy HH:mm").format(value);
                    }
                    row[i] = (value != null) ? value : "N/A";
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            model.setRowCount(0);
            model.setColumnCount(0);
            model.addColumn("Error");
            model.addRow(new Object[]{"Failed to load: " + e.getMessage()});
        }
    }

    // CRUD Panels for each table
    private JPanel createResearcherPanel() {
        return createCrudTablePanel("👨‍🔬 Researcher Management", "researcher",
                new String[]{"researcher_id", "username", "email", "full_name", "role", "created_at"});
    }

    private JPanel createDatasetPanel() {
        return createCrudTablePanel("💾 Dataset Management", "dataset",
                new String[]{"dataset_id", "name", "description", "category", "price_numeric", "access_type", "status", "owner_researcher_id", "created_at"});
    }

    private JPanel createProjectPanel() {
        return createCrudTablePanel("📁 Project Management", "project",
                new String[]{"project_id", "title", "description", "status", "start_date", "end_date", "lead_researcher_id", "created_at"});
    }

    private JPanel createPublicationPanel() {
        return createCrudTablePanel("📚 Publication Management", "publication",
                new String[]{"publication_id", "title", "abstract", "doi", "published_date", "project_id", "created_at"});
    }

    private JPanel createExperimentPanel() {
        return createCrudTablePanel("🔬 Experiment Management", "experiment",
                new String[]{"experiment_id", "title", "description", "project_id", "lead_researcher_id", "started_at", "completed_at", "created_at"});
    }

    private JPanel createFundingPanel() {
        return createCrudTablePanel("💰 Funding Management", "funding",
                new String[]{"funding_id", "funder_name", "amount", "currency", "project_id", "received_date", "purpose", "created_at"});
    }

    private JPanel createCrudTablePanel(String titleText, String tableName, String[] columns) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Enhanced title with icon and better styling
        JLabel title = new JLabel(titleText, SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 22));
        title.setForeground(new Color(33, 102, 172));
        title.setBorder(new EmptyBorder(0, 0, 15, 0));
        panel.add(title, BorderLayout.NORTH);

        DefaultTableModel model = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable table = new JTable(model);
        styleTable(table);
        JScrollPane scrollPane = new JScrollPane(table);
        panel.add(scrollPane, BorderLayout.CENTER);

        loadTableData(tableName, model, columns);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn = new JButton("➕ Add");
        JButton editBtn = new JButton("✏️ Edit");
        JButton deleteBtn = new JButton("🗑️ Delete");
        JButton refreshBtn = new JButton("🔄 Refresh");

        addBtn.setBackground(new Color(40, 167, 69));
        addBtn.setForeground(Color.WHITE);
        editBtn.setBackground(new Color(0, 123, 255));
        editBtn.setForeground(Color.WHITE);
        deleteBtn.setBackground(new Color(220, 53, 69));
        deleteBtn.setForeground(Color.WHITE);
        refreshBtn.setBackground(new Color(108, 117, 125));
        refreshBtn.setForeground(Color.WHITE);

        // Set consistent button styling
        for (JButton btn : new JButton[]{addBtn, editBtn, deleteBtn, refreshBtn}) {
            btn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            btn.setFocusPainted(false);
            btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        }

        String entityName = tableName.substring(0, 1).toUpperCase() + tableName.substring(1);

        addBtn.addActionListener(e -> manager.showAddDialog(tableName, model, columns));
        editBtn.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected != -1) {
                Object id = table.getValueAt(selected, 0);
                manager.showEditDialog(tableName, id, model, columns);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a " + entityName.toLowerCase() + " to edit.");
            }
        });
        deleteBtn.addActionListener(e -> {
            int selected = table.getSelectedRow();
            if (selected != -1) {
                Object id = table.getValueAt(selected, 0);
                manager.deleteRecord(tableName, id, model, columns);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a " + entityName.toLowerCase() + " to delete.");
            }
        });
        refreshBtn.addActionListener(e -> loadTableData(tableName, model, columns));

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(28);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Header styling
        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(33, 102, 172));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer center = new DefaultTableCellRenderer();
        center.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, center);
    }

    private void loadTableData(String tableName, DefaultTableModel model, String[] columns) {
        model.setRowCount(0);
        StringBuilder sb = new StringBuilder("SELECT ");
        for (int i = 0; i < columns.length; i++) {
            sb.append(columns[i]);
            if (i < columns.length - 1) sb.append(", ");
        }
        sb.append(" FROM ").append(tableName).append(" ORDER BY ").append(columns[0]).append(" DESC");

        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sb.toString())) {

            while (rs.next()) {
                Object[] row = new Object[columns.length];
                for (int i = 0; i < columns.length; i++) {
                    try {
                        Object value = rs.getObject(i + 1);
                        // Format dates for better display
                        if (value instanceof java.sql.Date) {
                            value = new SimpleDateFormat("yyyy-MM-dd").format(value);
                        } else if (value instanceof java.sql.Timestamp) {
                            value = new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(value);
                        }
                        row[i] = (value != null) ? value : "";
                    } catch (Exception e) {
                        row[i] = "";
                    }
                }
                model.addRow(row);
            }
        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Failed to load " + tableName + " data:\n" + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        statusPanel.setPreferredSize(new Dimension(getWidth(), 28));
        statusPanel.setBackground(new Color(245, 247, 250));

        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        Timer timer = new Timer(1000, e ->
                timeLabel.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date()))
        );
        timer.setRepeats(true);
        timer.start();

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(timeLabel, BorderLayout.EAST);
        return statusPanel;
    }

    private JMenuBar createMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        Font menuFont = new Font("Segoe UI", Font.PLAIN, 14);

        JMenu fileMenu = new JMenu("File");
        fileMenu.setFont(menuFont);
        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.addActionListener(e -> confirmExit());
        fileMenu.add(exitItem);

        JMenu helpMenu = new JMenu("Help");
        helpMenu.setFont(menuFont);
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.addActionListener(e -> showAboutDialog());
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    private void handleLogout() {
        int result = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) {
            dispose();
            JOptionPane.showMessageDialog(null, "Logged out!");
        }
    }

    private void confirmExit() {
        int result = JOptionPane.showConfirmDialog(this,
                "Exit Research Platform System?", "Confirm Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) System.exit(0);
    }

    private void showAboutDialog() {
        JOptionPane.showMessageDialog(this,
                "Research Platform System v1.0\n\n" +
                        "Manage research datasets, projects, publications,\n" +
                        "experiments, and funding with ease.\n\n" +
                        "© 2025 Research Platform Team",
                "About", JOptionPane.INFORMATION_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                for (UIManager.LookAndFeelInfo info : UIManager.getInstalledLookAndFeels()) {
                    if ("Nimbus".equals(info.getName())) {
                        UIManager.setLookAndFeel(info.getClassName());
                        break;
                    }
                }
            } catch (Exception e) {
                // Use default look and feel
            }
            new MainDashboard().setVisible(true);
        });
    }

    // ResearchPlatformManager class remains the same as in your original code
    private class ResearchPlatformManager {
        // ... [Keep the existing ResearchPlatformManager code exactly as is]
        // This includes all the showAddDialog, showEditDialog, deleteRecord methods
        // and the getTableFields method

        private Map<String, String[]> getTableFields(String tableName) {
            Map<String, String[]> fields = new HashMap<>();

            switch (tableName) {
                case "researcher":
                    fields.put("add", new String[]{"username", "password_hash", "email", "full_name", "role"});
                    fields.put("edit", new String[]{"username", "email", "full_name", "role"});
                    break;
                case "dataset":
                    fields.put("add", new String[]{"name", "description", "category", "price_numeric", "access_type", "status", "owner_researcher_id"});
                    fields.put("edit", new String[]{"name", "description", "category", "price_numeric", "access_type", "status", "owner_researcher_id"});
                    break;
                case "project":
                    fields.put("add", new String[]{"title", "description", "status", "start_date", "end_date", "lead_researcher_id"});
                    fields.put("edit", new String[]{"title", "description", "status", "start_date", "end_date", "lead_researcher_id"});
                    break;
                case "publication":
                    fields.put("add", new String[]{"title", "abstract", "doi", "published_date", "project_id"});
                    fields.put("edit", new String[]{"title", "abstract", "doi", "published_date", "project_id"});
                    break;
                case "experiment":
                    fields.put("add", new String[]{"title", "description", "project_id", "lead_researcher_id", "started_at", "completed_at"});
                    fields.put("edit", new String[]{"title", "description", "project_id", "lead_researcher_id", "started_at", "completed_at"});
                    break;
                case "funding":
                    fields.put("add", new String[]{"funder_name", "amount", "currency", "project_id", "received_date", "purpose"});
                    fields.put("edit", new String[]{"funder_name", "amount", "currency", "project_id", "received_date", "purpose"});
                    break;
            }

            return fields;
        }

        public void showAddDialog(String tableName, DefaultTableModel model, String[] columns) {
            Map<String, String[]> tableFields = getTableFields(tableName);
            String[] fieldsToShow = tableFields.get("add");

            if (fieldsToShow == null) {
                JOptionPane.showMessageDialog(null, "No field configuration found for table: " + tableName);
                return;
            }

            JPanel panel = new JPanel(new GridLayout(fieldsToShow.length, 2, 5, 5));
            JTextField[] fields = new JTextField[fieldsToShow.length];

            for (int i = 0; i < fieldsToShow.length; i++) {
                String fieldName = fieldsToShow[i];
                panel.add(new JLabel(fieldName + ":"));
                fields[i] = new JTextField();
                panel.add(fields[i]);
            }

            int result = JOptionPane.showConfirmDialog(null, panel, "Add " + tableName,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    StringBuilder sqlColumns = new StringBuilder();
                    StringBuilder sqlValues = new StringBuilder();

                    for (int i = 0; i < fieldsToShow.length; i++) {
                        sqlColumns.append(fieldsToShow[i]);
                        sqlValues.append("?");
                        if (i < fieldsToShow.length - 1) {
                            sqlColumns.append(", ");
                            sqlValues.append(", ");
                        }
                    }

                    String sql = "INSERT INTO " + tableName + " (" + sqlColumns + ") VALUES (" + sqlValues + ")";
                    PreparedStatement stmt = conn.prepareStatement(sql);

                    for (int i = 0; i < fieldsToShow.length; i++) {
                        String value = fields[i].getText().trim();
                        if (value.isEmpty()) {
                            stmt.setNull(i + 1, Types.VARCHAR);
                        } else {
                            // Handle different data types
                            String fieldName = fieldsToShow[i];
                            if (fieldName.equals("price_numeric") || fieldName.equals("amount")) {
                                stmt.setBigDecimal(i + 1, new java.math.BigDecimal(value));
                            } else if (fieldName.contains("_date") || fieldName.contains("_at")) {
                                stmt.setDate(i + 1, java.sql.Date.valueOf(value));
                            } else if (fieldName.equals("researcher_id") || fieldName.equals("project_id") ||
                                    fieldName.equals("owner_researcher_id") || fieldName.equals("lead_researcher_id")) {
                                stmt.setInt(i + 1, Integer.parseInt(value));
                            } else {
                                stmt.setString(i + 1, value);
                            }
                        }
                    }

                    int rowsAffected = stmt.executeUpdate();
                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(null, tableName + " added successfully!");
                        loadTableData(tableName, model, columns);
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Error adding " + tableName + ":\n" + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Invalid number format. Please check numeric fields.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(null, "Invalid date format. Please use YYYY-MM-DD format.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        public void showEditDialog(String tableName, Object id, DefaultTableModel model, String[] columns) {
            Map<String, String[]> tableFields = getTableFields(tableName);
            String[] fieldsToShow = tableFields.get("edit");

            if (fieldsToShow == null) {
                JOptionPane.showMessageDialog(null, "No field configuration found for table: " + tableName);
                return;
            }

            JPanel panel = new JPanel(new GridLayout(fieldsToShow.length, 2, 5, 5));
            JTextField[] fields = new JTextField[fieldsToShow.length];

            // Load existing data
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("SELECT * FROM " + tableName + " WHERE " + columns[0] + "=?")) {
                stmt.setObject(1, id);
                ResultSet rs = stmt.executeQuery();

                if (rs.next()) {
                    for (int i = 0; i < fieldsToShow.length; i++) {
                        String fieldName = fieldsToShow[i];
                        panel.add(new JLabel(fieldName + ":"));
                        fields[i] = new JTextField();
                        Object value = rs.getObject(fieldName);
                        if (value != null) {
                            fields[i].setText(value.toString());
                        }
                        panel.add(fields[i]);
                    }
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Error loading data: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int result = JOptionPane.showConfirmDialog(null, panel, "Edit " + tableName,
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                try (Connection conn = DBConnection.getConnection()) {
                    StringBuilder sql = new StringBuilder("UPDATE " + tableName + " SET ");

                    for (int i = 0; i < fieldsToShow.length; i++) {
                        sql.append(fieldsToShow[i]).append("=?");
                        if (i < fieldsToShow.length - 1) {
                            sql.append(", ");
                        }
                    }

                    sql.append(" WHERE ").append(columns[0]).append("=?");
                    PreparedStatement stmt = conn.prepareStatement(sql.toString());

                    for (int i = 0; i < fieldsToShow.length; i++) {
                        String value = fields[i].getText().trim();
                        String fieldName = fieldsToShow[i];

                        if (value.isEmpty()) {
                            stmt.setNull(i + 1, Types.VARCHAR);
                        } else {
                            // Handle different data types
                            if (fieldName.equals("price_numeric") || fieldName.equals("amount")) {
                                stmt.setBigDecimal(i + 1, new java.math.BigDecimal(value));
                            } else if (fieldName.contains("_date") || fieldName.contains("_at")) {
                                stmt.setDate(i + 1, java.sql.Date.valueOf(value));
                            } else if (fieldName.equals("researcher_id") || fieldName.equals("project_id") ||
                                    fieldName.equals("owner_researcher_id") || fieldName.equals("lead_researcher_id")) {
                                stmt.setInt(i + 1, Integer.parseInt(value));
                            } else {
                                stmt.setString(i + 1, value);
                            }
                        }
                    }

                    stmt.setObject(fieldsToShow.length + 1, id);

                    int rowsAffected = stmt.executeUpdate();
                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(null, tableName + " updated successfully!");
                        loadTableData(tableName, model, columns);
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Error updating " + tableName + ":\n" + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                } catch (NumberFormatException e) {
                    JOptionPane.showMessageDialog(null, "Invalid number format. Please check numeric fields.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                } catch (IllegalArgumentException e) {
                    JOptionPane.showMessageDialog(null, "Invalid date format. Please use YYYY-MM-DD format.",
                            "Input Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        public void deleteRecord(String tableName, Object id, DefaultTableModel model, String[] columns) {
            int confirm = JOptionPane.showConfirmDialog(null,
                    "Are you sure you want to delete this " + tableName + "?\nThis action cannot be undone.",
                    "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("DELETE FROM " + tableName + " WHERE " + columns[0] + "=?")) {
                    stmt.setObject(1, id);
                    int rowsAffected = stmt.executeUpdate();

                    if (rowsAffected > 0) {
                        JOptionPane.showMessageDialog(null, tableName + " deleted successfully!");
                        loadTableData(tableName, model, columns);
                    }
                } catch (SQLException e) {
                    JOptionPane.showMessageDialog(null, "Error deleting " + tableName + ":\n" + e.getMessage(),
                            "Database Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }

        private void loadTableData(String tableName, DefaultTableModel model, String[] columns) {
            model.setRowCount(0);
            StringBuilder sb = new StringBuilder("SELECT ");
            for (int i = 0; i < columns.length; i++) {
                sb.append(columns[i]);
                if (i < columns.length - 1) sb.append(", ");
            }
            sb.append(" FROM ").append(tableName).append(" ORDER BY ").append(columns[0]).append(" DESC");

            try (Connection conn = DBConnection.getConnection();
                 Statement stmt = conn.createStatement();
                 ResultSet rs = stmt.executeQuery(sb.toString())) {

                while (rs.next()) {
                    Object[] row = new Object[columns.length];
                    for (int i = 0; i < columns.length; i++) {
                        try {
                            Object value = rs.getObject(i + 1);
                            row[i] = (value != null) ? value : "";
                        } catch (Exception e) {
                            row[i] = "";
                        }
                    }
                    model.addRow(row);
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(null, "Failed to load " + tableName + " data:\n" + e.getMessage(),
                        "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
}