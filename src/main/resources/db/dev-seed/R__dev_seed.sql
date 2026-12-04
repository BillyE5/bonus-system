-- 開發用測試資料（只有 dev profile 會執行，見 application-dev.yaml）
-- R__ = Repeatable migration：檔案內容一改，Flyway 就會重新執行一次
-- 所以每段都用 ON CONFLICT DO NOTHING，重複執行也不會重複新增

INSERT INTO department (name) VALUES
    ('研發部'), ('業務部'), ('人資部'), ('財務部')
ON CONFLICT (name) DO NOTHING;

INSERT INTO job_grade (name) VALUES
    ('專員'), ('資深專員'), ('主任'), ('經理')
ON CONFLICT (name) DO NOTHING;

-- 用名稱查 id，不寫死 id（每台電腦的 id 可能不同）
INSERT INTO employee (employee_no, name, department_id, job_grade_id, hire_date, status)
SELECT v.employee_no, v.name, d.id, g.id, v.hire_date::date, v.status
FROM (VALUES
    ('D001', '陳志明', '研發部', '經理',     '2018-03-01', 'ACTIVE'),
    ('D002', '林雅婷', '研發部', '主任',     '2019-07-15', 'ACTIVE'),
    ('D003', '黃俊傑', '研發部', '資深專員', '2020-11-02', 'ACTIVE'),
    ('D004', '張家豪', '研發部', '專員',     '2023-02-20', 'ACTIVE'),
    ('D005', '李怡君', '業務部', '經理',     '2017-05-08', 'ACTIVE'),
    ('D006', '王建宏', '業務部', '資深專員', '2021-01-11', 'ACTIVE'),
    ('D007', '吳佩珊', '業務部', '專員',     '2024-04-01', 'ACTIVE'),
    ('D008', '劉冠宇', '業務部', '專員',     '2022-09-19', 'RESIGNED'),
    ('D009', '蔡淑芬', '人資部', '主任',     '2016-08-22', 'ACTIVE'),
    ('D010', '楊宗翰', '人資部', '專員',     '2025-03-03', 'ACTIVE'),
    ('D011', '許美玲', '財務部', '經理',     '2015-12-01', 'ACTIVE'),
    ('D012', '鄭文彬', '財務部', '資深專員', '2020-06-15', 'ACTIVE')
) AS v(employee_no, name, dept_name, grade_name, hire_date, status)
JOIN department d ON d.name = v.dept_name
JOIN job_grade  g ON g.name = v.grade_name
ON CONFLICT (employee_no) DO NOTHING;

-- ===== Phase 4：獎金期間、規則、考績 =====

INSERT INTO bonus_period (name, start_date, end_date) VALUES
    ('2025 年度',   '2025-01-01', '2025-12-31'),
    ('2026 上半年', '2026-01-01', '2026-06-30')   -- 故意沒有考績：4-4 測「沒考績的員工」怎麼處理
ON CONFLICT (name) DO NOTHING;

-- 兩個版本的規則：2026 版基數和係數都調高，用來展示「規則版本化」
INSERT INTO bonus_rule (version_name, start_date, end_date, base_amount) VALUES
    ('2025 版', '2025-01-01', '2025-12-31', 30000),
    ('2026 版', '2026-01-01', '2026-12-31', 32000)
ON CONFLICT (version_name) DO NOTHING;

INSERT INTO rule_job_grade (bonus_rule_id, job_grade_id, coefficient)
SELECT r.id, g.id, v.coefficient
FROM (VALUES
    ('2025 版', '專員',     1.00),
    ('2025 版', '資深專員', 1.20),
    ('2025 版', '主任',     1.50),
    ('2025 版', '經理',     2.00),
    ('2026 版', '專員',     1.00),
    ('2026 版', '資深專員', 1.25),
    ('2026 版', '主任',     1.60),
    ('2026 版', '經理',     2.10)
) AS v(version_name, grade_name, coefficient)
JOIN bonus_rule r ON r.version_name = v.version_name
JOIN job_grade  g ON g.name = v.grade_name
ON CONFLICT (bonus_rule_id, job_grade_id) DO NOTHING;

INSERT INTO rule_performance (bonus_rule_id, grade, coefficient)
SELECT r.id, v.grade, v.coefficient
FROM (VALUES
    ('A', 1.50), ('B', 1.20), ('C', 1.00), ('D', 0.00)
) AS v(grade, coefficient)
CROSS JOIN bonus_rule r                           -- 兩個版本的績效係數一樣
WHERE r.version_name IN ('2025 版', '2026 版')
ON CONFLICT (bonus_rule_id, grade) DO NOTHING;

-- 2025 年度考績：在職的 11 人都有；D008 已離職，沒有考績
INSERT INTO performance_review (employee_id, bonus_period_id, grade)
SELECT e.id, p.id, v.grade
FROM (VALUES
    ('D001', 'A'), ('D002', 'B'), ('D003', 'A'), ('D004', 'C'),
    ('D005', 'B'), ('D006', 'A'), ('D007', 'D'),
    ('D009', 'B'), ('D010', 'C'),
    ('D011', 'A'), ('D012', 'B')
) AS v(employee_no, grade)
JOIN employee     e ON e.employee_no = v.employee_no
JOIN bonus_period p ON p.name = '2025 年度'
ON CONFLICT (employee_id, bonus_period_id) DO NOTHING;

-- 測試帳號（Phase 5）：hr / hr123456（HR）、emp / emp123456（員工 D003 黃俊傑）
-- 密碼是 BCrypt 雜湊；只在 dev profile 載入
INSERT INTO app_user (username, password_hash, role, employee_id)
SELECT 'hr', '$2a$10$Hil/cDo4rUwCDLtdKmEIWe0H8pFR.qJJa5Gt/NBQsib1cxvxbfD5O', 'HR', NULL
ON CONFLICT (username) DO NOTHING;

INSERT INTO app_user (username, password_hash, role, employee_id)
SELECT 'emp', '$2a$10$ymU/Z0NycyuIWrA32DL5PeOgebIvSXy9DPNar.u65Wb8L5AcYmyyS', 'EMPLOYEE', e.id
FROM employee e WHERE e.employee_no = 'D003'
ON CONFLICT (username) DO NOTHING;
