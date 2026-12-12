package util;

import org.mindrot.jbcrypt.BCrypt;

/**
 * Lớp tiện ích băm và kiểm tra mật khẩu bằng thuật toán BCrypt.
 */
public class PasswordUtil {

    private static final int WORKLOAD = 10;

    private PasswordUtil() {
    }

    /**
     * Băm mật khẩu dạng văn bản thuần sang chuỗi BCrypt.
     */
    public static String hashPassword(String plainPassword) {
        if (plainPassword == null || plainPassword.isEmpty()) {
            throw new IllegalArgumentException("Mật khẩu không được để trống.");
        }
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt(WORKLOAD));
    }

    /**
     * Kiểm tra mật khẩu nhập vào có khớp với mã băm BCrypt lưu trong CSDL hay không.
     */
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        if (plainPassword == null || hashedPassword == null || hashedPassword.isEmpty()) {
            return false;
        }
        try {
            return BCrypt.checkpw(plainPassword, hashedPassword);
        } catch (IllegalArgumentException e) {
            return false;
        }
    }
}
