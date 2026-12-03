# 交接筆記（換電腦、開新的 Claude 對話時先讀）

最後更新：2026-12-02

## 開工指令
> 讀 `CLAUDE.md`、`PLAN.md`、`docs/handoff.md`，接著做 Phase 4

## 目前進度
| 項目 | 狀態 |
|---|---|
| Phase 0、1 | ✅ tag `v0.1-skeleton` |
| Phase 2 資料庫與 Entity | ✅ tag `v0.2-schema` |
| Phase 3 組織模組 CRUD | ✅ tag `v0.3-org-crud`，已合併 `main` |
| Phase 4 獎金規則與計算 | 進行中，branch `phase/04-bonus-calc` |
| `main` | 已合併到 Phase 3 |

## Phase 4 明細
步驟（🧑 = 使用者自己寫，🤖 = Claude 產生）
1. 🧑 計算公式 `slip/service/BonusCalculator` + 單元測試（BigDecimal、最後才四捨五入、HALF_UP）✅
2. 🤖 期間、規則（含係數）、考績的 API 與 dev 測試資料；period/rule/performance/slip 依 ADR 0003 分層 ✅（規則只能新增不能改；dev seed：2 期間、2 版規則、2025 年度 11 筆考績，2026 上半年故意沒考績）
3. 🧑 找規則：期間對應哪一版規則（找不到、重疊）（**下一步**）
4. 🧑 批次計算 Service：`@Transactional`、產生獎金單、重算
5. 🤖 獎金單查詢 API（含明細）
6. 🧑 樂觀鎖 `@Version` + 測試
7. ADR 0004 規則版本化、勾 PLAN、tag `v0.4-bonus-calc`

Phase 3 詳細內容見 devlog 2026-12-01、2026-12-02 與 ADR 0003。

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
