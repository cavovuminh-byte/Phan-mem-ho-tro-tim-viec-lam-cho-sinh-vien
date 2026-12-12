package view.gui;

import controller.AuthController;
import model.User;
import util.DBConnection;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

/**
 * Cửa sổ đăng nhập hệ thống (Java Swing) - giao diện hiện đại.
 */
public class LoginFrame extends JFrame {

    private final AuthController authController = new AuthController();
    private JTextField txtUsername;
    private JPasswordField txtPassword;
    private JButton btnLogin;
    private JButton btnRegister;
    private JButton btnExit;

    public LoginFrame() {
        setTitle("Đăng nhập - Quản lý hỗ trợ và tìm việc làm cho sinh viên");
        setIconImage(UiStyle.createAppIcon());
        setSize(500, 420);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(UiStyle.BG_LIGHT_GRAY);

        // Banner tiêu đề phía trên
        JPanel topPanel = new JPanel(new GridLayout(2, 1, 0, 4)) {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                GradientPaint gp = new GradientPaint(0, 0, UiStyle.SIDEBAR_BLUE, getWidth(), getHeight(), UiStyle.ACCENT_BLUE);
                g2.setPaint(gp);
                g2.fillRect(0, 0, getWidth(), getHeight());
            }
        };
        topPanel.setBorder(new EmptyBorder(24, 24, 24, 24));
        JLabel lblTitle = new JLabel("QUẢN LÝ HỖ TRỢ & TÌM VIỆC LÀM", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 20));
        lblTitle.setForeground(Color.WHITE);
        JLabel lblSub = new JLabel("Hệ thống kết nối việc làm dành cho Sinh viên", SwingConstants.CENTER);
        lblSub.setFont(UiStyle.FONT_NORMAL);
        lblSub.setForeground(new Color(219, 234, 254));
        topPanel.add(lblTitle);
        topPanel.add(lblSub);
        mainPanel.add(topPanel, BorderLayout.NORTH);

        // Card form đăng nhập ở giữa
        JPanel centerWrap = new JPanel(new BorderLayout());
        centerWrap.setBackground(UiStyle.BG_LIGHT_GRAY);
        centerWrap.setBorder(new EmptyBorder(20, 28, 12, 28));

        JPanel card = UiStyle.createCardPanel();
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBackground(UiStyle.BG_WHITE);
        formPanel.setBorder(new EmptyBorder(10, 14, 10, 14));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 4, 8, 4);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.weightx = 1.0;

        JLabel lblUser = new JLabel("Tên đăng nhập");
        lblUser.setFont(UiStyle.FONT_BOLD);
        lblUser.setForeground(UiStyle.TEXT_DARK);
        gbc.gridx = 0; gbc.gridy = 0;
        formPanel.add(lblUser, gbc);

        txtUsername = new JTextField(22);
        UiStyle.styleInput(txtUsername);
        gbc.gridy = 1;
        formPanel.add(txtUsername, gbc);

        JLabel lblPass = new JLabel("Mật khẩu");
        lblPass.setFont(UiStyle.FONT_BOLD);
        lblPass.setForeground(UiStyle.TEXT_DARK);
        gbc.gridy = 2;
        formPanel.add(lblPass, gbc);

        txtPassword = new JPasswordField(22);
        UiStyle.styleInput(txtPassword);
        gbc.gridy = 3;
        formPanel.add(txtPassword, gbc);

        card.add(formPanel, BorderLayout.CENTER);
        centerWrap.add(card, BorderLayout.CENTER);
        mainPanel.add(centerWrap, BorderLayout.CENTER);

        // Thanh nút thao tác
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 16));
        btnPanel.setBackground(UiStyle.BG_LIGHT_GRAY);

        btnLogin = UiStyle.createPrimaryButton("Đăng nhập");
        btnRegister = UiStyle.createSuccessButton("Đăng ký SV");
        btnExit = UiStyle.createSecondaryButton("Thoát");

        btnPanel.add(btnLogin);
        btnPanel.add(btnRegister);
        btnPanel.add(btnExit);
        mainPanel.add(btnPanel, BorderLayout.SOUTH);

        setContentPane(mainPanel);

        // Sự kiện
        btnLogin.addActionListener(e -> performLogin());
        txtPassword.addActionListener(e -> performLogin());
        btnRegister.addActionListener(e -> new RegisterFrame(this).setVisible(true));
        btnExit.addActionListener(e -> System.exit(0));
    }

    private void performLogin() {
        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        btnLogin.setEnabled(false);

        new SwingWorker<User, Void>() {
            @Override
            protected User doInBackground() throws Exception {
                String dbCheck = DBConnection.testConnection();
                if (!dbCheck.startsWith("OK:")) {
                    throw new Exception(dbCheck);
                }
                return authController.login(username, password);
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);
                try {
                    User user = get();
                    dispose();
                    if ("ADMIN".equalsIgnoreCase(user.getRole())) {
                        new AdminFrame(user).setVisible(true);
                    } else {
                        new StudentFrame(user).setVisible(true);
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(LoginFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }
}
