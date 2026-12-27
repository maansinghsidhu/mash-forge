# MashForge (`com.northfield.mashforge`)

**MashForge** は、Android向けにKotlinとJetpack Composeでネイティブ構築された、プロフェッショナルでオフラインファーストなホームブリュー水質化学、糖化温度、および屈折計ABV計算の専門ラボです。

## 🧪 主な機能

- **オールグレイン水質化学＆塩類ソルバー**: パーマー＆モシャーの方程式 (`RA = Alkalinity_CaCO3 - (Ca/3.5 + Mg/7.0)`) を使用して残余アルカリ度 (RA) を計算し、モルトビールのロビボンド酸度からマッシュpHを予測し、カルシウム、マグネシウム、ナトリウム、塩化物、硫酸塩、重炭酸塩のイオン比率を調整します。
- **塩類・酸の添加**: 石膏 ($\text{CaSO}_4$)、塩化カルシウム ($\text{CaCl}_2$)、エプソム塩 ($\text{MgSO}_4$)、乳酸 (88%)、リン酸を正確に投与し、ターゲットとなるバートン、ピルスナー、ミュンヘンのプロファイルを実現します。
- **ストライク温度計算機**: 熱容量補正を備えた正確なパーマー麦芽温度と水量計算。
- **ティンセスIBU＆モーリーSRM推計**: ライブのホップ利用率とパイントグラスのカラーグラデーションプレビュー。
- **ショーン・テリル屈折計ABV計算機**: 発酵後の屈折計Brix値に対する正確な3次多項式麦汁補正方程式により、アルコール干渉エラーなしで正確な最終比重 (FG) とアルコール度数 (ABV) を算出。
- **Jetpack Glanceウィジェット＆タイマー**: ホーム画面用ウィジェットと、マッシュレストおよびホップ添加のカウントダウン付きフォアグラウンド通知。
- **オプションのPro同期**: セキュアなCloud Firestoreマルチデバイス醸造ログバックアップおよびFirebase AI Logic写真レシート・水質レポートパーサー。

---

## 📐 純粋なKotlinドメイン数式

MashForgeには、醸造計算のための堅牢な純粋なKotlinドメインモデルが組み込まれています:
1. **パーマー残余アルカリ度**: $\text{RA} = \text{Alkalinity} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **ショーン・テリル屈折計補正**: 発酵麦汁のBrix値からFGとABVを決定するための3次多項式補正。
3. **ティンセスホップ利用率**: $\text{Utilization} = 1.65 \times 0.000125^{\text{BoilMin}} \times \frac{1 - e^{-0.04 \times \text{Minutes}}}{4.15} \times \text{GravityFactor}$

---

## 🔒 プライバシーポリシー

MashForgeは、厳格なプライバシーファーストアーキテクチャで構築されています。すべての水質計算、レシピ、醸造ログは、デバイス上で完全にオフラインで実行されます。オプションのクラウド同期が有効な場合、データはテナントスコープのFirebaseアカウントの下で安全に保存されます。

詳細については、[Northfield Software Ltd プライバシーポリシー](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge)をお読みください。

---

## 🚀 ビルド＆テストコマンド

```bash
# JVM単体テストの実行
./gradlew testDebugUnitTest

# FOSSデバッグAPKのビルド
./gradlew assembleFossDebug
```
