package view.gui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.image.BufferedImage;

/**
 * Lớp tiện ích định nghĩa màu sắc, biểu tượng vector (Icon) và kiểu dáng hiện đại
 * cho giao diện Java Swing (tương thích hoàn toàn với Windows LookAndFeel).
 */
public class UiStyle {

    public static final Color PRIMARY_BLUE = new Color(30, 64, 175);      // #1E40AF
    public static final Color ACCENT_BLUE = new Color(37, 99, 235);       // #2563EB
    public static final Color SIDEBAR_BLUE = new Color(15, 41, 74);       // #0F294A
    public static final Color SIDEBAR_HOVER = new Color(28, 66, 117);     // #1C4275
    public static final Color SIDEBAR_ACTIVE = new Color(37, 99, 235);    // #2563EB

    public static final Color BG_LIGHT_GRAY = new Color(241, 245, 249);   // #F1F5F9
    public static final Color BG_WHITE = Color.WHITE;
    public static final Color ROW_ALT = new Color(248, 250, 252);         // #F8FAFC
    public static final Color ROW_SELECTED = new Color(219, 234, 254);    // #DBEAFE

    public static final Color DANGER_RED = new Color(220, 38, 38);
    public static final Color SUCCESS_GREEN = new Color(22, 163, 74);
    public static final Color TEXT_DARK = new Color(15, 23, 42);          // #0F172A
    public static final Color TEXT_MUTED = new Color(100, 116, 139);      // #64748B
    public static final Color BORDER_GRAY = new Color(226, 232, 240);     // #E2E8F0
    public static final Color INPUT_BORDER = new Color(203, 213, 225);    // #CBD5E1

    public static final Font FONT_TITLE = new Font("Segoe UI", Font.BOLD, 20);
    public static final Font FONT_SUBTITLE = new Font("Segoe UI", Font.BOLD, 15);
    public static final Font FONT_NORMAL = new Font("Segoe UI", Font.PLAIN, 13);
    public static final Font FONT_BOLD = new Font("Segoe UI", Font.BOLD, 13);

    private UiStyle() {
    }

    public static JButton createPrimaryButton(String text) {
        return createButton(text, ACCENT_BLUE, Color.WHITE);
    }

    public static JButton createSuccessButton(String text) {
        return createButton(text, SUCCESS_GREEN, Color.WHITE);
    }

    public static JButton createDangerButton(String text) {
        return createButton(text, DANGER_RED, Color.WHITE);
    }

    public static JButton createSecondaryButton(String text) {
        return createButton(text, new Color(100, 116, 139), Color.WHITE);
    }

    /**
     * Tạo nút bấm bo góc hiện đại có hiệu ứng hover.
     */
    public static JButton createButton(String text, Color bg, Color fg) {
        JButton btn = new JButton(text) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color fill = getBackground();
                if (!isEnabled()) {
                    fill = new Color(148, 163, 184);
                } else if (getModel().isPressed()) {
                    fill = fill.darker();
                } else if (getModel().isRollover()) {
                    fill = fill.brighter();
                }
                g2.setColor(fill);
                g2.fillRoundRect(0, 0, getWidth(), getHeight(), 10, 10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setBackground(bg);
        btn.setForeground(fg);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setBorder(new EmptyBorder(8, 16, 8, 16));
        return btn;
    }

    /**
     * Tạo nút menu Sidebar tự vẽ nền (khắc phục lỗi bị trắng trên Windows LookAndFeel) kèm icon vector.
     */
    public static JButton createSidebarButton(String text, String iconType, Color defaultBg) {
        JButton btn = new JButton(text, createVectorIcon(iconType, Color.WHITE, 16)) {
            @Override
            protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                Color bg = getBackground();
                if (getModel().isRollover() && !bg.equals(SIDEBAR_ACTIVE) && !bg.equals(DANGER_RED)) {
                    bg = SIDEBAR_HOVER;
                } else if (getModel().isPressed()) {
                    bg = bg.darker();
                }
                g2.setColor(bg);
                g2.fillRoundRect(2, 1, getWidth() - 4, getHeight() - 2, 10, 10);

                // Vẽ thanh nhấn sáng bên trái nếu đang active
                if (bg.equals(SIDEBAR_ACTIVE)) {
                    g2.setColor(new Color(147, 197, 253));
                    g2.fillRoundRect(2, 6, 4, getHeight() - 12, 4, 4);
                }
                g2.dispose();
                super.paintComponent(g);
            }
        };
        btn.setFont(FONT_BOLD);
        btn.setForeground(Color.WHITE);
        btn.setBackground(defaultBg);
        btn.setHorizontalAlignment(SwingConstants.LEFT);
        btn.setIconTextGap(12);
        btn.setContentAreaFilled(false);
        btn.setOpaque(false);
        btn.setFocusPainted(false);
        btn.setRolloverEnabled(true);
        btn.setBorder(new EmptyBorder(10, 14, 10, 14));
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return btn;
    }

    /**
     * Tạo kiểu dáng hiện đại cho ô nhập liệu.
     */
    public static void styleInput(JComponent comp) {
        comp.setFont(FONT_NORMAL);
        Border line = BorderFactory.createLineBorder(INPUT_BORDER, 1, true);
        Border pad = new EmptyBorder(6, 10, 6, 10);
        comp.setBorder(BorderFactory.createCompoundBorder(line, pad));
        comp.setBackground(BG_WHITE);
    }

    /**
     * Tạo thẻ trắng có viền mảnh hiện đại.
     */
    public static JPanel createCardPanel() {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(BG_WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(BORDER_GRAY, 1, true),
                new EmptyBorder(12, 14, 12, 14)));
        return card;
    }

    /**
     * Tạo kiểu dáng hiện đại cho JTable (khắc phục lỗi header trắng trên Windows LookAndFeel).
     */
    public static void styleTable(JTable table) {
        table.setFont(FONT_NORMAL);
        table.setRowHeight(34);
        table.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        table.setGridColor(BORDER_GRAY);
        table.setShowVerticalLines(false);
        table.setShowHorizontalLines(true);
        table.setIntercellSpacing(new Dimension(8, 0));
        table.setFillsViewportHeight(true);

        JTableHeader header = table.getTableHeader();
        header.setPreferredSize(new Dimension(header.getWidth(), 38));
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                lbl.setFont(FONT_BOLD);
                lbl.setBackground(PRIMARY_BLUE);
                lbl.setForeground(Color.WHITE);
                lbl.setOpaque(true);
                lbl.setHorizontalAlignment(SwingConstants.LEFT);
                lbl.setBorder(BorderFactory.createCompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 0, 1, new Color(59, 130, 246)),
                        new EmptyBorder(0, 10, 0, 10)));
                return lbl;
            }
        });

        table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable tbl, Object value, boolean isSelected,
                                                           boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(tbl, value, isSelected, hasFocus, row, column);
                setBorder(new EmptyBorder(0, 10, 0, 10));
                if (isSelected) {
                    c.setBackground(ROW_SELECTED);
                    c.setForeground(PRIMARY_BLUE);
                } else {
                    c.setBackground(row % 2 == 0 ? BG_WHITE : ROW_ALT);
                    c.setForeground(TEXT_DARK);
                }
                return c;
            }
        });
    }

    public static JPanel createHeaderPanel(String title) {
        JPanel panel = new JPanel(new BorderLayout());
        panel.setBackground(BG_WHITE);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_GRAY),
                new EmptyBorder(14, 20, 14, 20)));
        JLabel lbl = new JLabel(title);
        lbl.setFont(FONT_TITLE);
        lbl.setForeground(PRIMARY_BLUE);
        panel.add(lbl, BorderLayout.WEST);
        return panel;
    }

    /**
     * Tạo icon ứng dụng (hiển thị trên thanh tiêu đề cửa sổ và taskbar).
     */
    public static Image createAppIcon() {
        BufferedImage img = new BufferedImage(32, 32, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g2 = img.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g2.setPaint(new GradientPaint(0, 0, PRIMARY_BLUE, 32, 32, ACCENT_BLUE));
        g2.fillRoundRect(0, 0, 32, 32, 8, 8);
        g2.setColor(Color.WHITE);
        g2.setStroke(new BasicStroke(2f));
        // Biểu tượng cặp tài liệu việc làm
        g2.drawRoundRect(6, 11, 20, 14, 3, 3);
        g2.drawRect(12, 7, 8, 4);
        g2.drawLine(6, 16, 26, 16);
        g2.dispose();
        return img;
    }

    /**
     * Vẽ icon vector sắc nét bằng Graphics2D (không phụ thuộc font emoji hay file ảnh ngoài).
     */
    public static Icon createVectorIcon(String type, Color color, int size) {
        return new Icon() {
            @Override
            public void paintIcon(Component c, Graphics g, int x, int y) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(color);
                g2.setStroke(new BasicStroke(1.6f, BasicStroke.CAP_ROUND, BasicStroke.JOIN_ROUND));
                g2.translate(x, y);

                switch (type) {
                    case "STATS":
                        g2.fillRect(2, 9, 3, 5);
                        g2.fillRect(7, 5, 3, 9);
                        g2.fillRect(12, 2, 3, 12);
                        break;
                    case "STUDENTS":
                        g2.drawOval(5, 2, 6, 6);
                        g2.drawArc(2, 9, 12, 8, 0, 180);
                        break;
                    case "ACCOUNTS":
                        g2.drawOval(2, 4, 6, 6);
                        g2.drawLine(8, 7, 14, 7);
                        g2.drawLine(12, 7, 12, 10);
                        g2.drawLine(14, 7, 14, 10);
                        break;
                    case "COMPANIES":
                        g2.drawRect(3, 2, 10, 12);
                        g2.fillRect(5, 5, 2, 2);
                        g2.fillRect(9, 5, 2, 2);
                        g2.fillRect(5, 9, 2, 2);
                        g2.fillRect(9, 9, 2, 2);
                        break;
                    case "CATEGORIES":
                        g2.drawRect(2, 3, 5, 5);
                        g2.drawRect(9, 3, 5, 5);
                        g2.drawRect(2, 10, 5, 5);
                        g2.drawRect(9, 10, 5, 5);
                        break;
                    case "JOBS":
                        g2.drawRoundRect(2, 5, 12, 9, 2, 2);
                        g2.drawRect(6, 2, 4, 3);
                        g2.drawLine(2, 9, 14, 9);
                        break;
                    case "APPLICATIONS":
                        g2.drawRect(3, 2, 10, 12);
                        g2.drawLine(5, 6, 11, 6);
                        g2.drawLine(5, 9, 11, 9);
                        g2.drawLine(5, 12, 9, 12);
                        break;
                    case "SUPPORT":
                        g2.drawRoundRect(2, 3, 12, 9, 4, 4);
                        g2.drawLine(5, 12, 4, 15);
                        g2.drawLine(4, 15, 8, 12);
                        break;
                    case "HOME":
                        g2.drawLine(2, 8, 8, 2);
                        g2.drawLine(8, 2, 14, 8);
                        g2.drawRect(4, 8, 8, 6);
                        break;
                    case "PROFILE":
                        g2.drawRect(2, 3, 12, 10);
                        g2.drawOval(4, 5, 3, 3);
                        g2.drawLine(9, 6, 12, 6);
                        g2.drawLine(9, 9, 12, 9);
                        break;
                    case "SEARCH":
                        g2.drawOval(2, 2, 8, 8);
                        g2.drawLine(9, 9, 14, 14);
                        break;
                    case "PASSWORD":
                        g2.drawRoundRect(3, 7, 10, 7, 2, 2);
                        g2.drawArc(5, 2, 6, 8, 0, 180);
                        break;
                    case "LOGOUT":
                        g2.drawLine(6, 2, 2, 2);
                        g2.drawLine(2, 2, 2, 14);
                        g2.drawLine(2, 14, 6, 14);
                        g2.drawLine(6, 8, 14, 8);
                        g2.drawLine(11, 5, 14, 8);
                        g2.drawLine(11, 11, 14, 8);
                        break;
                    default:
                        g2.fillOval(4, 4, 8, 8);
                }
                g2.dispose();
            }

            @Override
            public int getIconWidth() {
                return size;
            }

            @Override
            public int getIconHeight() {
                return size;
            }
        };
    }

    public static void showError(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thông báo lỗi", JOptionPane.ERROR_MESSAGE);
    }

    public static void showSuccess(Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Thành công", JOptionPane.INFORMATION_MESSAGE);
    }

    public static boolean confirmDelete(Component parent, String message) {
        int res = JOptionPane.showConfirmDialog(parent, message, "Xác nhận xóa",
                JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        return res == JOptionPane.YES_OPTION;
    }
}
