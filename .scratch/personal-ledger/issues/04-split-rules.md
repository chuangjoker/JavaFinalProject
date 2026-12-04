Status: resolved
Blocked by: 01

# Split Rule 領域邏輯(純 Java)

實作三種 Split Rule(平均、指定金額、百分比),輸入總金額與 Participant,輸出每人的 Share。不依賴 Spring 或資料庫。建議用 TDD。

## Acceptance
- 平均分攤餘數依序分給前幾位,Share 總和等於總金額(例:100 元分 3 人為 34、33、33)。
- 指定金額總和不等於總金額時拒絕。
- 百分比總和不是 100% 時拒絕。
- 以上都有單元測試。
