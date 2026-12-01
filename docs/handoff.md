# 交接筆記（換電腦、開新的 Claude 對話時先讀）

最後更新：2026-12-02

## 開工指令
> 讀 `CLAUDE.md`、`PLAN.md`、`docs/handoff.md`，接著做 Phase 3

## 目前進度
| 項目 | 狀態 |
|---|---|
| Phase 0、1 | ✅ tag `v0.1-skeleton` |
| Phase 2 資料庫與 Entity | ✅ tag `v0.2-schema` |
| Phase 3 組織模組 CRUD | 進行中，約 1/2，branch `phase/03-org-crud` |
| `main` | 停在 Phase 2，Phase 3 完成後才合併 |

## Phase 3 明細
已完成（`organization/`、`common/`）
- 部門：查詢全部、查單筆、新增、修改、刪除（`DepartmentController` / `Service` / `Repository`）
- 錯誤回應（ProblemDetail）：400 附 `errors` 欄位、404 `NotFoundException`、409 `DuplicateNameException` / `ResourceInUseException`
- 驗證訊息自訂中文（`@NotBlank`、`@Size` 的 `message`）
- `EmployeeRepository`（目前只有 `existsByDepartmentId`）
- 職級：查詢全部、查單筆、新增（`/api/job-grades`）
- `DataIntegrityViolationException` 安全網 → 409（race condition 時不會變 500）

尚未完成（依序）
1. 員工 API + Response DTO（**下一步**；部門、職級也一起改成回傳 DTO，不再直接回傳 Entity）
2. 分頁查詢、**使用者自己修一次 N+1**、索引（索引是 Phase 2 留下還沒講的主題）
3. 補測：刪除有員工的部門要回 409（要等員工 API）
4. 測試只寫重點（目前只有 `contextLoads`）；含驗證 race condition 安全網的題目
5. 勾 `PLAN.md`、tag `v0.3-org-crud`、合併 `main`、2–3 題小測驗

## 合作方式
- 繁體中文，先講結論；多用圖表
- 樣板整批產生，每輪結尾附「🔴 必看 / ⚪ 掃過」清單；git 指令由使用者自己執行
- 程式放哪裡、做到哪、還沒做什麼要先講清楚
- 目標是搞懂從零到部署；Docker 是配角
- 問題要給一個明確建議，不要兩種說法並列而沒有結論
- 使用者做過 Odoo、JNPF（MyBatis-Plus），熟悉的概念可對照說明、不用從頭講

## 節奏：加速版（2026-12-01 使用者同意）
規則已寫進 `CLAUDE.md`「教學模式」，範圍縮減標在 `PLAN.md`（✂️）。

## 換電腦
- 開工先 `git pull`，收工 `git push`
- `.env` 不在 git，每台電腦各建一次（`cp .env.example .env`）
- 資料庫資料不會同步，表由 Flyway 建立
- `V1__init_schema.sql` 已套用，不可修改；改結構新增 `V2__xxx.sql`
- 環境建立步驟見 `docs/deployment.md`（尚未在 macOS 驗證過）
- Dev Container 裡的資料庫插件 Host 填 `db`
