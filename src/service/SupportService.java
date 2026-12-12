package service;

import dao.*;
import model.Student;
import model.SupportRequest;
import model.User;
import util.InputValidator;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Service xử lý yêu cầu hỗ trợ tìm việc và thống kê hệ thống.
 */
public class SupportService {

    private final SupportRequestDAO supportDAO = new SupportRequestDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final CompanyDAO companyDAO = new CompanyDAO();
    private final JobDAO jobDAO = new JobDAO();
    private final ApplicationDAO applicationDAO = new ApplicationDAO();

    public List<SupportRequest> getAllRequests(User currentUser) throws Exception {
        AuthService.requireAdmin(currentUser);
        return supportDAO.findAll();
    }

    public List<SupportRequest> searchRequests(User currentUser, String keyword, String status) throws Exception {
        AuthService.requireAdmin(currentUser);
        return supportDAO.search(keyword, status);
    }

    public List<SupportRequest> getMyRequests(User currentUser) throws Exception {
        AuthService.requireStudent(currentUser);
        Student student = studentDAO.findByUserId(currentUser.getUserId());
        if (student == null) {
            throw new IllegalStateException("Không tìm thấy hồ sơ sinh viên.");
        }
        return supportDAO.findByStudentId(student.getStudentId());
    }

    public int createRequest(User currentUser, String title, String content) throws Exception {
        AuthService.requireStudent(currentUser);
        Student student = studentDAO.findByUserId(currentUser.getUserId());
        if (student == null) {
            throw new IllegalStateException("Không tìm thấy hồ sơ sinh viên.");
        }
        if (!InputValidator.isNotBlank(title)) {
            throw new IllegalArgumentException("Tiêu đề yêu cầu hỗ trợ không được để trống.");
        }
        if (!InputValidator.isNotBlank(content)) {
            throw new IllegalArgumentException("Nội dung yêu cầu hỗ trợ không được để trống.");
        }
        SupportRequest req = new SupportRequest();
        req.setStudentId(student.getStudentId());
        req.setTitle(title.trim());
        req.setContent(content.trim());
        req.setStatus("Chờ xử lý");
        return supportDAO.insert(req);
    }

    public void respondToRequest(User currentUser, int requestId, String response, String status) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (supportDAO.findById(requestId) == null) {
            throw new IllegalArgumentException("Không tìm thấy yêu cầu hỗ trợ có ID = " + requestId);
        }
        if (!InputValidator.isNotBlank(response)) {
            throw new IllegalArgumentException("Nội dung phản hồi không được để trống.");
        }
        if (!"Chờ xử lý".equals(status) && !"Đang xử lý".equals(status) && !"Đã giải quyết".equals(status)) {
            throw new IllegalArgumentException("Trạng thái yêu cầu hỗ trợ không hợp lệ.");
        }
        supportDAO.respond(requestId, response.trim(), status);
    }

    /**
     * Thống kê tổng hợp dành cho Quản trị viên.
     */
    public Map<String, Integer> getStatistics(User currentUser) throws Exception {
        AuthService.requireAdmin(currentUser);
        Map<String, Integer> stats = new LinkedHashMap<>();
        stats.put("totalStudents", studentDAO.countAll());
        stats.put("totalCompanies", companyDAO.countAll());
        stats.put("totalJobs", jobDAO.countAll());
        stats.put("activeJobs", jobDAO.countActive());
        stats.put("totalApplications", applicationDAO.countAll());
        stats.put("acceptedApplications", applicationDAO.countByStatus("Đã chấp nhận"));
        stats.put("rejectedApplications", applicationDAO.countByStatus("Đã từ chối"));
        stats.put("pendingSupportRequests", supportDAO.countUnresolved());
        return stats;
    }
}
