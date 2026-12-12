package view.gui;

import controller.AdminController;
import model.User;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.util.Map;

/**
 * Màn hình Dashboard thống kê dành cho Quản trị viên.
 */
public class StatisticsPanel extends JPanel {

    private final User adminUser;
    private final AdminController adminController = new AdminController();

    private final JLabel lblStudents = createValueLabel();
    private final JLabel lblCompanies = createValueLabel();
    private final JLabel lblTotalJobs = createValueLabel();
    private final JLabel lblActiveJobs = createValueLabel();
    private final JLabel lblTotalApps = createValueLabel();
    private final JLabel lblAcceptedApps = createValueLabel();
    private final JLabel lblRejectedApps = createValueLabel();
    private final JLabel lblPendingSupport = createValueLabel();

    public StatisticsPanel(User adminUser) {
        this.adminUser = adminUser;
        setLayout(new BorderLayout());
        setBackground(UiStyle.BG_LIGHT_GRAY);
        initUI();
        loadData();
    }

    private void initUI() {
        JPanel header = UiStyle.createHeaderPanel("DASHBOARD THỐNG KÊ HỆ THỐNG");
        JButton btnRefresh = UiStyle.createPrimaryButton("Làm mới số liệu");
        btnRefresh.addActionListener(e -> loadData());
        header.add(btnRefresh, BorderLayout.EAST);
        add(header, BorderLayout.NORTH);

        JPanel grid = new JPanel(new GridLayout(2, 4, 18, 18));
        grid.setBackground(UiStyle.BG_LIGHT_GRAY);
        grid.setBorder(new EmptyBorder(22, 22, 22, 22));

        grid.add(createCard("Tổng số sinh viên", lblStudents, new Color(37, 99, 235), "Sinh viên đã đăng ký"));
        grid.add(createCard("Tổng số doanh nghiệp", lblCompanies, new Color(14, 116, 144), "Đối tác tuyển dụng"));
        grid.add(createCard("Tổng số công việc", lblTotalJobs, new Color(79, 70, 229), "Tin tuyển dụng đã đăng"));
        grid.add(createCard("Việc làm đang tuyển", lblActiveJobs, new Color(22, 163, 74), "Còn hạn ứng tuyển"));
        grid.add(createCard("Tổng hồ sơ ứng tuyển", lblTotalApps, new Color(217, 119, 6), "Lượt sinh viên ứng tuyển"));
        grid.add(createCard("Hồ sơ đã chấp nhận", lblAcceptedApps, new Color(21, 128, 61), "Ứng viên trúng tuyển"));
        grid.add(createCard("Hồ sơ đã từ chối", lblRejectedApps, new Color(220, 38, 38), "Chưa phù hợp vị trí"));
        grid.add(createCard("Hỗ trợ chưa xử lý", lblPendingSupport, new Color(190, 24, 93), "Đang chờ / đang xử lý"));

        JPanel wrapper = new JPanel(new BorderLayout());
        wrapper.setBackground(UiStyle.BG_LIGHT_GRAY);
        wrapper.add(grid, BorderLayout.NORTH);
        add(wrapper, BorderLayout.CENTER);
    }

    private JPanel createCard(String title, JLabel valueLabel, Color accentColor, String subtitle) {
        JPanel card = new JPanel(new BorderLayout(8, 10));
        card.setBackground(UiStyle.BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createLineBorder(UiStyle.BORDER_GRAY, 1),
                        BorderFactory.createMatteBorder(4, 0, 0, 0, accentColor)),
                new EmptyBorder(16, 18, 16, 18)));

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(UiStyle.FONT_BOLD);
        lblTitle.setForeground(UiStyle.TEXT_DARK);

        valueLabel.setForeground(accentColor);

        JLabel lblSub = new JLabel(subtitle);
        lblSub.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        lblSub.setForeground(UiStyle.TEXT_MUTED);

        card.add(lblTitle, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        card.add(lblSub, BorderLayout.SOUTH);
        return card;
    }

    private static JLabel createValueLabel() {
        JLabel lbl = new JLabel("0");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 34));
        return lbl;
    }

    public final void loadData() {
        new SwingWorker<Map<String, Integer>, Void>() {
            @Override
            protected Map<String, Integer> doInBackground() throws Exception {
                return adminController.getStatistics(adminUser);
            }

            @Override
            protected void done() {
                try {
                    Map<String, Integer> s = get();
                    lblStudents.setText(String.valueOf(s.getOrDefault("totalStudents", 0)));
                    lblCompanies.setText(String.valueOf(s.getOrDefault("totalCompanies", 0)));
                    lblTotalJobs.setText(String.valueOf(s.getOrDefault("totalJobs", 0)));
                    lblActiveJobs.setText(String.valueOf(s.getOrDefault("activeJobs", 0)));
                    lblTotalApps.setText(String.valueOf(s.getOrDefault("totalApplications", 0)));
                    lblAcceptedApps.setText(String.valueOf(s.getOrDefault("acceptedApplications", 0)));
                    lblRejectedApps.setText(String.valueOf(s.getOrDefault("rejectedApplications", 0)));
                    lblPendingSupport.setText(String.valueOf(s.getOrDefault("pendingSupportRequests", 0)));
                } catch (Exception ex) {
                    Throwable cause = ex.getCause() != null ? ex.getCause() : ex;
                    UiStyle.showError(StatisticsPanel.this, "Lỗi tải thống kê: " + cause.getMessage());
                }
            }
        }.execute();
    }
}
