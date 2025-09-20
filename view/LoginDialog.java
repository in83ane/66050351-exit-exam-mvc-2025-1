package view;

import controller.AppController;

import javax.swing.*;
import java.awt.*;

public class LoginDialog extends JDialog {
    // ช่องกรอก username และ password
    private JTextField userField;
    private JPasswordField passField;

    // Constructor สร้าง dialog สำหรับ login
    public LoginDialog(Frame parent, AppController controller) {
        super(parent, "Login", true); // modal dialog ให้ต้องปิดก่อนถึงจะใช้งาน window อื่นได้
        setSize(350, 180);
        setLocationRelativeTo(parent); // จัดให้อยู่ตรงกลาง parent
        setLayout(new BorderLayout());

        // Panel สำหรับกรอก Username/Password
        JPanel inputPanel = new JPanel(new GridLayout(2, 2, 10, 10));
        inputPanel.setBorder(BorderFactory.createEmptyBorder(20, 20, 10, 20));
        inputPanel.add(new JLabel("Username:"));
        userField = new JTextField();
        inputPanel.add(userField);

        inputPanel.add(new JLabel("Password:"));
        passField = new JPasswordField();
        inputPanel.add(passField);

        add(inputPanel, BorderLayout.CENTER);

        // Panel สำหรับปุ่ม Login และ Cancel
        JPanel buttonPanel = new JPanel();
        JButton loginBtn = new JButton("Login");
        JButton cancelBtn = new JButton("Cancel");
        buttonPanel.add(loginBtn);
        buttonPanel.add(cancelBtn);

        add(buttonPanel, BorderLayout.SOUTH);

        // กำหนด action ของปุ่ม Login
        loginBtn.addActionListener(e -> {
            String username = userField.getText();
            String password = new String(passField.getPassword());
            if (controller.login(username, password)) {
                JOptionPane.showMessageDialog(this, "Login successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dispose(); // ปิด Dialog ถ้า login สำเร็จ
            } else {
                JOptionPane.showMessageDialog(this, "Invalid username or password", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        // กำหนด action ของปุ่ม Cancel
        cancelBtn.addActionListener(e -> {
            dispose();       // ปิด dialog
            System.exit(0);  // ปิดโปรแกรมทั้งหมดถ้าไม่ login
        });
    }

    // Method สำหรับเรียกแสดง dialog
    public static void showLogin(AppController controller) {
        LoginDialog dialog = new LoginDialog(null, controller);
        dialog.setVisible(true);
    }
}
