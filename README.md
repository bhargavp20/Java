# Enterprise Employee Payroll & Task Execution System

A beginner-friendly Java console application that accepts permanent and contract employee details, calculates payroll, and demonstrates object-oriented programming, exception handling, collections, and multithreading.

## Contents

- [Project overview](#project-overview)
- [Features](#features)
- [Technologies and requirements](#technologies-and-requirements)
- [Project structure](#project-structure)
- [How the program works](#how-the-program-works)
- [Payroll calculations](#payroll-calculations)
- [Program screenshots](#program-screenshots)
- [How to compile and run](#how-to-compile-and-run)
- [Class-by-class explanation](#class-by-class-explanation)
- [Flow diagrams](#flow-diagrams)
- [Java concepts demonstrated](#java-concepts-demonstrated)
- [Input validation and exceptions](#input-validation-and-exceptions)
- [Limitations and implementation notes](#limitations-and-implementation-notes)

## Project overview

The system supports two employee categories:

1. **Permanent employee** – receives a fixed monthly salary.
2. **Contractor** – receives pay based on hourly rate multiplied by hours worked.

For each accepted employee, the user chooses a bonus option. After employee details are collected, the program starts a payroll dispatcher thread. The dispatcher starts a separate salary-processing thread for each employee, and each salary-processing thread starts a tax-calculation thread. The program then displays completed payroll records and a shared execution log.

## Features

- Accepts details for multiple employees.
- Supports permanent employees and contractors.
- Calculates gross pay.
- Supports percentage-based, fixed, or no bonus.
- Calculates tax deductions and net pay.
- Validates employee input and tax ID format.
- Uses custom checked exceptions for payroll and tax errors.
- Processes employees concurrently using Java threads.
- Uses synchronized access for shared payroll records and log updates.
- Optionally assigns maximum thread priority for an executive payroll run.

## Technologies and requirements

- Java Development Kit (JDK) 8 or later.
- `javac` Java compiler and `java` launcher available on `PATH`.
- Ubuntu, WSL, Windows, or another operating system with a compatible JDK.
- No external libraries or build tool are required.

Check Java installation:

```bash
java -version
javac -version
```

## Project structure

```text
Java/
├── enterprise/
│   ├── payroll/
│   │   ├── Payable.java
│   │   ├── Employee.java
│   │   ├── PermanentEmployee.java
│   │   ├── Contractor.java
│   │   └── PayrollMain.java
│   ├── exceptions/
│   │   ├── PayrollCalculationException.java
│   │   └── InvalidTaxBracketException.java
│   └── workers/
│       └── PayrollWorker.java
├── assets/
│   ├── payroll-input.webp
│   └── payroll-output.webp
├── run.sh
├── run.bat
└── README.md
```

The `out/` directory and `sources.txt` are generated during compilation and do not need to be committed to Git.

## How the program works

1. `PayrollMain` starts and asks how many employees will be entered.
2. For each employee, it reads the employee type, ID, name, and tax ID.
3. It creates either a `PermanentEmployee` or `Contractor` object.
4. It asks for the bonus mode: percentage (`R`), fixed amount (`F`), or none (`N`).
5. It reads the tax rate and whether this is an executive payroll run.
6. It creates and starts `PayrollWorker`.
7. `PayrollWorker` starts one salary-processing thread per employee.
8. Each salary-processing thread calculates gross pay and starts a tax thread for that employee.
9. After tax calculation, a `PayrollRecord` is added to the shared records list.
10. The main thread waits for payroll processing to finish, then displays the records and execution log.

## Payroll calculations

### Gross pay

- **Permanent employee:** `gross pay = monthly salary`
- **Contractor:** `gross pay = hourly rate × hours worked`

### Bonus

- **Rate (`R`):** bonus is calculated using the percentage entered by the user.
- **Fixed (`F`):** bonus is the fixed amount entered by the user.
- **None (`N`):** bonus remains zero.

In the current implementation, the percentage bonus method uses the employee's stored base-pay value. For a permanent employee this is the monthly salary; for a contractor the stored base-pay value is the hourly rate.

### Tax and net pay

```text
Tax = (Gross Pay + Bonus) × Tax Rate
Net Pay = Gross Pay + Bonus − Tax
```

The tax rate is entered as a decimal fraction: `0.05` means 5%, and `0.20` means 20%.

## Program screenshots

### Employee input and program execution

![Terminal showing employee input and payroll execution](assets/payroll-input.webp)

### Payroll details and execution log

![Terminal showing formatted payroll details and execution log](assets/payroll-output.webp)

## How to compile and run

### Ubuntu / WSL

Open a terminal in the project root (the directory containing `enterprise/` and `run.sh`):

```bash
chmod +x run.sh
./run.sh
java -cp ./out enterprise.payroll.PayrollMain
```

The script creates `out/`, compiles all Java source files into it, and launches the main class.

You can also compile and run manually:

```bash
mkdir -p out
find enterprise -name '*.java' -print > sources.txt
javac -encoding UTF-8 -d out @sources.txt
java -cp out enterprise.payroll.PayrollMain
```

### Windows CMD / PowerShell

Run from the project root:

```bat
run.bat
```

### VS Code

Open the project root in VS Code. The `.vscode/launch.json` and `.vscode/tasks.json` files can be used for Run and Debug or the configured compile-and-run task, if those configuration files are included in the repository.

## Class-by-class explanation

### `Payable.java` — interface

Declares the `computePay()` method. Classes that implement `Payable` promise to provide their own pay-calculation implementation. The method can report a `PayrollCalculationException`.

### `Employee.java` — abstract parent class

Contains common employee information and behavior:

- Employee ID, name, tax ID, base pay, bonus, and execution log.
- Implements `Payable` and `Runnable`.
- Declares `computePay()` as abstract so each employee type supplies its own calculation.
- Provides overloaded `calculateBonus()` methods for percentage and fixed bonuses.
- Validates the tax ID and maintains a static employee counter.
- Implements `run()` to append an employee task message to the shared log.

### `PermanentEmployee.java` — permanent employee

Extends `Employee`. Stores monthly salary and overrides `computePay()` to return that salary after checking it is positive.

### `Contractor.java` — contract employee

Extends `Employee`. Stores hourly rate and hours worked. Overrides `computePay()` to return `hourlyRate × hoursWorked`, after validating the hours and resulting pay.

### `PayrollCalculationException.java` — custom exception

A checked exception used for invalid payroll-related values, such as invalid salary, contractor pay, or tax ID.

### `InvalidTaxBracketException.java` — custom exception

A checked exception used when the tax rate is outside the allowed range of 0 to 1.

### `PayrollWorker.java` — payroll thread coordinator

Extends `Thread`. It starts salary-processing threads for the employees. Each salary-processing thread:

1. Calls the employee's `computePay()` method.
2. Reads the employee's bonus.
3. Starts and waits for a tax-calculation thread.
4. Creates a `PayrollRecord` and adds it to the shared list.
5. Calls the employee's `run()` method to log task execution.
6. Adds a salary-processed message to the log.

`PayrollRecord` is a static nested class inside `PayrollWorker`. It stores the employee reference, gross pay, bonus, tax, and calculated net pay.

### `PayrollMain.java` — application entry point

Contains `main()`. It reads and validates input, creates employee objects, configures the payroll worker, starts it, waits using `join()`, and prints the payroll records and execution log.

## Flow diagrams

### Overall application flow

```mermaid
flowchart TD
    A([Start]) --> B[PayrollMain starts]
    B --> C[Read number of employees]
    C --> D[Read employee details]
    D --> E{Employee type?}
    E -->|P| F[Create PermanentEmployee]
    E -->|C| G[Create Contractor]
    F --> H[Read bonus choice]
    G --> H
    H --> I[Add valid employee to list]
    I --> J{More employees?}
    J -->|Yes| D
    J -->|No| K[Read tax rate and executive option]
    K --> L[Create and start PayrollWorker]
    L --> M[Wait for worker using join]
    M --> N[Display payroll records]
    N --> O[Display execution log]
    O --> P([End])
```

### Multithreading flow

```mermaid
flowchart TD
    A[Main thread] --> B[Starts PayrollWorker]
    B --> C[Payroll dispatcher thread]
    C --> D1[Salary worker for employee 1]
    C --> D2[Salary worker for employee 2]
    C --> D3[Salary worker for employee N]
    D1 --> E1[Calculate gross pay and read bonus]
    D2 --> E2[Calculate gross pay and read bonus]
    D3 --> E3[Calculate gross pay and read bonus]
    E1 --> F1[Start tax worker 1]
    E2 --> F2[Start tax worker 2]
    E3 --> F3[Start tax worker N]
    F1 --> G1[Calculate tax and join]
    F2 --> G2[Calculate tax and join]
    F3 --> G3[Calculate tax and join]
    G1 --> H1[Store payroll record and log task]
    G2 --> H2[Store payroll record and log task]
    G3 --> H3[Store payroll record and log task]
    H1 --> I[Dispatcher joins salary workers]
    H2 --> I
    H3 --> I
    I --> J[Main thread continues and prints results]
```

The salary workers can run concurrently. The order of messages in the execution log can therefore vary between runs.

### Employee type decision

```mermaid
flowchart TD
    A[Read employee type] --> B{Type is P?}
    B -->|Yes| C[Read monthly salary]
    C --> D[Create PermanentEmployee]
    B -->|No: C| E[Read hourly rate and hours]
    E --> F[Create Contractor]
    D --> G[Choose bonus mode]
    F --> G
    G --> H{Bonus mode}
    H -->|R| I[Calculate percentage bonus]
    H -->|F| J[Use fixed bonus]
    H -->|N| K[Keep bonus at zero]
    I --> L[Add employee]
    J --> L
    K --> L
```

## Java concepts demonstrated

| Concept | Where it appears | What it demonstrates |
|---|---|---|
| Packages | `enterprise.payroll`, `enterprise.exceptions`, `enterprise.workers` | Organizing related classes |
| Interface | `Payable` | Defining a required behavior |
| Abstract class | `Employee` | Sharing common state and requiring subclasses to implement pay calculation |
| Inheritance | `PermanentEmployee extends Employee`, `Contractor extends Employee` | Reusing common employee behavior |
| Method overriding | `computePay()` in both employee subclasses | Different pay calculations through a common method |
| Method overloading | `calculateBonus()` in `Employee` | Same method name with different parameter lists |
| Polymorphism | `Employee employee` in `PayrollMain` | One parent reference can refer to either employee subtype |
| Encapsulation | Private employee fields and public methods | Controlling access to object data |
| Static members | Employee counter and company prefix | Class-level data shared by employee objects |
| Final members | Company prefix and immutable employee fields | Values that cannot be reassigned |
| Wrapper class and autoboxing | `Double basePay` | Storing a primitive `double` in a wrapper object |
| Exception handling | `try`, `catch`, and custom exceptions | Handling invalid input and payroll failures |
| Collections and generics | `List<Employee>`, `ArrayList<>` | Storing groups of typed objects |
| Multithreading | `PayrollWorker` and created `Thread` objects | Running employee payroll tasks concurrently |
| Synchronization | Shared `records` list and `StringBuffer` log | Coordinating access to shared data |
| Thread priority | `Thread.MAX_PRIORITY` | Demonstrating thread-priority configuration |
| `join()` | Main, dispatcher, and tax worker threads | Waiting for another thread to finish |

## Input validation and exceptions

- Employee count must be between 1 and 1000.
- Employee type must be `P` or `C`.
- Tax ID must follow the format `TAX-` followed by seven digits.
- Permanent salary and contractor pay must be positive.
- Contractor hours must be between 0 and 744.
- Bonus values and percentages cannot be negative.
- Tax rate must be between 0 and 1. If invalid, the affected payroll calculation is skipped and logged.
- Numeric input is checked for valid finite values.

## Limitations and implementation notes

- This is an educational console project. It does not connect to a database, bank, or external payroll service.
- Employee and payroll data exist only while the program is running.
- Thread scheduling and execution-log ordering are not deterministic.
- Thread priority is a scheduling hint; it does not guarantee that a thread will execute first.
- In the current code, percentage bonuses use the stored base-pay value. For contractors, that value is the hourly rate passed to the `Employee` constructor, not the contractor's total monthly gross pay. If the intended rule is to calculate a contractor's percentage bonus on gross pay, the bonus calculation design should be changed accordingly.
- The employee counter increments when an employee object is constructed. An object that is constructed but later rejected during bonus input may therefore affect the counter even though it is not added to the employee list.

---

**Project:** Enterprise Employee Payroll & Task Execution System  
**Language:** Java  
**Execution:** Console application
