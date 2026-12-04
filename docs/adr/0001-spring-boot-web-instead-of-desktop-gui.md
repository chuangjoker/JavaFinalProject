---
status: accepted
---

# 使用 Spring Boot 網頁應用,而非 JavaFX 桌面程式

專案目標是作為 Java 求職作品集,且需要多個 User 各自登入並共享 Group 帳目。Spring Boot(加 Thymeleaf 伺服器渲染)是 Java 後端職缺最常見的技術,也才能做到真正的多人登入;JavaFX 單機版無法做到多人分帳,且與就業市場關聯較低。

## Considered Options

- JavaFX 桌面 GUI:較簡單,但單機,沒有真正的多人分帳。
- Spring Boot 加 React 前後端分離:履歷更完整,但需額外學前端,12 天範圍過大。
