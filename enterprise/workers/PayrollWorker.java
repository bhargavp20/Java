package enterprise.workers;

import enterprise.exceptions.InvalidTaxBracketException;
import enterprise.exceptions.PayrollCalculationException;
import enterprise.payroll.Employee;
import java.util.ArrayList;
import java.util.List;

/** Coordinates concurrent salary workers; every salary worker starts its own tax worker. */
public class PayrollWorker extends Thread {
    public static final class PayrollRecord {
        public final Employee employee;
        public final double gross, bonus, tax, net;
        PayrollRecord(Employee e, double gross, double bonus, double tax) {
            employee=e; this.gross=gross; this.bonus=bonus; this.tax=tax; this.net=gross+bonus-tax;
        }
    }
    private final List<Employee> employees;
    private final List<PayrollRecord> records;
    private final StringBuffer log;
    private final double taxRate;
    private final boolean executive;

    public PayrollWorker(List<Employee> employees, List<PayrollRecord> records, StringBuffer log, double taxRate, boolean executive) {
        super("Payroll-Dispatcher");
        this.employees=employees; this.records=records; this.log=log; this.taxRate=taxRate; this.executive=executive;
        if (executive) setPriority(Thread.MAX_PRIORITY);
    }
    @Override public void run() {
        List<Thread> salaryWorkers = new ArrayList<Thread>();
        for (Employee employee : employees) {
            Thread salaryWorker = new Thread(() -> processEmployee(employee), "Salary-Worker-" + employee.getEmployeeId());
            if (executive) salaryWorker.setPriority(Thread.MAX_PRIORITY);
            salaryWorkers.add(salaryWorker);
            salaryWorker.start();
        }
        for (Thread salaryWorker : salaryWorkers) {
            try { salaryWorker.join(); }
            catch (InterruptedException ex) {
                Thread.currentThread().interrupt();
                synchronized (log) { log.append("Payroll dispatcher interrupted while waiting for workers.\n"); }
                return;
            }
        }
    }
    private void processEmployee(Employee employee) {
        try {
            final double gross = employee.computePay();
            final double bonus = employee.getBonus();
            final double[] deduction = {0.0};
            final Exception[] failure = {null};
            Thread taxWorker = new Thread(() -> {
                try {
                    if (taxRate < 0 || taxRate > 1 || Double.isNaN(taxRate))
                        throw new InvalidTaxBracketException("Tax rate must be between 0 and 1.");
                    deduction[0] = (gross + bonus) * taxRate;
                    synchronized (log) { log.append("Tax calculated for ").append(employee.getEmployeeId()).append("\n"); }
                } catch (Exception ex) { failure[0] = ex; }
            }, "Tax-Worker-" + employee.getEmployeeId());
            if (executive) taxWorker.setPriority(Thread.MAX_PRIORITY);
            taxWorker.start();
            taxWorker.join();
            if (failure[0] != null) throw failure[0];
            PayrollRecord record = new PayrollRecord(employee, gross, bonus, deduction[0]);
            synchronized (records) { records.add(record); }
            employee.run();
            synchronized (log) { log.append("Salary processed for ").append(employee.getEmployeeId()).append("\n"); }
        } catch (InterruptedException ex) {
            Thread.currentThread().interrupt();
            synchronized (log) { log.append("Payroll interrupted for ").append(employee.getEmployeeId()).append("\n"); }
        } catch (PayrollCalculationException | InvalidTaxBracketException ex) {
            synchronized (log) { log.append("Skipped ").append(employee.getEmployeeId()).append(": ").append(ex.getMessage()).append("\n"); }
        } catch (Exception ex) {
            synchronized (log) { log.append("Skipped ").append(employee.getEmployeeId()).append(": ").append(ex.getMessage()).append("\n"); }
        }
    }
}
