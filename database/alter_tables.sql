-- =====================================================================
-- Academic ERP - Use Case 5.2 : Compute Student Specialisation
-- alter_tables.sql : unique keys, check constraints, foreign keys, indexes
-- Run after create_tables.sql
-- =====================================================================

USE academic_erp;

-- ---------- Unique constraints ----------
ALTER TABLE departments           ADD CONSTRAINT uk_departments_name        UNIQUE (name);
ALTER TABLE employees             ADD CONSTRAINT uk_employees_email         UNIQUE (email);
ALTER TABLE domains               ADD CONSTRAINT uk_domains_program_batch   UNIQUE (program, batch);
ALTER TABLE specialisation        ADD CONSTRAINT uk_specialisation_code     UNIQUE (code);
ALTER TABLE courses               ADD CONSTRAINT uk_courses_course_code     UNIQUE (course_code);
ALTER TABLE students              ADD CONSTRAINT uk_students_roll_number    UNIQUE (roll_number);
ALTER TABLE students              ADD CONSTRAINT uk_students_email          UNIQUE (email);
ALTER TABLE specialisation_course ADD CONSTRAINT uk_spec_course             UNIQUE (specialisation_id, course_id);
ALTER TABLE student_courses       ADD CONSTRAINT uk_student_course          UNIQUE (student_id, course_id);

-- ---------- Check constraints ----------
ALTER TABLE departments    ADD CONSTRAINT chk_departments_capacity  CHECK (capacity >= 0);
ALTER TABLE domains        ADD CONSTRAINT chk_domains_capacity      CHECK (capacity >= 0);
ALTER TABLE courses        ADD CONSTRAINT chk_courses_credits       CHECK (credits > 0);
ALTER TABLE courses        ADD CONSTRAINT chk_courses_capacity      CHECK (capacity >= 0);
ALTER TABLE specialisation ADD CONSTRAINT chk_spec_credits_required CHECK (credits_required >= 0);
ALTER TABLE students       ADD CONSTRAINT chk_students_cgpa         CHECK (cgpa IS NULL OR (cgpa >= 0 AND cgpa <= 4));

-- ---------- Foreign keys ----------
ALTER TABLE employees
    ADD CONSTRAINT fk_employees_department
        FOREIGN KEY (department) REFERENCES departments (department_id)
        ON UPDATE CASCADE ON DELETE RESTRICT;

ALTER TABLE courses
    ADD CONSTRAINT fk_courses_faculty
        FOREIGN KEY (faculty) REFERENCES employees (employee_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE specialisation_course
    ADD CONSTRAINT fk_spec_course_specialisation
        FOREIGN KEY (specialisation_id) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT fk_spec_course_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE;

ALTER TABLE students
    ADD CONSTRAINT fk_students_domain
        FOREIGN KEY (domain) REFERENCES domains (domain_id)
        ON UPDATE CASCADE ON DELETE RESTRICT,
    ADD CONSTRAINT fk_students_specialisation
        FOREIGN KEY (specialisation) REFERENCES specialisation (specialisation_id)
        ON UPDATE CASCADE ON DELETE SET NULL;

ALTER TABLE student_courses
    ADD CONSTRAINT fk_student_courses_student
        FOREIGN KEY (student_id) REFERENCES students (student_id)
        ON UPDATE CASCADE ON DELETE CASCADE,
    ADD CONSTRAINT fk_student_courses_course
        FOREIGN KEY (course_id) REFERENCES courses (course_id)
        ON UPDATE CASCADE ON DELETE CASCADE;

-- ---------- Indexes for the specialisation computation / filters ----------
-- (FK columns already get an index automatically in InnoDB; these cover
--  the join in the credit aggregation query in the reverse direction.)
CREATE INDEX idx_spec_course_course      ON specialisation_course (course_id, specialisation_id);
CREATE INDEX idx_student_courses_course  ON student_courses (course_id, student_id);
CREATE INDEX idx_students_name           ON students (first_name, last_name);
