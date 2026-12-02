# ADR 0003：package 結構與命名

- **日期**：2026-12-02
- **狀態**：已採用

## 背景
`organization/` 裡 Entity、DTO、Controller、Service、Repository 全部放在同一層，檔案一多就看不出每個類別屬於哪一層。
之後還有獎金模組（Phase 4），要決定整個專案的 package 怎麼切，以及類別要不要加後綴。

## 考慮過的選項
| 選項 | 優點 | 缺點 |
|---|---|---|
| A 依功能分，模組內不再分層（原本） | 檔案少時簡單 | 檔案多時分不出層 |
| B 整個專案依分層（`controller/`、`service/`…） | 一眼看出是哪一層 | 不同模組混在一起，模組越多越亂，也難拆成微服務 |
| C 先依模組分，模組內再依分層 | 同時看得出模組與分層；模組可以整包搬走 | 跨 package 呼叫的方法要改成 `public` |

命名：
| 選項 | 優點 | 缺點 |
|---|---|---|
| Entity 加 `Entity` 後綴 | 檔名就看得出是 Entity | 預設表名變成 `employee_entity`，每個都要加 `@Table`；JPQL 也要寫 `EmployeeEntity` |
| Entity 不加後綴，放在 `entity/` | 表名、欄位自動用駝峰轉換 | 要看 package 才知道是 Entity |

## 決定
- 採用 **C**：`organization/{controller, service, repository, entity, dto}`，之後的模組照同樣結構
- Entity **不加後綴**，靠 `entity/` package 區分
- DTO 用 `XxxRequest` / `XxxResponse`，不再加 `Dto`（`Request`/`Response` 已經說明是 DTO 與用途）
- DTO **不放 `common/`**：DTO 依賴自己模組的 Entity，放進 common 會讓 common 反過來依賴業務模組。`common/` 只放跟業務無關的東西（例外、全域錯誤處理）

## 影響
- `DepartmentService.getById()`、`JobGradeService.getById()`、各 Response 的 `from()` 改成 `public`
- 其他模組要用員工資料時，import `organization.dto` 或呼叫 `organization.service`，不直接碰別的模組的 Repository
