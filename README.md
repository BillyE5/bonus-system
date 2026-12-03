# 員工獎金計算系統（Bonus System）

用 Spring Boot **從零建立**的企業後端：HR 設定獎金規則與考績，系統依期間**批次計算**全公司員工的獎金，每張獎金單都能追溯「用哪一版規則、哪些係數算出來的」。

> 🚧 開發中：核心功能（組織、規則、計算）已完成；JWT 權限、CI、雲端部署進行中。進度見 [PLAN.md](PLAN.md)。

## 技術棧
| 類別 | 使用 |
|---|---|
| 語言 / 框架 | Java 25、Spring Boot 4.1、Spring Data JPA、Bean Validation |
| 資料庫 | PostgreSQL 17、Flyway（資料表版本管理） |
| 測試 | JUnit 5、AssertJ、Testcontainers（整合測試用真的 PostgreSQL） |
| 文件 | springdoc-openapi（Swagger UI） |
| 環境 | Docker Compose、Dev Container（主機不用裝 JDK） |

## 架構
```
  Swagger UI / 前端
        │ HTTP (JSON)
        ▼
┌─────────────────────────────────────────────┐
│ Spring Boot                                 │
│  Controller ── 收參數、驗證（@Valid）、回 DTO   │
│      │                                      │
│  Service ───── 業務規則、@Transactional       │
│      │                                      │
│  Repository ── Spring Data JPA              │
└──────┬──────────────────────────────────────┘
       ▼
  PostgreSQL（Flyway 管理 schema）
```

模組依功能切分，模組內再分層（[ADR 0003](docs/adr/0003-package-結構與命名.md)）：

```
com.billye5.bonus
├── organization   部門、員工、職級
├── period         獎金期間
├── rule           獎金規則（版本化）
├── performance    考績
├── slip           獎金單、批次計算
└── common         統一錯誤處理
```

## 獎金怎麼算
```
獎金 = 基數 × 職級係數 × 績效係數      （BigDecimal，最後才四捨五入）

例：基數 30000 × 資深專員 1.20 × 績效 A 1.50 = 54000
```

```
POST /api/bonus-slips/calculate?periodId=1
        │
        ▼
找出涵蓋這個期間的規則版本 ── 找不到 / 找到兩版 → 409
        │
        ▼
一次載入：在職員工、考績、係數、既有獎金單（避免 N+1）
        │
        ▼
逐一計算 ── 沒考績 → 略過並回報原因
        │    已有獎金單 → 更新（重算）
        │    沒有 → 新增
        ▼
整批在同一個交易內，失敗就全部回滾
```

## 設計重點
| 問題 | 做法 |
|---|---|
| 規則每年調整，舊獎金單不能跟著變 | 規則**只能新增版本**、生效期間不可重疊；獎金單存係數**快照**（[ADR 0004](docs/adr/0004-獎金規則版本化設計.md)） |
| 批次計算算到一半失敗 | 整批包在一個 `@Transactional`，全部成功或全部回滾 |
| 員工越多 SQL 越多（N+1） | `JOIN FETCH`；批次計算前先把資料載入 `Map` |
| 兩個人同時調整同一張獎金單 | 樂觀鎖 `@Version`，版本不符回 **409** |
| 金額誤差 | 一律 `BigDecimal`，不用 `double` |
| 錯誤格式不一致 | `@RestControllerAdvice` 統一回 Problem Details（RFC 9457） |

開發過程踩過的坑記錄在 [troubleshooting.md](docs/troubleshooting.md)，技術決策記錄在 [docs/adr](docs/adr)。

## 快速啟動
需要：Docker、VS Code（Dev Containers 擴充套件）

```bash
cp .env.example .env
```
1. 用 VS Code 開啟專案 → **Reopen in Container**
2. 在容器的終端機執行：
   ```bash
   ./mvnw spring-boot:run
   ```
3. 打開 <http://localhost:8080/swagger-ui.html>

dev profile 會自動載入測試資料（部門、員工、2 個期間、2 版規則、考績）。

### 展示流程（Swagger UI）
1. `GET /api/bonus-rules` → 看到 2025 版、2026 版兩版規則
2. `POST /api/bonus-slips/calculate?periodId=1` → 批次計算 2025 年度
3. `GET /api/bonus-slips?periodId=1` → 每位員工的獎金與明細
4. `POST /api/bonus-slips/calculate?periodId=2` → 2026 上半年沒有考績，全部略過並列出原因

### 跑測試
```bash
./mvnw clean verify    # 單元測試 + Testcontainers 整合測試
```

## API
| 資源 | 路徑 | 功能 |
|---|---|---|
| 部門 | `/api/departments` | 查詢、新增、修改、刪除 |
| 員工 | `/api/employees` | 分頁條件查詢、新增、修改、離職 |
| 職級 | `/api/job-grades` | 查詢、新增 |
| 獎金期間 | `/api/bonus-periods` | 查詢、新增 |
| 獎金規則 | `/api/bonus-rules` | 查詢、新增版本（不可修改） |
| 考績 | `/api/performance-reviews` | 依期間查詢、新增、修改等第 |
| 獎金單 | `/api/bonus-slips` | 批次計算、查詢、人工調整（樂觀鎖） |

## 開發方式
以 AI 輔助開發（Claude Code）。技術選型、資料設計與業務規則由我決定並記錄在 ADR；每個階段的程式都經過閱讀、測試與驗收。

## 路線圖
- [x] 組織 CRUD、分頁、統一錯誤處理
- [x] 獎金規則版本化、批次計算、樂觀鎖
- [ ] JWT 登入與角色權限（HR / EMPLOYEE）
- [ ] Docker 化、GitHub Actions CI
- [ ] 部署到 VPS（Caddy + HTTPS）
