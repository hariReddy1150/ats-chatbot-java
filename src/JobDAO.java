import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object: keeps all SQL for the "jobs" table in one place, so
 * the rest of the app never writes raw SQL directly. This is another
 * flavor of ENCAPSULATION -- hiding how data is stored behind a clean API.
 */
public class JobDAO {

    public int createJob(Job job) throws SQLException {
        String sql = "INSERT INTO jobs (title, description) VALUES (?, ?)";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, job.getTitle());
            ps.setString(2, job.getDescription());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    job.setId(keys.getInt(1));
                    return job.getId();
                }
            }
        }
        return -1;
    }

    public Job getJobById(int id) throws SQLException {
        String sql = "SELECT * FROM jobs WHERE id = ?";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Job(rs.getInt("id"), rs.getString("title"), rs.getString("description"));
                }
            }
        }
        return null;
    }

    public Job findByTitleFragment(String fragment) throws SQLException {
        String sql = "SELECT * FROM jobs WHERE title LIKE ? ORDER BY id DESC LIMIT 1";
        Connection conn = DatabaseConnection.getConnection();
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, "%" + fragment.trim() + "%");
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return new Job(rs.getInt("id"), rs.getString("title"), rs.getString("description"));
                }
            }
        }
        return null;
    }

    public List<Job> getAllJobs() throws SQLException {
        List<Job> jobs = new ArrayList<>();
        String sql = "SELECT * FROM jobs ORDER BY id DESC";
        Connection conn = DatabaseConnection.getConnection();
        try (Statement st = conn.createStatement(); ResultSet rs = st.executeQuery(sql)) {
            while (rs.next()) {
                jobs.add(new Job(rs.getInt("id"), rs.getString("title"), rs.getString("description")));
            }
        }
        return jobs;
    }
}
