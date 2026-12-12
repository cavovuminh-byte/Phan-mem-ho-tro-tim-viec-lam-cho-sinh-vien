package service;

import dao.StudentDAO;
import dao.UserDAO;
import model.Student;
import model.User;
import util.DBConnection;
import util.InputValidator;
import util.PasswordUtil;

import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;

/**
 * Service xử lý xác thực, đăng ký tài khoản và quản lý tài khoản người dùng.
 */
public class AuthService {

    private final UserDAO userDAO = new UserDAO();
    private final StudentDAO studentDAO = new StudentDAO();

    /**
     * Đăng nhập hệ thống bằng username và mật khẩu.
     */
    public User login(String username, String password) throws Exception {
        if (!InputValidator.isNotBlank(username) || !InputValidator.isNotBlank(password)) {
            throw new IllegalArgumentException("Vui lòng nhập đầy đủ tên đăng nhập và mật khẩu.");
        }
        User user = userDAO.findByUsername(username.trim());
        if (user == null) {
            throw new IllegalArgumentException("Tên đăng nhập không tồn tại.");
        }
        if (!user.isStatus()) {
            throw new IllegalStateException("Tài khoản đã bị khóa. Vui lòng liên hệ quản trị viên.");
        }
        if (!PasswordUtil.verifyPassword(password, user.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu không chính xác.");
        }
        return user;
    }

    /**
     * Đăng ký tài khoản sinh viên mới (sử dụng Transaction cho Users + Students).
     */
    public Student registerStudent(String username, String password, Student student) throws Exception {
        validateNewAccountAndStudent(username, password, student);

        if (userDAO.existsByUsername(username.trim())) {
            throw new IllegalArgumentException("Tên đăng nhập '" + username.trim() + "' đã tồn tại.");
        }
        if (studentDAO.existsByStudentCode(student.getStudentCode().trim())) {
            throw new IllegalArgumentException("Mã sinh viên '" + student.getStudentCode().trim() + "' đã tồn tại.");
        }

        User newUser = new User();
        newUser.setUsername(username.trim());
        newUser.setPasswordHash(PasswordUtil.hashPassword(password));
        newUser.setRole("STUDENT");
        newUser.setStatus(true);

        // Thực hiện Transaction: tạo Users và Students đồng thời
        try (Connection conn = DBConnection.getConnection()) {
            conn.setAutoCommit(false);
            try {
                int userId = userDAO.insert(newUser, conn);
                student.setUserId(userId);
                student.setStudentCode(student.getStudentCode().trim());
                student.setFullName(student.getFullName().trim());
                student.setEmail(student.getEmail().trim());
                student.setPhone(student.getPhone().trim());
                student.setMajor(student.getMajor().trim());
                studentDAO.insert(student, conn);
                conn.commit();
                return student;
            } catch (SQLException ex) {
                conn.rollback();
                throw new SQLException("Lỗi khi đăng ký tài khoản (đã rollback): " + ex.getMessage(), ex);
            } finally {
                conn.setAutoCommit(true);
            }
        }
    }

    /**
     * Đổi mật khẩu cho người dùng đang đăng nhập.
     */
    public void changePassword(User currentUser, String oldPassword, String newPassword) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Bạn chưa đăng nhập.");
        }
        if (!InputValidator.isNotBlank(oldPassword)) {
            throw new IllegalArgumentException("Vui lòng nhập mật khẩu hiện tại.");
        }
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        User freshUser = userDAO.findById(currentUser.getUserId());
        if (freshUser == null || !PasswordUtil.verifyPassword(oldPassword, freshUser.getPasswordHash())) {
            throw new IllegalArgumentException("Mật khẩu hiện tại không đúng.");
        }
        String newHash = PasswordUtil.hashPassword(newPassword);
        userDAO.updatePassword(currentUser.getUserId(), newHash);
        currentUser.setPasswordHash(newHash);
    }

    /**
     * Lấy danh sách toàn bộ tài khoản (chỉ ADMIN).
     */
    public List<User> getAllUsers(User currentUser) throws Exception {
        requireAdmin(currentUser);
        return userDAO.findAll();
    }

    /**
     * Khóa hoặc mở khóa tài khoản (chỉ ADMIN).
     */
    public void updateUserStatus(User currentUser, int targetUserId, boolean status) throws Exception {
        requireAdmin(currentUser);
        if (currentUser.getUserId() == targetUserId && !status) {
            throw new IllegalArgumentException("Không thể tự khóa tài khoản Admin đang đăng nhập.");
        }
        User target = userDAO.findById(targetUserId);
        if (target == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản có ID = " + targetUserId);
        }
        userDAO.updateStatus(targetUserId, status);
    }

    /**
     * Đặt lại mật khẩu cho tài khoản sinh viên (chỉ ADMIN).
     */
    public void resetPasswordByAdmin(User currentUser, int targetUserId, String newPassword) throws Exception {
        requireAdmin(currentUser);
        if (!InputValidator.isValidPassword(newPassword)) {
            throw new IllegalArgumentException("Mật khẩu mới phải có ít nhất 6 ký tự.");
        }
        User target = userDAO.findById(targetUserId);
        if (target == null) {
            throw new IllegalArgumentException("Không tìm thấy tài khoản có ID = " + targetUserId);
        }
        userDAO.updatePassword(targetUserId, PasswordUtil.hashPassword(newPassword));
    }

    public static void requireAdmin(User user) {
        if (user == null || !"ADMIN".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException("Chức năng này chỉ dành cho Quản trị viên (ADMIN).");
        }
    }

    public static void requireStudent(User user) {
        if (user == null || !"STUDENT".equalsIgnoreCase(user.getRole())) {
            throw new SecurityException("Chức năng này chỉ dành cho Sinh viên (STUDENT).");
        }
    }

    private void validateNewAccountAndStudent(String username, String password, Student student) {
        if (!InputValidator.isValidUsername(username)) {
            throw new IllegalArgumentException("Tên đăng nhập phải từ 3-50 ký tự (chữ cái, số, '_' hoặc '.').");
        }
        if (!InputValidator.isValidPassword(password)) {
            throw new IllegalArgumentException("Mật khẩu phải có ít nhất 6 ký tự.");
        }
        if (student == null) {
            throw new IllegalArgumentException("Thông tin sinh viên không hợp lệ.");
        }
        if (!InputValidator.isValidStudentCode(student.getStudentCode())) {
            throw new IllegalArgumentException("Mã sinh viên phải từ 4-20 ký tự (chữ, số, '-' hoặc '_').");
        }
        if (!InputValidator.isNotBlank(student.getFullName())) {
            throw new IllegalArgumentException("Họ tên sinh viên không được để trống.");
        }
        if (!InputValidator.isValidEmail(student.getEmail())) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        if (!InputValidator.isValidPhone(student.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại không đúng định dạng (10-11 số, bắt đầu bằng 0 hoặc +84).");
        }
        if (!InputValidator.isNotBlank(student.getMajor())) {
            throw new IllegalArgumentException("Chuyên ngành không được để trống.");
        }
    }
}
