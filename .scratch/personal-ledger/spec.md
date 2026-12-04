# 個人記帳與分帳(Splitwise 類)規格

術語見 [GLOSSARY.md](../../GLOSSARY.md),決策見 [docs/adr/](../../docs/adr/)。

## 目標

12 天內完成可展示的作品集專案:個人記帳、多人分帳、家庭固定支出。

## 技術

Java 21、Spring Boot 4.x(Initializr 已不提供 3.x)、Maven、Spring Data JPA、Spring Security、Thymeleaf、Bootstrap、PostgreSQL(Docker Compose)、JUnit 5、Mockito。

## 功能需求

### 1. 個人記帳
- User 以 email 與密碼註冊、登入。
- 自訂 Category;新增、編輯、刪除 Personal Entry(收入或支出)。
- Monthly Report:當月按 Category 加總,包含 Personal Entry 與該 User 在 Shared Expense 中的 Share。

### 2. 分帳
- User 建立 Group,以 Invite Code 邀請他人加入。
- 新增 Shared Expense:選擇 Payer、Participant Selection、Split Rule(平均、指定金額、百分比)。
- 平均分攤的餘數依序分給前幾位 Participant,總和必須等於原金額。
- 指定金額總和必須等於支出金額;百分比總和必須為 100%,否則不能儲存。
- 只有建立者或 Payer 可修改、刪除 Shared Expense。
- Balance 即時計算(ADR 0002)。
- Settlement:記錄 Member 之間的還款。

### 3. 家庭帳
- Household Group 可設定 Recurring Expense(每月某日、金額、Payer、Split Rule)。
- 以每日排程檢查並補上漏掉的月份,產生 Shared Expense。

### 4. 加分項(完成 1 到 3 後才做)
簡化債務、圖表、Swagger API 文件。

## 非功能需求
- 金額為 TWD 整數元,無匯率。
- Docker Compose 一鍵啟動;README 說明啟動方式與架構。
- 核心邏輯有單元測試(Split Rule、Balance、Recurring Expense 補帳),Controller 有基本整合測試。

## 頁面
1. 登入 / 註冊
2. 個人帳目列表、新增、編輯;分類管理
3. 月報表
4. 群組列表;建立或以邀請碼加入
5. 群組詳情:支出列表、新增分帳、Balance 總覽、新增 Settlement
6. Household Group 設定:Recurring Expense 列表與編輯

## 實作 issue
見 [issues/](./issues/),依編號順序。
