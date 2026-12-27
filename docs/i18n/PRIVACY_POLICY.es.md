# Política de Privacidad — MashForge

**Fecha de Vigencia:** 27 de diciembre de 2026
**Paquete:** `com.northfield.mashforge`
**Desarrollador:** Northfield Software LTD (Maani Singh)
**Dirección Registrada:** 89 Queens Head Road, Birmingham, Reino Unido
**Contacto de Soporte y Privacidad:** `maanindersinghsidhu@gmail.com`

---

## 1. Arquitectura 100% Offline y Garantía Sin Rastreo

MashForge está diseñado para que cada función principal de química del agua, temperatura de empaste, amargor y color de hervor, ABV por refractómetro, recetas y temporizadores funcione **100% offline** sin muros de registro, sin SDKs de publicidad de terceros y sin SDKs de análisis de comportamiento o seguimiento de fallos.

## 2. Datos Almacenados Localmente en tu Dispositivo

Todas las recetas, perfiles de agua municipal personalizados, registros de lotes, preferencias de unidades y estado activo del temporizador de día de elaboración se almacenan localmente en tu dispositivo dentro del almacenamiento cifrado del sistema operativo (base de datos SQLite `Room` y preferencias `DataStore`). Desinstalar la aplicación o borrar el almacenamiento elimina permanentemente los datos locales a menos que decidas habilitar la Sincronización en la Nube.

## 3. Funciones Opcionales bajo tu Control

- **Inicio de sesión opcional con Google y Sincronización en Cloud Firestore (Pro):** Si decides iniciar sesión con Google Credential Manager, la autenticación se limita al tenant aislado de Identity Platform de MashForge y se almacena en nuestra base de datos Cloud Firestore (`mash-forge`) estrictamente bajo tu ID de usuario (`uid`) para respaldar y sincronizar tus recetas entre tus dispositivos. Puedes cerrar sesión en cualquier momento en **Ajustes y Sincronización** o solicitar la eliminación de registros en la nube mediante `maanindersinghsidhu@gmail.com`.
- **Escáner IA opcional de Agua y Maltas (Pro):** Cuando envías explícitamente texto de reporte pegado o seleccionas una imagen en el escáner de agua, ese contenido se envía transitoriamente a través de Firebase AI Logic (`gemini-2.5-flash`) únicamente para devolver datos estructurados de iones y granos. MashForge no vende ni retiene fotos enviadas para entrenamiento de modelos fuera de los términos de la API de Google Cloud.
- **Google Play Billing:** Las suscripciones y los entitlements Pro de por vida son procesados directamente por la biblioteca Google Play Billing Library v8. MashForge nunca accede ni almacena detalles de tarjetas de pago.
- **Permisos:** Solo se solicita `POST_NOTIFICATIONS` (aviso opcional en Android 13+ al iniciar un temporizador de elaboración) para mantener visibles los descansos de maceración y cuentas regresivas de lúpulo mientras elaboras.

## 4. Eliminación de Datos y Contacto

Para exportar, revisar o eliminar tus datos de elaboración sincronizados en la nube, envía un correo a `maanindersinghsidhu@gmail.com` con el correo de tu cuenta de Google o el identificador de usuario con sesión iniciada.
