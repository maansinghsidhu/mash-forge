# MashForge (`com.northfield.mashforge`)

**MashForge** es el laboratorio profesional definitivo y 100% offline de química del agua de elaboración casera, temperatura de empaste y cálculo de ABV por refractómetro para cerveceros artesanales y entusiastas all-grain, desarrollado de forma nativa para Android en Kotlin y Jetpack Compose.

## 🧪 Características Principales

- **Química del Agua All-Grain y Solucionador de Sales**: Calcula la alcalinidad residual (AR) usando las fórmulas de Palmer y Mosher ($\text{AR} = \text{Alcalinidad}_{\text{CaCO}_3} - (\text{Ca}/3.5 + \text{Mg}/7.0)$), predice el pH del macerado a partir de la acidez Lovibond de las maltas y equilibra los iones de calcio, magnesio, sodio, cloruro, sulfato y bicarbonato.
- **Adición de Sales y Ácidos**: Dosifica yeso ($\text{CaSO}_4$), cloruro de calcio ($\text{CaCl}_2$), sal de Epsom ($\text{MgSO}_4$), ácido láctico (88%) y ácido fosfórico para alcanzar perfiles objetivo Burton, Pilsen o Múnich.
- **Calculadora de Temperatura de Empaste**: Cálculos precisos de temperatura del grano y volumen de agua de Palmer con corrección de masa térmica.
- **Estimador de IBU Tinseth y SRM Morey**: Utilización de lúpulo en vivo y vista previa del gradiente de color en vaso de pinta.
- **Calculadora ABV por Refractómetro de Sean Terrill**: Ecuación polinómica cúbica exacta de corrección de vierte para lecturas Brix de refractómetro fermentado, calculando la densidad final (FG) exacta y el alcohol por volumen (ABV) sin errores por interferencia de alcohol.
- **Widget Jetpack Glance y Temporizadores**: Widgets de pantalla de inicio y notificaciones persistentes con cuenta regresiva para descansos de maceración y adiciones de lúpulo.
- **Sincronización Pro Opcional**: Copia de seguridad segura en Cloud Firestore para registros de lotes en múltiples dispositivos y analizador de reportes de agua mediante Firebase AI Logic.

---

## 📐 Fórmulas de Dominio en Kotlin Puro

MashForge integra modelos de dominio robustos en Kotlin puro para cálculos cerveceros:
1. **Alcalinidad Residual de Palmer**: $\text{AR} = \text{Alcalinidad} - \left(\frac{\text{Ca}}{3.5} + \frac{\text{Mg}}{7.0}\right)$
2. **Corrección de Refractómetro de Sean Terrill**: Corrección polinómica cúbica para Brix de vierte fermentado para determinar FG y ABV.
3. **Utilización de Lúpulo de Tinseth**: $\text{Utilización} = 1.65 \times 0.000125^{\text{MinHervor}} \times \frac{1 - e^{-0.04 \times \text{Minutos}}}{4.15} \times \text{FactorGravedad}$

---

## 🔒 Política de Privacidad

MashForge está construido con una arquitectura estricta de privacidad. Todos los cálculos de agua, recetas y registros de lotes se ejecutan 100% offline en el dispositivo. Cuando la sincronización en la nube opcional está habilitada, los datos se almacenan de forma segura bajo tu cuenta de Firebase tenant-scoped.

Lee la [Política de Privacidad de Northfield Software Ltd](https://maansinghsidhu.github.io/northfield-software-ltd/privacy-policy.html#mash-forge).

---

## 🚀 Comandos de Compilación y Pruebas

```bash
# Ejecutar pruebas unitarias JVM
./gradlew testDebugUnitTest

# Ensamblar APK FOSS debug
./gradlew assembleFossDebug
```
