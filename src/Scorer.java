/**
 * ABSTRACTION: this interface defines WHAT a scorer does (compare a resume
 * to a job description and return a result), without saying HOW. Any class
 * that implements this can be swapped in -- that's POLYMORPHISM in action
 * wherever code is written against the Scorer type instead of a concrete class.
 */
public interface Scorer {
    ScoreResult score(String resumeText, String jobDescription);
}
