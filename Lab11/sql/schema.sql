CREATE TABLE IF NOT EXISTS departments (
    department_id INTEGER PRIMARY KEY,
    name CHAR(30) NOT NULL,
    phone CHAR(15)
);

CREATE TABLE IF NOT EXISTS employees (
    employee_id INTEGER PRIMARY KEY,
    last_name VARCHAR(20) NOT NULL,
    first_name VARCHAR(10) NOT NULL,
    position VARCHAR(20),
    department_id INTEGER NOT NULL,
    FOREIGN KEY (department_id) REFERENCES departments(department_id) ON DELETE RESTRICT
);

CREATE TABLE IF NOT EXISTS tasks (
    task_id INTEGER PRIMARY KEY AUTOINCREMENT,
    description VARCHAR(50) NOT NULL,
    employee_id INTEGER NOT NULL,
    FOREIGN KEY (employee_id) REFERENCES employees(employee_id) ON DELETE CASCADE
);

INSERT INTO departments (department_id, name, phone) VALUES
    (1, 'Engineering', '+380441112233'),
    (2, 'QA & Testing', '+380441112244'),
    (3, 'Analytics', NULL);

INSERT INTO employees (employee_id, last_name, first_name, position, department_id) VALUES
    (101, 'Kovalenko', 'Andrii', 'Backend Developer', 1),
    (102, 'Shevchenko', 'Olena', 'Java Engineer', 1),
    (103, 'Bondar', 'Maksym', 'QA Automation', 2),
    (104, 'Melnyk', 'Iryna', NULL, 2),
    (105, 'Tkachenko', 'Dmytro', 'Data Analyst', 3),
    (106, 'Savchenko', 'Sofiia', 'BI Engineer', 3);

INSERT INTO tasks (description, employee_id) VALUES
    ('Implement REST endpoints', 101),
    ('Optimize SQL indexes', 101),
    ('Migrate service to Java 21', 102),
    ('Write regression test suite', 103),
    ('Verify API error handling', 104),
    ('Build monthly KPI report', 105),
    ('Clean warehouse staging tables', 106);