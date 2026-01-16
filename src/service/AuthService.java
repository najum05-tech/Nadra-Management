package service;

/**
 * Simple AuthService for admin authentication.
 */
public class AuthService {
    // In a real app, use secure password storage. For demo, hardcoded credentials.
    private final String adminUser = "admin";
    private final String adminPass = "admin123";

    public boolean login(String username, String password) {
        if (username == null || password == null) return false;
        return adminUser.equals(username) && adminPass.equals(password);
    }
}
