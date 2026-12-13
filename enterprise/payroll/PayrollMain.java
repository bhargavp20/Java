package enterprise.payroll;

import enterprise.exceptions.PayrollCalculationException;
import enterprise.workers.PayrollWorker;
import enterprise.workers.PayrollWorker.PayrollRecord;
import java.util.ArrayList;
import java.util.List;
import java.util.Scanner;

/** Console application for entering employees and running payroll concurrently. */
public class PayrollMain {
    public static void main(String[] args) {
        StringBuffer log = new StringBuffer();
        List<Employee> employees = new ArrayList<Employee>();
        List<PayrollRecord> records = new ArrayList<PayrollRecord>();
        try (Scanner input = new Scanner(System.in)) {
            System.out.println("=== Enterprise Employee Payroll & Task Execution System ===");
            int count = readInt(input, "Number of employees: ", 1, 1000);
            for (int i = 1; i <= count; i++) {
                System.out.println("\nEmployee " + i + " (P=Permanent, C=Contractor)");
                String type = readChoice(input, "Type: ", "PC");
                String id = readLine(input, "Employee ID: ");
                String name = readLine(input, "Name: ");
                String taxId = readLine(input, "Tax ID (TAX-1234567): ");
                try {
                    Employee employee;
                    if (type.equalsIgnoreCase("P")) {
                        double salary = readDouble(input, "Monthly salary: ");
                        employee = new PermanentEmployee(id, name, taxId, salary, log);
                    } else {
                        double rate = readDouble(input, "Hourly rate: ");
                        int hours = readInt(input, "Hours worked this month: ", 0, 744);
                        employee = new Contractor(id, name, taxId, rate, hours, log);
                    }
                    String bonusMode = readChoice(input, "Bonus mode (R=rate, F=fixed, N=none): ", "RFN");
                    if (bonusMode.equalsIgnoreCase("R")) {
                        double percent = readDouble(input, "Bonus percentage (e.g. 0.10): ");
                        employee.setBonus(employee.calculateBonus(percent));
                    } else if (bonusMode.equalsIgnoreCase("F")) {
                        double amount = readDouble(input, "Fixed bonus: ");
                        employee.setBonus(employee.calculateBonus(amount, true));
                    }
                    employees.add(employee);
                } catch (PayrollCalculationException | IllegalArgumentException ex) {
                    System.out.println("Employee not added: " + ex.getMessage());
                    synchronized (log) { log.append("Input rejected for ").append(id).append(": ").append(ex.getMessage()).append("\n"); }
                }
            }
            double taxRate = readDouble(input, "Tax rate as a decimal (0 to 1): ");
            boolean executive = readChoice(input, "Executive payroll run? (Y/N): ", "YN").equalsIgnoreCase("Y");
            PayrollWorker worker = new PayrollWorker(employees, records, log, taxRate, executive);
            worker.start();
            worker.join();
        } catch (Exception ex) {
            System.out.println("Unable to complete payroll input: " + ex.getMessage());
        }

        
        System.out.println("\n====================== PAYROLL DETAILS ======================");

        System.out.printf("%-12s %-20s %14s %14s %14s %14s%n",
                "EMPLOYEE ID", "NAME", "GROSS PAY", "BONUS", "TAX", "NET PAY");

        System.out.println("----------------------------------------------------------------------------------------------");

        synchronized (records) {
            for (PayrollRecord record : records) {
                System.out.printf("%-12s %-20s %14.2f %14.2f %14.2f %14.2f%n",
                        record.employee.getEmployeeId(),
                        record.employee.getName(),
                        record.gross,
                        record.bonus,
                        record.tax,
                        record.net);
            }
        }

        System.out.println("----------------------------------------------------------------------------------------------");
        System.out.println("Employees registered       : " + Employee.getEmployeeCount());
        System.out.println("Payroll records completed  : " + records.size());

        System.out.println("Employees registered: " + Employee.getEmployeeCount());
        System.out.println("Payroll records completed: " + records.size());
        System.out.println("\n--- Execution Log ---\n" + log);
    }

    private static String readLine(Scanner input, String prompt) {
        System.out.print(prompt);
        return input.nextLine().trim();
    }
    private static String readChoice(Scanner input, String prompt, String allowed) {
        while (true) {
            String value = readLine(input, prompt);
            if (value.length() == 1 && allowed.toUpperCase().contains(value.toUpperCase())) return value;
            System.out.println("Please enter one of: " + allowed + ".");
        }
    }
    private static int readInt(Scanner input, String prompt, int min, int max) {
        while (true) {
            try {
                int value = Integer.parseInt(readLine(input, prompt));
                if (value >= min && value <= max) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a whole number from " + min + " to " + max + ".");
        }
    }
    private static double readDouble(Scanner input, String prompt) {
        while (true) {
            try {
                double value = Double.parseDouble(readLine(input, prompt));
                if (!Double.isNaN(value) && !Double.isInfinite(value)) return value;
            } catch (NumberFormatException ignored) { }
            System.out.println("Enter a valid finite number.");
        }
    }
}
