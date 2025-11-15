import javax.swing.*;
import java.awt.*;
import java.awt.event.*;

public class Main extends JFrame implements ActionListener {

    JButton studentBtn, teacherBtn, courseBtn, marksBtn, exitBtn;

    Main() {
        setTitle("College Management System");
        setSize(500, 500);
        setLayout(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        getContentPane().setBackground(Color.decode("#EDEDED"));

        // Title
        JLabel title = new JLabel("College Management System", JLabel.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 22));
        title.setBounds(50, 40, 400, 40);
        add(title);

        // Buttons
        studentBtn = new JButton("Manage Students");
        studentBtn.setBounds(150, 110, 200, 40);
        add(studentBtn);

        teacherBtn = new JButton("Manage Teachers");
        teacherBtn.setBounds(150, 170, 200, 40);
        add(teacherBtn);

        courseBtn = new JButton("Manage Courses");
        courseBtn.setBounds(150, 230, 200, 40);
        add(courseBtn);

        marksBtn = new JButton("Manage Marks / Results");
        marksBtn.setBounds(150, 290, 200, 40);
        add(marksBtn);

        exitBtn = new JButton("Exit");
        exitBtn.setBounds(150, 350, 200, 40);
        add(exitBtn);

        // Button Styles
        Font btnFont = new Font("Segoe UI", Font.PLAIN, 16);
        JButton[] btns = {studentBtn, teacherBtn, courseBtn, marksBtn, exitBtn};
        for (JButton btn : btns) {
            btn.setFont(btnFont);
            btn.setBackground(Color.decode("#D6EAF8"));
            btn.setFocusPainted(false);
        }

        // Add listeners
        studentBtn.addActionListener(this);
        teacherBtn.addActionListener(this);
        courseBtn.addActionListener(this);
        marksBtn.addActionListener(this);
        exitBtn.addActionListener(this);

        // Frame
        setLocationRelativeTo(null);
        setVisible(true);
    }

    public void actionPerformed(ActionEvent e) {
        if (e.getSource() == studentBtn) {
            new StudentFrame();
        } else if (e.getSource() == teacherBtn) {
            new TeacherFrame();
        } else if (e.getSource() == courseBtn) {
            new CourseFrame();
        } else if (e.getSource() == marksBtn) {
            new MarksFrame(); // ✅ New Marks/Result system
        } else if (e.getSource() == exitBtn) {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to exit?", "Confirm Exit", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                System.exit(0);
            }
        }
    }

    public static void main(String[] args) {
        new Main();
    }
}
