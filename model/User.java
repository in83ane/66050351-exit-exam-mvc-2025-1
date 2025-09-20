package model;

public class User {
    // รหัสผู้ใช้
    private String id;
    // ชื่อผู้ใช้สำหรับ login
    private String username;
    // รหัสผ่านของผู้ใช้
    private String password;

    // Constructor สำหรับสร้าง User ใหม่
    public User(String id, String username, String password) {
        this.id = id;
        this.username = username;
        this.password = password;
    }

    // getter สำหรับดึงค่าต่าง ๆ ของผู้ใช้
    public String getId() { return id; }
    public String getUsername() { return username; }
    public String getPassword() { return password; }
}
