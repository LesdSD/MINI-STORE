package ministore;

import com.formdev.flatlaf.FlatLightLaf;
import GUI.Login;
import javax.swing.UIManager;

public class MINISTORE {
    public static void main(String[] args) {
        // 1. Cài đặt giao diện FlatLaf trơn tru ngay từ đầu
        try {
            UIManager.setLookAndFeel(new FlatLightLaf());
            // Tùy chỉnh font chữ toàn hệ thống nếu muốn (Optional)
            // UIManager.put("defaultFont", new java.awt.Font("Segoe UI", java.awt.Font.PLAIN, 14));
        } catch (Exception ex) {
            System.err.println("Failed to initialize FlatLaf");
        }

        // 2. Mở màn hình Đăng nhập
        java.awt.EventQueue.invokeLater(() -> {
            Login loginScreen = new Login();
            loginScreen.setVisible(true);
        });
    }
}