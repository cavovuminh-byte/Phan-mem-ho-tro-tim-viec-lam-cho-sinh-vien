package view.gui;

import controller.AuthController;
import controller.StudentController;
import model.*;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Cửa sổ chính dành cho Sinh viên (STUDENT).
 */
public class StudentFrame extends JFrame {

    private final User studentUser;
    private final StudentController studentController = new StudentController();
    private final AuthController authController = new AuthController();

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    // Thành phần màn hình thông tin cá nhân
    private final JTextField txtCode = new JTextField(22);
    private final JTextField txtFullName = new JTextField(22);
    private final JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtDob = new JTextField(22);
    private final JTextField txtEmail = new JTextField(22);
    private final JTextField txtPhone = new JTextField(22);
    private final JTextField txtMajor = new JTextField(22);
    private final JTextField txtSkills = new JTextField(22);
    private final JTextField txtAddress = new JTextField(22);
    private Student currentProfile;

    // Thành phần màn hình việc làm
    private DefaultTableModel jobTableModel;
    private JTable jobTable;
    private final JTextField txtJobKeyword = new JTextField(16);
    private final JComboBox<JobCategory> cboJobCategory = new JComboBox<>();
    private final JTextField txtJobLocation = new JTextField(12);

    // Thành phần màn hình lịch sử ứng tuyển
    private DefaultTableModel appTableModel;
    private JTable appTable;

    // Thành phần màn hình yêu cầu hỗ trợ
    private DefaultTableModel supportTableModel;
    private JTable supportTable;

    public StudentFrame(User studentUser) {
        this.studentUser = studentUser;
        setTitle("Sinh viên - Quản lý hỗ trợ và tìm việc làm");
        setIconImage(UiStyle.createAppIcon());
        setSize(1160, 700);
        setMinimumSize(new Dimension(940, 600));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        initUI();
        loadProfile();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(230, 0));
        sidebar.setBackground(UiStyle.SIDEBAR_BLUE);

        JPanel brand = new JPanel(new GridLayout(2, 1, 2, 4));
        brand.setBackground(UiStyle.PRIMARY_BLUE);
        brand.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel lblApp = new JLabel("CỔNG SINH VIÊN");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);
        JLabel lblUser = new JLabel("Tài khoản: " + studentUser.getUsername());
        lblUser.setFont(UiStyle.FONT_NORMAL);
        lblUser.setForeground(new Color(219, 234, 254));
        brand.add(lblApp);
        brand.add(lblUser);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menuList = new JPanel(new GridLayout(0, 1, 0, 4));
        menuList.setBackground(UiStyle.SIDEBAR_BLUE);
        menuList.setBorder(new EmptyBorder(12, 10, 12, 10));

        addNavButton(menuList, "HOME", "Trang chủ", () -> switchCard("HOME"));
        addNavButton(menuList, "PROFILE", "Thông tin cá nhân", () -> {
            loadProfile();
            switchCard("PROFILE");
        });
        addNavButton(menuList, "JOBS", "Danh sách việc làm", () -> {
            loadCategoriesFilter();
            loadJobs();
            switchCard("JOBS");
        });
        addNavButton(menuList, "SEARCH", "Tìm kiếm việc làm", () -> {
            loadCategoriesFilter();
            loadJobs();
            switchCard("JOBS");
            txtJobKeyword.requestFocusInWindow();
        });
        addNavButton(menuList, "APPLICATIONS", "Lịch sử ứng tuyển", () -> {
            loadApplications();
            switchCard("APPLICATIONS");
        });
        addNavButton(menuList, "SUPPORT", "Yêu cầu hỗ trợ", () -> {
            loadSupportRequests();
            switchCard("SUPPORT");
        });

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setBackground(UiStyle.SIDEBAR_BLUE);
        menuWrapper.add(menuList, BorderLayout.NORTH);
        sidebar.add(menuWrapper, BorderLayout.CENTER);

        JPanel bottomMenu = new JPanel(new GridLayout(2, 1, 0, 6));
        bottomMenu.setBackground(UiStyle.SIDEBAR_BLUE);
        bottomMenu.setBorder(new EmptyBorder(10, 10, 14, 10));
        JButton btnChangePass = UiStyle.createSidebarButton("Đổi mật khẩu", "PASSWORD", UiStyle.SIDEBAR_BLUE);
        JButton btnLogout = UiStyle.createSidebarButton("Đăng xuất", "LOGOUT", UiStyle.DANGER_RED);
        bottomMenu.add(btnChangePass);
        bottomMenu.add(btnLogout);
        sidebar.add(bottomMenu, BorderLayout.SOUTH);

        // Các màn hình CardLayout
        contentPanel.add(buildHomePanel(), "HOME");
        contentPanel.add(buildProfilePanel(), "PROFILE");
        contentPanel.add(buildJobsPanel(), "JOBS");
        contentPanel.add(buildApplicationsPanel(), "APPLICATIONS");
        contentPanel.add(buildSupportPanel(), "SUPPORT");

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);
        switchCard("HOME");

        btnChangePass.addActionListener(e -> showChangePasswordDialog());
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
    }

    private JPanel buildHomePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG_LIGHT_GRAY);
        panel.add(UiStyle.createHeaderPanel("TRANG CHỦ SINH VIÊN"), BorderLayout.NORTH);

        JPanel card = new JPanel(new GridLayout(0, 1, 10, 10));
        card.setBackground(UiStyle.BG_WHITE);
        card.setBorder(new EmptyBorder(24, 24, 24, 24));
        JLabel lblWelcome = new JLabel("Chào mừng bạn đến với Hệ thống Hỗ trợ & Tìm việc làm cho Sinh viên!");
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 17));
        lblWelcome.setForeground(UiStyle.PRIMARY_BLUE);

        card.add(lblWelcome);
        card.add(new JLabel("• Cập nhật đầy đủ hồ sơ cá nhân và kỹ năng để tăng cơ hội được tuyển dụng."));
        card.add(new JLabel("• Tìm kiếm việc làm theo tên công việc, ngành nghề và địa điểm."));
        card.add(new JLabel("• Nộp hồ sơ ứng tuyển trực tiếp và theo dõi trạng thái xử lý theo thời gian thực."));
        card.add(new JLabel("• Gửi yêu cầu hỗ trợ tư vấn CV, phỏng vấn cho Quản trị viên."));

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UiStyle.BG_LIGHT_GRAY);
        wrap.setBorder(new EmptyBorder(20, 20, 20, 20));
        wrap.add(card, BorderLayout.NORTH);
        panel.add(wrap, BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildProfilePanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG_LIGHT_GRAY);
        panel.add(UiStyle.createHeaderPanel("THÔNG TIN CÁ NHÂN"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiStyle.BG_WHITE);
        form.setBorder(new EmptyBorder(20, 30, 20, 30));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 8, 6, 8);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        txtCode.setEditable(false);
        txtCode.setBackground(UiStyle.BG_LIGHT_GRAY);

        addProfileRow(form, gbc, 0, "Mã sinh viên:", txtCode);
        addProfileRow(form, gbc, 1, "Họ và tên (*):", txtFullName);
        addProfileRow(form, gbc, 2, "Giới tính:", cboGender);
        addProfileRow(form, gbc, 3, "Ngày sinh (yyyy-MM-dd):", txtDob);
        addProfileRow(form, gbc, 4, "Email (*):", txtEmail);
        addProfileRow(form, gbc, 5, "Số điện thoại (*):", txtPhone);
        addProfileRow(form, gbc, 6, "Chuyên ngành (*):", txtMajor);
        addProfileRow(form, gbc, 7, "Kỹ năng:", txtSkills);
        addProfileRow(form, gbc, 8, "Địa chỉ:", txtAddress);

        JPanel btnRow = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        btnRow.setBackground(UiStyle.BG_WHITE);
        JButton btnReload = UiStyle.createSecondaryButton("Làm mới");
        JButton btnSave = UiStyle.createPrimaryButton("Lưu thay đổi");
        btnRow.add(btnReload);
        btnRow.add(btnSave);
        gbc.gridx = 1; gbc.gridy = 9;
        form.add(btnRow, gbc);

        JPanel wrap = new JPanel(new BorderLayout());
        wrap.setBackground(UiStyle.BG_LIGHT_GRAY);
        wrap.setBorder(new EmptyBorder(16, 16, 16, 16));
        wrap.add(form, BorderLayout.NORTH);
        panel.add(new JScrollPane(wrap), BorderLayout.CENTER);

        btnReload.addActionListener(e -> loadProfile());
        btnSave.addActionListener(e -> saveProfile());
        return panel;
    }

    private void addProfileRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UiStyle.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.25;
        panel.add(lbl, gbc);
        comp.setFont(UiStyle.FONT_NORMAL);
        gbc.gridx = 1; gbc.weightx = 0.75;
        panel.add(comp, gbc);
    }

    private JPanel buildJobsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG_LIGHT_GRAY);
        panel.add(UiStyle.createHeaderPanel("DANH SÁCH & TÌM KIẾM VIỆC LÀM"), BorderLayout.NORTH);

        String[] cols = {"ID", "Tiêu đề", "Doanh nghiệp", "Ngành nghề", "Mức lương", "Địa điểm", "Hình thức", "Hạn nộp"};
        jobTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        jobTable = new JTable(jobTableModel);
        UiStyle.styleTable(jobTable);

        JPanel toolbar = new JPanel(new BorderLayout(8, 8));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(10, 12, 10, 12));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 6, 0));
        searchPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnSearch = UiStyle.createPrimaryButton("Tìm kiếm");
        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtJobKeyword);
        searchPanel.add(new JLabel("Ngành:"));
        searchPanel.add(cboJobCategory);
        searchPanel.add(new JLabel("Địa điểm:"));
        searchPanel.add(txtJobLocation);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 6, 0));
        actionPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnDetail = UiStyle.createSecondaryButton("Xem chi tiết");
        JButton btnApply = UiStyle.createSuccessButton("Ứng tuyển");
        actionPanel.add(btnDetail);
        actionPanel.add(btnApply);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(jobTable), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadJobs());
        txtJobKeyword.addActionListener(e -> loadJobs());
        btnRefresh.addActionListener(e -> {
            txtJobKeyword.setText("");
            txtJobLocation.setText("");
            if (cboJobCategory.getItemCount() > 0) cboJobCategory.setSelectedIndex(0);
            loadJobs();
        });
        btnDetail.addActionListener(e -> showJobDetailDialog());
        btnApply.addActionListener(e -> showApplyDialog());
        return panel;
    }

    private JPanel buildApplicationsPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG_LIGHT_GRAY);
        JPanel header = UiStyle.createHeaderPanel("LỊCH SỬ ỨNG TUYỂN CỦA TÔI");
        JButton btnRefresh = UiStyle.createPrimaryButton("Làm mới");
        btnRefresh.addActionListener(e -> loadApplications());
        header.add(btnRefresh, BorderLayout.EAST);
        panel.add(header, BorderLayout.NORTH);

        String[] cols = {"ID", "Công việc", "Doanh nghiệp", "Ngày nộp", "Trạng thái", "Ghi chú từ Admin"};
        appTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        appTable = new JTable(appTableModel);
        UiStyle.styleTable(appTable);
        panel.add(new JScrollPane(appTable), BorderLayout.CENTER);
        return panel;
    }

    private JPanel buildSupportPanel() {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(UiStyle.BG_LIGHT_GRAY);
        panel.add(UiStyle.createHeaderPanel("YÊU CẦU HỖ TRỢ TÌM VIỆC"), BorderLayout.NORTH);

        String[] cols = {"ID", "Tiêu đề", "Nội dung", "Phản hồi từ Admin", "Ngày gửi", "Trạng thái"};
        supportTableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        supportTable = new JTable(supportTableModel);
        UiStyle.styleTable(supportTable);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 8));
        toolbar.setBackground(UiStyle.BG_WHITE);
        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        JButton btnViewResp = UiStyle.createPrimaryButton("Xem chi tiết phản hồi");
        JButton btnSend = UiStyle.createSuccessButton("Gửi yêu cầu mới");
        toolbar.add(btnRefresh);
        toolbar.add(btnViewResp);
        toolbar.add(btnSend);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(supportTable), BorderLayout.CENTER);
        panel.add(center, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadSupportRequests());
        btnSend.addActionListener(e -> showNewSupportDialog());
        btnViewResp.addActionListener(e -> showSupportDetailDialog());
        return panel;
    }

    // ==================== TẢI & XỬ LÝ DỮ LIỆU ====================

    private void loadProfile() {
        new SwingWorker<Student, Void>() {
            @Override
            protected Student doInBackground() throws Exception {
                return studentController.getMyProfile(studentUser);
            }

            @Override
            protected void done() {
                try {
                    currentProfile = get();
                    txtCode.setText(currentProfile.getStudentCode());
                    txtFullName.setText(currentProfile.getFullName());
                    cboGender.setSelectedItem(currentProfile.getGender());
                    txtDob.setText(InputValidator.formatDateIso(currentProfile.getDateOfBirth()));
                    txtEmail.setText(currentProfile.getEmail());
                    txtPhone.setText(currentProfile.getPhone());
                    txtMajor.setText(currentProfile.getMajor());
                    txtSkills.setText(currentProfile.getSkills() == null ? "" : currentProfile.getSkills());
                    txtAddress.setText(currentProfile.getAddress() == null ? "" : currentProfile.getAddress());
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StudentFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void saveProfile() {
        if (currentProfile == null) return;
        LocalDate dob = null;
        if (InputValidator.isNotBlank(txtDob.getText())) {
            dob = InputValidator.parseDate(txtDob.getText());
            if (dob == null) {
                UiStyle.showError(this, "Ngày sinh không đúng định dạng (yyyy-MM-dd hoặc dd/MM/yyyy).");
                return;
            }
        }
        currentProfile.setFullName(txtFullName.getText());
        currentProfile.setGender((String) cboGender.getSelectedItem());
        currentProfile.setDateOfBirth(dob);
        currentProfile.setEmail(txtEmail.getText());
        currentProfile.setPhone(txtPhone.getText());
        currentProfile.setMajor(txtMajor.getText());
        currentProfile.setSkills(txtSkills.getText());
        currentProfile.setAddress(txtAddress.getText());

        try {
            studentController.updateMyProfile(studentUser, currentProfile);
            UiStyle.showSuccess(this, "Cập nhật thông tin cá nhân thành công!");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void loadCategoriesFilter() {
        new SwingWorker<List<JobCategory>, Void>() {
            @Override
            protected List<JobCategory> doInBackground() throws Exception {
                return studentController.getAllCategories();
            }

            @Override
            protected void done() {
                try {
                    cboJobCategory.removeAllItems();
                    cboJobCategory.addItem(new JobCategory(0, "-- Tất cả ngành --", ""));
                    for (JobCategory c : get()) {
                        cboJobCategory.addItem(c);
                    }
                } catch (Exception ignored) {
                }
            }
        }.execute();
    }

    private void loadJobs() {
        String kw = txtJobKeyword.getText();
        String loc = txtJobLocation.getText();
        JobCategory selectedCat = (JobCategory) cboJobCategory.getSelectedItem();
        Integer catId = (selectedCat != null && selectedCat.getCategoryId() > 0) ? selectedCat.getCategoryId() : null;

        new SwingWorker<List<Job>, Void>() {
            @Override
            protected List<Job> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(kw) || InputValidator.isNotBlank(loc) || catId != null) {
                    return studentController.searchActiveJobs(kw, catId, loc);
                }
                return studentController.getActiveJobs();
            }

            @Override
            protected void done() {
                try {
                    jobTableModel.setRowCount(0);
                    for (Job j : get()) {
                        jobTableModel.addRow(new Object[]{
                            j.getJobId(), j.getJobTitle(), j.getCompanyName(), j.getCategoryName(),
                            InputValidator.formatCurrency(j.getSalary()), j.getLocation(),
                            j.getJobType(), InputValidator.formatDate(j.getDeadline())
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StudentFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showJobDetailDialog() {
        int row = jobTable.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một công việc để xem chi tiết.");
            return;
        }
        int jobId = (int) jobTableModel.getValueAt(row, 0);
        try {
            Job j = studentController.getJobById(jobId);
            if (j == null) return;
            JTextArea area = new JTextArea(
                    "Tiêu đề: " + j.getJobTitle() + "\n" +
                    "Doanh nghiệp: " + j.getCompanyName() + "\n" +
                    "Ngành nghề: " + j.getCategoryName() + "\n" +
                    "Mức lương: " + InputValidator.formatCurrency(j.getSalary()) + "\n" +
                    "Địa điểm: " + j.getLocation() + " (" + j.getJobType() + ")\n" +
                    "Số lượng: " + j.getQuantity() + " | Hạn nộp: " + InputValidator.formatDate(j.getDeadline()) + "\n\n" +
                    "MÔ TẢ CÔNG VIỆC:\n" + j.getDescription() + "\n\n" +
                    "YÊU CẦU:\n" + j.getRequirements(), 14, 42);
            area.setEditable(false);
            area.setLineWrap(true);
            area.setWrapStyleWord(true);
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Chi tiết công việc #" + j.getJobId(), JOptionPane.INFORMATION_MESSAGE);
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void showApplyDialog() {
        int row = jobTable.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một công việc để ứng tuyển.");
            return;
        }
        int jobId = (int) jobTableModel.getValueAt(row, 0);
        String jobTitle = (String) jobTableModel.getValueAt(row, 1);

        JTextArea txtIntro = new JTextArea(5, 32);
        txtIntro.setLineWrap(true);
        txtIntro.setWrapStyleWord(true);
        JPanel panel = new JPanel(new BorderLayout(6, 6));
        panel.add(new JLabel("Ứng tuyển vị trí: " + jobTitle), BorderLayout.NORTH);
        panel.add(new JScrollPane(txtIntro), BorderLayout.CENTER);
        panel.add(new JLabel("Nhập lời giới thiệu bản thân và kinh nghiệm của bạn:"), BorderLayout.SOUTH);

        int res = JOptionPane.showConfirmDialog(this, panel, "Nộp hồ sơ ứng tuyển",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            studentController.applyForJob(studentUser, jobId, txtIntro.getText());
            UiStyle.showSuccess(this, "Nộp hồ sơ ứng tuyển thành công!");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void loadApplications() {
        new SwingWorker<List<Application>, Void>() {
            @Override
            protected List<Application> doInBackground() throws Exception {
                return studentController.getMyApplications(studentUser);
            }

            @Override
            protected void done() {
                try {
                    appTableModel.setRowCount(0);
                    for (Application a : get()) {
                        appTableModel.addRow(new Object[]{
                            a.getApplicationId(), a.getJobTitle(), a.getCompanyName(),
                            InputValidator.formatDateTime(a.getAppliedDate()),
                            a.getStatus(), a.getNote() == null ? "" : a.getNote()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StudentFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void loadSupportRequests() {
        new SwingWorker<List<SupportRequest>, Void>() {
            @Override
            protected List<SupportRequest> doInBackground() throws Exception {
                return studentController.getMySupportRequests(studentUser);
            }

            @Override
            protected void done() {
                try {
                    supportTableModel.setRowCount(0);
                    for (SupportRequest r : get()) {
                        supportTableModel.addRow(new Object[]{
                            r.getRequestId(), r.getTitle(), r.getContent(),
                            r.getResponse() == null ? "(Chưa có phản hồi)" : r.getResponse(),
                            InputValidator.formatDateTime(r.getCreatedAt()),
                            r.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StudentFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showNewSupportDialog() {
        JTextField txtTitle = new JTextField(28);
        JTextArea txtContent = new JTextArea(6, 28);
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setFont(UiStyle.FONT_NORMAL);
        JScrollPane contentScroll = new JScrollPane(txtContent);
        contentScroll.setPreferredSize(new Dimension(360, 130));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(480, 200));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; panel.add(new JLabel("Tiêu đề (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(txtTitle, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.weighty = 0.0; panel.add(new JLabel("Nội dung (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; panel.add(contentScroll, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Gửi yêu cầu hỗ trợ",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            studentController.createSupportRequest(studentUser, txtTitle.getText(), txtContent.getText());
            UiStyle.showSuccess(this, "Đã gửi yêu cầu hỗ trợ thành công!");
            loadSupportRequests();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void showSupportDetailDialog() {
        int row = supportTable.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một yêu cầu để xem chi tiết.");
            return;
        }
        String title = (String) supportTableModel.getValueAt(row, 1);
        String content = (String) supportTableModel.getValueAt(row, 2);
        String response = (String) supportTableModel.getValueAt(row, 3);
        String status = (String) supportTableModel.getValueAt(row, 5);

        JTextArea area = new JTextArea(
                "Tiêu đề: " + title + "\n" +
                "Trạng thái: " + status + "\n\n" +
                "NỘI DUNG YÊU CẦU:\n" + content + "\n\n" +
                "PHẢN HỒI TỪ QUẢN TRỊ VIÊN:\n" + response, 12, 38);
        area.setEditable(false);
        area.setLineWrap(true);
        area.setWrapStyleWord(true);
        JOptionPane.showMessageDialog(this, new JScrollPane(area), "Chi tiết yêu cầu hỗ trợ", JOptionPane.INFORMATION_MESSAGE);
    }

    private void addNavButton(JPanel container, String key, String label, Runnable action) {
        JButton btn = UiStyle.createSidebarButton(label, key, UiStyle.SIDEBAR_BLUE);
        btn.addActionListener(e -> action.run());
        navButtons.put(key, btn);
        container.add(btn);
    }

    private void switchCard(String key) {
        cardLayout.show(contentPanel, key);
        for (Map.Entry<String, JButton> entry : navButtons.entrySet()) {
            boolean isActive = entry.getKey().equals(key);
            entry.getValue().setBackground(isActive ? UiStyle.SIDEBAR_ACTIVE : UiStyle.SIDEBAR_BLUE);
            entry.getValue().repaint();
        }
    }

    private void showChangePasswordDialog() {
        JPasswordField txtOld = new JPasswordField(18);
        JPasswordField txtNew = new JPasswordField(18);
        JPanel panel = new JPanel(new GridLayout(2, 2, 8, 8));
        panel.add(new JLabel("Mật khẩu hiện tại:")); panel.add(txtOld);
        panel.add(new JLabel("Mật khẩu mới (>=6 ký tự):")); panel.add(txtNew);

        int res = JOptionPane.showConfirmDialog(this, panel, "Đổi mật khẩu",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            authController.changePassword(studentUser, new String(txtOld.getPassword()), new String(txtNew.getPassword()));
            UiStyle.showSuccess(this, "Đổi mật khẩu thành công!");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
