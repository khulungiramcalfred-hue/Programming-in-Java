import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.TextArea;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.FileOutputStream;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.Calendar;
import java.util.Date;
import java.util.Enumeration;
import java.util.GregorianCalendar;
import java.util.Random;
import java.util.Scanner;
import java.util.Stack;
import java.util.StringTokenizer;
import java.util.Vector;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingUtilities;
import javax.swing.WindowConstants;
import java.awt.event.ActionListener;
import java.awt.event.WindowAdapter;
import java.awt.event.WindowEvent;

class Student {
    private final int id;
    private final String name;
    private final String course;
    private final double mark;
    private final Date dateAdded;

    public Student(int id, String name, String course, double mark, Date dateAdded) {
        this.id = id;
        this.name = name;
        this.course = course;
        this.mark = mark;
        this.dateAdded = dateAdded;
    }

    public int getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    @Override
    public String toString() {
        return id + "," + name + "," + course + "," + mark + "," + dateAdded;
    }

    public String toDisplayString() {
        return "ID: " + id + ", Name: " + name + ", Course: " + course
                + ", Mark: " + mark + ", Added: " + dateAdded;
    }
}

public class StudentRecordsManager extends JFrame {
    private final JTextField nameField = new JTextField(18);
    private final JTextField courseField = new JTextField(18);
    private final JTextField markField = new JTextField(18);
    private final TextArea displayArea = new TextArea(15, 65);
    private final Vector<Student> records = new Vector<Student>();
    private final Stack<Student> undoStack = new Stack<Student>();
    private final Random random = new Random();

    public StudentRecordsManager() {
        super("Student Records Manager");
        setLayout(new BorderLayout(8, 8));

        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Course:"));
        inputPanel.add(courseField);
        inputPanel.add(new JLabel("Mark:"));
        inputPanel.add(markField);
        add(inputPanel, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout());
        JButton addButton = new JButton("Add");
        JButton saveButton = new JButton("Save");
        JButton loadButton = new JButton("Load");
        JButton displayButton = new JButton("Display");
        JButton undoButton = new JButton("Undo");
        buttonPanel.add(addButton);
        buttonPanel.add(saveButton);
        buttonPanel.add(loadButton);
        buttonPanel.add(displayButton);
        buttonPanel.add(undoButton);
        add(buttonPanel, BorderLayout.SOUTH);
        add(displayArea, BorderLayout.CENTER);

        ActionListener addListener = event -> addRecord();
        ActionListener saveListener = event -> saveRecords();
        ActionListener loadListener = event -> loadRecords();
        ActionListener displayListener = event -> displayRecords();
        ActionListener undoListener = event -> undoRecord();
        addButton.addActionListener(addListener);
        saveButton.addActionListener(saveListener);
        loadButton.addActionListener(loadListener);
        displayButton.addActionListener(displayListener);
        undoButton.addActionListener(undoListener);

        addWindowListener(new WindowAdapter() {
            @Override
            public void windowClosing(WindowEvent event) {
                dispose();
                System.exit(0);
            }
        });
        setDefaultCloseOperation(WindowConstants.DO_NOTHING_ON_CLOSE);
        setSize(700, 400);
        setLocationRelativeTo(null);
    }

    private void addRecord() {
        String name = nameField.getText().trim();
        String course = courseField.getText().trim();
        String markText = markField.getText().trim();

        if (name.isEmpty() || course.isEmpty() || markText.isEmpty()) {
            JOptionPane.showMessageDialog(this,
                    "Name, course and mark are required.");
            return;
        }

        try {
            double mark = Double.parseDouble(markText);
            if (mark < 0 || mark > 100) {
                JOptionPane.showMessageDialog(this,
                        "Mark must be a number from 0 to 100.");
                return;
            }

            int id;
            do {
                id = 100000 + random.nextInt(900000);
            } while (containsId(id));
            GregorianCalendar calendar = new GregorianCalendar();
            calendar.set(Calendar.MILLISECOND, 0);
            Student student = new Student(id, name, course, mark, calendar.getTime());
            records.add(student);
            undoStack.push(student);
            displayArea.append(student.toDisplayString() + "\n");
            nameField.setText("");
            courseField.setText("");
            markField.setText("");
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this,
                    "Invalid mark: enter a numeric value.");
        }
    }

    private void saveRecords() {
        try (BufferedWriter writer =
                     new BufferedWriter(new FileWriter("students.txt"))) {
            StringBuilder backup = new StringBuilder();
            for (Enumeration<Student> enumeration = records.elements();
                 enumeration.hasMoreElements();) {
                Student student = enumeration.nextElement();
                writer.write(student.toString());
                writer.newLine();
                backup.append(student.toString()).append(System.lineSeparator());
            }

            try (FileOutputStream output =
                         new FileOutputStream("students.bak")) {
                output.write(backup.toString().getBytes("UTF-8"));
            }
            JOptionPane.showMessageDialog(this,
                    "Records saved to students.txt and students.bak.");
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this,
                    "I/O error while saving: " + exception.getMessage());
        }
    }

    private void loadRecords() {
        records.clear();
        undoStack.clear();
        try (BufferedReader reader =
                     new BufferedReader(new FileReader("students.txt"))) {
            String line;
            while ((line = reader.readLine()) != null) {
                StringTokenizer tokenizer = new StringTokenizer(line, ",");
                if (tokenizer.countTokens() < 5) {
                    continue;
                }

                int id = Integer.parseInt(tokenizer.nextToken());
                String name = tokenizer.nextToken();
                String course = tokenizer.nextToken();
                double mark = Double.parseDouble(tokenizer.nextToken());
                String dateText = tokenizer.nextToken();

                Student student = new Student(id, name, course, mark,
                        new Date(dateText));
                records.add(student);
                undoStack.push(student);
            }
            displayRecords();
            JOptionPane.showMessageDialog(this, "Records loaded.");
        } catch (IOException exception) {
            JOptionPane.showMessageDialog(this,
                    "I/O error while loading: " + exception.getMessage());
        } catch (NumberFormatException exception) {
            JOptionPane.showMessageDialog(this,
                    "The data file contains invalid numeric data.");
        }
    }

    private void displayRecords() {
        displayArea.setText("");
        if (records.isEmpty()) {
            displayArea.setText("No student records.\n");
            return;
        }
        Enumeration<Student> enumeration = records.elements();
        while (enumeration.hasMoreElements()) {
            displayArea.append(enumeration.nextElement().toDisplayString() + "\n");
        }
    }

    private void undoRecord() {
        if (undoStack.empty()) {
            JOptionPane.showMessageDialog(this,
                    "There is no record to undo.");
            return;
        }

        Student removed = undoStack.peek();
        undoStack.pop();
        records.remove(removed);
        JOptionPane.showMessageDialog(this,
                "Removed record: " + removed.getName());
        displayRecords();
    }

    private boolean containsId(int id) {
        for (Student student : records) {
            if (student.getId() == id) {
                return true;
            }
        }
        return false;
    }

    private void searchConsole() {
        Scanner scanner = new Scanner(System.in);
        System.out.print("\nEnter student name to search (or press Enter to skip): ");
        String searchName = scanner.nextLine().trim();
        if (searchName.isEmpty()) {
            return;
        }

        boolean found = false;
        Enumeration<Student> enumeration = records.elements();
        while (enumeration.hasMoreElements()) {
            Student student = enumeration.nextElement();
            if (student.getName().equalsIgnoreCase(searchName)) {
                System.out.println(student.toDisplayString());
                found = true;
                break;
            }
        }
        if (!found) {
            System.out.println("No record found for " + searchName);
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            StudentRecordsManager frame = new StudentRecordsManager();
            frame.setVisible(true);
            Thread consoleSearch = new Thread(frame::searchConsole, "ConsoleSearch");
            consoleSearch.setDaemon(true);
            consoleSearch.start();
        });
    }
}
