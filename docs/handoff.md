# 交接筆記（換電腦、開新的 Claude 對話時先讀）

最後更新：2026-12-02

## 開工指令
> 讀 `CLAUDE.md`、`PLAN.md`、`docs/handoff.md`，接著做 Phase 3

## 目前進度
| 項目 | 狀態 |
|---|---|
| Phase 0、1 | ✅ tag `v0.1-skeleton` |
| Phase 2 資料庫與 Entity | ✅ tag `v0.2-schema` |
| Phase 3 組織模組 CRUD | 進行中，約 3/4，branch `phase/03-org-crud` |
| `main` | 停在 Phase 2，Phase 3 完成後才合併 |

## Phase 3 明細
已完成（結構見 ADR 0003：`organization/{controller,service,repository,entity,dto}`）
- 部門 CRUD、職級查詢與新增、員工查詢 / 新增 / 修改 / 離職（`POST /{id}/resign`）
- 全部改回傳 Response DTO，DTO 轉換在 Service 交易內完成（`open-in-view: false`）
- 員工列表 N+1 已修（使用者自己寫 `join fetch`，10 條 → 1 條）
- 錯誤回應：400（含 `errors`、JSON 格式錯誤）、404、409（重複、被引用、狀態不允許、DB 約束安全網）
- dev 測試資料：`db/dev-seed/R__dev_seed.sql`，只有 dev profile 載入
- 刪除 `/api/health`，改用 `/actuator/health`
- `GET /api/employees` 改成分頁＋條件查詢（departmentId、status、keyword；排序白名單；每頁上限 100）

尚未完成（依序）
1. 驗收員工分頁＋條件查詢（程式已寫，**下一步**）
2. 索引（Phase 2 留下還沒講的主題）：員工的 department_id、job_grade_id 等
3. 測試只寫重點（目前只有 `contextLoads`）；整合測試要排除 dev 測試資料；含 race condition 安全網的題目
4. 勾 `PLAN.md`、tag `v0.3-org-crud`、合併 `main`、2–3 題小測驗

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
