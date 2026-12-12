package util;

import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

/**
 * Lớp tiện ích quản lý kết nối JDBC tới Microsoft SQL Server.
 * Đọc cấu hình từ file config/database.properties (không hard-code mật khẩu).
 */
public class DBConnection {

    private static final String CONFIG_PATH = "config/database.properties";
    private static final String DRIVER_CLASS = "com.microsoft.sqlserver.jdbc.SQLServerDriver";

    private DBConnection() {
        // Không cho phép khởi tạo đối tượng tiện ích
    }

    /**
     * Đọc thông tin cấu hình từ file config/database.properties.
     */
    private static Properties loadConfig() throws SQLException {
        Properties props = new Properties();
        try (FileInputStream fis = new FileInputStream(CONFIG_PATH);
             InputStreamReader reader = new InputStreamReader(fis, StandardCharsets.UTF_8)) {
            props.load(reader);
        } catch (IOException e) {
            throw new SQLException(
                "Không thể đọc file cấu hình '" + CONFIG_PATH + "'.\n"
                + "Hướng dẫn: Hãy sao chép 'config/database.properties.example' thành 'config/database.properties' "
                + "và điền đúng tài khoản, mật khẩu SQL Server.", e);
        }

        String url = props.getProperty("db.url", "").trim();
        String username = props.getProperty("db.username", "").trim();
        String password = props.getProperty("db.password", "");

        if (url.isEmpty() || username.isEmpty()) {
            throw new SQLException(
                "Cấu hình trong '" + CONFIG_PATH + "' chưa đầy đủ (thiếu db.url hoặc db.username).");
        }
        if ("YourStrongPasswordHere".equals(password)) {
            throw new SQLException(
                "Bạn chưa thay đổi mật khẩu mặc định trong '" + CONFIG_PATH + "'.");
        }
        return props;
    }

    /**
     * Mở một kết nối mới tới cơ sở dữ liệu SQL Server.
     */
    public static Connection getConnection() throws SQLException {
        try {
            Class.forName(DRIVER_CLASS);
        } catch (ClassNotFoundException e) {
            throw new SQLException(
                "Không tìm thấy SQL Server JDBC Driver (" + DRIVER_CLASS + ").\n"
                + "Hướng dẫn: Kiểm tra thư viện mssql-jdbc-*.jar trong thư mục lib/ và Build Path.", e);
        }

        Properties props = loadConfig();
        String url = props.getProperty("db.url").trim();
        String username = props.getProperty("db.username").trim();
        String password = props.getProperty("db.password");

        return DriverManager.getConnection(url, username, password);
    }

    /**
     * Kiểm tra kết nối cơ sở dữ liệu và trả về thông báo chi tiết (thành công hoặc hướng dẫn khắc phục).
     */
    public static String testConnection() {
        try (Connection conn = getConnection()) {
            if (conn != null && !conn.isClosed()) {
                return "OK: Kết nối SQL Server thành công tới CSDL [" + conn.getCatalog() + "].";
            }
            return "LỖI: Kết nối trả về null hoặc đã bị đóng.";
        } catch (SQLException e) {
            return "LỖI KẾT NỐI CSDL: " + e.getMessage() + "\n"
                 + "Gợi ý xử lý:\n"
                 + "  1. Kiểm tra SQL Server service đã được khởi động chưa.\n"
                 + "  2. Bật TCP/IP (cổng 1433) trong SQL Server Configuration Manager.\n"
                 + "  3. Bật chế độ SQL Server and Windows Authentication mode.\n"
                 + "  4. Kiểm tra đã chạy script database/StudentJobManagement.sql trong SSMS chưa.\n"
                 + "  5. Kiểm tra lại db.url, db.username, db.password trong config/database.properties.";
        }
    }
}
