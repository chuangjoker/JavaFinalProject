Status: implemented (PostgreSQL 與 Docker Compose 已移除,只用 H2)
Blocked by: none

# 專案骨架與 Docker Compose

建立 Spring Boot 3 / Java 21 / Maven 專案,連上 Docker Compose 啟動的 PostgreSQL,有一個可顯示首頁的 Thymeleaf 頁面(Bootstrap)。附 README 說明如何啟動。

## Acceptance
- `docker compose up` 後,應用可啟動並連上資料庫。
- 首頁可開啟。
- 有一個啟動整合測試通過。

## Comments

- 預設改用 H2 檔案資料庫(IntelliJ 直接可跑);PostgreSQL 以 `postgres` profile 啟用。PostgreSQL 與 `docker compose up` 尚未在本機驗證(未安裝 Docker Desktop)。
