package view;

import model.Project;
import model.RewardTier;
import controller.AppController;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.stream.Collectors;

public class ProjectListPanel extends JPanel {
    private JTable table;                // ตารางแสดงโครงการ
    private DefaultTableModel tableModel; // model ของตาราง
    private JTextField searchField;      // ช่องค้นหา
    private JComboBox<String> categoryFilter; // dropdown เลือกหมวดหมู่
    private JComboBox<String> sortFilter;     // dropdown เลือกการ sort
    private List<Project> allProjects;   // list โครงการทั้งหมด
    private AppController controller;    // controller สำหรับเรียกใช้ model

    public ProjectListPanel(AppController controller, List<Project> projects) {
        this.controller = controller;
        this.allProjects = projects;

        setLayout(new BorderLayout());

        // panel ด้านบนสำหรับ search, filter, sort และ refresh
        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchField = new JTextField(15);
        categoryFilter = new JComboBox<>(new String[] { "All", "Technology", "Education", "Environment", "Art" });
        sortFilter = new JComboBox<>(new String[] { "Newest", "Ending Soon", "Most Funded" });
        JButton applyBtn = new JButton("Apply");
        JButton refreshBtn = new JButton("Refresh"); // ปุ่ม refresh

        topPanel.add(new JLabel("Search:"));
        topPanel.add(searchField);
        topPanel.add(new JLabel("Category:"));
        topPanel.add(categoryFilter);
        topPanel.add(new JLabel("Sort By:"));
        topPanel.add(sortFilter);
        topPanel.add(applyBtn);
        topPanel.add(refreshBtn);

        add(topPanel, BorderLayout.NORTH);

        // apply button ใช้กรองข้อมูล
        applyBtn.addActionListener(e -> applyFilter());

        // refresh button อัพเดตตารางเหมือน apply
        refreshBtn.addActionListener(e -> applyFilter());

        // สร้างตารางแสดงข้อมูลโครงการ
        tableModel = new DefaultTableModel(
                new String[] { "Project ID", "Title", "Category", "Goal", "Raised", "Deadline", "Action" }, 0) {
            public boolean isCellEditable(int row, int column) {
                return column == 6; // editable เฉพาะ column Action
            }
        };
        table = new JTable(tableModel);
        refreshTable(allProjects); // แสดงข้อมูลทั้งหมดตอนเริ่ม

        // แปลง column Action ให้เป็นปุ่ม
        table.getColumn("Action").setCellRenderer(new ButtonRenderer());
        table.getColumn("Action").setCellEditor(new ButtonEditor(new JCheckBox()));

        add(new JScrollPane(table), BorderLayout.CENTER);

        // refresh ปุ่มอีกครั้งเพื่อความแน่นอน
        refreshBtn.addActionListener(e -> applyFilter());
    }

    // กรองข้อมูลตาม search, category และ sort
    private void applyFilter() {
        String keyword = searchField.getText().toLowerCase();
        List<Project> filtered = allProjects.stream()
                .filter(p -> p.getTitle().toLowerCase().contains(keyword)
                        || p.getId().toLowerCase().contains(keyword))
                .filter(p -> categoryFilter.getSelectedItem().equals("All")
                        || p.getCategory().equals(categoryFilter.getSelectedItem()))
                .collect(Collectors.toList());

        String sort = (String) sortFilter.getSelectedItem();
        if ("Newest".equals(sort)) {
            filtered.sort((a, b) -> b.getDeadline().compareTo(a.getDeadline())); // ใหม่สุดก่อน
        } else if ("Ending Soon".equals(sort)) {
            filtered.sort((a, b) -> a.getDeadline().compareTo(b.getDeadline())); // ใกล้หมดก่อน
        } else if ("Most Funded".equals(sort)) {
            filtered.sort((a, b) -> Double.compare(b.getRaisedAmount(), a.getRaisedAmount())); // ยอดมากก่อน
        }

        refreshTable(filtered);
    }

    // อัพเดตข้อมูลในตาราง
    private void refreshTable(List<Project> projects) {
        tableModel.setRowCount(0); // ลบข้อมูลเก่า
        for (Project p : projects) {
            tableModel.addRow(new Object[] { p.getId(), p.getTitle(), p.getCategory(),
                    p.getGoalAmount(), p.getRaisedAmount(), p.getDeadline(), "View Details" });
        }
    }

    // renderer สำหรับปุ่มใน column Action
    class ButtonRenderer extends JButton implements javax.swing.table.TableCellRenderer {
        public ButtonRenderer() {
            setOpaque(true);
        }

        public Component getTableCellRendererComponent(JTable table, Object value,
                boolean isSelected, boolean hasFocus, int row, int column) {
            setText((value == null) ? "" : value.toString());
            return this;
        }
    }

    // editor สำหรับปุ่มใน column Action
    class ButtonEditor extends DefaultCellEditor {
        protected JButton button;
        private String label;
        private boolean clicked;
        private int row;

        public ButtonEditor(JCheckBox checkBox) {
            super(checkBox);
            button = new JButton();
            button.setOpaque(true);
            button.addActionListener(e -> fireEditingStopped()); // กดปุ่มแล้ว stop edit
        }

        public Component getTableCellEditorComponent(JTable table, Object value,
                boolean isSelected, int row, int column) {
            this.row = row;
            label = (value == null) ? "" : value.toString();
            button.setText(label);
            clicked = true;
            return button;
        }

        public Object getCellEditorValue() {
            if (clicked) {
                String projectId = (String) table.getValueAt(row, 0); // ดึง projectId จากตาราง
                Project p = allProjects.stream()
                        .filter(proj -> proj.getId().equals(projectId))
                        .findFirst()
                        .orElse(null);
                if (p != null) {
                    // เปิดหน้าต่างรายละเอียดโครงการ
                    ProjectDetailPanel detailPanel = new ProjectDetailPanel(p,
                            controller.getRewardsByProject(p.getId()), controller, null);
                    JFrame detailFrame = new JFrame("Project Details");
                    detailFrame.add(detailPanel);
                    detailFrame.setSize(800, 600);
                    detailFrame.setVisible(true);
                }
            }
            clicked = false;
            return label;
        }

        public boolean stopCellEditing() {
            clicked = false;
            return super.stopCellEditing();
        }
    }

    // เรียกใช้หลังทำ pledge เพื่อ refresh ตาราง
    public void refreshAfterPledge() {
        applyFilter();
    }
}
