import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.util.HashMap;

public class MarksFrame extends JFrame implements ActionListener {
    JComboBox<String> studentBox, courseBox, examTypeBox;
    JTextField subjectField, marksField, totalField;
    JButton addBtn, viewBtn, updateBtn, deleteBtn, backBtn;
    JTable table;
    DefaultTableModel model;
    HashMap<String, Integer> studentMap = new HashMap<>();
    HashMap<String, Integer> courseMap = new HashMap<>();
    Connection conn;

    MarksFrame() {
        setTitle("Marks Management System");
        setSize(950, 600);
        setLayout(null);
        getContentPane().setBackground(Color.decode("#EDEDED"));
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel title = new JLabel("Manage Student Marks", JLabel.CENTER);
        title.setFont(new Font("Arial", Font.BOLD, 20));
        title.setBounds(300, 15, 350, 40);
        add(title);

        JLabel studentLbl = new JLabel("Student:");
        studentLbl.setBounds(50, 80, 100, 25);
        add(studentLbl);

        studentBox = new JComboBox<>();
        studentBox.setBounds(130, 80, 200, 25);
        studentBox.addItem("-- Select Student --");
        add(studentBox);

        JLabel courseLbl = new JLabel("Course:");
        courseLbl.setBounds(400, 80, 100, 25);
        add(courseLbl);

        courseBox = new JComboBox<>();
        courseBox.setBounds(480, 80, 200, 25);
        courseBox.addItem("-- Select Course --");
        add(courseBox);

        JLabel subjectLbl = new JLabel("Subject:");
        subjectLbl.setBounds(50, 130, 100, 25);
        add(subjectLbl);

        subjectField = new JTextField();
        subjectField.setBounds(130, 130, 200, 25);
        add(subjectField);

        JLabel marksLbl = new JLabel("Marks Obtained:");
        marksLbl.setBounds(400, 130, 120, 25);
        add(marksLbl);

        marksField = new JTextField();
        marksField.setBounds(530, 130, 150, 25);
        add(marksField);

        JLabel totalLbl = new JLabel("Total Marks:");
        totalLbl.setBounds(50, 180, 100, 25);
        add(totalLbl);

        totalField = new JTextField();
        totalField.setBounds(130, 180, 200, 25);
        add(totalField);

        JLabel examLbl = new JLabel("Exam Type:");
        examLbl.setBounds(400, 180, 100, 25);
        add(examLbl);

        examTypeBox = new JComboBox<>(new String[]{"-- Select Exam Type --", "Midterm", "Final", "Internal"});
        examTypeBox.setBounds(480, 180, 200, 25);
        add(examTypeBox);

        // Buttons
        addBtn = new JButton("Add Marks");
        addBtn.setBounds(100, 240, 130, 35);
        add(addBtn);

        viewBtn = new JButton("View Marks");
        viewBtn.setBounds(250, 240, 130, 35);
        add(viewBtn);

        updateBtn = new JButton("Update Marks");
        updateBtn.setBounds(400, 240, 150, 35);
        add(updateBtn);

        deleteBtn = new JButton("Delete Marks");
        deleteBtn.setBounds(570, 240, 150, 35);
        add(deleteBtn);

        backBtn = new JButton("Back");
        backBtn.setBounds(740, 240, 100, 35);
        add(backBtn);

        // Table setup
        model = new DefaultTableModel(new String[]{"ID", "Student", "Course", "Subject", "Obtained", "Total", "Exam"}, 0);
        table = new JTable(model);
        JScrollPane scroll = new JScrollPane(table);
        scroll.setBounds(50, 300, 850, 220);
        add(scroll);

        // Action listeners
        addBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        backBtn.addActionListener(this);
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int row = table.getSelectedRow();
                if (row != -1) {
                    subjectField.setText(model.getValueAt(row, 3).toString());
                    marksField.setText(model.getValueAt(row, 4).toString());
                    totalField.setText(model.getValueAt(row, 5).toString());
                    examTypeBox.setSelectedItem(model.getValueAt(row, 6).toString());
                    studentBox.setSelectedItem(model.getValueAt(row, 1).toString());
                    courseBox.setSelectedItem(model.getValueAt(row, 2).toString());
                }
            }
        });

        connectDB();
        loadStudents();
        loadCourses();

        setLocationRelativeTo(null);
        setVisible(true);
    }

    // ---------- DATABASE CONNECTION ----------
    void connectDB() {
        try {
            conn = DriverManager.getConnection("jdbc:mysql://localhost:3306/college_db", "root", "anmol0001");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Database connection failed: " + ex.getMessage());
        }
    }

    // ---------- LOAD STUDENTS ----------
    void loadStudents() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT student_id, name FROM students");
            while (rs.next()) {
                String name = rs.getString("name");
                int id = rs.getInt("student_id");
                studentBox.addItem(name);
                studentMap.put(name, id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading students: " + ex.getMessage());
        }
    }

    // ---------- LOAD COURSES ----------
    void loadCourses() {
        try {
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery("SELECT course_id, course_name FROM courses");
            while (rs.next()) {
                String name = rs.getString("course_name");
                int id = rs.getInt("course_id");
                courseBox.addItem(name);
                courseMap.put(name, id);
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading courses: " + ex.getMessage());
        }
    }

    // ---------- ADD MARKS ----------
    void addMarks() {
        try {
            String studentName = (String) studentBox.getSelectedItem();
            String courseName = (String) courseBox.getSelectedItem();
            String subject = subjectField.getText();
            String examType = (String) examTypeBox.getSelectedItem();

            if (studentName == null || studentName.startsWith("--") || courseName == null || courseName.startsWith("--") || examType.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Please select valid student, course and exam type!");
                return;
            }

            int studentId = studentMap.get(studentName);
            int courseId = courseMap.get(courseName);
            int marksObt = Integer.parseInt(marksField.getText());
            int totalMarks = Integer.parseInt(totalField.getText());

            PreparedStatement pst = conn.prepareStatement(
                "INSERT INTO marks (student_id, course_id, subject_name, marks_obtained, total_marks, exam_type) VALUES (?, ?, ?, ?, ?, ?)");
            pst.setInt(1, studentId);
            pst.setInt(2, courseId);
            pst.setString(3, subject);
            pst.setInt(4, marksObt);
            pst.setInt(5, totalMarks);
            pst.setString(6, examType);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Marks added successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error adding marks: " + ex.getMessage());
        }
    }

    // ---------- VIEW MARKS ----------
    void viewMarks() {
        try {
            model.setRowCount(0);
            String sql = "SELECT m.marks_id, s.name AS student, c.course_name AS course, m.subject_name, m.marks_obtained, m.total_marks, m.exam_type " +
                         "FROM marks m JOIN students s ON m.student_id=s.student_id JOIN courses c ON m.course_id=c.course_id";
            Statement stmt = conn.createStatement();
            ResultSet rs = stmt.executeQuery(sql);
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("marks_id"),
                    rs.getString("student"),
                    rs.getString("course"),
                    rs.getString("subject_name"),
                    rs.getInt("marks_obtained"),
                    rs.getInt("total_marks"),
                    rs.getString("exam_type")
                });
            }
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error loading marks: " + ex.getMessage());
        }
    }

    // ---------- UPDATE MARKS ----------
    void updateMarks() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to update!");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);
            String subject = subjectField.getText();
            int obtained = Integer.parseInt(marksField.getText());
            int total = Integer.parseInt(totalField.getText());
            String exam = (String) examTypeBox.getSelectedItem();

            PreparedStatement pst = conn.prepareStatement(
                "UPDATE marks SET subject_name=?, marks_obtained=?, total_marks=?, exam_type=? WHERE marks_id=?");
            pst.setString(1, subject);
            pst.setInt(2, obtained);
            pst.setInt(3, total);
            pst.setString(4, exam);
            pst.setInt(5, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "Marks updated successfully!");
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error updating marks: " + ex.getMessage());
        }
    }

    // ---------- DELETE MARKS ----------
    void deleteMarks() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a record to delete!");
            return;
        }

        try {
            int id = (int) model.getValueAt(row, 0);
            PreparedStatement pst = conn.prepareStatement("DELETE FROM marks WHERE marks_id=?");
            pst.setInt(1, id);
            pst.executeUpdate();
            JOptionPane.showMessageDialog(this, "Record deleted successfully!");
            viewMarks();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error deleting marks: " + ex.getMessage());
        }
    }

    // ---------- BUTTON ACTIONS ----------
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addMarks();
        else if (e.getSource() == viewBtn) viewMarks();
        else if (e.getSource() == updateBtn) updateMarks();
        else if (e.getSource() == deleteBtn) deleteMarks();
        else if (e.getSource() == backBtn) dispose();
    }

    public static void main(String[] args) {
        new MarksFrame();
    }
}
