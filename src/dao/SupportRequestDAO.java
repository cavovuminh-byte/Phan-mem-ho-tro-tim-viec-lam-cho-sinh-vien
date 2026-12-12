package dao;

import model.SupportRequest;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng SupportRequests.
 */
public class SupportRequestDAO {

    private static final String BASE_SELECT =
        "SELECT r.requestId, r.studentId, r.title, r.content, r.response, r.createdAt, r.respondedAt, r.status, " +
        "s.studentCode, s.fullName AS studentName " +
        "FROM SupportRequests r " +
        "INNER JOIN Students s ON r.studentId = s.studentId ";

    private SupportRequest mapRow(ResultSet rs) throws SQLException {
        SupportRequest req = new SupportRequest();
        req.setRequestId(rs.getInt("requestId"));
        req.setStudentId(rs.getInt("studentId"));
        req.setTitle(rs.getNString("title"));
        req.setContent(rs.getNString("content"));
        req.setResponse(rs.getNString("response"));
        Timestamp created = rs.getTimestamp("createdAt");
        if (created != null) {
            req.setCreatedAt(created.toLocalDateTime());
        }
        Timestamp responded = rs.getTimestamp("respondedAt");
        if (responded != null) {
            req.setRespondedAt(responded.toLocalDateTime());
        }
        req.setStatus(rs.getNString("status"));
        req.setStudentCode(rs.getString("studentCode"));
        req.setStudentName(rs.getNString("studentName"));
        return req;
    }

    public List<SupportRequest> findAll() throws SQLException {
        List<SupportRequest> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY r.createdAt DESC";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public List<SupportRequest> findByStudentId(int studentId) throws SQLException {
        List<SupportRequest> list = new ArrayList<>();
        String sql = BASE_SELECT + "WHERE r.studentId = ? ORDER BY r.createdAt DESC";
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

    public List<SupportRequest> search(String keyword, String status) throws SQLException {
        List<SupportRequest> list = new ArrayList<>();
        StringBuilder sql = new StringBuilder(BASE_SELECT).append("WHERE 1=1 ");
        List<String> params = new ArrayList<>();

        if (keyword != null && !keyword.trim().isEmpty()) {
            sql.append("AND (s.studentCode LIKE ? OR s.fullName LIKE ? OR r.title LIKE ?) ");
            String p = "%" + keyword.trim() + "%";
            params.add(p);
            params.add(p);
            params.add(p);
        }
        if (status != null && !status.trim().isEmpty()) {
            sql.append("AND r.status = ? ");
            params.add(status.trim());
        }
        sql.append("ORDER BY r.createdAt DESC");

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

    public SupportRequest findById(int requestId) throws SQLException {
        String sql = BASE_SELECT + "WHERE r.requestId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, requestId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public int insert(SupportRequest req) throws SQLException {
        String sql = "INSERT INTO SupportRequests (studentId, title, content, status) VALUES (?, ?, ?, ?)";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, req.getStudentId());
            ps.setNString(2, req.getTitle());
            ps.setNString(3, req.getContent());
            ps.setNString(4, req.getStatus());
            ps.executeUpdate();
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    req.setRequestId(id);
                    return id;
                }
            }
        }
        return -1;
    }

    public boolean respond(int requestId, String response, String status) throws SQLException {
        String sql = "UPDATE SupportRequests SET response = ?, status = ?, respondedAt = SYSDATETIME() WHERE requestId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setNString(1, response);
            ps.setNString(2, status);
            ps.setInt(3, requestId);
            return ps.executeUpdate() > 0;
        }
    }

    public int countUnresolved() throws SQLException {
        String sql = "SELECT COUNT(*) FROM SupportRequests WHERE status IN (N'Chờ xử lý', N'Đang xử lý')";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
