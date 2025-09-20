package view;

import model.Project;
import model.RewardTier;
import controller.AppController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class ProjectDetailPanel extends JPanel {
    private AppController controller;       // ตัว controller สำหรับเรียกใช้ method ของ model
    private Project project;                // โครงการที่กำลังแสดงรายละเอียด
    private JComboBox<String> rewardCombo;  // ComboBox สำหรับเลือก reward
    private JTextField amountField;         // ช่องกรอกจำนวนเงิน
    private ProjectListPanel projectListPanel; // ใช้เรียก refresh ตารางโครงการหลัก

    public ProjectDetailPanel(Project project, List<RewardTier> rewards, AppController controller, ProjectListPanel listPanel) {
        this.project = project;
        this.controller = controller;
        this.projectListPanel = listPanel;

        setLayout(new BorderLayout(10, 10));

        // แสดงข้อมูลโครงการ
        JPanel topPanel = new JPanel(new GridLayout(5, 1));
        topPanel.add(new JLabel("Title: " + project.getTitle()));
        topPanel.add(new JLabel("Description: " + project.getDescription()));
        topPanel.add(new JLabel("Goal: $" + project.getGoalAmount()));
        topPanel.add(new JLabel("Raised: $" + project.getRaisedAmount()));

        // progress bar แสดงสัดส่วนเงินที่ระดมได้
        JProgressBar progress = new JProgressBar(0, (int) project.getGoalAmount());
        progress.setValue((int) project.getRaisedAmount());
        progress.setStringPainted(true);
        topPanel.add(progress);

        add(topPanel, BorderLayout.NORTH);

        // สร้างตาราง reward
        DefaultTableModel rewardModel = new DefaultTableModel(new String[]{"Reward", "Min Amount", "Quota"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        JTable rewardTable = new JTable(rewardModel);
        for (RewardTier r : rewards) {
            rewardModel.addRow(new Object[]{r.getDescription(), r.getMinAmount(), r.getQuota()});
        }
        add(new JScrollPane(rewardTable), BorderLayout.CENTER);

        // ฟอร์มสำหรับ Make Pledge
        JPanel pledgePanel = new JPanel(new FlowLayout());
        amountField = new JTextField(10);
        rewardCombo = new JComboBox<>();
        rewardCombo.addItem(""); // ไม่มี reward
        for (RewardTier r : rewards) {
            rewardCombo.addItem(r.getDescription());
        }
        JButton pledgeBtn = new JButton("Make Pledge");

        pledgePanel.add(new JLabel("Amount:"));
        pledgePanel.add(amountField);
        pledgePanel.add(new JLabel("Reward:"));
        pledgePanel.add(rewardCombo);
        pledgePanel.add(pledgeBtn);

        add(pledgePanel, BorderLayout.SOUTH);

        // action เมื่อกดปุ่ม Make Pledge
        pledgeBtn.addActionListener(e -> {
            try {
                double amount = Double.parseDouble(amountField.getText());

                // หา reward ที่เลือก
                RewardTier selectedReward = null;
                String rewardDesc = (String) rewardCombo.getSelectedItem();
                if (!rewardDesc.equals("None")) {
                    selectedReward = rewards.stream()
                            .filter(r -> r.getDescription().equals(rewardDesc))
                            .findFirst()
                            .orElse(null);
                    // ตรวจสอบจำนวนเงินขั้นต่ำและ quota
                    if (selectedReward != null) {
                        if (amount < selectedReward.getMinAmount()) {
                            JOptionPane.showMessageDialog(this, 
                                "Amount is less than minimum for this reward: $" + selectedReward.getMinAmount(),
                                "Invalid amount", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                        if (selectedReward.getQuota() <= 0) {
                            JOptionPane.showMessageDialog(this,
                                "Selected reward is out of quota",
                                "Invalid reward", JOptionPane.ERROR_MESSAGE);
                            return;
                        }
                    }
                }

                // สร้าง pledge
                boolean success = controller.addPledge(
                        controller.getCurrentUser().getId(),
                        project.getId(),
                        amount,
                        rewardDesc.equals("None") ? null : rewardDesc
                );

                if (success) {
                    JOptionPane.showMessageDialog(this, "Pledge successful!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    projectListPanel.refreshAfterPledge(); // refresh ตารางหลัก
                    progress.setValue((int) project.getRaisedAmount()); // update progress bar
                } else {
                    JOptionPane.showMessageDialog(this, "Failed to pledge. Check amount or project status.", "Error", JOptionPane.ERROR_MESSAGE);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Please enter a valid number", "Invalid input", JOptionPane.ERROR_MESSAGE);
            }
        });
    }
}
