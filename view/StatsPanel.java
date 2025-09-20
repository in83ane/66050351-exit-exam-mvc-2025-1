package view;

import controller.AppController;

import javax.swing.*;
import java.awt.*;

public class StatsPanel extends JPanel {
    public StatsPanel(AppController controller) {
        // ใช้ BorderLayout จัด layout ของ panel
        setLayout(new BorderLayout(10, 10));

        // header แสดงชื่อหน้า Stats
        JLabel header = new JLabel("Crowdfunding Statistics", JLabel.CENTER);
        header.setFont(new Font("Arial", Font.BOLD, 20));
        add(header, BorderLayout.NORTH);

        // panel กลางสำหรับแสดง progress ของ pledges
        JPanel centerPanel = new JPanel();
        centerPanel.setLayout(new GridLayout(2, 1, 10, 10)); // 2 แถว 1 คอลัมน์

        int success = controller.getSuccessCount();   // จำนวน pledges ที่สำเร็จ
        int rejected = controller.getRejectedCount(); // จำนวน pledges ที่ถูกปฏิเสธ
        int total = success + rejected;               // รวมทั้งหมด

        // panel แสดง Successful Pledges
        JPanel successPanel = new JPanel(new BorderLayout());
        JLabel successLabel = new JLabel("Successful Pledges: " + success, JLabel.CENTER);
        successLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JProgressBar successBar = new JProgressBar(0, total); // progress bar แสดงเปอร์เซนต์
        successBar.setValue(success);                          // ตั้งค่าตามจำนวน
        successBar.setStringPainted(true);                     // แสดงตัวเลขบน bar
        successBar.setForeground(new Color(76, 175, 80));      // สีเขียว
        successPanel.add(successLabel, BorderLayout.NORTH);    // label ข้างบน
        successPanel.add(successBar, BorderLayout.CENTER);     // bar อยู่กลาง panel

        // panel แสดง Rejected Pledges
        JPanel rejectedPanel = new JPanel(new BorderLayout());
        JLabel rejectedLabel = new JLabel("Rejected Pledges: " + rejected, JLabel.CENTER);
        rejectedLabel.setFont(new Font("Arial", Font.BOLD, 16));
        JProgressBar rejectedBar = new JProgressBar(0, total);
        rejectedBar.setValue(rejected);
        rejectedBar.setStringPainted(true);
        rejectedBar.setForeground(new Color(244, 67, 54)); // สีแดง
        rejectedPanel.add(rejectedLabel, BorderLayout.NORTH);
        rejectedPanel.add(rejectedBar, BorderLayout.CENTER);

        // ใส่ successPanel และ rejectedPanel ลงใน centerPanel
        centerPanel.add(successPanel);
        centerPanel.add(rejectedPanel);

        // เพิ่ม centerPanel ลงใน panel หลัก
        add(centerPanel, BorderLayout.CENTER);

        // footer แสดงจำนวน pledges ทั้งหมด
        JLabel totalLabel = new JLabel("Total Pledges: " + total, JLabel.CENTER);
        totalLabel.setFont(new Font("Arial", Font.BOLD, 16));
        add(totalLabel, BorderLayout.SOUTH);
    }
}
