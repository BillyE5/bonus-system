# 交接筆記（換電腦、開新的 Claude 對話時先讀）

最後更新：2026-12-04

## 開工指令
> 讀 `CLAUDE.md`、`PLAN.md`、`docs/handoff.md`，接著做 Phase 9

## 目前進度
| 項目 | 狀態 |
|---|---|
| Phase 0、1 | ✅ tag `v0.1-skeleton` |
| Phase 2 資料庫與 Entity | ✅ tag `v0.2-schema` |
| Phase 3 組織模組 CRUD | ✅ tag `v0.3-org-crud` |
| Phase 4 獎金規則與計算 | ✅ tag `v0.4-bonus-calc`（ADR 0004），41 個測試 |
| README 初版 | ✅ 已寫，repo 已放履歷 |
| Phase 5 JWT 權限 | ✅ tag `v0.5-security`（ADR 0005），46 個測試 |
| Phase 8 Docker 化 | ✅ tag `v0.8-docker`，`docker compose up -d --build` 一行啟動 |
| 下一步 | Phase 9 CI（GitHub Actions） |

主線剩下：9 CI → 10 VPS 部署 → 11 收尾。Vue、審核流程、報表都在「暫緩」。

## Phase 4 做了什麼（面試重點）
- 規則只能新增版本、不能修改；期間不可重疊；獎金單存係數快照（ADR 0004）
- 批次計算一個 `@Transactional`，迴圈前先把資料載入 Map，避免 N+1
- 重算會更新既有獎金單；人工調整用 `@Version` 樂觀鎖，版本不對回 409
- 金額 `BigDecimal`，最後才 `HALF_UP` 四捨五入

## Phase 5 做了什麼（面試重點）
- JWT 用 Spring 官方 OAuth2 Resource Server 驗證，自己只寫簽發（`auth/service/JwtService`）
- 角色：HR 全部、EMPLOYEE 只能 `GET /api/bonus-slips/me`（employeeId 從 token 取）
- 測試：`mockMvc` 預設 HR 身分；`anonymousMvc` 走真正登入流程
- dev 測試帳號見 README

## Phase 8 做了什麼
- 多階段 `Dockerfile`（JDK 編譯 → JRE 執行、非 root、curl 給 healthcheck）
- compose 加 `app`：等 db healthy 才啟動；預設 profile `prod,demo`（展示資料）
- Dev Container 用 `runServices` 只開 dev、db；`.env` 新增 `JWT_SECRET`、選填 `APP_PORT`

## 合作方式（衝刺版，2026-12-03 起）
- 程式全部由 Claude 寫，每輪結尾附「🔴 必看 / ⚪ 掃過」清單；使用者讀重點、驗收、commit
- git 指令由使用者自己執行
- 繁體中文，先講結論；多用圖表；問題給明確建議
- 不加範圍，想加的寫進 PLAN.md「暫緩」
- 使用者做過 Odoo、JNPF（MyBatis-Plus），熟悉的概念可對照說明

## 換電腦
- 開工先 `git pull`，收工 `git push`
- `.env` 不在 git，每台電腦各建一次（`cp .env.example .env`）
- 資料庫資料不會同步，表由 Flyway 建立
- 已套用的 `V*.sql` 不可修改；改結構新增下一版
- Mac 主機沒有 Java，`./mvnw` 要在 Dev Container 裡跑
- Dev Container 裡的資料庫插件 Host 填 `db`
