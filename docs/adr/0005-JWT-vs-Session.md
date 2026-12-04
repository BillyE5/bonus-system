# ADR 0005：JWT vs Session

- **日期**：2026-12-04
- **狀態**：已採用

## 背景
系統要有登入與角色權限（HR / EMPLOYEE）。前端之後是 Vue（前後端分離），目前用 Swagger UI 展示，
部署在單台 VPS，之後可能多開幾個 app 容器。

```
Session：瀏覽器存 Cookie(sessionId) ──► 伺服器記憶體查「這個 id 是誰」
JWT    ：前端存 token（裡面就寫了是誰、什麼角色、何時過期，有簽章）──► 伺服器只驗簽章，不用查
```

## 考慮過的選項
| 選項 | 優點 | 缺點 |
|---|---|---|
| A Session + Cookie | 可以隨時讓某人登出（刪 Session）；Spring 預設就支援 | 伺服器要存狀態，多台要共用 Session（Redis）；要處理 CSRF |
| B JWT，自己寫 Filter（jjwt） | 無狀態；面試常見寫法 | 解析、驗證、錯誤處理都要自己寫，容易出錯 |
| C JWT，用 Spring 官方 OAuth2 Resource Server | 無狀態；驗簽章、過期、401 回應都是官方實作 | token 發出去在過期前無法撤銷 |

## 決定
選 **C**。
- 前後端分離、無狀態，多開 app 容器不用共用 Session。
- 用官方元件驗 token，安全相關的程式碼越少自己寫越好；自己只寫「簽發 token」（`JwtService`）。
- 簽章用 HS256（對稱密鑰，簽發和驗證都在同一個服務），密鑰從環境變數 `JWT_SECRET` 讀。
- 角色放在 token 的 `roles` claim，轉成 `ROLE_HR` / `ROLE_EMPLOYEE`；用 `@PreAuthorize` 在 Controller 控制。
- 員工帳號在 token 放 `employeeId`，「我的獎金單」從 token 取 id，不從網址參數取（防止改 id 看別人的）。

## 影響
- 好處：伺服器不存登入狀態；不用 Cookie，所以關閉 CSRF 防護是安全的。
- 代價：token 無法立即撤銷 → 有效時間設短（1 小時）。之後要做「強制登出」需加 refresh token 或黑名單（列入 v2）。
- 注意：payload 只是 Base64，不能放機密；`JWT_SECRET` 外洩等於任何人都能簽 token，正式環境一定要換。
