package dao;

import database.DBConnection;
import model.Complaint;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Data Access Object for Complaint operations (CRUD, Search, Status Updates, Statistics).
 */
public class ComplaintDAO {

    /**
     * Creates a new complaint and returns the auto-generated complaint ID.
     *
     * @param complaint The complaint to save.
     * @return The auto-generated complaint_id, or -1 if insertion failed.
     */
    public int createComplaint(Complaint complaint) {
        String sql = "INSERT INTO complaints (student_id, student_name, hostel_block, room_number, category, description, status) " +
                     "VALUES (?, ?, ?, ?, ?, ?, 'OPEN')";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS);
            stmt.setString(1, complaint.getStudentId());
            stmt.setString(2, complaint.getStudentName());
            stmt.setString(3, complaint.getHostelBlock());
            stmt.setString(4, complaint.getRoomNumber());
            stmt.setString(5, complaint.getCategory());
            stmt.setString(6, complaint.getDescription());

            int affected = stmt.executeUpdate();
            if (affected > 0) {
                rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    return rs.getInt(1);
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating complaint: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return -1;
    }

    /**
     * Retrieves a single complaint by its ID.
     */
    public Complaint getComplaintById(int complaintId) {
        String sql = "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                     "category, description, status, resolution_note, updated_at " +
                     "FROM complaints WHERE complaint_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, complaintId);
            rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToComplaint(rs);
            }
        } catch (SQLException e) {
            System.err.println("Error fetching complaint by ID: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return null;
    }

    /**
     * Retrieves all complaints submitted by a specific student.
     */
    public List<Complaint> getComplaintsByStudentId(String studentId) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                     "category, description, status, resolution_note, updated_at " +
                     "FROM complaints WHERE student_id = ? ORDER BY complaint_date DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching student complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Searches and filters complaints for a specific student.
     */
    public List<Complaint> searchStudentComplaints(String studentId, String keyword, String statusFilter) {
        List<Complaint> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                "category, description, status, resolution_note, updated_at " +
                "FROM complaints WHERE student_id = ? "
        );

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasStatus = statusFilter != null && !statusFilter.trim().isEmpty() && !statusFilter.equalsIgnoreCase("ALL");

        if (hasKeyword) {
            sql.append("AND (CAST(complaint_id AS CHAR) LIKE ? OR category LIKE ? OR description LIKE ?) ");
        }
        if (hasStatus) {
            sql.append("AND status = ? ");
        }
        sql.append("ORDER BY complaint_date DESC");

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            int idx = 1;
            stmt.setString(idx++, studentId);

            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
            }
            if (hasStatus) {
                stmt.setString(idx++, statusFilter.trim());
            }

            rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching student complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Retrieves all complaints across the entire hostel system.
     */
    public List<Complaint> getAllComplaints() {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                     "category, description, status, resolution_note, updated_at " +
                     "FROM complaints ORDER BY complaint_date DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error fetching all complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Searches and filters all complaints with keyword, category, and status filters.
     */
    public List<Complaint> searchAllComplaints(String keyword, String categoryFilter, String statusFilter) {
        List<Complaint> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(
                "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                "category, description, status, resolution_note, updated_at " +
                "FROM complaints WHERE 1=1 "
        );

        boolean hasKeyword = keyword != null && !keyword.trim().isEmpty();
        boolean hasCategory = categoryFilter != null && !categoryFilter.trim().isEmpty() && !categoryFilter.equalsIgnoreCase("ALL");
        boolean hasStatus = statusFilter != null && !statusFilter.trim().isEmpty() && !statusFilter.equalsIgnoreCase("ALL");

        if (hasKeyword) {
            sql.append("AND (CAST(complaint_id AS CHAR) LIKE ? OR student_id LIKE ? OR student_name LIKE ? OR hostel_block LIKE ? OR room_number LIKE ? OR description LIKE ?) ");
        }
        if (hasCategory) {
            sql.append("AND category = ? ");
        }
        if (hasStatus) {
            sql.append("AND status = ? ");
        }
        sql.append("ORDER BY complaint_date DESC");

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql.toString());
            int idx = 1;

            if (hasKeyword) {
                String pattern = "%" + keyword.trim() + "%";
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
                stmt.setString(idx++, pattern);
            }
            if (hasCategory) {
                stmt.setString(idx++, categoryFilter.trim());
            }
            if (hasStatus) {
                stmt.setString(idx++, statusFilter.trim());
            }

            rs = stmt.executeQuery();
            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error searching all complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Updates complaint status and resolution note. Only warden/admin can perform this.
     */
    public boolean updateComplaintStatus(int complaintId, String newStatus, String resolutionNote) {
        String sql = "UPDATE complaints SET status = ?, resolution_note = ? WHERE complaint_id = ?";

        Connection conn = null;
        PreparedStatement stmt = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, newStatus.trim().toUpperCase());
            stmt.setString(2, resolutionNote != null ? resolutionNote.trim() : null);
            stmt.setInt(3, complaintId);

            int affected = stmt.executeUpdate();
            return affected > 0;
        } catch (SQLException e) {
            System.err.println("Error updating complaint status: " + e.getMessage());
            return false;
        } finally {
            DBConnection.close(conn, stmt);
        }
    }

    /**
     * Retrieves statistics for a specific student.
     * Returns counts for Total, Open, In Progress, Resolved, and Rejected.
     */
    public Map<String, Integer> getStudentStatistics(String studentId) {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("open", 0);
        stats.put("inProgress", 0);
        stats.put("resolved", 0);
        stats.put("rejected", 0);

        String sql = "SELECT status, COUNT(*) as cnt FROM complaints WHERE student_id = ? GROUP BY status";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            rs = stmt.executeQuery();

            int total = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("cnt");
                total += count;

                if ("OPEN".equalsIgnoreCase(status)) stats.put("open", count);
                else if ("IN_PROGRESS".equalsIgnoreCase(status)) stats.put("inProgress", count);
                else if ("RESOLVED".equalsIgnoreCase(status)) stats.put("resolved", count);
                else if ("REJECTED".equalsIgnoreCase(status)) stats.put("rejected", count);
            }
            stats.put("total", total);
        } catch (SQLException e) {
            System.err.println("Error getting student statistics: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return stats;
    }

    /**
     * Retrieves overall system statistics for Warden / Admin dashboard.
     */
    public Map<String, Integer> getAdminStatistics() {
        Map<String, Integer> stats = new HashMap<>();
        stats.put("total", 0);
        stats.put("open", 0);
        stats.put("inProgress", 0);
        stats.put("resolved", 0);
        stats.put("rejected", 0);

        String sql = "SELECT status, COUNT(*) as cnt FROM complaints GROUP BY status";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            int total = 0;
            while (rs.next()) {
                String status = rs.getString("status");
                int count = rs.getInt("cnt");
                total += count;

                if ("OPEN".equalsIgnoreCase(status)) stats.put("open", count);
                else if ("IN_PROGRESS".equalsIgnoreCase(status)) stats.put("inProgress", count);
                else if ("RESOLVED".equalsIgnoreCase(status)) stats.put("resolved", count);
                else if ("REJECTED".equalsIgnoreCase(status)) stats.put("rejected", count);
            }
            stats.put("total", total);
        } catch (SQLException e) {
            System.err.println("Error getting admin statistics: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return stats;
    }

    /**
     * Retrieves complaint count grouped by category for Admin breakdown analytics.
     */
    public Map<String, Integer> getCategoryDistribution() {
        Map<String, Integer> map = new LinkedHashMap<>();
        String sql = "SELECT category, COUNT(*) as cnt FROM complaints GROUP BY category ORDER BY cnt DESC";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            rs = stmt.executeQuery();

            while (rs.next()) {
                map.put(rs.getString("category"), rs.getInt("cnt"));
            }
        } catch (SQLException e) {
            System.err.println("Error getting category distribution: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return map;
    }

    /**
     * Retrieves recent complaints for dashboard previews.
     */
    public List<Complaint> getRecentComplaints(int limit) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                     "category, description, status, resolution_note, updated_at " +
                     "FROM complaints ORDER BY complaint_date DESC LIMIT ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setInt(1, limit);
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting recent complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Retrieves recent complaints for a specific student.
     */
    public List<Complaint> getRecentComplaintsByStudent(String studentId, int limit) {
        List<Complaint> list = new ArrayList<>();
        String sql = "SELECT complaint_id, complaint_date, student_id, student_name, hostel_block, room_number, " +
                     "category, description, status, resolution_note, updated_at " +
                     "FROM complaints WHERE student_id = ? ORDER BY complaint_date DESC LIMIT ?";

        Connection conn = null;
        PreparedStatement stmt = null;
        ResultSet rs = null;

        try {
            conn = DBConnection.getConnection();
            stmt = conn.prepareStatement(sql);
            stmt.setString(1, studentId);
            stmt.setInt(2, limit);
            rs = stmt.executeQuery();

            while (rs.next()) {
                list.add(mapResultSetToComplaint(rs));
            }
        } catch (SQLException e) {
            System.err.println("Error getting recent student complaints: " + e.getMessage());
        } finally {
            DBConnection.close(conn, stmt, rs);
        }
        return list;
    }

    /**
     * Maps a ResultSet row to a Complaint model object.
     */
    private Complaint mapResultSetToComplaint(ResultSet rs) throws SQLException {
        Complaint c = new Complaint();
        c.setComplaintId(rs.getInt("complaint_id"));
        c.setComplaintDate(rs.getTimestamp("complaint_date"));
        c.setStudentId(rs.getString("student_id"));
        c.setStudentName(rs.getString("student_name"));
        c.setHostelBlock(rs.getString("hostel_block"));
        c.setRoomNumber(rs.getString("room_number"));
        c.setCategory(rs.getString("category"));
        c.setDescription(rs.getString("description"));
        c.setStatus(rs.getString("status"));
        c.setResolutionNote(rs.getString("resolution_note"));
        try {
            c.setUpdatedAt(rs.getTimestamp("updated_at"));
        } catch (Exception ignored) {
        }
        return c;
    }
}
