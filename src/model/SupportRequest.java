package model;

import java.time.LocalDateTime;

/**
 * Thực thể SupportRequest ánh xạ bảng SupportRequests trong cơ sở dữ liệu.
 */
public class SupportRequest {
    private int requestId;
    private int studentId;
    private String title;
    private String content;
    private String response;
    private LocalDateTime createdAt;
    private LocalDateTime respondedAt;
    private String status;

    // Trường phụ hiển thị khi JOIN với Students
    private String studentCode;
    private String studentName;

    public SupportRequest() {
    }

    public SupportRequest(int requestId, int studentId, String title, String content, String response,
                          LocalDateTime createdAt, LocalDateTime respondedAt, String status) {
        this.requestId = requestId;
        this.studentId = studentId;
        this.title = title;
        this.content = content;
        this.response = response;
        this.createdAt = createdAt;
        this.respondedAt = respondedAt;
        this.status = status;
    }

    public int getRequestId() {
        return requestId;
    }

    public void setRequestId(int requestId) {
        this.requestId = requestId;
    }

    public int getStudentId() {
        return studentId;
    }

    public void setStudentId(int studentId) {
        this.studentId = studentId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getResponse() {
        return response;
    }

    public void setResponse(String response) {
        this.response = response;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public LocalDateTime getRespondedAt() {
        return respondedAt;
    }

    public void setRespondedAt(LocalDateTime respondedAt) {
        this.respondedAt = respondedAt;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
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
}
