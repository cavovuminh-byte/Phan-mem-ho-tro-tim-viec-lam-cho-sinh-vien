package view.console;

import controller.AuthController;
import model.Student;
import model.User;
import util.InputValidator;

import java.time.LocalDate;
import java.util.Scanner;

/**
 * Giao diện Console cho màn hình đăng nhập và đăng ký tài khoản sinh viên.
 */
public class LoginMenu {

    private final Scanner scanner;
    private final AuthController authController = new AuthController();

    public LoginMenu(Scanner scanner) {
        this.scanner = scanner;
    }

    public void show() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("QUẢN LÝ HỖ TRỢ VÀ TÌM VIỆC LÀM");
            System.out.println("CHO SINH VIÊN");
            System.out.println("========================================");
            System.out.println("1. Đăng nhập");
            System.out.println("2. Đăng ký tài khoản sinh viên");
            System.out.println("0. Thoát chương trình");
            System.out.println("========================================");
            int choice = readInt("Nhập lựa chọn: ");

            switch (choice) {
                case 1:
                    handleLogin();
                    break;
                case 2:
                    handleRegister();
                    break;
                case 0:
                    System.out.println("Đã thoát chương trình. Tạm biệt!");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ. Vui lòng chọn lại!");
            }
        }
    }

    private void handleLogin() {
        System.out.println("\n--- ĐĂNG NHẬP HỆ THỐNG ---");
        System.out.print("Tên đăng nhập: ");
        String username = scanner.nextLine();
        System.out.print("Mật khẩu: ");
        String password = scanner.nextLine();

        try {
            User user = authController.login(username, password);
            System.out.println("Đăng nhập thành công! Xin chào " + user.getUsername() + " [" + user.getRole() + "].");
            if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                new AdminMenu(scanner, user).show();
            } else {
                new StudentMenu(scanner, user).show();
            }
        } catch (Exception e) {
            System.out.println("Đăng nhập thất bại: " + e.getMessage());
        }
    }

    private void handleRegister() {
        System.out.println("\n--- ĐĂNG KÝ TÀI KHOẢN SINH VIÊN ---");
        try {
            System.out.print("Tên đăng nhập (3-50 ký tự): ");
            String username = scanner.nextLine();
            System.out.print("Mật khẩu (tối thiểu 6 ký tự): ");
            String password = scanner.nextLine();
            System.out.print("Mã sinh viên (VD: SV20220099): ");
            String studentCode = scanner.nextLine();
            System.out.print("Họ và tên: ");
            String fullName = scanner.nextLine();
            System.out.print("Giới tính (Nam/Nữ/Khác): ");
            String gender = scanner.nextLine().trim();
            if (!"Nam".equals(gender) && !"Nữ".equals(gender) && !"Khác".equals(gender)) {
                gender = "Nam";
            }
            System.out.print("Ngày sinh (yyyy-MM-dd hoặc dd/MM/yyyy, bỏ trống nếu không nhập): ");
            String dobStr = scanner.nextLine();
            LocalDate dob = null;
            if (InputValidator.isNotBlank(dobStr)) {
                dob = InputValidator.parseDate(dobStr);
                if (dob == null) {
                    System.out.println("Ngày sinh không đúng định dạng. Đăng ký thất bại!");
                    return;
                }
            }
            System.out.print("Email: ");
            String email = scanner.nextLine();
            System.out.print("Số điện thoại: ");
            String phone = scanner.nextLine();
            System.out.print("Chuyên ngành: ");
            String major = scanner.nextLine();
            System.out.print("Kỹ năng (VD: Java, SQL): ");
            String skills = scanner.nextLine();
            System.out.print("Địa chỉ: ");
            String address = scanner.nextLine();

            Student student = new Student();
            student.setStudentCode(studentCode);
            student.setFullName(fullName);
            student.setGender(gender);
            student.setDateOfBirth(dob);
            student.setEmail(email);
            student.setPhone(phone);
            student.setMajor(major);
            student.setSkills(skills);
            student.setAddress(address);

            authController.registerStudent(username, password, student);
            System.out.println("Đăng ký thành công! Bạn có thể đăng nhập ngay bây giờ.");
        } catch (Exception e) {
            System.out.println("Lỗi đăng ký: " + e.getMessage());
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
