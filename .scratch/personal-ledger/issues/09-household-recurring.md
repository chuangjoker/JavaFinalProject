Status: resolved
Blocked by: 06

# Household Group 與 Recurring Expense

Group 可設為 Household Group,並設定 Recurring Expense(每月某日、金額、Payer、Split Rule)。每日排程(`@Scheduled`)產生到期的 Shared Expense,並補上漏掉的月份。

## Acceptance
- 頁面 6 完成。
- 應用停機數月後重啟,會補齊漏掉的月份且不重複產生。
- 補帳邏輯有單元測試。
