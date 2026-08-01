import java.io.File;
import java.io.IOException;
import java.nio.file.Files;

/**
 * Concrete subclass of ResumeParser: extends ResumeParser (INHERITANCE) and
 * overrides extractText() (POLYMORPHISM) to read plain-text resume files.
 * Kept simple on purpose -- PDF/DOCX support would just mean adding more
 * subclasses (e.g. PdfResumeParser using Apache PDFBox) without changing
 * anything else in the codebase.
 */
public class TextResumeParser extends ResumeParser {
    @Override
    public String extractText(File file) throws IOException {
        return new String(Files.readAllBytes(file.toPath()));
    }
}
