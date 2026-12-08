<p align="center">
  <img src="https://img.shields.io/badge/💧_AguardApp-Gestión_Hídrica-0ea5e9?style=for-the-badge&labelColor=0c4a6e" alt="AguardApp"/>
</p>

<h1 align="center">💧 AguardApp</h1>

<p align="center">
  <em>Sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna</em>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Kotlin-7F52FF?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin"/>
  <img src="https://img.shields.io/badge/Jetpack_Compose-4285F4?style=for-the-badge&logo=jetpackcompose&logoColor=white" alt="Jetpack Compose"/>
  <img src="https://img.shields.io/badge/Android-34A853?style=for-the-badge&logo=android&logoColor=white" alt="Android"/>
  <img src="https://img.shields.io/badge/Room-003B57?style=for-the-badge&logo=sqlite&logoColor=white" alt="Room"/>
  <img src="https://img.shields.io/badge/Koin-F5A623?style=for-the-badge&logo=koin&logoColor=white" alt="Koin"/>
</p>

<p align="center">
  <img src="https://img.shields.io/badge/Plataforma-Android_7.0+-34A853?style=flat-square&logo=android&logoColor=white" alt="Android 7.0+"/>
  <img src="https://img.shields.io/badge/Min_SDK-24-blue?style=flat-square" alt="Min SDK 24"/>
  <img src="https://img.shields.io/badge/Target_SDK-36-blue?style=flat-square" alt="Target SDK 36"/>
  <img src="https://img.shields.io/badge/Arquitectura-MVVM_+_DDD-purple?style=flat-square" alt="MVVM + DDD"/>
  <img src="https://img.shields.io/badge/Versión-1.0-orange?style=flat-square" alt="Versión 1.0"/>
</p>

---

## 👥 Integrantes del Proyecto

| # | Integrante | Código | Rol |
|:-:|---|---|---|
| 🔵 | **Mamani Cori, Cristhian Carlos** | `2023077282` | Jefe de Proyecto · Core y Reserva |
| 🟢 | **Jahuira Pilco, Dayan Elvis** | `2022075749` | Sector y Mapas |
| 🟠 | **Sierra Ruiz, Iker Alberto** | `2023077090` | Recibo e IA · Líder de Pruebas |
| 🟣 | **Llica Mamani, Jimmy Mijair** | `2023076789` | Retos, Reportes y Despliegue |

> **Universidad Privada de Tacna** · Facultad de Ingeniería · Escuela Profesional de Ingeniería de Sistemas  
> **Curso:** Soluciones Móviles I · **Docente:** Mag. Alberto Johnatan Flor Rodríguez

---

## ❗ Problemática

La ciudad de **Tacna** se abastece de agua potable bajo un esquema de **racionamiento por sectores**, con servicio solo durante algunas horas al día. Los hogares enfrentan:

| Problema | Impacto |
|---|---|
| 🔴 **Sin información clara** de cuándo llega el agua a su sector | Desabastecimiento imprevisto |
| 🔴 **Sin control** sobre cuánta reserva queda en el hogar | Desperdicio del recurso |
| 🔴 **Información oficial dispersa** y poco confiable | Mala planificación del consumo |
| 🔴 **Compra de agua de emergencia** a sobreprecio | Gasto innecesario |

```mermaid
flowchart TD
    A([Inicio]) --> B["El vecino escucha rumores<br/>del horario del agua"]
    B --> C{"¿Llegó el agua?"}
    C -- No --> D["Espera sin saber<br/>cuándo llegará"]
    D --> C
    C -- Sí --> E["Llena tanques y<br/>recipientes de golpe"]
    E --> F["Usa el agua sin<br/>controlar la reserva"]
    F --> G{"¿Se quedó sin agua?"}
    G -- Sí --> H["💸 Compra agua de<br/>emergencia a sobreprecio"]
    G -- No --> Z([Fin])
    H --> Z
```

---

## ✅ Solución

**AguardApp** es una aplicación Android que permite a los hogares de Tacna:

| Funcionalidad | Descripción |
|---|---|
| 📊 **Gestionar el depósito** | Saber cuántos litros quedan y hasta cuándo alcanza |
| 💧 **Registrar llenados** | Un toque cuando llega el agua (completo o a la mitad) |
| 📉 **Aprender el consumo** | Ajusta la proyección cuando el agua se acaba antes de lo previsto |
| ✂️ **Qué recortar** | Sugerencias de ahorro cuando el agua no alcanza hasta el próximo llenado |
| 🏅 **Ahorro** | Guardián del Agua. Misiones de consumo y reserva, una represa por hogar, historial offline y demostración. |
| 🗺️ **Mapa de cisternas** | Puntos de reparto de agua en Tacna sobre Google Maps, con su horario y estado leídos de Supabase (tabla `punto_cisterna`), la lista de los más cercanos a tu ubicación el aviso "Antes de que se acabe", que te dice a qué cisterna ir antes de quedarte sin agua, y los límites reales de los distritos |
| 📶 **Sensor IoT del tanque** | En Mi depósito, la tarjeta "Sensor del tanque" se conecta por Bluetooth clásico (serie) a un ESP32 con sensor ultrasónico, muestra los litros y la distancia medidos y permite calibrar el recipiente en tres puntos (vacío, 1 L y 2 L) |
| 🔔 **Avisos** | Alerta dentro de la app si el agua no alcanza, si queda menos del 20 % o si falta registrar un llenado |
| **Avisos EPS** | El módulo de Inicio muestra avisos de la provincia de Tacna con filtros por sector EPS, tipo y periodo. Incluye búsqueda por calle o asociación, guía de sectores y enlace a la publicación original. |
| 🧾 **Consulta integrada EPS (en validación)** | Vincula la cuenta, conserva la sesión cifrada y consulta el PDF del recibo mediante HTTP en la oficina virtual; extrae consumo, periodo y total con ML Kit dentro del teléfono. Validado con cuenta y recibo reales en el Samsung conectado. |
| 📡 **Datos del hogar locales** | El depósito se guarda en el teléfono; mapa, sensor, ranking opcional y consulta EPS requieren internet. La clave EPS se envía únicamente a su portal HTTP (sin cifrado en tránsito) y no se guarda |

---

## 📐 Factibilidad

Según el Informe de Factibilidad **(FD01, Versión 1.0)**, el proyecto es viable en todas las dimensiones:

| Dimensión | Estado | Detalle |
|---|:-:|---|
| 🔧 **Técnica** | ✅ | Equipo competente, tecnologías gratuitas, MVP operativo |
| 💰 **Económica** | ✅ | Inversión: S/ 17,720.00 · VAN positivo · TIR: 22.2% |
| ⚙️ **Operativa** | ✅ | Flujos simples, interfaz accesible |
| ⚖️ **Legal** | ✅ | Cumple Ley N.° 29733 de Protección de Datos Personales |
| 🌱 **Social y Ambiental** | ✅ | Fomenta el ahorro y consumo responsable del agua |

---

## 🎯 Visión y Misión

> ### 🔭 Visión
> Ser un referente en el desarrollo de soluciones móviles con **impacto social** en la región de Tacna, aplicando buenas prácticas de ingeniería de software para resolver problemas reales de la comunidad.

> ### 🚀 Misión
> Desarrollar aplicaciones móviles **accesibles y de calidad** que mejoren la vida de los ciudadanos; para este proyecto, ayudando a los hogares de Tacna a gestionar su reserva de agua durante el racionamiento.

---

## 🛠️ Stack Tecnológico

| Categoría | Tecnologías |
|---|---|
| **Lenguaje** | ![Kotlin](https://img.shields.io/badge/Kotlin-7F52FF?style=flat-square&logo=kotlin&logoColor=white) |
| **UI** | ![Jetpack Compose](https://img.shields.io/badge/Jetpack_Compose-4285F4?style=flat-square&logo=jetpackcompose&logoColor=white) ![Material 3](https://img.shields.io/badge/Material_3-757575?style=flat-square&logo=materialdesign&logoColor=white) · Jetpack Glance 1.1.1 (widget) · WorkManager 2.10.0 (notificaciones) |
| **Base de datos** | ![Room](https://img.shields.io/badge/Room_(SQLite)-003B57?style=flat-square&logo=sqlite&logoColor=white) |
| **Mapas** | ![Google Maps](https://img.shields.io/badge/Google_Maps_Compose-4285F4?style=flat-square&logo=googlemaps&logoColor=white) |
| **Red / HTML** | jsoup 1.24.1 · ![Retrofit](https://img.shields.io/badge/Retrofit-48B983?style=flat-square&logo=square&logoColor=white) Bluetooth clásico (serie RFCOMM) para el sensor del tanque |
| **DI** | ![Koin](https://img.shields.io/badge/Koin-F5A623?style=flat-square) |
| **API de cortes** | Python 3.11+, FastAPI, SQLite y lxml. Tesseract es opcional para avisos en imagen. |
| **Fechas** | ![kotlinx.datetime](https://img.shields.io/badge/kotlinx.datetime-7F52FF?style=flat-square) |
| **Arquitectura** | ![MVVM](https://img.shields.io/badge/MVVM-purple?style=flat-square) ![DDD](https://img.shields.io/badge/DDD-darkblue?style=flat-square) ![Clean Architecture](https://img.shields.io/badge/Clean_Architecture-teal?style=flat-square) |

---

## 📂 Estructura del Proyecto

```
AguardApp/
├── 📄 build.gradle.kts                    Configuración raíz de Gradle
├── 📄 settings.gradle.kts                 Módulos y repositorios
├── 📄 Readme.md                           ← Estás aquí
│
├── 📁 app/                                Módulo principal Android
│   ├── 📄 build.gradle.kts                Dependencias y plugins
│   ├── 📁 schemas/                        Esquemas exportados de Room
│   └── 📁 src/main/
│       ├── 📄 AndroidManifest.xml
│       ├── 📁 res/                        Recursos (iconos, strings, etc.)
│       └── 📁 java/com/example/aguardapp/
│           ├── 📄 AguardApplication.kt    Inicia la base de datos y Koin
│           ├── 📄 MainActivity.kt         Muestra la app
│           ├── 📄 App.kt                  Tema + navegación
│           │
│           ├── 📁 core/                   🔧 Infraestructura transversal
│           │   ├── 📁 data/               Usuario local (UUID) y DAO
│           │   ├── 📁 db/                 AguardAppDatabase (Room)
│           │   ├── 📁 di/                 Koin: base de datos, repositorios y ViewModels
│           │   ├── 📁 navigation/         Rutas, NavHost y cuadrícula de Inicio
│           │   ├── 📁 ui/theme/           Colores, tipografías y tema
│           │   └── 📁 util/               Reloj y UUID
│           │
│           └── 📁 feature/
│               ├── 📁 bienvenida/         Pantalla de entrada (solo el primer uso)
│               ├── 📁 deposito/           Depósito de agua del hogar (MVVM + DDD)
│               ├── 📁 cortes/             Notificaciones de interrupciones consultadas por Retrofit
│               ├── 📁 liga/               Liga del Agua: medición del consumo y puntaje del hogar, tendencia por regresión lineal
│               ├── 📁 mapa/               Mapa de puntos de cisterna, distritos y reportes de vecinos (Google Maps)
│               ├── 📁 sensor/             Sensor del tanque por Bluetooth clásico (conectar, calibrar, litros y distancia) y detector de fugas con el canal ThingSpeak del hogar
│               ├── 📁 ahorro/             Guardián del Agua, misiones, represa animada y persistencia Room
│               ├── 📁 eps/                Consulta del portal, sesión cifrada y OCR del PDF
│               ├── 📁 widget/             Widget 2x1 del nivel del tanque (Glance): domain · presentation
│               └── 📁 notificaciones/     Notificaciones fuera de la app (WorkManager): domain · data · presentation
│
├── 📁 backend/                            API de cortes, importadores y pruebas
│
├── 📁 iot/esp32/aguarda_tanque/           Código del ESP32 + HC-SR04 que envía la medición por Bluetooth serie
│
└── 📁 informes/                           📋 Documentación académica
    ├── 📄 FD01-Factibilidad.md
    ├── 📄 FD02-Vision.md
    ├── 📄 FD03-SRS.md
    ├── 📄 FD04-SAD.md
    └── 📄 FD05-Informe-Final.md
```

### Capas internas de cada Feature

Las features `deposito` y `mapa` siguen el patrón **MVVM + DDD** con estas capas (`bienvenida` solo tiene `presentation/`; `mapa` no tiene Room y su único caso de uso es `BuscarCisternasCercanas`):

| Capa | Contenido | Depende de |
|---|---|---|
| 📐 `domain/` | `model/`, `repository/` (interfaces), `usecase/` — Kotlin puro | Nada |
| 💾 `data/` | Implementaciones de repositorios, `local/` (Room), `mapper/` | `domain/` |
| 🖼️ `presentation/` | Por pantalla: `*Screen.kt` y `*ViewModel.kt` (con su `UiState`); `componentes/` con las piezas comunes | `domain/` |

---

## 🏗️ Diagrama C4 — Nivel de Contexto

```mermaid
C4Context
    title Sistema AguardApp — Diagrama de Contexto

    Person(user, "Vecino de Tacna", "Hogar que gestiona su reserva de agua durante el racionamiento")

    System(app, "AguardApp", "App Android que gestiona el depósito de agua del hogar")


    Rel(user, app, "Usa", "Android")

```

## 🏗️ Diagrama C4 — Nivel de Contenedores

```mermaid
C4Container
    title Sistema AguardApp — Diagrama de Contenedores

    Person(user, "Vecino de Tacna")
    Container(cortesApi, "API de avisos", "FastAPI", "Filtra avisos por tipo, sector y periodo")
    ContainerDb(cortesDb, "Registro de avisos", "SQLite", "Publicaciones y avisos de interrupción")
    System_Ext(fuentesCortes, "EPS Tacna, SUNASS, Meta y Radio Uno", "Comunicados, datos abiertos y RSS")
    Rel(cortesApi, cortesDb, "Consulta avisos")
    Rel(cortesApi, fuentesCortes, "Importa mediante un proceso independiente")

    Container_Boundary(mobile, "App Android") {
        Container(ui, "Presentation Layer", "Jetpack Compose", "Screens, ViewModels y UiStates con MVVM")
        Container(domain, "Domain Layer", "Kotlin puro", "Models, UseCases y Repositories (interfaces)")
        Container(data, "Data Layer", "Room", "Implementación de repositorios, DAOs y Entities")
        ContainerDb(roomdb, "Room Database", "SQLite", "Fuente de verdad local: perfil del hogar, llenados, novedades y plan de recortes (versión 3)")
        ContainerDb(ahorro, "Guardián del Agua", "Room", "Misiones y aportes por hogar y periodo")
    }


    Rel(user, ui, "Interactúa")
    Rel(ui, domain, "Usa UseCases")
    Rel(data, domain, "Implementa interfaces")
    Rel(data, roomdb, "Lee/Escribe")
    Rel(ui, ahorro, "Consulta misiones y registra aportes con GuardianRepository")
    Rel(ui, cortesApi, "Consulta avisos de la provincia de Tacna", "Retrofit, JSON")
```

## 🏗️ Diagrama C4 — Nivel de Componentes (Feature Depósito)

```mermaid
C4Component
    title Feature Depósito — Nivel de Componentes

    Container_Boundary(deposito, "feature/deposito") {
        Component(screen, "DepositoScreen", "Compose", "Pantalla principal del depósito")
        Component(vm, "DepositoViewModel", "MVVM", "Gestiona el estado de la UI del depósito")
        Component(uc_armar, "ArmarDeposito", "Domain", "Calcula nivel, consumo y agotamiento")
        Component(uc_deficit, "CalcularDeficit", "Domain", "Litros que faltarán antes del próximo llenado")
        Component(repo_if, "DepositoRepository", "Interface", "Contrato de acceso a datos del depósito")
        Component(repo_impl, "DepositoRepositoryImpl", "Data", "Implementación con Room")
        Component(dao, "DepositoDao", "Room", "Queries SQLite para perfil, llenados y novedades")
    }

    Rel(screen, vm, "Observa UiState")
    Rel(vm, repo_if, "Usa")
    Rel(repo_impl, uc_armar, "Invoca")
    Rel(vm, uc_deficit, "Invoca")
    Rel(repo_impl, repo_if, "Implementa")
    Rel(repo_impl, dao, "Lee/Escribe")
```

---

## 📊 Diagrama de Clases Principal

```mermaid
classDiagram
    class Usuario {
        id
        bienvenidaCompletada
    }
    class PerfilHogar {
        tipoReservorio
        capacidadLitros
        habitantes
    }
    class Deposito {
        nivelLitros
        consumoEstimado
        agotamientoProyectado
    }
    class EventoLlenado {
        fechaHora
        tipo
    }

    Usuario "1" -- "1" PerfilHogar
    PerfilHogar "1" -- "0..1" Deposito
    Deposito "1" -- "0..*" EventoLlenado
```

---

## 🔧 Requisitos Previos

| Requisito | Versión |
|---|---|
| Android Studio | Ladybug o superior |
| JDK | 17+ |
| Android SDK | API 24 (mínimo) — API 36 (target) |
| Dispositivo/Emulador | Android 7.0+ (API 24) |

## 🚀 Cómo Ejecutar

```bash
# 1. Clonar el repositorio
git clone https://github.com/tu-usuario/AguardApp.git

# 2. Abrir en Android Studio

# 3. Claves: ya están en el código, no hay que configurar nada.
#    Supabase (URL y clave anon)           -> feature/liga/data/remote/SupabaseApi.kt
#    Google Maps                           -> AndroidManifest.xml

# 4. Sincronizar Gradle y ejecutar
./gradlew :app:assembleDebug

# O simplemente presionar ▶️ Run en Android Studio
```

---

## 📶 Sensor del tanque por Bluetooth

**Conexiones ESP32 + HC-SR04:** TRIG → GPIO 25, ECHO → GPIO 27 mediante un divisor de voltaje (el HC-SR04 entrega 5 V y el ESP32 admite 3.3 V), GND → GND y VCC → 5 V.

1. Carga `iot/esp32/aguarda_tanque/aguarda_tanque.ino` en un ESP32 clásico con Bluetooth Classic (por ejemplo ESP32 DevKit V1; ESP32-C3 y S3 no lo admiten), seleccionando **ESP32 Dev Module** en Arduino IDE.
2. En la app, abre **Mi depósito → Sensor del tanque** y toca **1. Vincular Bluetooth** para vincular **Aguarda-Tanque** desde los ajustes del teléfono.
3. Toca **2. Conectar sensor** y acepta el permiso de dispositivos cercanos. La tarjeta muestra los litros (de 2.00 L) y la distancia medida.
4. Toca **Calibrar sensor** y sigue los tres pasos en orden: recipiente vacío, 1 L y 2 L. Se promedian 10 lecturas por paso; mantén el agua quieta. El ESP32 guarda la calibración aunque se apague.

**Protocolo (texto por línea):** la app envía `ESTADO`, `CAL,VACIO`, `CAL,1L`, `CAL,2L` y `CAL,BORRAR`; el ESP32 responde `DATOS,distancia_cm,litros` cada segundo (`-` sin calibrar), `PUNTOS,vacio,uno,dos`, `PROGRESO,punto,n`, `OK,mensaje` y `ERROR,mensaje`.

---

## 📋 Requerimientos Funcionales Principales

| ID | Requerimiento | Prioridad |
|---|---|:-:|
| RF-02 | Configurar el hogar | 🔴 Alta |
| RF-04 | Consultar el depósito (nivel y hasta cuándo alcanza) | 🔴 Alta |
| RF-05 | Calcular el déficit hasta el próximo llenado | 🔴 Alta |
| RF-08 | Operar sin conexión | 🔴 Alta |
| RF-12 | Registrar y consultar el progreso de ahorro | Media |
| RF-14 | Consultar avisos de agua y saneamiento de la provincia de Tacna | Media |

> 📄 Ver documentación completa en [`informes/FD03-SRS.md`](./informes/FD03-SRS.md)

---

## 📚 Documentación

| Documento | Descripción |
|---|---|
| [`FD01-Factibilidad.md`](./informes/FD01-Factibilidad.md) | Estudio de factibilidad técnica, económica y operativa |
| [`FD02-Vision.md`](./informes/FD02-Vision.md) | Documento de visión del proyecto |
| [`FD03-SRS.md`](./informes/FD03-SRS.md) | Especificación de Requerimientos de Software |
| [`FD04-SAD.md`](./informes/FD04-SAD.md) | Documento de Arquitectura de Software |
| [`FD05-Informe-Final.md`](./informes/FD05-Informe-Final.md) | Informe final del proyecto |

---

## 🧾 Consulta integrada de EPS Tacna — en validación

En **Inicio → Recibos EPS**, la tarjeta **Tu recibo desde EPS Tacna** ofrece:

1. **Vincular cuenta EPS**: ingresar el usuario y la clave impresos en el recibo. El conector lee el formulario y sus campos ocultos; envía las credenciales mediante HTTP únicamente al host exacto de la oficina virtual. La cuenta queda vinculada únicamente si la respuesta contiene evidencia de acceso y una cookie de sesión.
2. **Actualizar último recibo**: reutiliza la sesión, sigue enlaces directos del portal al PDF y extrae primero el texto digital con PDFBox Android y, si no basta, procesa hasta cuatro páginas con `PdfRenderer` y ML Kit, asociando etiquetas y cifras por posición. Guarda automáticamente mes facturado, consumo explícito en m³ y **total a pagar** (puede incluir deuda, no equivale al cargo del mes). No estima consumo a partir del importe o de las lecturas.
3. **Desvincular cuenta**: elimina la sesión de este teléfono y conserva el historial de recibos. No revoca la sesión en el servidor de EPS.

En **Recibos EPS → Evolución del consumo**, desliza el gráfico para recorrer todo el historial y alterna entre consumo (m³) y cargo del mes (S/). Toca un periodo para ver su detalle. Los meses sin recibo y los cargos ausentes se muestran como «Sin datos». El resumen compara el último consumo registrado con el promedio de los meses anteriores que tienen recibo. Desde la tarjeta del último recibo se puede definir, editar o quitar una meta mensual en m³ tomando como referencia el promedio histórico. La meta se guarda en el teléfono, aparece como línea discontinua y se compara con el consumo de cada recibo. La tarjeta principal reúne el total a pagar y el progreso de la meta. **Descargar PDF** obtiene el último documento original de EPS y abre el selector de Android para elegir nombre y ubicación. **Ver PDF** abre ese mismo documento dentro de la app, con navegación por página y zoom. Si la sesión caduca, la acción se reanuda al vincular la cuenta. El historial presenta filas desplegables con el consumo, el total y el detalle disponible por periodo. El gráfico abarca todo el historial y muestra el valor de consumo o el cargo del mes sobre cada barra. Se puede elegir una foto de la galería o tomarla con la cámara del sistema. Ambas opciones usan la revisión del recibo y la captura temporal se elimina tras procesarla o cancelarla.

La contraseña no se persiste ni se añade a logs. Las cookies y el usuario se cifran con AES/GCM y una clave de Android Keystore, en `noBackupFilesDir/eps-sesion.enc`. El PDF se procesa en caché privada y se elimina al terminar o fallar. No se envía el documento a una IA externa. Un error conserva el recibo guardado; una sesión vencida abre el formulario para vincular de nuevo. Los datos EPS se reflejan en la tarjeta de recibo existente y en la referencia de consumo de la Liga. El origen EPS cuenta como verificado si el recibo sigue vigente, sin afirmar que exista una firma digital validada.

**Estado real de la integración:** se inspeccionó el HTML público del acceso oficial, que utiliza `usu` y `pas` con POST a `../controlador/login.php`. Se verificaron el acceso autenticado y la descarga de un PDF real desde el Samsung conectado; la validación de campos se describe al final de esta sección. No hay una API oficial documentada identificada. El enlace de Gob.pe usa HTTP y la prueba HTTPS falló al validar el certificado. Por solicitud del usuario se permite HTTP solo para `oficinavirtual.epstacna.com.pe`, sin subdominios y en el puerto estándar. Usuario, clave, cookies y documento viajan sin cifrado y podrían ser interceptados; la pantalla lo informa antes de vincular. HTTPS sigue validando certificados si el portal redirige allí.

El descubrimiento usa enlaces HTML y el flujo AJAX observado del botón «Recibo virtual PDF»: interpreta las rutas literales y métodos de `CargarRecibo(...)` y `MostrarRecibo()`, solicita el visor y sigue su iframe, siempre en el mismo host. Envía `Referer` y `X-Requested-With` en las solicitudes AJAX. No ejecuta JavaScript arbitrario, no resuelve CAPTCHA y no inventa rutas de descarga. Si hay varios documentos, exige una etiqueta explícita de último recibo o periodos identificables para elegir el más reciente. Formularios adicionales, variantes de JavaScript distintas del flujo observado o una disposición de PDF no reconocible requieren adaptar el conector. La extracción rechaza campos ausentes o ambiguos, y periodos futuros.

**Dependencias nuevas:** `org.jsoup:jsoup:1.24.1` para formularios, enlaces y transporte HTTP/HTTPS, y `com.tom-roush:pdfbox-android:2.0.27.0` para texto digital del PDF. PDFBox extrae el texto digital; `PdfRenderer`, Android Keystore y ML Kit reutilizan la plataforma y dependencias existentes. No requiere claves API nuevas, servidor propio ni cambios de Supabase. El permiso `INTERNET` ya existe.

**Paquete:** `feature/eps/{domain,data,presentation}`, registrado en `ModuloRecibos.kt`. No cambia el esquema de Room. El historial se guarda en las preferencias existentes y conserva el recibo de instalaciones previas.

```mermaid
flowchart LR
    UI[TarjetaEps] --> VM[EpsViewModel]
    VM --> CP[ConsultaEpsPortal]
    CP --> CL[ClientePortalEps + jsoup]
    CL -->|HTTP y cookies de sesión| EPS[Oficina virtual EPS Tacna]
    CP --> AS[AlmacenSesionEps + Android Keystore]
    CP --> PDF[LectorPdfEps: PDFBox + PdfRenderer + ML Kit]
    PDF --> EX[extraerReciboEps]
    VM --> PREF[RecibosLocales: historial por periodo]
    PREF --> REC[TarjetaRecibo y resumen de Liga]
```

**Validación ejecutada antes del ajuste HTTP (18/11/2026):** `:app:testDebugUnitTest` y `:app:assembleDebug` completaron correctamente: 77 pruebas, incluidas 18 de EPS, sin fallos. APK generado en `app/build/outputs/apk/debug/app-debug.apk`. No se realizó prueba en dispositivo ni consulta con cuenta real.

**Validación reproducible:** ejecutar `sh ./gradlew :app:testDebugUnitTest :app:assembleDebug` con JDK 17 o superior compatible con Gradle y el SDK Android configurado. Las pruebas de `feature/eps` usan respuestas HTML/PDF sintéticas; no consultan datos de usuarios. Se completó la prueba con una cuenta y un recibo reales en el Samsung conectado: acceso HTTP, cookies, menú AJAX, descarga, extracción y guardado. Otros diseños de recibo o cambios del portal requieren nueva validación.

---

## Publicación automática de APK

Cada actualización de `master`, incluidos los PR fusionados, ejecuta Release, comprueba las pruebas unitarias y publica una APK y los documentos Word disponibles en `informes/`. El tag, las notas y la versión interna de Android se generan durante el workflow.

La versión se calcula desde las etiquetas existentes y los mensajes incorporados desde la última versión. Se admite la etiqueta anterior `v1.1` como `1.1.0`.

| Cambio en el commit o título del PR | Incremento | Ejemplo desde v1.1 |
|---|---|---|
| `fix:`, ajustes, documentación y otros mensajes | Parche | v1.1.1 |
| `feat:`, `feat(módulo):` o mensajes que empiezan con Agregar, Añadir, Implementar o Incorporar | Menor | v1.2.0 |
| `feat!:`, `fix!:` o `BREAKING CHANGE:` en el mensaje | Mayor | v2.0.0 |

Si hay varios tipos de cambio se aplica el incremento mayor. La clasificación usa los mensajes del historial. El número de líneas modificadas no determina la versión. `versionCode` se calcula con el número de commits del historial completo y `versionName` coincide con el release.

El workflow utiliza los secretos de firma existentes (`KEYSTORE_BASE64`, `KEYSTORE_PASSWORD`, `KEY_ALIAS`, `KEY_PASSWORD`). Si falta el keystore, adjunta una APK de depuración como hasta ahora. Las publicaciones se procesan en cola. Los reintentos reutilizan el borrador de la misma versión y omiten un release ya publicado para ese commit.

## 📝 Changelog

### 2026-12-08
- [Cambiado] Sensor del tanque por Bluetooth clásico. La tarjeta "Sensor del tanque" de Mi depósito se rehízo con el módulo Bluetooth del ESP32: muestra los litros (de 2.00 L) y la distancia, los pasos "1. Vincular Bluetooth" y "2. Conectar sensor" (con "Desconectar" o "Cancelar conexión") y "Calibrar sensor", que abre en la misma tarjeta los tres pasos de calibración (vacío, 1 L y 2 L, con progreso de 10 muestras) y "Borrar calibración". No incluye el dibujo del recipiente. La lógica de envío y recepción por Bluetooth es la misma del módulo original. Nueva estructura de `feature/sensor`: `domain/model/EstadoSensorTanque` (con `PuntoCalibracion`, `PuntosCalibracion`, `ProgresoCalibracion` y `CAPACIDAD_TANQUE_LITROS`), `domain/repository/SensorTanque`, `data/bluetooth/SensorTanqueClasico` y `data/bluetooth/ProtocoloTanqueClasico`, `presentation/SensorTanqueViewModel` y `presentation/TarjetaSensor`. Prueba `ProtocoloTanqueClasicoTest`. Código del ESP32 en `iot/esp32/aguarda_tanque/aguarda_tanque.ino`.
- [Eliminado] Firebase del sensor (`SensorTanqueApi`, `SensorTanqueApiTest` e `iot/firebase/database.rules.json`) y el sensor Bluetooth LE anterior (`SensorBluetoothBle`, `ProtocoloBluetooth`, `PermisosBluetooth`, `FuenteFijaSensor`, `FuenteSensor`, `ConexionBluetooth`, `SensorBluetooth`, `PreferenciaFuenteSensor`, `RecibirLecturasBluetooth`, `SensorViewModel` y sus pruebas). `SensorRepository` lee solo el canal ThingSpeak del hogar (familia, Ahorro, detector de fugas, widget y notificaciones); sin canal, esas funciones usan el nivel estimado del depósito. Permisos: se quitan `BLUETOOTH_SCAN` y `BLUETOOTH_ADMIN`; quedan `BLUETOOTH_CONNECT` (Android 12+) y `BLUETOOTH` (hasta Android 11).
- [Agregado] Al tocar una notificación, en la campana o en la barra de Android, la app te lleva a su apartado: "Volvió el agua" y "Tu tanque está al …%" abren Mi depósito, y "Nuevo aviso · …" abre Avisos EPS desplazado hasta esa tarjeta, marcada con un borde azul (no abre la publicación en el navegador). El recordatorio de racha sigue abriendo la app sin cambiar de pantalla. Archivos: `core/navigation/DestinoNotificacion.kt` (`rutaDeNotificacion`), ruta `Rutas.CORTES_CON_AVISO` con el argumento opcional `aviso`, `MainActivity` lee el extra `destino` de la notificación, `AppNavHost` y `App` reciben ese destino, `NotificacionesScreen` recibe `onAbrir` y `CortesScreen` recibe `avisoBuscado`.

### 2026-12-04
- [Eliminado] Se quita la simulación del ESP32 del repositorio (carpeta `iot/` de simulación con su circuito, librerías y código). Se conservan las reglas de Firebase en `iot/firebase/database.rules.json`.
- [Agregado] Sensor del tanque por Bluetooth además de Firebase. Por ahora la fuente activa es Bluetooth, fijada en `FUENTE_DEL_SENSOR` (`data/FuenteFijaSensor.kt`); para volver a Firebase basta cambiar esa constante a `FuenteSensor.INTERNET`. La tarjeta "Sensor del tanque" de Mi depósito solo muestra el estado y el botón "Conectar", que pide el permiso de dispositivos cercanos, busca durante 15 s el ESP32 que anuncia el servicio BLE `4fafc201-1fb5-459e-8fcc-c5c9c331914b`, se conecta y se suscribe a la característica `beb5483e-36e1-4688-b7f5-ea07361b26a8`. Cada aviso del ESP32 es un texto `porcentaje;distanciaCm` (por ejemplo `43.2;51.3`, o solo `43.2`), se fecha con la hora del teléfono, se guarda como última lectura y se aplica al depósito igual que una lectura de Firebase (RN-12). Mientras se usa Bluetooth, el resto de la app (widget, notificaciones, Ahorro) toma la última lectura recibida sin consultar internet, y el historial del sensor queda disponible solo por internet. Al salir de Mi depósito la conexión se cierra. Archivos nuevos en `feature/sensor`: `domain/model/FuenteSensor`, `domain/model/ConexionBluetooth`, `domain/repository/SensorBluetooth`, `domain/repository/PreferenciaFuenteSensor`, `domain/usecase/RecibirLecturasBluetooth`, `data/FuenteFijaSensor`, `data/bluetooth/ProtocoloBluetooth`, `data/bluetooth/SensorBluetoothBle` y `data/bluetooth/PermisosBluetooth`; `SensorRepository` suma `guardarLectura`. Permisos nuevos: `BLUETOOTH_SCAN` (sin ubicación) y `BLUETOOTH_CONNECT` en Android 12+, y `BLUETOOTH`/`BLUETOOTH_ADMIN` hasta Android 11 (que usan la ubicación ya declarada). Pruebas: `ProtocoloBluetoothTest` y `RecibirLecturasBluetoothTest`.
- [Cambiado] Nuevo estilo visual en toda la app: las cabeceras azules de Inicio, `BarraSuperior` y `CabeceraAzul` quedan con el borde inferior recto (se probó un borde en forma de ola y se descartó). Los accesos de Inicio y de la Liga pasan a mosaicos de color completo con el icono sobre un cuadrado blanco redondeado y el mismo icono grande y tenue en la esquina; si queda un acceso suelto ocupa todo el ancho en horizontal. Los botones, mosaicos, filas y el botón Volver se encogen un poco al presionarlos (0,97), y la cuadrícula de Inicio aparece de forma escalonada solo la primera vez. Las filas de acceso llevan la flecha dentro de un círculo de su color. Nuevo archivo `core/ui/componentes/Movimiento.kt` (`escalaAlPresionar`, `entradaEscalonada` y la curva `SalidaSuave`).
- [Cambiado] Widget del tanque: el dibujo del tanque, el porcentaje y los textos se mueven un poco a la derecha (margen izquierdo extra del 6 % del tamaño del widget); el icono de conexión no cambia (`ContenidoWidget.kt`).
- [Eliminado] Inicio: se quita la sección temporal "Pruebas de notificaciones" con sus botones de ejemplo (`PruebasNotificaciones.kt`, `notificacionDePrueba()` y su prueba `NotificacionDePruebaTest`). Queda solo el botón "Probar notificación" de la tarjeta de permisos en Avisos EPS.
- [Cambiado] Mapa, pantalla "Puntos de cisterna": el mapa ocupa ahora casi toda la pantalla y la lista de cisternas (con "Tu agua alcanza hasta el próximo llenado") va en un panel inferior deslizable que asoma 190 dp; se arrastra hacia arriba para ver la lista completa (hasta el 80 % del alto) y se desplaza dentro del panel. Al tocar una cisterna, el panel baja y el mapa se centra en ella. En pantalla completa el panel se oculta (`MapaScreen.kt`).
- [Cambiado] Diseño unificado: nuevos componentes compartidos en `core/ui/componentes/Accesos.kt` (`Tono` con cinco tonos suaves —azul, verde, ocre, lila y coral—, `IconoTono`, `TarjetaAcceso`, `CuadriculaAccesos`, `FilaAcceso` y `sombraSuave`). Inicio y "Explorar la Liga" usan la misma cuadrícula de accesos con iconos de colores (Mi tanque azul, Mi consumo verde, Mi puntaje ocre, Ranking lila, Duelos coral). En Mi depósito, "¿Qué puedo recortar?", "Ver avisos" y "Me quedé sin agua" pasan a filas con icono de color y flecha, y "Registrar llenado parcial" usa el azul de la app. Las tarjetas de Ahorro (racha, nivel, calendario y misiones), la hoja de niveles y la bandeja de notificaciones cambian el borde por la misma sombra suave, y los iconos de las misiones usan los tonos verde (consumo) y azul (reserva).
- [Cambiado] Diseño más amable sin perder el orden, con la misma paleta: esquinas más redondeadas (10/14/18/24/32 dp), títulos en negrita en lugar de extranegrita, cabeceras azules con borde inferior redondeado y botón de volver circular, botones principales y secundarios en forma de píldora y tarjetas blancas con sombra suave en lugar de borde. Inicio saluda según la hora ("Buenos días", "Buenas tardes", "Buenas noches") con "Así va el agua en tu casa", la sección pasa a "¿Qué quieres revisar?" y cada acceso tiene un icono en círculo con su propio tono suave (azul, verde, ocre, lila o coral) (`Theme.kt`, `Comunes.kt`, `CabeceraAzul.kt`, `InicioScreen.kt`, `DepositoScreen.kt`, `PruebasNotificaciones.kt`).
- [Agregado] Campana de notificaciones con historial real: cada notificación que de verdad envía la revisión (Volvió el agua, Tanque al 20 %, Nuevo aviso y Racha) se guarda en el teléfono con su fecha y hora (Room, tabla `notificacion_recibida`; base de datos a versión 6 con migración automática). La pantalla "Notificaciones" las muestra agrupadas por día (Hoy, Ayer, fecha), con icono según el tipo; las no leídas tienen fondo celeste y un punto naranja, y se marcan como leídas al tocarlas o con "Marcar todas como leídas". La campana de Inicio muestra un globo naranja con la cantidad sin leer. Las notificaciones de prueba no se guardan. Se guardan aunque el permiso de notificaciones esté desactivado (`BandejaNotificaciones`, `BandejaNotificacionesRoom`, `BandejaViewModel`, `NotificacionesScreen`; prueba nueva en `RevisionInmediataTest`).

### 2026-12-03
- [Cambiado] Avisos EPS: el tema de cada aviso ("Abastecimiento", "Reparaciones"…) se muestra como una etiqueta pequeña con el mismo azul y celeste de la cabecera de cada pantalla (en coral si el corte es imprevisto), y el título del aviso pasa a ese azul (`CortesScreen.kt`).
- [Cambiado] Ahorro (Guardián del Agua) más visual y con menos texto: la cabecera y el paisaje de la represa quedan fijos arriba y solo se desplaza el contenido. Debajo, dos tarjetas: la racha con un fuego (naranja cuando la racha está encendida) y el nivel con un anillo de XP. El calendario queda siempre visible y marca en naranja con un fuego los días con racha. "Misiones de hoy" muestra el avance (n/4 y barra) y cada misión en una fila con icono, ruta, XP y un círculo que se marca al completarla. Se quitan los botones "Semana y mes", "Calendario e insignias", "Mi familia", "Ir a Liga del Agua" y "Probar demostración" La tarjeta de nivel tiene un trofeo: al tocarla se abre "Niveles del Guardián", con los cuatro rangos (Explorador, Protector, Guardián Hídrico y Maestro del Agua), su rango de niveles, lo que desbloquean y un dibujo en miniatura de la represa en esa etapa; marca el rango actual y pone candado a los que faltan (`AhorroScreen.kt`, `CalendarioAhorro.kt`, `NivelesGuardian.kt`; `PaisajeGuardian` acepta un `modifier` para dibujarse en pequeño).
- [Cambiado] Diseño con Material 3, manteniendo la paleta: `Theme.kt` define todos los roles de color a partir de los colores de la app (bordes, superficies y contenedores ya no usan los morados por defecto de Material), una escala tipográfica completa con Plus Jakarta Sans y formas unificadas (8/12/16/20/28 dp). Componentes compartidos (`BarraSuperior`, `CabeceraAzul`, botones y tarjetas) alineados: botón de volver de 48 dp, títulos `titleLarge`, tarjetas blancas con borde suave. Inicio y Mi depósito usan la escala del tema y 82 tamaños de letra escritos a mano en otras pantallas pasan a la escala tipográfica (sin tocar textos de gráficos, mapa ni widget).
- [Cambiado] Notificaciones más simples: se elimina "Tanque lleno" (notificación real y botón de prueba) y el cálculo de subida mínima. Las reglas usan el nivel de Mi depósito (el del sensor si mandó datos en las últimas 2 h; si no, el estimado): "Tanque al 20 %" avisa una vez cuando el nivel está en 20 % o menos y vuelve a avisar solo después de que suba de ese nivel; "Volvió el agua" ("Tu tanque está subiendo: va en N %") avisa en cada llenado, pasada la hora habitual de llenado, cuando el nivel sube respecto a la revisión anterior (una vez por subida, guardado en `subiendo`). Además de la revisión de cada 30 min, `revisarAlCambiarElDeposito` revisa al instante cuando cambia Mi depósito (por ejemplo, al registrar un llenado); esa revisión inmediata solo lee datos del teléfono (`RevisarNotificaciones.soloNivelDelDeposito`), sin consultas por internet, para no gastar batería ni datos. Pruebas `EvaluarNotificacionesTest` y `RevisionInmediataTest`.
- [Agregado] Inicio: sección temporal "Pruebas de notificaciones" con cinco botones (Volvió el agua, Tanque lleno, Tanque al 20 %, Nuevo aviso y Racha) que envían una notificación de ejemplo por el mismo `Notificador` del módulo `feature/notificaciones`. Si falta el permiso (Android 13+), el botón lo pide primero. Ejemplos en `notificacionDePrueba()` (`NotificacionesViewModel`); componente `PruebasNotificaciones`; prueba `NotificacionDePruebaTest`.
- [Cambiado] Mapa, pantalla "Puntos de cisterna": ahora se desplaza la pantalla completa (mapa y lista juntos) y no solo la lista, que antes quedaba limitada a 280 dp. El mapa ocupa el 55 % del alto disponible y sube al deslizar; al tocar una cisterna de la lista, la pantalla vuelve arriba y el mapa se centra en ella. La pantalla completa del mapa no cambia (`MapaScreen.kt`, `ListaCisternas.kt`).

### 2026-12-01
- [Cambiado] Mapa, colores de distritos opcionales: por defecto el mapa ya no pinta los distritos; solo se marca en celeste (`AguaClara`) el borde del distrito que se toca para ver su tarjeta. En pantalla completa, el botón "Colores" (debajo de "Reportar") muestra los colores de la Liga y la leyenda de distritos, y "Ocultar colores" los quita. La elección dura mientras la pantalla del mapa esté abierta (`BotonColores` en `ControlesMapa.kt`, parámetro `conColores` en `CapaDistritos`). Prueba nueva en `BotonColoresTest.kt`.
- [Cambiado] Colores de los distritos en el mapa y en la Liga tomados de la paleta de la app (`core/ui/theme/Color.kt`) en lugar de colores saturados sueltos: Tacna `AguaProfunda`, Alto de la Alianza `AguaOla`, Ciudad Nueva `Ocre`, Pocollay `Agua` y Gregorio Albarracín `Coral`, de modo que los distritos vecinos se distingan; un distrito desconocido usa `Divisor`. Las medallas del ranking también usan la paleta (1.º `Ocre`, 2.º `AguaOla`, 3.º `AguaClara`) y el gris de la Liga es `Tenue`. Se elimina `VerdeLiga`, que no se usaba (`ColoresDeDistrito.kt`, `ColoresLiga.kt`).
- [Cambiado] Liga del Agua, ranking mensual: el ranking de distritos y los duelos ya no se reinician cada lunes, sino cada mes. Los hogares siguen midiendo y enviando su resumen por semana (sin cambios en el puntaje ni en el gráfico); la nueva función `ranking_mes` de Supabase (`supabase/liga_ranking_mensual.sql`, se ejecuta una vez en el SQL Editor después de `liga_del_agua.sql`) junta las semanas cuyo lunes cae en el mes, cuenta cada hogar una vez (promedio de sus semanas y último distrito elegido) y mantiene la mediana, el doble peso de los verificados y el mínimo de 5 hogares. El mes lo decide el lunes de la semana en curso (`mesDeLaLiga`, `PeriodoLiga.kt`): del 30 nov al 6 dic se ve "Ranking de noviembre". Los duelos rotan rivales cada mes (`duelosDelMes`) y el mapa pinta los distritos con el mismo ranking mensual. `ranking_semana` sigue en Supabase para versiones anteriores de la app. 3 pruebas nuevas en `PeriodoLigaTest.kt`.
- [Agregado] Liga del Agua, tendencia y proyección del consumo: el gráfico "Tus litros por semana" ajusta una regresión lineal simple por mínimos cuadrados (`litros = a + b·semana`) sobre las semanas medidas de las últimas 6, cuando hay al menos 3 (`SEMANAS_MINIMAS_TENDENCIA`). La recta se dibuja punteada sobre las barras y una barra clara "Próx." muestra la proyección de la semana siguiente (nunca menor que 0). Debajo se lee la pendiente ("Vas bajando unos 5 L por semana", o "estable" si cambia menos de 1 L) y la bondad del ajuste con el coeficiente de determinación R²: clara desde 0.70, moderada desde 0.40 y débil por debajo. Las semanas sin medición no entran en el cálculo, pero conservan su lugar en el eje. Código nuevo: `TendenciaLitros.kt` (`tendenciaDe`), `TendenciaEnGrafico.kt` (recta punteada y barra proyectada) y `TextosTendencia.kt` (textos de pendiente y R²); cambios en `GraficoSemanal.kt`. 9 pruebas unitarias nuevas en `TendenciaLitrosTest.kt`.

### 2026-11-30
- [Cambiado] El sensor del tanque lee los datos del ESP32 desde Firebase Realtime Database (API REST, sin SDK). `ThingSpeakApi` pasa a llamarse `SensorTanqueApi`: lee `tanque/ultima` (última lectura) y `tanque/lecturas` (historial para el detector de fugas), con los campos `porcentaje`, `distanciaCm` y `medidoEn` (milisegundos). La URL de la base va en la constante `URL_BASE_DATOS_SENSOR`; mientras esté vacía la tarjeta indica "El sensor del tanque aún no está configurado".
- [Cambiado] `SensorRepositoryImpl` pide el historial en milisegundos; se eliminó la conversión de fechas al formato de ThingSpeak. Dominio, pantallas, widget y notificaciones no cambian.
- [Cambiado] El código del ESP32 escribe cada medición en Firebase (`PUT tanque/ultima` y `POST tanque/lecturas`, con la hora del servidor). Reglas de la base en `iot/firebase/database.rules.json`. Prueba `SensorTanqueApiTest`.

### 2026-11-27
- [Cambiado] Widget del tanque separado en capas: `domain` (`EstadoTanque` y caso de uso `ObtenerEstadoTanque`, con las reglas puras `estadoTanque` y `estaConectado`) y `presentation` (`NivelTanqueReceiver`, `NivelTanqueWidget`, `ContenidoWidget` e `ImagenTanque`). El caso de uso se inyecta con Koin (`core/di/ModuloWidget.kt`). Fondo azul `#1B3554` liso con esquinas redondeadas, sin ondas. Pruebas en `EstadoTanqueTest`.
- [Cambiado] Mapa, puntos de cisterna reales: los puntos ya no están escritos en el código. `MapaRepositoryImpl` los lee de la tabla `punto_cisterna` de Supabase (`id`, `nombre`, `latitud`, `longitud`, `horario_inicio`, `horario_fin`, `estado`) cada vez que se abre el mapa, así que un cambio de ubicación, horario o estado hecho en Supabase se ve al volver a entrar. El estado acepta `ACTIVO`, `EN_RUTA` o `TERMINADO` (también en minúsculas o con espacio); las filas incompletas o con datos inválidos se descartan. La última lista descargada se guarda en el teléfono (`CopiaCisternasLocal`, SharedPreferences `mapa`) y se usa sin internet; si no hay internet ni copia, la lista dice "Sin conexión", y si la tabla está vacía, "Por ahora no hay puntos de reparto registrados". Código nuevo: `CisternasApi.kt` y `CopiaCisternas.kt`; `CisternasApi` se registra en `ModuloReportes.kt`. 9 pruebas unitarias nuevas en `CisternasSupabaseTest.kt`.

### 2026-11-23
- [Agregado] Módulo `feature/notificaciones` con notificaciones reales aunque la app esté cerrada. Una revisión periódica de WorkManager (`RevisarNotificacionesWorker`, cada 30 min) avisa cuando vuelve el agua (el sensor ve subir el nivel), cuando el tanque se llena (≥ 95 %), cuando baja al 20 %, cuando sale un aviso de agua nuevo (solo los publicados después de la última revisión, filtrados por el sector EPS elegido) y, desde las 7 p. m., para no perder la racha de Ahorro.
- [Agregado] Arquitectura del módulo: `domain` (modelo, puertos `FuentesNotificaciones` / `EstadoNotificacionesRepository` / `Notificador`, reglas puras `evaluarNotificaciones` y caso de uso `RevisarNotificaciones`), `data` (`PreferenciasNotificaciones`, `FuentesNotificacionesImpl`, `NotificadorAndroid` con canales y `RevisarNotificacionesWorker`) y `presentation` (`EstadoPermiso`, `NotificacionesViewModel`, `TarjetaNotificaciones`). Inyección en `core/di/ModuloNotificaciones.kt`.
- [Agregado] Permiso `POST_NOTIFICATIONS` (Android 13+) pedido en tiempo de ejecución desde la tarjeta "Avisos en tu teléfono" de la campana, con estados concedido / sin activar / explicación / bloqueado, botón "Abrir ajustes" y "Probar notificación". Tres canales: Mi tanque, Avisos de agua y Ahorro.
- [Agregado] Dependencia `androidx.work:work-runtime-ktx` 2.10.0 y pruebas `EvaluarNotificacionesTest` y `EstadoPermisoTest`.

### 2026-11-22
- [Agregado] Importación de publicaciones recientes de EPSTacna mediante RSS generado por FetchRSS o RSS.app, con OCR de las imágenes incluidas.
- [Corregido] El importador también acepta los enlaces `.rss` vigentes de FetchRSS.
- [Corregido] Los filtros reconocen menciones en singular como «Sector IV» y «Subsector 05» en el texto de los avisos.
- [Agregado] Lectura automática de fotos y álbumes de Facebook por OCR con acceso autorizado a Meta Graph. La campana permite ampliar el texto del aviso.
- [Cambiado] Notificaciones con sectores EPS, filtros por fecha y tipo y búsqueda por calles o asociaciones. El importador admite Facebook de EPS Tacna mediante Meta Graph, noticias de SUNASS y el RSS de Radio Uno. [Guía del módulo](backend/README.md)
- [Corregido] La API valida los filtros de distrito con el catálogo de Tacna. Se agregó la [guía de despliegue en un VPS](backend/DESPLIEGUE.md).
- [Corregido] La bandeja ofrece los 28 distritos de Tacna aun sin conexión. El script `backend/iniciar.ps1` inicia la API local y conecta su puerto para Android por USB.
- [Agregado] Campana de notificaciones en Inicio y API de cortes de agua con importación de SUNASS y EPS Tacna. Ver [cómo probar la API](backend/README.md).
- [Agregado] Visor del PDF del último recibo en la tarjeta principal de Recibos EPS.

### 2026-11-21
- [Agregado] Descarga del PDF original del último recibo desde la tarjeta principal.
- [Cambiado] Gráfico del historial completo con valores sobre las barras, selector segmentado y captura de recibos desde la cámara.
- [Cambiado] Recibos EPS integra el último recibo y la meta en una tarjeta y muestra el historial en filas desplegables.
- [Agregado] Meta mensual de consumo con referencia visual y evaluación por periodo en Recibos EPS.
- [Agregado] Gráfico mensual interactivo de consumo y cargo, con detalle por periodo y comparación del último consumo con el promedio anterior.
- Si EPS rechaza la sesión al actualizar, Recibos EPS abre el formulario con el usuario anterior. Al volver a vincular, reintenta actualizar el recibo una vez. La clave se introduce de nuevo y el recibo anterior sigue disponible durante el proceso.
- Aguarda recuerda localmente el usuario después de vincular la cuenta con éxito y lo rellena al abrir el formulario, incluso tras cerrar la app. Desvincular explícitamente borra el usuario recordado. La clave se vuelve a ingresar.
- Recibos EPS conserva un historial local por mes facturado, tanto al actualizar desde el portal como al añadir una foto. El recibo de la versión anterior aparece como primer registro. Una nueva lectura del mismo mes actualiza su entrada. Si ya existe un recibo oficial, una foto solo puede completar los días faltantes. Liga sigue leyendo el periodo más reciente. La pantalla compara los dos periodos guardados más recientes, con el consumo y el total a pagar separados. Solo compara litros por día cuando ambos recibos tienen días facturados. La foto permite confirmar el importe y los días como campos opcionales. EPS obtiene los días de un valor explícito o de fechas identificadas como periodo de consumo.
- Recibos EPS ofrece **Actualizar último recibo** (PDF) e **Importar historial completo** (todos los periodos entregados por Historial de facturación, incluido el más reciente). La importación reutiliza la sesión, conserva consumo, cargo del mes, deuda y total a pagar como campos distintos y actualiza el historial local sin duplicados. La tabla no muestra días facturados, por lo que se conservan los que ya se hayan obtenido de un recibo. Si la sesión vence se reanuda la acción elegida tras volver a vincular.

### 2026-11-20
- [Cambiado] Liga del Agua, pantalla en tarjetas: en lugar de mostrar todo de golpe, la Liga abre con un resumen de la semana y cinco tarjetas cuadradas como las de Inicio (Mi tanque, Mi consumo, Mi puntaje, Ranking y Duelos), cada una con su ícono (`ic_liga_*.xml`) y un dato en vivo. Al tocar una tarjeta se abre esa sección y el botón atrás regresa al menú; no cambia la navegación de la app (`MenuLiga.kt`, `LigaScreen.kt`).
- [Cambiado] Liga del Agua, ranking con colores: cada distrito usa su color del mapa, medallas oro, plata y bronce para los tres primeros, barra de puntaje, tarjeta "Tu distrito" con su puesto y, para los que aún no compiten, una barra de hogares hacia el mínimo de 5. Los duelos son tarjetas "distrito contra distrito" con la barra dividida por puntos y quién va ganando (`SeccionRanking.kt`, `TarjetaDuelos.kt`, `ColoresLiga.kt`).
- [Agregado] Mapa, reportes de vecinos: el botón "Reportar" permite avisar "Sin agua en mi cuadra", "Ya llegó el agua a mi cuadra", "Llegó la cisterna" o "La cisterna ya se fue". Solo se envía el tipo de reporte, el distrito (o la cisterna elegida, de la que se deduce su distrito) y el código anónimo del hogar; nunca la ubicación, el nombre ni fotos del vecino. Un reporte se muestra cuando al menos 2 hogares distintos coinciden (en la tarjeta del distrito, bajo la cisterna y como "En tu distrito" si el teléfono tiene ubicación), dura 6 horas en pantalla y el servidor lo olvida a los 2 días. Se rechaza el mismo reporte repetido en 3 horas y más de 10 por hora. Código: `ReportesRepositoryImpl.kt`, `ReportesApi.kt`, `DialogoReporte.kt`, `AvisoDeVecinos.kt` y `ModuloReportes.kt`.
- [Agregado] `supabase/reportes_agua.sql`: tabla `reporte_agua` (sin acceso directo, con RLS) y las funciones `enviar_reporte` y `reportes_recientes`. Se ejecuta una vez en el SQL Editor después de `liga_del_agua.sql`; ya está aplicado en el proyecto AguaTacna. Reemplaza `borrar_mis_datos` para que "Salir y borrar mis datos" también borre los reportes del hogar.
- [Agregado] Mapa, colores por distrito: cada distrito tiene su propio color (Tacna turquesa, Alto de la Alianza violeta, Ciudad Nueva amarillo, Pocollay verde y Coronel Gregorio Albarracín Lanchipa rosa; `ColoresDeDistrito.kt`). El relleno se intensifica cuando el distrito ya compite en la Liga según su puntaje real y se mantiene tenue mientras no. En pantalla completa aparece la leyenda de distritos y la tarjeta del distrito muestra su color.
- [Agregado] Liga del Agua, gráfico semanal: la tarjeta "Tus litros por semana" muestra en barras los litros por persona al día de las últimas 6 semanas (la actual resaltada) y una línea con el consumo habitual. Se calcula en el teléfono con las mismas marcas de nivel (`historialSemanal` en `HistorialLitros.kt`, `GraficoSemanal.kt`); las semanas sin medición quedan con "–".
- [Cambiado] Liga del Agua, ranking: cuando un distrito aún no compite, en lugar de "Sin datos" se lee cuántos hogares le faltan ("Faltan 4 hogares") y "Aún sin hogares" si no tiene ninguno. El mínimo de 5 hogares es la constante `HOGARES_MINIMOS` (`RankingLiga.kt`), la misma cifra de `supabase/liga_del_agua.sql`.
- [Cambiado] El botón del ranking dice "Salir y borrar mis datos" para que el texto no se pegue a los bordes en pantallas angostas.
- [Cambiado] La tarjeta "Mi depósito" de Inicio usa las mismas dos olas del fondo del widget (`AguaOla` `#80AAD3` con transparencia) en lugar de los círculos decorativos.
- [Cambiado] Los fondos que usaban `#000F22` (tarjeta de Mi depósito en Inicio y widget) pasan a `#1B3554`; el texto principal (`Tinta`) se mantiene en `#000F22`. Los elementos que iban sobre fondos `#1B3554` (botón de ajustes de Mi depósito, logo, tarjeta y casilla de la bienvenida, círculo de Inicio, pastilla y círculo del widget) usan `AguaSuave` `#3F6593` para seguir viéndose.
- [Cambiado] Las barras superiores (`BarraSuperior`: Mapa, Represas, Liga del Agua, Recibos EPS, Avisos, Configurar, Registrar llenado, Sin agua y Qué recortar) y el encabezado "Aguarda" de Inicio son `#1B3554` hasta la barra de estado, con título blanco, subtítulo `#C0E6FD` e íconos de estado claros.
- [Cambiado] El agua de los tres tanques (widget, Mi depósito y Registrar llenado completo/parcial) pasa a un cian apagado (`#51AFBC`) para que no resalte tanto sobre la paleta azul.
- [Cambiado] Paleta azul del tema (`Color.kt`): `AguaProfunda`/`AguaMedia` `#1B3554`, `Tinta` `#000F22`, `AguaSuave` `#3F6593`, `TintaSuave` `#3F6593`, `Agua`/`TintaTenue` `#5B86B6` y `AguaClara` `#C0E6FD`; el widget usa fondo `#1B3554` con ondas `#80AAD3`.
- [Cambiado] La aplicación se llama "Aguarda" (nombre en el teléfono y en la bienvenida).
- [Cambiado] Ícono de la aplicación en azul marino (`#1B3554`, el mismo del logo de Inicio).
- [Cambiado] Widget del tanque con fondo azul marino de la paleta actual; el interior de los tanques mantiene el fondo turquesa oscuro original (`#06323A`).
- [Corregido] Widget: el texto ya no se corta en teléfonos con la letra del sistema agrandada (los tamaños compensan `fontScale`).
- [Cambiado] Inicio: las 5 tarjetas de "Explorar Aguarda" son cuadradas y del mismo tamaño (`aspectRatio(1f)`), incluida la que queda sola en la última fila.
- [Agregado] Widget 2x1 "Nivel del tanque" (`feature/widget`, Jetpack Glance): muestra el porcentaje, los litros sobre la capacidad y un ícono de wifi que indica si el tanque envió una lectura en los últimos 10 minutos. Consulta ThingSpeak una vez por hora (`updatePeriodMillis`) para ahorrar batería y datos; al tocarlo abre la app. Usa colores turquesa propios. Recursos: `widget_nivel_tanque_info.xml`, `widget_fondo`, `widget_circulo`, `widget_pastilla`, `ic_wifi` e `ic_wifi_off`.
- [Cambiado] El dibujo del tanque de Mi depósito se separó en `dibujarIndicadorNivel()` (con ola y colores opcionales) para que el widget lo reutilice sin animación.
- [Cambiado] La conexión con ThingSpeak es directa, como la de Maps: `ThingSpeakApi` hace un GET a la URL del canal (con la clave de lectura incluida) tanto para la última lectura como para el historial del detector de fugas, y arma las `LecturaSensor` con `org.json`. Ya no usa Retrofit ni DTOs; Retrofit sigue para la ANA y Supabase.
- [Cambiado] La URL y la clave de Supabase están en `SupabaseApi.kt`. La clave de Google Maps sigue en el `AndroidManifest.xml`.
- [Eliminado] `claves.properties`, la lectura de claves en `app/build.gradle.kts` (`Properties`, `manifestPlaceholders`, `buildConfigField`) y `buildConfig = true`.
- [Eliminado] Las comprobaciones "sin configurar" que ya no pueden ocurrir: `SensorRepository.estaConfigurado`, `RankingRepository.conectado` y la tarjeta "El ranking todavía no está conectado".
- [Eliminado] Código sin uso: íconos `ic_info`, `ic_reloj` e `ic_flecha_abajo`, `ExampleUnitTest.kt`, las dependencias `ui-tooling` / `ui-tooling-preview` (no hay `@Preview`) y un import sin uso.
- [Eliminado] Los comentarios `//` y `/* */` (incluidos los KDoc `/** */`) de todo el código propio: Kotlin de `app/src`, `app/build.gradle.kts` y el código del ESP32. Los archivos de la plantilla del proyecto quedan como estaban.
- [Corregido] `SeccionRanking` usa `LocalLifecycleOwner` de `androidx.lifecycle.compose` (el de `compose.ui.platform` está obsoleto).
- Inicio reemplaza la barra inferior y muestra el nivel del depósito, un acceso a llenado y tarjetas independientes para Mapa, Represas, Ahorro, Liga del Agua y Recibos EPS.
- Se aplica la paleta azul al tema. Recibos EPS agrupa la consulta en línea y la lectura por foto. Liga usa el recibo guardado como referencia de consumo sin gestionar la cuenta EPS. Se reutilizan las claves locales para conservar los recibos anteriores.

### 2026-11-18
- [Validado] Flujo EPS completo en el Samsung conectado con cuenta y recibo reales: sesión persistida, descarga del PDF, extracción de periodo/consumo/total y guardado. Se retiró el diagnóstico temporal. La lectura de casillas pequeñas usa un recorte ampliado; las cifras se asocian por posición, sin inferir consumo a partir de lecturas o importes.
- [Corregido] Consulta EPS: navegación del menú dinámico CargarRecibo/MostrarRecibo, cabeceras AJAX/Referer y visor con iframe. Lectura del texto digital con PDFBox Android y respaldo OCR de mayor resolución con alineación de etiquetas y cifras por posición; soporte de «Volumen Fac m³», valores separados y asteriscos del importe.
- [Cambiado] Por solicitud del usuario, acceso EPS mediante HTTP limitado a `oficinavirtual.epstacna.com.pe` (sin subdominios). Advertencia visible de credenciales y sesión sin cifrado en tránsito. Se mantiene el cifrado local, el bloqueo de destinos externos y la validación TLS de HTTPS.
- [Agregado] Conector EPS en validación: vinculación mediante el formulario del portal, sesión AES/GCM en Android Keystore, consulta del PDF por HTTPS y extracción local de consumo, periodo y total a pagar. Incluye desvinculación, errores de sesión/certificado/formato y pruebas con respuestas sintéticas. La primera implementación requería validación real; se completó para un recibo tras adaptar el menú AJAX y el OCR. El acceso HTTP al portal fue solicitado por el usuario.
- [Agregado] Liga del Agua, recibo verificado y duelos: la app lee los m³ de la foto del recibo dentro del teléfono con ML Kit (`com.google.mlkit:text-recognition`); la foto no se guarda ni se envía. El hogar queda "Verificado" solo si el número salió de la foto, el usuario no lo cambió y el recibo tiene hasta 2 meses; su dato pesa el doble en la mediana. Duelos semanales entre distritos que ya compiten, con rivales que rotan cada semana.
- [Agregado] Liga del Agua, ranking real: consentimiento explícito, envío semanal anónimo (código anónimo, distrito, litros por persona y puntaje) y ranking de distritos con la mediana de sus hogares; un distrito necesita al menos 5 hogares para competir. El mapa pinta cada distrito según su puntaje real. Salir de la Liga borra los datos enviados. El servidor es Supabase: ejecutar `supabase/liga_del_agua.sql` y poner `SUPABASE_URL` y `SUPABASE_ANON_KEY` en `claves.properties`; sin esas claves el ranking queda desconectado y el resto de la app funciona igual.
- [Agregado] Liga del Agua, medición real (`feature/liga`): pantalla abierta desde el mapa donde el usuario marca cuánta agua hay en su tanque. El consumo sale de lo que bajó el nivel entre dos marcas, descartando los tramos con llenados; hacen falta al menos 24 horas medidas. Puntaje semanal del hogar: mejora frente a su propio consumo habitual (50), retos de Ahorro (30) y constancia (20). Las marcas se guardan solo en el teléfono (`liga.db`).
- [Agregado] Mapa por distritos: límites reales de Tacna, Alto de la Alianza, Ciudad Nueva, Pocollay y Coronel Gregorio Albarracín Lanchipa en `app/src/main/assets/distritos_tacna.geojson` (OpenStreetMap, licencia ODbL, con el ubigeo del INEI). Con el mapa en pantalla completa, al tocar un distrito se muestra su tarjeta. Los distritos salen en gris porque la Liga del Agua aún no tiene datos de hogares: la app no muestra puntajes inventados. El distrito del usuario se calcula en el teléfono y la ubicación no se envía a ningún servidor.

### 2026-11-12
- [Agregado] Pestaña Ahorro con retos de la semana, racha, calendario e insignias. Los retos se registran por día y funcionan sin internet.
- [Agregado] Mapa en pantalla completa: al tocar el mapa se ocultan el título y la lista; "Volver a la lista" o el botón atrás lo devuelven a su tamaño. El permiso de ubicación y el botón pasan a `ControlesMapa.kt`.
- [Agregado] Mapa, aviso "Antes de que se acabe": cruza la hora en que se acaba el agua del tanque (`Deposito.agotamientoProyectado()`) con el próximo llenado y con las cisternas. Si el agua no alcanza, una tarjeta coral dice cuándo se acaba y a qué cisterna ir ("Ve a Viñani (a 3.8 km): reparte hasta la 1:00 p.m."); si alcanza, una tarjeta celeste sugiere la más conveniente por si se necesita más. La cisterna sugerida se marca "Te conviene" en la lista. Nuevo caso de uso `ElegirCisternaConveniente` (la más cercana que no terminó y no pasó su hora de fin) y 13 pruebas unitarias nuevas (27 en total en `feature/mapa`). `MapaViewModel` ahora recibe `DepositoRepository` y el reloj (Koin).
- [Cambiado] Mapa: el aviso queda fijo sobre la lista y la lista se desplaza en un panel más bajo, para que el mapa conserve su espacio.

### 2026-11-11
- [Agregado] Feature `mapa`, cisternas cercanas en pantalla: al abrir el mapa con permiso de ubicación, se lee la ubicación una sola vez (`UbicacionRepository`, con `LocationManagerCompat`, sin guardar la coordenada) y bajo el mapa aparece la lista "Cisternas cercanas" con la distancia ("a 1.2 km"), el horario y el estado. Sin permiso, sin ubicación o sin puntos a menos de 10 km, se listan todos los puntos con un aviso. Al tocar una fila, el mapa se centra en ese punto y abre su ficha. Leyenda de colores (Activo, En ruta, Terminado) sobre el mapa. `UbicacionRepository` se registra en `moduloApp` (Koin).
- [Agregado] Feature `mapa`, dominio de cisternas cercanas: `Coordenada.distanciaKmHasta` (distancia real con la fórmula de Haversine), el modelo `CisternaCercana` y el caso de uso `BuscarCisternasCercanas` (descarta los puntos a más de 10 km y ordena del más cercano al más lejano, incluidos los que ya terminaron). Con 14 pruebas unitarias en `app/src/test/.../feature/mapa/` (distancia, búsqueda y formato de la distancia).
- [Agregado] Código del ESP32 con sensor ultrasónico que publica el nivel del tanque en ThingSpeak.
- [Agregado] `claves.properties`: claves compartidas del equipo; `local.properties` tiene prioridad si define una clave.
- [Agregado] Feature `sensor`: tarjeta "Sensor del tanque" en Mi depósito que consulta cada 20 s el canal de ThingSpeak (Retrofit, inyectado con Koin en `moduloRed`). Una lectura más reciente que el último nivel registrado se aplica sola; una edición manual posterior se respeta hasta la siguiente lectura. El botón "Usar esta medición como nivel actual" la vuelve a aplicar.
- [Corregido] Consumo absurdo (p. ej. 144000 L/h): un "me quedé sin agua" registrado menos de 1 h después del llenado ya no se usa para calcular el consumo.
- [Cambiado] Inyección de dependencias completa: los ViewModels se registran en Koin (`moduloViewModels` en `AppModule.kt`) y cada pantalla los obtiene con `koinViewModel()`. Se eliminaron los `desdeInyeccion()` y se cambió `koin-core` por `koin-androidx-compose`.
- [Agregado] Feature `mapa`: pantalla "Puntos de cisterna" con Google Maps (`maps-compose`), marcadores por estado y "mi ubicación" si se concede el permiso.
- [Agregado] Barra inferior con dos pestañas: Mi depósito y Mapa (`core/navigation/BarraInferior.kt`).
- [Agregado] Permisos `INTERNET` y de ubicación; API key leída de `local.properties` (`MAPS_API_KEY`).
- [Cambiado] El proyecto compila con Java 17 (lo exige `maps-compose`).

### 2026-10-14
- [Cambiado] El consentimiento de la bienvenida empieza sin marcar: "Empezar" se habilita solo al aceptarlo, y el texto ahora explica que los datos se borran desinstalando la app.
- [Cambiado] Respaldo automático de Android desactivado (`allowBackup="false"` y reglas que excluyen todos los datos): la base local no se copia a la nube ni a otro teléfono.
- [Eliminado] Constante sin uso `AGUA_WATER` de `ParametrosConsumo` y comentario huérfano de la ruta `que_recortar/{deficit}` en `Rutas.kt`.
- [Corregido] Comentario de `AguardAppDatabase` sobre migraciones: la versión 3 usa `AutoMigration`.
- [Corregido] Informes FD03, FD04 y FD05 alineados con el código (versión 2.2): conflictos de merge resueltos, base de datos versión 3 y plan de recortes en los diagramas.

---

## 📜 Licencia

Proyecto académico desarrollado en la **Universidad Privada de Tacna** — 2026.

---

<p align="center">
  <sub>Hecho con 💧 para los hogares de Tacna</sub>
</p>

**Validación del ajuste HTTP (18/11/2026):** `:app:testDebugUnitTest` y `:app:assembleDebug` completaron correctamente: 78 pruebas, incluidas 19 de EPS, sin fallos. Se comprobó que la política Android bloquea HTTP por defecto y lo permite solo para el host exacto de la oficina virtual. La consulta autenticada del recibo real continúa pendiente.

**Validación final del conector EPS (18/11/2026):** 89 pruebas unitarias aprobadas (30 de EPS), APK Debug compilado y actualización completa verificada en el Samsung con una cuenta y un recibo reales, incluyendo el guardado desde EpsViewModel. La verificación cubre ese formato de recibo; no garantiza disponibilidad del portal ni otros diseños. Se retiraron la actividad temporal y los puntos de diagnóstico. No se incorporaron datos personales, cookies, contraseñas ni documentos reales al repositorio.

### 2026-11-24

- [Agregado] Guardián del Agua en Inicio → Ahorro. Los hábitos personales y las acciones compartidas alimentan una represa por hogar. Mi familia conserva su vinculación por código o QR y comparte el canal de lectura de ThingSpeak.
- [Cambiado] Room v5 importa los retos históricos de las preferencias antiguas. La Liga sigue usando días con hábitos y su propio puntaje.

## Usar Guardián del Agua

1. Abre **Inicio → Ahorro**. Selecciona Consumo o Reserva, abre una misión y revisa su evidencia. La pantalla muestra el dato disponible cuando se trata de una consulta. Puedes corregir tu propio registro en su periodo.
2. Para jugar en familia, abre **Mi familia**. Quien crea la familia aporta su represa inicial. Quien acepta una invitación empieza a contribuir a la represa compartida desde la vinculación. En **Ahorro → Mi familia** puedes sincronizar los aportes o configurar el canal ThingSpeak mediante su número y clave de lectura. Firebase es la fuente predeterminada. Al configurar un canal ThingSpeak, ese canal se usa para el hogar. Los canales públicos permiten dejar la clave vacía.
3. Abre **Calendario e insignias** para consultar un día. **Semana y mes** incluye objetivos de constancia y el desafío familiar de diez misiones.
4. Para el concurso, toca **Probar demostración**. Revisa el déficit del hogar ficticio, completa *Grifo responsable* y consulta *Protege tu reserva*. El paso de 500 a 550 XP desbloquea el sendero de nivel 5. Puedes reiniciar la escena o volver a tus propios datos.

### Progresión, persistencia y sincronización

El catálogo y la periodicidad están en `feature/ahorro/domain/Guardian.kt`. Alcanzar el nivel N requiere `100 × (N − 1) + 25 × (N − 1) × (N − 2) / 2` XP acumulados. Los niveles 1, 5, 10 y 20 desbloquean Explorador, Protector, Guardián Hídrico y Maestro, respectivamente. La ilustración original de Tacna y la mascota se dibujan por capas con Compose Canvas.

Room guarda aportes por hogar, misión, periodo y participante. Las misiones del hogar sustituyen al participante por una clave común. Una corrección revisa la misma instancia. Las acciones pendientes se reenvían al abrir o actualizar Guardián, durante la sincronización familiar y mientras Guardián está activo. La demo usa un estado en memoria. El perfil, el sensor y EPS aportan contexto mediante sus repositorios existentes.

En un despliegue nuevo de Supabase, aplica en orden `supabase/modo_familia.sql`, `supabase/guardian_agua.sql`, `supabase/guardian_sensor.sql` y `supabase/guardian_etapas.sql`. Los permisos de acceso a las funciones reutilizan la identidad del modo familia. Los integrantes comparten el canal IoT y su clave de lectura. Los detalles del recibo permanecen en el dispositivo.

### Reproducir las pruebas

- Android y APK de depuración: `./gradlew :app:testDebugUnitTest :app:assembleDebug`.
- Migración y demo en un emulador temporal vacío: `python3 scripts/probar_guardian.py --serial emulator-5554`. El script instala el APK, prepara una base v4 con datos ficticios, consulta la represa, completa dos misiones y comprueba el historial tras reiniciar.
- Integración de familia: `supabase/tests/guardian_agua.sql` crea dos miembros ficticios dentro de una transacción que termina en rollback. Comprueba el reenvío, la corrección, el sensor compartido y la rotación del secreto.
