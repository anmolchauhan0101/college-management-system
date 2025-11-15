import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import javax.swing.table.DefaultTableModel;

public class TeacherFrame extends JFrame implements ActionListener {

    JTextField tIdField, nameField, subjectField, deptField, emailField;
    JButton addBtn, updateBtn, deleteBtn, viewBtn, backBtn;
    Connection conn;

    TeacherFrame() {
        setTitle("Manage Teachers");
        setSize(700, 550);
        setLayout(null);
        setDefaultCloseOperation(DISPOSE_ON_CLOSE);
        getContentPane().setBackground(Color.decode("#E8F0FE"));

        JLabel title = new JLabel("Teacher Management", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(150, 20, 400, 40);
        add(title);

        // ---------- Labels & TextFields ----------
        JLabel l1 = new JLabel("Teacher ID:");
        l1.setBounds(100, 100, 120, 30);
        add(l1);
        tIdField = new JTextField();
        tIdField.setBounds(230, 100, 300, 30);
        add(tIdField);

        JLabel l2 = new JLabel("Name:");
        l2.setBounds(100, 140, 120, 30);
        add(l2);
        nameField = new JTextField();
        nameField.setBounds(230, 140, 300, 30);
        add(nameField);

        JLabel l3 = new JLabel("Subject:");
        l3.setBounds(100, 180, 120, 30);
        add(l3);
        subjectField = new JTextField();
        subjectField.setBounds(230, 180, 300, 30);
        add(subjectField);

        JLabel l4 = new JLabel("Department:");
        l4.setBounds(100, 220, 120, 30);
        add(l4);
        deptField = new JTextField();
        deptField.setBounds(230, 220, 300, 30);
        add(deptField);

        JLabel l5 = new JLabel("Email:");
        l5.setBounds(100, 260, 120, 30);
        add(l5);
        emailField = new JTextField();
        emailField.setBounds(230, 260, 300, 30);
        add(emailField);

        // ---------- Buttons ----------
        addBtn = new JButton("Add");
        addBtn.setBounds(80, 340, 100, 40);
        add(addBtn);

        updateBtn = new JButton("Update");
        updateBtn.setBounds(190, 340, 100, 40);
        add(updateBtn);

        deleteBtn = new JButton("Delete");
        deleteBtn.setBounds(300, 340, 100, 40);
        add(deleteBtn);

        viewBtn = new JButton("View Teachers");
        viewBtn.setBounds(410, 340, 140, 40);
        add(viewBtn);

        backBtn = new JButton("Back");
        backBtn.setBounds(560, 340, 90, 40);
        add(backBtn);

        // ---------- Action Listeners ----------
        addBtn.addActionListener(this);
        updateBtn.addActionListener(this);
        deleteBtn.addActionListener(this);
        viewBtn.addActionListener(this);
        backBtn.addActionListener(this);

        setLocationRelativeTo(null);
        setVisible(true);

        connectToDatabase();
    }

    // ---------- Database Connection ----------
    void connectToDatabase() {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            conn = DriverManager.getConnection(
                "jdbc:mysql://localhost:3306/college_db",
                "root",
                "anmol0001"
            );
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Database Connection Error: " + e.getMessage());
        }
    }

    // ---------- Button Actions ----------
    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == addBtn) addTeacher();
        else if (e.getSource() == updateBtn) updateTeacher();
        else if (e.getSource() == deleteBtn) deleteTeacher();
        else if (e.getSource() == viewBtn) viewTeachers();
        else if (e.getSource() == backBtn) dispose();
    }

    // ---------- ADD ----------
    void addTeacher() {
        try {
            String sql = "INSERT INTO teachers (teacher_id, name, subject, department, email) VALUES (?, ?, ?, ?, ?)";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, tIdField.getText());
            ps.setString(2, nameField.getText());
            ps.setString(3, subjectField.getText());
            ps.setString(4, deptField.getText());
            ps.setString(5, emailField.getText());

            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "✅ Teacher added successfully!");
            else
                JOptionPane.showMessageDialog(this, "⚠️ Failed to add teacher!");

            clearFields();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error: " + ex.getMessage());
        }
    }

    // ---------- UPDATE ----------
    void updateTeacher() {
        try {
            String teacherId = tIdField.getText();
            if (teacherId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Please enter Teacher ID to update!");
                return;
            }

            String sql = "UPDATE teachers SET name=?, subject=?, department=?, email=? WHERE teacher_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, nameField.getText());
            ps.setString(2, subjectField.getText());
            ps.setString(3, deptField.getText());
            ps.setString(4, emailField.getText());
            ps.setString(5, teacherId);

            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "✅ Teacher updated successfully!");
            else
                JOptionPane.showMessageDialog(this, "⚠️ No teacher found with ID: " + teacherId);

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error updating teacher: " + ex.getMessage());
        }
    }

    // ---------- DELETE ----------
    void deleteTeacher() {
        try {
            String teacherId = tIdField.getText();
            if (teacherId.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Please enter Teacher ID to delete!");
                return;
            }

            String sql = "DELETE FROM teachers WHERE teacher_id=?";
            PreparedStatement ps = conn.prepareStatement(sql);
            ps.setString(1, teacherId);
            int rows = ps.executeUpdate();
            ps.close();

            if (rows > 0)
                JOptionPane.showMessageDialog(this, "🗑️ Teacher deleted successfully!");
            else
                JOptionPane.showMessageDialog(this, "⚠️ No teacher found with ID: " + teacherId);

            clearFields();

        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error deleting teacher: " + ex.getMessage());
        }
    }

    // ---------- VIEW ----------
    void viewTeachers() {
        try {
            Statement st = conn.createStatement();
            ResultSet rs = st.executeQuery("SELECT * FROM teachers");

            DefaultTableModel model = new DefaultTableModel();
            model.addColumn("Teacher ID");
            model.addColumn("Name");
            model.addColumn("Subject");
            model.addColumn("Department");
            model.addColumn("Email");

            while (rs.next()) {
                model.addRow(new Object[]{
                    rs.getString("teacher_id"),
                    rs.getString("name"),
                    rs.getString("subject"),
                    rs.getString("department"),
                    rs.getString("email")
                });
            }

            JTable table = new JTable(model);
            JScrollPane scrollPane = new JScrollPane(table);
            scrollPane.setPreferredSize(new Dimension(600, 300));

            JOptionPane.showMessageDialog(this, scrollPane, "All Teachers", JOptionPane.PLAIN_MESSAGE);

            rs.close();
            st.close();

        } catch (Exception ex) {
            JOptionPane.showMessageDialog(this, "Error while fetching teachers: " + ex.getMessage());
        }
    }

    // ---------- CLEAR ----------
    void clearFields() {
        tIdField.setText("");
        nameField.setText("");
        subjectField.setText("");
        deptField.setText("");
        emailField.setText("");
    }

    public static void main(String[] args) {
        new TeacherFrame();
    }
}

