package dao;

import model.Student;
import util.DBConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * DAO thao tác dữ liệu bảng Students.
 */
public class StudentDAO {

    private static final String BASE_SELECT =
        "SELECT s.studentId, s.userId, s.studentCode, s.fullName, s.gender, s.dateOfBirth, " +
        "s.email, s.phone, s.major, s.skills, s.address, u.username, u.status AS accountStatus " +
        "FROM Students s INNER JOIN Users u ON s.userId = u.userId ";

    private Student mapRow(ResultSet rs) throws SQLException {
        Student s = new Student();
        s.setStudentId(rs.getInt("studentId"));
        s.setUserId(rs.getInt("userId"));
        s.setStudentCode(rs.getString("studentCode"));
        s.setFullName(rs.getNString("fullName"));
        s.setGender(rs.getNString("gender"));
        Date dob = rs.getDate("dateOfBirth");
        if (dob != null) {
            s.setDateOfBirth(dob.toLocalDate());
        }
        s.setEmail(rs.getString("email"));
        s.setPhone(rs.getString("phone"));
        s.setMajor(rs.getNString("major"));
        s.setSkills(rs.getNString("skills"));
        s.setAddress(rs.getNString("address"));
        s.setUsername(rs.getNString("username"));
        s.setAccountStatus(rs.getBoolean("accountStatus"));
        return s;
    }

    public List<Student> findAll() throws SQLException {
        List<Student> list = new ArrayList<>();
        String sql = BASE_SELECT + "ORDER BY s.studentId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            while (rs.next()) {
                list.add(mapRow(rs));
            }
        }
        return list;
    }

    public Student findById(int studentId) throws SQLException {
        String sql = BASE_SELECT + "WHERE s.studentId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public Student findByUserId(int userId) throws SQLException {
        String sql = BASE_SELECT + "WHERE s.userId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public boolean existsByStudentCode(String studentCode) throws SQLException {
        String sql = "SELECT 1 FROM Students WHERE studentCode = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean existsByStudentCodeExcludeId(String studentCode, int excludeStudentId) throws SQLException {
        String sql = "SELECT 1 FROM Students WHERE studentCode = ? AND studentId <> ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, studentCode);
            ps.setInt(2, excludeStudentId);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        }
    }

    public List<Student> search(String keyword) throws SQLException {
        List<Student> list = new ArrayList<>();
        String pattern = "%" + (keyword == null ? "" : keyword.trim()) + "%";
        String sql = BASE_SELECT +
            "WHERE s.studentCode LIKE ? OR s.fullName LIKE ? OR s.major LIKE ? " +
            "OR s.email LIKE ? OR s.phone LIKE ? OR u.username LIKE ? ORDER BY s.studentId";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, pattern);
            ps.setNString(2, pattern);
            ps.setNString(3, pattern);
            ps.setString(4, pattern);
            ps.setString(5, pattern);
            ps.setNString(6, pattern);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        }
        return list;
    }

    /**
     * Thêm hồ sơ sinh viên sử dụng Connection có sẵn (dùng trong Transaction).
     */
    public int insert(Student student, Connection conn) throws SQLException {
        String sql = "INSERT INTO Students (userId, studentCode, fullName, gender, dateOfBirth, email, phone, major, skills, address) " +
                     "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setInt(1, student.getUserId());
            ps.setString(2, student.getStudentCode());
            ps.setNString(3, student.getFullName());
            ps.setNString(4, student.getGender());
            if (student.getDateOfBirth() != null) {
                ps.setDate(5, Date.valueOf(student.getDateOfBirth()));
            } else {
                ps.setNull(5, Types.DATE);
            }
            ps.setString(6, student.getEmail());
            ps.setString(7, student.getPhone());
            ps.setNString(8, student.getMajor());
            ps.setNString(9, student.getSkills());
            ps.setNString(10, student.getAddress());
            int affected = ps.executeUpdate();
            if (affected == 0) {
                throw new SQLException("Tạo hồ sơ sinh viên thất bại.");
            }
            try (ResultSet keys = ps.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    student.setStudentId(id);
                    return id;
                }
            }
        }
        throw new SQLException("Tạo hồ sơ sinh viên thất bại, không lấy được studentId.");
    }

    public boolean update(Student student) throws SQLException {
        String sql = "UPDATE Students SET studentCode = ?, fullName = ?, gender = ?, dateOfBirth = ?, " +
                     "email = ?, phone = ?, major = ?, skills = ?, address = ? WHERE studentId = ?";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, student.getStudentCode());
            ps.setNString(2, student.getFullName());
            ps.setNString(3, student.getGender());
            if (student.getDateOfBirth() != null) {
                ps.setDate(4, Date.valueOf(student.getDateOfBirth()));
            } else {
                ps.setNull(4, Types.DATE);
            }
            ps.setString(5, student.getEmail());
            ps.setString(6, student.getPhone());
            ps.setNString(7, student.getMajor());
            ps.setNString(8, student.getSkills());
            ps.setNString(9, student.getAddress());
            ps.setInt(10, student.getStudentId());
            return ps.executeUpdate() > 0;
        }
    }

    public boolean hasReferencedRecords(int studentId) throws SQLException {
        String sql = "SELECT CASE WHEN EXISTS (SELECT 1 FROM Applications WHERE studentId = ?) " +
                     "OR EXISTS (SELECT 1 FROM SupportRequests WHERE studentId = ?) THEN 1 ELSE 0 END";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, studentId);
            ps.setInt(2, studentId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt(1) == 1;
                }
            }
        }
        return false;
    }

    /**
     * Xóa sinh viên và tài khoản Users liên kết trong một Transaction.
     */
    public boolean deleteWithUser(int studentId, int userId) throws SQLException {
        String delStudent = "DELETE FROM Students WHERE studentId = ?";
        String delUser = "DELETE FROM Users WHERE userId = ?";
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try (PreparedStatement ps1 = conn.prepareStatement(delStudent);
                 PreparedStatement ps2 = conn.prepareStatement(delUser)) {
                ps1.setInt(1, studentId);
                int sRows = ps1.executeUpdate();
                ps2.setInt(1, userId);
                int uRows = ps2.executeUpdate();
                conn.commit();
                return sRows > 0 && uRows > 0;
            } catch (SQLException ex) {
                conn.rollback();
                throw ex;
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    public int countAll() throws SQLException {
        String sql = "SELECT COUNT(*) FROM Students";
        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}
