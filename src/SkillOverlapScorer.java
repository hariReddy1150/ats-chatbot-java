import java.util.*;
import java.util.regex.Pattern;

/**
 * A concrete implementation of Scorer (POLYMORPHISM: this class IS-A Scorer
 * and can be used anywhere a Scorer is expected). Uses two dependency-free
 * signals, combined the same way the Python version's TF-IDF + skill overlap
 * scorer was: 60% text-overlap similarity + 40% skill-keyword overlap.
 */
public class SkillOverlapScorer implements Scorer {

    private static final String[] SKILL_KEYWORDS = {
        "python", "java", "c++", "c#", "javascript", "typescript", "sql", "mysql",
        "postgresql", "mongodb", "flask", "django", "spring boot", "react", "angular",
        "vue", "node.js", "html", "css", "machine learning", "deep learning",
        "tensorflow", "pytorch", "pandas", "numpy", "data analysis", "power bi",
        "tableau", "excel", "aws", "azure", "gcp", "docker", "kubernetes", "git",
        "rest api", "agile", "scrum", "communication", "problem solving",
        "leadership", "hibernate", "microservices", "linux", "ci/cd"
    };

    private static final Set<String> STOP_WORDS = new HashSet<>(Arrays.asList(
        "the", "and", "for", "are", "with", "you", "will", "your", "have", "has",
        "our", "that", "this", "from", "who", "candidate", "experience", "work",
        "team", "join", "role", "using", "years", "strong", "good", "including"
    ));

    @Override
    public ScoreResult score(String resumeText, String jobDescription) {
        double wordOverlap = wordOverlapScore(resumeText, jobDescription);

        Set<String> jdSkills = extractSkills(jobDescription);
        Set<String> resumeSkills = extractSkills(resumeText);

        List<String> matched = new ArrayList<>();
        List<String> missing = new ArrayList<>();
        for (String skill : jdSkills) {
            if (resumeSkills.contains(skill)) {
                matched.add(skill);
            } else {
                missing.add(skill);
            }
        }
        Collections.sort(matched);
        Collections.sort(missing);

        double skillRatio = jdSkills.isEmpty() ? 0.0 : (double) matched.size() / jdSkills.size();

        double finalScore = (0.6 * wordOverlap + 0.4 * skillRatio) * 100.0;
        finalScore = Math.max(0.0, Math.min(100.0, finalScore));

        return new ScoreResult(round2(finalScore), matched, missing);
    }

    private Set<String> extractSkills(String text) {
        String normalized = text.toLowerCase();
        Set<String> found = new HashSet<>();
        for (String skill : SKILL_KEYWORDS) {
            String pattern = "\\b" + Pattern.quote(skill.toLowerCase()) + "\\b";
            if (Pattern.compile(pattern).matcher(normalized).find()) {
                found.add(skill);
            }
        }
        return found;
    }

    /** Jaccard similarity over significant words -- a simple, dependency-free
     *  stand-in for TF-IDF cosine similarity. */
    private double wordOverlapScore(String resumeText, String jdText) {
        Set<String> resumeWords = significantWords(resumeText);
        Set<String> jdWords = significantWords(jdText);
        if (jdWords.isEmpty() || resumeWords.isEmpty()) return 0.0;

        Set<String> intersection = new HashSet<>(resumeWords);
        intersection.retainAll(jdWords);

        Set<String> union = new HashSet<>(resumeWords);
        union.addAll(jdWords);

        return (double) intersection.size() / union.size();
    }

    private Set<String> significantWords(String text) {
        Set<String> words = new HashSet<>();
        for (String w : text.toLowerCase().split("[^a-zA-Z+#.]+")) {
            if (w.length() > 2 && !STOP_WORDS.contains(w)) {
                words.add(w);
            }
        }
        return words;
    }

    private double round2(double value) {
        return Math.round(value * 100.0) / 100.0;
    }
}
