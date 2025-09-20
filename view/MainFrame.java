package view;

import controller.AppController;
import model.Project;
import model.RewardTier;

import javax.swing.*;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    // Constructor สำหรับสร้าง main window ของระบบ Crowdfunding
    public MainFrame(AppController controller, List<Project> projects, List<RewardTier> rewards) {
        setTitle("Crowdfunding System"); // ชื่อหน้าต่าง
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE); // ปิดโปรแกรมเมื่อกด X
        setSize(800, 600); // กำหนดขนาดหน้าต่าง

        // สร้าง Tab Panel สำหรับจัดหน้าต่างหลายแท็บ
        JTabbedPane tabs = new JTabbedPane();

        // แท็บแรก: แสดงรายการโครงการ
        tabs.add("Projects", new ProjectListPanel(controller, projects));

        // แท็บที่สอง: แสดงสถิติ
        tabs.add("Stats", new StatsPanel(controller));

        // นำแท็บทั้งหมดไปแสดงใน center ของ JFrame
        add(tabs, BorderLayout.CENTER);
    }
}
