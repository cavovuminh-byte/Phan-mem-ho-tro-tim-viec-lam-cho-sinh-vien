package view.gui;

import controller.AdminController;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel quản lý tài khoản người dùng (khóa/mở khóa, đặt lại mật khẩu) dành cho Admin.
 */
public class AccountPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;

    public AccountPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Tên đăng nhập", "Vai trò", "Trạng thái", "Ngày tạo"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = new JTable(tableModel);
        UiStyle.styleTable(table);

        initUI();
        loadData();
    }

    private void initUI() {
        add(UiStyle.createHeaderPanel("QUẢN LÝ TÀI KHOẢN"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 10));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(4, 14, 4, 14));

        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        JButton btnToggle = UiStyle.createPrimaryButton("Khóa / Mở khóa");
        JButton btnReset = UiStyle.createSuccessButton("Đặt lại mật khẩu");

        toolbar.add(btnRefresh);
        toolbar.add(btnToggle);
        toolbar.add(btnReset);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnRefresh.addActionListener(e -> loadData());
        btnToggle.addActionListener(e -> toggleAccountStatus());
        btnReset.addActionListener(e -> resetPassword());
    }

    public final void loadData() {
        new SwingWorker<List<User>, Void>() {
            @Override
            protected List<User> doInBackground() throws Exception {
                return adminController.getAllUsers(adminUser);
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (User u : get()) {
                        tableModel.addRow(new Object[]{
                            u.getUserId(), u.getUsername(), u.getRole(),
                            u.isStatus() ? "Hoạt động" : "Đã khóa",
                            InputValidator.formatDateTime(u.getCreatedAt())
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(AccountPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void toggleAccountStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        int userId = (int) tableModel.getValueAt(row, 0);
        String current = (String) tableModel.getValueAt(row, 3);
        boolean newStatus = !"Hoạt động".equals(current);
        try {
            adminController.updateUserStatus(adminUser, userId, newStatus);
            UiStyle.showSuccess(this, newStatus ? "Đã mở khóa tài khoản." : "Đã khóa tài khoản.");
            loadData();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void resetPassword() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một tài khoản.");
            return;
        }
        int userId = (int) tableModel.getValueAt(row, 0);
        String username = (String) tableModel.getValueAt(row, 1);
        String newPass = JOptionPane.showInputDialog(this, "Nhập mật khẩu mới cho '" + username + "' (>= 6 ký tự):");
        if (newPass == null) return;
        try {
            adminController.resetUserPassword(adminUser, userId, newPass);
            UiStyle.showSuccess(this, "Đặt lại mật khẩu thành công!");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
