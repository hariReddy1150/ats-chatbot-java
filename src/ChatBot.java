import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Rule-based chatbot: regex patterns mapped to handler methods (via a
 * functional interface + method references -- a lightweight form of
 * POLYMORPHISM: each QueryHandler.handle() implementation behaves
 * differently, but is called through the same interface).
 *
 * No AI or external API involved -- this is the same technique as the
 * Python version's chatbot.py: match text, run SQL, format a reply.
 */
public class ChatBot {

    private final JobDAO jobDAO = new JobDAO();
    private final CandidateDAO candidateDAO = new CandidateDAO();

    @FunctionalInterface
    private interface QueryHandler {
        String handle(Matcher matcher) throws Exception;
    }

    private final List<Pattern> patterns = new ArrayList<>();
    private final List<QueryHandler> handlers = new ArrayList<>();

    public ChatBot() {
        register("(?i)top\\s+(\\d+)\\s+candidates?(\\s+for\\s+(.+))?", this::handleTopN);
        register("(?i)candidates?\\s+(with\\s+score\\s+)?(above|over|below|under)\\s+(\\d+(\\.\\d+)?)", this::handleThreshold);
        register("(?i)how many candidates?(\\s+for\\s+(.+))?", this::handleCount);
        register("(?i)(list|show)\\s+(all\\s+)?jobs", this::handleListJobs);
        register("(?i)(details|skills|info|profile)\\s+of\\s+(.+)", this::handleLookup);
        register("(?i)who is\\s+(.+)", this::handleLookup);
        register("(?i)average score(\\s+for\\s+(.+))?", this::handleAverage);
    }

    private void register(String regex, QueryHandler handler) {
        patterns.add(Pattern.compile(regex));
        handlers.add(handler);
    }

    public String process(String query) {
        if (query == null || query.trim().isEmpty()) return helpText();
        String trimmed = query.trim();
        for (int i = 0; i < patterns.size(); i++) {
            Matcher m = patterns.get(i).matcher(trimmed);
            if (m.find()) {
                try {
                    return handlers.get(i).handle(m);
                } catch (Exception e) {
                    return "Something went wrong answering that: " + e.getMessage();
                }
            }
        }
        return "I didn't quite catch that.\n" + helpText();
    }

    private String handleTopN(Matcher m) throws Exception {
        int n = Integer.parseInt(m.group(1));
        String jobFragment = m.group(3);

        List<Candidate> candidates;
        if (jobFragment != null) {
            Job job = jobDAO.findByTitleFragment(jobFragment);
            if (job == null) return "I couldn't find a job matching '" + jobFragment.trim() + "'.";
            candidates = candidateDAO.getTopCandidates(job.getId(), n);
        } else {
            candidates = topAcrossAllJobs(n);
        }

        if (candidates.isEmpty()) return "No candidates found.";
        StringBuilder sb = new StringBuilder("Top " + candidates.size() + " candidate(s):\n");
        int rank = 1;
        for (Candidate c : candidates) sb.append(rank++).append(". ").append(c).append("\n");
        return sb.toString().trim();
    }

    private List<Candidate> topAcrossAllJobs(int n) throws Exception {
        List<Candidate> all = new ArrayList<>();
        for (Job job : jobDAO.getAllJobs()) {
            all.addAll(candidateDAO.getCandidatesByJob(job.getId()));
        }
        all.sort((a, b) -> Double.compare(b.getScore(), a.getScore()));
        return all.size() > n ? all.subList(0, n) : all;
    }

    private String handleThreshold(Matcher m) throws Exception {
        String direction = m.group(2).toLowerCase();
        double value = Double.parseDouble(m.group(3));
        boolean above = direction.equals("above") || direction.equals("over");

        List<Candidate> all = new ArrayList<>();
        for (Job job : jobDAO.getAllJobs()) all.addAll(candidateDAO.getCandidatesByJob(job.getId()));

        List<Candidate> filtered = new ArrayList<>();
        for (Candidate c : all) {
            if (above ? c.getScore() >= value : c.getScore() <= value) filtered.add(c);
        }
        if (filtered.isEmpty()) return "No candidates found with score " + direction + " " + value + ".";
        StringBuilder sb = new StringBuilder(filtered.size() + " candidate(s) with score " + direction + " " + value + ":\n");
        for (Candidate c : filtered) sb.append("- ").append(c).append("\n");
        return sb.toString().trim();
    }

    private String handleCount(Matcher m) throws Exception {
        String jobFragment = m.group(2);
        if (jobFragment == null) {
            int total = 0;
            for (Job job : jobDAO.getAllJobs()) total += candidateDAO.countByJob(job.getId());
            return total + " candidate(s) in total.";
        }
        Job job = jobDAO.findByTitleFragment(jobFragment);
        if (job == null) return "I couldn't find a job matching '" + jobFragment.trim() + "'.";
        return candidateDAO.countByJob(job.getId()) + " candidate(s) found for '" + jobFragment.trim() + "'.";
    }

    private String handleListJobs(Matcher m) throws Exception {
        List<Job> jobs = jobDAO.getAllJobs();
        if (jobs.isEmpty()) return "No jobs have been posted yet.";
        StringBuilder sb = new StringBuilder("Jobs on file:\n");
        for (Job job : jobs) {
            int count = candidateDAO.countByJob(job.getId());
            sb.append("- ").append(job.getTitle()).append(" (").append(count).append(" candidate(s))\n");
        }
        return sb.toString().trim();
    }

    private String handleLookup(Matcher m) throws Exception {
        String name = m.group(m.groupCount()).trim();
        List<Candidate> matches = candidateDAO.findByName(name);
        if (matches.isEmpty()) return "No candidate found matching '" + name + "'.";
        StringBuilder sb = new StringBuilder();
        for (Candidate c : matches) {
            sb.append(c.getName()).append(" — score ").append(c.getScore()).append("\n")
              .append("  Email: ").append(c.getEmail() == null ? "N/A" : c.getEmail()).append("\n")
              .append("  Matched skills: ").append(String.join(", ", c.getMatchedSkills())).append("\n")
              .append("  Missing skills: ").append(String.join(", ", c.getMissingSkills())).append("\n\n");
        }
        return sb.toString().trim();
    }

    private String handleAverage(Matcher m) throws Exception {
        String jobFragment = m.group(2);
        List<Candidate> candidates = new ArrayList<>();
        if (jobFragment != null) {
            Job job = jobDAO.findByTitleFragment(jobFragment);
            if (job == null) return "I couldn't find a job matching '" + jobFragment.trim() + "'.";
            candidates = candidateDAO.getCandidatesByJob(job.getId());
        } else {
            for (Job job : jobDAO.getAllJobs()) candidates.addAll(candidateDAO.getCandidatesByJob(job.getId()));
        }
        if (candidates.isEmpty()) return "No candidates to average.";
        double sum = 0;
        for (Candidate c : candidates) sum += c.getScore();
        return String.format("Average score: %.1f", sum / candidates.size());
    }

    private String helpText() {
        return "I can answer things like:\n" +
            "- \"top 5 candidates for Backend Developer\"\n" +
            "- \"candidates with score above 70\"\n" +
            "- \"how many candidates for Data Analyst\"\n" +
            "- \"list jobs\"\n" +
            "- \"details of John Smith\"\n" +
            "- \"average score for Backend Developer\"";
    }
}
