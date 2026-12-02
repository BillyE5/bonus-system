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
