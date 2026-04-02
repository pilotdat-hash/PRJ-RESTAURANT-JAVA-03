package dao;

import model.User;
import java.sql.*;

public class UserDao extends BaseDao {

    public User login(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password_hash = ? AND status = 'ACTIVE'";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                User user = new User();
                user.setId(rs.getInt("id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                return user;
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }

    // Đăng ký mặc định là CUSTOMER. Manager/Chef chỉ được cấp sẵn trong DB.
    public boolean register(String username, String password) {
        String sql = "INSERT INTO users (username, password_hash, role) VALUES (?, ?, 'CUSTOMER')";
        try (Connection conn = getConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            ps.setString(2, password);
            return ps.executeUpdate() > 0;
        } catch (SQLException e) { return false; }
    }
}