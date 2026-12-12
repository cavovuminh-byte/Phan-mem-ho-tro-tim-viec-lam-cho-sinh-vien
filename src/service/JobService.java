package service;

import dao.CompanyDAO;
import dao.JobCategoryDAO;
import dao.JobDAO;
import model.Company;
import model.Job;
import model.JobCategory;
import model.User;
import util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Service quản lý Doanh nghiệp, Danh mục ngành nghề và Việc làm.
 */
public class JobService {

    private final CompanyDAO companyDAO = new CompanyDAO();
    private final JobCategoryDAO categoryDAO = new JobCategoryDAO();
    private final JobDAO jobDAO = new JobDAO();

    // ==================== DOANH NGHIỆP ====================

    public List<Company> getAllCompanies() throws Exception {
        return companyDAO.findAll();
    }

    public List<Company> searchCompanies(String keyword) throws Exception {
        return companyDAO.search(keyword);
    }

    public Company getCompanyById(int companyId) throws Exception {
        return companyDAO.findById(companyId);
    }

    public int addCompany(User currentUser, Company company) throws Exception {
        AuthService.requireAdmin(currentUser);
        validateCompany(company);
        return companyDAO.insert(company);
    }

    public void updateCompany(User currentUser, Company company) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (companyDAO.findById(company.getCompanyId()) == null) {
            throw new IllegalArgumentException("Không tìm thấy doanh nghiệp có ID = " + company.getCompanyId());
        }
        validateCompany(company);
        companyDAO.update(company);
    }

    public void deleteCompany(User currentUser, int companyId) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (companyDAO.findById(companyId) == null) {
            throw new IllegalArgumentException("Không tìm thấy doanh nghiệp có ID = " + companyId);
        }
        if (companyDAO.hasReferencedJobs(companyId)) {
            throw new IllegalStateException("Không thể xóa doanh nghiệp vì đang có việc làm tham chiếu đến doanh nghiệp này.");
        }
        companyDAO.delete(companyId);
    }

    private void validateCompany(Company c) {
        if (!InputValidator.isNotBlank(c.getCompanyName())) {
            throw new IllegalArgumentException("Tên doanh nghiệp không được để trống.");
        }
        if (!InputValidator.isNotBlank(c.getAddress())) {
            throw new IllegalArgumentException("Địa chỉ doanh nghiệp không được để trống.");
        }
        if (!InputValidator.isValidEmail(c.getEmail())) {
            throw new IllegalArgumentException("Email doanh nghiệp không đúng định dạng.");
        }
        if (!InputValidator.isValidPhone(c.getPhone())) {
            throw new IllegalArgumentException("Số điện thoại doanh nghiệp không đúng định dạng.");
        }
    }

    // ==================== NGÀNH NGHỀ ====================

    public List<JobCategory> getAllCategories() throws Exception {
        return categoryDAO.findAll();
    }

    public List<JobCategory> searchCategories(String keyword) throws Exception {
        return categoryDAO.search(keyword);
    }

    public JobCategory getCategoryById(int categoryId) throws Exception {
        return categoryDAO.findById(categoryId);
    }

    public int addCategory(User currentUser, JobCategory category) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (!InputValidator.isNotBlank(category.getCategoryName())) {
            throw new IllegalArgumentException("Tên ngành nghề không được để trống.");
        }
        if (categoryDAO.existsByName(category.getCategoryName().trim(), -1)) {
            throw new IllegalArgumentException("Ngành nghề '" + category.getCategoryName().trim() + "' đã tồn tại.");
        }
        category.setCategoryName(category.getCategoryName().trim());
        return categoryDAO.insert(category);
    }

    public void updateCategory(User currentUser, JobCategory category) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (categoryDAO.findById(category.getCategoryId()) == null) {
            throw new IllegalArgumentException("Không tìm thấy ngành nghề có ID = " + category.getCategoryId());
        }
        if (!InputValidator.isNotBlank(category.getCategoryName())) {
            throw new IllegalArgumentException("Tên ngành nghề không được để trống.");
        }
        if (categoryDAO.existsByName(category.getCategoryName().trim(), category.getCategoryId())) {
            throw new IllegalArgumentException("Ngành nghề '" + category.getCategoryName().trim() + "' đã tồn tại.");
        }
        category.setCategoryName(category.getCategoryName().trim());
        categoryDAO.update(category);
    }

    public void deleteCategory(User currentUser, int categoryId) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (categoryDAO.findById(categoryId) == null) {
            throw new IllegalArgumentException("Không tìm thấy ngành nghề có ID = " + categoryId);
        }
        if (categoryDAO.hasReferencedJobs(categoryId)) {
            throw new IllegalStateException("Không thể xóa ngành nghề vì đang có việc làm thuộc ngành nghề này.");
        }
        categoryDAO.delete(categoryId);
    }

    // ==================== VIỆC LÀM ====================

    public List<Job> getAllJobs() throws Exception {
        return jobDAO.findAll();
    }

    public List<Job> getActiveJobs() throws Exception {
        return jobDAO.findActiveJobs();
    }

    public Job getJobById(int jobId) throws Exception {
        return jobDAO.findById(jobId);
    }

    public List<Job> searchJobs(String keyword, Integer categoryId, String location, boolean activeOnly) throws Exception {
        return jobDAO.search(keyword, categoryId, location, activeOnly);
    }

    public int addJob(User currentUser, Job job) throws Exception {
        AuthService.requireAdmin(currentUser);
        validateJob(job);
        if (job.getPostedDate() == null) {
            job.setPostedDate(LocalDate.now());
        }
        if (!InputValidator.isNotBlank(job.getStatus())) {
            job.setStatus("Đang tuyển");
        }
        return jobDAO.insert(job);
    }

    public void updateJob(User currentUser, Job job) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (jobDAO.findById(job.getJobId()) == null) {
            throw new IllegalArgumentException("Không tìm thấy việc làm có ID = " + job.getJobId());
        }
        validateJob(job);
        jobDAO.update(job);
    }

    public void updateJobStatus(User currentUser, int jobId, String status) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (jobDAO.findById(jobId) == null) {
            throw new IllegalArgumentException("Không tìm thấy việc làm có ID = " + jobId);
        }
        if (!"Đang tuyển".equals(status) && !"Ngừng tuyển".equals(status) && !"Hết hạn".equals(status)) {
            throw new IllegalArgumentException("Trạng thái công việc không hợp lệ.");
        }
        jobDAO.updateStatus(jobId, status);
    }

    public void deleteJob(User currentUser, int jobId) throws Exception {
        AuthService.requireAdmin(currentUser);
        if (jobDAO.findById(jobId) == null) {
            throw new IllegalArgumentException("Không tìm thấy việc làm có ID = " + jobId);
        }
        if (jobDAO.hasReferencedApplications(jobId)) {
            throw new IllegalStateException(
                "Không thể xóa việc làm vì đã có sinh viên ứng tuyển.\n" +
                "Bạn có thể chuyển trạng thái sang 'Ngừng tuyển'.");
        }
        jobDAO.delete(jobId);
    }

    private void validateJob(Job j) throws Exception {
        if (companyDAO.findById(j.getCompanyId()) == null) {
            throw new IllegalArgumentException("Doanh nghiệp được chọn không tồn tại.");
        }
        if (categoryDAO.findById(j.getCategoryId()) == null) {
            throw new IllegalArgumentException("Ngành nghề được chọn không tồn tại.");
        }
        if (!InputValidator.isNotBlank(j.getJobTitle())) {
            throw new IllegalArgumentException("Tiêu đề công việc không được để trống.");
        }
        if (!InputValidator.isNotBlank(j.getDescription())) {
            throw new IllegalArgumentException("Mô tả công việc không được để trống.");
        }
        if (!InputValidator.isNotBlank(j.getRequirements())) {
            throw new IllegalArgumentException("Yêu cầu công việc không được để trống.");
        }
        if (j.getSalary() == null || j.getSalary().compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Mức lương phải lớn hơn hoặc bằng 0.");
        }
        if (!InputValidator.isNotBlank(j.getLocation())) {
            throw new IllegalArgumentException("Địa điểm làm việc không được để trống.");
        }
        if (!InputValidator.isNotBlank(j.getJobType())) {
            throw new IllegalArgumentException("Loại hình công việc không được để trống.");
        }
        if (j.getQuantity() <= 0) {
            throw new IllegalArgumentException("Số lượng tuyển phải lớn hơn 0.");
        }
        LocalDate posted = j.getPostedDate() != null ? j.getPostedDate() : LocalDate.now();
        j.setPostedDate(posted);
        if (j.getDeadline() == null || j.getDeadline().isBefore(posted)) {
            throw new IllegalArgumentException("Hạn nộp hồ sơ phải lớn hơn hoặc bằng ngày đăng.");
        }
    }
}
