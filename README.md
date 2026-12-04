# 個人記帳與分帳

類似 Splitwise 的網頁應用:個人記帳、多人分帳、家庭固定支出。

術語見 [GLOSSARY.md](GLOSSARY.md),規格見 [.scratch/personal-ledger/spec.md](.scratch/personal-ledger/spec.md),決策見 [docs/adr/](docs/adr/)。

## 技術

Java 21、Spring Boot 4.2、Maven、Spring Data JPA、Thymeleaf、Bootstrap、PostgreSQL。

## 啟動

預設使用 H2 檔案資料庫,不需要安裝資料庫或 Docker。資料存在專案的 `data/` 資料夾。

**IntelliJ**:開啟專案資料夾,執行 `LedgerApplication`(旁邊的綠色三角形)。

**命令列**(需設定 `JAVA_HOME`,JDK 21 以上):

```bash
./mvnw spring-boot:run   # Windows PowerShell 用 .\mvnw.cmd
```

開啟 http://localhost:8080 。

### 改用 PostgreSQL(需要 Docker Desktop)

```bash
docker compose up -d
./mvnw spring-boot:run -Dspring-boot.run.profiles=postgres
```

IntelliJ 內則在執行設定的 Active profiles 欄位填入 `postgres`。

## 測試

```bash
./mvnw test
```

測試使用 H2 記憶體資料庫,不需要 Docker。
