import javax.swing.*;
import javax.swing.table.AbstractTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;



// --- 1. The Employee Model (Data Structure) ---
class Employee {
    private final int id;
    private String name;
    private String department;
    private double salary;

    public Employee(int id, String name, String department, double salary) {
        this.id = id;
        this.name = name;
        this.department = department;
        this.salary = salary;
    }

    public int getId() { return id; }
    public String getName() { return name; }
    public String getDepartment() { return department; }
    public double getSalary() { return salary; }

    public void setName(String name) { this.name = name; }
    public void setDepartment(String department) { this.department = department; }
    public void setSalary(double salary) { this.salary = salary; }
}

// --- 2. The Employee Data Manager (Business Logic) ---
class EmployeeManager {
    // HashMap is the efficient data store: ID is the Key, Employee is the Value.
    private final Map<Integer, Employee> employees = new HashMap<>();
    private int nextId = 1;

    // Helper method to get data for the JTable (returns a List of all Employee objects)
    public List<Employee> getAllEmployees() {
        // Sorts the employees by ID before returning the list (for clean display)
        List<Employee> employeeList = new ArrayList<>(employees.values());
        employeeList.sort((e1, e2) -> Integer.compare(e1.getId(), e2.getId()));
        return employeeList;
    }
    
    // Helper method to get a single employee by ID
    public Employee getEmployee(int id) {
        return employees.get(id);
    }

    // C: CREATE - Adds a new employee with an automatically assigned ID.
    public void addEmployee(String name, String department, double salary) {
        Employee newEmp = new Employee(nextId++, name, department, salary);
        employees.put(newEmp.getId(), newEmp);
    }

    // U: UPDATE - Finds an employee instantly by ID and updates all details.
    public boolean updateEmployee(int id, String newName, String newDept, double newSalary) {
        Employee emp = employees.get(id); 
        if (emp != null) {
            emp.setName(newName);
            emp.setDepartment(newDept);
            emp.setSalary(newSalary);
            return true;
        }
        return false;
    }

    // D: DELETE - Removes an employee instantly by ID.
    public boolean deleteEmployee(int id) {
        return employees.remove(id) != null;
    }
}

// --- 3. EmployeeTableModel (JTable Data Bridge) ---

class EmployeeTableModel extends AbstractTableModel {
    private final EmployeeManager manager;
    private List<Employee> data;
    private final String[] columnNames = {"ID", "Name", "Department", "Salary"};

    public EmployeeTableModel(EmployeeManager manager) {
        this.manager = manager;
        this.data = manager.getAllEmployees();
    }
    
    // Method to force the JTable to refresh its data
    public void fireTableDataChanged() {
        this.data = manager.getAllEmployees(); // Re-fetch the sorted data
        super.fireTableDataChanged();
    }

    @Override
    public int getRowCount() {
        return data.size();
    }

    @Override
    public int getColumnCount() {
        return columnNames.length;
    }
    
    @Override
    public String getColumnName(int col) {
        return columnNames[col];
    }
    
    @Override
    public Object getValueAt(int row, int col) {
        Employee emp = data.get(row);
        switch (col) {
            case 0: return emp.getId();
            case 1: return emp.getName();
            case 2: return emp.getDepartment();
            case 3: return String.format("₹%,.2f", emp.getSalary()); // Format salary
            default: return null;
        }
    }
}

// --- 4. Main GUI Class ---
public class EmployeeManagementSystemGUI extends JFrame {

    private final EmployeeManager manager = new EmployeeManager();
    private final EmployeeTableModel tableModel = new EmployeeTableModel(manager);
    private final JTable employeeTable = new JTable(tableModel);

    // UI Components for Input
    private final JTextField nameField = new JTextField(20);
    private final JTextField deptField = new JTextField(20);
    private final JTextField salaryField = new JTextField(10);
    private final JTextField idField = new JTextField(5); // For Update/Delete ID lookup

    public EmployeeManagementSystemGUI() {
        setTitle("Employee Management System (Java Swing)");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));

        // --- TOP Panel: Input Fields (Create/Update) ---
        JPanel inputPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        inputPanel.setBorder(BorderFactory.createTitledBorder("Employee Details"));

        inputPanel.add(new JLabel("Name:"));
        inputPanel.add(nameField);
        inputPanel.add(new JLabel("Department:"));
        inputPanel.add(deptField);
        inputPanel.add(new JLabel("Salary:"));
        inputPanel.add(salaryField);

        // --- CENTER Panel: JTable ---
        JScrollPane scrollPane = new JScrollPane(employeeTable);
        
        // --- BOTTOM Panel: Buttons ---
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 10));
        
        JButton addButton = new JButton("Add Employee (Create)");
        JButton updateButton = new JButton("Update Employee");
        JButton deleteButton = new JButton("Delete by ID");

        buttonPanel.add(addButton);
        buttonPanel.add(new JLabel("ID for Update/Delete:"));
        buttonPanel.add(idField);
        buttonPanel.add(updateButton);
        buttonPanel.add(deleteButton);
        
        // --- Add Panels to Frame ---
        add(inputPanel, BorderLayout.NORTH);
        add(scrollPane, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
        
        // --- Add Action Listeners ---
        addButton.addActionListener(new AddEmployeeAction());
        updateButton.addActionListener(new UpdateEmployeeAction());
        deleteButton.addActionListener(new DeleteEmployeeAction());
        
        // Allow clicking on a row to pre-fill the fields for update/delete
        employeeTable.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && employeeTable.getSelectedRow() != -1) {
                int selectedRow = employeeTable.getSelectedRow();
                // Get the ID from the model data
                int id = (int) tableModel.getValueAt(selectedRow, 0); 
                Employee emp = manager.getEmployee(id);
                
                if (emp != null) {
                    idField.setText(String.valueOf(emp.getId()));
                    nameField.setText(emp.getName());
                    deptField.setText(emp.getDepartment());
                    salaryField.setText(String.valueOf(emp.getSalary()));
                }
            }
        });

        // Initial setup for the table appearance
        employeeTable.setFillsViewportHeight(true);
        employeeTable.setRowHeight(25);
        employeeTable.setFont(new Font("SansSerif", Font.PLAIN, 14));
        
        // Pre-populate some data for testing
        manager.addEmployee("Dwight Schrute", "Sales", 65000.00);
        manager.addEmployee("Pam Beesly", "Reception", 40000.00);
        manager.addEmployee("Jim Halpert", "Sales", 70000.00);
        tableModel.fireTableDataChanged(); // Force the table to load the initial data

        pack(); // Adjusts window size to fit components
        setLocationRelativeTo(null); // Center the window on the screen
        setVisible(true);
    }

  

    // A utility to safely parse double values
    private double parseSalary(String text) {
        try {
            return Double.parseDouble(text);
        } catch (NumberFormatException e) {
            return -1; // Indicate failure
        }
    }
    
    // A utility to safely parse integer values
    private int parseId(String text) {
        try {
            return Integer.parseInt(text);
        } catch (NumberFormatException e) {
            return -1; // Indicate failure
        }
    }

    // --- Action Listeners ---

    class AddEmployeeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText().trim();
            String dept = deptField.getText().trim();
            double salary = parseSalary(salaryField.getText());

            if (name.isEmpty() || dept.isEmpty() || salary <= 0) {
                JOptionPane.showMessageDialog(null, "Please enter valid Name, Department, and a positive Salary.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            manager.addEmployee(name, dept, salary);
            tableModel.fireTableDataChanged();
            
            // Clear fields after success
            nameField.setText("");
            deptField.setText("");
            salaryField.setText("");
            idField.setText("");
        }
    }

    class UpdateEmployeeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int id = parseId(idField.getText());
            String name = nameField.getText().trim();
            String dept = deptField.getText().trim();
            double salary = parseSalary(salaryField.getText());

            if (id <= 0 || name.isEmpty() || dept.isEmpty() || salary <= 0) {
                JOptionPane.showMessageDialog(null, "Please enter a valid ID and complete all fields for update.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (manager.updateEmployee(id, name, dept, salary)) {
                tableModel.fireTableDataChanged();
                JOptionPane.showMessageDialog(null, "Employee ID " + id + " successfully updated.", "Success", JOptionPane.INFORMATION_MESSAGE);
            } else {
                JOptionPane.showMessageDialog(null, "Update failed. Employee ID " + id + " not found.", "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    class DeleteEmployeeAction implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            int id = parseId(idField.getText());

            if (id <= 0) {
                JOptionPane.showMessageDialog(null, "Please enter a valid Employee ID to delete.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            int confirm = JOptionPane.showConfirmDialog(null, 
                "Are you sure you want to delete Employee ID " + id + "?", 
                "Confirm Delete", JOptionPane.YES_NO_OPTION);

            if (confirm == JOptionPane.YES_OPTION) {
                if (manager.deleteEmployee(id)) {
                    tableModel.fireTableDataChanged();
                    JOptionPane.showMessageDialog(null, "Employee ID " + id + " successfully deleted.", "Success", JOptionPane.INFORMATION_MESSAGE);
                    idField.setText("");
                } else {
                    JOptionPane.showMessageDialog(null, "Delete failed. Employee ID " + id + " not found.", "Delete Error", JOptionPane.ERROR_MESSAGE);
                }
            }
        }
    }

    public static void main(String[] args) {
        // Schedule a job for the event-dispatching thread: creating and showing this application's GUI.
        SwingUtilities.invokeLater(EmployeeManagementSystemGUI::new);
    }
}