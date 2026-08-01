import java.io.File;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

/**
 * Entry point. Everything is wired together here using the abstract/
 * interface TYPES (Scorer, ResumeParser) rather than concrete classes --
 * so swapping SkillOverlapScorer for a different Scorer, or
 * TextResumeParser for a PdfResumeParser, only means changing these two
 * lines, nothing else in the app.
 */
public class Main {

    private static final Scanner scanner = new Scanner(System.in);
    private static final JobDAO jobDAO = new JobDAO();
    private static final CandidateDAO candidateDAO = new CandidateDAO();
    private static final Scorer scorer = new SkillOverlapScorer();
    private static final ResumeParser parser = new TextResumeParser();
    private static final ChatBot chatBot = new ChatBot();

    public static void main(String[] args) {
        System.out.println("=== ATS Chatbot (Java console edition) ===");
        boolean running = true;
        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();
            try {
                switch (choice) {
                    case "1": createJob(); break;
                    case "2": uploadResumes(); break;
                    case "3": viewCandidates(); break;
                    case "4": chatLoop(); break;
                    case "5": running = false; break;
                    default: System.out.println("Please choose a number from 1-5.");
                }
            } catch (Exception e) {
                System.out.println("Error: " + e.getMessage());
            }
        }
        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n1. Create job\n2. Upload resumes\n3. View candidates\n4. Chatbot\n5. Exit");
        System.out.print("Choose: ");
    }

    private static void createJob() throws SQLException {
        System.out.print("Job title: ");
        String title = scanner.nextLine().trim();
        System.out.println("Job description (finish with a single '.' on its own line):");
        StringBuilder desc = new StringBuilder();
        String line;
        while (!(line = scanner.nextLine()).equals(".")) {
            desc.append(line).append("\n");
        }
        Job job = new Job(title, desc.toString().trim());
        jobDAO.createJob(job);
        System.out.println("Created job #" + job.getId() + ": " + job.getTitle());
    }

    private static void uploadResumes() throws Exception {
        List<Job> jobs = jobDAO.getAllJobs();
        if (jobs.isEmpty()) { System.out.println("No jobs yet - create one first."); return; }
        jobs.forEach(System.out::println);
        System.out.print("Job ID to upload resumes for: ");
        int jobId = Integer.parseInt(scanner.nextLine().trim());
        Job job = jobDAO.getJobById(jobId);
        if (job == null) { System.out.println("Job not found."); return; }

        System.out.print("Path to a resume .txt file (or a folder of .txt files): ");
        String path = scanner.nextLine().trim();
        File target = new File(path);
        File[] files = target.isDirectory()
            ? target.listFiles((dir, name) -> name.toLowerCase().endsWith(".txt"))
            : new File[]{target};

        if (files == null || files.length == 0) { System.out.println("No .txt files found."); return; }

        for (File file : files) {
            Candidate candidate = parser.parse(file, job);
            ScoreResult result = scorer.score(candidate.getResumeText(), job.getDescription());
            candidate.setScore(result.getScore());
            candidate.setMatchedSkills(result.getMatchedSkills());
            candidate.setMissingSkills(result.getMissingSkills());
            candidateDAO.saveCandidate(candidate);
            System.out.printf("Scored %s: %.2f%n", candidate.getName(), candidate.getScore());
        }
    }

    private static void viewCandidates() throws SQLException {
        List<Job> jobs = jobDAO.getAllJobs();
        if (jobs.isEmpty()) { System.out.println("No jobs yet."); return; }
        jobs.forEach(System.out::println);
        System.out.print("Job ID to view candidates for: ");
        int jobId = Integer.parseInt(scanner.nextLine().trim());
        List<Candidate> candidates = candidateDAO.getCandidatesByJob(jobId);
        if (candidates.isEmpty()) { System.out.println("No candidates yet for this job."); return; }
        int rank = 1;
        for (Candidate c : candidates) {
            System.out.println(rank++ + ". " + c);
        }
    }

    private static void chatLoop() {
        System.out.println("Chatbot ready. Type 'back' to return to the menu.");
        while (true) {
            System.out.print("> ");
            String query = scanner.nextLine();
            if (query.equalsIgnoreCase("back")) break;
            System.out.println(chatBot.process(query));
        }
    }
}
