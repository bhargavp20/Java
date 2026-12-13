package enterprise.payroll;

public interface Payable {
    double computePay() throws enterprise.exceptions.PayrollCalculationException;
}
