package service;

import dao.StudentDAO;
import model.Student;
import model.User;
import util.InputValidator;

import java.util.List;

/**
 * Service xử lý nghiệp vụ quản lý sinh viên và phân quyền truy cập hồ sơ cá nhân.
 */
public class StudentService {

    private final StudentDAO studentDAO = new StudentDAO();
    private final AuthService authService = new AuthService();

    public List<Student> getAllStudents(User currentUser) throws Exception {
        AuthService.requireAdmin(currentUser);
        return studentDAO.findAll();
    }

    public List<Student> searchStudents(User currentUser, String keyword) throws Exception {
        AuthService.requireAdmin(currentUser);
        return studentDAO.search(keyword);
    }

    public Student getStudentById(User currentUser, int studentId) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Bạn chưa đăng nhập.");
        }
        Student student = studentDAO.findById(studentId);
        if (student == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên có ID = " + studentId);
        }
        // Sinh viên chỉ được xem thông tin của chính mình
        if (!"ADMIN".equalsIgnoreCase(currentUser.getRole()) && student.getUserId() != currentUser.getUserId()) {
            throw new SecurityException("Bạn không có quyền xem thông tin của sinh viên khác.");
        }
        return student;
    }

    public Student getMyProfile(User currentUser) throws Exception {
        AuthService.requireStudent(currentUser);
        Student student = studentDAO.findByUserId(currentUser.getUserId());
        if (student == null) {
            throw new IllegalStateException("Không tìm thấy hồ sơ sinh viên gắn với tài khoản này.");
        }
        return student;
    }

    /**
     * Admin thêm sinh viên mới (tạo đồng thời tài khoản Users và hồ sơ Students).
     */
    public Student createStudentByAdmin(User currentUser, String username, String password, Student student) throws Exception {
        AuthService.requireAdmin(currentUser);
        return authService.registerStudent(username, password, student);
    }

    /**
     * Cập nhật thông tin sinh viên.
     * Admin được sửa tất cả; Sinh viên chỉ được sửa hồ sơ của chính mình.
     */
    public void updateStudent(User currentUser, Student updated) throws Exception {
        if (currentUser == null) {
            throw new SecurityException("Bạn chưa đăng nhập.");
        }
        Student existing = studentDAO.findById(updated.getStudentId());
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên cần cập nhật.");
        }

        boolean isAdmin = "ADMIN".equalsIgnoreCase(currentUser.getRole());
        if (!isAdmin && existing.getUserId() != currentUser.getUserId()) {
            throw new SecurityException("Bạn không có quyền chỉnh sửa thông tin của sinh viên khác.");
        }

        validateStudentInfo(updated);

        // Kiểm tra trùng mã sinh viên nếu có thay đổi
        if (isAdmin) {
            if (studentDAO.existsByStudentCodeExcludeId(updated.getStudentCode().trim(), updated.getStudentId())) {
                throw new IllegalArgumentException("Mã sinh viên '" + updated.getStudentCode().trim() + "' đã tồn tại.");
            }
        } else {
            // Sinh viên không tự ý đổi mã sinh viên của mình
            updated.setStudentCode(existing.getStudentCode());
        }

        updated.setStudentCode(updated.getStudentCode().trim());
        updated.setFullName(updated.getFullName().trim());
        updated.setEmail(updated.getEmail().trim());
        updated.setPhone(updated.getPhone().trim());
        updated.setMajor(updated.getMajor().trim());
        studentDAO.update(updated);
    }

    /**
     * Xóa sinh viên (chỉ ADMIN, không xóa nếu đã có hồ sơ ứng tuyển hoặc yêu cầu hỗ trợ).
     */
    public void deleteStudent(User currentUser, int studentId) throws Exception {
        AuthService.requireAdmin(currentUser);
        Student existing = studentDAO.findById(studentId);
        if (existing == null) {
            throw new IllegalArgumentException("Không tìm thấy sinh viên có ID = " + studentId);
        }
        if (studentDAO.hasReferencedRecords(studentId)) {
            throw new IllegalStateException(
                "Không thể xóa sinh viên này vì đã có hồ sơ ứng tuyển hoặc yêu cầu hỗ trợ liên quan.\n" +
                "Bạn có thể khóa tài khoản thay vì xóa.");
        }
        studentDAO.deleteWithUser(studentId, existing.getUserId());
    }

    private void validateStudentInfo(Student s) {
        if (!InputValidator.isValidStudentCode(s.getStudentCode())) {
            throw new IllegalArgumentException("Mã sinh viên phải từ 4-20 ký tự (chữ, số, '-' hoặc '_').");
        }
        if (!InputValidator.isNotBlank(s.getFullName())) {
            throw new IllegalArgumentException("Họ tên không được để trống.");
        }
        if (!InputValidator.isValidEmail(s.getEmail())) {
            throw new IllegalArgumentException("Email không đúng định dạng.");
        }
        if (!InputValidator.isValidPhone(s.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại không đúng định dạng (10-11 số, bắt đầu bằng 0 hoặc +84).");
        }
        if (!InputValidator.isNotBlank(s.getMajor())) {
            throw new IllegalArgumentException("Chuyên ngành không được để trống.");
        }
    }
}
