Status: resolved
Blocked by: 06

# Balance 與 Settlement

即時計算 Group 內 Member 之間的 Balance(ADR 0002),並可新增 Settlement 沖銷欠款。

## Acceptance
- Balance 由 Shared Expense 與 Settlement 即時算出,不存欄位。
- 修改或刪除 Shared Expense 後 Balance 正確更新。
- 頁面 5 的 Balance 總覽與 Settlement 表單完成。
- Balance 計算有單元測試,涵蓋多人、多筆、含 Settlement 的情境。
