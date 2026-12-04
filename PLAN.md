# 員工獎金計算系統 — 從零到上線計畫

> Java 25 · Spring Boot 4.1 · Vue 3 · PostgreSQL · Docker · GitHub Actions · VPS

## 進行順序：最小版優先
```
主線   0 → 1 → 2 → 3 → 4 → 5 → 8 → 9 → 10 → 11 🏁（Swagger UI 當展示介面）
暫緩   4.5 Vue 前端、6 審核流程、7 報表與排程（內容保留在後面，有時間再做）
```

> **節奏：衝刺版（2026-12-03 起）**。目標是能跑、能展示、講得出設計理由。
> 程式全部由 Claude 寫並附「🔴 必看 / ⚪ 掃過」清單，我讀重點、驗收、commit；時間留給八股文與 NeetCode。
> （Phase 0–3 與 4-1 計算公式是我自己寫的；加速版 2026-12-01 → 衝刺版 2026-12-03）

## 專案目標
1. 做出一個**用 Docker 一行就能跑起、可以展示**的系統（Spring Boot 後端，用 Swagger UI 展示；Vue 3 前端暫緩）
2. 涵蓋企業後端的核心技能：CRUD、業務規則、交易與併發、權限、測試、容器化、CI
3. 全程留下紀錄（devlog、錯誤排除、技術決策），面試時能拿出來講

## 系統全貌
```
   使用者 (Vue 3 前端 / Swagger UI)
                 │ HTTPS
                 ▼
        ┌─────────────────┐
        │  Caddy (反向代理) │  ← 自動申請 HTTPS 憑證
        └────────┬────────┘
                 ▼
        ┌─────────────────┐       ┌──────────────┐
        │  Spring Boot App │──────▶│  PostgreSQL  │
        │  (Docker 容器)    │       │  (Docker 容器) │
        └─────────────────┘       └──────────────┘
                 ▲
                 │ 自動部署
        GitHub Actions ← git push
```

## 功能範圍
| 模組 | 功能 |
|---|---|
| 組織 | 部門、員工、職級 CRUD |
| 獎金規則 | 規則設定（績效等級 × 職級係數 × 基數）、規則版本 |
| 獎金計算 | 依期間批次計算、計算明細可追溯 |
| 審核流程（暫緩） | 草稿 → 主管審核 → HR 核准 → 發放（狀態機） |
| 權限 | JWT 登入；角色：HR / EMPLOYEE（✂️ 原本 4 種，MANAGER / ADMIN 列入 v2） |
| 報表（暫緩） | 匯出 Excel（Apache POI） |
| 排程（暫緩） | 每月自動產生當期獎金草稿（`@Scheduled`） |

---

## Phase 0｜環境準備（約 0.5 天）
- [x] 安裝 JDK 25（建議用 SDKMAN 或 Temurin）
- [x] 安裝 Docker Desktop、Git、VS Code（Extension Pack for Java、Spring Boot Extension Pack）
- [x] 建立 GitHub repo `bonus-system`
- [x] 把 `CLAUDE.md`、`PLAN.md`、`docs/` 放進 repo，第一個 commit

**完成標準**：`java -version` 顯示 25、`docker run hello-world` 成功
**要記錄**：安裝過程踩到的坑 → troubleshooting

## Phase 1｜專案骨架（約 1 天）
目標：整個開發環境都在 Docker 裡，換電腦（Windows / macOS）只需要 Git + Docker + VS Code。
每一步做完先驗收、看懂了才做下一步。

- [x] 步驟 1：`docker-compose.yml` 放 PostgreSQL，密碼用 `.env` 管理
- [x] 步驟 2：Dev Container（JDK 25），VS Code 可「Reopen in Container」
- [x] 步驟 3：start.spring.io 產生專案（Web、Data JPA、Validation、PostgreSQL Driver、Flyway、Actuator、Testcontainers），`application.yml` 分 `dev` / `prod` profile
- [x] 步驟 4：**自己寫** `GET /api/health` 回傳 OK
- [x] 步驟 5：加入 springdoc-openapi，開得了 Swagger UI

**完成標準**：在開發容器內 `./mvnw spring-boot:run` 成功連上 DB，Swagger 打得開
**學習重點**：image / container / port、Dev Container、Spring Boot 自動設定、profile、依賴注入（IoC）是什麼
**ADR**：0001-選擇-PostgreSQL、0002-選擇-Maven
**Tag**：`v0.1-skeleton`

## Phase 2｜資料庫設計與遷移（約 1 天）
- [x] 畫 ER 圖（部門、員工、職級、獎金規則、獎金期間、獎金單；審核紀錄隨 Phase 6 暫緩）
- [x] 用 Flyway 寫 `V1__init_schema.sql`
- [x] 建 JPA Entity，對應關聯（`@ManyToOne`、`@OneToMany`）

**完成標準**：啟動時 Flyway 自動建表，`flyway_schema_history` 有紀錄
**學習重點**：為什麼要用 migration 工具（對照 Odoo 的 module upgrade）、正規化、索引
**Tag**：`v0.2-schema`

## Phase 3｜組織模組 CRUD（約 2 天）
- [x] 分層：Controller → Service → Repository，加上 DTO（模組內再分層，見 ADR 0003）
- [x] 部門、員工的 CRUD API；職級只做查詢、新增（✂️）
- [x] 輸入驗證（`@Valid`）、統一錯誤回應（`@RestControllerAdvice`）
- [x] 分頁與查詢（`Pageable`）
- [x] **自己修**一次 N+1（員工列表帶出部門、職級）
- [x] 第一批測試：Service 單元測試 + Testcontainers 整合測試，只寫重點（✂️）
- [x] 額外：索引（`V2__add_indexes.sql`）、dev 測試資料（`R__dev_seed.sql`）

**完成標準**：Swagger 上可完整新增/查詢/修改/刪除，`./mvnw verify` 全綠
**學習重點**：為什麼要分層、DTO 和 Entity 為什麼要分開、HTTP 狀態碼
**Tag**：`v0.3-org-crud`

## Phase 4｜獎金規則與計算（約 3 天）⭐ 核心
- [x] 規則 Entity：績效等級（A/B/C/D）、職級係數、獎金基數、生效期間
- [x] 計算邏輯（公式 `BonusCalculator` 自己寫）：`獎金 = 基數 × 職級係數 × 績效係數`（可擴充）
- [x] 計算結果保留明細（用了哪一版規則、每個係數）
- [x] 金額一律用 `BigDecimal`
- [x] 獎金單樂觀鎖（`@Version`）：同時修改時回 409，寫一個測試驗證
- [x] 計算邏輯測試（邊界值、規則不存在、期間重疊）（✂️ 只測關鍵情境）

**完成標準**：給一個期間，能批次算出全部員工獎金，明細可查
**學習重點**：Strategy Pattern、`BigDecimal` 為什麼不能用 double、`@Transactional`、樂觀鎖 vs 悲觀鎖
**ADR**：0004-獎金規則版本化設計（0003 已用於 package 結構）
**Tag**：`v0.4-bonus-calc`

## Phase 5｜安全與權限（約 2 天）
- [x] Spring Security + JWT 登入（`POST /api/auth/login`）
- [x] 密碼用 BCrypt
- [x] 角色權限：員工只能看自己、HR 看全部（✂️ 主管看部門列入 v2）
- [x] 方法層級權限（`@PreAuthorize`）

**完成標準**：沒帶 token 回 401、權限不足回 403，有測試覆蓋
**學習重點**：認證 vs 授權、JWT 結構、Security Filter Chain（要畫圖）
**ADR**：0005-JWT-vs-Session
**Tag**：`v0.5-security`

## Phase 8｜容器化（約 1 天）
- [ ] 寫多階段 Dockerfile（build stage + 精簡 runtime stage）
- [ ] `docker-compose.yml` 加入 app，用 `.env` 管理密碼
- [ ] Actuator health check 接到 compose `healthcheck`

**完成標準**：乾淨的機器上 `docker compose up -d --build` 一行跑起整套系統
**學習重點**：image vs container、多階段建置為什麼讓 image 變小
**要記錄**：寫入 `docs/deployment.md` 的「本機 Docker 部署」章節
**Tag**：`v0.8-docker`

## Phase 9｜CI/CD（約 1 天）
- [ ] GitHub Actions：push / PR 時跑 `./mvnw verify`
- [ ] 加 README badge（build 狀態）

**完成標準**：PR 上看得到綠勾勾
**要記錄**：deployment.md「CI/CD 流程」章節
**Tag**：`v0.9-ci`

## Phase 10｜上線部署（約 1.5 天）
- [ ] 租 VPS（Hetzner / Linode / GCP 免費額度），設定 SSH 金鑰、防火牆（ufw）
- [ ] 安裝 Docker，用 compose 從 GHCR 拉 image 啟動
- [ ] Caddy 反向代理 + 自動 HTTPS（需要一個網域，可用免費子網域）
- [ ] GitHub Actions 加 deploy job：SSH 到 VPS 執行 `docker compose pull && up -d`
- [ ] DB 每日備份（`pg_dump` + cron）

**完成標準**：`https://你的網域/swagger-ui.html` 公開可用，push 後自動更新
✂️ 衝刺版：DB 備份、自動部署 job 可以先手動，履歷有網址最重要
**要記錄**：deployment.md「VPS 部署」完整步驟（從空機器開始）
**Tag**：`v1.1-deploy`

## Phase 11｜收尾（約 0.5 天）
- [ ] README：專案介紹、架構圖、技術棧、啟動方式、測試帳號、截圖（初版已在 Phase 4 後先寫，之後補徽章、網址、截圖）

**Tag**：`v1.0-release` 🎉

---

## 暫緩（有時間再做，建議順序：4.5 → 6 → 7）

## Phase 4.5｜Vue 3 前端（約 2–4 天）（暫緩：展示先用 Swagger UI）
- [ ] Dev Container 加入 Node.js LTS
- [ ] 建立 Vue 3 專案（Vite），放在 `frontend/`
- [ ] 開發時用 Vite proxy 把 `/api` 轉給 Spring Boot
- [ ] 三個頁面：員工列表、執行獎金計算、獎金結果與明細（✂️ 樣式從簡）
- [ ] 處理載入中與 API 錯誤訊息

**完成標準**：在瀏覽器選一個期間、執行計算、看得到每位員工的獎金明細
**學習重點**：前後端分離、元件、呼叫 API、為什麼會有 CORS
**Tag**：`v0.4.5-frontend`


## Phase 6｜審核流程（約 2 天）
- [ ] 狀態機：`DRAFT → SUBMITTED → MANAGER_APPROVED → HR_APPROVED → PAID`（可退回 `REJECTED`）
- [ ] 非法的狀態轉換要擋（例如 DRAFT 不能直接 PAID）
- [ ] 每次狀態變更寫審核紀錄（誰、何時、意見）

**完成標準**：完整跑完一張獎金單的生命週期，紀錄可查
**學習重點**：狀態機設計（樂觀鎖已移到 Phase 4）
**Tag**：`v0.6-workflow`

## Phase 7｜報表與排程（約 1.5 天）
- [ ] 匯出某期間獎金 Excel（Apache POI）
- [ ] `@Scheduled` 每月 1 號自動產生上月獎金草稿
- [ ] 排程執行紀錄寫入 log

**完成標準**：下載得到正確 Excel；手動觸發排程能產生草稿
**Tag**：`v0.7-report-schedule`

## 其他暫緩項目
- [ ] CI：main 分支通過後建 image 推到 GHCR
- [ ] 整理 `docs/troubleshooting.md`，挑 3–5 個最有代表性的問題
- [ ] 寫一篇「從零到上線」心得
- [ ] 準備面試講稿（見下方）

---

## 面試時怎麼講這個專案（完成後填）
- **一句話介紹**：
- **架構與技術選擇**（引用 ADR）：
- **最難的問題與解法**（引用 troubleshooting 編號）：
- **如果重做會怎麼改**：
- **和 Odoo 開發的差異心得**：

## 之後可以加的（v2）
- Redis 快取、Spring Batch 處理大量計算
- 監控：Prometheus + Grafana
- 多租戶（多公司）
