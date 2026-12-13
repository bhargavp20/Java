package enterprise.payroll;

import enterprise.exceptions.PayrollCalculationException;
import java.util.concurrent.atomic.AtomicInteger;

/** Shared employee data and behavior. Each employee is also a small Runnable task. */
public abstract class Employee implements Payable, Runnable {
    public static final String COMPANY_PREFIX = "ENT-";
    private static final AtomicInteger EMPLOYEE_COUNT = new AtomicInteger();

    private final String employeeId;
    private final String name;
    private final String taxId;
    private final Double basePay; // Demonstrates the Double wrapper and autoboxing.
    private volatile double bonus;
    private final StringBuffer executionLog;

    protected Employee(String employeeId, String name, String taxId, double basePay, StringBuffer log)
            throws PayrollCalculationException {
        if (basePay <= 0 || Double.isNaN(basePay) || Double.isInfinite(basePay)) {
            throw new PayrollCalculationException("Salary must be a finite positive amount.");
        }
        validateTaxId(taxId);
        this.employeeId = COMPANY_PREFIX + employeeId;
        this.name = name;
        this.taxId = taxId;
        this.basePay = basePay; // autoboxed to Double
        this.executionLog = log;
        EMPLOYEE_COUNT.incrementAndGet();
    }

    private static void validateTaxId(String value) throws PayrollCalculationException {
        if (value == null) throw new PayrollCalculationException("Tax ID is required (format TAX-1234567).");
        String[] parts = value.trim().split("-", -1);
        try {
            if (parts.length != 2 || !"TAX".equalsIgnoreCase(parts[0]) || parts[1].length() != 7)
                throw new NumberFormatException();
            Integer.parseInt(parts[1]); // Parse the numeric portion to validate it.
        } catch (NumberFormatException ex) {
            throw new PayrollCalculationException("Invalid tax ID '" + value + "'. Expected TAX-1234567.");
        }
    }

    public abstract double computePay() throws PayrollCalculationException;
    public double calculateBonus(double percentage) {
        if (percentage < 0) throw new IllegalArgumentException("Bonus percentage cannot be negative.");
        return computeBasePay() * percentage;
    }
    public double calculateBonus(double fixedAmount, boolean fixedBonus) {
        if (fixedAmount < 0) throw new IllegalArgumentException("Bonus cannot be negative.");
        return fixedAmount;
    }
    protected double computeBasePay() { return basePay.doubleValue(); }
    public double getBonus() { return bonus; }
    public void setBonus(double value) {
        if (value < 0 || Double.isNaN(value)) throw new IllegalArgumentException("Bonus cannot be negative.");
        bonus = value;
    }
    public String getEmployeeId() { return employeeId; }
    public String getName() { return name; }
    public String getTaxId() { return taxId; }
    public static int getEmployeeCount() { return EMPLOYEE_COUNT.get(); }
    @Override public void run() {
        synchronized (executionLog) { executionLog.append("Task executed for ").append(employeeId).append(" ( ").append(name).append(" )\n"); }
    }
}
