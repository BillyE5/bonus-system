-- 補索引。PostgreSQL 只會自動幫 PRIMARY KEY、UNIQUE 建索引，外鍵（REFERENCES）不會自動建。

-- 員工依部門篩選（GET /api/employees?departmentId=）、刪部門前檢查有沒有員工
CREATE INDEX idx_employee_department_id ON employee (department_id);

-- Phase 4：依「期間」撈全部考績、全部獎金單
-- 這兩張表已有 UNIQUE (employee_id, bonus_period_id)，但它只能幫「用 employee_id 開頭」的查詢（最左前綴）
CREATE INDEX idx_performance_review_period_id ON performance_review (bonus_period_id);
CREATE INDEX idx_bonus_slip_period_id ON bonus_slip (bonus_period_id);

-- 刻意不建的：
--   employee.status    只有 ACTIVE / RESIGNED 兩種值，篩完還是一大半，資料庫寧可整張掃
--   employee.name      查詢用 LIKE '%王%'，開頭是 %，一般 B-tree 索引用不上
--   employee.employee_no、department.name 等  UNIQUE 已經自帶索引
