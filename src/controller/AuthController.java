package controller;

import model.Student;
import model.User;
import service.AuthService;

/**
 * Controller điều phối các thao tác xác thực (đăng nhập, đăng ký, đổi mật khẩu).
 */
public class AuthController {

    private final AuthService authService = new AuthService();

    public User login(String username, String password) throws Exception {
        return authService.login(username, password);
    }

    public Student registerStudent(String username, String password, Student student) throws Exception {
        return authService.registerStudent(username, password, student);
    }

    public void changePassword(User currentUser, String oldPassword, String newPassword) throws Exception {
        authService.changePassword(currentUser, oldPassword, newPassword);
    }
}
