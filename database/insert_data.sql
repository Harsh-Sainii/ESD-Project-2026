-- =====================================================================
-- Academic ERP - Use Case 5.2 : Compute Student Specialisation
-- insert_data.sql : sample data
-- Run after alter_tables.sql
--
-- !!! BEFORE RUNNING: replace the two login emails below with the two
-- !!! Google accounts you will use in the demo:
-- !!!   ADMIN login   -> admin.erp.demo@gmail.com   (employee in Admin dept)
-- !!!   STUDENT login -> student.erp.demo@gmail.com (a student = Normal User)
-- =====================================================================

USE academic_erp;

-- ---------- Departments ----------
INSERT INTO departments (department_id, name, capacity) VALUES
    (1, 'Admin',      10),
    (2, 'Accounts',   10),
    (3, 'Outreach',    5),
    (4, 'Estate',      5),
    (5, 'Academics',  50);

-- ---------- Employees ----------
INSERT INTO employees (employee_id, first_name, last_name, email, title, photograph_path, department) VALUES
    (1, 'Ravi',    'Kumar',     'admin.erp.demo@gmail.com',    'Admin Officer',       NULL, 1),
    (2, 'Priya',   'Menon',     'priya.menon@example.com',     'Admin Assistant',     NULL, 1),
    (3, 'Suresh',  'Pillai',    'suresh.pillai@example.com',   'Accounts Officer',    NULL, 2),
    (4, 'Anil',    'Deshpande', 'anil.deshpande@example.com',  'Professor',           NULL, 5),
    (5, 'Lakshmi', 'Narayan',   'lakshmi.narayan@example.com', 'Associate Professor', NULL, 5),
    (6, 'Farhan',  'Qureshi',   'farhan.qureshi@example.com',  'Assistant Professor', NULL, 5),
    (7, 'Kavita',  'Bose',      'kavita.bose@example.com',     'Professor',           NULL, 5),
    (8, 'Manoj',   'Tiwari',    'manoj.tiwari@example.com',    'Associate Professor', NULL, 5);

-- ---------- Domains ----------
INSERT INTO domains (domain_id, program, batch, capacity, qualification) VALUES
    (1, 'M.Tech CSE',  2026, 120, 'B.Tech/B.E. in CSE/IT with valid GATE score'),
    (2, 'M.Tech ECE',  2026,  60, 'B.Tech/B.E. in ECE/EEE with valid GATE score'),
    (3, 'iM.Tech CSE', 2026, 150, 'Class XII with Mathematics (JEE Main)');

-- ---------- Specialisations ----------
-- A student holds a specialisation when the credits of their selected
-- courses that belong to it are GREATER THAN credits_required (20).
INSERT INTO specialisation (specialisation_id, code, name, description, year, credits_required) VALUES
    (1, 'TS',   'Theory & Systems',            'Algorithms, systems software and theory',      2026, 20),
    (2, 'DS',   'Data Science',                'Machine learning, data mining and statistics', 2026, 20),
    (3, 'NC',   'Networking & Communication',  'Computer networks and wireless systems',       2026, 20),
    (4, 'VLSI', 'VLSI Systems',                'Chip design, embedded and low-power systems',  2026, 20);

-- ---------- Courses ----------
INSERT INTO courses (course_id, course_code, name, description, year, term, faculty, credits, capacity) VALUES
    ( 1, 'CS501', 'Algorithms',              'Design and analysis of algorithms',  2026, 'Term-I',  4, 4, 120),
    ( 2, 'CS502', 'Operating Systems',       'OS internals',                       2026, 'Term-I',  5, 4, 120),
    ( 3, 'CS503', 'Compilers',               'Compiler construction',              2026, 'Term-I',  4, 4,  80),
    ( 4, 'CS504', 'Distributed Systems',     'Consistency, consensus, replication',2026, 'Term-I',  5, 4,  80),
    ( 5, 'CS505', 'Theory of Computation',   'Automata and computability',         2026, 'Term-I',  4, 4,  80),
    ( 6, 'CS506', 'Database Systems',        'Relational DBMS internals',          2026, 'Term-I',  6, 4, 120),
    ( 7, 'DS601', 'Machine Learning',        'Supervised and unsupervised ML',     2026, 'Term-I',  6, 4, 120),
    ( 8, 'DS602', 'Deep Learning',           'Neural networks',                    2026, 'Term-I',  6, 4,  80),
    ( 9, 'DS603', 'Data Mining',             'Pattern mining',                     2026, 'Term-I',  7, 4,  80),
    (10, 'DS604', 'Statistical Methods',     'Statistics for data science',        2026, 'Term-I',  7, 4,  80),
    (11, 'DS605', 'Big Data Systems',        'Hadoop, Spark, streaming',           2026, 'Term-I',  5, 4,  80),
    (12, 'NC701', 'Computer Networks',       'TCP/IP stack',                       2026, 'Term-I',  8, 4, 100),
    (13, 'NC702', 'Wireless Communication',  'Wireless channels and protocols',    2026, 'Term-I',  8, 4,  60),
    (14, 'NC703', 'Network Security',        'Cryptography and secure protocols',  2026, 'Term-I',  8, 4,  60),
    (15, 'VL801', 'Digital VLSI Design',     'CMOS digital design',                2026, 'Term-I',  7, 6,  60),
    (16, 'VL802', 'Analog Circuits',         'Analog IC design',                   2026, 'Term-I',  7, 4,  60),
    (17, 'VL803', 'Embedded Systems',        'Microcontrollers and RTOS',          2026, 'Term-I',  8, 4,  60),
    (18, 'GE901', 'Technical Writing',       'Scientific writing',                 2026, 'Term-I',  4, 2, 150),
    (19, 'NC704', 'Optical Networks',        'Optical communication networks',     2026, 'Term-I',  8, 4,  60),
    (20, 'VL804', 'VLSI Testing',            'DFT and testing',                    2026, 'Term-I',  7, 4,  60),
    (21, 'VL805', 'Low Power Design',        'Low power VLSI techniques',          2026, 'Term-I',  7, 4,  60);

-- ---------- Course <-> Specialisation (a course may count for several) ----------
INSERT INTO specialisation_course (specialisation_id, course_id) VALUES
    -- Theory & Systems
    (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6), (1, 11), (1, 14),
    -- Data Science
    (2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11),
    -- Networking & Communication
    (3, 4), (3, 12), (3, 13), (3, 14), (3, 17), (3, 19),
    -- VLSI Systems
    (4, 15), (4, 16), (4, 17), (4, 20), (4, 21);
-- GE901 (course 18) belongs to no specialisation on purpose.

-- ---------- Students ----------
INSERT INTO students (student_id, roll_number, first_name, last_name, email, photograph_path, cgpa, total_credits, graduation_year, domain, specialisation) VALUES
    ( 1, 'MT2026001',  'Aarav',  'Sharma',   'aarav.sharma@example.com',   NULL, 3.62, 0, 2028, 1, NULL),
    ( 2, 'MT2026002',  'Diya',   'Patel',    'diya.patel@example.com',     NULL, 3.81, 0, 2028, 1, NULL),
    ( 3, 'MT2026003',  'Rohan',  'Verma',    'rohan.verma@example.com',    NULL, 3.10, 0, 2028, 1, NULL),
    ( 4, 'MT2026004',  'Ananya', 'Iyer',     'ananya.iyer@example.com',    NULL, 3.45, 0, 2028, 1, NULL),
    ( 5, 'MT2026005',  'Kabir',  'Singh',    'kabir.singh@example.com',    NULL, 2.95, 0, 2028, 1, NULL),
    ( 6, 'MT2026006',  'Meera',  'Nair',     'meera.nair@example.com',     NULL, 3.70, 0, 2028, 2, NULL),
    ( 7, 'MT2026007',  'Arjun',  'Reddy',    'arjun.reddy@example.com',    NULL, 3.25, 0, 2028, 2, NULL),
    ( 8, 'MT2026008',  'Sneha',  'Gupta',    'sneha.gupta@example.com',    NULL, 3.55, 0, 2028, 2, NULL),
    ( 9, 'IMT2026009', 'Vikram', 'Joshi',    'vikram.joshi@example.com',   NULL, NULL, 0, 2031, 3, NULL),
    (10, 'IMT2026010', 'Ishita', 'Rao',      'ishita.rao@example.com',     NULL, 3.05, 0, 2031, 3, NULL),
    (11, 'MT2026011',  'Demo',   'Student',  'student.erp.demo@gmail.com', NULL, 3.40, 0, 2028, 1, NULL),
    (12, 'MT2026012',  'Neha',   'Kulkarni', 'neha.kulkarni@example.com',  NULL, 3.15, 0, 2028, 1, NULL);

-- ---------- Courses selected by students ----------
INSERT INTO student_courses (student_id, course_id) VALUES
    -- Aarav : TS = 24  -> Theory & Systems
    (1, 1), (1, 2), (1, 3), (1, 4), (1, 5), (1, 6),
    -- Diya  : DS = 24  -> Data Science
    (2, 6), (2, 7), (2, 8), (2, 9), (2, 10), (2, 11),
    -- Rohan : TS = 24  -> Theory & Systems (DS 8, NC 8)
    (3, 1), (3, 2), (3, 4), (3, 6), (3, 11), (3, 14),
    -- Ananya: TS = 16, DS = 4 -> none
    (4, 1), (4, 2), (4, 3), (4, 5), (4, 7), (4, 18),
    -- Kabir : TS = exactly 20 -> none (must be GREATER than 20)
    (5, 1), (5, 2), (5, 3), (5, 5), (5, 6),
    -- Meera : NC = 24 -> Networking & Communication (TS 8, VLSI 4)
    (6, 4), (6, 12), (6, 13), (6, 14), (6, 17), (6, 19),
    -- Arjun : VLSI = 6+4+4+4+4 = 22 -> VLSI Systems
    (7, 15), (7, 16), (7, 17), (7, 20), (7, 21), (7, 12),
    -- Sneha : NC 8, VLSI 10 -> none
    (8, 12), (8, 13), (8, 15), (8, 16),
    -- Vikram: no courses selected yet -> none
    -- Ishita: DS = 16 -> none
    (10, 7), (10, 8), (10, 9), (10, 10), (10, 18),
    -- Demo Student (Normal User login): DS = 24 -> Data Science
    (11, 6), (11, 7), (11, 8), (11, 9), (11, 10), (11, 11),
    -- Neha  : NC = exactly 20, TS 12 -> none
    (12, 1), (12, 4), (12, 12), (12, 13), (12, 14), (12, 19);

-- Keep students.total_credits consistent with the selected courses
UPDATE students s
SET s.total_credits = (
    SELECT COALESCE(SUM(c.credits), 0)
    FROM student_courses sc
    JOIN courses c ON c.course_id = sc.course_id
    WHERE sc.student_id = s.student_id
);
