import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class StudentFrame extends JFrame implements ActionListener {
    JTextField nameField, rollNoField, courseField, branchField, yearField, semField, contactField, emailField;
    JButton addBtn, updateBtn, deleteBtn, viewBtn;
    JTable table;
    DefaultTableModel model;

    public StudentFrame() {
        setTitle("Student Management");
        setSize(800, 600);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.WHITE);

        // ---------- Input Section ----------
        JLabel nameLabel = new JLabel("Name:");
        nameLabel.setBounds(30, 30, 100, 25);
        add(nameLabel);
        nameField = new JTextField();
        nameField.setBounds(130, 30, 200, 25);
        add(nameField);

        JLabel rollLabel = new JLabel("Roll No:");
        rollLabel.setBounds(30, 65, 100, 25);
        add(rollLabel);
        rollNoField = new JTextField();
        rollNoField.setBounds(130, 65, 200, 25);
        add(rollNoField);

        JLabel courseLabel = new JLabel("Course:");
        courseLabel.setBounds(30, 100, 100, 25);
        add(courseLabel);
        courseField = new JTextField();
        courseField.setBounds(130, 100, 200, 25);
        add(courseField);

        JLabel branchLabel = new JLabel("Branch:");
        branchLabel.setBounds(30, 135, 100, 25);
        add(branchLabel);
        branchField = new JTextField();
        branchField.setBounds(130, 135, 200, 25);
        add(branchField);

        JLabel yearLabel = new JLabel("Year:");
        yearLabel.setBounds(30, 170, 100, 25);
        add(yearLabel);
        yearField = new JTextField();
        yearField.setBounds(130, 170, 200, 25);
        add(yearField);

        JLabel semLabel = new JLabel("Semester:");
        semLabel.setBounds(30, 205, 100, 25);
        add(semLabel);
        semField = new JTextField();
        semField.setBounds(130, 205, 200, 25);
        add(semField);

        JLabel contactLabel = new JLabel("Contact:");
        contactLabel.setBounds(30, 240, 100, 25);
        add(contactLabel);
        contactField = new JTextField();
        contactField.setBounds(130, 240, 200, 25);
        add(contactField);

        JLabel emailLabel = new JLabel("Email:");
        emailLabel.setBounds(30, 275, 100, 25);
        add(emailLabel);
        emailField = new JTextField();
        emailField.setBounds(130, 275, 200, 25);
        add(emailField);

        // ---------- Buttons ----------
        addBtn = new JButton("Add");
        addBtn.setBounds(30, 320, 80, 30);
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(120, 320, 90, 30);
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(220, 320, 90, 30);
        add(deleteBtn);

        viewBtn = new JButton("View Students");
        viewBtn.setBounds(130, 370, 150, 35);
        add(viewBtn);

        // ---------- Listeners ----------
        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        viewBtn.addActionListener(this);

        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addStudent();
        else if (e.getSource() == updateBtn) updateStudent();
        else if (e.getSource() == deleteBtn) deleteStudent();
        else if (e.getSource() == viewBtn) viewStudents();
    }

    // ---------- ADD ----------
    void addStudent() {
        try {
            if (nameField.getText().isEmpty() || rollNoField.getText().isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Please fill all fields!");
                return;
            }

            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "INSERT INTO students(name, roll_no, course, branch, year, semester, contact, email) VALUES (?,?,?,?,?,?,?,?)"
            );
            ps.setString(1, nameField.getText());
            ps.setString(2, rollNoField.getText());
            ps.setString(3, courseField.getText());
            ps.setString(4, branchField.getText());
            ps.setInt(5, Integer.parseInt(yearField.getText()));
            ps.setInt(6, Integer.parseInt(semField.getText()));
            ps.setString(7, contactField.getText());
            ps.setString(8, emailField.getText());
            ps.executeUpdate();
            con.close();
            JOptionPane.showMessageDialog(this, "✅ Student added successfully!");
            clearFields();
        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error adding student: " + ex.getMessage());
        }
    }

    // ---------- UPDATE ----------
    void updateStudent() {
        String rollNo = rollNoField.getText();
        if (rollNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter Roll No to update!");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement(
                "UPDATE students SET name=?, course=?, branch=?, year=?, semester=?, contact=?, email=? WHERE roll_no=?"
            );
            ps.setString(1, nameField.getText());
            ps.setString(2, courseField.getText());
            ps.setString(3, branchField.getText());
            ps.setInt(4, Integer.parseInt(yearField.getText()));
            ps.setInt(5, Integer.parseInt(semField.getText()));
            ps.setString(6, contactField.getText());
            ps.setString(7, emailField.getText());
            ps.setString(8, rollNo);
            int rows = ps.executeUpdate();
            con.close();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "✅ Student updated!");
            else
                JOptionPane.showMessageDialog(this, "⚠️ No student found with Roll No: " + rollNo);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error updating student: " + ex.getMessage());
        }
    }

    // ---------- DELETE ----------
    void deleteStudent() {
        String rollNo = rollNoField.getText();
        if (rollNo.isEmpty()) {
            JOptionPane.showMessageDialog(this, "⚠️ Please enter Roll No to delete!");
            return;
        }

        try {
            Connection con = DBConnection.getConnection();
            PreparedStatement ps = con.prepareStatement("DELETE FROM students WHERE roll_no=?");
            ps.setString(1, rollNo);
            int rows = ps.executeUpdate();
            con.close();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "🗑️ Student deleted!");
            else
                JOptionPane.showMessageDialog(this, "⚠️ No student found with Roll No: " + rollNo);

            clearFields();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error deleting student: " + ex.getMessage());
        }
    }

    // ---------- VIEW ----------
    void viewStudents() {
        try {
            Connection con = DBConnection.getConnection();
            Statement st = con.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM students");

            String[] cols = {"Student ID", "Name", "Roll No", "Course", "Branch", "Year", "Semester", "Contact", "Email"};
            DefaultTableModel model = new DefaultTableModel(cols, 0);

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getInt("student_id"),
                    rs.getString("name"),
                    rs.getString("roll_no"),
                    rs.getString("course"),
                    rs.getString("branch"),
                    rs.getInt("year"),
                    rs.getInt("semester"),
                    rs.getString("contact"),
                    rs.getString("email")
                });
            }

            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(750, 400));

            JOptionPane.showMessageDialog(this, scrollPane, "Student Details", JOptionPane.INFORMATION_MESSAGE);

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "❌ Error viewing students: " + ex.getMessage());
        }
    }

    void clearFields() {
        nameField.setText("");
        rollNoField.setText("");
        courseField.setText("");
        branchField.setText("");
        yearField.setText("");
        semField.setText("");
        contactField.setText("");
        emailField.setText("");
    }
}


