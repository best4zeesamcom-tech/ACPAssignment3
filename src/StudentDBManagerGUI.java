import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.sql.SQLException;
import java.util.List;
import javax.swing.border.TitledBorder;

public class StudentDBManagerGUI extends JFrame {

    private final DatabaseManager dbManager;

    private final JTextField firstNameField;
    private final JTextField lastNameField;
    private final JTextField ageField;
    private final JTextField emailField;
    private final JTextField searchIdField;

    private final JTable studentTable;
    private final DefaultTableModel tableModel;
    private final JTextArea statusArea;

    // New color scheme
    private final Color BACKGROUND_COLOR = new Color(240, 248, 255); // Alice Blue
    private final Color PANEL_BACKGROUND = new Color(255, 255, 255); // White
    private final Color BORDER_COLOR = new Color(173, 216, 230); // Light Blue
    private final Color PRIMARY_COLOR = new Color(70, 130, 180); // Steel Blue
    private final Color BUTTON_COLOR = new Color(100, 149, 237); // Cornflower Blue
    private final Color BUTTON_HOVER = new Color(65, 105, 225); // Royal Blue
    private final Color TABLE_HEADER = new Color(30, 144, 255); // Dodger Blue
    private final Color TABLE_ROW_ALT = new Color(240, 248, 255); // Alice Blue

    public StudentDBManagerGUI() {
        super("StudentDB Manager");

        dbManager = new DatabaseManager();

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        getContentPane().setBackground(BACKGROUND_COLOR);
        setLayout(new BoxLayout(getContentPane(), BoxLayout.Y_AXIS));

        JPanel inputPanel = new JPanel();
        inputPanel.setBackground(PANEL_BACKGROUND);
        inputPanel.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 2),
            "Student Details",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            PRIMARY_COLOR
        ));
        inputPanel.setLayout(new SpringLayout());

        // Increased input field sizes
        firstNameField = createStyledTextField(25);
        lastNameField = createStyledTextField(25);
        ageField = createStyledTextField(25);
        emailField = createStyledTextField(25);

        inputPanel.add(createStyledLabel("First Name:"));
        inputPanel.add(firstNameField);

        inputPanel.add(createStyledLabel("Last Name:"));
        inputPanel.add(lastNameField);

        inputPanel.add(createStyledLabel("Age (INT):"));
        inputPanel.add(ageField);

        inputPanel.add(createStyledLabel("Email:"));
        inputPanel.add(emailField);

        SpringUtilities.makeCompactGrid(inputPanel, 4, 2, 8, 8, 8, 8);

        JPanel buttonPanel = new JPanel();
        buttonPanel.setBackground(PANEL_BACKGROUND);
        JButton addButton = createStyledButton("Add Student");
        JButton viewButton = createStyledButton("View Students");
        buttonPanel.add(addButton);
        buttonPanel.add(viewButton);

        JPanel searchPanel = new JPanel();
        searchPanel.setBackground(PANEL_BACKGROUND);
        searchIdField = createStyledTextField(8); // Slightly larger search field
        JButton searchButton = createStyledButton("Search Student by ID");
        searchPanel.add(createStyledLabel("Student ID:"));
        searchPanel.add(searchIdField);
        searchPanel.add(searchButton);

        String[] columnNames = {"ID", "First Name", "Last Name", "Age", "Email"};
        tableModel = new DefaultTableModel(columnNames, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        studentTable = new JTable(tableModel);
        customizeTable();
        
        JScrollPane tableScrollPane = new JScrollPane(studentTable);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(BORDER_COLOR));

        statusArea = new JTextArea(4, 50); // Increased height
        statusArea.setEditable(false);
        statusArea.setBackground(PANEL_BACKGROUND);
        statusArea.setFont(new Font("Monospaced", Font.PLAIN, 12));
        JScrollPane statusScrollPane = new JScrollPane(statusArea);
        statusScrollPane.setBorder(BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(BORDER_COLOR, 1),
            "Status Messages",
            TitledBorder.LEFT,
            TitledBorder.TOP,
            new Font("Arial", Font.BOLD, 12),
            PRIMARY_COLOR
        ));

        add(inputPanel);
        add(Box.createVerticalStrut(10));
        add(buttonPanel);
        add(Box.createVerticalStrut(10));
        add(searchPanel);
        add(Box.createVerticalStrut(10));
        add(tableScrollPane);
        add(Box.createVerticalStrut(10));
        add(statusScrollPane);

        addButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                addStudentAction();
            }
        });

        viewButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                viewStudentsAction();
            }
        });

        searchButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                searchStudentAction();
            }
        });

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JTextField createStyledTextField(int columns) {
        JTextField field = new JTextField(columns);
        field.setFont(new Font("Arial", Font.PLAIN, 13));
        field.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(BORDER_COLOR),
            BorderFactory.createEmptyBorder(6, 8, 6, 8)
        ));
        field.setPreferredSize(new Dimension(field.getPreferredSize().width, 35));
        return field;
    }

    private JLabel createStyledLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Arial", Font.BOLD, 12));
        label.setForeground(PRIMARY_COLOR);
        return label;
    }

    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(new Font("Arial", Font.BOLD, 12));
        button.setBackground(BUTTON_COLOR);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_COLOR),
            BorderFactory.createEmptyBorder(8, 15, 8, 15)
        ));
        button.setCursor(new Cursor(Cursor.HAND_CURSOR));
        
        // Add hover effect
        button.addMouseListener(new java.awt.event.MouseAdapter() {
            public void mouseEntered(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_HOVER);
            }
            public void mouseExited(java.awt.event.MouseEvent evt) {
                button.setBackground(BUTTON_COLOR);
            }
        });
        
        return button;
    }

    private void customizeTable() {
        studentTable.setRowHeight(28);
        studentTable.setFont(new Font("Arial", Font.PLAIN, 12));
        studentTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 12));
        studentTable.getTableHeader().setBackground(TABLE_HEADER);
        studentTable.getTableHeader().setForeground(Color.WHITE);
        studentTable.setGridColor(BORDER_COLOR);
        studentTable.setShowGrid(true);
        
        // Add alternating row colors
        studentTable.setDefaultRenderer(Object.class, new javax.swing.table.DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value,
                    boolean isSelected, boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                if (!isSelected) {
                    if (row % 2 == 0) {
                        c.setBackground(PANEL_BACKGROUND);
                    } else {
                        c.setBackground(TABLE_ROW_ALT);
                    }
                }
                return c;
            }
        });
    }

    private void addStudentAction() {
        statusArea.setText("Attempting to add student...\n");

        try {
            String fName = firstNameField.getText().trim();
            String lName = lastNameField.getText().trim();
            String email = emailField.getText().trim();
            int age = Integer.parseInt(ageField.getText().trim());

            if (fName.isEmpty() || lName.isEmpty() || email.isEmpty()) {
                statusArea.append("Error: All fields must be filled.\n");
                return;
            }

            if (age < 0 || age > 150) {
                statusArea.append("Error: Invalid age value.\n");
                return;
            }

            Student newStudent = new Student(fName, lName, age, email);
            setButtonsEnabled(false);

            new SwingWorker<Boolean, Void>() {
                @Override
                protected Boolean doInBackground() throws Exception {
                    return dbManager.addStudent(newStudent);
                }

                @Override
                protected void done() {
                    setButtonsEnabled(true);
                    try {
                        if (get()) {
                            statusArea.append("SUCCESS: Student added to database.\n");
                            firstNameField.setText("");
                            lastNameField.setText("");
                            ageField.setText("");
                            emailField.setText("");
                        } else {
                            statusArea.append("FAILURE: Could not add student.\n");
                        }
                    } catch (Exception ex) {
                        statusArea.append("ERROR during Add: " + getRootExceptionMessage(ex) + "\n");
                    }
                }
            }.execute();

        } catch (NumberFormatException ex) {
            statusArea.append("ERROR: Age must be a valid integer.\n");
        }
    }

    private void viewStudentsAction() {
        statusArea.setText("Fetching all student records...\n");
        setButtonsEnabled(false);

        new SwingWorker<List<Student>, Void>() {
            @Override
            protected List<Student> doInBackground() throws Exception {
                return dbManager.getAllStudents();
            }

            @Override
            protected void done() {
                setButtonsEnabled(true);
                tableModel.setRowCount(0);
                try {
                    List<Student> students = get();
                    if (students.isEmpty()) {
                        statusArea.append("INFO: No students found.\n");
                    } else {
                        for (Student s : students) {
                            tableModel.addRow(new Object[]{
                                    s.getId(),
                                    s.getFirstName(),
                                    s.getLastName(),
                                    s.getAge(),
                                    s.getEmail()
                            });
                        }
                        statusArea.append("SUCCESS: " + students.size() + " student(s) displayed.\n");
                    }
                } catch (Exception ex) {
                    statusArea.append("ERROR during View: " + getRootExceptionMessage(ex) + "\n");
                }
            }
        }.execute();
    }

    private void searchStudentAction() {
        statusArea.setText("Attempting to search for student...\n");
        tableModel.setRowCount(0);

        try {
            int searchId = Integer.parseInt(searchIdField.getText().trim());
            setButtonsEnabled(false);

            new SwingWorker<Student, Void>() {
                @Override
                protected Student doInBackground() throws Exception {
                    return dbManager.searchStudentById(searchId);
                }

                @Override
                protected void done() {
                    setButtonsEnabled(true);
                    try {
                        Student student = get();
                        if (student != null) {
                            tableModel.addRow(new Object[]{
                                    student.getId(),
                                    student.getFirstName(),
                                    student.getLastName(),
                                    student.getAge(),
                                    student.getEmail()
                            });
                            statusArea.append("SUCCESS: Student with ID " + searchId + " found.\n");
                        } else {
                            statusArea.append("INFO: Student with ID " + searchId + " not found.\n");
                        }
                    } catch (Exception ex) {
                        statusArea.append("ERROR during Search: " + getRootExceptionMessage(ex) + "\n");
                    }
                }
            }.execute();

        } catch (NumberFormatException ex) {
            statusArea.append("ERROR: Search ID must be a valid integer.\n");
        }
    }

    private void setButtonsEnabled(boolean enabled) {
        Component buttonPanel = getContentPane().getComponent(2);
        if (buttonPanel instanceof JPanel) {
            for (Component comp : ((JPanel) buttonPanel).getComponents()) {
                if (comp instanceof JButton) {
                    comp.setEnabled(enabled);
                }
            }
        }

        Component searchPanel = getContentPane().getComponent(4);
        if (searchPanel instanceof JPanel) {
            for (Component comp : ((JPanel) searchPanel).getComponents()) {
                if (comp instanceof JButton) {
                    comp.setEnabled(enabled);
                }
            }
        }
    }

    private String getRootExceptionMessage(Exception e) {
        Throwable t = e;
        while (t.getCause() != null && t.getCause() != t) {
            t = t.getCause();
        }
        return t.getMessage();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new StudentDBManagerGUI();
            }
        });
    }
}

class SpringUtilities {
    public static void makeCompactGrid(Container parent,
                                       int rows, int cols,
                                       int initialX, int initialY,
                                       int xPad, int yPad) {

        SpringLayout layout;
        try {
            layout = (SpringLayout) parent.getLayout();
        } catch (ClassCastException exc) {
            System.err.println("Parent must use SpringLayout.");
            return;
        }

        Spring x = Spring.constant(initialX);
        for (int c = 0; c < cols; c++) {
            Spring width = Spring.constant(0);
            for (int r = 0; r < rows; r++) {
                width = Spring.max(
                        width,
                        layout.getConstraints(parent.getComponent(r * cols + c)).getWidth()
                );
            }
            for (int r = 0; r < rows; r++) {
                SpringLayout.Constraints cons =
                        layout.getConstraints(parent.getComponent(r * cols + c));
                cons.setX(x);
                cons.setWidth(width);
            }
            x = Spring.sum(x, Spring.sum(width, Spring.constant(xPad)));
        }

        Spring y = Spring.constant(initialY);
        for (int r = 0; r < rows; r++) {
            Spring height = Spring.constant(0);
            for (int c = 0; c < cols; c++) {
                height = Spring.max(
                        height,
                        layout.getConstraints(parent.getComponent(r * cols + c)).getHeight()
                );
            }
            for (int c = 0; c < cols; c++) {
                SpringLayout.Constraints cons =
                        layout.getConstraints(parent.getComponent(r * cols + c));
                cons.setY(y);
                cons.setHeight(height);
            }
            y = Spring.sum(y, Spring.sum(height, Spring.constant(yPad)));
        }  

        SpringLayout.Constraints pCons = layout.getConstraints(parent);
        pCons.setConstraint(SpringLayout.SOUTH, y);
        pCons.setConstraint(SpringLayout.EAST, x);
    }
}