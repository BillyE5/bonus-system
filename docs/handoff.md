# 交接筆記（換電腦、開新的 Claude 對話時先讀）

最後更新：2026-12-01

## 開工指令
> 讀 `CLAUDE.md`、`PLAN.md`、`docs/handoff.md`，接著做 Phase 3

## 目前進度
| 項目 | 狀態 |
|---|---|
| Phase 0、1 | ✅ tag `v0.1-skeleton` |
| Phase 2 資料庫與 Entity | ✅ tag `v0.2-schema` |
| Phase 3 組織模組 CRUD | 進行中，約 1/3，branch `phase/03-org-crud` |
| `main` | 停在 Phase 2，Phase 3 完成後才合併 |

## Phase 3 明細
已完成（`organization/`、`common/`）
- `DepartmentRepository`、`DepartmentService`、`DepartmentController`：查詢、新增
- 重複名稱回 409：`DuplicateNameException`、`GlobalExceptionHandler`
- 輸入驗證 `@Valid`、`@NotBlank`、`@Size`，回 400
- `spring.mvc.problemdetails.enabled: true`

尚未完成（依序）
1. 400 回應加上是哪個欄位錯（**下一步**）
2. 部門修改、刪除（含 404）
3. 職級 API
4. 員工 API + DTO
5. 分頁查詢、N+1、索引（索引是 Phase 2 留下還沒講的主題）
6. 測試（目前只有 `contextLoads`）
7. 勾 `PLAN.md`、tag `v0.3-org-crud`、合併 `main`、2–3 題小測驗

## 合作方式
- 繁體中文，先講結論；多用圖表
- 一次一步；git 指令由使用者自己執行
- 程式放哪裡、做到哪、還沒做什麼要先講清楚
- 目標是搞懂從零到部署；Docker 是配角
- 問題要給一個明確建議，不要兩種說法並列而沒有結論
- 使用者做過 Odoo、JNPF（MyBatis-Plus），熟悉的概念可對照說明、不用從頭講

## 待確認：加速版（已提出，使用者尚未回覆同意）
覺得目前節奏偏慢、偏細。同意後才寫進 `CLAUDE.md`、`PLAN.md`。

分工
- Claude 整批產生重複的 CRUD、DTO、設定，附重點與面試可能的問題
- 使用者自己做：獎金計算邏輯、交易與樂觀鎖、一次 N+1 修正
- 紀錄精簡：devlog 寫短版，troubleshooting 只收值得講的

範圍縮減
| Phase | 調整 |
|---|---|
| 3 | 職級只做查詢、新增；測試只寫重點 |
| 4 | 不減 |
| 4.5 | 3 個頁面照舊，樣式從簡 |
| 5 | JWT 登入 + 2 種角色（HR、員工） |
| 8、11 | 照舊 |
| 9 | 照舊（測試 + badge） |

## 換電腦
- 開工先 `git pull`，收工 `git push`
- `.env` 不在 git，每台電腦各建一次（`cp .env.example .env`）
- 資料庫資料不會同步，表由 Flyway 建立
- `V1__init_schema.sql` 已套用，不可修改；改結構新增 `V2__xxx.sql`
- 環境建立步驟見 `docs/deployment.md`（尚未在 macOS 驗證過）
- Dev Container 裡的資料庫插件 Host 填 `db`
