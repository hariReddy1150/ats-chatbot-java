import java.io.File;
import java.io.IOException;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * ABSTRACTION + INHERITANCE: this abstract class defines the shared parsing
 * pipeline (parse()) but leaves HOW to read a file's raw text up to
 * subclasses via the abstract extractText() method. This is the "template
 * method" pattern -- a classic use of abstract classes in OOP.
 *
 * Subclasses (e.g. TextResumeParser) provide the concrete extractText()
 * implementation -- that's INHERITANCE + POLYMORPHISM: each subclass can
 * override extractText() differently (a PdfResumeParser or DocxResumeParser
 * could be added later without touching this class at all).
 */
public abstract class ResumeParser {

    private static final Pattern EMAIL_PATTERN =
        Pattern.compile("[a-zA-Z0-9._%+-]+@[a-zA-Z0-9.-]+\\.[a-zA-Z]{2,}");
    private static final Pattern PHONE_PATTERN =
        Pattern.compile("(\\+?\\d{1,3}[-.\\s]?)?\\(?\\d{3,5}\\)?[-.\\s]?\\d{3}[-.\\s]?\\d{3,4}");

    /** Subclasses decide HOW to pull raw text out of a given file type. */
    public abstract String extractText(File file) throws IOException;

    /** Shared pipeline: extract text, then pull structured fields out of it. */
    public Candidate parse(File file, Job job) throws IOException {
        String text = extractText(file);
        Candidate candidate = new Candidate(
            extractName(text), extractEmail(text), extractPhone(text), text, job
        );
        candidate.setResumeFileName(file.getName());
        return candidate;
    }

    protected String extractEmail(String text) {
        Matcher m = EMAIL_PATTERN.matcher(text);
        return m.find() ? m.group() : null;
    }

    protected String extractPhone(String text) {
        Matcher m = PHONE_PATTERN.matcher(text);
        return m.find() ? m.group().trim() : null;
    }

    protected String extractName(String text) {
        for (String line : text.split("\\r?\\n")) {
            line = line.trim();
            if (line.isEmpty()) continue;
            if (EMAIL_PATTERN.matcher(line).find() || PHONE_PATTERN.matcher(line).find()) continue;
            if (line.split("\\s+").length <= 5 && line.length() < 60) return line;
            break;
        }
        return "Unknown Candidate";
    }
}
