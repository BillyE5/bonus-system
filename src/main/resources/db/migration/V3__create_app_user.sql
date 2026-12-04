-- 登入帳號（Phase 5）
-- 帳號和員工分開存：HR 帳號可以不對應任何員工；員工帳號用 employee_id 找到「自己」
CREATE TABLE app_user (
    id             BIGINT GENERATED ALWAYS AS IDENTITY PRIMARY KEY,
    username       VARCHAR(50)  NOT NULL UNIQUE,
    password_hash  VARCHAR(100) NOT NULL,              -- BCrypt 雜湊，不存明碼
    role           VARCHAR(20)  NOT NULL CHECK (role IN ('HR', 'EMPLOYEE')),
    employee_id    BIGINT UNIQUE REFERENCES employee (id),
    CHECK (role = 'HR' OR employee_id IS NOT NULL)     -- 員工帳號一定要綁員工
);
