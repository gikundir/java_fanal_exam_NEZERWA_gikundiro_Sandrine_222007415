package modal;

import java.util.Date;
import java.util.ArrayList;
import java.util.List;

public class Publication {

    private int id;
    private String title;
    private String abstractText;
    private String journal;
    private Date publicationDate;
    private String doi;
    private List<Researcher> authors;
    private Project associatedProject;

    public Publication() {
        this.authors = new ArrayList<>();
    }

    public Publication(int id, String title, String abstractText, String journal,
                       Date publicationDate, String doi) {
        this();
        setId(id);
        setTitle(title);
        setAbstractText(abstractText);
        setJournal(journal);
        setPublicationDate(publicationDate);
        setDoi(doi);
    }

    // Getters and Setters with validation

    public int getId() {
        return id;
    }

    public void setId(int id) {
        if (id <= 0) throw new IllegalArgumentException("Publication ID must be positive.");
        this.id = id;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        if (title == null || title.isBlank())
            throw new IllegalArgumentException("Title cannot be null or empty.");
        this.title = title;
    }

    public String getAbstractText() {
        return abstractText;
    }

    public void setAbstractText(String abstractText) {
        if (abstractText == null || abstractText.isBlank())
            throw new IllegalArgumentException("Abstract text cannot be null or empty.");
        this.abstractText = abstractText;
    }

    public String getJournal() {
        return journal;
    }

    public void setJournal(String journal) {
        if (journal == null || journal.isBlank())
            throw new IllegalArgumentException("Journal name cannot be null or empty.");
        this.journal = journal;
    }

    public Date getPublicationDate() {
        return publicationDate;
    }

    public void setPublicationDate(Date publicationDate) {
        if (publicationDate == null)
            throw new IllegalArgumentException("Publication date cannot be null.");
        this.publicationDate = publicationDate;
    }

    public String getDoi() {
        return doi;
    }

    public void setDoi(String doi) {
        if (doi != null && doi.length() > 100)
            throw new IllegalArgumentException("DOI seems too long. Please check.");
        this.doi = doi;
    }

    public List<Researcher> getAuthors() {
        return authors;
    }

    public void setAuthors(List<Researcher> authors) {
        if (authors == null) this.authors = new ArrayList<>();
        else this.authors = authors;
    }

    public void addAuthor(Researcher researcher) {
        if (researcher == null)
            throw new IllegalArgumentException("Cannot add a null researcher.");
        this.authors.add(researcher);
    }

    public Project getAssociatedProject() {
        return associatedProject;
    }

    public void setAssociatedProject(Project associatedProject) {
        this.associatedProject = associatedProject;
    }

    @Override
    public String toString() {
        String projInfo = (associatedProject != null)
                ? associatedProject.getTitle()
                : "No associated project";
        return String.format("Publication{id=%d, title='%s', journal='%s', date=%s, doi=%s, project=%s}",
                id, title, journal, publicationDate, doi, projInfo);
    }
}
