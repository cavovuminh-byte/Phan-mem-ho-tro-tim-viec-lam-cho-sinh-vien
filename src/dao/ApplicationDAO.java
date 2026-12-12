package dao;

import model.Application;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng Applications.
 */
public class ApplicationDAO {

    private static final String BASE_SELECT =
        "SELECT a.applicationId, a.studentId, a.jobId, a.appliedDate, a.introduction, a.status, a.note, " +
        "s.studentCode, s.fullName AS studentName, j.jobTitle, c.companyName " +
        "FROM Applications a " +
        "INNER JOIN Students s ON a.studentId = s.studentId " +
        "INNER JOIN Jobs j ON a.jobId = j.jobId " +
        "INNER JOIN Companies c ON j.companyId = c.companyId ";

    private Application mapRow(ResultSet rs) throws SQLException {
        Application app = new Application();
        app.setApplicationId(rs.getInt("applicationId"));
        app.setStudentId(rs.getInt("studentId"));
        app.setJobId(rs.getInt("jobId"));
        Timestamp ts = rs.getTimestamp("appliedDate");
        if (ts != null) {
            app.setAppliedDate(ts.toLocalDateTime());
        }
        app.setIntroduction(rs.getNString("introduction"));
        app.setStatus(rs.getNString("status"));
        app.setNote(rs.getNString("note"));
        app.setStudentCode(rs.getString("studentCode"));
        app.setStudentName(rs.getNString("studentName"));
        app.setJobTitle(rs.getNString("jobTitle"));
        app.setCompanyName(rs.getNString("companyName"));
        return app;
    }

    public List<Application> findAll() throws SQLException {
        List<Application> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY a.appliedDate DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<Application> findByStudentId(int studentId) throws SQLException {
        List<Application> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE a.studentId = ? ORDER BY a.appliedDate DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Application> findByJobId(int jobId) throws SQLException {
        List<Application> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE a.jobId = ? ORDER BY a.appliedDate DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public List<Application> search(String keyword, String status) throws SQLException {
        List<Application> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<String> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (s.studentCode LIKE ? OR s.fullName LIKE ? OR j.jobTitle LIKE ? OR c.companyName LIKE ?) ");
            String p = "%" + keyword.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND a.status = ? ");
            params.add(status.trim());
        }
        sql.append("ORDER BY a.appliedDate DESC");

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql.toString())) {
            for (int i = 0; i < params.size(); i++) {
                ps.setNString(i + 1, params.get(i));
            }
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    public Application findById(int applicationId) throws SQLException {
        String sql = BASE_SELECT + "WHERE a.applicationId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, applicationId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByStudentAndJob(int studentId, int jobId) throws SQLException {
        String sql = "SELECT 1 FROM Applications WHERE studentId = ? AND jobId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, jobId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public int insert(Application app) throws SQLException {
        String sql = "INSERT INTO Applications (studentId, jobId, introduction, status, note) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, app.getStudentId());
            ps.setInt(2, app.getJobId());
            ps.setNString(3, app.getIntroduction());
            ps.setNString(4, app.getStatus());
            ps.setNString(5, app.getNote());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    app.setApplicationId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean updateStatusAndNote(int applicationId, String status, String note) throws SQLException {
        String sql = "UPDATE Applications SET status = ?, note = ? WHERE applicationId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, status);
            ps.setNString(2, note);
            ps.setInt(3, applicationId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Applications";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }

    public int countByStatus(String status) throws SQLException {
        String sql = "SELECT COUNT(*) FROM Applications WHERE status = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, status);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next() ? rs.getInt(1) : 0;
            }
        }
    }
}
