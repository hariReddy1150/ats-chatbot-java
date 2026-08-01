import java.util.List;

/**
 * Immutable result of a scoring operation: no setters, fields are final.
 * Passed back from any Scorer implementation.
 */
public class ScoreResult {
    private final double score;
    private final List<String> matchedSkills;
    private final List<String> missingSkills;

    public ScoreResult(double score, List<String> matchedSkills, List<String> missingSkills) {
        this.score = score;
        this.matchedSkills = matchedSkills;
        this.missingSkills = missingSkills;
    }

    public double getScore() { return score; }
    public List<String> getMatchedSkills() { return matchedSkills; }
    public List<String> getMissingSkills() { return missingSkills; }
}
