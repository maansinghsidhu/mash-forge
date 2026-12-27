# MashForge (`com.northfield.mashforge`)

**MashForge** 是一款专为 Android 平台使用 Kotlin 和 Jetpack Compose 原生构建的专业、离线优先（offline-first）的家酿水质化学、糖化温度与折光仪 ABV 计算实验室。

## 🧪 核心功能

- **全谷物水质化学与盐类计算器**：使用 Palmer & Mosher 方程（`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`）计算残余碱度 (RA)，根据麦芽 Lovibond 酸度预测糖化 pH，并精准平衡钙、镁、钠、氯、硫酸根和碳酸氢根离子比例。
- **矿物盐与酸添加**：精确添加石膏（$\text{CaSO}_4$）、氯化钙（$\text{CaCl}_2$）、泻盐（$\text{MgSO}_4$）、乳酸（88%）和磷酸，以匹配目标的伯顿、比尔森或慕尼黑水质配置文件。
- **投料水温计算器**：结合热质量修正的精确 Palmer 麦芽温度与用水量计算。
- **Tinseth 苦味度与 Morey 颜色估计器**：实时酒花利用率与品脱杯颜色渐变预览。
- **Sean Terrill 折光仪 ABV 计算器**：采用精确的立方多项式麦汁修正方程处理发酵后折光仪 Brix 读数，在消除酒精折射干扰的同时计算准确的发酵终点比重 (FG) 和酒精度 (ABV)。
- **Jetpack Glance 小部件与计时器**：主屏幕小部件与带有糖化休息及酒花添加倒计时通知的前台服务。
- **可选 Pro 云同步**：安全的 Cloud Firestore 多设备酿造日志备份，以及面向专业酿造者的 Firebase AI 逻辑照片收据与水质报告解析器。

---

## 📐 纯 Kotlin 领域数学公式

MashForge 内置了用于酿造计算的稳健纯 Kotlin 领域模型：
1. **Palmer 残余碱度**：$\text{RA} = \text{Alkalinity} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Sean Terrill 折光仪修正**：用于确定 FG 和 ABV 的发酵麦汁 Brix 立方多项式修正。
3. **Tinseth 酒花利用率**：$\text{Utilization} = 1.65 \times 0.000125^{\text{BoilMin}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{GravityFactor}$

---

## 🔒 隐私政策

MashForge 采用严格的隐私优先架构构建。所有的水质计算、配方和酿造日志均完全在设备本地离线运行。当启用可选的云同步时，数据将安全地存储在您受租户隔离的 Firebase 账号下。

阅读完整的 [Northfield Software Ltd 隐私政策](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge)。

---

## 🚀 构建与测试命令

```bash
# 运行 JVM 单元测试
./gradlew testDebugUnitTest

# 编译 FOSS 调试版 APK
./gradlew assembleFossDebug
```
