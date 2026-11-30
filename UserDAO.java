package dao;

import database.DBConnection;
import model.User;
import utils.PasswordUtil;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object for User operations (Authentication, Registration, Student Records).
 */
public class UserDAO {

    /**
     * Authenticates a user with username and password.
     *
     * @param username The username.
     * @param plainPassword The plain text password.
     * @return User object if authentication succeeds, null otherwise.
     */
    public User authenticate(String username, String plainPassword) {
        if (username == null || plainPassword == null) return null;

        String sql = "SELECT user_id, username, password, role, student_id, student_name, hostel_block, room_number, created_at " +
                     "FROM users WHERE username = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, username.trim());
            rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password");
                if (PasswordUtil.checkPassword(plainPassword, storedHash)) {
                    User user = new User();
                    user.setUserId(rs.getInt("user_id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(null); // Don't hold password in memory
                    user.setRole(rs.getString("role"));
                    user.setStudentId(rs.getString("student_id"));
                    user.setStudentName(rs.getString("student_name"));
                    user.setHostelBlock(rs.getString("hostel_block"));
                    user.setRoomNumber(rs.getString("room_number"));
                    user.setCreatedAt(rs.getTimestamp("created_at"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Error authenticating user: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return null;
    }

    /**
     * Retrieves all registered students.
     *
     * @return List of User objects with STUDENT role.
     */
    public List<User> getAllStudents() {
        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, role, student_id, student_name, hostel_block, room_number, created_at " +
                     "FROM users WHERE role = 'STUDENT' ORDER BY student_id ASC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                user.setStudentId(rs.getString("student_id"));
                user.setStudentName(rs.getString("student_name"));
                user.setHostelBlock(rs.getString("hostel_block"));
                user.setRoomNumber(rs.getString("room_number"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error retrieving students: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Searches registered students by keyword (ID, Name, Block, Room, or Username).
     */
    public List<User> searchStudents(String keyword) {
        if (keyword == null || keyword.trim().isEmpty()) {
            return getAllStudents();
        }

        List<User> list = new ArrayList<>();
        String sql = "SELECT user_id, username, role, student_id, student_name, hostel_block, room_number, created_at " +
                     "FROM users WHERE role = 'STUDENT' AND (" +
                     "student_id LIKE ? OR student_name LIKE ? OR hostel_block LIKE ? OR room_number LIKE ? OR username LIKE ?) " +
                     "ORDER BY student_id ASC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            String pattern = "%" + keyword.trim() + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            stmt.setString(3, pattern);
            stmt.setString(4, pattern);
            stmt.setString(5, pattern);
            rs = stmt.executeQuery();

            while (rs.next()) {
                User user = new User();
                user.setUserId(rs.getInt("user_id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                user.setStudentId(rs.getString("student_id"));
                user.setStudentName(rs.getString("student_name"));
                user.setHostelBlock(rs.getString("hostel_block"));
                user.setRoomNumber(rs.getString("room_number"));
                user.setCreatedAt(rs.getTimestamp("created_at"));
                list.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Error searching students: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Registers a new student user.
     */
    public boolean registerStudent(User user, String plainPassword) {
        String sql = "INSERT INTO users (username, password, role, student_id, student_name, hostel_block, room_number) " +
                     "VALUES (?, ?, 'STUDENT', ?, ?, ?, ?)";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, user.getUsername().trim());
            stmt.setString(2, PasswordUtil.hashPassword(plainPassword));
            stmt.setString(3, user.getStudentId().trim());
            stmt.setString(4, user.getStudentName().trim());
            stmt.setString(5, user.getHostelBlock().trim());
            stmt.setString(6, user.getRoomNumber().trim());

            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.err.println("Error registering student: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(conn, stmt);
        }
    }
}
