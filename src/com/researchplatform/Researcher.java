package com.researchplatform;

public class Researcher {
    private int researcherId;
    private String username;
    private String passwordHash;
    private String email;
    private String fullName;
    private String role;

    // Constructors
    public Researcher() {}

    public Researcher(int researcherId, String username, String passwordHash, String email, String fullName, String role) {
        this.researcherId = researcherId;
        this.username = username;
        this.passwordHash = passwordHash;
        this.email = email;
        this.fullName = fullName;
        this.role = role;
    }

    // Getters and Setters
    public int getResearcherId() { return researcherId; }
    public void setResearcherId(int researcherId) { this.researcherId = researcherId; }

    public String getUsername() { return username; }
    public void setUsername(String username) { this.username = username; }

    public String getPasswordHash() { return passwordHash; }
    public void setPasswordHash(String passwordHash) { this.passwordHash = passwordHash; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getFullName() { return fullName; }
    public void setFullName(String fullName) { this.fullName = fullName; }

    public String getRole() { return role; }
    public void setRole(String role) { this.role = role; }
}
