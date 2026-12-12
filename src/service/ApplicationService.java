package service;

import dao.ApplicationDAO;
import dao.JobDAO;
import dao.StudentDAO;
import model.Application;
import model.Job;
import model.Student;
import model.User;
import util.InputValidator;

import java.time.LocalDate;
import java.util.List;

/**
 * Service xử lý nghiệp vụ hồ sơ ứng tuyển của sinh viên.
 */
public class ApplicationService {

    private final ApplicationDAO applicationDAO = new ApplicationDAO();
    private final StudentDAO studentDAO = new StudentDAO();
    private final JobDAO jobDAO = new JobDAO();

    public List<Application> getAllApplications(User currentUser) throws Exception {
        AuthService.requireAdmin(currentUser);
        return applicationDAO.findAll();
    }

    public List<Application> searchApplications(User currentUser, String keyword, String status) throws Exception {
        AuthService.requireAdmin(currentUser);
        return applicationDAO.search(keyword, status);
    }

    public List<Application> getMyApplications(User currentUser) throws Exception {
        AuthService.requireStudent(currentUser);
        Student student = studentDAO.findByUserId(currentUser.getUserId());
        if (student == null) {
            throw new IllegalStateException("Không tìm thấy hồ sơ sinh viên.");
        }
        return applicationDAO.findByStudentId(student.getStudentId());
    }

    /**
     * Sinh viên nộp hồ sơ ứng tuyển vào một công việc.
     * Kiểm tra: công việc còn tồn tại, đang tuyển, chưa hết hạn và chưa từng ứng tuyển trùng.
     */
    public int applyForJob(User currentUser, int jobId, String introduction) throws Exception {
        AuthService.requireStudent(currentUser);
        Student student = studentDAO.findByUserId(currentUser.getUserId());
        if (student == null) {
            throw new IllegalStateException("Không tìm thấy hồ sơ sinh viên.");
        }

        Job job = jobDAO.findById(jobId);
        if (job == null) {
            throw new IllegalArgumentException("Công việc không tồn tại.");
        }
        if (!"Đang tuyển".equals(job.getStatus())) {
            throw new IllegalStateException("Công việc này hiện đã ngừng tuyển hoặc hết hạn.");
        }
        if (job.getDeadline() != null && job.getDeadline().isBefore(LocalDate.now())) {
            throw new IllegalStateException("Công việc này đã hết hạn nộp hồ sơ.");
        }
        if (applicationDAO.existsByStudentAndJob(student.getStudentId(), jobId)) {
            throw new IllegalStateException("Bạn đã ứng tuyển công việc này rồi, không thể nộp trùng.");
        }
        if (!InputValidator.isNotBlank(introduction)) {
            throw new IllegalArgumentException("Vui lòng nhập lời giới thiệu bản thân khi ứng tuyển.");
        }

        Application app = new Application();
        app.setStudentId(student.getStudentId());
        app.setJobId(jobId);
        app.setIntroduction(introduction.trim());
        app.setStatus("Chờ xử lý");
        app.setNote(null);
        return applicationDAO.insert(app);
    }

    /**
     * Admin cập nhật trạng thái và ghi chú cho hồ sơ ứng tuyển.
     */
    public void updateApplicationStatus(User currentUser, int applicationId, String status, String note) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (applicationDAO.findById(applicationId) == null) {
            throw new IllegalArgumentException("Không tìm thấy hồ sơ ứng tuyển có ID = " + applicationId);
        }
        if (!"Chờ xử lý".equals(status) && !"Đang xem xét".equals(status)
                && !"Đã chấp nhận".equals(status) && !"Đã từ chối".equals(status)) {
            throw new IllegalArgumentException("Trạng thái hồ sơ ứng tuyển không hợp lệ.");
        }
        applicationDAO.updateStatusAndNote(applicationId, status, note);
    }
}
