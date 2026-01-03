PRAGMA foreign_keys = ON;

CREATE TABLE IF NOT EXISTS companies (
                                         id INTEGER PRIMARY KEY AUTOINCREMENT,
                                         name TEXT NOT NULL,
                                         revenue REAL NOT NULL DEFAULT 0
);

CREATE TABLE IF NOT EXISTS clients (
                                       id INTEGER PRIMARY KEY AUTOINCREMENT,
                                       company_id INTEGER NOT NULL,
                                       name TEXT NOT NULL,
                                       email TEXT,
                                       phone TEXT,
                                       has_paid INTEGER NOT NULL DEFAULT 0,
                                       FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS vehicles (
                                        id INTEGER PRIMARY KEY AUTOINCREMENT,
                                        company_id INTEGER NOT NULL,
                                        type TEXT NOT NULL,
                                        plate TEXT NOT NULL UNIQUE,
                                        capacity_people INTEGER,
                                        capacity_weight REAL,
                                        FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS employees (
                                         id INTEGER PRIMARY KEY AUTOINCREMENT,
                                         company_id INTEGER NOT NULL,
                                         full_name TEXT NOT NULL,
                                         role TEXT NOT NULL,
                                         salary REAL NOT NULL DEFAULT 0,
                                         FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE
    );

CREATE TABLE IF NOT EXISTS qualifications (
    id INTEGER PRIMARY KEY AUTOINCREMENT,
    name TEXT NOT NULL UNIQUE
);

CREATE TABLE IF NOT EXISTS employee_qualifications (
    employee_id INTEGER NOT NULL,
    qualification_id INTEGER NOT NULL,
    PRIMARY KEY (employee_id, qualification_id),
    FOREIGN KEY (employee_id) REFERENCES employees(id) ON DELETE CASCADE,
    FOREIGN KEY (qualification_id) REFERENCES qualifications(id) ON DELETE CASCADE
);

CREATE TABLE IF NOT EXISTS transports (
                                          id INTEGER PRIMARY KEY AUTOINCREMENT,
                                          company_id INTEGER NOT NULL,
                                          client_id INTEGER NOT NULL,
                                          vehicle_id INTEGER NOT NULL,
                                          driver_id INTEGER NOT NULL,
                                          start_point TEXT NOT NULL,
                                          end_point TEXT NOT NULL,
                                          depart_at TEXT NOT NULL,
                                          arrive_at TEXT NOT NULL,
                                          cargo_type TEXT NOT NULL,
                                          cargo_weight REAL,
                                          price REAL NOT NULL,
                                          is_paid INTEGER NOT NULL DEFAULT 0,
                                          FOREIGN KEY (company_id) REFERENCES companies(id) ON DELETE CASCADE,
    FOREIGN KEY (client_id) REFERENCES clients(id) ON DELETE RESTRICT,
    FOREIGN KEY (vehicle_id) REFERENCES vehicles(id) ON DELETE RESTRICT,
    FOREIGN KEY (driver_id) REFERENCES employees(id) ON DELETE RESTRICT
    );

CREATE INDEX IF NOT EXISTS idx_company_name ON companies(name);
CREATE INDEX IF NOT EXISTS idx_company_revenue ON companies(revenue);
CREATE INDEX IF NOT EXISTS idx_employee_salary ON employees(salary);
CREATE INDEX IF NOT EXISTS idx_qualification_name ON qualifications(name);
CREATE INDEX IF NOT EXISTS idx_empqual_qual ON employee_qualifications(qualification_id);
CREATE INDEX IF NOT EXISTS idx_transport_destination ON transports(end_point);