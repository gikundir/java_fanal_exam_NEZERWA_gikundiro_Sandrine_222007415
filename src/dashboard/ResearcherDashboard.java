package dashboard;

import com.utils.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.DefaultTableCellRenderer;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Vector;

public class ResearcherDashboard extends JFrame {

    private int researcherId;
    private JTabbedPane tabbedPane;
    private JTable projectTable, experimentTable, publicationTable, datasetTable;
    private JLabel statusLabel;
    private JLabel welcomeLabel;

    public ResearcherDashboard(int researcherId) {
        this.researcherId = researcherId;
        setTitle("Research Platform System - Researcher");
        setSize(1200, 800);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setExtendedState(JFrame.MAXIMIZED_BOTH);
        setLayout(new BorderLayout());

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent e) {
                confirmExit();
            }
        });

        add(createHeader(), BorderLayout.NORTH);
        add(createDashboardPanel(), BorderLayout.CENTER);
        add(createStatusBar(), BorderLayout.SOUTH);

        loadAllTables();
        loadResearcherInfo();
    }

    private void loadResearcherInfo() {
        String sql = "SELECT full_name, email, role FROM researcher WHERE researcher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, researcherId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) {
                String name = rs.getString("full_name");
                String email = rs.getString("email");
                String role = rs.getString("role");
                welcomeLabel.setText("Welcome, " + name + " (" + role + ") - " + email);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(new Color(33, 102, 172));
        header.setBorder(new EmptyBorder(15, 30, 15, 30));

        JLabel title = new JLabel("Research Platform System");
        title.setFont(new Font("Segoe UI Semibold", Font.BOLD, 28));
        title.setForeground(Color.WHITE);

        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setBackground(new Color(33, 102, 172));

        welcomeLabel = new JLabel("Welcome, Researcher");
        welcomeLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        welcomeLabel.setForeground(Color.WHITE);

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.setBackground(new Color(220, 53, 69));
        logoutBtn.setForeground(Color.WHITE);
        logoutBtn.setFocusPainted(false);
        logoutBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));
        logoutBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        logoutBtn.addActionListener(e -> handleLogout());

        userPanel.add(welcomeLabel);
        userPanel.add(logoutBtn);

        header.add(title, BorderLayout.WEST);
        header.add(userPanel, BorderLayout.EAST);
        return header;
    }

    private JPanel createDashboardPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        panel.setBackground(new Color(245, 247, 250));

        // Statistics Cards
        JPanel statsPanel = new JPanel(new GridLayout(1, 4, 15, 15));
        statsPanel.setBackground(panel.getBackground());
        statsPanel.setBorder(new EmptyBorder(0, 0, 20, 0));

        statsPanel.add(createStatCard("📁 Projects", getCount("project", "lead_researcher_id"), new Color(33, 102, 172)));
        statsPanel.add(createStatCard("🔬 Experiments", getCount("experiment", "lead_researcher_id"), new Color(40, 167, 69)));
        statsPanel.add(createStatCard("📚 Publications", getPublicationCount(), new Color(220, 53, 69)));
        statsPanel.add(createStatCard("💾 Datasets", getCount("dataset", "owner_researcher_id"), new Color(255, 193, 7)));

        panel.add(statsPanel, BorderLayout.NORTH);

        // Tabbed interface for detailed views
        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        tabbedPane.setBackground(Color.WHITE);

        projectTable = new JTable();
        tabbedPane.addTab("📁 My Projects", createCrudPanel(projectTable, "project", "lead_researcher_id",
                new String[]{"project_id", "title", "description", "status", "start_date", "end_date", "created_at"}));

        experimentTable = new JTable();
        tabbedPane.addTab("🔬 My Experiments", createCrudPanel(experimentTable, "experiment", "lead_researcher_id",
                new String[]{"experiment_id", "title", "description", "project_id", "started_at", "completed_at", "created_at"}));

        publicationTable = new JTable();
        tabbedPane.addTab("📚 My Publications", createPublicationPanel());

        datasetTable = new JTable();
        tabbedPane.addTab("💾 My Datasets", createCrudPanel(datasetTable, "dataset", "owner_researcher_id",
                new String[]{"dataset_id", "name", "description", "category", "price_numeric", "access_type", "status", "created_at"}));

        panel.add(tabbedPane, BorderLayout.CENTER);

        return panel;
    }

    private JPanel createPublicationPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Table styling
        publicationTable.setFillsViewportHeight(true);
        publicationTable.setRowHeight(32);
        publicationTable.setGridColor(new Color(240, 240, 240));
        publicationTable.setShowGrid(true);
        publicationTable.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Header styling
        publicationTable.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        publicationTable.getTableHeader().setBackground(new Color(33, 102, 172));
        publicationTable.getTableHeader().setForeground(Color.WHITE);
        publicationTable.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        publicationTable.setDefaultRenderer(Object.class, centerRenderer);

        JScrollPane scroll = new JScrollPane(publicationTable);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scroll, BorderLayout.CENTER);

        // CRUD buttons with better styling
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn = createStyledButton("➕ Add", new Color(40, 167, 69));
        JButton editBtn = createStyledButton("✏️ Edit", new Color(0, 123, 255));
        JButton deleteBtn = createStyledButton("🗑️ Delete", new Color(220, 53, 69));
        JButton refreshBtn = createStyledButton("🔄 Refresh", new Color(108, 117, 125));

        addBtn.addActionListener(e -> showPublicationDialog(null));
        editBtn.addActionListener(e -> {
            int sel = publicationTable.getSelectedRow();
            if (sel != -1) {
                showPublicationDialog(publicationTable.getValueAt(sel, 0));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a publication to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteBtn.addActionListener(e -> {
            int sel = publicationTable.getSelectedRow();
            if (sel != -1) {
                deletePublication(publicationTable.getValueAt(sel, 0));
            } else {
                JOptionPane.showMessageDialog(this, "Please select a publication to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        refreshBtn.addActionListener(e -> loadPublicationTable());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);

        // Load initial data
        loadPublicationTable();

        return panel;
    }

    private void loadPublicationTable() {
        // Publications are linked through project -> lead_researcher_id
        String sql = "SELECT p.* FROM publication p " +
                "JOIN project pr ON p.project_id = pr.project_id " +
                "WHERE pr.lead_researcher_id = ? " +
                "ORDER BY p.created_at DESC";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, researcherId);
            ResultSet rs = stmt.executeQuery();
            publicationTable.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading publications: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private int getPublicationCount() {
        String sql = "SELECT COUNT(*) FROM publication p " +
                "JOIN project pr ON p.project_id = pr.project_id " +
                "WHERE pr.lead_researcher_id = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, researcherId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private void showPublicationDialog(Object publicationId) {
        try (Connection conn = DBConnection.getConnection()) {
            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));

            JTextField titleField = new JTextField();
            JTextArea abstractArea = new JTextArea(3, 20);
            abstractArea.setLineWrap(true);
            abstractArea.setWrapStyleWord(true);
            JTextField doiField = new JTextField();
            JTextField publishedDateField = new JTextField();
            JTextField projectIdField = new JTextField();

            // Get researcher's projects for dropdown
            Vector<Integer> projectIds = new Vector<>();
            String projectsSql = "SELECT project_id, title FROM project WHERE lead_researcher_id = ?";
            PreparedStatement projectsStmt = conn.prepareStatement(projectsSql);
            projectsStmt.setInt(1, researcherId);
            ResultSet projectsRs = projectsStmt.executeQuery();

            while (projectsRs.next()) {
                projectIds.add(projectsRs.getInt("project_id"));
            }

            JComboBox<Integer> projectCombo = new JComboBox<>(projectIds);

            panel.add(new JLabel("Title:"));
            panel.add(titleField);
            panel.add(new JLabel("Abstract:"));
            panel.add(new JScrollPane(abstractArea));
            panel.add(new JLabel("DOI:"));
            panel.add(doiField);
            panel.add(new JLabel("Published Date (YYYY-MM-DD):"));
            panel.add(publishedDateField);
            panel.add(new JLabel("Project ID:"));
            panel.add(projectCombo);

            // Pre-fill for edit mode
            if (publicationId != null) {
                String selectSql = "SELECT * FROM publication WHERE publication_id = ?";
                PreparedStatement selectStmt = conn.prepareStatement(selectSql);
                selectStmt.setObject(1, publicationId);
                ResultSet rs = selectStmt.executeQuery();

                if (rs.next()) {
                    titleField.setText(rs.getString("title"));
                    abstractArea.setText(rs.getString("abstract"));
                    doiField.setText(rs.getString("doi"));
                    if (rs.getDate("published_date") != null) {
                        publishedDateField.setText(rs.getDate("published_date").toString());
                    }
                    projectCombo.setSelectedItem(rs.getInt("project_id"));
                }
            }

            int result = JOptionPane.showConfirmDialog(this, panel,
                    (publicationId == null ? "Add New Publication" : "Edit Publication"),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                if (publicationId == null) {
                    // INSERT
                    String insertSql = "INSERT INTO publication (title, abstract, doi, published_date, project_id) VALUES (?, ?, ?, ?, ?)";
                    PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                    insertStmt.setString(1, titleField.getText());
                    insertStmt.setString(2, abstractArea.getText());
                    insertStmt.setString(3, doiField.getText());

                    if (!publishedDateField.getText().trim().isEmpty()) {
                        insertStmt.setDate(4, java.sql.Date.valueOf(publishedDateField.getText()));
                    } else {
                        insertStmt.setNull(4, Types.DATE);
                    }

                    insertStmt.setInt(5, (Integer) projectCombo.getSelectedItem());
                    insertStmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Publication added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                } else {
                    // UPDATE
                    String updateSql = "UPDATE publication SET title=?, abstract=?, doi=?, published_date=?, project_id=? WHERE publication_id=?";
                    PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                    updateStmt.setString(1, titleField.getText());
                    updateStmt.setString(2, abstractArea.getText());
                    updateStmt.setString(3, doiField.getText());

                    if (!publishedDateField.getText().trim().isEmpty()) {
                        updateStmt.setDate(4, java.sql.Date.valueOf(publishedDateField.getText()));
                    } else {
                        updateStmt.setNull(4, Types.DATE);
                    }

                    updateStmt.setInt(5, (Integer) projectCombo.getSelectedItem());
                    updateStmt.setObject(6, publicationId);
                    updateStmt.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Publication updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
                loadPublicationTable();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void deletePublication(Object publicationId) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this publication?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM publication WHERE publication_id=?")) {
                stmt.setObject(1, publicationId);
                int affected = stmt.executeUpdate();
                if (affected > 0) {
                    JOptionPane.showMessageDialog(this, "Publication deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadPublicationTable();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting publication: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private JPanel createStatCard(String title, int count, Color color) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)),
                new EmptyBorder(20, 20, 20, 20)
        ));

        JLabel countLabel = new JLabel(String.valueOf(count), SwingConstants.CENTER);
        countLabel.setFont(new Font("Segoe UI Semibold", Font.BOLD, 32));
        countLabel.setForeground(color);

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        titleLabel.setForeground(Color.DARK_GRAY);

        card.add(countLabel, BorderLayout.CENTER);
        card.add(titleLabel, BorderLayout.SOUTH);

        return card;
    }

    private JPanel createCrudPanel(JTable table, String tableName, String researcherColumn, String[] displayColumns) {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        panel.setBackground(Color.WHITE);

        // Table styling
        table.setFillsViewportHeight(true);
        table.setRowHeight(32);
        table.setGridColor(new Color(240, 240, 240));
        table.setShowGrid(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        // Header styling
        table.getTableHeader().setFont(new Font("Segoe UI Semibold", Font.BOLD, 12));
        table.getTableHeader().setBackground(new Color(33, 102, 172));
        table.getTableHeader().setForeground(Color.WHITE);
        table.getTableHeader().setReorderingAllowed(false);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.setDefaultRenderer(Object.class, centerRenderer);

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        panel.add(scroll, BorderLayout.CENTER);

        // CRUD buttons with better styling
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 10));
        btnPanel.setBackground(Color.WHITE);

        JButton addBtn = createStyledButton("➕ Add", new Color(40, 167, 69));
        JButton editBtn = createStyledButton("✏️ Edit", new Color(0, 123, 255));
        JButton deleteBtn = createStyledButton("🗑️ Delete", new Color(220, 53, 69));
        JButton refreshBtn = createStyledButton("🔄 Refresh", new Color(108, 117, 125));

        addBtn.addActionListener(e -> showCrudDialog(tableName, null, table, displayColumns));
        editBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel != -1) {
                showCrudDialog(tableName, table.getValueAt(sel, 0), table, displayColumns);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a record to edit.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        deleteBtn.addActionListener(e -> {
            int sel = table.getSelectedRow();
            if (sel != -1) {
                deleteRecord(tableName, table.getValueAt(sel, 0), table);
            } else {
                JOptionPane.showMessageDialog(this, "Please select a record to delete.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            }
        });
        refreshBtn.addActionListener(e -> loadAllTables());

        btnPanel.add(addBtn);
        btnPanel.add(editBtn);
        btnPanel.add(deleteBtn);
        btnPanel.add(refreshBtn);

        panel.add(btnPanel, BorderLayout.SOUTH);

        return panel;
    }

    private JButton createStyledButton(String text, Color bgColor) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 12));
        button.setBackground(bgColor);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return button;
    }

    private void loadAllTables() {
        loadTable(projectTable, "project", "lead_researcher_id");
        loadTable(experimentTable, "experiment", "lead_researcher_id");
        loadPublicationTable(); // Use the corrected publication loading
        loadTable(datasetTable, "dataset", "owner_researcher_id");
        statusLabel.setText(" Data refreshed at " + new SimpleDateFormat("HH:mm:ss").format(new Date()));
    }

    private void loadTable(JTable table, String tableName, String researcherColumn) {
        String sql = "SELECT * FROM " + tableName + " WHERE " + researcherColumn + "=? ORDER BY created_at DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, researcherId);
            ResultSet rs = stmt.executeQuery();
            table.setModel(buildTableModel(rs));
        } catch (SQLException ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading " + tableName + " data: " + ex.getMessage(),
                    "Database Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void showCrudDialog(String table, Object id, JTable tableView, String[] displayColumns) {
        try (Connection conn = DBConnection.getConnection()) {
            ResultSet rs;
            PreparedStatement stmt;
            Vector<String> columnNames = new Vector<>();

            if (id == null) {
                // Add mode - get column structure
                rs = conn.createStatement().executeQuery("SELECT * FROM " + table + " LIMIT 1");
            } else {
                // Edit mode - get existing data
                stmt = conn.prepareStatement("SELECT * FROM " + table + " WHERE " + table + "_id=?");
                stmt.setObject(1, id);
                rs = stmt.executeQuery();
            }

            ResultSetMetaData meta = rs.getMetaData();
            int columnCount = meta.getColumnCount();

            // Skip auto-generated columns (ID and created_at)
            JPanel panel = new JPanel(new GridLayout(0, 2, 10, 10));
            panel.setBorder(new EmptyBorder(20, 20, 20, 20));
            Vector<JTextField> fields = new Vector<>();

            for (int i = 2; i <= columnCount; i++) { // Start from 2 to skip ID
                String columnName = meta.getColumnName(i);
                if (columnName.equals("created_at") || columnName.equals("updated_at")) {
                    continue; // Skip timestamp columns
                }

                JLabel label = new JLabel(columnName.replace("_", " ").toUpperCase() + ":");
                label.setFont(new Font("Segoe UI", Font.BOLD, 12));
                panel.add(label);

                JTextField field = new JTextField();
                field.setFont(new Font("Segoe UI", Font.PLAIN, 12));
                panel.add(field);
                fields.add(field);
                columnNames.add(columnName);
            }

            // Pre-fill data for edit mode
            if (id != null && rs.next()) {
                int fieldIndex = 0;
                for (int i = 2; i <= columnCount; i++) {
                    String columnName = meta.getColumnName(i);
                    if (columnName.equals("created_at") || columnName.equals("updated_at")) {
                        continue;
                    }
                    Object value = rs.getObject(i);
                    if (value != null) {
                        fields.get(fieldIndex).setText(value.toString());
                    }
                    fieldIndex++;
                }
            }

            int result = JOptionPane.showConfirmDialog(this, panel,
                    (id == null ? "Add New " : "Edit ") + table.substring(0, 1).toUpperCase() + table.substring(1),
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

            if (result == JOptionPane.OK_OPTION) {
                if (id == null) {
                    // INSERT
                    StringBuilder sqlBuilder = new StringBuilder("INSERT INTO " + table + " (");
                    StringBuilder valuesBuilder = new StringBuilder("VALUES (");

                    for (int i = 0; i < columnNames.size(); i++) {
                        sqlBuilder.append(columnNames.get(i));
                        valuesBuilder.append("?");
                        if (i < columnNames.size() - 1) {
                            sqlBuilder.append(", ");
                            valuesBuilder.append(", ");
                        }
                    }
                    sqlBuilder.append(") ").append(valuesBuilder).append(")");

                    PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString());
                    for (int i = 0; i < fields.size(); i++) {
                        setPreparedStatementValue(ps, i + 1, fields.get(i).getText(), columnNames.get(i));
                    }
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Record added successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);

                } else {
                    // UPDATE
                    StringBuilder sqlBuilder = new StringBuilder("UPDATE " + table + " SET ");
                    for (int i = 0; i < columnNames.size(); i++) {
                        sqlBuilder.append(columnNames.get(i)).append("=?");
                        if (i < columnNames.size() - 1) {
                            sqlBuilder.append(", ");
                        }
                    }
                    sqlBuilder.append(" WHERE ").append(table).append("_id=?");

                    PreparedStatement ps = conn.prepareStatement(sqlBuilder.toString());
                    for (int i = 0; i < fields.size(); i++) {
                        setPreparedStatementValue(ps, i + 1, fields.get(i).getText(), columnNames.get(i));
                    }
                    ps.setObject(fields.size() + 1, id);
                    ps.executeUpdate();
                    JOptionPane.showMessageDialog(this, "Record updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                }
                loadAllTables();
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
            e.printStackTrace();
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error: " + e.getMessage(),
                    "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void setPreparedStatementValue(PreparedStatement ps, int index, String value, String columnName) throws SQLException {
        if (value == null || value.trim().isEmpty()) {
            ps.setNull(index, Types.VARCHAR);
        } else if (columnName.equals("researcher_id") || columnName.equals("project_id") ||
                columnName.equals("owner_researcher_id") || columnName.equals("lead_researcher_id")) {
            ps.setInt(index, Integer.parseInt(value));
        } else if (columnName.equals("price_numeric") || columnName.equals("amount")) {
            ps.setBigDecimal(index, new java.math.BigDecimal(value));
        } else if (columnName.contains("_date") || columnName.endsWith("_at")) {
            ps.setDate(index, java.sql.Date.valueOf(value));
        } else {
            ps.setString(index, value);
        }
    }

    private void deleteRecord(String table, Object id, JTable tableView) {
        int confirm = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to delete this record?\nThis action cannot be undone.",
                "Confirm Delete", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);

        if (confirm == JOptionPane.YES_OPTION) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("DELETE FROM " + table + " WHERE " + table + "_id=?")) {
                stmt.setObject(1, id);
                int affected = stmt.executeUpdate();
                if (affected > 0) {
                    JOptionPane.showMessageDialog(this, "Record deleted successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    loadAllTables();
                }
            } catch (SQLException e) {
                JOptionPane.showMessageDialog(this, "Error deleting record: " + e.getMessage(),
                        "Database Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private int getCount(String table, String researcherColumn) {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + researcherColumn + "=?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, researcherId);
            ResultSet rs = stmt.executeQuery();
            if (rs.next()) return rs.getInt(1);
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return 0;
    }

    private JPanel createStatusBar() {
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createEtchedBorder());
        statusPanel.setPreferredSize(new Dimension(getWidth(), 32));
        statusPanel.setBackground(new Color(245, 247, 250));

        statusLabel = new JLabel(" Ready - Researcher Dashboard v1.0");
        statusLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        JLabel timeLabel = new JLabel();
        timeLabel.setFont(new Font("Consolas", Font.PLAIN, 12));
        Timer timer = new Timer(1000, e ->
                timeLabel.setText(new SimpleDateFormat("yyyy-MM-dd HH:mm:ss").format(new Date())));
        timer.setRepeats(true);
        timer.start();

        statusPanel.add(statusLabel, BorderLayout.WEST);
        statusPanel.add(timeLabel, BorderLayout.EAST);
        return statusPanel;
    }

    private void handleLogout() {
        int res = JOptionPane.showConfirmDialog(this,
                "Are you sure you want to logout?", "Confirm Logout",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (res == JOptionPane.YES_OPTION) {
            dispose();
            JOptionPane.showMessageDialog(null, "Logged out successfully!");
        }
    }

    private void confirmExit() {
        int result = JOptionPane.showConfirmDialog(this,
                "Exit Research Platform System?", "Confirm Exit",
                JOptionPane.YES_NO_OPTION, JOptionPane.QUESTION_MESSAGE);
        if (result == JOptionPane.YES_OPTION) System.exit(0);
    }

    public static DefaultTableModel buildTableModel(ResultSet rs) throws SQLException {
        ResultSetMetaData metaData = rs.getMetaData();
        Vector<String> columnNames = new Vector<>();
        int columnCount = metaData.getColumnCount();
        for (int i = 1; i <= columnCount; i++) {
            columnNames.add(metaData.getColumnName(i).toUpperCase().replace("_", " "));
        }

        Vector<Vector<Object>> data = new Vector<>();
        while (rs.next()) {
            Vector<Object> row = new Vector<>();
            for (int i = 1; i <= columnCount; i++) {
                Object value = rs.getObject(i);
                // Format dates for better display
                if (value instanceof java.sql.Date) {
                    value = new SimpleDateFormat("yyyy-MM-dd").format(value);
                } else if (value instanceof java.sql.Timestamp) {
                    value = new SimpleDateFormat("yyyy-MM-dd HH:mm").format(value);
                }
                row.add(value != null ? value : "");
            }
            data.add(row);
        }

        return new DefaultTableModel(data, columnNames) {
            @Override
            public boolean isCellEditable(int row, int col) {
                return false;
            }
        };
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
            new ResearcherDashboard(1).setVisible(true);
        });
    }
}