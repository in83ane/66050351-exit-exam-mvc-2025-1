import controller.AppController;
import view.LoginDialog;
import view.MainFrame;

public class Main {
    public static void main(String[] args) {
        // สร้างตัว Controller สำหรับจัดการข้อมูลทั้งหมด
        AppController controller = new AppController();
        controller.loadData(); // โหลดข้อมูล Projects, Users, Rewards, และ Pledges จากไฟล์ CSV

        // แสดงหน้าต่าง Login ก่อน หาก login ไม่สำเร็จจะปิดโปรแกรม
        LoginDialog.showLogin(controller);

        // ถ้า login สำเร็จ จะเปิด MainFrame (หน้าหลักของระบบ)
        javax.swing.SwingUtilities.invokeLater(() -> {
            // สร้าง MainFrame พร้อมส่ง controller, projects และ rewards เข้าไป
            MainFrame frame = new MainFrame(controller, controller.getProjects(), controller.getRewards());
            frame.setVisible(true); // แสดงหน้าต่าง
        });
    }
}
