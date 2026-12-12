package main;

import util.DBConnection;
import view.console.LoginMenu;

import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.util.Scanner;

/**
 * Điểm khởi chạy chương trình ở chế độ Console.
 */
public class ConsoleMain {

    public static void main(String[] args) {
        // Đảm bảo hiển thị và nhập liệu tiếng Việt UTF-8 trên Console
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));
        Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8);

        System.out.println("Đang kiểm tra kết nối cơ sở dữ liệu SQL Server...");
        String dbStatus = DBConnection.testConnection();
        System.out.println(dbStatus);
        if (!dbStatus.startsWith("OK:")) {
            System.out.println("\nVui lòng kiểm tra cấu hình rồi chạy lại chương trình.");
            return;
        }

        LoginMenu loginMenu = new LoginMenu(scanner);
        loginMenu.show();
    }
}
