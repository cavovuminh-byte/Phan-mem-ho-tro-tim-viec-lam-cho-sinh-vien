package util;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/**
 * Lớp tiện ích kiểm tra hợp lệ dữ liệu đầu vào và định dạng hiển thị.
 */
public class InputValidator {

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PHONE_PATTERN =
            Pattern.compile("^(0|\\+84)[0-9]{9,10}$");
    private static final Pattern USERNAME_PATTERN =
            Pattern.compile("^[A-Za-z0-9_.]{3,50}$");
    private static final Pattern STUDENT_CODE_PATTERN =
            Pattern.compile("^[A-Za-z0-9_-]{4,20}$");

    private static final DateTimeFormatter DATE_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter DATE_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");
    private static final DateTimeFormatter DATETIME_VN = DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm");

    private InputValidator() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidEmail(String email) {
        return email != null && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return phone != null && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidUsername(String username) {
        return username != null && USERNAME_PATTERN.matcher(username.trim()).matches();
    }

    public static boolean isValidStudentCode(String code) {
        return code != null && STUDENT_CODE_PATTERN.matcher(code.trim()).matches();
    }

    public static boolean isValidPassword(String password) {
        return password != null && password.length() >= 6;
    }

    /**
     * Chuyển đổi chuỗi ngày (yyyy-MM-dd hoặc dd/MM/yyyy) sang LocalDate.
     * Trả về null nếu sai định dạng.
     */
    public static LocalDate parseDate(String text) {
        if (!isNotBlank(text)) {
            return null;
        }
        String trimmed = text.trim();
        try {
            return LocalDate.parse(trimmed, DATE_ISO);
        } catch (DateTimeParseException ignored) {
        }
        try {
            return LocalDate.parse(trimmed, DATE_VN);
        } catch (DateTimeParseException ignored) {
        }
        return null;
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "" : date.format(DATE_VN);
    }

    public static String formatDateIso(LocalDate date) {
        return date == null ? "" : date.format(DATE_ISO);
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "" : dateTime.format(DATETIME_VN);
    }

    public static String formatCurrency(BigDecimal amount) {
        if (amount == null) {
            return "0 VNĐ";
        }
        DecimalFormat df = new DecimalFormat("#,###");
        return df.format(amount) + " VNĐ";
    }

    /**
     * Cắt ngắn chuỗi dài để hiển thị đẹp trên bảng Console.
     */
    public static String truncate(String text, int maxLen) {
        if (text == null) {
            return "";
        }
        if (text.length() <= maxLen) {
            return text;
        }
        return text.substring(0, Math.max(0, maxLen - 3)) + "...";
    }
}
