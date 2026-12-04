# 個人記帳與分帳

一個類似 Splitwise 的網頁應用:使用者記錄個人收支,並在群組中與他人分攤共同支出,包含定期的固定支出(如房租)。

## Language

**User**:
註冊並登入系統的人,擁有自己的個人帳目。
_Avoid_: Account, member(群組內請用 Member)

**Group**:
一群 User 共享帳目的單位,成員之間互相分攤支出與結算。
_Avoid_: Team, room

**Member**:
隸屬於某個 Group 的 User。
_Avoid_: Participant

**Invite Code**:
讓 User 加入某個 Group 的一次性代碼。
_Avoid_: Invitation link

**Household Group**:
帶有 Recurring Expense 的 Group,用於家庭或室友的固定共同支出。
_Avoid_: Family account, 家庭帳(程式碼中)

## 支出與分攤

**Personal Entry**:
User 自己的一筆收入或支出,不涉及他人。
_Avoid_: Transaction, record

**Category**:
User 自訂的 Personal Entry 分類。
_Avoid_: Tag, label

**Shared Expense**:
Group 內由一位 Member 先付款、由所選 Members 分攤的一筆支出。
_Avoid_: Bill, group transaction

**Payer**:
實際為 Shared Expense 先墊錢的 Member。
_Avoid_: Creditor, owner

**Participant Selection**:
一筆 Shared Expense 所選擇要分攤的 Members,不必是全體。
_Avoid_: Split list

**Split Rule**:
決定 Shared Expense 如何分給各 Participant 的規則,共三種:平均、指定金額、百分比。
_Avoid_: Split mode, strategy

**Share**:
某位 Participant 在一筆 Shared Expense 中應分攤的金額。
_Avoid_: Portion, owed amount

**Balance**:
一位 Member 在 Group 內相對另一位 Member 淨欠或被欠的金額。
_Avoid_: Debt, IOU

**Settlement**:
一位 Member 付錢給另一位 Member 以沖銷 Balance 的還款紀錄。
_Avoid_: Payment, repayment

## 固定支出

**Recurring Expense**:
Household Group 內設定的固定支出範本,含週期、金額、Payer 與 Split Rule,到期時自動產生 Shared Expense。
_Avoid_: Subscription, scheduled payment, 固定支出(程式碼中)

## 個人報表

**Monthly Report**:
某位 User 當月按 Category 加總的報表,同時包含其 Personal Entry 與其在 Shared Expense 中的 Share。
_Avoid_: Statement, summary

## 貨幣

金額一律為新台幣整數元(TWD),不做匯率換算。
