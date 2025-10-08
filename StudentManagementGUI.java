import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.io.*;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;

class Student {
    private String name;
    private String rollNumber;
    private String grade;
    private int age;

    public Student(String name, String rollNumber, String grade, int age) {
        this.name = name;
        this.rollNumber = rollNumber;
        this.grade = grade;
        this.age = age;
    }

    // Getters and setters
    public String getName() { return name; }
    public String getRollNumber() { return rollNumber; }
    public String getGrade() { return grade; }
    public int getAge() { return age; }

    public void setName(String name) { this.name = name; }
    public void setRollNumber(String rollNumber) { this.rollNumber = rollNumber; }
    public void setGrade(String grade) { this.grade = grade; }
    public void setAge(int age) { this.age = age; }
}

class StudentManagementSystem {
    private ArrayList<Student> students = new ArrayList<>();

    public void addStudent(Student s) { students.add(s); }
    public void removeStudent(String rollNumber) {
        students.removeIf(s -> s.getRollNumber().equals(rollNumber));
    }
    public Student searchStudent(String rollNumber) {
        for (Student s : students)
            if (s.getRollNumber().equals(rollNumber)) return s;
        return null;
    }
    public ArrayList<Student> getAllStudents() { return students; }

    // File operations
    public void saveToFile(String filename) {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(filename))) {
            for (Student s : students) {
                bw.write(s.getName() + "," + s.getRollNumber() + "," + s.getGrade() + "," + s.getAge());
                bw.newLine();
            }
        } catch (IOException e) { e.printStackTrace(); }
    }

    public void loadFromFile(String filename) {
        students.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(filename))) {
            String line;
            while ((line = br.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 4) {
                    students.add(new Student(parts[0], parts[1], parts[2], Integer.parseInt(parts[3])));
                }
            }
        } catch (IOException e) { e.printStackTrace(); }
    }
}

public class StudentManagementGUI extends JFrame {
    private StudentManagementSystem sms = new StudentManagementSystem();
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextArea logArea;
    private boolean darkMode = false;

    public StudentManagementGUI() {
        setTitle("🎓 Student Management System");
        setSize(900, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBackground(new Color(173, 216, 230)); // Light blue background

        // Top Panel - Title
        JLabel titleLabel = new JLabel("🎓 Student Management System", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Verdana", Font.BOLD, 28));
        titleLabel.setForeground(new Color(25, 25, 112));
        mainPanel.add(titleLabel, BorderLayout.NORTH);

        // Center Panel - Table
        String[] columns = {"Name", "Roll Number", "Grade", "Age"};
        tableModel = new DefaultTableModel(columns, 0);
        studentTable = new JTable(tableModel);
        JScrollPane tableScroll = new JScrollPane(studentTable);
        mainPanel.add(tableScroll, BorderLayout.CENTER);

        // Right Panel - Controls
        JPanel controlPanel = new JPanel();
        controlPanel.setLayout(new GridLayout(15, 1, 5, 5));
        controlPanel.setBackground(new Color(224, 255, 255)); // Pale cyan

        JTextField nameField = new JTextField();
        JTextField rollField = new JTextField();
        JTextField gradeField = new JTextField();
        JTextField ageField = new JTextField();
        JTextField searchField = new JTextField();

        JButton addBtn = new JButton("➕ Add Student");
        JButton editBtn = new JButton("✏️ Edit Student");
        JButton removeBtn = new JButton("❌ Remove Student");
        JButton searchBtn = new JButton("🔍 Search Student");
        JButton saveBtn = new JButton("💾 Save to File");
        JButton loadBtn = new JButton("📂 Load from File");
        JButton sortBtn = new JButton("⬆️ Sort by Name");
        JButton darkModeBtn = new JButton("🌙 Toggle Dark Mode");

        controlPanel.add(new JLabel("Name:")); controlPanel.add(nameField);
        controlPanel.add(new JLabel("Roll Number:")); controlPanel.add(rollField);
        controlPanel.add(new JLabel("Grade:")); controlPanel.add(gradeField);
        controlPanel.add(new JLabel("Age:")); controlPanel.add(ageField);
        controlPanel.add(addBtn); controlPanel.add(editBtn);
        controlPanel.add(removeBtn); controlPanel.add(searchField); controlPanel.add(searchBtn);
        controlPanel.add(sortBtn); controlPanel.add(saveBtn); controlPanel.add(loadBtn);
        controlPanel.add(darkModeBtn);

        mainPanel.add(controlPanel, BorderLayout.EAST);

        // Bottom Panel - Log
        logArea = new JTextArea(5, 20);
        logArea.setFont(new Font("Monospaced", Font.PLAIN, 14));
        logArea.setEditable(false);
        JScrollPane logScroll = new JScrollPane(logArea);
        mainPanel.add(logScroll, BorderLayout.SOUTH);

        add(mainPanel);

        // Action Listeners
        addBtn.addActionListener(e -> addStudent(nameField, rollField, gradeField, ageField));
        editBtn.addActionListener(e -> editStudent(nameField, rollField, gradeField, ageField));
        removeBtn.addActionListener(e -> removeStudent(rollField.getText()));
        searchBtn.addActionListener(e -> searchStudent(searchField.getText()));
        saveBtn.addActionListener(e -> saveToFile("students.txt"));
        loadBtn.addActionListener(e -> loadFromFile("students.txt"));
        sortBtn.addActionListener(e -> sortStudents());
        darkModeBtn.addActionListener(e -> toggleDarkMode(mainPanel, controlPanel));

        // Real-time search
        searchField.getDocument().addDocumentListener(new DocumentListener() {
            public void insertUpdate(DocumentEvent e) { searchStudent(searchField.getText()); }
            public void removeUpdate(DocumentEvent e) { searchStudent(searchField.getText()); }
            public void changedUpdate(DocumentEvent e) { searchStudent(searchField.getText()); }
        });
    }

    private void addStudent(JTextField nameF, JTextField rollF, JTextField gradeF, JTextField ageF) {
        String name = nameF.getText().trim();
        String roll = rollF.getText().trim();
        String grade = gradeF.getText().trim();
        String ageText = ageF.getText().trim();
        if(name.isEmpty() || roll.isEmpty() || grade.isEmpty() || ageText.isEmpty()) {
            JOptionPane.showMessageDialog(this, "All fields are required!", "Error", JOptionPane.ERROR_MESSAGE);
            return;
        }
        try {
            int age = Integer.parseInt(ageText);
            Student s = new Student(name, roll, grade, age);
            sms.addStudent(s);
            tableModel.addRow(new Object[]{name, roll, grade, age});
            logArea.append("Added: " + name + "\n");
        } catch(NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Age must be a number!", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }

    private void editStudent(JTextField nameF, JTextField rollF, JTextField gradeF, JTextField ageF) {
        String roll = rollF.getText().trim();
        Student s = sms.searchStudent(roll);
        if(s == null) { JOptionPane.showMessageDialog(this, "Student not found!"); return; }

        String newName = nameF.getText().trim();
        String newGrade = gradeF.getText().trim();
        String ageText = ageF.getText().trim();
        if(!newName.isEmpty()) s.setName(newName);
        if(!newGrade.isEmpty()) s.setGrade(newGrade);
        if(!ageText.isEmpty()) s.setAge(Integer.parseInt(ageText));

        refreshTable();
        logArea.append("Edited: " + roll + "\n");
    }

    private void removeStudent(String roll) {
        sms.removeStudent(roll);
        refreshTable();
        logArea.append("Removed: " + roll + "\n");
    }

    private void searchStudent(String roll) {
        ArrayList<Student> all = sms.getAllStudents();
        tableModel.setRowCount(0);
        for(Student s : all) {
            if(roll.isEmpty() || s.getRollNumber().contains(roll)) {
                tableModel.addRow(new Object[]{s.getName(), s.getRollNumber(), s.getGrade(), s.getAge()});
            }
        }
    }

    private void sortStudents() {
        Collections.sort(sms.getAllStudents(), Comparator.comparing(Student::getName));
        refreshTable();
        logArea.append("Sorted by name\n");
    }

    private void refreshTable() {
        tableModel.setRowCount(0);
        for(Student s : sms.getAllStudents())
            tableModel.addRow(new Object[]{s.getName(), s.getRollNumber(), s.getGrade(), s.getAge()});
    }

    private void saveToFile(String filename) { sms.saveToFile(filename); logArea.append("Saved to " + filename + "\n"); }
    private void loadFromFile(String filename) { sms.loadFromFile(filename); refreshTable(); logArea.append("Loaded from " + filename + "\n"); }

    private void toggleDarkMode(JPanel main, JPanel control) {
        darkMode = !darkMode;
        Color bg = darkMode ? Color.DARK_GRAY : new Color(173, 216, 230);
        Color controlBg = darkMode ? Color.GRAY : new Color(224, 255, 255);
        Color fg = darkMode ? Color.WHITE : Color.BLACK;

        main.setBackground(bg);
        control.setBackground(controlBg);
        studentTable.setForeground(fg);
        studentTable.setBackground(controlBg);
        logArea.setBackground(controlBg);
        logArea.setForeground(fg);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentManagementGUI gui = new StudentManagementGUI();
            gui.setVisible(true);
        });
    }
}
