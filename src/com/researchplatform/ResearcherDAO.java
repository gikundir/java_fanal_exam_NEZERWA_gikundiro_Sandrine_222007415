package com.researchplatform;

import com.utils.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class ResearcherDAO {

    public void addResearcher(Researcher researcher) {
        String sql = "INSERT INTO researcher (username, password_hash, email, full_name, role) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection(); PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, researcher.getUsername());
            stmt.setString(2, researcher.getPasswordHash());
            stmt.setString(3, researcher.getEmail());
            stmt.setString(4, researcher.getFullName());
            stmt.setString(5, researcher.getRole());
            stmt.executeUpdate();
            System.out.println("Researcher added successfully.");
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public List<Researcher> getAllResearchers() {
        List<Researcher> researchers = new ArrayList<>();
        String sql = "SELECT * FROM researcher";
        try (Connection conn = DBConnection.getConnection(); Statement stmt = conn.createStatement()) {
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                Researcher r = new Researcher(
                        rs.getInt("researcher_id"),
                        rs.getString("username"),
                        rs.getString("password_hash"),
                        rs.getString("email"),
                        rs.getString("full_name"),
                        rs.getString("role")
                );
                researchers.add(r);
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return researchers;
    }
}
