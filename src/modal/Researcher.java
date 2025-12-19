package modal;

import java.time.LocalDateTime;

public class Researcher {

    private int researcherID;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String role;
    private LocalDateTime createdAt;
    private LocalDateTime lastLogin;

    public Researcher() {}

    public Researcher(int researcherID, String username, String email, String fullName, String role) {
        if (researcherID <= 0) throw new IllegalArgumentException("Researcher ID must be positive.");
        if (username == null || username.isBlank()) throw new IllegalArgumentException("Username cannot be empty.");
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be empty.");
        if (fullName == null || fullName.isBlank()) throw new IllegalArgumentException("Full name cannot be empty.");
        if (role == null || role.isBlank()) throw new IllegalArgumentException("Role cannot be empty.");

        this.researcherID = researcherID;
        this.username = username;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters with basic validation
    public int getResearcherID() { return researcherID; }

    public void setResearcherID(int researcherID) {
        if (researcherID <= 0) throw new IllegalArgumentException("Researcher ID must be positive.");
        this.researcherID = researcherID;
    }

    public String getUsername() { return username; }

    public void setUsername(String username) {
        if (username == null || username.isBlank())
            throw new IllegalArgumentException("Username cannot be empty.");
        this.username = username;
    }

    public String getPasswordHash() { return passwordHash; }

    public void setPasswordHash(String passwordHash) {
        if (passwordHash == null || passwordHash.isBlank())
            throw new IllegalArgumentException("Password hash cannot be empty.");
        this.passwordHash = passwordHash;
    }

    public String getEmail() { return email; }

    public void setEmail(String email) {
        if (email == null || email.isBlank()) throw new IllegalArgumentException("Email cannot be empty.");
        this.email = email;
    }

    public String getFullName() { return fullName; }

    public void setFullName(String fullName) {
        if (fullName == null || fullName.isBlank())
            throw new IllegalArgumentException("Full name cannot be empty.");
        this.fullName = fullName;
    }

    public String getRole() { return role; }

    public void setRole(String role) {
        if (role == null || role.isBlank()) throw new IllegalArgumentException("Role cannot be empty.");
        this.role = role;
    }

    public LocalDateTime getCreatedAt() { return createdAt; }

    public void setCreatedAt(LocalDateTime createdAt) {
        if (createdAt == null) throw new IllegalArgumentException("CreatedAt cannot be null.");
        this.createdAt = createdAt;
    }

    public LocalDateTime getLastLogin() { return lastLogin; }

    public void setLastLogin(LocalDateTime lastLogin) { this.lastLogin = lastLogin; }

    @Override
    public String toString() {
        return String.format(
                "Researcher{id=%d, username='%s', email='%s', fullName='%s', role='%s', createdAt=%s, lastLogin=%s}",
                researcherID, username, email, fullName, role,
                createdAt != null ? createdAt.toString() : "N/A",
                lastLogin != null ? lastLogin.toString() : "N/A"
        );
    }
}
