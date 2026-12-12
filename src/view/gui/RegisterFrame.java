package view.gui;

import controller.AuthController;
import model.Student;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.time.LocalDate;

/**
 * Cửa sổ đăng ký tài khoản sinh viên mới.
 */
public class RegisterFrame extends JFrame {

    private final AuthController authController = new AuthController();
    private final JTextField txtUsername = new JTextField(20);
    private final JPasswordField txtPassword = new JPasswordField(20);
    private final JTextField txtStudentCode = new JTextField(20);
    private final JTextField txtFullName = new JTextField(20);
    private final JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
    private final JTextField txtDob = new JTextField(20);
    private final JTextField txtEmail = new JTextField(20);
    private final JTextField txtPhone = new JTextField(20);
    private final JTextField txtMajor = new JTextField(20);
    private final JTextField txtSkills = new JTextField(20);
    private final JTextField txtAddress = new JTextField(20);

    public RegisterFrame(JFrame parent) {
        setTitle("Đăng ký tài khoản sinh viên");
        setIconImage(UiStyle.createAppIcon());
        setSize(480, 540);
        setLocationRelativeTo(parent);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setResizable(false);
        initUI();
    }

    private void initUI() {
        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(UiStyle.BG_WHITE);
        root.add(UiStyle.createHeaderPanel("ĐĂNG KÝ TÀI KHOẢN SINH VIÊN"), BorderLayout.NORTH);

        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(UiStyle.BG_WHITE);
        form.setBorder(new EmptyBorder(12, 24, 12, 24));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 6, 5, 6);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        addRow(form, gbc, 0, "Tên đăng nhập (*):", txtUsername);
        addRow(form, gbc, 1, "Mật khẩu (*):", txtPassword);
        addRow(form, gbc, 2, "Mã sinh viên (*):", txtStudentCode);
        addRow(form, gbc, 3, "Họ và tên (*):", txtFullName);
        addRow(form, gbc, 4, "Giới tính:", cboGender);
        addRow(form, gbc, 5, "Ngày sinh (yyyy-MM-dd):", txtDob);
        addRow(form, gbc, 6, "Email (*):", txtEmail);
        addRow(form, gbc, 7, "Số điện thoại (*):", txtPhone);
        addRow(form, gbc, 8, "Chuyên ngành (*):", txtMajor);
        addRow(form, gbc, 9, "Kỹ năng:", txtSkills);
        addRow(form, gbc, 10, "Địa chỉ:", txtAddress);

        root.add(new JScrollPane(form), BorderLayout.CENTER);

        JPanel actions = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 12));
        actions.setBackground(UiStyle.BG_LIGHT_GRAY);
        JButton btnSubmit = UiStyle.createSuccessButton("Đăng ký");
        JButton btnCancel = UiStyle.createSecondaryButton("Đóng");
        actions.add(btnSubmit);
        actions.add(btnCancel);
        root.add(actions, BorderLayout.SOUTH);

        setContentPane(root);

        btnSubmit.addActionListener(e -> submitRegister(btnSubmit));
        btnCancel.addActionListener(e -> dispose());
    }

    private void addRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        JLabel lbl = new JLabel(label);
        lbl.setFont(UiStyle.FONT_BOLD);
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.38;
        panel.add(lbl, gbc);
        comp.setFont(UiStyle.FONT_NORMAL);
        gbc.gridx = 1; gbc.gridy = row; gbc.weightx = 0.62;
        panel.add(comp, gbc);
    }

    private void submitRegister(JButton btnSubmit) {
        String dobText = txtDob.getText().trim();
        LocalDate dob = null;
        if (!dobText.isEmpty()) {
            dob = InputValidator.parseDate(dobText);
            if (dob == null) {
                UiStyle.showError(this, "Ngày sinh không đúng định dạng (yyyy-MM-dd hoặc dd/MM/yyyy).");
                return;
            }
        }

        Student student = new Student();
        student.setStudentCode(txtStudentCode.getText());
        student.setFullName(txtFullName.getText());
        student.setGender((String) cboGender.getSelectedItem());
        student.setDateOfBirth(dob);
        student.setEmail(txtEmail.getText());
        student.setPhone(txtPhone.getText());
        student.setMajor(txtMajor.getText());
        student.setSkills(txtSkills.getText());
        student.setAddress(txtAddress.getText());

        String username = txtUsername.getText();
        String password = new String(txtPassword.getPassword());
        btnSubmit.setEnabled(false);

        new SwingWorker<Void, Void>() {
            @Override
            protected Void doInBackground() throws Exception {
                authController.registerStudent(username, password, student);
                return null;
            }

            @Override
            protected void done() {
                btnSubmit.setEnabled(true);
                try {
                    get();
                    UiStyle.showSuccess(RegisterFrame.this, "Đăng ký tài khoản thành công! Bạn có thể đăng nhập ngay.");
                    dispose();
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(RegisterFrame.this, cause.getMessage());
                }
            }
        }.execute();
    }
}
