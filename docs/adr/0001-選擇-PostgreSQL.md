# ADR 0001：選擇 PostgreSQL

- **日期**：2026-11-29
- **狀態**：已採用

## 背景
獎金系統需要關聯式資料庫。個人作品集專案，不希望有授權費用，且要能用 Docker 在 Windows、macOS、VPS 上執行。

## 考慮過的選項
| 選項 | 優點 | 缺點 |
|---|---|---|
| PostgreSQL | 免費開源；開發 Odoo 時接觸過；建表指令可 rollback | SQL 方言、procedure 語法要適應 |
| MySQL | 免費社群版；用過 | 建表指令無法 rollback |
| Oracle | 用過、寫過 procedure | 商業授權為主 |

## 決定
選 PostgreSQL：免費開源、使用方便，Odoo 也是用它。另外，Flyway 改表失敗時可以整批回復。

## 影響
- SQL 方言和 procedure 語法與 Oracle、MySQL 有差異，原有經驗要適應
- 業務邏輯（獎金計算）寫在 Java，不寫在 procedure，方便測試與版本管理
