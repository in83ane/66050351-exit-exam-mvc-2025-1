package model;

import java.time.LocalDateTime;

public class Pledge {
    // รหัสผู้ใช้ที่สนับสนุน
    private String userId;
    // รหัสโครงการที่สนับสนุน
    private String projectId;
    // เวลาในการสนับสนุน
    private LocalDateTime time;
    // จำนวนเงินที่สนับสนุน
    private double amount;
    // รางวัลที่เลือก (ถ้ามี)
    private RewardTier reward;
    // สถานะว่าการสนับสนุนสำเร็จหรือไม่
    private boolean success;

    // Constructor สำหรับสร้าง Pledge ใหม่
    public Pledge(String userId, String projectId, LocalDateTime time, double amount, RewardTier reward, boolean success) {
        this.userId = userId;
        this.projectId = projectId;
        this.time = time;
        this.amount = amount;
        this.reward = reward;
        this.success = success;
    }

    // getter สำหรับดึงค่าแต่ละ field
    public String getUserId() { return userId; }
    public String getProjectId() { return projectId; }
    public LocalDateTime getTime() { return time; }
    public double getAmount() { return amount; }
    public RewardTier getReward() { return reward; }
    public boolean isSuccess() { return success; }
}
