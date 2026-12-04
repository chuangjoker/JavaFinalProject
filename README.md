# 個人記帳與分帳

類似 Splitwise 的網頁應用:個人記帳、多人分帳、家庭固定支出。

術語見 [GLOSSARY.md](GLOSSARY.md),規格見 [.scratch/personal-ledger/spec.md](.scratch/personal-ledger/spec.md),決策見 [docs/adr/](docs/adr/)。

## 技術

Java 21、Spring Boot 4.2、Maven、Spring Data JPA、Thymeleaf、Bootstrap、PostgreSQL。

## 啟動

需要 JDK 21 以上(需設定 `JAVA_HOME`)與 Docker Desktop。

```bash
docker compose up -d     # 啟動 PostgreSQL
./mvnw spring-boot:run   # 啟動應用(Windows PowerShell 用 .\mvnw.cmd)
```

開啟 http://localhost:8080 。

## 測試

```bash
./mvnw test
```

測試使用 H2 記憶體資料庫,不需要 Docker。
