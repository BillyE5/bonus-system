# ER 圖

獎金公式：`amount = base_amount × job_coefficient × performance_coefficient`

```mermaid
erDiagram
    department   ||--o{ employee           : "有"
    job_grade    ||--o{ employee           : "有"
    employee     ||--o{ performance_review : "被評"
    bonus_period ||--o{ performance_review : "包含"
    bonus_rule   ||--o{ rule_job_grade     : "定義"
    job_grade    ||--o{ rule_job_grade     : "對應"
    bonus_rule   ||--o{ rule_performance   : "定義"
    employee     ||--o{ bonus_slip         : "領取"
    bonus_period ||--o{ bonus_slip         : "包含"
    bonus_rule   ||--o{ bonus_slip         : "依據"
    job_grade    ||--o{ bonus_slip         : "當時職級"

    department {
        id id PK
        string name
    }
    job_grade {
        id id PK
        string name
    }
    employee {
        id id PK
        string employee_no UK
        string name
        id department_id FK
        id job_grade_id FK
        date hire_date
        string status
    }
    bonus_period {
        id id PK
        string name
        date start_date
        date end_date
    }
    performance_review {
        id id PK
        id employee_id FK
        id bonus_period_id FK
        string grade
    }
    bonus_rule {
        id id PK
        string version_name
        date start_date
        date end_date
        decimal base_amount
    }
    rule_job_grade {
        id id PK
        id bonus_rule_id FK
        id job_grade_id FK
        decimal coefficient
    }
    rule_performance {
        id id PK
        id bonus_rule_id FK
        string grade
        decimal coefficient
    }
    bonus_slip {
        id id PK
        id employee_id FK
        id bonus_period_id FK
        id bonus_rule_id FK
        id job_grade_id FK
        string grade
        decimal base_amount
        decimal job_coefficient
        decimal performance_coefficient
        decimal amount
        int version
    }
```

## 不可重複的組合
| 表 | 欄位 | 意思 |
|---|---|---|
| `employee` | `(employee_no)` | 員工編號唯一 |
| `performance_review` | `(employee_id, bonus_period_id)` | 一人一期一筆績效 |
| `rule_job_grade` | `(bonus_rule_id, job_grade_id)` | 一版規則中每個職級一個係數 |
| `rule_performance` | `(bonus_rule_id, grade)` | 一版規則中每個等級一個係數 |
| `bonus_slip` | `(employee_id, bonus_period_id)` | 一人一期一張獎金單 |

## 設計決定
- **基數是固定金額**（在 `bonus_rule`），員工表不存薪水
- **金額四捨五入到整數**：在 Java 用 `BigDecimal`（`RoundingMode.HALF_UP`）處理，只在算出最後金額時進位一次，不依賴資料庫自動進位（Phase 4 實作）
- **績效放獨立的表**：同一個人每期的等級不同
- **規則有版本**：改規則是新增一版，不修改舊版
- **獎金單存快照**：當時的職級、績效等級、基數、兩個係數。員工升職後，舊獎金單仍查得到當時的值
- **離職員工不刪除**，用 `status` 標記，歷史獎金單才有對象
- `bonus_slip.version` 供樂觀鎖使用（Phase 4）
- 審核紀錄表屬於暫緩的 Phase 6，之後用新的 migration 加入
