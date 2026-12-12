package view.gui;

import controller.AdminController;
import model.Company;
import model.Job;
import model.JobCategory;
import model.User;
import util.InputValidator;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * Panel quản lý việc làm dành cho Quản trị viên.
 */
public class JobPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();
    private final DefaultTableModel tableModel;
    private final JTable table;
    private final JTextField txtSearch = new JTextField(18);
    private final JTextField txtLocation = new JTextField(12);

    public JobPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);

        String[] cols = {"ID", "Tiêu đề", "Doanh nghiệp", "Ngành nghề", "Mức lương", "Địa điểm", "Hình thức", "SL", "Hạn nộp", "Trạng thái"};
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
        add(UiStyle.createHeaderPanel("QUẢN LÝ VIỆC LÀM"), BorderLayout.NORTH);

        JPanel toolbar = new JPanel(new BorderLayout(10, 10));
        toolbar.setBackground(UiStyle.BG_WHITE);
        toolbar.setBorder(new EmptyBorder(10, 14, 10, 14));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        searchPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnSearch = UiStyle.createPrimaryButton("Tìm kiếm");
        JButton btnRefresh = UiStyle.createSecondaryButton("Làm mới");
        searchPanel.add(new JLabel("Từ khóa:"));
        searchPanel.add(txtSearch);
        searchPanel.add(new JLabel("Địa điểm:"));
        searchPanel.add(txtLocation);
        searchPanel.add(btnSearch);
        searchPanel.add(btnRefresh);

        JPanel actionPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));
        actionPanel.setBackground(UiStyle.BG_WHITE);
        JButton btnAdd = UiStyle.createSuccessButton("Thêm");
        JButton btnEdit = UiStyle.createPrimaryButton("Sửa");
        JButton btnToggle = UiStyle.createSecondaryButton("Đổi trạng thái");
        JButton btnDelete = UiStyle.createDangerButton("Xóa");
        actionPanel.add(btnAdd);
        actionPanel.add(btnEdit);
        actionPanel.add(btnToggle);
        actionPanel.add(btnDelete);

        toolbar.add(searchPanel, BorderLayout.WEST);
        toolbar.add(actionPanel, BorderLayout.EAST);

        JPanel center = new JPanel(new BorderLayout());
        center.add(toolbar, BorderLayout.NORTH);
        center.add(new JScrollPane(table), BorderLayout.CENTER);
        add(center, BorderLayout.CENTER);

        btnSearch.addActionListener(e -> loadData());
        txtSearch.addActionListener(e -> loadData());
        btnRefresh.addActionListener(e -> {
            txtSearch.setText("");
            txtLocation.setText("");
            loadData();
        });
        btnAdd.addActionListener(e -> showFormDialog(null));
        btnEdit.addActionListener(e -> {
            int row = table.getSelectedRow();
            if (row < 0) {
                UiStyle.showError(this, "Vui lòng chọn việc làm cần sửa.");
                return;
            }
            int id = (int) tableModel.getValueAt(row, 0);
            try {
                showFormDialog(adminController.getJobById(id));
            } catch (Exception ex) {
                UiStyle.showError(this, ex.getMessage());
            }
        });
        btnToggle.addActionListener(e -> toggleStatus());
        btnDelete.addActionListener(e -> deleteSelected());
    }

    public final void loadData() {
        String kw = txtSearch.getText();
        String loc = txtLocation.getText();
        new SwingWorker<List<Job>, Void>() {
            @Override
            protected List<Job> doInBackground() throws Exception {
                if (InputValidator.isNotBlank(kw) || InputValidator.isNotBlank(loc)) {
                    return adminController.searchJobs(kw, null, loc);
                }
                return adminController.getAllJobs();
            }

            @Override
            protected void done() {
                try {
                    tableModel.setRowCount(0);
                    for (Job j : get()) {
                        tableModel.addRow(new Object[]{
                            j.getJobId(), j.getJobTitle(), j.getCompanyName(), j.getCategoryName(),
                            InputValidator.formatCurrency(j.getSalary()), j.getLocation(),
                            j.getJobType(), j.getQuantity(), InputValidator.formatDate(j.getDeadline()),
                            j.getStatus()
                        });
                    }
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(JobPanel.this, cause.getMessage());
                }
            }
        }.execute();
    }

    private void showFormDialog(Job existing) {
        try {
            List<Company> companies = adminController.getAllCompanies();
            List<JobCategory> categories = adminController.getAllCategories();
            if (companies.isEmpty() || categories.isEmpty()) {
                UiStyle.showError(this, "Cần có ít nhất 1 doanh nghiệp và 1 ngành nghề trước khi đăng việc làm.");
                return;
            }

            JComboBox<Company> cboCompany = new JComboBox<>(companies.toArray(new Company[0]));
            JComboBox<JobCategory> cboCategory = new JComboBox<>(categories.toArray(new JobCategory[0]));
            JTextField txtTitle = new JTextField(existing != null ? existing.getJobTitle() : "", 26);
            JTextArea txtDesc = new JTextArea(existing != null ? existing.getDescription() : "", 4, 26);
            JTextArea txtReq = new JTextArea(existing != null ? existing.getRequirements() : "", 4, 26);
            txtDesc.setLineWrap(true); txtDesc.setWrapStyleWord(true); txtDesc.setFont(UiStyle.FONT_NORMAL);
            txtReq.setLineWrap(true); txtReq.setWrapStyleWord(true); txtReq.setFont(UiStyle.FONT_NORMAL);
            JScrollPane descScroll = new JScrollPane(txtDesc);
            descScroll.setPreferredSize(new Dimension(340, 85));
            JScrollPane reqScroll = new JScrollPane(txtReq);
            reqScroll.setPreferredSize(new Dimension(340, 85));
            JTextField txtSalary = new JTextField(existing != null ? existing.getSalary().toPlainString() : "5000000", 22);
            JTextField txtLoc = new JTextField(existing != null ? existing.getLocation() : "TP. Hồ Chí Minh", 22);
            JComboBox<String> cboType = new JComboBox<>(new String[]{"Thực tập", "Toàn thời gian", "Bán thời gian", "Remote"});
            JTextField txtQty = new JTextField(existing != null ? String.valueOf(existing.getQuantity()) : "5", 22);
            JTextField txtDeadline = new JTextField(
                    existing != null ? InputValidator.formatDateIso(existing.getDeadline()) : LocalDate.now().plusMonths(1).toString(), 22);
            JComboBox<String> cboStatus = new JComboBox<>(new String[]{"Đang tuyển", "Ngừng tuyển", "Hết hạn"});

            if (existing != null) {
                for (int i = 0; i < cboCompany.getItemCount(); i++) {
                    if (cboCompany.getItemAt(i).getCompanyId() == existing.getCompanyId()) {
                        cboCompany.setSelectedIndex(i);
                        break;
                    }
                }
                for (int i = 0; i < cboCategory.getItemCount(); i++) {
                    if (cboCategory.getItemAt(i).getCategoryId() == existing.getCategoryId()) {
                        cboCategory.setSelectedIndex(i);
                        break;
                    }
                }
                cboType.setSelectedItem(existing.getJobType());
                cboStatus.setSelectedItem(existing.getStatus());
            }

            JPanel panel = new JPanel(new GridBagLayout());
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(5, 6, 5, 6);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            int r = 0;
            addFormRow(panel, gbc, r++, "Doanh nghiệp (*):", cboCompany);
            addFormRow(panel, gbc, r++, "Ngành nghề (*):", cboCategory);
            addFormRow(panel, gbc, r++, "Tiêu đề (*):", txtTitle);
            addFormRow(panel, gbc, r++, "Mô tả (*):", descScroll);
            addFormRow(panel, gbc, r++, "Yêu cầu (*):", reqScroll);
            addFormRow(panel, gbc, r++, "Mức lương (VNĐ):", txtSalary);
            addFormRow(panel, gbc, r++, "Địa điểm (*):", txtLoc);
            addFormRow(panel, gbc, r++, "Loại hình:", cboType);
            addFormRow(panel, gbc, r++, "Số lượng (*):", txtQty);
            addFormRow(panel, gbc, r++, "Hạn nộp (yyyy-MM-dd):", txtDeadline);
            addFormRow(panel, gbc, r, "Trạng thái:", cboStatus);

            int res = JOptionPane.showConfirmDialog(this, new JScrollPane(panel),
                    existing == null ? "Thêm việc làm mới" : "Cập nhật việc làm",
                    JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);
            if (res != JOptionPane.OK_OPTION) return;

            LocalDate deadline = InputValidator.parseDate(txtDeadline.getText());
            if (deadline == null) {
                UiStyle.showError(this, "Hạn nộp hồ sơ không đúng định dạng (yyyy-MM-dd hoặc dd/MM/yyyy).");
                return;
            }
            BigDecimal salary = new BigDecimal(txtSalary.getText().trim());
            int qty = Integer.parseInt(txtQty.getText().trim());

            Job job = existing != null ? existing : new Job();
            job.setCompanyId(((Company) cboCompany.getSelectedItem()).getCompanyId());
            job.setCategoryId(((JobCategory) cboCategory.getSelectedItem()).getCategoryId());
            job.setJobTitle(txtTitle.getText());
            job.setDescription(txtDesc.getText());
            job.setRequirements(txtReq.getText());
            job.setSalary(salary);
            job.setLocation(txtLoc.getText());
            job.setJobType((String) cboType.getSelectedItem());
            job.setQuantity(qty);
            if (job.getPostedDate() == null) {
                job.setPostedDate(LocalDate.now());
            }
            job.setDeadline(deadline);
            job.setStatus((String) cboStatus.getSelectedItem());

            if (existing == null) {
                adminController.addJob(adminUser, job);
                UiStyle.showSuccess(this, "Thêm việc làm thành công!");
            } else {
                adminController.updateJob(adminUser, job);
                UiStyle.showSuccess(this, "Cập nhật việc làm thành công!");
            }
            loadData();
        } catch (NumberFormatException nfe) {
            UiStyle.showError(this, "Mức lương hoặc số lượng phải là số hợp lệ.");
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void addFormRow(JPanel panel, GridBagConstraints gbc, int row, String label, Component comp) {
        gbc.gridx = 0; gbc.gridy = row; gbc.weightx = 0.35;
        panel.add(new JLabel(label), gbc);
        gbc.gridx = 1; gbc.weightx = 0.65;
        panel.add(comp, gbc);
    }

    private void toggleStatus() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn một việc làm.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String current = (String) tableModel.getValueAt(row, 9);
        JComboBox<String> cbo = new JComboBox<>(new String[]{"Đang tuyển", "Ngừng tuyển", "Hết hạn"});
        cbo.setSelectedItem(current);
        int res = JOptionPane.showConfirmDialog(this, cbo, "Chọn trạng thái mới", JOptionPane.OK_CANCEL_OPTION);
        if (res != JOptionPane.OK_OPTION) return;
        try {
            adminController.updateJobStatus(adminUser, id, (String) cbo.getSelectedItem());
            UiStyle.showSuccess(this, "Cập nhật trạng thái thành công!");
            loadData();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }

    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            UiStyle.showError(this, "Vui lòng chọn việc làm cần xóa.");
            return;
        }
        int id = (int) tableModel.getValueAt(row, 0);
        String title = (String) tableModel.getValueAt(row, 1);
        if (!UiStyle.confirmDelete(this, "Bạn có chắc muốn xóa việc làm '" + title + "'?")) {
            return;
        }
        try {
            adminController.deleteJob(adminUser, id);
            UiStyle.showSuccess(this, "Đã xóa việc làm.");
            loadData();
        } catch (Exception ex) {
            UiStyle.showError(this, ex.getMessage());
        }
    }
}
