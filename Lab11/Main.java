import dao.CompanyDao;
import dao.CompanyDao.Department;
import dao.CompanyDao.Employee;
import dao.CompanyDao.Task;
import db.DatabaseConnection;

import java.io.IOException;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Path;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {
    private static final Path SCHEMA_PATH = Path.of("sql", "schema.sql");

    public static void main(String[] args) {
        System.setOut(new PrintStream(System.out, true, StandardCharsets.UTF_8));

        DatabaseConnection db = new DatabaseConnection();
        CompanyDao dao = new CompanyDao(db);

        try {
            boolean created = dao.initializeIfNeeded(SCHEMA_PATH);
            System.out.println("Connected to: " + db.getUrl()
                    + (created ? " (schema initialized from " + SCHEMA_PATH + ")" : " (existing database)"));
        } catch (SQLException | IOException e) {
            System.out.println("Database initialization failed: " + e.getMessage());
            return;
        }

        try (Scanner scanner = new Scanner(System.in, StandardCharsets.UTF_8)) {
            boolean running = true;
            while (running) {
                printMenu();
                int choice = readInt(scanner, "Choose option: ");
                try {
                    switch (choice) {
                        case 1 -> printEmployees(dao.findAllEmployees());
                        case 2 -> printTasks(dao.findAllTasks());
                        case 3 -> handleEmployeesByDepartment(scanner, dao);
                        case 4 -> handleAddTask(scanner, dao);
                        case 5 -> handleTasksByEmployee(scanner, dao);
                        case 6 -> handleDeleteEmployee(scanner, dao);
                        case 0 -> running = false;
                        default -> System.out.println("Unknown option.");
                    }
                } catch (SQLException e) {
                    System.out.println("SQL error: " + e.getMessage());
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println("\n=== Lab 11: JDBC & Relational Database ===");
        System.out.println("1. List all employees");
        System.out.println("2. List all tasks");
        System.out.println("3. List employees by department");
        System.out.println("4. Add task for employee");
        System.out.println("5. List tasks for employee");
        System.out.println("6. Delete employee");
        System.out.println("0. Exit");
    }

    private static void handleEmployeesByDepartment(Scanner scanner, CompanyDao dao) throws SQLException {
        List<Department> departments = dao.findAllDepartments();
        System.out.println("\nDepartments:");
        System.out.printf("%-4s | %-18s | %-15s%n", "ID", "Name", "Phone");
        System.out.println("-----+--------------------+----------------");
        for (Department d : departments) {
            System.out.printf("%-4d | %-18s | %-15s%n", d.id(), d.name(), d.phone() != null ? d.phone() : "-");
        }
        int deptId = readInt(scanner, "Enter department ID: ");
        printEmployees(dao.findEmployeesByDepartment(deptId));
    }

    private static void handleAddTask(Scanner scanner, CompanyDao dao) throws SQLException {
        int empId = readInt(scanner, "Enter employee ID: ");
        System.out.print("Enter task description (max 50 chars): ");
        String description = scanner.nextLine().trim();
        try {
            int newId = dao.addTask(empId, description);
            System.out.println("Task added with ID: " + newId);
        } catch (IllegalArgumentException e) {
            System.out.println("Validation error: " + e.getMessage());
        }
    }

    private static void handleTasksByEmployee(Scanner scanner, CompanyDao dao) throws SQLException {
        int empId = readInt(scanner, "Enter employee ID: ");
        printTasks(dao.findTasksByEmployee(empId));
    }

    private static void handleDeleteEmployee(Scanner scanner, CompanyDao dao) throws SQLException {
        int empId = readInt(scanner, "Enter employee ID to delete: ");
        boolean deleted = dao.deleteEmployee(empId);
        if (deleted) {
            System.out.println("Employee #" + empId + " deleted (associated tasks removed via CASCADE).");
        } else {
            System.out.println("Employee #" + empId + " not found.");
        }
    }

    private static void printEmployees(List<Employee> employees) {
        if (employees.isEmpty()) {
            System.out.println("No employees found.");
            return;
        }
        System.out.printf("%n%-5s | %-14s | %-10s | %-18s | %-16s%n",
                "ID", "Last Name", "First Name", "Position", "Department");
        System.out.println("------+----------------+------------+--------------------+-----------------");
        for (Employee e : employees) {
            System.out.printf("%-5d | %-14s | %-10s | %-18s | %-16s%n",
                    e.id(),
                    e.lastName(),
                    e.firstName(),
                    e.position() != null ? e.position() : "-",
                    e.departmentName() + " (#" + e.departmentId() + ")");
        }
    }

    private static void printTasks(List<Task> tasks) {
        if (tasks.isEmpty()) {
            System.out.println("No tasks found.");
            return;
        }
        System.out.printf("%n%-5s | %-36s | %-22s%n", "ID", "Description", "Employee");
        System.out.println("------+--------------------------------------+-----------------------");
        for (Task t : tasks) {
            System.out.printf("%-5d | %-36s | %-22s%n",
                    t.id(), t.description(), t.employeeFullName() + " (#" + t.employeeId() + ")");
        }
    }

    private static int readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = scanner.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Invalid integer, try again.");
            }
        }
    }
}