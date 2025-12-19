package modal;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a research funding record in the system.
 */
public class Funding {
    private int fundingID;
    private String source;
    private double amount;
    private String grantNumber;
    private LocalDate startDate;
    private LocalDate endDate;
    private String status;
    private LocalDateTime createdAt;

    // Default constructor
    public Funding() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Constructor with validation.
     * Throws IllegalArgumentException for invalid data.
     */
    public Funding(String source, double amount, String grantNumber,
                   LocalDate startDate, LocalDate endDate, String status) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Funding source cannot be empty.");
        }
        if (amount <= 0) {
            throw new IllegalArgumentException("Funding amount must be positive.");
        }
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        this.source = source.trim();
        this.amount = amount;
        this.grantNumber = grantNumber != null ? grantNumber.trim() : "";
        this.startDate = startDate;
        this.endDate = endDate;
        this.status = status != null ? status.trim() : "Pending";
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getFundingID() {
        return fundingID;
    }

    public void setFundingID(int fundingID) {
        this.fundingID = fundingID;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        if (source == null || source.trim().isEmpty()) {
            throw new IllegalArgumentException("Funding source cannot be empty.");
        }
        this.source = source.trim();
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        if (amount <= 0) {
            throw new IllegalArgumentException("Funding amount must be positive.");
        }
        this.amount = amount;
    }

    public String getGrantNumber() {
        return grantNumber;
    }

    public void setGrantNumber(String grantNumber) {
        this.grantNumber = grantNumber != null ? grantNumber.trim() : "";
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        if (endDate != null && startDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("Start date cannot be after end date.");
        }
        this.startDate = startDate;
    }

    public LocalDate getEndDate() {
        return endDate;
    }

    public void setEndDate(LocalDate endDate) {
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }
        this.endDate = endDate;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status != null ? status.trim() : "Pending";
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Display friendly representation
    @Override
    public String toString() {
        return "Funding #" + fundingID + ": " + source + " - $" + amount + " (" + status + ")";
    }
}
