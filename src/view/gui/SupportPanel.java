package view.gui;

import controller.AdminController;
import model.SupportRequest;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

/**
 * Panel tiếp nhận và phản hồi yêu cầu hỗ trợ của sinh viên (dành cho Admin).
 */
public class SupportPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(18);
    private final JComboBox<String> cboFilterStatus = new JComboBox<>(
            new String[]{"Tất cả", "Chờ xử lý", "Đang xử lý", "Đã giải quyết"});

    public SupportPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Mã SV", "Sinh viên", "Tiêu đề", "Nội dung", "Phản hồi", "Ngày gửi", "Trạng thái"};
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
        add(UiStyle.createHeaderPanel("QUẢN LÝ YÊU CẦU HỖ TRỢ"), BorderLayout.NORTH);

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
        JButton btnRespond = UiStyle.createSuccessButton("Phản hồi yêu cầu");
        actionPanel.add(btnRespond);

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
        btnRespond.addActionListener(e -> showRespondDialog());
    }

    public final void loadData() {
        String kw = txtSearch.getText();
        String st = (String) cboFilterStatus.getSelectedItem();
        String statusFilter = "Tất cả".equals(st) ? null : st;

        new SwingWorker<List<SupportRequest>, Void>() {
            @Override
            protected List<SupportRequest> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(kw) || statusFilter != null) {
                    return adminController.searchSupportRequests(adminUser, kw, statusFilter);
                }
                return adminController.getAllSupportRequests(adminUser);
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (SupportRequest r : get()) {
                        tableModel.addRow(new Object[]{
                            r.getRequestId(), r.getStudentCode(), r.getStudentName(),
                            r.getTitle(), r.getContent(),
                            r.getResponse() == null ? "" : r.getResponse(),
                            InputValidator.formatDateTime(r.getCreatedAt()),
                            r.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(SupportPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showRespondDialog() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một yêu cầu hỗ trợ để phản hồi.");
            return;
        }
        int requestId = (int) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 3);
        String content = (String) tableModel.getValueAt(row, 4);
        String currentResp = (String) tableModel.getValueAt(row, 5);
        String currentStatus = (String) tableModel.getValueAt(row, 7);

        JTextArea txtContent = new JTextArea(content, 5, 34);
        txtContent.setEditable(false);
        txtContent.setLineWrap(true);
        txtContent.setWrapStyleWord(true);
        txtContent.setFont(UiStyle.FONT_NORMAL);
        txtContent.setBackground(UiStyle.BG_LIGHT_GRAY);
        JScrollPane contentScroll = new JScrollPane(txtContent);
        contentScroll.setPreferredSize(new Dimension(400, 105));

        JTextArea txtResponse = new JTextArea(currentResp, 6, 34);
        txtResponse.setLineWrap(true);
        txtResponse.setWrapStyleWord(true);
        txtResponse.setFont(UiStyle.FONT_NORMAL);
        JScrollPane responseScroll = new JScrollPane(txtResponse);
        responseScroll.setPreferredSize(new Dimension(400, 125));

        JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Đang xử lý", "Đã giải quyết", "Chờ xử lý"});
        cboStatus.setSelectedItem("Chờ xử lý".equals(currentStatus) ? "Đã giải quyết" : currentStatus);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setPreferredSize(new Dimension(540, 340));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(6, 6, 6, 6);
        gbc.anchor = GridBagConstraints.NORTHWEST;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.0; panel.add(new JLabel("Tiêu đề:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(new JLabel(title), gbc);
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.0; panel.add(new JLabel("Nội dung SV:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 0.45; gbc.fill = GridBagConstraints.BOTH; panel.add(contentScroll, gbc);
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.0; gbc.weighty = 0.0; gbc.fill = GridBagConstraints.HORIZONTAL; panel.add(new JLabel("Phản hồi (*):"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; gbc.weighty = 0.55; gbc.fill = GridBagConstraints.BOTH; panel.add(responseScroll, gbc);
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.0; gbc.weighty = 0.0; gbc.fill = GridBagConstraints.HORIZONTAL; panel.add(new JLabel("Trạng thái:"), gbc);
        gbc.gridx = 1; gbc.weightx = 1.0; panel.add(cboStatus, gbc);

        int res = JOptionPane.showConfirmDialog(this, panel, "Phản hồi yêu cầu #" + requestId,
                JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
        if (res != JOptionPane.OK_OPTION) return;

        try {
            adminController.respondSupportRequest(adminUser, requestId,
                    txtResponse.getText(), (String) cboStatus.getSelectedItem());
            UiStyle.showSuccess(this, "Đã gửi phản hồi thành công!");
            loadData();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
