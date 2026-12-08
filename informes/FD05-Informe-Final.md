# AguardApp — Informe Final

> **Universidad Privada de Tacna** · Facultad de Ingeniería · Escuela Profesional de Ingeniería de Sistemas
> **Curso:** Soluciones Móviles I · **Docente:** Mag. Alberto Johnatan Flor Rodríguez
> **Proyecto:** AguardApp
> **Versión:** 3.0 · Tacna – Perú, 2026

**Integrantes**

| Integrante | Código |
|---|---|
| Jahuira Pilco, Dayan Elvis | 2022075749 |
| Llica Mamani, Jimmy Mijair | 2023076789 |
| Mamani Cori, Cristhian Carlos | 2023077282 |
| Sierra Ruiz, Iker Alberto | 2023077090 |

## Control de versiones

| Versión | Hecha por | Revisada por | Aprobada por | Fecha | Motivo |
|---|---|---|---|---|---|
| 1.0 | DJ - JL - CM - IS | AFR | AFR | 30/09/2026 | Versión 1 |
| 2.0 | DJ - JL - CM - IS | - | - | 11/11/2026 | Versión 2 |
| 3.0 | DJ - JL - CM - IS | - | - | 08/12/2026 | Versión 3 |

## Índice

1. [Antecedentes](#1-antecedentes)
2. [Planteamiento del Problema](#2-planteamiento-del-problema)
3. [Objetivos](#3-objetivos)
4. [Marco Teórico](#4-marco-teórico)
5. [Desarrollo de la Solución](#5-desarrollo-de-la-solución)
6. [Cronograma](#6-cronograma)
7. [Presupuesto](#7-presupuesto)
8. [Conclusión](#8-conclusión)
- [Recomendaciones](#recomendaciones)
- [Bibliografía](#bibliografía)
- [Anexos](#anexos)

---

## 1. Antecedentes

El presente documento constituye el Informe Final del proyecto AguardApp, desarrollado por el equipo de desarrollo AguardApp.

El proyecto nació como **AguaTacna**, una aplicación Kotlin Multiplatform (Android e iOS) con varios módulos: reserva, sector y mapas, recibos, retos, asistente hídrico y sincronización con la nube. Durante el desarrollo, el equipo decidió concentrar el esfuerzo en el problema central —saber cuánta agua le queda al hogar y hasta cuándo le alcanza— y migró la solución a **AguardApp**, una aplicación **Android nativa** centrada en el módulo **Depósito**, que trabaja por completo con una base de datos local.

Con el depósito estable, la aplicación se amplió con módulos que retoman, de forma más simple, varios objetivos del planteamiento original: el **mapa de cisternas** con los reportes de los vecinos, la lectura del nivel del tanque desde un **sensor IoT**, la **Liga del Agua** (competencia de ahorro entre distritos), la consulta de los **recibos de EPS Tacna**, los **avisos de cortes** de la provincia, las **notificaciones** fuera de la aplicación, un **widget** del tanque, el modo **Mi familia**, el **Guardián del Agua** y el estado de las **represas** de Tacna. Todos ellos son opcionales: la gestión del depósito sigue funcionando sin conexión y sin cuenta de usuario.

Este informe consolida el trabajo realizado e integra los documentos elaborados en cada etapa: el Informe de Factibilidad (FD01), el Documento de Visión (FD02), la Especificación de Requerimientos de Software (FD03) y el Documento de Arquitectura de Software (FD04), que se adjuntan como anexos.

## 2. Planteamiento del Problema

### 2.1. Problema

La ciudad de Tacna, ubicada en una de las regiones más áridas del Perú, se abastece de agua potable bajo un esquema de racionamiento, con servicio solo durante algunas horas al día. Los hogares guardan agua en tanques, cisternas o bidones, pero no saben cuánta les queda ni hasta qué hora les alcanzará. Además, la información sobre cortes, cisternas y consumo está dispersa entre comunicados, redes sociales y el recibo mensual. Esto ocasiona desabastecimiento imprevisto, compra de agua de emergencia a sobreprecio y un consumo que no se ajusta a tiempo.

### 2.2. Justificación

El desarrollo de AguardApp se justifica por la necesidad de que cada hogar conozca el estado de su depósito y anticipe cuándo se quedará sin agua. Desde la perspectiva social, reduce la incertidumbre y el estrés de las familias, y reúne en un solo lugar los avisos de cortes, los puntos de cisterna y los reportes de los vecinos. Desde la perspectiva económica, disminuye los gastos por compra de agua de emergencia y ayuda a controlar el consumo facturado. Desde la perspectiva ambiental, promueve el ahorro con recomendaciones concretas, metas de consumo y una competencia sana entre distritos. Y desde la perspectiva técnica, demuestra que una aplicación gratuita, que funciona sin conexión y está construida con buenas prácticas (MVVM + DDD), puede integrar servicios en la nube y un sensor IoT sin depender de un servidor propio.

### 2.3. Alcance

**Dentro del alcance del proyecto se considera:**

- Bienvenida con consentimiento para guardar los datos en el teléfono.
- Configuración del hogar: tipo y capacidad del depósito, habitantes, hábitos y hora habitual de llegada del agua.
- Registro de llenados completos o parciales; cálculo del nivel actual, de la hora de agotamiento y del déficit de litros hasta el próximo llenado.
- Recomendaciones de recorte de consumo según los hábitos del hogar, con un plan que se guarda hasta el próximo llenado, y declaración de "me quedé sin agua", con la que la aplicación aprende el consumo real.
- Avisos del depósito dentro de la aplicación y notificaciones fuera de ella (volvió el agua, tanque al 20 %, nuevo aviso de agua y racha de ahorro), con una bandeja que conserva su historial.
- Widget de la pantalla de inicio con el nivel del tanque.
- Mapa de los puntos de reparto de agua en cisterna de Tacna (horario y estado leídos de la nube), cisternas cercanas, aviso "Antes de que se acabe", límites de los distritos y reportes anónimos de los vecinos.
- Lectura del nivel real del tanque desde un sensor IoT (ESP32 con sensor ultrasónico) por internet (Firebase) o directamente por Bluetooth Low Energy, y detección de posibles fugas durante la madrugada.
- Liga del Agua: medición del consumo del hogar, puntaje semanal, tendencia por regresión lineal y ranking mensual y duelos entre distritos, con consentimiento.
- Recibos EPS: consulta del recibo desde la oficina virtual de EPS Tacna, historial de consumo, meta mensual, visor del PDF y lectura del recibo por foto.
- Avisos EPS: comunicados de cortes y trabajos de la provincia de Tacna, con filtros por sector, tipo y periodo.
- Guardián del Agua: misiones de ahorro, niveles, racha y calendario; Mi familia: tanque compartido entre los teléfonos del hogar; y represas de Tacna con datos de la Autoridad Nacional del Agua (ANA).

**Fuera del alcance del proyecto se considera:**

- La consulta del sector y de los cronogramas oficiales por sector: el próximo llenado se calcula con la hora habitual que declara el hogar.
- El inicio de sesión con cuentas (Google u otras): el hogar se identifica con un código anónimo creado en el teléfono.
- Las notificaciones enviadas desde un servidor (push): las notificaciones se generan en el propio teléfono.
- La versión para iOS, el asistente hídrico con inteligencia artificial y la integración con los sistemas internos de EPS Tacna (solo se usa la oficina virtual pública con la cuenta del propio usuario).

El proyecto se ejecuta entre agosto y diciembre de 2026, con una inversión estimada de S/ 17,720.00 cubierta con recursos propios del equipo.

## 3. Objetivos

### 3.1. Objetivo general

Desarrollar una aplicación móvil que permita a los hogares de Tacna conocer y planificar el uso del agua de su depósito durante el racionamiento, anticipando cuándo se quedarán sin agua y reuniendo la información que necesitan para actuar a tiempo.

### 3.2. Objetivos específicos

- **Gestionar el depósito del hogar:** calcular el nivel actual y proyectar hasta cuándo alcanza el agua.
- **Anticipar la falta de agua:** calcular el déficit de litros hasta el próximo llenado, avisar al usuario dentro y fuera de la aplicación y recomendar recortes de consumo.
- **Aprender el consumo real:** ajustar la estimación con el historial de llenados, las declaraciones de "me quedé sin agua" y el nivel medido por el sensor IoT.
- **Orientar al hogar cuando falta agua:** mostrar en un mapa dónde y en qué horario reparten agua las cisternas, los avisos de cortes de EPS Tacna y lo que reportan los vecinos.
- **Promover el ahorro:** motivar al hogar con la Liga del Agua, el Guardián del Agua y una meta de consumo basada en sus recibos.
- **Operar sin conexión y con privacidad:** gestionar el depósito sin internet y enviar a la nube solo datos anónimos y con consentimiento.

## 4. Marco Teórico

### Racionamiento del agua y gestión del recurso hídrico

El racionamiento del agua es una medida de distribución del servicio por horarios ante la escasez del recurso. En ciudades como Tacna, de clima desértico, el acceso al agua potable es intermitente, lo que exige a los hogares almacenar agua y planificar su consumo hasta el siguiente abastecimiento. El nivel de las represas que abastecen a la ciudad determina la severidad del racionamiento.

### Desarrollo móvil nativo (Kotlin y Jetpack Compose)

Kotlin es el lenguaje recomendado para Android, y Jetpack Compose es su kit de interfaz declarativa: la pantalla se describe en función de su estado y se vuelve a dibujar sola cuando el estado cambia. Material 3 aporta un sistema de diseño con roles de color, tipografía y formas que la aplicación adapta a su propia paleta.

### Arquitectura MVVM + DDD y diseño offline-first

El patrón MVVM separa la pantalla (View) de su lógica de presentación (ViewModel), que expone un estado observable (`StateFlow<UiState>`). El diseño guiado por el dominio (DDD) organiza el código alrededor de los conceptos del problema —depósito, llenado, consumo, déficit, cisterna, recibo— en una capa de dominio independiente de Android. El diseño offline-first establece la base de datos local (Room) como única fuente de verdad, de modo que la aplicación funciona aun sin conexión y los servicios en la nube solo complementan.

### Estimación del consumo con datos del propio hogar

AguardApp estima el consumo con el historial real del hogar (los intervalos entre llenados y los momentos en que se quedó sin agua) y usa la mediana, un estadístico robusto frente a datos erróneos. Si aún no hay historial suficiente, estima a partir de los hábitos declarados. Para mostrar la tendencia semanal del consumo en la Liga del Agua se usa una regresión lineal simple por mínimos cuadrados (`litros = a + b·semana`) y el coeficiente de determinación R² para indicar qué tan clara es esa tendencia.

### Internet de las cosas (IoT) y medición del nivel del tanque

El internet de las cosas conecta dispositivos físicos para que envíen datos sin intervención humana. Un sensor ultrasónico instalado en la tapa del tanque mide el tiempo que tarda un pulso de sonido en ir y volver desde la superficie del agua; con esa distancia y la altura del tanque se calcula el porcentaje de llenado. Un microcontrolador ESP32 publica esa medición en Firebase Realtime Database, de la que la aplicación lee el último dato mediante su API REST, o la envía directamente al teléfono por Bluetooth Low Energy (BLE) cuando no hay WiFi.

### Servicios en la nube y gamificación

Supabase ofrece una base de datos PostgreSQL con seguridad por fila y funciones remotas (RPC) que la aplicación invoca por HTTPS; se usa para la Liga del Agua, los reportes de vecinos, los puntos de cisterna y Mi familia, sin cuentas de usuario y con un código anónimo por hogar. La gamificación aplica elementos de juego (puntos, niveles, rachas, ranking) a una actividad cotidiana para sostener un hábito; en AguardApp se usa para motivar el ahorro de agua.

### Privacidad por diseño

La Ley N.° 29733 exige proteger los datos personales. AguardApp guarda el depósito en el teléfono y desactiva el respaldo automático de Android. Lo que se envía a la nube es anónimo: el resumen semanal de la Liga (con consentimiento explícito), los reportes de vecinos (sin ubicación) y los datos de Mi familia (solo entre los teléfonos invitados). La ubicación es opcional y se usa solo en el teléfono. La consulta de recibos envía las credenciales únicamente a la oficina virtual de EPS Tacna, no guarda la contraseña y cifra la sesión con Android Keystore.

## 5. Desarrollo de la Solución

### 5.1. Análisis de Factibilidad (técnico, económica, operativa, social, legal, ambiental)

**Tabla 1.** Resultado del análisis de factibilidad

| Dimensión | Resultado | Sustento |
|---|---|---|
| Técnica | **Factible** | El equipo domina las tecnologías seleccionadas, todas gratuitas. La aplicación se compila y se publica como un único APK mediante un flujo automático en GitHub Actions; los servicios en la nube (Supabase, Firebase y Google Maps) se usan sin servidor propio. |
| Económica | **Viable** | La inversión estimada es de S/ 17,720.00, con un VAN de S/ 3,176.00, una TIR del 22.2 % y una relación beneficio/costo de 1.14, según el Informe de Factibilidad (FD01). Los servicios externos se usan dentro de su plan gratuito, por lo que no hay costos de operación adicionales. |
| Operativa | **Factible** | La aplicación es simple, funciona sin conexión y no requiere personal adicional; los hogares la usan con un teléfono de gama básica (Android 7.0 o superior). |
| Social | **Positiva** | Ayuda a las familias a anticipar la falta de agua, a informarse de los cortes y a consumir de forma responsable, contribuyendo a los ODS 6, 11 y 12. |
| Legal | **Factible** | Cumple la Ley N.° 29733: el depósito queda en el teléfono, lo que se comparte es anónimo y con consentimiento, y los permisos de ubicación, notificaciones y Bluetooth son opcionales. Utiliza software libre conforme a sus licencias y servicios externos según sus condiciones de uso. |
| Ambiental | **Positiva** | Incentiva el ahorro y evita el desperdicio del agua, un recurso escaso en Tacna, sin generar residuos físicos. |

### 5.2. Tecnología de Desarrollo

La solución se construye con un conjunto de tecnologías gratuitas, en su mayoría de código abierto:

**Tabla 2.** Tecnologías empleadas en AguardApp

| Capa | Tecnología | Justificación |
|---|---|---|
| Lenguaje y plataforma | Kotlin · Android (API 24 a 36) | Lenguaje oficial de Android; compatible con teléfonos de gama básica. |
| Interfaz | Jetpack Compose + Material 3 | Interfaz declarativa con el tema propio de la app (paleta azul, fuente Plus Jakarta Sans y componentes compartidos). |
| Navegación | Navigation Compose | Dieciséis rutas declaradas en un solo NavHost, con Inicio como pantalla principal. |
| Persistencia local | Room (SQLite) y SharedPreferences | `aguardapp.db` (versión 6) guarda el hogar, los llenados, el plan de recortes, el Guardián, las represas y las notificaciones; `liga.db` y `sensor.db` guardan las marcas de nivel y la última lectura del sensor. |
| Inyección de dependencias | Koin (koin-androidx-compose) | Diez módulos por funcionalidad; cada pantalla obtiene su ViewModel con `koinViewModel()`. |
| Estado y asincronía | Corrutinas, Flow y Lifecycle | Las pantallas observan un `StateFlow` y Room avisa de cada cambio con `Flow`. |
| Fechas y horas | kotlinx-datetime | Cálculo del nivel, del agotamiento, del próximo llenado y de las semanas de la Liga. |
| Mapas | Google Maps Compose | Puntos de cisterna, distritos (GeoJSON de OpenStreetMap), represas y ubicación del usuario. |
| Nube | Supabase (PostgreSQL + RPC) con Retrofit | Liga del Agua, reportes de vecinos, puntos de cisterna y Mi familia, con un código anónimo por hogar. |
| IoT | ESP32 + HC-SR04, Firebase Realtime Database y Bluetooth Low Energy | El ESP32 mide el tanque y publica la lectura en Firebase (o en un canal de ThingSpeak configurado por el hogar) o la envía al teléfono por BLE. |
| Segundo plano y widget | WorkManager y Jetpack Glance | Revisión cada 30 min que publica notificaciones con la app cerrada; widget 2x1 del nivel del tanque. |
| Recibos | jsoup, PDFBox Android, PdfRenderer y ML Kit | Consulta de la oficina virtual de EPS, lectura del PDF y reconocimiento de texto en el teléfono. |
| Mi familia | ZXing y Google Code Scanner | Código QR de invitación y su lectura con la cámara. |
| Avisos EPS | API propia en Python (FastAPI + SQLite) | Reúne comunicados de EPS Tacna, SUNASS y otras fuentes; la app la consulta con Retrofit. |
| Datos abiertos | API de la Autoridad Nacional del Agua (ANA) | Inventario de presas del departamento de Tacna. |
| Integración continua | GitHub Actions | Ejecuta las pruebas y publica el APK y los informes en cada cambio de la rama principal. |

La arquitectura general de la solución se muestra a continuación:

**Figura 1.** Arquitectura general de la solución AguardApp

```mermaid
flowchart LR
    subgraph DM["Teléfono Android"]
        PRES["Presentación (MVVM):<br/>Screens Compose + ViewModels"]
        DOM["Dominio (DDD):<br/>modelos y casos de uso"]
        DAT["Datos:<br/>repositorios"]
        ROOM[("Room / SQLite<br/>aguardapp.db, liga.db, sensor.db")]
        WM["WorkManager y widget"]
    end
    ESP["ESP32 + HC-SR04<br/>(tanque)"]
    FB[("Firebase<br/>Realtime Database")]
    SB[("Supabase<br/>PostgreSQL + RPC")]
    GM[("Google Maps")]
    API[("API de avisos<br/>FastAPI")]
    EPS[("Oficina virtual<br/>EPS Tacna")]
    ANA[("API de la ANA")]

    PRES --> DOM
    DAT -. implementa .-> DOM
    DAT --> ROOM
    WM --> DOM
    ESP -- "lectura" --> FB
    ESP -- "Bluetooth LE" --> DAT
    DAT -- "HTTPS" --> FB
    DAT -- "HTTPS (RPC)" --> SB
    DAT -- "HTTPS" --> API
    DAT -- "HTTP" --> EPS
    DAT -- "HTTPS" --> ANA
    PRES -- "mapa" --> GM
```

Las pantallas implementadas y sus rutas de navegación son:

**Tabla 3.** Pantallas y rutas de navegación de AguardApp

| Ruta | Pantalla | Función |
|---|---|---|
| `bienvenida` | Bienvenida | Presenta la app y pide el consentimiento (solo la primera vez). |
| `configurar_hogar` | Configurar hogar | Formulario del hogar con validaciones y hora del próximo llenado en formato 24 h. |
| `inicio` | Inicio | Saludo, tarjeta con el nivel de Mi depósito, acceso al registro de llenado, campana de notificaciones y accesos a Mapa, Represas, Ahorro, Liga del Agua, Recibos EPS, Mi familia y Avisos EPS. |
| `mi_deposito` | Mi depósito | Nivel, "Te alcanza hasta", próximo llenado, déficit, consumo, tarjeta del sensor del tanque y detector de fugas. |
| `registrar_llenado/{tipo}` | Registrar llenado | Llenado completo (confirmar) o parcial (con litros). |
| `que_recortar` | Qué recortar | Recomendaciones con litros según el hogar; lo marcado se guarda hasta el próximo llenado. |
| `me_quede_sin_agua` | Me quedé sin agua | "Se acabó ahora" o "Se acabó antes, a las HH:mm". |
| `avisos` | Avisos | Alertas de déficit, nivel bajo o falta de llenado; cada aviso lleva a la pantalla que lo resuelve. |
| `notificaciones` | Notificaciones | Historial de notificaciones recibidas, agrupado por día, con las no leídas resaltadas. |
| `mapa` | Puntos de cisterna | Mapa con las cisternas, su horario y estado, la lista de las más cercanas, el aviso "Antes de que se acabe", los distritos y los reportes de vecinos. |
| `represas` | Represas | Presas del departamento de Tacna según la ANA, en mapa y lista, disponibles sin conexión después de la primera carga. |
| `ahorro` | Ahorro (Guardián del Agua) | Misiones del día, racha, nivel, calendario y niveles del Guardián con su represa animada. |
| `liga` | Liga del Agua | Mi tanque, Mi consumo (gráfico semanal y tendencia), Mi puntaje, Ranking mensual de distritos y Duelos. |
| `recibos_eps` | Recibos EPS | Vinculación con la oficina virtual, último recibo, historial, evolución del consumo, meta mensual, PDF y lectura por foto. |
| `familia` | Mi familia | Crear la familia, invitar con código o QR, unirse y sincronizar el tanque compartido. |
| `cortes` | Avisos EPS | Comunicados de cortes y trabajos de la provincia de Tacna con filtros por sector EPS, tipo y periodo. |

### 5.3. Metodología de implementación (Documento de VISIÓN, SRS, SAD)

El desarrollo siguió el flujo de trabajo GitHub Flow (rama por funcionalidad, revisión por pares mediante pull requests y una rama principal protegida) y una arquitectura MVVM + DDD. La ingeniería de requisitos y el diseño se documentaron en tres entregables, adjuntos como anexos:

- **Documento de Visión (FD02):** define el posicionamiento, los interesados, las características y las restricciones del producto.
- **Documento SRS (FD03):** especifica los 22 requerimientos funcionales, los 8 no funcionales, las 21 reglas de negocio, los procesos y los modelos (casos de uso, clases y secuencia).
- **Documento SAD (FD04):** describe la arquitectura mediante el modelo de vistas 4+1 (casos de uso, lógica, implementación, procesos y despliegue).

**Figura 2.** Secuencia de entregables del proyecto

```mermaid
flowchart LR
    FD01["FD01<br/>Factibilidad"] --> FD02["FD02<br/>Visión"] --> FD03["FD03<br/>SRS"] --> FD04["FD04<br/>SAD"] --> DEV["Desarrollo<br/>(GitHub Flow)"] --> FD05["FD05<br/>Informe Final"]
```

Durante la implementación se tomaron estas decisiones:

1. **Migración a Android nativo:** el código de AguaTacna (Kotlin Multiplatform) se trasladó a un único módulo Android (`app`), reemplazando las piezas multiplataforma por sus equivalentes de Android.
2. **El depósito primero y sin conexión:** la primera versión se limitó al módulo Depósito con una base de datos local; los demás módulos se agregaron después como paquetes independientes (`feature/…`), sin cambiar el dominio del depósito.
3. **Nube solo para funciones opcionales:** Supabase se incorporó para la Liga del Agua, los reportes de vecinos, los puntos de cisterna y Mi familia. No hay cuentas: cada hogar se identifica con un código anónimo y el servidor solo expone funciones (RPC) con seguridad por fila.
4. **Base de datos versión 6:** a las tablas del depósito y del plan de recortes se sumaron las del Guardián (`guardian_aporte`, `guardian_memoria`), las represas (`presa`) y la bandeja de notificaciones (`notificacion_recibida`). Cada cambio de versión usa una migración automática de Room (`AutoMigration`) que conserva los datos, y los esquemas se exportan en `app/schemas/`.
5. **Privacidad reforzada:** el respaldo automático de Android está desactivado, la casilla de consentimiento de la bienvenida empieza sin marcar, la Liga pide un consentimiento propio y permite "Salir y borrar mis datos", y los reportes de vecinos nunca envían la ubicación.
6. **Mapa de cisternas:** Google Maps con los puntos leídos de la tabla `punto_cisterna` de Supabase y una copia local para usarlos sin internet; la lista de cisternas cercanas, el aviso "Antes de que se acabe" y los límites reales de los cinco distritos de Tacna.
7. **Sensor IoT del tanque:** un ESP32 con un sensor ultrasónico HC-SR04 mide el nivel. La aplicación lo lee de Firebase Realtime Database mediante su API REST (o del canal de ThingSpeak que el hogar configure en Mi familia) o directamente por Bluetooth Low Energy (la fuente activa se fija en el código) y registra cada lectura nueva como el nivel actual del depósito. Con el historial nocturno se detectan posibles fugas.
8. **Notificaciones y widget:** WorkManager revisa cada 30 minutos el nivel del tanque, los avisos de agua y la racha de ahorro, y además se hace una revisión inmediata, solo con datos del teléfono, cuando cambia Mi depósito. Las notificaciones enviadas se guardan en Room y se consultan desde la campana de Inicio. El widget 2x1 (Jetpack Glance) muestra el nivel del tanque y se actualiza cada hora.
9. **Liga del Agua:** el hogar marca el nivel de su tanque y la aplicación mide el consumo entre dos marcas. El puntaje semanal premia la mejora frente al consumo habitual, los retos de ahorro y la constancia; el ranking de distritos es mensual, usa la mediana de los hogares y pide al menos 5 hogares por distrito.
10. **Recibos EPS:** un conector lee el formulario de la oficina virtual de EPS Tacna, descarga el PDF del recibo y extrae el periodo, el consumo y el total a pagar dentro del teléfono (PDFBox y ML Kit). Como la oficina virtual solo responde por HTTP, el acceso sin cifrar se limita a ese único dominio y la pantalla advierte el riesgo antes de vincular la cuenta.
11. **Avisos EPS:** una API propia en Python (FastAPI y SQLite) reúne los comunicados de EPS Tacna, SUNASS y otras fuentes, y extrae el texto de las imágenes con OCR (Tesseract). La aplicación la consulta con Retrofit y filtra por sector EPS, tipo de aviso y periodo.
12. **Guardián del Agua y Mi familia:** el antiguo módulo de retos se convirtió en un sistema de misiones con XP, niveles y una represa que evoluciona; las misiones compartidas y el tanque pueden sincronizarse entre los teléfonos de la familia, que se unen con un código o un QR válido por 15 minutos.
13. **Diseño unificado:** Material 3 con la paleta azul propia, una escala tipográfica completa, componentes compartidos en `core/ui/componentes/` (accesos en cuadrícula y en fila con tonos de color) y animaciones suaves al presionar.
14. **Integración continua:** cada cambio en la rama principal ejecuta las pruebas unitarias en GitHub Actions y publica una versión con el APK y los informes en Word.

Al cierre de esta versión se cuenta con una aplicación funcional que permite configurar el hogar, registrar llenados, consultar el depósito y el déficit, ver qué recortar, declarar que se quedó sin agua y consultar los avisos del depósito, todo sin conexión. Con internet, además, muestra el mapa de cisternas con los reportes de los vecinos, toma el nivel real del tanque desde el sensor IoT, compite en la Liga del Agua, consulta los recibos y los avisos de EPS Tacna, comparte el tanque con la familia y muestra el estado de las represas. El código cuenta con 212 pruebas unitarias distribuidas en 35 archivos de prueba, que se ejecutaron sin fallos el 08/12/2026.

## 6. Cronograma

Cronograma del Proyecto AguardApp (agosto – diciembre 2026). Comienzo: mar 25/08/26 · Fin: vie 11/12/26.

**Tabla 4.** Cronograma del proyecto AguardApp

| # | Tarea | Duración | Comienzo | Fin | Predecesoras | Recursos |
|---|---|---|---|---|---|---|
| 1 | **1. Análisis** | **15 días** | **mar 25/08/26** | **vie 11/09/26** | | |
| 2 | Informe de Factibilidad (FD01) | 7 días | mar 25/08/26 | mié 02/09/26 | | Equipo Análisis |
| 3 | Documento de Visión (FD02) | 7 días | jue 03/09/26 | vie 11/09/26 | 2 | Equipo Análisis |
| 4 | **2. Diseño** | **20 días** | **lun 14/09/26** | **vie 09/10/26** | | |
| 5 | Documento SRS (FD03) | 10 días | lun 14/09/26 | vie 25/09/26 | 3 | Equipo Diseño |
| 6 | Documento SAD (FD04) | 10 días | lun 28/09/26 | vie 09/10/26 | 5 | Equipo Diseño |
| 7 | **3. Desarrollo** | **59 días** | **mar 15/09/26** | **vie 04/12/26** | | |
| 8 | Dominio y datos del Depósito | 21 días | mar 15/09/26 | mar 13/10/26 | | Equipo Desarrollo |
| 9 | Pantallas y navegación | 21 días | mar 15/09/26 | mar 13/10/26 | | Equipo Desarrollo |
| 10 | Migración a Android nativo y simplificación | 21 días | mar 22/09/26 | mar 20/10/26 | | Equipo Desarrollo |
| 11 | Integración con la base local (Room) | 14 días | mié 14/10/26 | lun 02/11/26 | 8 | Equipo Desarrollo |
| 12 | Mapa de cisternas y sensor IoT | 7 días | mar 03/11/26 | mié 11/11/26 | 11 | Equipo Desarrollo |
| 13 | Liga del Agua, ranking y reportes de vecinos | 14 días | jue 12/11/26 | mar 01/12/26 | 12 | Equipo Desarrollo |
| 14 | Recibos EPS y Avisos EPS | 6 días | lun 16/11/26 | lun 23/11/26 | 11 | Equipo Desarrollo |
| 15 | Widget, notificaciones y Mi familia | 10 días | vie 20/11/26 | jue 03/12/26 | 12 | Equipo Desarrollo |
| 16 | Guardián del Agua y represas | 8 días | mar 24/11/26 | jue 03/12/26 | 11 | Equipo Desarrollo |
| 17 | Sensor por Firebase y Bluetooth, y diseño unificado | 5 días | lun 30/11/26 | vie 04/12/26 | 12 | Equipo Desarrollo |
| 18 | **4. Cierre** | **15 días** | **lun 23/11/26** | **vie 11/12/26** | | |
| 19 | Pruebas e integración continua | 10 días | lun 23/11/26 | vie 04/12/26 | 14 | Equipo QA |
| 20 | Informe Final (FD05) | 4 días | lun 07/12/26 | jue 10/12/26 | 19 | Equipo Dirección |
| 21 | Puesta en producción | 0 días | vie 11/12/26 | vie 11/12/26 | 20 | Equipo TI |

**Figura 3.** Diagrama de Gantt del proyecto AguardApp

```mermaid
gantt
    todayMarker off
    title Cronograma del Proyecto AguardApp (agosto – diciembre 2026)
    dateFormat YYYY-MM-DD
    axisFormat %d/%m
    excludes weekends

    section 1. Análisis
    Informe de Factibilidad (FD01)   :t2, 2026-08-25, 7d
    Documento de Visión (FD02)       :t3, after t2, 7d

    section 2. Diseño
    Documento SRS (FD03)             :t5, 2026-09-14, 10d
    Documento SAD (FD04)             :t6, after t5, 10d

    section 3. Desarrollo
    Dominio y datos del Depósito     :t8, 2026-09-15, 21d
    Pantallas y navegación           :t9, 2026-09-15, 21d
    Migración a Android nativo       :t10, 2026-09-22, 21d
    Integración con Room             :t11, 2026-10-14, 14d
    Mapa de cisternas y sensor IoT   :t12, 2026-11-03, 7d
    Liga del Agua y reportes         :t13, 2026-11-12, 14d
    Recibos EPS y Avisos EPS         :t14, 2026-11-16, 6d
    Widget, notificaciones y familia :t15, 2026-11-20, 10d
    Guardián del Agua y represas     :t16, 2026-11-24, 8d
    Sensor Firebase/BLE y diseño     :t17, 2026-11-30, 5d

    section 4. Cierre
    Pruebas e integración continua   :t19, 2026-11-23, 10d
    Informe Final (FD05)             :t20, 2026-12-07, 4d
    Puesta en producción             :milestone, t21, 2026-12-11, 0d
```

## 7. Presupuesto

El presupuesto del proyecto, detallado en el Informe de Factibilidad, se resume a continuación. El costo principal corresponde al recurso humano, dado que las herramientas empleadas son gratuitas y los servicios en la nube (Supabase, Firebase y Google Maps) se usan dentro de su plan gratuito.

**Tabla 5.** Resumen del presupuesto del proyecto

| Categoría | Total (S/) |
|---|---:|
| Costos de personal (4 desarrolladores x 4 meses) | 16,000.00 |
| Costos generales (útiles, impresiones, equipo de pruebas) | 850.00 |
| Costos operativos durante el desarrollo (internet, energía) | 800.00 |
| Costos del ambiente (dominio) | 70.00 |
| **Inversión total del proyecto** | **17,720.00** |

**Figura 4.** Distribución del presupuesto del proyecto

```mermaid
pie showData
    title Presupuesto del proyecto (S/ 17,720.00)
    "Personal" : 16000
    "Generales" : 850
    "Operativos" : 800
    "Ambiente" : 70
```

## 8. Conclusión

- AguardApp responde a una necesidad real de la ciudad de Tacna: saber cuánta agua le queda al hogar y hasta cuándo le alcanza durante el racionamiento, y reunir en una sola aplicación la información que el hogar necesita para actuar a tiempo.
- El proyecto es viable y factible en las dimensiones técnica, económica, operativa, social, legal y ambiental, con indicadores financieros que respaldan la inversión (VAN positivo, TIR del 22.2 % y B/C de 1.14).
- Construir primero el módulo Depósito, local y sin cuentas, dio una base estable; sobre ella se sumaron doce funcionalidades como paquetes independientes sin cambiar el dominio del depósito, lo que confirma el valor de la arquitectura MVVM + DDD documentada en FD03 y FD04.
- Los servicios en la nube (Supabase y Firebase) se integraron sin servidor propio y sin cuentas de usuario, enviando solo datos anónimos y con consentimiento, lo que mantiene la solución alineada con la Ley N.° 29733.
- El prototipo IoT (ESP32 + sensor ultrasónico) demuestra que el nivel del tanque puede medirse en lugar de solo estimarse, tanto por internet como por Bluetooth, y que esa medición mejora el cálculo del depósito, las notificaciones y la detección de fugas.
- La Liga del Agua, el Guardián del Agua y la meta de consumo basada en los recibos convierten el ahorro en una actividad medible y compartida entre los hogares y los distritos.

## Recomendaciones

- Realizar un piloto con 20 a 30 hogares para validar la estimación del consumo, el puntaje de la Liga y la detección de fugas, y ajustar sus parámetros.
- Depurar los datos de prueba de Supabase antes del lanzamiento y vigilar la pausa por inactividad del plan gratuito.
- Gestionar con EPS Tacna la publicación de los puntos de cisterna oficiales y un acceso por HTTPS a su oficina virtual.
- Desplegar la API de avisos en un servidor con HTTPS y programar su importación periódica.
- Probar el sensor con un ESP32 y un sensor ultrasónico instalados en un tanque real durante varias semanas.
- Mantener las pruebas en dispositivos físicos de gama básica y ampliar las pruebas unitarias a las capas de datos.

## Bibliografía

- Congreso de la República del Perú. (2011). *Ley N.° 29733 – Ley de Protección de Datos Personales*. Lima, Perú.
- Kruchten, P. (1995). Architectural Blueprints — The 4+1 View Model of Software Architecture. *IEEE Software, 12*(6), 42–50.
- Evans, E. (2003). *Domain-Driven Design: Tackling Complexity in the Heart of Software*. Addison-Wesley.
- Sommerville, I. (2016). *Ingeniería de Software* (10.ª ed.). Pearson Educación.
- Pressman, R. S. (2014). *Ingeniería del Software: Un Enfoque Práctico* (8.ª ed.). McGraw-Hill.
- ISO/IEC. (2011). *ISO/IEC 25010:2011 – Systems and software engineering – SQuaRE*.

## Anexos

- **Anexo 01:** Informe de Factibilidad (FD01)
- **Anexo 02:** Documento de Visión (FD02)
- **Anexo 03:** Documento de Especificación de Requerimientos de Software (FD03)
- **Anexo 04:** Documento de Arquitectura de Software (FD04)
