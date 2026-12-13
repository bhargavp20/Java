package enterprise.payroll;

import enterprise.exceptions.PayrollCalculationException;

public class Contractor extends Employee {
    private final double hourlyRate;
    private final int hoursWorked;
    public Contractor(String id, String name, String taxId, double hourlyRate, int hoursWorked, StringBuffer log)
            throws PayrollCalculationException {
        super(id, name, taxId, hourlyRate, log);
        if (hoursWorked < 0 || hoursWorked > 744) throw new PayrollCalculationException("Hours worked must be between 0 and 744.");
        this.hourlyRate = hourlyRate;
        this.hoursWorked = hoursWorked;
    }
    @Override public double computePay() throws PayrollCalculationException {
        double amount = hourlyRate * hoursWorked;
        if (amount <= 0 || Double.isInfinite(amount)) throw new PayrollCalculationException("Contract pay must be positive and finite.");
        return amount;
    }
}
