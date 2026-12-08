-- =====================================================================
-- Academic ERP - Use Case 5.2 : Compute Student Specialisation
-- create_tables.sql : creates the database and all tables (no FKs here,
-- relationships are added in alter_tables.sql)
-- Run order: create_tables.sql -> alter_tables.sql -> insert_data.sql
-- =====================================================================

CREATE DATABASE IF NOT EXISTS academic_erp
    CHARACTER SET utf8mb4
    COLLATE utf8mb4_unicode_ci;

USE academic_erp;

-- Drop in reverse dependency order so the script can be re-run
SET FOREIGN_KEY_CHECKS = 0;
DROP TABLE IF EXISTS student_courses;
DROP TABLE IF EXISTS specialisation_course;
DROP TABLE IF EXISTS students;
DROP TABLE IF EXISTS courses;
DROP TABLE IF EXISTS specialisation;
DROP TABLE IF EXISTS domains;
DROP TABLE IF EXISTS employees;
DROP TABLE IF EXISTS departments;
SET FOREIGN_KEY_CHECKS = 1;

CREATE TABLE departments (
    department_id   BIGINT       NOT NULL AUTO_INCREMENT,
    name            VARCHAR(100) NOT NULL,
    capacity        INT          NOT NULL,
    PRIMARY KEY (department_id)
) ENGINE = InnoDB;

CREATE TABLE employees (
    employee_id      BIGINT       NOT NULL AUTO_INCREMENT,
    first_name       VARCHAR(50)  NOT NULL,
    last_name        VARCHAR(50),
    email            VARCHAR(120) NOT NULL,
    title            VARCHAR(100),
    photograph_path  VARCHAR(255),
    department       BIGINT       NOT NULL,
    PRIMARY KEY (employee_id)
) ENGINE = InnoDB;

CREATE TABLE domains (
    domain_id      BIGINT       NOT NULL AUTO_INCREMENT,
    program        VARCHAR(100) NOT NULL,
    batch          INT          NOT NULL,
    capacity       INT          NOT NULL,
    qualification  VARCHAR(255),
    PRIMARY KEY (domain_id)
) ENGINE = InnoDB;

CREATE TABLE specialisation (
    specialisation_id  BIGINT       NOT NULL AUTO_INCREMENT,
    code               VARCHAR(20)  NOT NULL,
    name               VARCHAR(100) NOT NULL,
    description        VARCHAR(500),
    year               INT,
    credits_required   INT          NOT NULL DEFAULT 20,
    PRIMARY KEY (specialisation_id)
) ENGINE = InnoDB;

CREATE TABLE courses (
    course_id    BIGINT       NOT NULL AUTO_INCREMENT,
    course_code  VARCHAR(20)  NOT NULL,
    name         VARCHAR(150) NOT NULL,
    description  VARCHAR(500),
    year         INT,
    term         VARCHAR(20),
    faculty      BIGINT,
    credits      INT          NOT NULL,
    capacity     INT          NOT NULL,
    PRIMARY KEY (course_id)
) ENGINE = InnoDB;

-- Many-to-many: which courses count towards which specialisation
CREATE TABLE specialisation_course (
    id                 BIGINT NOT NULL AUTO_INCREMENT,
    specialisation_id  BIGINT NOT NULL,
    course_id          BIGINT NOT NULL,
    PRIMARY KEY (id)
) ENGINE = InnoDB;

CREATE TABLE students (
    student_id       BIGINT        NOT NULL AUTO_INCREMENT,
    roll_number      VARCHAR(20)   NOT NULL,
    first_name       VARCHAR(50)   NOT NULL,
    last_name        VARCHAR(50),
    email            VARCHAR(120)  NOT NULL,
    photograph_path  VARCHAR(255),
    cgpa             DECIMAL(4, 2),
    total_credits    INT           NOT NULL DEFAULT 0,
    graduation_year  INT,
    domain           BIGINT        NOT NULL,
    specialisation   BIGINT,
    PRIMARY KEY (student_id)
) ENGINE = InnoDB;

-- Many-to-many: courses selected by each student
CREATE TABLE student_courses (
    id          BIGINT NOT NULL AUTO_INCREMENT,
    student_id  BIGINT NOT NULL,
    course_id   BIGINT NOT NULL,
    comments    VARCHAR(255),
    PRIMARY KEY (id)
) ENGINE = InnoDB;
