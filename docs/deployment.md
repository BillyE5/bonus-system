# 部署手冊

> 目標：任何人照著這份文件，都能從零把系統跑起來。每個步驟寫完都要實際照做驗證過一次。

## 1. 本機開發環境
開發環境全部在 Docker 裡（Dev Container），電腦上**不需要安裝 JDK 和 Maven**。

### 需求
| 工具 | 版本 | 驗證指令 |
|---|---|---|
| Docker Desktop | 開發時用 29.1.2 | `docker --version` |
| Git | | `git --version` |
| VS Code + Dev Containers extension | | `code --list-extensions`（應有 `ms-vscode-remote.remote-containers`） |

啟動前確認 Docker Desktop 正在執行，且本機 5432、8080 沒有被占用。

### 啟動步驟
① 取得程式碼（在電腦的終端機）
```bash
git clone https://github.com/BillyE5/bonus-system.git
cd bonus-system
```

② 建立 `.env`（不在 git 裡，每台電腦都要建一次；沒有它資料庫起不來）
```bash
cp .env.example .env
```

③ 用 VS Code 開啟 `bonus-system` 資料夾，按 `F1` → **Dev Containers: Reopen in Container**。
第一次需要下載 image，完成後左下角顯示 `Dev Container: bonus-system`。資料庫容器會一起啟動。

④ 啟動程式（在**容器內**的終端機）
```bash
./mvnw spring-boot:run
```
看到 `Started BonusSystemApplication` 代表成功。`BUILD SUCCESS` 不代表啟動成功。停止用 `Ctrl+C`。

⑤ 驗證
| 網址 | 預期 |
|---|---|
| http://localhost:8080/actuator/health | `status` 為 `UP`（會實際檢查資料庫連線） |
| http://localhost:8080/swagger-ui.html | Swagger UI 頁面 |

⑥ 跑測試（先停掉程式；Testcontainers 會建立臨時資料庫）
```bash
./mvnw clean verify
```

### Profile 與連線設定
| Profile | 使用時機 | `DB_URL`、`DB_USER`、`DB_PASSWORD` |
|---|---|---|
| `dev`（預設） | 本機開發 | 不用設定，有預設值 |
| `prod` | 正式環境 | 必須設定，缺少時啟動失敗（`'url' must start with "jdbc"`） |

`.env` 的值給資料庫容器使用，不會自動傳給 Spring Boot。若修改了 `.env` 的帳密或資料庫名稱，`dev` 也要設定對應的環境變數。

> 以上步驟在原開發機（Windows）分段執行過，**尚未在全新電腦或 macOS 上從頭驗證**。

## 2. 本機 Docker 完整部署
不用 VS Code、不用 JDK：只要 Docker，就能把「資料庫 + 後端」整套跑起來。

```
docker compose up -d --build
   │
   ├─ db  ：postgres:17，healthcheck（pg_isready）通過才算 ready
   └─ app ：用 Dockerfile 建 image（多階段：JDK 編譯 → JRE 執行）
            等 db healthy 才啟動；healthcheck 打 /actuator/health
```

① 建立 `.env`（同上，`.env.example` 已含本機用的 `JWT_SECRET`）
```bash
cp .env.example .env
```

② 建 image 並啟動（第一次要下載依賴，約 1–3 分鐘）
```bash
docker compose up -d --build
```

③ 確認狀態：`app` 顯示 `healthy` 才算啟動完成
```bash
docker compose ps
```

④ 驗證：http://localhost:8080/swagger-ui.html （測試帳號見 README）

⑤ 停止：`docker compose down`（資料保留在 volume）；連資料一起刪：`docker compose down -v`

| 說明 | |
|---|---|
| profile | 預設 `prod,demo`：prod 設定 + 載入展示資料與測試帳號。不要展示資料：`.env` 設 `SPRING_PROFILES_ACTIVE=prod` |
| 8080 被占用 | 例如 Dev Container 裡的程式還開著；`.env` 設 `APP_PORT=8081` |
| Dev Container | 只會啟動 `dev`、`db`（`runServices`），不會建 app image |
| 測試 | image 建置時跳過測試（`-DskipTests`），測試交給 CI 跑 |

> 2026-12-04 在 macOS（Docker Desktop）實際執行過：build 約 50 秒，app 約 6 秒 healthy，登入、401、Swagger 正常。

### 環境變數（`.env`）
| 變數 | 說明 | 範例 |
|---|---|---|
| `DB_PASSWORD` | 資料庫密碼 | 正式環境用隨機長字串 |
| `JWT_SECRET` | JWT 簽章密鑰，至少 32 字元；prod 沒設會啟動失敗 | `openssl rand -base64 48` 產生 |
| `SPRING_PROFILES_ACTIVE` | 選填，預設 `prod,demo` | `prod` |
| `APP_PORT` | 選填，本機對外 port，預設 8080 | `8081` |

> `.env` 不進 git，只提交 `.env.example`

## 3. CI/CD 流程
```
git push ─▶ GitHub Actions ─▶ 測試 ─▶ 建 image ─▶ 推 GHCR ─▶ SSH 部署到 VPS
```
（Phase 9–10 完成後補上每個 job 的說明）

## 4. VPS 部署（從空機器開始）
### 4.1 主機初始設定
```bash
# 建立使用者、SSH 金鑰、關閉密碼登入、ufw 防火牆
```
### 4.2 安裝 Docker
### 4.3 部署應用程式
### 4.4 Caddy + HTTPS
### 4.5 資料庫備份與還原

## 5. 常見維運操作
| 情境 | 指令 |
|---|---|
| 看 log | `docker compose logs -f app` |
| 重啟 | `docker compose restart app` |
| 回滾到上一版 | |
| 還原備份 | |
