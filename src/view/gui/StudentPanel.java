package view.gui;

import controller.AdminController;
import model.Student;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel quản lý sinh viên dành cho Quản trị viên.
 */
public class StudentPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(22);

    public StudentPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Mã SV", "Họ và tên", "Giới tính", "Ngày sinh", "Email", "SĐT", "Chuyên ngành", "Tài khoản"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiStyle.styleTable(table);

        initUI();
        loadData(null);
    }

    private void initUI() {
        add(UiStyle.createHeaderPanel("QUẢN LÝ SINH VIÊN"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UiStyle.BG_WHITE);
        txtSearch.setFont(UiStyle.FONT_NORMAL);
        JButton btnSearch = UiStyle.createPrimaryButton("Tìm kiếm");
        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtSearch);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnAdd = UiStyle.createSuccessButton("Thêm");
        JButton btnEdit = UiStyle.createPrimaryButton("Sửa");
        JButton btnDelete = UiStyle.createDangerButton("Xóa");
        actionPanel.add(btnAdd);
        actionPanel.add(btnEdit);
        actionPanel.add(btnDelete);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.setBackground(UiStyle.BG_LIGHT_GRAY);
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData(null);
        });
        btnAdd.addActionListener(e -> showAddDialog());
        btnEdit.addActionListener(e -> showEditDialog());
        btnDelete.addActionListener(e -> deleteSelected());
    }

    public final void loadData(String keyword) {
        new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(keyword)) {
                    return adminController.searchStudents(adminUser, keyword);
                }
                return adminController.getAllStudents(adminUser);
            }

            @Override
            protected void done() {
                try {
                    List<Student> list = get();
                    tableModel.setRowCount(0);
                    for (Student s : list) {
                        tableModel.addRow(new Object[]{
                            s.getStudentId(), s.getStudentCode(), s.getFullName(), s.getGender(),
                            InputValidator.formatDate(s.getDateOfBirth()), s.getEmail(),
                            s.getPhone(), s.getMajor(), s.getUsername()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StudentPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showAddDialog() {
        JTextField txtUser = new JTextField(18);
        JPasswordField txtPass = new JPasswordField(18);
        JTextField txtCode = new JTextField(18);
        JTextField txtName = new JTextField(18);
        JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
        JTextField txtDob = new JTextField(18);
        JTextField txtEmail = new JTextField(18);
        JTextField txtPhone = new JTextField(18);
        JTextField txtMajor = new JTextField(18);
        JTextField txtSkills = new JTextField(18);
        JTextField txtAddr = new JTextField(18);

        JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
        panel.add(new JLabel("Tên đăng nhập (*):")); panel.add(txtUser);
        panel.add(new JLabel("Mật khẩu (*):")); panel.add(txtPass);
        panel.add(new JLabel("Mã sinh viên (*):")); panel.add(txtCode);
        panel.add(new JLabel("Họ và tên (*):")); panel.add(txtName);
        panel.add(new JLabel("Giới tính:")); panel.add(cboGender);
        panel.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); panel.add(txtDob);
        panel.add(new JLabel("Email (*):")); panel.add(txtEmail);
        panel.add(new JLabel("Số điện thoại (*):")); panel.add(txtPhone);
        panel.add(new JLabel("Chuyên ngành (*):")); panel.add(txtMajor);
        panel.add(new JLabel("Kỹ năng:")); panel.add(txtSkills);
        panel.add(new JLabel("Địa chỉ:")); panel.add(txtAddr);

        int res = JOptionPane.showConfirmDialog(this, panel, "Thêm sinh viên mới",
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        LocalDate dob = null;
        if (InputValidator.isNotBlank(txtDob.getText())) {
            dob = InputValidator.parseDate(txtDob.getText());
            if (dob == null) {
                UiStyle.showError(this, "Ngày sinh không đúng định dạng.");
                return;
            }
        }

        Student s = new Student();
        s.setStudentCode(txtCode.getText());
        s.setFullName(txtName.getText());
        s.setGender((String) cboGender.getSelectedItem());
        s.setDateOfBirth(dob);
        s.setEmail(txtEmail.getText());
        s.setPhone(txtPhone.getText());
        s.setMajor(txtMajor.getText());
        s.setSkills(txtSkills.getText());
        s.setAddress(txtAddr.getText());

        try {
            adminController.addStudent(adminUser, txtUser.getText(), new String(txtPass.getPassword()), s);
            UiStyle.showSuccess(this, "Thêm sinh viên thành công!");
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void showEditDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một sinh viên để sửa.");
            return;
        }
        int studentId = (int) tableModel.getValueAt(row, 0);
        try {
            Student s = adminController.getStudentById(adminUser, studentId);
            JTextField txtCode = new JTextField(s.getStudentCode(), 18);
            JTextField txtName = new JTextField(s.getFullName(), 18);
            JComboBox<String> cboGender = new JComboBox<>(new String[]{"Nam", "Nữ", "Khác"});
            cboGender.setSelectedItem(s.getGender());
            JTextField txtDob = new JTextField(InputValidator.formatDateIso(s.getDateOfBirth()), 18);
            JTextField txtEmail = new JTextField(s.getEmail(), 18);
            JTextField txtPhone = new JTextField(s.getPhone(), 18);
            JTextField txtMajor = new JTextField(s.getMajor(), 18);
            JTextField txtSkills = new JTextField(s.getSkills() == null ? "" : s.getSkills(), 18);
            JTextField txtAddr = new JTextField(s.getAddress() == null ? "" : s.getAddress(), 18);

            JPanel panel = new JPanel(new GridLayout(0, 2, 8, 6));
            panel.add(new JLabel("Mã sinh viên (*):")); panel.add(txtCode);
            panel.add(new JLabel("Họ và tên (*):")); panel.add(txtName);
            panel.add(new JLabel("Giới tính:")); panel.add(cboGender);
            panel.add(new JLabel("Ngày sinh (yyyy-MM-dd):")); panel.add(txtDob);
            panel.add(new JLabel("Email (*):")); panel.add(txtEmail);
            panel.add(new JLabel("Số điện thoại (*):")); panel.add(txtPhone);
            panel.add(new JLabel("Chuyên ngành (*):")); panel.add(txtMajor);
            panel.add(new JLabel("Kỹ năng:")); panel.add(txtSkills);
            panel.add(new JLabel("Địa chỉ:")); panel.add(txtAddr);

            int res = JOptionPane.showConfirmDialog(this, panel, "Cập nhật thông tin sinh viên",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            if (InputValidator.isNotBlank(txtDob.getText())) {
                LocalDate dob = InputValidator.parseDate(txtDob.getText());
                if (dob == null) {
                    UiStyle.showError(this, "Ngày sinh không đúng định dạng.");
                    return;
                }
                s.setDateOfBirth(dob);
            } else {
                s.setDateOfBirth(null);
            }
            s.setStudentCode(txtCode.getText());
            s.setFullName(txtName.getText());
            s.setGender((String) cboGender.getSelectedItem());
            s.setEmail(txtEmail.getText());
            s.setPhone(txtPhone.getText());
            s.setMajor(txtMajor.getText());
            s.setSkills(txtSkills.getText());
            s.setAddress(txtAddr.getText());

            adminController.updateStudent(adminUser, s);
            UiStyle.showSuccess(this, "Cập nhật thông tin sinh viên thành công!");
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một sinh viên để xóa.");
            return;
        }
        int studentId = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 2);
        if (!UiStyle.confirmDelete(this, "Bạn có chắc muốn xóa sinh viên '" + name + "'?")) {
            return;
        }
        try {
            adminController.deleteStudent(adminUser, studentId);
            UiStyle.showSuccess(this, "Đã xóa sinh viên thành công.");
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
