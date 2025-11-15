import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;

public class CourseFrame extends JFrame implements ActionListener {
    JTextField courseNameField, durationField, creditsField;
    JButton addBtn, viewBtn, refreshBtn, editBtn, deleteBtn;
    JTable table;
    DefaultTableModel model;

    public CourseFrame() {
        setTitle("Manage Courses");
        setSize(650, 550);
        setLayout(null);
        getContentPane().setBackground(Color.WHITE);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);

        JLabel lblTitle = new JLabel("Course Management", JLabel.CENTER);
        lblTitle.setFont(new Font("Arial", Font.BOLD, 18));
        lblTitle.setBounds(150, 20, 300, 30);
        add(lblTitle);

        JLabel lblName = new JLabel("Course Name:");
        lblName.setBounds(50, 80, 120, 25);
        add(lblName);
        courseNameField = new JTextField();
        courseNameField.setBounds(180, 80, 150, 25);
        add(courseNameField);

        JLabel lblDuration = new JLabel("Duration:");
        lblDuration.setBounds(50, 120, 120, 25);
        add(lblDuration);
        durationField = new JTextField();
        durationField.setBounds(180, 120, 150, 25);
        add(durationField);

        JLabel lblCredits = new JLabel("Credits:");
        lblCredits.setBounds(50, 160, 120, 25);
        add(lblCredits);
        creditsField = new JTextField();
        creditsField.setBounds(180, 160, 150, 25);
        add(creditsField);

        addBtn = new JButton("Add Course");
        addBtn.setBounds(360, 80, 150, 30);
        add(addBtn);

        editBtn = new JButton("Edit");
        editBtn.setBounds(360, 120, 150, 30);
        add(editBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(360, 160, 150, 30);
        add(deleteBtn);

        refreshBtn = new JButton("Refresh");
        refreshBtn.setBounds(360, 200, 150, 30);
        add(refreshBtn);

        // Table setup
        String[] columns = {"Course ID", "Course Name", "Duration", "Credits"};
        model = new DefaultTableModel(columns, 0);
        table = new JTable(model);
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBounds(50, 250, 550, 200);
        add(scrollPane);

        addBtn.addActionListener(this);
        editBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        refreshBtn.addActionListener(this);

        loadCourses();

        // Click row to fill fields for editing
        table.addMouseListener(new MouseAdapter() {
            public void mouseClicked(MouseEvent e) {
                int i = table.getSelectedRow();
                if (i != -1) {
                    courseNameField.setText(model.getValueAt(i, 1).toString());
                    durationField.setText(model.getValueAt(i, 2).toString());
                    creditsField.setText(model.getValueAt(i, 3).toString());
                }
            }
        });

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) {
            addCourse();
        } else if (e.getSource() == editBtn) {
            editCourse();
        } else if (e.getSource() == deleteBtn) {
            deleteCourse();
        } else if (e.getSource() == refreshBtn) {
            loadCourses();
        }
    }

    private void addCourse() {
        String name = courseNameField.getText();
        String duration = durationField.getText();
        String credits = creditsField.getText();

        if (name.isEmpty() || duration.isEmpty() || credits.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!");
            return;
        }

        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/college_db", "root", "anmol0001");
            String query = "INSERT INTO courses (course_name, duration, credits) VALUES (?, ?, ?)";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, name);
            pst.setString(2, duration);
            pst.setInt(3, Integer.parseInt(credits));
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "✅ Course added successfully!");
            con.close();

            loadCourses();
            clearFields();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void editCourse() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a course to edit!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        String name = courseNameField.getText();
        String duration = durationField.getText();
        String credits = creditsField.getText();

        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/college_db", "root", "anmol0001");
            String query = "UPDATE courses SET course_name=?, duration=?, credits=? WHERE course_id=?";
            PreparedStatement pst = con.prepareStatement(query);
            pst.setString(1, name);
            pst.setString(2, duration);
            pst.setInt(3, Integer.parseInt(credits));
            pst.setInt(4, id);
            pst.executeUpdate();

            JOptionPane.showMessageDialog(this, "✏️ Course updated successfully!");
            con.close();

            loadCourses();
            clearFields();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    private void deleteCourse() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Select a course to delete!");
            return;
        }

        int id = Integer.parseInt(model.getValueAt(row, 0).toString());
        int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete this course?", "Confirm", JOptionPane.YES_NO_OPTION);

        if (confirm == JOptionPane.YES_OPTION) {
            try {
                Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/college_db", "root", "anmol0001");
                String query = "DELETE FROM courses WHERE course_id=?";
                PreparedStatement pst = con.prepareStatement(query);
                pst.setInt(1, id);
                pst.executeUpdate();

                JOptionPane.showMessageDialog(this, "🗑️ Course deleted successfully!");
                con.close();

                loadCourses();
                clearFields();
            } catch (Exception ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
            }
        }
    }

    private void loadCourses() {
        model.setRowCount(0);
        try {
            Connection con = DriverManager.getConnection("jdbc:mysql://localhost:3306/college_db", "root", "anmol0001");
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM courses");
            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("course_id"),
                    rs.getString("course_name"),
                    rs.getString("duration"),
                    rs.getInt("credits")
                });
            }
            con.close();
        } catch (Exception ex) {
            ex.printStackTrace();
            JOptionPane.showMessageDialog(this, "Error loading courses: " + ex.getMessage());
        }
    }

    private void clearFields() {
        courseNameField.setText("");
        durationField.setText("");
        creditsField.setText("");
    }
}

