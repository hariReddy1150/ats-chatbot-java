/**
 * Represents a job posting. A plain data-holding class with private fields
 * and public getters/setters -- this is ENCAPSULATION: the internal state
 * (id, title, description) can only be changed through controlled methods.
 */
public class Job {
    private int id;
    private String title;
    private String description;

    public Job(String title, String description) {
        this.title = title;
        this.description = description;
    }

    public Job(int id, String title, String description) {
        this.id = id;
        this.title = title;
        this.description = description;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    @Override
    public String toString() {
        return "[" + id + "] " + title;
    }
}
