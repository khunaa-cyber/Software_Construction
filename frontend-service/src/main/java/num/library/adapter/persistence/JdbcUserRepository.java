package num.library.adapter.persistence;

import java.sql.*;
import num.library.core.domain.User;
import num.library.core.port.UserRepository;

public class JdbcUserRepository implements UserRepository {

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT * FROM users WHERE username = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { throw new RuntimeException("Failed to find user by username: " + username, e); }
        return null;
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT * FROM users WHERE id = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { throw new RuntimeException("Failed to find user by id: " + id, e); }
        return null;
    }

    @Override
    public User findByStudentId(String studentId) {
        String sql = "SELECT * FROM users WHERE student_id = ?";
        try (Connection conn = DbConfig.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) return mapRow(rs);
        } catch (SQLException e) { throw new RuntimeException("Failed to find user by student_id: " + studentId, e); }
        return null;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        return new User(rs.getInt("id"), rs.getString("student_id"), rs.getString("username"),
            rs.getString("password"), rs.getString("full_name"), rs.getString("role"));
    }
}
