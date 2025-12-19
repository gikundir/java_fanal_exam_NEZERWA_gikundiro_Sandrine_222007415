package dashboard;

import com.utils.DBConnection;

import javax.swing.*;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.*;

public class AdminDashboard extends JFrame {

    private JTabbedPane tabbedPane;

    public AdminDashboard() {
        setTitle("Admin Dashboard");
        setSize(1000, 650);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        tabbedPane = new JTabbedPane();

        // Tabs
        tabbedPane.addTab("Researchers", createResearchersPanel());
        tabbedPane.addTab("Projects", createProjectsPanel());
        tabbedPane.addTab("Experiments", createExperimentsPanel());
        tabbedPane.addTab("Datasets", createDatasetsPanel());
        tabbedPane.addTab("Publications", createPublicationsPanel());
        tabbedPane.addTab("Funding", createFundingPanel());

        add(tabbedPane);
    }

    // -------------------- Researchers Panel --------------------
    private JPanel createResearchersPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);

        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        buttons.add(refreshBtn); buttons.add(addBtn); buttons.add(editBtn); buttons.add(deleteBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshResearchers(model);

        refreshBtn.addActionListener(e -> refreshResearchers(model));
        addBtn.addActionListener(e -> addOrEditResearcher(model, null));
        editBtn.addActionListener(e -> editSelectedResearcher(table, model));
        deleteBtn.addActionListener(e -> deleteSelectedResearcher(table, model));

        return panel;
    }

    private void refreshResearchers(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Username", "Full Name", "Email", "Role", "Created At"});
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT researcher_id, username, full_name, email, role, created_at FROM researcher")) {

            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("researcher_id"),
                        rs.getString("username"),
                        rs.getString("full_name"),
                        rs.getString("email"),
                        rs.getString("role"),
                        rs.getTimestamp("created_at")
                });
            }
        } catch (SQLException ex) {
            ex.printStackTrace();
        }
    }

    private void addOrEditResearcher(DefaultTableModel model, Integer researcherId) {
        JTextField usernameField = new JTextField();
        JTextField fullNameField = new JTextField();
        JTextField emailField = new JTextField();
        JTextField roleField = new JTextField();

        if (researcherId != null) {
            try (Connection conn = DBConnection.getConnection();
                 PreparedStatement stmt = conn.prepareStatement("SELECT * FROM researcher WHERE researcher_id=?")) {
                stmt.setInt(1, researcherId);
                ResultSet rs = stmt.executeQuery();
                if (rs.next()) {
                    usernameField.setText(rs.getString("username"));
                    fullNameField.setText(rs.getString("full_name"));
                    emailField.setText(rs.getString("email"));
                    roleField.setText(rs.getString("role"));
                }
            } catch (SQLException e) { e.printStackTrace(); }
        }

        Object[] inputs = {
                "Username:", usernameField,
                "Full Name:", fullNameField,
                "Email:", emailField,
                "Role:", roleField
        };

        int result = JOptionPane.showConfirmDialog(this, inputs, researcherId == null ? "Add Researcher" : "Edit Researcher", JOptionPane.OK_CANCEL_OPTION);
        if (result == JOptionPane.OK_OPTION) {
            try (Connection conn = DBConnection.getConnection()) {
                if (researcherId == null) {
                    String insert = "INSERT INTO researcher (username, full_name, email, role, created_at) VALUES (?,?,?,?,NOW())";
                    try (PreparedStatement stmt = conn.prepareStatement(insert)) {
                        stmt.setString(1, usernameField.getText());
                        stmt.setString(2, fullNameField.getText());
                        stmt.setString(3, emailField.getText());
                        stmt.setString(4, roleField.getText());
                        stmt.executeUpdate();
                    }
                } else {
                    String update = "UPDATE researcher SET username=?, full_name=?, email=?, role=? WHERE researcher_id=?";
                    try (PreparedStatement stmt = conn.prepareStatement(update)) {
                        stmt.setString(1, usernameField.getText());
                        stmt.setString(2, fullNameField.getText());
                        stmt.setString(3, emailField.getText());
                        stmt.setString(4, roleField.getText());
                        stmt.setInt(5, researcherId);
                        stmt.executeUpdate();
                    }
                }
                refreshResearchers(model);
            } catch (SQLException e) {
                e.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error saving researcher: " + e.getMessage());
            }
        }
    }

    private void editSelectedResearcher(JTable table, DefaultTableModel model) {
        int selected = table.getSelectedRow();
        if (selected != -1) {
            int researcherId = (int) table.getValueAt(selected, 0);
            addOrEditResearcher(model, researcherId);
        } else JOptionPane.showMessageDialog(this, "Please select a researcher to edit.");
    }

    private void deleteSelectedResearcher(JTable table, DefaultTableModel model) {
        int selected = table.getSelectedRow();
        if (selected != -1) {
            int researcherId = (int) table.getValueAt(selected, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this researcher?", "Confirm Delete", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                try (Connection conn = DBConnection.getConnection();
                     PreparedStatement stmt = conn.prepareStatement("DELETE FROM researcher WHERE researcher_id=?")) {
                    stmt.setInt(1, researcherId);
                    stmt.executeUpdate();
                    refreshResearchers(model);
                } catch (SQLException e) { e.printStackTrace(); }
            }
        } else JOptionPane.showMessageDialog(this, "Please select a researcher to delete.");
    }

    // -------------------- Projects Panel --------------------
    private JPanel createProjectsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        JButton addBtn = new JButton("Add");
        JButton editBtn = new JButton("Edit");
        JButton deleteBtn = new JButton("Delete");
        buttons.add(refreshBtn); buttons.add(addBtn); buttons.add(editBtn); buttons.add(deleteBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshProjects(model);

        refreshBtn.addActionListener(e -> refreshProjects(model));
        addBtn.addActionListener(e -> addOrEditProject(model, null));
        editBtn.addActionListener(e -> editSelectedProject(table, model));
        deleteBtn.addActionListener(e -> deleteSelectedProject(table, model));

        return panel;
    }

    private void editSelectedProject(JTable table, DefaultTableModel model) {
    }

    private void deleteSelectedProject(JTable table, DefaultTableModel model) {
    }

    private void addOrEditProject(DefaultTableModel model, Object o) {
    }

    private void refreshProjects(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Title", "Description", "Status", "Start Date", "End Date", "Lead Researcher"});
        String query = "SELECT p.project_id, p.title, p.description, p.status, p.start_date, p.end_date, r.full_name AS lead_researcher " +
                "FROM project p LEFT JOIN researcher r ON p.lead_researcher_id = r.researcher_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("project_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("status"),
                        rs.getDate("start_date"),
                        rs.getDate("end_date"),
                        rs.getString("lead_researcher")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // -------------------- Experiments Panel --------------------
    private JPanel createExperimentsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshExperiments(model));
        refreshExperiments(model);
        return panel;
    }

    private void refreshExperiments(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Title", "Description", "Project", "Lead Researcher", "Started At", "Completed At"});
        String query = "SELECT e.experiment_id, e.title, e.description, p.title AS project_title, r.full_name AS lead_researcher, e.started_at, e.completed_at " +
                "FROM experiment e LEFT JOIN project p ON e.project_id = p.project_id " +
                "LEFT JOIN researcher r ON e.lead_researcher_id = r.researcher_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("experiment_id"),
                        rs.getString("title"),
                        rs.getString("description"),
                        rs.getString("project_title"),
                        rs.getString("lead_researcher"),
                        rs.getTimestamp("started_at"),
                        rs.getTimestamp("completed_at")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // -------------------- Datasets Panel --------------------
    private JPanel createDatasetsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshDatasets(model));
        refreshDatasets(model);
        return panel;
    }

    private void refreshDatasets(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Name", "Description", "Category", "Price", "Access Type", "Status", "Owner"});
        String query = "SELECT d.dataset_id, d.name, d.description, d.category, d.price_numeric, d.access_type, d.status, r.full_name AS owner " +
                "FROM dataset d LEFT JOIN researcher r ON d.owner_researcher_id = r.researcher_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("dataset_id"),
                        rs.getString("name"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getDouble("price_numeric"),
                        rs.getString("access_type"),
                        rs.getString("status"),
                        rs.getString("owner")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // -------------------- Publications Panel --------------------
    private JPanel createPublicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshPublications(model));
        refreshPublications(model);
        return panel;
    }

    private void refreshPublications(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Title", "DOI", "Published Date", "Project"});
        String query = "SELECT pub.publication_id, pub.title, pub.doi, pub.published_date, p.title AS project_title " +
                "FROM publication pub LEFT JOIN project p ON pub.project_id = p.project_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("publication_id"),
                        rs.getString("title"),
                        rs.getString("doi"),
                        rs.getDate("published_date"),
                        rs.getString("project_title")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // -------------------- Funding Panel --------------------
    private JPanel createFundingPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        JTable table = new JTable();
        styleTable(table);
        DefaultTableModel model = new DefaultTableModel();
        table.setModel(model);
        panel.add(new JScrollPane(table), BorderLayout.CENTER);

        JPanel buttons = new JPanel();
        JButton refreshBtn = new JButton("Refresh");
        buttons.add(refreshBtn);
        panel.add(buttons, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshFunding(model));
        refreshFunding(model);
        return panel;
    }

    private void refreshFunding(DefaultTableModel model) {
        model.setRowCount(0);
        model.setColumnIdentifiers(new Object[]{"ID", "Funder Name", "Amount", "Currency", "Project", "Received Date", "Purpose"});
        String query = "SELECT f.funding_id, f.funder_name, f.amount, f.currency, p.title AS project_title, f.received_date, f.purpose " +
                "FROM funding f LEFT JOIN project p ON f.project_id = p.project_id";
        try (Connection conn = DBConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(query)) {
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("funding_id"),
                        rs.getString("funder_name"),
                        rs.getDouble("amount"),
                        rs.getString("currency"),
                        rs.getString("project_title"),
                        rs.getDate("received_date"),
                        rs.getString("purpose")
                });
            }
        } catch (SQLException ex) { ex.printStackTrace(); }
    }

    // -------------------- Utility Table Styling --------------------
    private void styleTable(JTable table) {
        table.setFillsViewportHeight(true);
        table.setRowHeight(25);
        table.setGridColor(Color.LIGHT_GRAY);
        table.setShowGrid(true);

        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 0; i < table.getColumnCount(); i++)
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
    }

    // -------------------- MAIN --------------------
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new AdminDashboard().setVisible(true));
    }
}
