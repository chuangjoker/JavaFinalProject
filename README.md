# 個人記帳與分帳

類似 Splitwise 的網頁應用:個人記帳、多人分帳、家庭固定支出。

術語見 [GLOSSARY.md](GLOSSARY.md),規格見 [.scratch/personal-ledger/spec.md](.scratch/personal-ledger/spec.md),決策見 [docs/adr/](docs/adr/)。

## 功能

- **個人記帳**:註冊登入、自訂分類、收入與支出紀錄、每月報表(含你在分帳中的份額)。
- **多人分帳**:建立群組、用邀請碼加入;分帳可選擇參與的人,支援平均分攤、指定金額、百分比三種方式;自動算出誰欠誰,並可記錄還款。
- **家庭帳**:家庭群組可設定每月固定支出(例如房租),到期自動產生分帳,停機漏掉的月份會補上。

金額一律是新台幣整數元。

登入頁有「記住我」:勾選後 14 天內關掉瀏覽器也不用重新登入。cookie 裡只有帳號與簽章,不含密碼。簽章用的金鑰預設是開發用的值,放到別的環境前請設定環境變數 `LEDGER_SECURITY_REMEMBER_ME_KEY` 為一段很長的隨機字串。

## 技術

Java 21、Spring Boot 4.2、Maven、Spring Data JPA、Spring Security、Thymeleaf、Bootstrap、H2。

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

按 Connect 後,左側可看到 `USERS` 等資料表。H2 Console 只在預設的 H2 模式啟用,且只接受本機連線。

### 示範模式(展示用)

預先建好示範資料,存在獨立的資料庫檔案,**不會動到你自己的 `data/ledger`**。示範資料有英文和中文兩種,各用自己的檔案:

| 指令 | 示範資料與介面 | 資料庫檔案 |
|---|---|---|
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=demo` | **英文**(群組 Road Trip、Our Home) | `data/demo-en` |
| `./mvnw spring-boot:run -Dspring-boot.run.profiles=demo-zh` | 繁體中文(群組 旅行團、我們的家) | `data/demo-zh` |

IntelliJ 內則在執行設定的 Active profiles 欄位填入 `demo` 或 `demo-zh`。想重置示範資料,停掉應用後刪除對應的資料庫檔案(`data/demo-en*` 或 `data/demo-zh*`)即可。同一時間只能啟動一個示範模式。

### 語言(中文 / English)

介面有繁體中文(預設)和英文兩種。每個頁面右上角都有「中文 | English」連結,選擇會記在瀏覽器的 cookie 裡,登入、登出後仍然保留。示範模式的資料是建立時就決定語言的,切換介面不會翻譯資料;使用者自己輸入的資料(分類、備註等)也不會被翻譯。

| 帳號 | 密碼 | 說明 |
|---|---|---|
| `alice@demo.com` | `demo12345` | 有個人帳目與月報表,是旅行團與家庭帳的成員 |
| `bob@demo.com` | `demo12345` | 旅行團與家庭帳的成員 |
| `carol@demo.com` | `demo12345` | 旅行團的成員 |

示範內容:

- **旅行團**:四筆分帳,涵蓋平均、指定金額、百分比三種方式,其中一筆 100 元分三人會有餘數(34 / 33 / 33),還有一筆還款。算出的結餘是 Bob 欠 Alice 733、Carol 欠 Alice 533、Bob 欠 Carol 500。
- **我們的家**(家庭帳):每月 5 日的房租與每月 15 日的網路費,開始日期在數個月前,已自動補出到期的月份。
- Alice 的個人帳目與當月、上月的月報表。

## 測試

```bash
./mvnw test
```

測試使用 H2 記憶體資料庫。
