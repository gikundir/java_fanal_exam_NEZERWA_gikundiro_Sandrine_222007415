package modal;

import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Represents a research experiment in the system.
 */
public class Experiment {
    private int experimentID;
    private String title;
    private String description;
    private String methodology;
    private String status;
    private LocalDate startDate;
    private LocalDate endDate;
    private LocalDateTime createdAt;

    // Default constructor
    public Experiment() {
        this.createdAt = LocalDateTime.now();
    }

    /**
     * Full constructor with validation.
     * Throws IllegalArgumentException if any required field is empty or invalid.
     */
    public Experiment(String title, String description, String methodology,
                      String status, LocalDate startDate, LocalDate endDate) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Experiment title cannot be empty.");
        }
        if (startDate != null && endDate != null && endDate.isBefore(startDate)) {
            throw new IllegalArgumentException("End date cannot be before start date.");
        }

        this.title = title.trim();
        this.description = description != null ? description.trim() : "";
        this.methodology = methodology != null ? methodology.trim() : "";
        this.status = status != null ? status.trim() : "Pending";
        this.startDate = startDate;
        this.endDate = endDate;
        this.createdAt = LocalDateTime.now();
    }

    // Getters and Setters
    public int getExperimentID() {
        return experimentID;
    }

    public void setExperimentID(int experimentID) {
        this.experimentID = experimentID;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.trim().isEmpty()) {
            throw new IllegalArgumentException("Experiment title cannot be empty.");
        }
        this.title = title.trim();
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description != null ? description.trim() : "";
    }

    public String getMethodology() {
        return methodology;
    }

    public void setMethodology(String methodology) {
        this.methodology = methodology != null ? methodology.trim() : "";
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status != null ? status.trim() : "Pending";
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

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    // Helpful for logging or displaying experiments in UI components
    @Override
    public String toString() {
        return "Experiment #" + experimentID + ": " + title + " (" + status + ")";
    }
}
