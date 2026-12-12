package view.gui;

import controller.AuthController;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Cửa sổ chính dành cho Quản trị viên (ADMIN).
 * Sử dụng Sidebar bên trái và CardLayout bên phải để chuyển đổi các chức năng.
 */
public class AdminFrame extends JFrame {

    private final User adminUser;
    private final AuthController authController = new AuthController();
    private final CardLayout cardLayout = new CardLayout();
    private final JPanel contentPanel = new JPanel(cardLayout);
    private final Map<String, JButton> navButtons = new LinkedHashMap<>();

    private final StatisticsPanel statisticsPanel;
    private final StudentPanel studentPanel;
    private final AccountPanel accountPanel;
    private final CompanyPanel companyPanel;
    private final CategoryPanel categoryPanel;
    private final JobPanel jobPanel;
    private final ApplicationPanel applicationPanel;
    private final SupportPanel supportPanel;

    public AdminFrame(User adminUser) {
        this.adminUser = adminUser;
        setTitle("Quản trị viên - Quản lý hỗ trợ và tìm việc làm cho sinh viên");
        setIconImage(UiStyle.createAppIcon());
        setSize(1200, 720);
        setMinimumSize(new Dimension(980, 620));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        statisticsPanel = new StatisticsPanel(adminUser);
        studentPanel = new StudentPanel(adminUser);
        accountPanel = new AccountPanel(adminUser);
        companyPanel = new CompanyPanel(adminUser);
        categoryPanel = new CategoryPanel(adminUser);
        jobPanel = new JobPanel(adminUser);
        applicationPanel = new ApplicationPanel(adminUser);
        supportPanel = new SupportPanel(adminUser);

        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());

        // Sidebar bên trái
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setPreferredSize(new Dimension(240, 0));
        sidebar.setBackground(UiStyle.SIDEBAR_BLUE);

        JPanel brand = new JPanel(new GridLayout(2, 1, 2, 4));
        brand.setBackground(UiStyle.PRIMARY_BLUE);
        brand.setBorder(new EmptyBorder(16, 16, 16, 16));
        JLabel lblApp = new JLabel("STUDENT JOB ADMIN");
        lblApp.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lblApp.setForeground(Color.WHITE);
        JLabel lblUser = new JLabel("Xin chào: " + adminUser.getUsername());
        lblUser.setFont(UiStyle.FONT_NORMAL);
        lblUser.setForeground(new Color(219, 234, 254));
        brand.add(lblApp);
        brand.add(lblUser);
        sidebar.add(brand, BorderLayout.NORTH);

        JPanel menuList = new JPanel(new GridLayout(0, 1, 0, 4));
        menuList.setBackground(UiStyle.SIDEBAR_BLUE);
        menuList.setBorder(new EmptyBorder(12, 10, 12, 10));

        addNavButton(menuList, "STATS", "Dashboard thống kê", () -> {
            statisticsPanel.loadData();
            switchCard("STATS");
        });
        addNavButton(menuList, "STUDENTS", "Quản lý sinh viên", () -> {
            studentPanel.loadData(null);
            switchCard("STUDENTS");
        });
        addNavButton(menuList, "ACCOUNTS", "Quản lý tài khoản", () -> {
            accountPanel.loadData();
            switchCard("ACCOUNTS");
        });
        addNavButton(menuList, "COMPANIES", "Quản lý doanh nghiệp", () -> {
            companyPanel.loadData(null);
            switchCard("COMPANIES");
        });
        addNavButton(menuList, "CATEGORIES", "Quản lý ngành nghề", () -> {
            categoryPanel.loadData(null);
            switchCard("CATEGORIES");
        });
        addNavButton(menuList, "JOBS", "Quản lý việc làm", () -> {
            jobPanel.loadData();
            switchCard("JOBS");
        });
        addNavButton(menuList, "APPLICATIONS", "Hồ sơ ứng tuyển", () -> {
            applicationPanel.loadData();
            switchCard("APPLICATIONS");
        });
        addNavButton(menuList, "SUPPORT", "Quản lý hỗ trợ", () -> {
            supportPanel.loadData();
            switchCard("SUPPORT");
        });

        JPanel menuWrapper = new JPanel(new BorderLayout());
        menuWrapper.setBackground(UiStyle.SIDEBAR_BLUE);
        menuWrapper.add(menuList, BorderLayout.NORTH);
        sidebar.add(menuWrapper, BorderLayout.CENTER);

        // Nút Đổi mật khẩu & Đăng xuất ở đáy sidebar
        JPanel bottomMenu = new JPanel(new GridLayout(2, 1, 0, 6));
        bottomMenu.setBackground(UiStyle.SIDEBAR_BLUE);
        bottomMenu.setBorder(new EmptyBorder(10, 10, 14, 10));
        JButton btnChangePass = UiStyle.createSidebarButton("Đổi mật khẩu", "PASSWORD", UiStyle.SIDEBAR_BLUE);
        JButton btnLogout = UiStyle.createSidebarButton("Đăng xuất", "LOGOUT", UiStyle.DANGER_RED);
        bottomMenu.add(btnChangePass);
        bottomMenu.add(btnLogout);
        sidebar.add(bottomMenu, BorderLayout.SOUTH);

        // Khu vực nội dung bên phải dùng CardLayout
        contentPanel.add(statisticsPanel, "STATS");
        contentPanel.add(studentPanel, "STUDENTS");
        contentPanel.add(accountPanel, "ACCOUNTS");
        contentPanel.add(companyPanel, "COMPANIES");
        contentPanel.add(categoryPanel, "CATEGORIES");
        contentPanel.add(jobPanel, "JOBS");
        contentPanel.add(applicationPanel, "APPLICATIONS");
        contentPanel.add(supportPanel, "SUPPORT");

        root.add(sidebar, BorderLayout.WEST);
        root.add(contentPanel, BorderLayout.CENTER);
        setContentPane(root);

        switchCard("STATS");

        btnChangePass.addActionListener(e -> showChangePasswordDialog());
        btnLogout.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });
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
            authController.changePassword(adminUser, new String(txtOld.getPassword()), new String(txtNew.getPassword()));
            UiStyle.showSuccess(this, "Đổi mật khẩu thành công!");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
