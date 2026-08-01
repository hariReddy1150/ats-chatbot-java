import java.util.List;

/**
 * Represents a candidate who applied to a Job. Again ENCAPSULATION: all
 * fields are private, accessed only through getters/setters.
 */
public class Candidate {
    private int id;
    private String name;
    private String email;
    private String phone;
    private String resumeFileName;
    private final String resumeText;
    private double score;
    private List<String> matchedSkills;
    private List<String> missingSkills;
    private Job job;

    public Candidate(String name, String email, String phone, String resumeText, Job job) {
        this.name = name;
        this.email = email;
        this.phone = phone;
        this.resumeText = resumeText;
        this.job = job;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public String getPhone() { return phone; }
    public void setPhone(String phone) { this.phone = phone; }

    public String getResumeFileName() { return resumeFileName; }
    public void setResumeFileName(String resumeFileName) { this.resumeFileName = resumeFileName; }

    public String getResumeText() { return resumeText; }

    public double getScore() { return score; }
    public void setScore(double score) { this.score = score; }

    public List<String> getMatchedSkills() { return matchedSkills; }
    public void setMatchedSkills(List<String> matchedSkills) { this.matchedSkills = matchedSkills; }

    public List<String> getMissingSkills() { return missingSkills; }
    public void setMissingSkills(List<String> missingSkills) { this.missingSkills = missingSkills; }

    public Job getJob() { return job; }
    public void setJob(Job job) { this.job = job; }

    @Override
    public String toString() {
        return String.format("%-20s | score: %6.2f | %s", name, score, email == null ? "N/A" : email);
    }
}
