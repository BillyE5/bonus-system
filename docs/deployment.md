# 部署手冊

> 目標：任何人照著這份文件，都能從零把系統跑起來。每個步驟寫完都要實際照做驗證過一次。

## 1. 本機開發環境
### 需求
| 工具 | 版本 | 驗證指令 |
|---|---|---|
| JDK | 25 | `java -version` |
| Docker | | `docker --version` |
| Git | | `git --version` |

### 啟動步驟
```bash
# （Phase 1 完成後填寫）
```

## 2. 本機 Docker 完整部署
```bash
# （Phase 8 完成後填寫）
```

### 環境變數（`.env`）
| 變數 | 說明 | 範例 |
|---|---|---|
| `DB_PASSWORD` | | |
| `JWT_SECRET` | | |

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
