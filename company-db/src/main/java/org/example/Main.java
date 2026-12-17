package org.example;

import org.example.dao.CompanyDao;
import org.example.db.DatabaseConnection;
import org.example.model.Department;
import org.example.model.Employee;
import org.example.model.Task;

import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final Scanner SCANNER = new Scanner(System.in, StandardCharsets.UTF_8);

    public static void main(String[] args) {
        DatabaseConnection database;
        try {
            database = new DatabaseConnection();
        } catch (IllegalStateException e) {
            System.out.println("Помилка налаштувань: " + e.getMessage());
            return;
        }

        // Перевіряємо, що з'єднання з базою встановлюється
        try (Connection connection = database.getConnection()) {
            System.out.println("З'єднання з базою даних встановлено: " + database.getUrl());
            System.out.println("СУБД: " + connection.getMetaData().getDatabaseProductName()
                    + " " + connection.getMetaData().getDatabaseProductVersion());
        } catch (SQLException e) {
            System.out.println("Не вдалося підключитися до бази даних: " + e.getMessage());
            System.out.println("Перевірте, що сервер MySQL запущено, а в db.properties вказано правильний пароль.");
            return;
        }

        CompanyDao dao = new CompanyDao(database);
        boolean running = true;
        while (running) {
            printMenu();
            int choice = readInt("Ваш вибір: ");
            try {
                switch (choice) {
                    case 1 -> printEmployees("Усі співробітники:", dao.findAllEmployees());
                    case 2 -> printTasks("Усі завдання:", dao.findAllTasks());
                    case 3 -> showEmployeesOfDepartment(dao);
                    case 4 -> addTask(dao);
                    case 5 -> showTasksOfEmployee(dao);
                    case 6 -> deleteEmployee(dao);
                    case 7 -> printDepartments(dao.findAllDepartments());
                    case 0 -> running = false;
                    default -> System.out.println("Немає такого пункту меню.");
                }
            } catch (SQLException e) {
                System.out.println("Помилка під час роботи з базою даних: " + e.getMessage());
            }
        }
        System.out.println("Роботу завершено.");
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("=== База даних \"Компанія\" ===");
        System.out.println("1. Список усіх співробітників");
        System.out.println("2. Список усіх завдань");
        System.out.println("3. Співробітники зазначеного відділу");
        System.out.println("4. Додати завдання співробітнику");
        System.out.println("5. Завдання зазначеного співробітника");
        System.out.println("6. Видалити співробітника");
        System.out.println("7. Список відділів");
        System.out.println("0. Вихід");
    }

    private static void showEmployeesOfDepartment(CompanyDao dao) throws SQLException {
        printDepartments(dao.findAllDepartments());
        int departmentId = readInt("Введіть номер відділу: ");
        if (!dao.departmentExists(departmentId)) {
            System.out.println("Відділу з номером " + departmentId + " немає.");
            return;
        }
        printEmployees("Співробітники відділу №" + departmentId + ":", dao.findEmployeesByDepartment(departmentId));
    }

    private static void addTask(CompanyDao dao) throws SQLException {
        int employeeId = readInt("Введіть номер співробітника: ");
        Employee employee = dao.findEmployeeById(employeeId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + employeeId + " немає.");
            return;
        }
        String description = readText("Опис завдання (до 50 символів): ", 50);
        int taskId = dao.addTask(employeeId, description);
        System.out.println("Додано завдання №" + taskId + " для співробітника "
                + employee.lastName() + " " + employee.firstName());
        printTasks("Тепер завдання співробітника:", dao.findTasksByEmployee(employeeId));
    }

    private static void showTasksOfEmployee(CompanyDao dao) throws SQLException {
        int employeeId = readInt("Введіть номер співробітника: ");
        Employee employee = dao.findEmployeeById(employeeId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + employeeId + " немає.");
            return;
        }
        printTasks("Завдання співробітника " + employee.lastName() + " " + employee.firstName() + ":",
                dao.findTasksByEmployee(employeeId));
    }

    private static void deleteEmployee(CompanyDao dao) throws SQLException {
        int employeeId = readInt("Введіть номер співробітника для видалення: ");
        Employee employee = dao.findEmployeeById(employeeId);
        if (employee == null) {
            System.out.println("Співробітника з номером " + employeeId + " немає.");
            return;
        }
        int tasksCount = dao.findTasksByEmployee(employeeId).size();
        if (dao.deleteEmployee(employeeId)) {
            System.out.println("Співробітника " + employee.lastName() + " " + employee.firstName()
                    + " видалено разом з його завданнями (" + tasksCount + ").");
        }
    }

    private static void printDepartments(List<Department> departments) {
        System.out.println();
        System.out.println("Відділи:");
        System.out.printf("%-4s %-16s %-15s%n", "№", "Назва", "Телефон");
        for (Department d : departments) {
            System.out.printf("%-4d %-16s %-15s%n", d.id(), d.name(), d.phone() == null ? "-" : d.phone());
        }
    }

    private static void printEmployees(String title, List<Employee> employees) {
        System.out.println();
        System.out.println(title);
        if (employees.isEmpty()) {
            System.out.println("Співробітників не знайдено.");
            return;
        }
        System.out.printf("%-4s %-12s %-10s %-20s %s%n", "№", "Прізвище", "Ім'я", "Посада", "Відділ");
        for (Employee e : employees) {
            System.out.printf("%-4d %-12s %-10s %-20s %d. %s%n", e.id(), e.lastName(), e.firstName(),
                    e.position() == null ? "-" : e.position(), e.departmentId(), e.departmentName());
        }
        System.out.println("Усього: " + employees.size());
    }

    private static void printTasks(String title, List<Task> tasks) {
        System.out.println();
        System.out.println(title);
        if (tasks.isEmpty()) {
            System.out.println("Завдань не знайдено.");
            return;
        }
        System.out.printf("%-4s %-45s %s%n", "№", "Опис", "Виконавець");
        for (Task t : tasks) {
            System.out.printf("%-4d %-45s %d. %s%n", t.id(), t.description(), t.employeeId(), t.employeeName());
        }
        System.out.println("Усього: " + tasks.size());
    }

    private static int readInt(String prompt) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            try {
                return Integer.parseInt(line);
            } catch (NumberFormatException e) {
                System.out.println("Потрібно ввести ціле число.");
            }
        }
    }

    private static String readText(String prompt, int maxLength) {
        while (true) {
            System.out.print(prompt);
            String line = SCANNER.nextLine().trim();
            if (line.isEmpty()) {
                System.out.println("Значення не може бути порожнім.");
            } else if (line.length() > maxLength) {
                System.out.println("Занадто довгий текст: " + line.length() + " символів, максимум " + maxLength + ".");
            } else {
                return line;
            }
        }
    }
}
