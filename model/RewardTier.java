package model;

public class RewardTier {
    // รหัสโครงการที่ reward นี้สังกัด
    private String projectId;
    // คำอธิบายรางวัล
    private String description;
    // ยอดสนับสนุนขั้นต่ำเพื่อรับรางวัลนี้
    private double minAmount;
    // จำนวนโควต้าที่เหลือของรางวัล
    private int quota;

    // Constructor สำหรับสร้าง RewardTier ใหม่
    public RewardTier(String projectId, String description, double minAmount, int quota) {
        this.projectId = projectId;
        this.description = description;
        this.minAmount = minAmount;
        this.quota = quota;
    }

    // getter สำหรับดึงค่าแต่ละ field
    public String getProjectId() { return projectId; }
    public String getDescription() { return description; }
    public double getMinAmount() { return minAmount; }
    public int getQuota() { return quota; }

    // ลดโควต้าลง 1 เมื่อมีผู้สนับสนุนสำเร็จ
    // คืนค่า true ถ้าลดได้, false ถ้าโควต้าเต็มหรือหมด
    public boolean reduceQuota() {
        if (quota > 0) {
            quota--;
            return true;
        }
        return false;
    }
}
