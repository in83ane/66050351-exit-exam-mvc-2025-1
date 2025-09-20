package dao;

import model.*;
import java.io.*;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.*;

public class CSVDatabase {
    // โฟลเดอร์ที่เก็บไฟล์ CSV
    private String dataPath = "data/";

    // โหลดข้อมูล Project จากไฟล์ projects.csv
    public List<Project> loadProjects() {
        List<Project> projects = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(dataPath + "projects.csv"))) {
            String line = br.readLine(); // อ่าน header แล้วข้าม
            while ((line = br.readLine()) != null) { // อ่านแต่ละบรรทัด
                String[] t = line.split(","); // แยกข้อมูลด้วย comma
                projects.add(new Project(
                    t[0],       // projectId
                    t[1],       // ชื่อโครงการ
                    t[6],       // คำอธิบายโครงการ
                    Double.parseDouble(t[2]), // เป้าหมายเงิน
                    Double.parseDouble(t[4]), // ยอดที่ระดมได้ปัจจุบัน
                    t[5],       // หมวดหมู่
                    LocalDate.parse(t[3])     // วันหมดเขต
                ));
            }
        } catch (Exception e) {
            e.printStackTrace(); // แสดง error หากไฟล์ไม่พบหรือผิดพลาด
        }
        return projects; // คืน list ของ Project
    }

    // โหลดข้อมูลผู้ใช้จากไฟล์ users.csv
    public List<User> loadUsers() {
        List<User> users = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(dataPath + "users.csv"))) {
            String line = br.readLine(); // ข้าม header
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",");
                users.add(new User(t[0], t[1], t[2])); // userId, username, password
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return users; // คืน list ของ User
    }

    // โหลดข้อมูล RewardTier จากไฟล์ rewardtiers.csv
    public List<RewardTier> loadRewardTiers() {
        List<RewardTier> rewards = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(dataPath + "rewardtiers.csv"))) {
            String line = br.readLine(); // ข้าม header
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",");
                rewards.add(new RewardTier(
                    t[1], // projectId
                    t[2], // ชื่อ reward
                    Double.parseDouble(t[3]), // ยอดขั้นต่ำสำหรับ reward
                    Integer.parseInt(t[4])    // quota ของ reward
                ));
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return rewards; // คืน list ของ RewardTier
    }

    // โหลดข้อมูล Pledge จากไฟล์ pledges.csv
    public List<Pledge> loadPledges(List<Project> projects, List<RewardTier> rewards) {
        List<Pledge> pledges = new ArrayList<>();
        try (BufferedReader br = new BufferedReader(new FileReader(dataPath + "pledges.csv"))) {
            String line = br.readLine(); // ข้าม header
            while ((line = br.readLine()) != null) {
                String[] t = line.split(",");
                boolean success = t[6].equalsIgnoreCase("success"); // ตรวจสอบ status

                // หา reward ของ pledges หากมี
                RewardTier reward = null;
                if (!t[5].isEmpty()) { // ถ้ามี rewardId
                    for (RewardTier r : rewards) {
                        if (r.getDescription().equals(t[5])) { // match reward
                            reward = r;
                            break;
                        }
                    }
                }

                // สร้าง Pledge object
                Pledge p = new Pledge(
                    t[1], // userId
                    t[2], // projectId
                    LocalDateTime.parse(t[4]), // เวลา
                    Double.parseDouble(t[3]),  // จำนวนเงิน
                    reward, // reward ที่เลือก
                    success // สถานะ success
                );
                pledges.add(p); // เพิ่ม pledges ลง list

                // ถ้า pledges สำเร็จ ให้เพิ่มยอดรวมให้ Project
                if (success) {
                    for (Project proj : projects) {
                        if (proj.getId().equals(p.getProjectId())) {
                            proj.addPledge(p.getAmount()); // เพิ่มยอดรวม
                            break;
                        }
                    }
                }
            }
        } catch (Exception e) { 
            e.printStackTrace(); 
        }
        return pledges; // คืน list ของ Pledge
    }
}
