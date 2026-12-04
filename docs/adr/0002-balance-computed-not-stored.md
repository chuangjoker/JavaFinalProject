---
status: accepted
---

# Balance 即時從帳目計算,不另外儲存

Balance 每次都由所有 Shared Expense 的 Share 與 Settlement 即時算出,資料庫不存餘額欄位。這樣修改或刪除 Shared Expense 時不會出現餘額與帳目不一致的問題。代價是 Group 帳目很多時查詢會變慢;以期末專案的資料量可以接受,若日後需要,可再加快取。
