# Tabla Periódica Interactiva (Android 15–17)

**Autor:** Alejandro Montejo de Luna · **Licencia:** [MIT](LICENSE) (`© 2026 Alejandro Montejo de Luna`) · **Descargar APK:** [v1.0.0 Release (`2,77 MB`)](https://github.com/alexmontejodeluna/tabla-periodica-android/releases/tag/v1.0.0)

![Tabla Periódica Showcase — Android 15–17](assets/tabla_periodica_showcase.png)

Aplicación Android nativa en español inspirada en [Ptable (`#Propiedades`)](https://ptable.com/?lang=es#Propiedades), construida con **Kotlin**, **Jetpack Compose** y **Material 3 Expressive**, funcionando **100 % offline** con datos científicos reales de los **118 elementos IUPAC**.

> **Descarga directa:** [TablaPeriodica-v1.0.0-release.apk](https://github.com/alexmontejodeluna/tabla-periodica-android/releases/tag/v1.0.0) (`2,77 MB`, R8 + Baseline Profile, SHA-256 `D701B4F982C67E6F57BEFC28E634783D2BB2601F77F6FD98597A925D156A3752`, firmada v3 por `CN=Alejandro Montejo de Luna, O=Alejandro Montejo de Luna, C=ES`).

> **Sin `WebView`, sin datos inventados y sin bloqueos de orientación:** todos los valores ausentes, no medidos o teóricamente desconocidos se almacenan como `null` y se muestran honestamente como `N/A`.

---

## Arquitectura y estructura del proyecto

Flujo de datos unidireccional (MVI / MVVM) con `ViewModel`, `StateFlow`, `SavedStateHandle` y modelos `@Immutable` para renderizado fluido a 120 Hz:

```text
tabla-periodica-android/
├── gradle/
│   ├── libs.versions.toml               # Version Catalog (AGP 9.5.3, Compose BOM 2026.12.00, M3 1.5.0, AppFunctions 1.0.0)
│   └── wrapper/gradle-wrapper.properties # Gradle 9.6.0
├── scripts/
│   └── build_dataset.py                 # Generador reproducible del dataset científico offline
└── app/src/
    ├── main/
    │   ├── AndroidManifest.xml          # Edge-to-Edge, resizeableActivity, Predictive Back, servicio AppFunctions
    │   ├── assets/elements_es.json      # 118 elementos IUPAC reales en español (~304 KB)
    │   └── java/es/tablaperiodica/app/
    │       ├── MainActivity.kt          # Edge-to-Edge + ciclo de vida Handoff (API 37+)
    │       ├── TablaPeriodicaApp.kt     # Contenedor ligero manual de dependencias
    │       ├── domain/                  # Kotlin puro: modelos, conversores, estado físico, heatmap, búsqueda, layout 18/32
    │       ├── data/                    # DTO kotlinx.serialization, mapper y AssetElementRepository
    │       ├── platform/
    │       │   ├── PlatformCapabilities.kt
    │       │   ├── appfunctions/        # Android 16+ (API 36): @AppFunctionDeclaration + @AppFunctionServiceEntryPoint
    │       │   └── handoff/             # Android 17+ (API 37): HandoffController + Android17HandoffController / NoOp
    │       └── ui/
    │           ├── theme/               # MaterialExpressiveTheme + MotionScheme.expressive() + daltonismo Okabe-Ito/Viridis
    │           ├── state/               # PeriodicTableUiState, PeriodicTableIntent, PeriodicTableViewModel
    │           ├── components/          # TopBar, búsqueda, leyenda, controles, canvas zoom/pan, detalle, comparativa, fuentes
    │           └── screen/              # PeriodicTableScreen adaptativa (WindowSizeClass)
    └── test/java/es/tablaperiodica/app/ # 7 suites JUnit (dominio, integridad del JSON, degradación API, ViewModel)
```

---

## Fuentes científicas del dataset offline (`elements_es.json`)

El archivo `app/src/main/assets/elements_es.json` se genera de forma reproducible mediante `python scripts/build_dataset.py` combinando únicamente fuentes abiertas y citables:

1. **`lmmentel/mendeleev-data` (MIT)** — compila IUPAC CIAAW, NIST ASD y CRC Handbook (masa atómica, periodo/grupo/bloque, densidad, Pauling, afinidad electrónica, energías de ionización NIST hasta el nivel 103 en Lr, puntos de fusión/ebullición filtrando transiciones sólido-sólido `is_transition == 1`, conductividad térmica, calores, oxidación y año de descubrimiento).
2. **`Bowserinator/Periodic-Table-JSON` (CC-BY-SA 3.0)** — capas electrónicas y verificación cruzada de puntos de fusión/ebullición y afinidades electrónicas estándar (evitando resonancias de dispersión extremas de He/Ar).
3. **Wikipedia Open Scientific Data Pages (CC-BY-SA 4.0)** — dureza (Brinell, Mohs, Vickers), módulos elásticos (Young, volumétrico, cizalladura), resistividad eléctrica convertida a conductividad (`S/m`), radios atómicos (calculado/empírico/covalente/van der Waals) y abundancias (universo, sistema solar, corteza, océanos y cuerpo humano).
4. **Anders & Grevesse (1989) + Ahrens (`Y2`)** — abundancia en meteoritos (condritas CI) estimada únicamente para elementos no volátiles anclados a `Si = 10.64 %` en masa (los volátiles y sintéticos permanecen en `null` / `N/A`).
5. **IUPAC / RSEQ / Wikipedia en español** — nomenclatura oficial de los 118 elementos y enlaces `es.wikipedia.org` resueltos vía API de `langlinks`.

---

## Nota sobre APIs de Android 16 y Android 17

- **AppFunctions (`androidx.appfunctions:1.0.0` estable, API 36+):** en la versión estable `1.0.0`, la anotación preliminar `@AppFunction` de las alphas se consolidó como **`@AppFunctionDeclaration(isDescribedByKDoc = true)`** dentro de una clase abstracta que extiende `AppFunctionService` anotada con **`@AppFunctionServiceEntryPoint`** (`BaseTablaPeriodicaAppFunctionService`). KSP genera automáticamente la clase concreta `TablaPeriodicaAppFunctionService` y `assets/tabla_periodica_appfunctions.xml`.
  - Funciones expuestas: `consultarPropiedadesElemento`, `listarElementosPorEstado` y `compararElementos`.
- **Handoff ("Continue On", API 37+):** encapsulado tras la interfaz `HandoffController` y `HandoffControllerFactory.create(sdkInt)`. En API 35/36 se usa `NoOpHandoffController`; en API 37+ se activa `Android17HandoffController` usando `HandoffActivityParams`, `setHandoffEnabled(true, params)`, `onHandoffActivityDataRequested` y `HandoffActivityData.Builder`. Incluye URI web de respaldo a Ptable en español.
- **AGP 9.x Built-in Kotlin:** no se aplica el plugin obsoleto `org.jetbrains.kotlin.android` en los archivos Gradle para evitar conflictos de extensión.

---

## Pasos de ejecución

### Requisitos
- **Android Studio Meerkat (2024.3.1) o superior** con soporte para SDK 37.
- **JDK 17+** y **Android SDK 37.2** (`compileSdk` minorApiLevel 2 requerido por Compose BOM `2026.12.00`; `targetSdk = 37`, `minSdk = 35`).
- **Opcional:** Python 3.10+ si deseas regenerar `elements_es.json` con `python scripts/build_dataset.py`.

### Compilar y ejecutar pruebas
El proyecto ya incluye el **Gradle Wrapper oficial 9.6.0** (`gradlew`, `gradlew.bat`, `gradle/wrapper/gradle-wrapper.jar`) y la APK debug compilada `TablaPeriodica-v1.0.0-debug.apk`.

```bash
# Regenerar dataset científico (opcional)
python scripts/build_dataset.py

# Ejecutar pruebas unitarias JVM (7 suites)
./gradlew testDebugUnitTest

# Compilar APK debug
./gradlew assembleDebug
```

---

## Matriz de pruebas por API (35 / 36 / 37)

| Característica | Android 15 (API 35) | Android 16 (API 36) | Android 17 (API 37) |
| :--- | :--- | :--- | :--- |
| Edge-to-Edge nativo | Activo | Activo | Activo |
| Material 3 Expressive (`MotionScheme.expressive()`) | Activo | Activo | Activo |
| Diseño adaptativo (`WindowSizeClass` + 18/32 col) | Activo | Activo | Obligatorio (sin locks) |
| Predictive Back (`PredictiveBackHandler`) | Activo (opt-in) | Obligatorio | Obligatorio |
| AppFunctions (`@AppFunctionDeclaration`) | **Inactivo** (guarda `SDK_INT >= 36`) | **Activo** | **Activo** |
| Handoff / Continue On (`setHandoffEnabled`) | **Inactivo** (`NoOpHandoffController`) | **Inactivo** (`NoOpHandoffController`) | **Activo** (`Android17HandoffController`) |
| App Bubbles / `MessageQueue` lock-free | N/A | N/A | Compatible (sin internas obsoletas) |

### Comprobaciones recomendadas en emulador / dispositivo
```bash
# En Android 16 (API 36+) o Android 17 (API 37+): verificar funciones indexadas
adb shell cmd app_function list-app-functions

# Comprobar apertura en pantalla compacta, mediana (plegable) y expandida (tablet >= 840 dp)
# y validar el cambio de BottomSheet -> Panel lateral persistente sin perder filtros ni temperatura.
```

---

## Siguientes fases (hoja de ruta)

1. **Pestaña `Electrones`:** diagrama interactivo de orbitales (`s`, `p`, `d`, `f`), regla de Aufbau, números cuánticos (`n`, `l`, `m`, `s`) y representación animada de capas de Bohr usando los datos de `shells` ya incluidos en `elements_es.json`.
2. **Pestaña `Isótopos`:** tabla offline de nuclidos (procedente de `mendeleev-data/data/json/isotopes.json`), abundancia isotópica natural, semivida y modos de desintegración.
3. **Pestaña `Compuestos`:** combinador estequiométrico offline y buscador de compuestos frecuentes con cálculo de masa molar y enlace a datos abiertos.
4. **Widget Jetpack Glance (opcional):** acceso rápido en pantalla de inicio con "Elemento del día", símbolo coloreado por serie y salto directo al panel de detalle.

---

## Autoría y firma digital

- **Autor:** **Alejandro Montejo de Luna** (`© 2026 Alejandro Montejo de Luna`).
- **Certificado de firma de la APK release:** `CN=Alejandro Montejo de Luna, O=Alejandro Montejo de Luna, C=ES` (PKCS12, RSA 2048, esquema APK Signature v3).
- **Licencia:** MIT ([LICENSE](LICENSE)).
