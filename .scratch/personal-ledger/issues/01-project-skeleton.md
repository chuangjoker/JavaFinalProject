Status: implemented (docker compose 待驗證)
Blocked by: none

# 專案骨架與 Docker Compose

建立 Spring Boot 3 / Java 21 / Maven 專案,連上 Docker Compose 啟動的 PostgreSQL,有一個可顯示首頁的 Thymeleaf 頁面(Bootstrap)。附 README 說明如何啟動。

## Acceptance
- `docker compose up` 後,應用可啟動並連上資料庫。
- 首頁可開啟。
- 有一個啟動整合測試通過。

## Comments

- `docker compose up` 尚未在本機驗證(未安裝 Docker Desktop)。目前 compose 只含 PostgreSQL,應用以 `./mvnw spring-boot:run` 啟動;「一鍵啟動整個應用」留待後續 issue。
