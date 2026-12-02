# 錯誤排除紀錄

> 每解決一個問題就新增一筆。面試時「遇過最難的 bug 是什麼？」就從這裡挑。

## 索引
| # | 日期 | Phase | 標題 | 分類 |
|---|---|---|---|---|
| 001 | 2026-11-29 | 1 | 啟動失敗：資料庫主機名稱的佔位字沒有替換 | DB / Docker |
| 002 | 2026-11-29 | 1 | `./mvnw verify` 失敗：Unable to create test class | 建置 |
| 003 | 2026-11-29 | 1 | 按 Ctrl+Z 後 8080 一直被占用 | 環境 |
| 004 | 2026-12-01 | 3 | 容器內的資料庫插件用 127.0.0.1 連不上 PostgreSQL | Docker / 網路 |
| 005 | 2026-12-02 | 3 | 啟動失敗：No property 'findAllEmployee' found | JPA |
| 006 | 2026-12-02 | 3 | 查詢失敗：operator does not exist: character varying ~~ bytea | JPA / DB |

分類參考：環境、建置、DB、JPA、Security、Docker、CI/CD、部署、網路

---

## #001 啟動失敗：資料庫主機名稱的佔位字沒有替換

- **日期 / Phase**：2026-11-29 / Phase 1
- **錯誤訊息**
  ```
  Unable to obtain connection from database: The connection attempt failed.
  SQL State  : 08001
  ...
  Caused by: java.net.UnknownHostException: ___
  ```
- **情境**：第一次寫 `application-dev.yaml`，在開發容器內執行 `./mvnw spring-boot:run`
- **排查過程**：
  1. 最上層訊息是 `entityManagerFactory` 建立失敗，看起來像 JPA 的問題
  2. 往下找 `Caused by`：`flywayInitializer` 建立失敗 → 無法取得資料庫連線
  3. 最底層是 `UnknownHostException: ___`，主機名稱就是設定檔範本裡的佔位字
- **根本原因**：`spring.datasource.url` 裡的 `___` 沒有換成實際的主機名稱
- **解法**：填入資料庫的主機名稱與資料庫名稱
  ```yaml
  url: ${DB_URL:jdbc:postgresql://db:5432/bonus}
  ```
- **學到什麼 / 下次怎麼避免**：
  - 讀 Java 的錯誤要看**最下面的 `Caused by`**
  - 容器之間用 compose 的**服務名稱**（`db`）連線。容器名稱（`bonus-system-db-1`）也連得到，但它會隨專案名稱和編號改變
- **參考資料**：無

---

## #002 `./mvnw verify` 失敗：Unable to create test class

- **日期 / Phase**：2026-11-29 / Phase 1
- **錯誤訊息**
  ```
  Unable to create test class 'com.billye5.bonus.TestBonusSystemApplication'
  Caused by: java.lang.ClassNotFoundException: com.billye5.bonus.TestBonusSystemApplication
  Tests run: 0, Failures: 0, Errors: 0, Skipped: 0
  ```
- **情境**：重建開發容器後，在容器內執行 `./mvnw verify`
- **排查過程**：
  1. `Tests run: 0`，代表還沒跑到任何測試
  2. 查看 `target/surefire-reports` 的 dump 檔，原因是找不到類別
  3. 原始碼和 `.class` 檔都存在，`.class` 的寫入時間和錯誤發生時間幾乎相同
- **根本原因**（依時間點推測，未直接證實）：容器剛重建，VS Code 的 Java extension 正在自動編譯，和 Maven 同時讀寫 `target/`
- **解法**：等 Java extension 載入完成後，清掉舊的編譯結果重跑
  ```bash
  ./mvnw clean verify
  ```
- **學到什麼 / 下次怎麼避免**：
  - commit 前用 `clean verify`
  - 重建容器後先等 `Java: Ready` 再執行 Maven
  - 更詳細的錯誤在 `target/surefire-reports`
- **參考資料**：無

---

## #003 按 Ctrl+Z 後 8080 一直被占用

- **日期 / Phase**：2026-11-29 / Phase 1
- **錯誤訊息**：（原文未保留）現象是 port 8080 被占用
- **情境**：想停止 `./mvnw spring-boot:run`，按成 `Ctrl+Z`
- **排查過程**：
  1. 確認剛才按的是 `Ctrl+Z`，不是 `Ctrl+C`
- **根本原因**：`Ctrl+Z` 只是暫停程序，程序仍存在並占用 8080
- **解法**：在原本的終端機把程序叫回前景，再結束
  ```bash
  fg          # 之後按 Ctrl+C
  ```
  終端機已關閉時，找出程序編號後強制結束
  ```bash
  ss -ltnp | grep 8080
  kill -9 <pid>
  ```
- **學到什麼 / 下次怎麼避免**：停止程式用 `Ctrl+C`
- **參考資料**：無

---
## #004 容器內的資料庫插件用 127.0.0.1 連不上 PostgreSQL

- **日期 / Phase**：2026-12-01 / Phase 3
- **錯誤訊息**：（原文未保留）現象是 VS Code 資料庫插件連線失敗
- **情境**：在 Dev Container 的 VS Code 裡用資料庫插件查資料，Host 填 `127.0.0.1`、Port `5432`
- **排查過程**：
  1. 程式本身連得到資料庫，代表資料庫容器正常
  2. 比較兩邊的設定：程式用 `db`，插件用 `127.0.0.1`
- **根本原因**：插件在開發容器裡執行，`127.0.0.1` 指的是開發容器自己，那裡沒有資料庫
- **解法**：Host 改成 compose 的服務名稱 `db`，Database 填 `bonus`
- **學到什麼 / 下次怎麼避免**：
  - 先確認連線的程式**在哪裡執行**：容器內用 `db:5432`，Windows 上的工具用 `localhost:5432`
- **參考資料**：無

---
## #005 啟動失敗：No property 'findAllEmployee' found

- **日期 / Phase**：2026-12-02 / Phase 3
- **錯誤訊息**
  ```
  No property 'findAllEmployee' found for type 'Employee'
  ```
- **情境**：修員工列表的 N+1，在 `EmployeeRepository` 新增 `List<EmployeeResponse> findAllEmployee();`，沒有加 `@Query`
- **根本原因**：沒有 `@Query` 時，Spring Data 會**拆解方法名稱**產生查詢（`find` + `All` + `Employee`），把 `Employee` 當成欄位名稱去找，找不到就在啟動時報錯
- **解法**：複雜查詢改用 `@Query` 自己寫 JPQL；回傳型別用 Entity，轉 DTO 交給 Service
  ```java
  @Query("SELECT e FROM Employee e JOIN FETCH e.department JOIN FETCH e.jobGrade")
  List<Employee> findAllWithDepartmentAndJobGrade();
  ```
- **學到什麼 / 下次怎麼避免**：
  - 簡單條件用方法名稱自動產生（`existsByEmployeeNo`），有 JOIN 或較複雜的用 `@Query`
  - JPQL 寫的是 Entity 名稱與 Java 欄位名稱，不是資料表與欄位名稱
  - 方法名稱寫錯在**啟動時**就會被發現，不會等到執行才出錯
- **參考資料**：無

---
## #006 查詢失敗：operator does not exist: character varying ~~ bytea

- **日期 / Phase**：2026-12-02 / Phase 3
- **錯誤訊息**
  ```
  ERROR: operator does not exist: character varying ~~ bytea
    Hint: No operator matches the given name and argument types. You might need to add explicit type casts.
  ```
- **情境**：員工分頁查詢，選填條件寫成 `(:keyword IS NULL OR e.name LIKE CONCAT('%', :keyword, '%'))`，不帶 keyword（null）呼叫就失敗
- **排查過程**：
  1. `~~` 是 PostgreSQL 的 `LIKE`，左邊 `character varying` 是 `e.name`，右邊 `bytea`（二進位）只可能是傳進去的參數
  2. 同樣是 null 的 `departmentId`、`status` 沒出錯，差別在它們直接跟欄位比較，keyword 夾在 `CONCAT` 裡
- **根本原因**：JDBC 傳 null 也要附型別。Hibernate 靠「參數跟哪個欄位比較」推斷型別；放在 `CONCAT` 裡沒有欄位可參考，又是 null 看不出值，只好用 `bytea` 傳。PostgreSQL 型別檢查嚴格，不會把 bytea 自動轉成文字，所以 `varchar LIKE bytea` 直接報錯（MySQL 會自動轉型，同樣寫法可能不會出錯）
- **解法**：明確轉型
  ```java
  CONCAT('%', CAST(:keyword AS String), '%')    // SQL 變成 cast(? as varchar)
  ```
- **學到什麼 / 下次怎麼避免**：
  - 「選填條件 + null 參數」在 PostgreSQL 要注意型別；參數不是直接跟欄位比較時就加 `CAST`
  - 條件很多、組合複雜時，改用 Specification / Criteria 動態組查詢，沒填的條件根本不放進 SQL
  - 換資料庫時，同一段 SQL 不一定能跑：PostgreSQL 嚴格、MySQL 寬鬆
- **參考資料**：無

---
<!-- 新的紀錄複製上面的格式，往下加 -->
