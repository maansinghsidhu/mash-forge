# 隐私政策 — MashForge

**生效日期：** 2026 年 12 月 27 日
**软件包：** `com.northfield.mashforge`
**开发者：** Northfield Software LTD (Maani Singh)
**注册地址：** 89 Queens Head Road, Birmingham, UK
**支持与隐私联络邮箱：** `maanindersinghsidhu@gmail.com`

---

## 1. 离线优先架构与零追踪保证

MashForge 的设计确保了每一项核心功能（水质化学、投料水温、煮沸苦味/颜色、折光仪 ABV、配方及计时器）均**100%离线运行**，无账号墙、无第三方广告 SDK、无行为分析或崩溃追踪 SDK。

## 2. 存储在您设备本地的数据

所有的配方、自定义市政水质配置文件、批次日志、单位偏好以及活跃的酿造日计时器状态均存储在您设备由操作系统加密的应用存储空间内（`Room` SQLite 数据库和 `DataStore` 首选项）。除非您明确选择启用云同步，否则卸载应用或清除应用存储将永久移除本地数据。

## 3. 您可控的可选功能

- **可选 Google 登录与 Cloud Firestore 同步 (Pro)：** 如果您选择通过 Google Credential Manager 登录，身份验证将限定于 MashForge 独立的 Identity Platform 租户中，并严格存储在我们的指定 Cloud Firestore 数据库（`mash-forge`）中您的用户 ID (`uid`) 下，以便在您的多台设备之间备份和同步配方。您随时可以在**实验室设置与云同步**中退出登录，或通过 `maanindersinghsidhu@gmail.com` 请求删除云端记录。
- **可选 AI 水质报告与麦芽扫描仪 (Pro)：** 当您在 AI 水质报告扫描仪中显式提交粘贴的文本或选择照片时，该有效载荷将通过 Firebase AI Logic (`gemini-2.5-flash`) 瞬时发送，仅用于返回结构化的离子和麦芽数据。MashForge 不会出于 Google Cloud API 条款之外的模型训练目的售卖或保留所提交的照片。
- **Google Play 计费：** 订阅和终身 Pro 权益直接由 Google Play 计费库 v8 处理。MashForge 绝不会访问或存储原始支付卡详细信息。
- **权限：** 仅请求 `POST_NOTIFICATIONS`（在启动酿造计时器时 Android 13+ 的可选运行时提示），以确保活跃的糖化休息和酒花倒计时在酿造过程中保持可见。

## 4. 数据删除与联系方式

若要导出、查阅或删除您的可选云同步酿造数据，请发送电子邮件至 `maanindersinghsidhu@gmail.com`，并附上您的 Google 账号邮箱或登录用户标识符。
