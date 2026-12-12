package model;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Thực thể Job ánh xạ bảng Jobs trong cơ sở dữ liệu.
 */
public class Job {
    private int jobId;
    private int companyId;
    private int categoryId;
    private String jobTitle;
    private String description;
    private String requirements;
    private BigDecimal salary;
    private String location;
    private String jobType;
    private int quantity;
    private LocalDate postedDate;
    private LocalDate deadline;
    private String status;

    // Trường phụ hiển thị tên doanh nghiệp và ngành nghề khi JOIN
    private String companyName;
    private String categoryName;

    public Job() {
    }

    public Job(int jobId, int companyId, int categoryId, String jobTitle, String description, String requirements,
               BigDecimal salary, String location, String jobType, int quantity, LocalDate postedDate,
               LocalDate deadline, String status) {
        this.jobId = jobId;
        this.companyId = companyId;
        this.categoryId = categoryId;
        this.jobTitle = jobTitle;
        this.description = description;
        this.requirements = requirements;
        this.salary = salary;
        this.location = location;
        this.jobType = jobType;
        this.quantity = quantity;
        this.postedDate = postedDate;
        this.deadline = deadline;
        this.status = status;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public int getCompanyId() {
        return companyId;
    }

    public void setCompanyId(int companyId) {
        this.companyId = companyId;
    }

    public int getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(int categoryId) {
        this.categoryId = categoryId;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequirements() {
        return requirements;
    }

    public void setRequirements(String requirements) {
        this.requirements = requirements;
    }

    public BigDecimal getSalary() {
        return salary;
    }

    public void setSalary(BigDecimal salary) {
        this.salary = salary;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getJobType() {
        return jobType;
    }

    public void setJobType(String jobType) {
        this.jobType = jobType;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public LocalDate getPostedDate() {
        return postedDate;
    }

    public void setPostedDate(LocalDate postedDate) {
        this.postedDate = postedDate;
    }

    public LocalDate getDeadline() {
        return deadline;
    }

    public void setDeadline(LocalDate deadline) {
        this.deadline = deadline;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    @Override
    public String toString() {
        return jobTitle + (companyName != null ? " - " + companyName : "");
    }
}
