package view.gui;

import controller.AdminController;
import model.Application;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel quản lý hồ sơ ứng tuyển dành cho Quản trị viên.
 */
public class ApplicationPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cboFilterStatus = new JComboBox<>(
            new String[]{"Tất cả", "Chờ xử lý", "Đang xem xét", "Đã chấp nhận", "Đã từ chối"});

    public ApplicationPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Mã SV", "Sinh viên", "Công việc", "Doanh nghiệp", "Ngày nộp", "Trạng thái", "Ghi chú"};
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
        add(UiStyle.createHeaderPanel("QUẢN LÝ HỒ SƠ ỨNG TUYỂN"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnSearch = UiStyle.createPrimaryButton("Tìm kiếm");
        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtSearch);
        searchPanel.add(new JLabel("Trạng thái:"));
        searchPanel.add(cboFilterStatus);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnUpdate = UiStyle.createSuccessButton("Cập nhật trạng thái");
        actionPanel.add(btnUpdate);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadData());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            cboFilterStatus.setSelectedIndex(0);
            loadData();
        });
        btnUpdate.addActionListener(e -> showUpdateDialog());
    }

    public final void loadData() {
        String kw = txtSearch.getText();
        String st = (String) cboFilterStatus.getSelectedItem();
        String statusFilter = "Tất cả".equals(st) ? null : st;

        new SwingWorker<List<Application>, Void>() {
            @Override
            protected List<Application> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(kw) || statusFilter != null) {
                    return adminController.searchApplications(adminUser, kw, statusFilter);
                }
                return adminController.getAllApplications(adminUser);
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (Application a : get()) {
                        tableModel.addRow(new Object[]{
                            a.getApplicationId(), a.getStudentCode(), a.getStudentName(),
                            a.getJobTitle(), a.getCompanyName(),
                            InputValidator.formatDateTime(a.getAppliedDate()),
                            a.getStatus(), a.getNote() == null ? "" : a.getNote()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(ApplicationPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showUpdateDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một hồ sơ ứng tuyển.");
            return;
        }
        int appId = (int) tableModel.getValueAt(row, 0);
        String currentStatus = (String) tableModel.getValueAt(row, 6);
        String currentNote = (String) tableModel.getValueAt(row, 7);

        JComboBox<String> cboStatus = new JComboBox<>(
                new String[]{"Chờ xử lý", "Đang xem xét", "Đã chấp nhận", "Đã từ chối"});
        cboStatus.setSelectedItem(currentStatus);
        JTextArea txtNote = new JTextArea(currentNote, 5, 30);
        txtNote.setLineWrap(true);
        txtNote.setWrapStyleWord(true);
        txtNote.setFont(UiStyle.FONT_NORMAL);
        JScrollPane noteScroll = new JScrollPane(txtNote);
        noteScroll.setPreferredSize(new Dimension(340, 110));

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(460, 185));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; panel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(cboStatus, gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; gbc.weighty = 0.0; panel.add(new JLabel("Ghi chú:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 1.0; gbc.fill = GridBagConstraints.BOTH; panel.add(noteScroll, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Cập nhật hồ sơ ứng tuyển #" + appId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            adminController.updateApplicationStatus(adminUser, appId,
                    (String) cboStatus.getSelectedItem(), txtNote.getText());
            UiStyle.showSuccess(this, "Cập nhật trạng thái hồ sơ thành công!");
            loadData();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
