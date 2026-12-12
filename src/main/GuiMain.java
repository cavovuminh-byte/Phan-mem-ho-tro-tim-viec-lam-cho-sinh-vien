package main;

import view.gui.LoginFrame;

import javax.swing.*;

/**
 * Điểm khởi chạy chương trình ở chế độ giao diện Java Swing.
 */
public class GuiMain {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
            }
            new LoginFrame().setVisible(true);
        });
    }
}
