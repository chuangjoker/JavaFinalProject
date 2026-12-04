# 個人記帳與分帳

類似 Splitwise 的網頁應用:個人記帳、多人分帳、家庭固定支出。

術語見 [GLOSSARY.md](GLOSSARY.md),規格見 [.scratch/personal-ledger/spec.md](.scratch/personal-ledger/spec.md),決策見 [docs/adr/](docs/adr/)。

## 功能

- **個人記帳**:註冊登入、自訂分類、收入與支出紀錄、每月報表(含你在分帳中的份額)。
- **多人分帳**:建立群組、用邀請碼加入;分帳可選擇參與的人,支援平均分攤、指定金額、百分比三種方式;自動算出誰欠誰,並可記錄還款。
- **家庭帳**:家庭群組可設定每月固定支出(例如房租),到期自動產生分帳,停機漏掉的月份會補上。

金額一律是新台幣整數元。

## 技術

Java 21、Spring Boot 4.2、Maven、Spring Data JPA、Spring Security、Thymeleaf、Bootstrap、H2 / PostgreSQL。

## 啟動

預設使用 H2 檔案資料庫,不需要安裝資料庫或 Docker。資料存在專案的 `data/` 資料夾。

**IntelliJ**:開啟專案資料夾,執行 `LedgerApplication`(旁邊的綠色三角形)。

**命令列**(需設定 `JAVA_HOME`,JDK 21 以上):

```bash
./mvnw spring-boot:run   # Windows PowerShell 用 .\mvnw.cmd
```

開啟 http://localhost:8080 。

### 查看資料庫(開發用)

應用啟動後開 http://localhost:8080/h2-console ,填入:

- JDBC URL:`jdbc:h2:file:./data/ledger`
- User Name:`sa`,密碼留空

按 Connect 後,左側可看到 `USERS` 等資料表。H2 Console 只在預設的 H2 模式啟用,且只接受本機連線;使用 `postgres` profile 時會關閉。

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
