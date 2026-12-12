package view.gui;

import controller.AdminController;
import model.Company;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel quản lý doanh nghiệp dành cho Quản trị viên.
 */
public class CompanyPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(22);

    public CompanyPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Tên doanh nghiệp", "Địa chỉ", "Email", "Số điện thoại", "Mô tả"};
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
        add(UiStyle.createHeaderPanel("QUẢN LÝ DOANH NGHIỆP"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UiStyle.BG_WHITE);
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
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadData(txtSearch.getText()));
        txtSearch.addActionListener(e -> loadData(txtSearch.getText()));
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            loadData(null);
        });
        btnAdd.addActionListener(e -> showFormDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                UiStyle.showError(this, "Vui lòng chọn doanh nghiệp cần sửa.");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                showFormDialog(adminController.getCompanyById(id));
            } catch (Exception ex) {
                UiStyle.showError(this, ex.getMessage());
            }
        });
        btnDelete.addActionListener(e -> deleteSelected());
    }

    public final void loadData(String keyword) {
        new SwingWorker<List<Company>, Void>() {
            @Override
            protected List<Company> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(keyword)) {
                    return adminController.searchCompanies(keyword);
                }
                return adminController.getAllCompanies();
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (Company c : get()) {
                        tableModel.addRow(new Object[]{
                            c.getCompanyId(), c.getCompanyName(), c.getAddress(),
                            c.getEmail(), c.getPhone(), c.getDescription()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(CompanyPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showFormDialog(Company existing) {
        JTextField txtName = new JTextField(existing != null ? existing.getCompanyName() : "", 28);
        JTextField txtAddr = new JTextField(existing != null ? existing.getAddress() : "", 28);
        JTextField txtEmail = new JTextField(existing != null ? existing.getEmail() : "", 28);
        JTextField txtPhone = new JTextField(existing != null ? existing.getPhone() : "", 28);
        JTextArea txtDesc = new JTextArea(existing != null && existing.getDescription() != null ? existing.getDescription() : "", 4, 28);
        txtDesc.setLineWrap(true);
        txtDesc.setWrapStyleWord(true);
        txtDesc.setFont(UiStyle.FONT_NORMAL);
        JScrollPane descScroll = new JScrollPane(txtDesc);
        descScroll.setPreferredSize(new Dimension(340, 95));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(500, 290));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; panel.add(new JLabel("Tên doanh nghiệp (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(txtName, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; panel.add(new JLabel("Địa chỉ (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(txtAddr, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; panel.add(new JLabel("Email (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(txtEmail, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; panel.add(new JLabel("Số điện thoại (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(txtPhone, gbc);
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.0; gbc.weighty = 0.0; panel.add(new JLabel("Mô tả:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; panel.add(descScroll, gbc);

        String title = existing == null ? "Thêm doanh nghiệp" : "Cập nhật doanh nghiệp";
        int res = JOptionPane.showConfirmDialog(this, panel, title, JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        Company c = existing != null ? existing : new Company();
        c.setCompanyName(txtName.getText());
        c.setAddress(txtAddr.getText());
        c.setEmail(txtEmail.getText());
        c.setPhone(txtPhone.getText());
        c.setDescription(txtDesc.getText());

        try {
            if (existing == null) {
                adminController.addCompany(adminUser, c);
                UiStyle.showSuccess(this, "Thêm doanh nghiệp thành công!");
            } else {
                adminController.updateCompany(adminUser, c);
                UiStyle.showSuccess(this, "Cập nhật doanh nghiệp thành công!");
            }
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn doanh nghiệp cần xóa.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String name = (String) tableModel.getValueAt(row, 1);
        if (!UiStyle.confirmDelete(this, "Bạn có chắc muốn xóa doanh nghiệp '" + name + "'?")) {
            return;
        }
        try {
            adminController.deleteCompany(adminUser, id);
            UiStyle.showSuccess(this, "Đã xóa doanh nghiệp.");
            loadData(txtSearch.getText());
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
