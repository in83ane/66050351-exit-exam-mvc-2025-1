package controller;

import dao.CSVDatabase;
import model.*;
import javax.swing.*;
import java.io.PrintWriter;
import java.time.LocalDateTime;
import java.util.*;
import java.util.stream.Collectors;

public class AppController {
    private CSVDatabase db; // ตัวจัดการการอ่าน/เขียนไฟล์ CSV
    private List<Project> projects; // เก็บโครงการทั้งหมด
    private List<User> users; // เก็บผู้ใช้ทั้งหมด
    private List<RewardTier> rewards; // เก็บ reward tiers ทั้งหมด
    private List<Pledge> pledges; // เก็บ pledges ทั้งหมด
    private User currentUser; // user ที่ login อยู่ตอนนี้

    private int successCount = 0;   // นับจำนวน pledges สำเร็จ
    private int rejectedCount = 0;  // นับจำนวน pledges ถูกปฏิเสธ
    private String dataPath = "data/"; // path สำหรับไฟล์ CSV

    // Listener สำหรับรีเฟรช ProjectListPanel
    private Runnable projectListRefreshListener;

    // constructor
    public AppController() {
        db = new CSVDatabase(); // สร้าง instance CSVDatabase
    }

    // โหลดข้อมูลทั้งหมดจาก CSV และคำนวณยอดรวม/สถิติ
    public void loadData() {
        projects = db.loadProjects();       // โหลดโครงการ
        users = db.loadUsers();             // โหลดผู้ใช้
        rewards = db.loadRewardTiers();     // โหลด reward tiers
        pledges = db.loadPledges(projects, rewards); // โหลด pledges

        // นับจำนวน pledges ที่สำเร็จและถูกปฏิเสธ
        successCount = 0;
        rejectedCount = 0;
        for (Pledge p : pledges) {
            if (p.isSuccess()) successCount++;
            else rejectedCount++;
        }

        // อัปเดตยอดรวมเงินในแต่ละ Project จาก pledges ที่สำเร็จ
        for (Pledge p : pledges) {
            if (p.isSuccess()) {
                for (Project proj : projects) {
                    if (proj.getId().equals(p.getProjectId())) {
                        proj.addPledge(p.getAmount());
                    }
                }
            }
        }
    }

    // ตรวจสอบ login ของผู้ใช้
    public boolean login(String username, String password) {
        for (User u : users) {
            if (u.getUsername().equals(username) && u.getPassword().equals(password)) {
                currentUser = u; // กำหนด current user
                return true;     // login สำเร็จ
            }
        }
        return false; // login ล้มเหลว
    }

    public User getCurrentUser() { return currentUser; }

    // ดึง reward ตาม projectId
    public List<RewardTier> getRewardsByProject(String projectId) {
        return rewards.stream()
                .filter(r -> r.getProjectId().equals(projectId))
                .collect(Collectors.toList());
    }

    public int getSuccessCount() { return successCount; }
    public int getRejectedCount() { return rejectedCount; }

    public List<Project> getProjects() { return projects; }
    public List<RewardTier> getRewards() { return rewards; }

    // กำหนด listener สำหรับรีเฟรช ProjectListPanel
    public void setProjectListRefreshListener(Runnable listener) {
        this.projectListRefreshListener = listener;
    }

    // เรียก listener เพื่อรีเฟรช ProjectListPanel
    public void notifyProjectListUpdated() {
        if (projectListRefreshListener != null) projectListRefreshListener.run();
    }

    // เพิ่ม pledge ใหม่ พร้อมตรวจสอบเงื่อนไขต่างๆ
    public boolean addPledge(String userId, String projectId, double amount, String rewardId) {
        // หา project ตาม ID
        Project proj = projects.stream()
                .filter(p -> p.getId().equals(projectId))
                .findFirst()
                .orElse(null);

        // ถ้าไม่เจอ project
        if (proj == null) {
            JOptionPane.showMessageDialog(null, "Project not found.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // เช็คว่าโครงการยัง active หรือไม่ (ไม่หมดเวลา)
        if (!proj.isActive()) {
            JOptionPane.showMessageDialog(null, "Cannot pledge: Project has ended.", "Error", JOptionPane.ERROR_MESSAGE);
            return false;
        }

        // หา reward หากมี rewardId
        RewardTier reward = null;
        if (rewardId != null && !rewardId.isEmpty()) {
            reward = rewards.stream()
                    .filter(r -> r.getDescription().equals(rewardId))
                    .findFirst()
                    .orElse(null);

            if (reward != null) {
                // เช็ค quota ของ reward
                if (reward.getQuota() <= 0) {
                    JOptionPane.showMessageDialog(null, "Cannot pledge: Reward quota is full.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
                // เช็คว่า amount >= minAmount ของ reward
                if (amount < reward.getMinAmount()) {
                    JOptionPane.showMessageDialog(null, "Cannot pledge: Amount less than minimum for selected reward.", "Error", JOptionPane.ERROR_MESSAGE);
                    return false;
                }
            }
        }

        // สร้าง pledge ใหม่
        Pledge pledge = new Pledge(userId, projectId, LocalDateTime.now(), amount, reward, true);
        pledges.add(pledge);           // เพิ่มลงใน list pledges
        proj.addPledge(amount);         // อัปเดตยอดรวม project
        successCount++;                 // นับจำนวน success

        if (reward != null) reward.reduceQuota(); // ลด quota ของ reward

        savePledges();                   // บันทึก CSV
        notifyProjectListUpdated();      // รีเฟรช ProjectListPanel

        return true;                     // เพิ่ม pledge สำเร็จ
    }

    // บันทึก pledges ลงไฟล์ CSV
    private void savePledges() {
        try (PrintWriter pw = new PrintWriter(dataPath + "pledges.csv")) {
            pw.println("pledgeId,userId,projectId,amount,time,rewardId,status");
            int counter = 1;
            for (Pledge p : pledges) {
                String rewardDesc = p.getReward() != null ? p.getReward().getDescription() : "";
                String status = p.isSuccess() ? "success" : "rejected";
                pw.println("P" + counter++ + "," + p.getUserId() + "," + p.getProjectId() + "," +
                        p.getAmount() + "," + p.getTime() + "," + rewardDesc + "," + status);
            }
        } catch (Exception e) {
            e.printStackTrace(); // แสดง error หากบันทึก CSV ไม่สำเร็จ
        }
    }
}
