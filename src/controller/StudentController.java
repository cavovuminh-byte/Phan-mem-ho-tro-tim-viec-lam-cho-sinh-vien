package controller;

import model.*;
import service.ApplicationService;
import service.JobService;
import service.StudentService;
import service.SupportService;

import java.util.List;

/**
 * Controller điều phối các chức năng dành cho Sinh viên (STUDENT).
 * Dùng chung cho cả Console và Java Swing.
 */
public class StudentController {

    private final StudentService studentService = new StudentService();
    private final JobService jobService = new JobService();
    private final ApplicationService applicationService = new ApplicationService();
    private final SupportService supportService = new SupportService();

    public Student getMyProfile(User studentUser) throws Exception {
        return studentService.getMyProfile(studentUser);
    }

    public void updateMyProfile(User studentUser, Student student) throws Exception {
        studentService.updateStudent(studentUser, student);
    }

    public List<JobCategory> getAllCategories() throws Exception {
        return jobService.getAllCategories();
    }

    public List<Job> getActiveJobs() throws Exception {
        return jobService.getActiveJobs();
    }

    public List<Job> searchActiveJobs(String keyword, Integer categoryId, String location) throws Exception {
        return jobService.searchJobs(keyword, categoryId, location, true);
    }

    public Job getJobById(int jobId) throws Exception {
        return jobService.getJobById(jobId);
    }

    public int applyForJob(User studentUser, int jobId, String introduction) throws Exception {
        return applicationService.applyForJob(studentUser, jobId, introduction);
    }

    public List<Application> getMyApplications(User studentUser) throws Exception {
        return applicationService.getMyApplications(studentUser);
    }

    public int createSupportRequest(User studentUser, String title, String content) throws Exception {
        return supportService.createRequest(studentUser, title, content);
    }

    public List<SupportRequest> getMySupportRequests(User studentUser) throws Exception {
        return supportService.getMyRequests(studentUser);
    }
}
