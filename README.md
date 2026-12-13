# Enterprise Employee Payroll & Task Execution System

A beginner-friendly Java console project that accepts permanent and contract employee details, calculates gross pay, bonus, tax, and net pay, then logs payroll task execution.

## Architecture

- `enterprise.payroll`: `Payable`, abstract `Employee`, `PermanentEmployee`, `Contractor`, and `PayrollMain`.
- `enterprise.exceptions`: `PayrollCalculationException` and `InvalidTaxBracketException`.
- `enterprise.workers`: `PayrollWorker`, which processes salary work and starts a separate tax thread per employee.
- `.vscode`: launch and task configurations. `run.sh` and `run.bat` compile every source file before launching the main class.

## Concepts demonstrated

Abstraction, inheritance, polymorphism, interface implementation, overriding `computePay()`, overloaded bonus methods, static employee counter, final company prefix, `Double` wrapper/autoboxing, parsed and validated tax IDs, synchronized `StringBuffer` logging and synchronized result updates, concurrent payroll/tax threads, and executive thread priority.

Tax rates are decimal fractions from `0` through `1`; an invalid rate is reported in the execution log and the affected employee is skipped. Invalid salaries, hours, tax IDs, and bonus inputs are handled without terminating the application.

## Requirements

A standard JDK with `javac` and `java` on `PATH` (JDK 8 or later). No build tool or external library is required.

## Run in VS Code

Open this folder in VS Code. Use **Run and Debug** and choose **Run PayrollMain**. To compile and run from Tasks, select **Terminal → Run Task → Compile and Run Payroll**. The task runs the platform script, which discovers and compiles all Java sources into `out/` before starting the console app.

## Run in Windows CMD or PowerShell

From the project root:

```bat
run.bat
```

The script finds all Java files, compiles them into `out/`, and starts the console program.

## Run in Ubuntu / WSL

From the project root:

```sh
chmod +x run.sh
./run.sh
java -cp ./out enterprise.payroll.PayrollMain
```

The script uses standard `find`, `javac`, and `java`; source code is identical on Windows and Linux.

## Manual compile and launch

Windows PowerShell:

```powershell
Get-ChildItem enterprise -Recurse -Filter *.java | ForEach-Object { $_.FullName } | Set-Content sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out enterprise.payroll.PayrollMain
```

Ubuntu/WSL:

```sh
find enterprise -name '*.java' -print > sources.txt
mkdir -p out
javac -encoding UTF-8 -d out @sources.txt
java -cp out enterprise.payroll.PayrollMain
```

## Sample session

Input (one permanent employee and one contractor):

```text
2
P
101
Asha Rao
TAX-1234567
5000
R
0.10
C
202
Ravi Das
TAX-7654321
50
80
F
250
0.20
N
```

Representative output (thread log ordering can vary):

```text
ENT-101 | Asha Rao | Gross: 5000.00 | Bonus: 500.00 | Tax: 1100.00 | Net: 4400.00
ENT-202 | Ravi Das | Gross: 4000.00 | Bonus: 250.00 | Tax: 850.00 | Net: 3400.00
Employees registered: 2
Payroll records completed: 2
```

