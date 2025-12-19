package modal;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class Project {
    private int id;
    private String title;
    private String description;
    private Date startDate;
    private Date endDate;
    private String status; // PLANNED, IN_PROGRESS, COMPLETED, CANCELLED
    private double budget;
    private Researcher leadResearcher;
    private List<Researcher> teamMembers;
    private List<Publication> publications;
    private Funding funding;

    public Project() {
        this.teamMembers = new ArrayList<>();
        this.publications = new ArrayList<>();
    }

    public Project(int id, String title, String description, Date startDate,
                   Date endDate, String status, double budget, Researcher leadResearcher) {
        this();
        setId(id);
        setTitle(title);
        setDescription(description);
        setStartDate(startDate);
        setEndDate(endDate);
        setStatus(status);
        setBudget(budget);
        setLeadResearcher(leadResearcher);
    }

    // Getters and Setters with validations
    public int getId() { return id; }
    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("Project ID must be positive.");
        this.id = id;
    }

    public String getTitle() { return title; }
    public void setTitle(String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Project title cannot be null or empty.");
        this.title = title;
    }

    public String getDescription() { return description; }
    public void setDescription(String description) {
        if (description == null) description = "";
        this.description = description;
    }

    public Date getStartDate() { return startDate; }
    public void setStartDate(Date startDate) {
        if (startDate == null)
            throw new IllegalArgumentException("Start date cannot be null.");
        this.startDate = startDate;
    }

    public Date getEndDate() { return endDate; }
    public void setEndDate(Date endDate) { this.endDate = endDate; }

    public String getStatus() { return status; }
    public void setStatus(String status) {
        if (status == null || status.isBlank())
            throw new IllegalArgumentException("Status cannot be null or empty.");
        this.status = status;
    }

    public double getBudget() { return budget; }
    public void setBudget(double budget) {
        if (budget < 0)
            throw new IllegalArgumentException("Budget cannot be negative.");
        this.budget = budget;
    }

    public Researcher getLeadResearcher() { return leadResearcher; }
    public void setLeadResearcher(Researcher leadResearcher) {
        this.leadResearcher = leadResearcher;
    }

    public List<Researcher> getTeamMembers() { return teamMembers; }
    public void setTeamMembers(List<Researcher> teamMembers) {
        if (teamMembers == null) this.teamMembers = new ArrayList<>();
        else this.teamMembers = teamMembers;
    }

    public List<Publication> getPublications() { return publications; }
    public void setPublications(List<Publication> publications) {
        if (publications == null) this.publications = new ArrayList<>();
        else this.publications = publications;
    }

    public Funding getFunding() { return funding; }
    public void setFunding(Funding funding) { this.funding = funding; }

    // Helper methods
    public void addTeamMember(Researcher researcher) {
        if (researcher == null) throw new IllegalArgumentException("Cannot add a null researcher.");
        this.teamMembers.add(researcher);
    }

    public void addPublication(Publication publication) {
        if (publication == null) throw new IllegalArgumentException("Cannot add a null publication.");
        this.publications.add(publication);
    }

    @Override
    public String toString() {
        return String.format(
                "Project{id=%d, title='%s', status='%s', budget=%.2f, lead=%s, teamMembers=%d, publications=%d}",
                id,
                title,
                status,
                budget,
                (leadResearcher != null ? leadResearcher.getFullName() : "None"),
                teamMembers.size(),
                publications.size()
        );
    }
}
