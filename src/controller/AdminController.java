package controller;

import model.*;
import service.*;

import java.util.List;
import java.util.Map;

/**
 * Controller điều phối các chức năng dành cho Quản trị viên (ADMIN).
 * Dùng chung cho cả Console và Java Swing.
 */
public class AdminController {

    private final AuthService authService = new AuthService();
    private final StudentService studentService = new StudentService();
    private final JobService jobService = new JobService();
    private final ApplicationService applicationService = new ApplicationService();
    private final SupportService supportService = new SupportService();

    // --- Tài khoản ---
    public List<User> getAllUsers(User admin) throws Exception {
        return authService.getAllUsers(admin);
    }

    public void updateUserStatus(User admin, int userId, boolean status) throws Exception {
        authService.updateUserStatus(admin, userId, status);
    }

    public void resetUserPassword(User admin, int userId, String newPassword) throws Exception {
        authService.resetPasswordByAdmin(admin, userId, newPassword);
    }

    // --- Sinh viên ---
    public List<Student> getAllStudents(User admin) throws Exception {
        return studentService.getAllStudents(admin);
    }

    public List<Student> searchStudents(User admin, String keyword) throws Exception {
        return studentService.searchStudents(admin, keyword);
    }

    public Student getStudentById(User admin, int studentId) throws Exception {
        return studentService.getStudentById(admin, studentId);
    }

    public Student addStudent(User admin, String username, String password, Student student) throws Exception {
        return studentService.createStudentByAdmin(admin, username, password, student);
    }

    public void updateStudent(User admin, Student student) throws Exception {
        studentService.updateStudent(admin, student);
    }

    public void deleteStudent(User admin, int studentId) throws Exception {
        studentService.deleteStudent(admin, studentId);
    }

    // --- Doanh nghiệp ---
    public List<Company> getAllCompanies() throws Exception {
        return jobService.getAllCompanies();
    }

    public List<Company> searchCompanies(String keyword) throws Exception {
        return jobService.searchCompanies(keyword);
    }

    public Company getCompanyById(int id) throws Exception {
        return jobService.getCompanyById(id);
    }

    public int addCompany(User admin, Company company) throws Exception {
        return jobService.addCompany(admin, company);
    }

    public void updateCompany(User admin, Company company) throws Exception {
        jobService.updateCompany(admin, company);
    }

    public void deleteCompany(User admin, int companyId) throws Exception {
        jobService.deleteCompany(admin, companyId);
    }

    // --- Ngành nghề ---
    public List<JobCategory> getAllCategories() throws Exception {
        return jobService.getAllCategories();
    }

    public List<JobCategory> searchCategories(String keyword) throws Exception {
        return jobService.searchCategories(keyword);
    }

    public JobCategory getCategoryById(int id) throws Exception {
        return jobService.getCategoryById(id);
    }

    public int addCategory(User admin, JobCategory category) throws Exception {
        return jobService.addCategory(admin, category);
    }

    public void updateCategory(User admin, JobCategory category) throws Exception {
        jobService.updateCategory(admin, category);
    }

    public void deleteCategory(User admin, int categoryId) throws Exception {
        jobService.deleteCategory(admin, categoryId);
    }

    // --- Việc làm ---
    public List<Job> getAllJobs() throws Exception {
        return jobService.getAllJobs();
    }

    public List<Job> searchJobs(String keyword, Integer categoryId, String location) throws Exception {
        return jobService.searchJobs(keyword, categoryId, location, false);
    }

    public Job getJobById(int jobId) throws Exception {
        return jobService.getJobById(jobId);
    }

    public int addJob(User admin, Job job) throws Exception {
        return jobService.addJob(admin, job);
    }

    public void updateJob(User admin, Job job) throws Exception {
        jobService.updateJob(admin, job);
    }

    public void updateJobStatus(User admin, int jobId, String status) throws Exception {
        jobService.updateJobStatus(admin, jobId, status);
    }

    public void deleteJob(User admin, int jobId) throws Exception {
        jobService.deleteJob(admin, jobId);
    }

    // --- Hồ sơ ứng tuyển ---
    public List<Application> getAllApplications(User admin) throws Exception {
        return applicationService.getAllApplications(admin);
    }

    public List<Application> searchApplications(User admin, String keyword, String status) throws Exception {
        return applicationService.searchApplications(admin, keyword, status);
    }

    public void updateApplicationStatus(User admin, int appId, String status, String note) throws Exception {
        applicationService.updateApplicationStatus(admin, appId, status, note);
    }

    // --- Yêu cầu hỗ trợ ---
    public List<SupportRequest> getAllSupportRequests(User admin) throws Exception {
        return supportService.getAllRequests(admin);
    }

    public List<SupportRequest> searchSupportRequests(User admin, String keyword, String status) throws Exception {
        return supportService.searchRequests(admin, keyword, status);
    }

    public void respondSupportRequest(User admin, int requestId, String response, String status) throws Exception {
        supportService.respondToRequest(admin, requestId, response, status);
    }

    // --- Thống kê ---
    public Map<String, Integer> getStatistics(User admin) throws Exception {
        return supportService.getStatistics(admin);
    }
}
