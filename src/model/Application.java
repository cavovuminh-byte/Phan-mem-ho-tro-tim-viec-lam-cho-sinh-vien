package model;

import java.time.LocalDateTime;

/**
 * Thực thể Application ánh xạ bảng Applications trong cơ sở dữ liệu.
 */
public class Application {
    private int applicationId;
    private int studentId;
    private int jobId;
    private LocalDateTime appliedDate;
    private String introduction;
    private String status;
    private String note;

    // Trường phụ phục vụ hiển thị thông tin khi JOIN
    private String studentCode;
    private String studentName;
    private String jobTitle;
    private String companyName;

    public Application() {
    }

    public Application(int applicationId, int studentId, int jobId, LocalDateTime appliedDate,
                       String introduction, String status, String note) {
        this.applicationId = applicationId;
        this.studentId = studentId;
        this.jobId = jobId;
        this.appliedDate = appliedDate;
        this.introduction = introduction;
        this.status = status;
        this.note = note;
    }

    public int getApplicationId() {
        return applicationId;
    }

    public void setApplicationId(int applicationId) {
        this.applicationId = applicationId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public int getJobId() {
        return jobId;
    }

    public void setJobId(int jobId) {
        this.jobId = jobId;
    }

    public LocalDateTime getAppliedDate() {
        return appliedDate;
    }

    public void setAppliedDate(LocalDateTime appliedDate) {
        this.appliedDate = appliedDate;
    }

    public String getIntroduction() {
        return introduction;
    }

    public void setIntroduction(String introduction) {
        this.introduction = introduction;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getNote() {
        return note;
    }

    public void setNote(String note) {
        this.note = note;
    }

    public String getStudentCode() {
        return studentCode;
    }

    public void setStudentCode(String studentCode) {
        this.studentCode = studentCode;
    }

    public String getStudentName() {
        return studentName;
    }

    public void setStudentName(String studentName) {
        this.studentName = studentName;
    }

    public String getJobTitle() {
        return jobTitle;
    }

    public void setJobTitle(String jobTitle) {
        this.jobTitle = jobTitle;
    }

    public String getCompanyName() {
        return companyName;
    }

    public void setCompanyName(String companyName) {
        this.companyName = companyName;
    }
}
