# MashForge (`com.northfield.mashforge`)

O **MashForge** é o laboratório profissional definitivo e 100% offline de química da água de brassagem caseira, temperatura de brassagem e cálculo de ABV por refratômetro para cervejeiros artesanais e entusiastas all-grain, desenvolvido de forma nativa para Android em Kotlin e Jetpack Compose.

## 🧪 Principais Recursos

- **Química da Água All-Grain e Solucionador de Sais**: Calcula a alcalinidade residual (AR) usando as fórmulas de Palmer e Mosher ($\text{AR} = \text{Alcalinidade}_{\text{CaCO}_3} - (\text{Ca}/3.5 + \text{Mg}/7.0)$), predice o pH da mostragem a partir da acidez Lovibond dos maltes e equilibra os íons de cálcio, magnésio, sódio, cloreto, sulfato e bicarbonato.
- **Adição de Sais e Ácidos**: Dose gesso ($\text{CaSO}_4$), cloreto de cálcio ($\text{CaCl}_2$), sal de Epsom ($\text{MgSO}_4$), ácido lático (88%) e ácido fosfórico para atingir perfis alvo Burton, Pilsen ou Munique.
- **Calculadora de Temperatura de Infusão**: Cálculos precisos de temperatura do grão e volume de água de Palmer com correção de massa térmica.
- **Estimador de IBU Tinseth e SRM Morey**: Utilização de lúpulo em tempo real e visualização de gradiente de cor em copo pint.
- **Calculadora ABV por Refratômetro de Sean Terrill**: Equação polinomial cúbica exata de correção de mosto para leituras Brix de refratômetro fermentado, calculando a densidade final (FG) exata e o teor alcoólico (ABV) sem erros de interferência de álcool.
- **Widget Jetpack Glance e Temporizadores**: Widgets de tela inicial e notificações persistentes com contagem regressiva para pausas de mostragem e adições de lúpulo.
- **Sincronização Pro Opcional**: Backup seguro em Cloud Firestore para registros de lotes em múltiplos dispositivos e analisador de relatórios de água por Firebase AI Logic.

---

## 📐 Fórmulas de Domínio em Kotlin Puro

O MashForge incorpora modelos de robustos em Kotlin puro para cálculos cervejeiros:
1. **Alcalinidade Residual de Palmer**: $\text{AR} = \text{Alcalinidade} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Correção de Refratômetro de Sean Terrill**: Correção polinomial cúbica para Brix de mosto fermentado para determinar FG e ABV.
3. **Utilização de Lúpulo de Tinseth**: $\text{Utilização} = 1.65 \times 0.000125^{\text{MinFervura}} \times \frac{1 - e^{-0.04 \times \text{Minutos}}}{4.15} \times \text{FatorGravidade}$

---

## 🔒 Política de Privacidade

O MashForge é construído com uma arquitetura estrita focada em privacidade. Todos os cálculos de água, receitas e registros de lotes rodam 100% offline no dispositivo. Quando a sincronização opcional em nuvem é ativada, os dados são armazenados com segurança sob sua conta tenant-scoped do Firebase.

Leia a [Política de Privacidade da Northfield Software Ltd](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Comandos de Build e Teste

```bash
# Executar testes unitários JVM
./gradlew testDebugUnitTest

# Compilar APK FOSS debug
./gradlew assembleFossDebug
```
