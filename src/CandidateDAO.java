import java.sql.*;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * Data Access Object for the "candidates" table.
 */
public class CandidateDAO {

    public void saveCandidate(Candidate c) throws SQLException {
        String sql = "INSERT INTO candidates " +
            "(job_id, name, email, phone, resume_filename, resume_text, score, matched_skills, missing_skills) " +
            "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, c.getJob().getId());
            ps.setString(2, c.getName());
            ps.setString(3, c.getEmail());
            ps.setString(4, c.getPhone());
            ps.setString(5, c.getResumeFileName());
            ps.setString(6, c.getResumeText());
            ps.setDouble(7, c.getScore());
            ps.setString(8, String.join(", ", c.getMatchedSkills()));
            ps.setString(9, String.join(", ", c.getMissingSkills()));
            ps.executeUpdate();
        }
    }

    public List<Candidate> getCandidatesByJob(int jobId) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE job_id = ? ORDER BY score DESC";
        Connection conn = DatabaseConnection.getConnection();
        List<Candidate> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Candidate> getTopCandidates(int jobId, int n) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE job_id = ? ORDER BY score DESC LIMIT ?";
        Connection conn = DatabaseConnection.getConnection();
        List<Candidate> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            ps.setInt(2, n);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public List<Candidate> findByName(String nameFragment) throws SQLException {
        String sql = "SELECT * FROM candidates WHERE name LIKE ? ORDER BY score DESC LIMIT 5";
        Connection conn = DatabaseConnection.getConnection();
        List<Candidate> result = new ArrayList<>();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + nameFragment + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) result.add(mapRow(rs));
            }
        }
        return result;
    }

    public int countByJob(int jobId) throws SQLException {
        String sql = "SELECT COUNT(*) FROM candidates WHERE job_id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) return rs.getInt(1);
            }
        }
        return 0;
    }

    private Candidate mapRow(ResultSet rs) throws SQLException {
        Job job = new Job(rs.getInt("job_id"), "", "");
        Candidate c = new Candidate(
            rs.getString("name"), rs.getString("email"), rs.getString("phone"),
            rs.getString("resume_text"), job
        );
        c.setId(rs.getInt("id"));
        c.setResumeFileName(rs.getString("resume_filename"));
        c.setScore(rs.getDouble("score"));

        String matched = rs.getString("matched_skills");
        String missing = rs.getString("missing_skills");
        c.setMatchedSkills(matched == null || matched.isEmpty() ? new ArrayList<>() : Arrays.asList(matched.split(",\\s*")));
        c.setMissingSkills(missing == null || missing.isEmpty() ? new ArrayList<>() : Arrays.asList(missing.split(",\\s*")));

        return c;
    }
}
