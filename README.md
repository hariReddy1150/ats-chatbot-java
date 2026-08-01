# ATS Chatbot — Java (OOP) Console Edition

A from-scratch rebuild of the same ATS chatbot idea, using core Java OOP
concepts and a flat, simple file structure. No web server, no HTML — this
is a **console application** that talks to the same kind of MySQL database.

## File structure (flat, default package — no build tool required)

```
ats_java/
├── src/
│   ├── Job.java                 # entity (encapsulation)
│   ├── Candidate.java           # entity (encapsulation)
│   ├── ScoreResult.java         # immutable value object
│   ├── Scorer.java              # interface (abstraction)
│   ├── SkillOverlapScorer.java  # implements Scorer
│   ├── ResumeParser.java        # abstract class (template method)
│   ├── TextResumeParser.java    # extends ResumeParser
│   ├── DatabaseConnection.java  # JDBC connection holder
│   ├── JobDAO.java              # SQL for the jobs table
│   ├── CandidateDAO.java        # SQL for the candidates table
│   ├── ChatBot.java             # regex -> SQL query handler
│   └── Main.java                # console menu, entry point
├── lib/                          # put the MySQL JDBC driver jar here
├── database/schema.sql           # MySQL schema
└── resumes/                      # sample .txt resumes to test with
```

Every class is in the **default package** (no `package` declaration, no
nested folders) — this is what "basic file structure" means here: you
compile everything with a single `javac` command and run with `java Main`.

## Which OOP concept is where

| Concept | Where | Why |
|---|---|---|
| **Encapsulation** | `Job.java`, `Candidate.java` | Private fields, only reachable through getters/setters |
| **Abstraction** | `Scorer.java` (interface), `ResumeParser.java` (abstract class) | Defines *what* happens without saying *how* |
| **Inheritance** | `TextResumeParser extends ResumeParser` | Reuses the shared `parse()` pipeline, only supplies file-reading logic |
| **Polymorphism** | `extractText()` overridden in `TextResumeParser`; `Scorer scorer = new SkillOverlapScorer()` | Code is written against the parent type/interface, but the child's behavior runs |

If you ever want to add PDF or DOCX support, you'd write a
`PdfResumeParser extends ResumeParser` that overrides `extractText()` —
nothing else in the app needs to change, because `Main.java` only knows
about the `ResumeParser` type, not the concrete class.

## Setup

### 1. Download the MySQL JDBC driver
```bash
curl -o lib/mysql-connector-j-9.7.0.jar https://repo1.maven.org/maven2/com/mysql/mysql-connector-j/9.7.0/mysql-connector-j-9.7.0.jar
```
(see `lib/README.txt` if that link ever goes stale)

### 2. Create the database
```bash
mysql -u root -p < database/schema.sql
```
If you already have `ats_db` from the Python/Flask version, this is safe
to run again — `CREATE TABLE IF NOT EXISTS` won't touch existing tables.

### 3. Set your MySQL password
Open `src/DatabaseConnection.java` and change:
```java
private static final String PASSWORD = "your_password";
```
to your real MySQL root password.

### 4. Compile
```bash
javac -d bin -cp lib/mysql-connector-j-9.7.0.jar src/*.java
```

### 5. Run
macOS/Linux:
```bash
java -cp "bin:lib/mysql-connector-j-9.7.0.jar" Main
```
Windows:
```bash
java -cp "bin;lib\mysql-connector-j-9.7.0.jar" Main
```

## Using it

You'll see a menu:
```
1. Create job
2. Upload resumes
3. View candidates
4. Chatbot
5. Exit
```

1. **Create job** — type a title, then paste/type the job description,
   finishing with a single `.` on its own line.
2. **Upload resumes** — pick a job by ID, then give a path to a single
   `.txt` file OR a folder (it'll score every `.txt` file inside). Try
   pointing it at the `resumes/` folder included here.
3. **View candidates** — pick a job by ID to see everyone ranked by score.
4. **Chatbot** — same query patterns as the Python version: `top 5
   candidates for Backend Developer`, `candidates with score above 70`,
   `list jobs`, `details of John Doe`, `average score for Data Analyst`.
   Type `back` to return to the menu.

## Notes
- Only `.txt` resumes are supported out of the box (no external PDF/DOCX
  library needed) — this matches "simple and basic." See the OOP table
  above for how to extend it.
- Scoring is a dependency-free Jaccard word-overlap + skill-keyword match
  (no scikit-learn equivalent needed in Java) — same 60/40 weighting idea
  as the Python version.
- The chatbot is rule-based (regex → SQL), not AI — same as the Python
  version, just written with Java's `Pattern`/`Matcher` and lambdas
  instead of Python's `re` module.
