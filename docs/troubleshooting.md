# 錯誤排除紀錄

> 每解決一個問題就新增一筆。面試時「遇過最難的 bug 是什麼？」就從這裡挑。

## 索引
| # | 日期 | Phase | 標題 | 分類 |
|---|---|---|---|---|
| 001 | 2026-11-29 | 1 | 啟動失敗：資料庫主機名稱的佔位字沒有替換 | DB / Docker |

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
<!-- 新的紀錄複製上面的格式，往下加 -->
