# CLAUDE.md — 給 Claude Code 的工作規則

## 專案簡介
員工獎金計算系統（Bonus System）。個人作品集專案，目標是證明我能用 Spring Boot **從零到上線**做完一個企業後端系統。
完整計畫見 `PLAN.md`，目前進度以 `PLAN.md` 中的勾選狀態為準。

## 技術棧（固定，除非我同意否則不要更換）
- Java 25（LTS）
- Spring Boot 4.1.x、Maven
- PostgreSQL 17 + Flyway
- Spring Data JPA、Validation、Security（JWT）、Actuator
- Lombok（Entity 只用 `@Getter`、`@NoArgsConstructor`，不用 `@Data`）
- 前端：Vue 3 + Vite
- 測試：JUnit 5 + Testcontainers
- 部署：Docker / Docker Compose、GitHub Actions、VPS + Caddy（HTTPS）

## 我的背景（請照這個調整說明方式）
- 做過 Odoo 12/14/19（Python）、JNPF（Java Spring）後端模組、Oracle/MySQL 預存程序
- CS 基礎較弱，正在補；**偏好圖解**（ASCII 圖、流程圖、表格）勝過純文字
- 回覆一律用**繁體中文**，先講結論再解釋

## 工作模式（重要）— 衝刺版（2026-12-03 起）
目標：**能跑、能展示、面試講得出設計理由**，不追求每行自己寫。時間要留給八股文、NeetCode、找工作。
1. **程式全部由你（Claude）寫**，包含核心邏輯；我負責讀重點、驗收、commit
2. 新概念第一次出現時，用圖解說明「它是什麼、為什麼需要」（這就是我的八股文複習）
3. **每輪改完程式，結尾固定附「🔴 必看 / ⚪ 掃過」清單**
   - 🔴 必看：面試會被問的概念，附程式片段 + 一句話解釋 + 常見考法（控制在 3–5 點）
   - ⚪ 掃過：樣板，一行帶過
   - 同時列出改了哪些檔案、要我怎麼驗收
4. **驗收要短**：自己先在 Dev Container 跑 `./mvnw clean verify`；給我的手動驗收控制在 Swagger 點幾下或 3 行內的指令
5. 每完成一個 Phase，出 2–3 題面試常見問題讓我回答
6. 不要主動加範圍；想加的東西寫進 PLAN.md 的「暫緩」

## 記錄規則（每次都要做）
### 1. 遇到錯誤並解決後 → 寫入 `docs/troubleshooting.md`
用該檔案裡的格式，新增一筆（編號遞增）。**只收值得在面試講的**（根本原因不明顯、有學到東西的）。
衝刺版：值得記的直接寫入，在回覆裡告訴我一聲即可，不用先問。

### 2. 每次工作階段結束 → 寫入 `docs/devlog/YYYY-MM-DD.md`
用 `docs/devlog/TEMPLATE.md` 的格式，**寫短版**（做了什麼、學到的重點、下一步）。同一天多次工作就附加在同一個檔案。

### 3. 做了技術選擇 → 寫一份 ADR 到 `docs/adr/NNNN-標題.md`
例如「為什麼選 PostgreSQL 不選 MySQL」「為什麼用 JWT 不用 Session」。格式見 `docs/adr/0000-template.md`。

### 4. 部署步驟有變動 → 更新 `docs/deployment.md`
目標是：任何人照著這份文件，能從一台空的 VPS 把系統跑起來。

### 5. 完成 Phase → 更新 `PLAN.md` 勾選、打 git tag（如 `v0.3-security`）

## Git 規範
- Commit 格式：Conventional Commits（`feat:`、`fix:`、`docs:`、`test:`、`chore:`、`refactor:`）
- 每個 Phase 一個 branch（`phase/03-employee-crud`），完成後合併回 `main`
- commit 前先跑 `./mvnw clean verify`（從零編譯，跟 CI 一樣，避免 target/ 殘留舊檔案）

## 常用指令
```bash
docker compose up -d db        # 只開資料庫
./mvnw spring-boot:run         # 本機啟動
./mvnw clean verify            # 清掉舊產物，測試 + 建置
docker compose up -d --build   # 全部容器化啟動
```
