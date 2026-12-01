CREATE TABLE department (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);

CREATE TABLE job_grade (
    id    BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(100) NOT NULL UNIQUE
);


CREATE TABLE employee (
    id         BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_no   VARCHAR(10) NOT NULL UNIQUE,
    name   VARCHAR(100) NOT NULL,
    department_id   BIGINT NOT NULL REFERENCES department(id),
    job_grade_id   BIGINT NOT NULL REFERENCES job_grade(id),
    hire_date   DATE   NOT NULL,
    status   VARCHAR(10) NOT NULL CHECK (status IN ('ACTIVE', 'RESIGNED'))
);

CREATE TABLE bonus_period (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    name  VARCHAR(100) NOT NULL,
    start_date   DATE NOT NULL,
    end_date   DATE NOT NULL,
    CHECK (start_date <= end_date),
    UNIQUE (name)
);

CREATE TABLE performance_review (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT NOT NULL REFERENCES employee (id),
    bonus_period_id   BIGINT NOT NULL REFERENCES bonus_period (id),
    grade   VARCHAR(1) NOT NULL,
    CHECK (grade IN ('A', 'B', 'C', 'D')),
    UNIQUE (employee_id, bonus_period_id)
);

CREATE TABLE bonus_rule (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    version_name  VARCHAR(100) NOT NULL,
    start_date   DATE NOT NULL,
    end_date   DATE NOT NULL,
    base_amount   DECIMAL(10, 0) NOT NULL,
    CHECK (start_date <= end_date),
    CHECK (base_amount >= 0),
    UNIQUE (version_name)
);

CREATE TABLE rule_job_grade (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bonus_rule_id  BIGINT NOT NULL REFERENCES bonus_rule (id),
    job_grade_id   BIGINT NOT NULL REFERENCES job_grade (id),
    coefficient   DECIMAL(5, 2) NOT NULL,
    CHECK (coefficient >= 0),
    UNIQUE (bonus_rule_id, job_grade_id)
);

CREATE TABLE rule_performance (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    bonus_rule_id  BIGINT NOT NULL REFERENCES bonus_rule (id),
    grade   VARCHAR(1) NOT NULL,
    coefficient   DECIMAL(5, 2) NOT NULL,
    CHECK (grade IN ('A', 'B', 'C', 'D')),
    CHECK (coefficient >= 0),
    UNIQUE (bonus_rule_id, grade)
);

CREATE TABLE bonus_slip (
    id          BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    employee_id  BIGINT NOT NULL REFERENCES employee (id),
    bonus_period_id  BIGINT NOT NULL REFERENCES bonus_period (id),
    bonus_rule_id  BIGINT NOT NULL REFERENCES bonus_rule (id),
    job_grade_id  BIGINT NOT NULL REFERENCES job_grade (id),
    grade   VARCHAR(1) NOT NULL,
    base_amount   DECIMAL(10, 0) NOT NULL,
    job_coefficient   DECIMAL(5, 2) NOT NULL,
    performance_coefficient   DECIMAL(5, 2) NOT NULL,
    amount   DECIMAL(15, 0) NOT NULL,
    version   integer NOT NULL,
    CHECK (grade IN ('A', 'B', 'C', 'D')),
    CHECK (base_amount >= 0),
    CHECK (job_coefficient >= 0),
    CHECK (performance_coefficient >= 0),
    CHECK (amount >= 0),
    UNIQUE (employee_id, bonus_period_id)
);