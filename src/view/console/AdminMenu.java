package view.console;

import controller.AdminController;
import controller.AuthController;
import model.*;
import util.InputValidator;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

/**
 * Giao diện Console dành cho Quản trị viên (ADMIN).
 */
public class AdminMenu {

    private final Scanner scanner;
    private final User currentUser;
    private final AdminController adminController = new AdminController();
    private final AuthController authController = new AuthController();

    public AdminMenu(Scanner scanner, User currentUser) {
        this.scanner = scanner;
        this.currentUser = currentUser;
    }

    public void show() {
        while (true) {
            System.out.println("\n========================================");
            System.out.println("MENU QUẢN TRỊ VIÊN");
            System.out.println("========================================");
            System.out.println("1. Quản lý sinh viên");
            System.out.println("2. Quản lý tài khoản");
            System.out.println("3. Quản lý doanh nghiệp");
            System.out.println("4. Quản lý ngành nghề");
            System.out.println("5. Quản lý việc làm");
            System.out.println("6. Quản lý hồ sơ ứng tuyển");
            System.out.println("7. Quản lý yêu cầu hỗ trợ");
            System.out.println("8. Thống kê");
            System.out.println("9. Đổi mật khẩu");
            System.out.println("0. Đăng xuất");
            System.out.println("========================================");
            int choice = readInt("Nhập lựa chọn: ");

            switch (choice) {
                case 1: menuStudents(); break;
                case 2: menuUsers(); break;
                case 3: menuCompanies(); break;
                case 4: menuCategories(); break;
                case 5: menuJobs(); break;
                case 6: menuApplications(); break;
                case 7: menuSupportRequests(); break;
                case 8: showStatistics(); break;
                case 9: changePassword(); break;
                case 0:
                    System.out.println("Đã đăng xuất khỏi tài khoản Quản trị viên.");
                    return;
                default:
                    System.out.println("Lựa chọn không hợp lệ!");
            }
        }
    }

    // ==================== 1. QUẢN LÝ SINH VIÊN ====================
    private void menuStudents() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ SINH VIÊN ---");
            System.out.println("1. Hiển thị danh sách sinh viên");
            System.out.println("2. Thêm sinh viên mới");
            System.out.println("3. Sửa thông tin sinh viên");
            System.out.println("4. Xóa sinh viên");
            System.out.println("5. Tìm kiếm sinh viên");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printStudents(adminController.getAllStudents(currentUser));
                        break;
                    case 2:
                        addStudent();
                        break;
                    case 3:
                        editStudent();
                        break;
                    case 4:
                        int delId = readInt("Nhập ID sinh viên cần xóa: ");
                        System.out.print("Xác nhận xóa sinh viên ID " + delId + "? (y/n): ");
                        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                            adminController.deleteStudent(currentUser, delId);
                            System.out.println("Đã xóa sinh viên thành công.");
                        }
                        break;
                    case 5:
                        System.out.print("Nhập từ khóa (Mã SV, tên, ngành, email): ");
                        printStudents(adminController.searchStudents(currentUser, scanner.nextLine()));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printStudents(List<Student> list) {
        if (list.isEmpty()) {
            System.out.println("Danh sách sinh viên trống.");
            return;
        }
        System.out.printf("%-4s %-12s %-24s %-6s %-22s %-12s %-22s%n",
                "ID", "Mã SV", "Họ và tên", "Giới", "Email", "SĐT", "Chuyên ngành");
        System.out.println("-".repeat(106));
        for (Student s : list) {
            System.out.printf("%-4d %-12s %-24s %-6s %-22s %-12s %-22s%n",
                    s.getStudentId(),
                    s.getStudentCode(),
                    InputValidator.truncate(s.getFullName(), 24),
                    s.getGender(),
                    InputValidator.truncate(s.getEmail(), 22),
                    s.getPhone(),
                    InputValidator.truncate(s.getMajor(), 22));
        }
    }

    private void addStudent() throws Exception {
        System.out.print("Tên đăng nhập: ");
        String username = scanner.nextLine();
        System.out.print("Mật khẩu (>=6 ký tự): ");
        String password = scanner.nextLine();
        Student s = inputStudentDetails(new Student(), true);
        adminController.addStudent(currentUser, username, password, s);
        System.out.println("Thêm sinh viên thành công!");
    }

    private void editStudent() throws Exception {
        int id = readInt("Nhập ID sinh viên cần sửa: ");
        Student existing = adminController.getStudentById(currentUser, id);
        System.out.println("Đang sửa sinh viên: " + existing.getFullName() + " (" + existing.getStudentCode() + ")");
        Student updated = inputStudentDetails(existing, false);
        adminController.updateStudent(currentUser, updated);
        System.out.println("Cập nhật thông tin sinh viên thành công!");
    }

    private Student inputStudentDetails(Student s, boolean isNew) {
        System.out.print("Mã sinh viên" + (isNew ? ": " : " [" + s.getStudentCode() + "]: "));
        String code = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(code)) s.setStudentCode(code);

        System.out.print("Họ và tên" + (isNew ? ": " : " [" + s.getFullName() + "]: "));
        String name = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(name)) s.setFullName(name);

        System.out.print("Giới tính (Nam/Nữ/Khác)" + (isNew ? ": " : " [" + s.getGender() + "]: "));
        String gender = scanner.nextLine().trim();
        if ("Nam".equals(gender) || "Nữ".equals(gender) || "Khác".equals(gender)) {
            s.setGender(gender);
        } else if (isNew) {
            s.setGender("Nam");
        }

        System.out.print("Ngày sinh (yyyy-MM-dd, bỏ trống để giữ nguyên): ");
        String dobStr = scanner.nextLine();
        if (InputValidator.isNotBlank(dobStr)) {
            LocalDate dob = InputValidator.parseDate(dobStr);
            if (dob != null) s.setDateOfBirth(dob);
        }

        System.out.print("Email" + (isNew ? ": " : " [" + s.getEmail() + "]: "));
        String email = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(email)) s.setEmail(email);

        System.out.print("Số điện thoại" + (isNew ? ": " : " [" + s.getPhone() + "]: "));
        String phone = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(phone)) s.setPhone(phone);

        System.out.print("Chuyên ngành" + (isNew ? ": " : " [" + s.getMajor() + "]: "));
        String major = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(major)) s.setMajor(major);

        System.out.print("Kỹ năng" + (isNew ? ": " : " [" + s.getSkills() + "]: "));
        String skills = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(skills)) s.setSkills(skills);

        System.out.print("Địa chỉ" + (isNew ? ": " : " [" + s.getAddress() + "]: "));
        String addr = scanner.nextLine();
        if (isNew || InputValidator.isNotBlank(addr)) s.setAddress(addr);
        return s;
    }

    // ==================== 2. QUẢN LÝ TÀI KHOẢN ====================
    private void menuUsers() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ TÀI KHOẢN ---");
            System.out.println("1. Hiển thị danh sách tài khoản");
            System.out.println("2. Khóa / Mở khóa tài khoản");
            System.out.println("3. Đặt lại mật khẩu cho sinh viên");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        List<User> users = adminController.getAllUsers(currentUser);
                        System.out.printf("%-6s %-20s %-10s %-14s %-18s%n",
                                "ID", "Tên đăng nhập", "Vai trò", "Trạng thái", "Ngày tạo");
                        System.out.println("-".repeat(72));
                        for (User u : users) {
                            System.out.printf("%-6d %-20s %-10s %-14s %-18s%n",
                                    u.getUserId(), u.getUsername(), u.getRole(),
                                    u.isStatus() ? "Hoạt động" : "Đã khóa",
                                    InputValidator.formatDateTime(u.getCreatedAt()));
                        }
                        break;
                    case 2:
                        int uid = readInt("Nhập userId cần thay đổi trạng thái: ");
                        int st = readInt("Chọn trạng thái (1 = Mở khóa, 0 = Khóa): ");
                        adminController.updateUserStatus(currentUser, uid, st == 1);
                        System.out.println("Cập nhật trạng thái tài khoản thành công.");
                        break;
                    case 3:
                        int rUid = readInt("Nhập userId cần đặt lại mật khẩu: ");
                        System.out.print("Nhập mật khẩu mới (>=6 ký tự): ");
                        String newPass = scanner.nextLine();
                        adminController.resetUserPassword(currentUser, rUid, newPass);
                        System.out.println("Đặt lại mật khẩu thành công.");
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    // ==================== 3. QUẢN LÝ DOANH NGHIỆP ====================
    private void menuCompanies() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ DOANH NGHIỆP ---");
            System.out.println("1. Hiển thị danh sách doanh nghiệp");
            System.out.println("2. Thêm doanh nghiệp");
            System.out.println("3. Sửa doanh nghiệp");
            System.out.println("4. Xóa doanh nghiệp");
            System.out.println("5. Tìm kiếm doanh nghiệp");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printCompanies(adminController.getAllCompanies());
                        break;
                    case 2:
                        Company nc = new Company();
                        System.out.print("Tên doanh nghiệp: "); nc.setCompanyName(scanner.nextLine());
                        System.out.print("Địa chỉ: "); nc.setAddress(scanner.nextLine());
                        System.out.print("Email: "); nc.setEmail(scanner.nextLine());
                        System.out.print("Số điện thoại: "); nc.setPhone(scanner.nextLine());
                        System.out.print("Mô tả: "); nc.setDescription(scanner.nextLine());
                        adminController.addCompany(currentUser, nc);
                        System.out.println("Thêm doanh nghiệp thành công.");
                        break;
                    case 3:
                        int cid = readInt("Nhập ID doanh nghiệp cần sửa: ");
                        Company ec = adminController.getCompanyById(cid);
                        if (ec == null) {
                            System.out.println("Không tìm thấy doanh nghiệp.");
                            break;
                        }
                        System.out.print("Tên [" + ec.getCompanyName() + "]: ");
                        String cn = scanner.nextLine(); if (InputValidator.isNotBlank(cn)) ec.setCompanyName(cn);
                        System.out.print("Địa chỉ [" + ec.getAddress() + "]: ");
                        String ca = scanner.nextLine(); if (InputValidator.isNotBlank(ca)) ec.setAddress(ca);
                        System.out.print("Email [" + ec.getEmail() + "]: ");
                        String ce = scanner.nextLine(); if (InputValidator.isNotBlank(ce)) ec.setEmail(ce);
                        System.out.print("SĐT [" + ec.getPhone() + "]: ");
                        String cp = scanner.nextLine(); if (InputValidator.isNotBlank(cp)) ec.setPhone(cp);
                        System.out.print("Mô tả [" + ec.getDescription() + "]: ");
                        String cd = scanner.nextLine(); if (InputValidator.isNotBlank(cd)) ec.setDescription(cd);
                        adminController.updateCompany(currentUser, ec);
                        System.out.println("Cập nhật doanh nghiệp thành công.");
                        break;
                    case 4:
                        int dcid = readInt("Nhập ID doanh nghiệp cần xóa: ");
                        System.out.print("Xác nhận xóa? (y/n): ");
                        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                            adminController.deleteCompany(currentUser, dcid);
                            System.out.println("Đã xóa doanh nghiệp.");
                        }
                        break;
                    case 5:
                        System.out.print("Nhập từ khóa: ");
                        printCompanies(adminController.searchCompanies(scanner.nextLine()));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printCompanies(List<Company> list) {
        if (list.isEmpty()) {
            System.out.println("Danh sách doanh nghiệp trống.");
            return;
        }
        System.out.printf("%-4s %-34s %-24s %-12s %-28s%n",
                "ID", "Tên doanh nghiệp", "Email", "SĐT", "Địa chỉ");
        System.out.println("-".repeat(106));
        for (Company c : list) {
            System.out.printf("%-4d %-34s %-24s %-12s %-28s%n",
                    c.getCompanyId(),
                    InputValidator.truncate(c.getCompanyName(), 34),
                    InputValidator.truncate(c.getEmail(), 24),
                    c.getPhone(),
                    InputValidator.truncate(c.getAddress(), 28));
        }
    }

    // ==================== 4. QUẢN LÝ NGÀNH NGHỀ ====================
    private void menuCategories() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ NGÀNH NGHỀ ---");
            System.out.println("1. Hiển thị danh sách ngành nghề");
            System.out.println("2. Thêm ngành nghề");
            System.out.println("3. Sửa ngành nghề");
            System.out.println("4. Xóa ngành nghề");
            System.out.println("5. Tìm kiếm ngành nghề");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printCategories(adminController.getAllCategories());
                        break;
                    case 2:
                        JobCategory ncat = new JobCategory();
                        System.out.print("Tên ngành nghề: "); ncat.setCategoryName(scanner.nextLine());
                        System.out.print("Mô tả: "); ncat.setDescription(scanner.nextLine());
                        adminController.addCategory(currentUser, ncat);
                        System.out.println("Thêm ngành nghề thành công.");
                        break;
                    case 3:
                        int catId = readInt("Nhập ID ngành nghề cần sửa: ");
                        JobCategory ecat = adminController.getCategoryById(catId);
                        if (ecat == null) {
                            System.out.println("Không tìm thấy ngành nghề.");
                            break;
                        }
                        System.out.print("Tên [" + ecat.getCategoryName() + "]: ");
                        String name = scanner.nextLine(); if (InputValidator.isNotBlank(name)) ecat.setCategoryName(name);
                        System.out.print("Mô tả [" + ecat.getDescription() + "]: ");
                        String desc = scanner.nextLine(); if (InputValidator.isNotBlank(desc)) ecat.setDescription(desc);
                        adminController.updateCategory(currentUser, ecat);
                        System.out.println("Cập nhật ngành nghề thành công.");
                        break;
                    case 4:
                        int dcatId = readInt("Nhập ID ngành nghề cần xóa: ");
                        System.out.print("Xác nhận xóa? (y/n): ");
                        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                            adminController.deleteCategory(currentUser, dcatId);
                            System.out.println("Đã xóa ngành nghề.");
                        }
                        break;
                    case 5:
                        System.out.print("Nhập từ khóa: ");
                        printCategories(adminController.searchCategories(scanner.nextLine()));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printCategories(List<JobCategory> list) {
        if (list.isEmpty()) {
            System.out.println("Danh sách ngành nghề trống.");
            return;
        }
        System.out.printf("%-4s %-28s %-60s%n", "ID", "Tên ngành nghề", "Mô tả");
        System.out.println("-".repeat(96));
        for (JobCategory cat : list) {
            System.out.printf("%-4d %-28s %-60s%n",
                    cat.getCategoryId(),
                    InputValidator.truncate(cat.getCategoryName(), 28),
                    InputValidator.truncate(cat.getDescription(), 60));
        }
    }

    // ==================== 5. QUẢN LÝ VIỆC LÀM ====================
    private void menuJobs() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ VIỆC LÀM ---");
            System.out.println("1. Hiển thị danh sách việc làm");
            System.out.println("2. Thêm việc làm mới");
            System.out.println("3. Sửa thông tin việc làm");
            System.out.println("4. Ngừng hiển thị / Đổi trạng thái công việc");
            System.out.println("5. Xóa việc làm");
            System.out.println("6. Tìm kiếm việc làm");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printJobs(adminController.getAllJobs());
                        break;
                    case 2:
                        printCompanies(adminController.getAllCompanies());
                        int compId = readInt("Chọn ID doanh nghiệp: ");
                        printCategories(adminController.getAllCategories());
                        int catId = readInt("Chọn ID ngành nghề: ");
                        Job nj = new Job();
                        nj.setCompanyId(compId);
                        nj.setCategoryId(catId);
                        System.out.print("Tiêu đề công việc: "); nj.setJobTitle(scanner.nextLine());
                        System.out.print("Mô tả: "); nj.setDescription(scanner.nextLine());
                        System.out.print("Yêu cầu: "); nj.setRequirements(scanner.nextLine());
                        nj.setSalary(readDecimal("Mức lương (VNĐ): "));
                        System.out.print("Địa điểm: "); nj.setLocation(scanner.nextLine());
                        System.out.print("Loại hình (Toàn thời gian/Bán thời gian/Thực tập/Remote): ");
                        nj.setJobType(scanner.nextLine());
                        nj.setQuantity(readInt("Số lượng tuyển: "));
                        nj.setPostedDate(LocalDate.now());
                        System.out.print("Hạn nộp hồ sơ (yyyy-MM-dd hoặc dd/MM/yyyy): ");
                        LocalDate dl = InputValidator.parseDate(scanner.nextLine());
                        if (dl == null) {
                            System.out.println("Ngày hết hạn không hợp lệ!");
                            break;
                        }
                        nj.setDeadline(dl);
                        nj.setStatus("Đang tuyển");
                        adminController.addJob(currentUser, nj);
                        System.out.println("Thêm việc làm thành công.");
                        break;
                    case 3:
                        int ejid = readInt("Nhập ID việc làm cần sửa: ");
                        Job ej = adminController.getJobById(ejid);
                        if (ej == null) {
                            System.out.println("Không tìm thấy việc làm.");
                            break;
                        }
                        System.out.print("Tiêu đề [" + ej.getJobTitle() + "]: ");
                        String jt = scanner.nextLine(); if (InputValidator.isNotBlank(jt)) ej.setJobTitle(jt);
                        System.out.print("Địa điểm [" + ej.getLocation() + "]: ");
                        String loc = scanner.nextLine(); if (InputValidator.isNotBlank(loc)) ej.setLocation(loc);
                        System.out.print("Mức lương [" + ej.getSalary() + "] (bỏ trống giữ nguyên): ");
                        String salStr = scanner.nextLine();
                        if (InputValidator.isNotBlank(salStr)) ej.setSalary(new BigDecimal(salStr.trim()));
                        System.out.print("Hạn nộp [" + ej.getDeadline() + "] (bỏ trống giữ nguyên): ");
                        String dlStr = scanner.nextLine();
                        if (InputValidator.isNotBlank(dlStr)) {
                            LocalDate ndl = InputValidator.parseDate(dlStr);
                            if (ndl != null) ej.setDeadline(ndl);
                        }
                        adminController.updateJob(currentUser, ej);
                        System.out.println("Cập nhật việc làm thành công.");
                        break;
                    case 4:
                        int sjid = readInt("Nhập ID việc làm: ");
                        System.out.println("Chọn trạng thái: 1. Đang tuyển | 2. Ngừng tuyển | 3. Hết hạn");
                        int stChoice = readInt("Chọn: ");
                        String newSt = stChoice == 1 ? "Đang tuyển" : (stChoice == 2 ? "Ngừng tuyển" : "Hết hạn");
                        adminController.updateJobStatus(currentUser, sjid, newSt);
                        System.out.println("Đã cập nhật trạng thái công việc thành: " + newSt);
                        break;
                    case 5:
                        int djid = readInt("Nhập ID việc làm cần xóa: ");
                        System.out.print("Xác nhận xóa? (y/n): ");
                        if ("y".equalsIgnoreCase(scanner.nextLine().trim())) {
                            adminController.deleteJob(currentUser, djid);
                            System.out.println("Đã xóa việc làm.");
                        }
                        break;
                    case 6:
                        System.out.print("Từ khóa (tên việc làm/công ty): ");
                        String kw = scanner.nextLine();
                        System.out.print("Địa điểm (bỏ trống nếu tất cả): ");
                        String fLoc = scanner.nextLine();
                        printJobs(adminController.searchJobs(kw, null, fLoc));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printJobs(List<Job> list) {
        if (list.isEmpty()) {
            System.out.println("Không có việc làm nào.");
            return;
        }
        System.out.printf("%-4s %-32s %-24s %-15s %-14s %-12s %-12s%n",
                "ID", "Tiêu đề", "Doanh nghiệp", "Mức lương", "Địa điểm", "Hạn nộp", "Trạng thái");
        System.out.println("-".repeat(118));
        for (Job j : list) {
            System.out.printf("%-4d %-32s %-24s %-15s %-14s %-12s %-12s%n",
                    j.getJobId(),
                    InputValidator.truncate(j.getJobTitle(), 32),
                    InputValidator.truncate(j.getCompanyName(), 24),
                    InputValidator.formatCurrency(j.getSalary()),
                    InputValidator.truncate(j.getLocation(), 14),
                    InputValidator.formatDate(j.getDeadline()),
                    j.getStatus());
        }
    }

    // ==================== 6. QUẢN LÝ HỒ SƠ ỨNG TUYỂN ====================
    private void menuApplications() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ HỒ SƠ ỨNG TUYỂN ---");
            System.out.println("1. Hiển thị danh sách hồ sơ ứng tuyển");
            System.out.println("2. Cập nhật trạng thái hồ sơ ứng tuyển");
            System.out.println("3. Tìm kiếm hồ sơ ứng tuyển");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printApplications(adminController.getAllApplications(currentUser));
                        break;
                    case 2:
                        int appId = readInt("Nhập ID hồ sơ ứng tuyển: ");
                        System.out.println("Trạng thái mới: 1. Chờ xử lý | 2. Đang xem xét | 3. Đã chấp nhận | 4. Đã từ chối");
                        int sc = readInt("Chọn: ");
                        String status = switch (sc) {
                            case 2 -> "Đang xem xét";
                            case 3 -> "Đã chấp nhận";
                            case 4 -> "Đã từ chối";
                            default -> "Chờ xử lý";
                        };
                        System.out.print("Ghi chú phản hồi: ");
                        String note = scanner.nextLine();
                        adminController.updateApplicationStatus(currentUser, appId, status, note);
                        System.out.println("Cập nhật trạng thái hồ sơ thành công.");
                        break;
                    case 3:
                        System.out.print("Nhập từ khóa (Mã SV, tên SV, việc làm): ");
                        printApplications(adminController.searchApplications(currentUser, scanner.nextLine(), null));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printApplications(List<Application> list) {
        if (list.isEmpty()) {
            System.out.println("Chưa có hồ sơ ứng tuyển nào.");
            return;
        }
        System.out.printf("%-4s %-11s %-22s %-28s %-17s %-14s%n",
                "ID", "Mã SV", "Sinh viên", "Công việc", "Ngày nộp", "Trạng thái");
        System.out.println("-".repeat(100));
        for (Application a : list) {
            System.out.printf("%-4d %-11s %-22s %-28s %-17s %-14s%n",
                    a.getApplicationId(),
                    a.getStudentCode(),
                    InputValidator.truncate(a.getStudentName(), 22),
                    InputValidator.truncate(a.getJobTitle(), 28),
                    InputValidator.formatDateTime(a.getAppliedDate()),
                    a.getStatus());
        }
    }

    // ==================== 7. QUẢN LÝ YÊU CẦU HỖ TRỢ ====================
    private void menuSupportRequests() {
        while (true) {
            System.out.println("\n--- QUẢN LÝ YÊU CẦU HỖ TRỢ ---");
            System.out.println("1. Hiển thị danh sách yêu cầu hỗ trợ");
            System.out.println("2. Phản hồi yêu cầu hỗ trợ");
            System.out.println("3. Tìm kiếm yêu cầu hỗ trợ");
            System.out.println("0. Quay lại");
            int c = readInt("Chọn: ");
            try {
                switch (c) {
                    case 1:
                        printSupportRequests(adminController.getAllSupportRequests(currentUser));
                        break;
                    case 2:
                        int rid = readInt("Nhập ID yêu cầu hỗ trợ: ");
                        System.out.print("Nội dung phản hồi: ");
                        String resp = scanner.nextLine();
                        System.out.println("Trạng thái: 1. Đang xử lý | 2. Đã giải quyết");
                        int st = readInt("Chọn: ");
                        String status = st == 1 ? "Đang xử lý" : "Đã giải quyết";
                        adminController.respondSupportRequest(currentUser, rid, resp, status);
                        System.out.println("Đã gửi phản hồi thành công.");
                        break;
                    case 3:
                        System.out.print("Nhập từ khóa: ");
                        printSupportRequests(adminController.searchSupportRequests(currentUser, scanner.nextLine(), null));
                        break;
                    case 0:
                        return;
                    default:
                        System.out.println("Lựa chọn không hợp lệ!");
                }
            } catch (Exception e) {
                System.out.println("Lỗi: " + e.getMessage());
            }
        }
    }

    private void printSupportRequests(List<SupportRequest> list) {
        if (list.isEmpty()) {
            System.out.println("Không có yêu cầu hỗ trợ nào.");
            return;
        }
        System.out.printf("%-4s %-11s %-20s %-30s %-17s %-14s%n",
                "ID", "Mã SV", "Sinh viên", "Tiêu đề", "Ngày gửi", "Trạng thái");
        System.out.println("-".repeat(100));
        for (SupportRequest r : list) {
            System.out.printf("%-4d %-11s %-20s %-30s %-17s %-14s%n",
                    r.getRequestId(),
                    r.getStudentCode(),
                    InputValidator.truncate(r.getStudentName(), 20),
                    InputValidator.truncate(r.getTitle(), 30),
                    InputValidator.formatDateTime(r.getCreatedAt()),
                    r.getStatus());
        }
    }

    // ==================== 8. THỐNG KÊ ====================
    private void showStatistics() {
        try {
            Map<String, Integer> stats = adminController.getStatistics(currentUser);
            System.out.println("\n========================================");
            System.out.println("THỐNG KÊ HỆ THỐNG");
            System.out.println("========================================");
            System.out.printf("%-32s: %d%n", "Tổng số sinh viên", stats.get("totalStudents"));
            System.out.printf("%-32s: %d%n", "Tổng số doanh nghiệp", stats.get("totalCompanies"));
            System.out.printf("%-32s: %d%n", "Tổng số công việc", stats.get("totalJobs"));
            System.out.printf("%-32s: %d%n", "Số công việc đang tuyển dụng", stats.get("activeJobs"));
            System.out.printf("%-32s: %d%n", "Tổng số hồ sơ ứng tuyển", stats.get("totalApplications"));
            System.out.printf("%-32s: %d%n", "Số hồ sơ đã chấp nhận", stats.get("acceptedApplications"));
            System.out.printf("%-32s: %d%n", "Số hồ sơ đã từ chối", stats.get("rejectedApplications"));
            System.out.printf("%-32s: %d%n", "Yêu cầu hỗ trợ chưa xử lý", stats.get("pendingSupportRequests"));
            System.out.println("========================================");
        } catch (Exception e) {
            System.out.println("Lỗi thống kê: " + e.getMessage());
        }
    }

    // ==================== 9. ĐỔI MẬT KHẨU ====================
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

    private BigDecimal readDecimal(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine();
            try {
                return new BigDecimal(line.trim());
            } catch (NumberFormatException e) {
                System.out.println("Vui lòng nhập một số hợp lệ!");
            }
        }
    }
}
