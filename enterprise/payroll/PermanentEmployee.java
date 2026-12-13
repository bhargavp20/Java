package enterprise.payroll;

import enterprise.exceptions.PayrollCalculationException;

public class PermanentEmployee extends Employee {
    private final double monthlySalary;
    public PermanentEmployee(String id, String name, String taxId, double salary, StringBuffer log)
            throws PayrollCalculationException {
        super(id, name, taxId, salary, log);
        monthlySalary = salary;
    }
    @Override public double computePay() throws PayrollCalculationException {
        if (monthlySalary <= 0) throw new PayrollCalculationException("Permanent salary must be positive.");
        return monthlySalary;
    }
}
