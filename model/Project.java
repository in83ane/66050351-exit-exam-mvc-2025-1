package model;

import java.time.LocalDate;

public class Project {
    // รหัสโครงการ (8 หลัก)
    private String id;
    // ชื่อโครงการ
    private String title;
    // คำอธิบายโครงการ
    private String description;
    // เป้าหมายยอดระดมทุน
    private double goalAmount;
    // ยอดที่ระดมได้ปัจจุบัน
    private double raisedAmount;
    // หมวดหมู่ของโครงการ (เช่น Technology, Education)
    private String category;
    // วันสิ้นสุดโครงการ
    private LocalDate deadline;

    // Constructor สำหรับสร้าง Project ใหม่
    public Project(String id, String title, String description, double goalAmount, double raisedAmount, String category, LocalDate deadline) {
        this.id = id;
        this.title = title;
        this.description = description;
        this.goalAmount = goalAmount;
        this.raisedAmount = raisedAmount;
        this.category = category;
        this.deadline = deadline;
    }

    // getter สำหรับดึงค่าแต่ละ field
    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getDescription() { return description; }
    public double getGoalAmount() { return goalAmount; }
    public double getRaisedAmount() { return raisedAmount; }
    public String getCategory() { return category; }
    public LocalDate getDeadline() { return deadline; }

    // เพิ่มยอดสนับสนุนเข้ากับยอดปัจจุบัน
    public void addPledge(double amount) { this.raisedAmount += amount; }

    // ตรวจสอบว่าโครงการยังไม่หมดเวลา (true = ยัง active)
    public boolean isActive() { return LocalDate.now().isBefore(deadline); }
}
