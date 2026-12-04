# 技術名詞學習清單

AI 實作完成後,依此順序讀程式碼並對照學習。

| 順序 | 主題 | 一句話 | 對應位置 |
|---|---|---|---|
| 1 | 多型與策略模式 | 三種 Split Rule 用同一介面、不同實作 | issue 04 |
| 2 | JUnit 5 / Mockito | 自動檢查計算是否正確 | 各 issue 的測試 |
| 3 | Entity 與 Spring Data JPA | Java 類對應資料庫表格 | issue 03, 05, 06 |
| 4 | Service 層 | 業務邏輯放這裡 | issue 06, 07, 08 |
| 5 | Controller 與 Thymeleaf | 處理網頁請求、產生 HTML | 頁面相關 |
| 6 | Spring Security | 登入、密碼加密、權限 | issue 02 |
| 7 | `@Scheduled` | 定時任務 | issue 09 |
| 8 | Maven 與 Docker Compose | 建置與一鍵啟動 | issue 01 |

面試常見問題:Controller / Service / Repository 為何分層?Balance 為何不存欄位(ADR 0002)?密碼如何儲存?
