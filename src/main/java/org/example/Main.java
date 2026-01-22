package org.example;

import java.sql.*;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) throws Exception {
        try (Connection conn = DBConnection.getConnection();
             Scanner input = new Scanner(System.in)) {

            int menuOption;
            do {
                printMenu();
                menuOption = readMenuChoice(input);

                try {
                    switch (menuOption) {
                        case 1 -> listDepartments(conn);
                        case 2 -> listEmployees(conn);
                        case 3 -> listTasks(conn);
                        case 4 -> createDepartment(conn, input);
                        case 5 -> createEmployee(conn, input);
                        case 6 -> createTask(conn, input);
                        case 7 -> listEmployeesOfDepartment(conn, input);
                        case 8 -> listTasksOfEmployee(conn, input);
                        case 9 -> removeEmployee(conn, input);
                        case 10 -> removeTask(conn, input);
                        case 11 -> removeDepartment(conn, input);
                        case 0 -> System.out.println("Завершення роботи...");
                        default -> System.out.println("Невірний вибір!");
                    }
                } catch (SQLException e) {
                    System.out.println("Помилка роботи з базою даних:");
                    System.out.println(e.getMessage());
                }

            } while (menuOption != 0);

        } catch (SQLException e) {
            System.out.println("Не вдалося підключитися до бази даних.");
            System.out.println(e.getMessage());
        }
    }

    private static void printMenu() {
        System.out.println("\n[1]  Показати всі відділи");
        System.out.println("[2]  Показати всіх співробітників");
        System.out.println("[3]  Показати всі завдання");
        System.out.println("[4]  Додати відділ");
        System.out.println("[5]  Додати співробітника");
        System.out.println("[6]  Додати завдання");
        System.out.println("[7]  Співробітники певного відділу");
        System.out.println("[8]  Завдання співробітника");
        System.out.println("[9]  Видалити співробітника");
        System.out.println("[10] Видалити завдання");
        System.out.println("[11] Видалити відділ");
        System.out.println("[0] Вихід");
        System.out.print("Оберіть пункт: ");
    }

    private static int readMenuChoice(Scanner input) {
        String raw = input.nextLine();
        try {
            return Integer.parseInt(raw.trim());
        } catch (NumberFormatException e) {
            System.out.println("Будь ласка, введіть номер пункту меню (число).");
            return -1;
        }
    }

    private static void listDepartments(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM departments")) {

            System.out.println("ID | Назва | Телефон");
            while (rs.next()) {
                int id = rs.getInt("department_id");
                String title = rs.getString("name");
                String tel = rs.getString("phone");
                System.out.println(id + " | " + title + " | " + tel);
            }
        }
    }

    private static void listEmployees(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM employees")) {

            System.out.println("ID | ПІБ | Посада | ID відділу");
            while (rs.next()) {
                int id = rs.getInt("employee_id");
                String last = rs.getString("last_name");
                String first = rs.getString("first_name");
                String role = rs.getString("position");
                int dep = rs.getInt("department_id");
                System.out.println(id + " | " + last + " " + first + " | " + role + " | " + dep);
            }
        }
    }

    private static void listTasks(Connection conn) throws SQLException {
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery("SELECT * FROM tasks")) {

            System.out.println("ID | Опис | ID співробітника");
            while (rs.next()) {
                int id = rs.getInt("task_id");
                String text = rs.getString("description");
                int emp = rs.getInt("employee_id");
                System.out.println(id + " | " + text + " | " + emp);
            }
        }
    }

    private static void createDepartment(Connection conn, Scanner input) throws SQLException {
        System.out.print("Назва відділу: ");
        String depName = input.nextLine();
        System.out.print("Телефон: ");
        String depPhone = input.nextLine();

        String sql = "INSERT INTO departments (name, phone) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, depName);
            ps.setString(2, depPhone);
            ps.executeUpdate();

            try (ResultSet gen = ps.getGeneratedKeys()) {
                if (gen.next()) {
                    System.out.println("Відділ додано. ID = " + gen.getInt(1));
                }
            }
        }
    }

    private static void createEmployee(Connection conn, Scanner input) throws SQLException {
        if (!existsAny(conn, "departments")) {
            System.out.println("Немає жодного відділу. Спочатку додайте відділ.");
            return;
        }

        listDepartments(conn);

        System.out.print("Прізвище: ");
        String surname = input.nextLine();
        System.out.print("Імʼя: ");
        String givenName = input.nextLine();
        System.out.print("Посада: ");
        String job = input.nextLine();

        int depId = readExistingId(input, id -> departmentPresent(conn, id), "Введіть ID відділу: ",
                "Відділу з таким ID не існує. Спробуйте ще раз.");

        String sql = "INSERT INTO employees (last_name, first_name, position, department_id) VALUES (?, ?, ?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, surname);
            ps.setString(2, givenName);
            ps.setString(3, job);
            ps.setInt(4, depId);
            ps.executeUpdate();

            try (ResultSet gen = ps.getGeneratedKeys()) {
                if (gen.next()) {
                    System.out.println("Співробітника додано. ID = " + gen.getInt(1));
                }
            }
        }
    }

    private static void createTask(Connection conn, Scanner input) throws SQLException {
        if (!existsAny(conn, "employees")) {
            System.out.println("Немає жодного співробітника. Спочатку додайте співробітника.");
            return;
        }

        listEmployees(conn);

        System.out.print("Введіть опис завдання: ");
        String taskText = input.nextLine();

        int empId = readExistingId(input, id -> employeePresent(conn, id), "Введіть ID співробітника: ",
                "Співробітника з таким ID не існує. Спробуйте ще раз.");

        String sql = "INSERT INTO tasks (description, employee_id) VALUES (?, ?)";
        try (PreparedStatement ps = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            ps.setString(1, taskText);
            ps.setInt(2, empId);
            ps.executeUpdate();

            try (ResultSet gen = ps.getGeneratedKeys()) {
                if (gen.next()) {
                    System.out.println("Завдання додано. ID = " + gen.getInt(1));
                }
            }
        }
    }

    private static void listEmployeesOfDepartment(Connection conn, Scanner input) throws SQLException {
        listDepartments(conn);
        System.out.print("Введіть ID відділу: ");
        int depId = readIntLine(input);

        if (!departmentPresent(conn, depId)) {
            System.out.println("Відділу з таким ID не існує.");
            return;
        }

        String sql = "SELECT * FROM employees WHERE department_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, depId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.println(rs.getInt("employee_id") + " | " +
                            rs.getString("last_name") + " " + rs.getString("first_name"));
                }
                if (!any) System.out.println("У цьому відділі немає співробітників.");
            }
        }
    }

    private static void listTasksOfEmployee(Connection conn, Scanner input) throws SQLException {
        listEmployees(conn);
        System.out.print("Введіть ID співробітника: ");
        int empId = readIntLine(input);

        if (!employeePresent(conn, empId)) {
            System.out.println("Співробітника з таким ID не існує.");
            return;
        }

        String sql = "SELECT * FROM tasks WHERE employee_id = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, empId);

            try (ResultSet rs = ps.executeQuery()) {
                boolean any = false;
                while (rs.next()) {
                    any = true;
                    System.out.println(rs.getInt("task_id") + " | " + rs.getString("description"));
                }
                if (!any) System.out.println("У цього співробітника немає завдань.");
            }
        }
    }

    private static void removeEmployee(Connection conn, Scanner input) throws SQLException {
        if (!existsAny(conn, "employees")) {
            System.out.println("Немає жодного співробітника для видалення.");
            return;
        }

        listEmployees(conn);

        int empId = readExistingId(input, id -> employeePresent(conn, id),
                "Введіть ID співробітника для видалення: ",
                "Співробітника з таким ID не існує. Спробуйте ще раз.");

        try (PreparedStatement delTasks = conn.prepareStatement("DELETE FROM tasks WHERE employee_id = ?");
             PreparedStatement delEmp = conn.prepareStatement("DELETE FROM employees WHERE employee_id = ?")) {

            delTasks.setInt(1, empId);
            delTasks.executeUpdate();

            delEmp.setInt(1, empId);
            delEmp.executeUpdate();
        }

        System.out.println("Співробітника видалено.");
    }

    private static void removeTask(Connection conn, Scanner input) throws SQLException {
        if (!existsAny(conn, "tasks")) {
            System.out.println("Немає жодного завдання для видалення.");
            return;
        }

        listTasks(conn);
        System.out.print("Введіть ID завдання для видалення: ");
        int taskId = readIntLine(input);

        if (!taskPresent(conn, taskId)) {
            System.out.println("Завдання з таким ID не існує.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM tasks WHERE task_id = ?")) {
            ps.setInt(1, taskId);
            ps.executeUpdate();
        }

        System.out.println("Завдання успішно видалено.");
    }

    private static void removeDepartment(Connection conn, Scanner input) throws SQLException {
        if (!existsAny(conn, "departments")) {
            System.out.println("Немає жодного відділу для видалення.");
            return;
        }

        listDepartments(conn);
        System.out.print("Введіть ID відділу для видалення: ");
        int depId = readIntLine(input);

        if (!departmentPresent(conn, depId)) {
            System.out.println("Відділу з таким ID не існує.");
            return;
        }

        if (countByForeignKey(conn, "employees", "department_id", depId) > 0) {
            System.out.println("Неможливо видалити відділ.");
            System.out.println("Спочатку видаліть співробітників.");
            return;
        }

        try (PreparedStatement ps = conn.prepareStatement("DELETE FROM departments WHERE department_id = ?")) {
            ps.setInt(1, depId);
            ps.executeUpdate();
        }

        System.out.println("Відділ успішно видалено.");
    }

    private static boolean existsAny(Connection conn, String table) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table;
        try (Statement st = conn.createStatement();
             ResultSet rs = st.executeQuery(sql)) {
            rs.next();
            return rs.getInt(1) > 0;
        }
    }

    private static boolean departmentPresent(Connection conn, int depId) throws SQLException {
        return existsById(conn, "departments", "department_id", depId);
    }

    private static boolean employeePresent(Connection conn, int empId) throws SQLException {
        return existsById(conn, "employees", "employee_id", empId);
    }

    private static boolean taskPresent(Connection conn, int taskId) throws SQLException {
        return existsById(conn, "tasks", "task_id", taskId);
    }

    private static boolean existsById(Connection conn, String table, String idCol, int id) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + idCol + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private static int countByForeignKey(Connection conn, String table, String fkCol, int fkValue) throws SQLException {
        String sql = "SELECT COUNT(*) FROM " + table + " WHERE " + fkCol + " = ?";
        try (PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, fkValue);
            try (ResultSet rs = ps.executeQuery()) {
                rs.next();
                return rs.getInt(1);
            }
        }
    }

    private static int readIntLine(Scanner input) {
        while (true) {
            String raw = input.nextLine().trim();
            try {
                return Integer.parseInt(raw);
            } catch (NumberFormatException e) {
                System.out.print("Введіть число: ");
            }
        }
    }

    private interface IntCheck {
        boolean ok(int value) throws SQLException;
    }

    private static int readExistingId(Scanner input, IntCheck checker, String prompt, String err) throws SQLException {
        while (true) {
            System.out.print(prompt);
            int value = readIntLine(input);
            if (checker.ok(value)) return value;
            System.out.println(err);
        }
    }
}
