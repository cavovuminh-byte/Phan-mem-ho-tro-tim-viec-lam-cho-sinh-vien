package view.console;

import controller.AuthController;
import controller.StudentController;
import model.*;
import util.InputValidator;

import java.time.LocalDate;
import java.util.List;
import java.util.Scanner;

/**
 * Giao diện Console dành cho Sinh viên (STUDENT).
 */
public class StudentMenu {

    private final Scanner scanner;
    private final User currentUser;
    private final StudentController studentController = new StudentController();
    private final AuthController authController = new AuthController();

    public StudentMenu(Scanner scanner, User currentUser) {
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("MENU SINH VIÊN");
            System.out.println("========================================");
            System.out.println("1. Xem thông tin cá nhân");
            System.out.println("2. Cập nhật thông tin cá nhân");
            System.out.println("3. Xem danh sách việc làm");
            System.out.println("4. Tìm kiếm việc làm");
            System.out.println("5. Xem chi tiết việc làm");
            System.out.println("6. Ứng tuyển việc làm");
            System.out.println("7. Xem lịch sử ứng tuyển");
            System.out.println("8. Gửi yêu cầu hỗ trợ");
            System.out.println("9. Xem phản hồi hỗ trợ");
            System.out.println("10. Đổi mật khẩu");
            System.out.println("0. Đăng xuất");
            System.out.println("========================================");
            int choice = readInt("Nhập lựa chọn: ");

            switch (choice) {
                case 1: viewProfile(); break;
                case 2: updateProfile(); break;
                case 3: listActiveJobs(); break;
                case 4: searchJobs(); break;
                case 5: viewJobDetail(); break;
                case 6: applyForJob(); break;
                case 7: viewApplicationHistory(); break;
                case 8: sendSupportRequest(); break;
                case 9: viewSupportResponses(); break;
                case 10: changePassword(); break;
                case 0:
                    System.out.println("Đã đăng xuất khỏi tài khoản Sinh viên.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    private void viewProfile() {
        try {
            Student s = studentController.getMyProfile(currentUser);
            System.out.println("\n--- THÔNG TIN CÁ NHÂN ---");
            System.out.println("Mã sinh viên : " + s.getStudentCode());
            System.out.println("Họ và tên    : " + s.getFullName());
            System.out.println("Giới tính    : " + s.getGender());
            System.out.println("Ngày sinh    : " + InputValidator.formatDate(s.getDateOfBirth()));
            System.out.println("Email        : " + s.getEmail());
            System.out.println("Số điện thoại: " + s.getPhone());
            System.out.println("Chuyên ngành : " + s.getMajor());
            System.out.println("Kỹ năng      : " + (s.getSkills() == null ? "" : s.getSkills()));
            System.out.println("Địa chỉ      : " + (s.getAddress() == null ? "" : s.getAddress()));
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void updateProfile() {
        try {
            Student s = studentController.getMyProfile(currentUser);
            System.out.println("\n--- CẬP NHẬT THÔNG TIN CÁ NHÂN (bỏ trống để giữ nguyên) ---");
            System.out.print("Họ và tên [" + s.getFullName() + "]: ");
            String name = scanner.nextLine(); if (InputValidator.isNotBlank(name)) s.setFullName(name);

            System.out.print("Giới tính (Nam/Nữ/Khác) [" + s.getGender() + "]: ");
            String gender = scanner.nextLine().trim();
            if ("Nam".equals(gender) || "Nữ".equals(gender) || "Khác".equals(gender)) s.setGender(gender);

            System.out.print("Ngày sinh (yyyy-MM-dd) [" + InputValidator.formatDateIso(s.getDateOfBirth()) + "]: ");
            String dob = scanner.nextLine();
            if (InputValidator.isNotBlank(dob)) {
                LocalDate d = InputValidator.parseDate(dob);
                if (d != null) s.setDateOfBirth(d);
            }

            System.out.print("Email [" + s.getEmail() + "]: ");
            String email = scanner.nextLine(); if (InputValidator.isNotBlank(email)) s.setEmail(email);

            System.out.print("Số điện thoại [" + s.getPhone() + "]: ");
            String phone = scanner.nextLine(); if (InputValidator.isNotBlank(phone)) s.setPhone(phone);

            System.out.print("Chuyên ngành [" + s.getMajor() + "]: ");
            String major = scanner.nextLine(); if (InputValidator.isNotBlank(major)) s.setMajor(major);

            System.out.print("Kỹ năng [" + s.getSkills() + "]: ");
            String skills = scanner.nextLine(); if (InputValidator.isNotBlank(skills)) s.setSkills(skills);

            System.out.print("Địa chỉ [" + s.getAddress() + "]: ");
            String addr = scanner.nextLine(); if (InputValidator.isNotBlank(addr)) s.setAddress(addr);

            studentController.updateMyProfile(currentUser, s);
            System.out.println("Cập nhật thông tin cá nhân thành công!");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void listActiveJobs() {
        try {
            printJobs(studentController.getActiveJobs());
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void searchJobs() {
        try {
            System.out.print("Từ khóa (tên việc làm/công ty): ");
            String kw = scanner.nextLine();

            List<JobCategory> cats = studentController.getAllCategories();
            System.out.println("Danh mục ngành nghề (0 = Tất cả):");
            for (JobCategory c : cats) {
                System.out.println("  " + c.getCategoryId() + ". " + c.getCategoryName());
            }
            int catId = readInt("Chọn ID ngành nghề: ");

            System.out.print("Địa điểm (bỏ trống nếu tất cả): ");
            String loc = scanner.nextLine();

            printJobs(studentController.searchActiveJobs(kw, catId > 0 ? catId : null, loc));
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void viewJobDetail() {
        int jobId = readInt("Nhập ID việc làm muốn xem chi tiết: ");
        try {
            Job j = studentController.getJobById(jobId);
            if (j == null) {
                System.out.println("Không tìm thấy việc làm có ID = " + jobId);
                return;
            }
            System.out.println("\n========================================");
            System.out.println("CHI TIẾT VIỆC LÀM #" + j.getJobId());
            System.out.println("========================================");
            System.out.println("Tiêu đề      : " + j.getJobTitle());
            System.out.println("Doanh nghiệp : " + j.getCompanyName());
            System.out.println("Ngành nghề   : " + j.getCategoryName());
            System.out.println("Mức lương    : " + InputValidator.formatCurrency(j.getSalary()));
            System.out.println("Địa điểm     : " + j.getLocation());
            System.out.println("Hình thức    : " + j.getJobType());
            System.out.println("Số lượng     : " + j.getQuantity());
            System.out.println("Ngày đăng    : " + InputValidator.formatDate(j.getPostedDate()));
            System.out.println("Hạn nộp      : " + InputValidator.formatDate(j.getDeadline()));
            System.out.println("Trạng thái   : " + j.getStatus());
            System.out.println("Mô tả        : " + j.getDescription());
            System.out.println("Yêu cầu      : " + j.getRequirements());
            System.out.println("========================================");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void applyForJob() {
        int jobId = readInt("Nhập ID việc làm muốn ứng tuyển: ");
        System.out.print("Nhập lời giới thiệu bản thân: ");
        String intro = scanner.nextLine();
        try {
            studentController.applyForJob(currentUser, jobId, intro);
            System.out.println("Nộp hồ sơ ứng tuyển thành công!");
        } catch (Exception e) {
            System.out.println("Không thể ứng tuyển: " + e.getMessage());
        }
    }

    private void viewApplicationHistory() {
        try {
            List<Application> list = studentController.getMyApplications(currentUser);
            if (list.isEmpty()) {
                System.out.println("Bạn chưa ứng tuyển công việc nào.");
                return;
            }
            System.out.printf("%-4s %-28s %-24s %-17s %-14s %-25s%n",
                    "ID", "Công việc", "Doanh nghiệp", "Ngày nộp", "Trạng thái", "Ghi chú");
            System.out.println("-".repeat(115));
            for (Application a : list) {
                System.out.printf("%-4d %-28s %-24s %-17s %-14s %-25s%n",
                        a.getApplicationId(),
                        InputValidator.truncate(a.getJobTitle(), 28),
                        InputValidator.truncate(a.getCompanyName(), 24),
                        InputValidator.formatDateTime(a.getAppliedDate()),
                        a.getStatus(),
                        InputValidator.truncate(a.getNote(), 25));
            }
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void sendSupportRequest() {
        System.out.println("\n--- GỬI YÊU CẦU HỖ TRỢ ---");
        System.out.print("Tiêu đề: ");
        String title = scanner.nextLine();
        System.out.print("Nội dung chi tiết: ");
        String content = scanner.nextLine();
        try {
            studentController.createSupportRequest(currentUser, title, content);
            System.out.println("Đã gửi yêu cầu hỗ trợ thành công!");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void viewSupportResponses() {
        try {
            List<SupportRequest> list = studentController.getMySupportRequests(currentUser);
            if (list.isEmpty()) {
                System.out.println("Bạn chưa gửi yêu cầu hỗ trợ nào.");
                return;
            }
            for (SupportRequest r : list) {
                System.out.println("----------------------------------------");
                System.out.println("ID #" + r.getRequestId() + " | " + r.getTitle() + " [" + r.getStatus() + "]");
                System.out.println("Ngày gửi  : " + InputValidator.formatDateTime(r.getCreatedAt()));
                System.out.println("Nội dung  : " + r.getContent());
                System.out.println("Phản hồi  : " + (r.getResponse() == null ? "(Chưa có phản hồi)" : r.getResponse()));
            }
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void changePassword() {
        System.out.println("\n--- ĐỔI MẬT KHẨU ---");
        System.out.print("Mật khẩu hiện tại: ");
        String oldPass = scanner.nextLine();
        System.out.print("Mật khẩu mới (>=6 ký tự): ");
        String newPass = scanner.nextLine();
        try {
            authController.changePassword(currentUser, oldPass, newPass);
            System.out.println("Đổi mật khẩu thành công.");
        } catch (Exception e) {
            System.out.println("Lỗi: " + e.getMessage());
        }
    }

    private void printJobs(List<Job> list) {
        if (list.isEmpty()) {
            System.out.println("Không tìm thấy việc làm phù hợp.");
            return;
        }
        System.out.printf("%-4s %-30s %-24s %-15s %-15s %-12s%n",
                "ID", "Tiêu đề", "Doanh nghiệp", "Mức lương", "Địa điểm", "Hạn nộp");
        System.out.println("-".repeat(104));
        for (Job j : list) {
            System.out.printf("%-4d %-30s %-24s %-15s %-15s %-12s%n",
                    j.getJobId(),
                    InputValidator.truncate(j.getJobTitle(), 30),
                    InputValidator.truncate(j.getCompanyName(), 24),
                    InputValidator.formatCurrency(j.getSalary()),
                    InputValidator.truncate(j.getLocation(), 15),
                    InputValidator.formatDate(j.getDeadline()));
        }
    }

    private int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return Integer.parseInt(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập một số nguyên hợp lệ!");
            }
        }
    }
}
