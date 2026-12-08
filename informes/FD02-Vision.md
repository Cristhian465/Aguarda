# AguardApp — Documento de Visión

> **Universidad Privada de Tacna** · Facultad de Ingeniería · Escuela Profesional de Ingeniería de Sistemas
> **Curso:** Soluciones Móviles I · **Docente:** Mag. Alberto Johnatan Flor Rodríguez
> **Proyecto:** AguardApp: sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna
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

1. [Introducción](#1-introducción)
2. [Posicionamiento](#2-posicionamiento)
3. [Descripción de los interesados y usuarios](#3-descripción-de-los-interesados-y-usuarios)
4. [Vista General del Producto](#4-vista-general-del-producto)
5. [Características del producto](#5-características-del-producto)
6. [Restricciones](#6-restricciones)
7. [Rangos de calidad](#7-rangos-de-calidad)
8. [Precedencia y Prioridad](#8-precedencia-y-prioridad)
9. [Otros requerimientos del producto](#9-otros-requerimientos-del-producto)
10. [Conclusiones](#10-conclusiones)
11. [Recomendaciones](#11-recomendaciones)
12. [Bibliografía](#12-bibliografía)
13. [Webgrafía](#13-webgrafía)

---

## 1. Introducción

### 1.1. Propósito

El propósito de este documento es definir la visión del sistema AguardApp desde la perspectiva de sus interesados y usuarios, describiendo las necesidades, características y restricciones de alto nivel que debe satisfacer. Su correcta elaboración garantiza que todos los miembros del equipo comprendan el "qué" y el "por qué" del producto, alineando el desarrollo con el problema que se busca resolver.

### 1.2. Alcance

El alcance del proyecto AguardApp abarca el diseño, desarrollo e implantación de una aplicación Android nativa que ayude a los hogares de Tacna a gestionar el agua de su depósito y anticipar cuándo se quedarán sin agua durante el racionamiento.

**Dentro del alcance del proyecto se considera:**

- Gestión del depósito del hogar: nivel actual, hora de agotamiento, déficit hasta el próximo llenado y recomendaciones de recorte, sin conexión.
- Avisos dentro de la aplicación, notificaciones fuera de ella y un widget con el nivel del tanque.
- Mapa de los puntos de reparto de agua en cisterna, con los límites de los distritos y los reportes anónimos de los vecinos.
- Lectura del nivel real del tanque desde un sensor IoT (ESP32) por internet o por Bluetooth, y detección de posibles fugas.
- Liga del Agua: consumo del hogar, puntaje semanal y ranking mensual entre distritos.
- Recibos EPS (consulta de la oficina virtual, historial y meta de consumo) y Avisos EPS (comunicados de cortes de la provincia).
- Guardián del Agua (misiones de ahorro), Mi familia (tanque compartido entre teléfonos) y represas de Tacna.

**Fuera del alcance del proyecto se considera:**

- La consulta del sector y de los cronogramas oficiales por sector: el próximo llenado se calcula con la hora habitual que declara el hogar.
- El inicio de sesión con cuentas (Google u otras): el hogar se identifica con un código anónimo creado en el teléfono.
- Las notificaciones enviadas desde un servidor (push): se generan en el propio teléfono.
- La versión para iOS, el asistente hídrico con inteligencia artificial y la integración con los sistemas internos de EPS Tacna.

El proyecto se ejecuta durante el semestre académico 2026-II, con una inversión estimada de S/ 17,720.00 cubierta con recursos propios del equipo de desarrollo.

**Figura 1.** Alcance del proyecto

```mermaid
mindmap
  root((AguardApp))
    Dentro del alcance
      Depósito del hogar sin conexión
      Avisos, notificaciones y widget
      Mapa de cisternas y reportes de vecinos
      Sensor IoT del tanque y fugas
      Liga del Agua entre distritos
      Recibos y Avisos EPS
      Guardián, Mi familia y represas
    Fuera del alcance
      Cronogramas oficiales por sector
      Cuentas de usuario
      Notificaciones push desde un servidor
      iOS, asistente con IA e integración con EPS
```

### 1.3. Definiciones, Siglas y Abreviaturas

**Tabla 1.** Definiciones, siglas y abreviaturas

| Término | Definición |
|---|---|
| AguardApp | Nombre del sistema objeto del presente proyecto. |
| Depósito | Tanque, cisterna o bidones en que el hogar guarda agua. |
| Llenado | Momento en que llega el agua y el depósito se llena, total o parcialmente. |
| Déficit | Litros que faltarían para llegar al próximo llenado con el consumo actual. |
| Jetpack Compose | Biblioteca de Android para construir interfaces de forma declarativa. |
| MVVM + DDD | Arquitectura que separa la interfaz (Model-View-ViewModel) y organiza el dominio según el negocio. |
| Room | Biblioteca de persistencia local sobre SQLite en el dispositivo. |
| Supabase | Plataforma en la nube que provee PostgreSQL y funciones accesibles por API. |
| Firebase Realtime Database | Base de datos en la nube donde el sensor publica sus lecturas. |
| ESP32 | Microcontrolador con Wi-Fi y Bluetooth que mide el nivel del tanque. |
| BLE | Bluetooth Low Energy, conexión directa de bajo consumo entre el sensor y el teléfono. |
| EPS Tacna | Empresa Prestadora de Servicios de Saneamiento de Tacna. |
| Offline-first | Diseño en el que la base de datos local es la fuente de verdad. |
| ODS | Objetivos de Desarrollo Sostenible de las Naciones Unidas. |

### 1.4. Referencias

- Informe de Factibilidad (FD01), Versión 3.0, 2026.

### 1.5. Visión General

AguardApp surge como una respuesta tecnológica al racionamiento crónico del agua potable en la ciudad de Tacna. El sistema pone en manos del ciudadano información confiable y anticipada sobre el estado de su depósito, hasta cuándo le alcanza el agua, los cortes anunciados y la ubicación de las cisternas, operando sin conexión y sin cuenta de usuario. Este documento presenta el posicionamiento del producto, sus interesados y usuarios, sus características priorizadas y las restricciones que guían su construcción.

## 2. Posicionamiento

### 2.1. Oportunidad de negocio

Tacna, ubicada en una de las regiones más áridas del país, enfrenta un racionamiento sostenido del agua potable que afecta a la mayoría de sus hogares. Actualmente no existe una solución tecnológica que reúna el estado de la reserva del hogar, los avisos de cortes, la ubicación de las cisternas y el consumo facturado en una sola herramienta accesible y gratuita para el ciudadano.

La oportunidad se consolida en tres pilares:

- **Solución pionera:** no existe en Tacna una aplicación que combine la gestión del depósito del hogar, los avisos de cortes y los datos colaborativos de los vecinos.
- **Modelo replicable:** validado en Tacna, el modelo es replicable en otras ciudades del sur del país que también sufren racionamiento (Moquegua, Arequipa, Ilo).
- **Alineación con políticas públicas:** la solución se alinea con las políticas de gestión eficiente del recurso hídrico y con los Objetivos de Desarrollo Sostenible, y puede articularse con la EPS y la Sunass.

### 2.2. Definición del problema

Los hogares de Tacna no disponen de información clara y oportuna sobre el abastecimiento de agua ni de una herramienta para controlar su reserva, lo que genera desabastecimiento imprevisto, gastos de emergencia y desperdicio del recurso. La siguiente tabla resume los problemas identificados y la oportunidad que atiende AguardApp:

**Tabla 2.** Problemas identificados y oportunidad que atiende AguardApp

| Problema identificado | Impacto en el ciudadano | Oportunidad que atiende AguardApp |
|---|---|---|
| No saber cuánta agua queda en el depósito | Las familias se quedan sin agua de forma imprevista | Nivel actual, hora de agotamiento, avisos y sensor del tanque |
| Falta de control del consumo | Consumo sin planificación y desperdicio del recurso | Déficit, recomendaciones de recorte, Liga del Agua y meta de consumo |
| Información de cortes y cisternas dispersa | Desconfianza y mala planificación | Avisos EPS, mapa de cisternas y reportes de vecinos |
| Escasa cobertura de datos en sectores periféricos | Los más afectados quedan sin información | Depósito que funciona sin conexión (offline-first) |

**Figura 2.** Del problema a la solución

```mermaid
flowchart LR
    P1["No saber cuánta agua queda"] --> I1["Se quedan sin agua"] --> S1["Nivel, agotamiento, avisos y sensor"]
    P2["Falta de control del consumo"] --> I2["Consumo sin planificación"] --> S2["Recortes, Liga del Agua y meta"]
    P3["Información dispersa"] --> I3["Desconfianza"] --> S3["Avisos EPS, cisternas y reportes"]
    P4["Escasa cobertura de datos"] --> I4["Quedan sin información"] --> S4["Funciona sin conexión"]
```

## 3. Descripción de los interesados y usuarios

### 3.1. Resumen de los interesados

**Tabla 3.** Resumen de los interesados

| Interesado | Rol | Expectativas principales |
|---|---|---|
| Hogares de Tacna | Beneficiarios y usuarios | Saber cuánta agua les queda y no quedarse sin reserva |
| EPS Tacna | Fuente de los avisos de cortes y de los recibos | Difundir sus comunicados y mejorar la comunicación con el usuario |
| Sunass | Ente regulador y fuente de avisos | Mayor transparencia del servicio de agua |
| Equipo de desarrollo (UPT) | Analistas y desarrolladores | Entregar un producto funcional y un caso de éxito académico |
| Docente del curso | Supervisor académico | Verificar el cumplimiento de los objetivos del curso |

### 3.2. Resumen de los usuarios

**Tabla 4.** Resumen de los usuarios

| Usuario | Descripción | Frecuencia de uso |
|---|---|---|
| Jefe de hogar | Administra el depósito, registra los llenados y consulta hasta cuándo alcanza el agua | Diaria |
| Integrante de la familia | Comparte el tanque desde su teléfono con Mi familia | Frecuente |
| Vecino colaborador | Reporta si falta el agua o si llegó la cisterna en su zona | Ocasional |

**Figura 3.** Usuarios e interesados de AguardApp

```mermaid
flowchart TB
    APP(("AguardApp"))
    subgraph Usuarios
        JH["Jefe de hogar<br/>(uso diario)"]
        IF["Integrante de la familia<br/>(uso frecuente)"]
        VC["Vecino colaborador<br/>(uso ocasional)"]
    end
    subgraph Interesados
        EPS["EPS Tacna<br/>Avisos y recibos"]
        SUN["Sunass<br/>Ente regulador"]
        DEV["Equipo UPT<br/>Desarrollo"]
        DOC["Docente<br/>Supervisor"]
    end
    JH --> APP
    IF --> APP
    VC --> APP
    EPS -. comunicados y recibos .-> APP
    SUN -. avisos de interrupción .-> APP
    DEV -- construye --> APP
    DOC -. supervisa .-> DEV
```

### 3.3. Entorno de usuario

**Jefe de hogar**

- Adulto entre 25 y 60 años, con manejo básico de un teléfono inteligente y aplicaciones cotidianas.
- Necesidad: conocer de un vistazo cuánta agua le queda y hasta cuándo, y recibir un aviso antes de quedarse sin agua.

**Integrante de la familia**

- Persona que vive en el mismo hogar y usa su propio teléfono.
- Necesidad: ver el mismo tanque y registrar los llenados sin repetir la configuración.

**Vecino colaborador**

- Usuario de la misma zona dispuesto a reportar si falta el agua o si llegó la cisterna.
- Necesidad: reportar con un solo toque, de forma rápida y anónima.

**Adulto mayor o con baja alfabetización digital**

- Persona con uso muy básico del teléfono.
- Necesidad: interfaz simple, textos claros, iconos grandes y un widget que muestre el nivel sin abrir la aplicación.

### 3.4. Perfiles de los interesados

**Hogares de Tacna**

- Responsables de administrar el agua del hogar durante el racionamiento.
- Expectativa: previsibilidad del abastecimiento y ahorro de agua. Restricción: teléfonos de gama básica y cobertura de datos limitada.

**Equipo de desarrollo (UPT)**

- Integrantes: Mamani (Recibos EPS, Mi familia y Represas), Jahuira (Mapa y Liga del Agua), Sierra (Depósito, Sensor y Notificaciones), Llica (Avisos EPS y Guardián del Agua).
- Expectativa: entregar un producto funcional dentro del semestre 2026-II. Restricción: recursos propios limitados y tiempo del curso.

### 3.5. Perfiles de los Usuarios

**Tabla 5.** Perfiles de los usuarios

| Perfil | Conocimientos requeridos | Interacción típica |
|---|---|---|
| Jefe de hogar | Manejo básico de smartphone y apps | Configura el hogar, registra llenados y consulta el depósito, los avisos y las cisternas |
| Integrante de la familia | Manejo básico de smartphone | Se une con un código o QR y ve el tanque compartido |
| Vecino colaborador | Manejo básico de smartphone | Reporta el estado del agua o de la cisterna con un toque |
| Usuario con baja alfabetización digital | Uso muy básico del teléfono | Consulta el nivel en el widget y en la pantalla de Inicio |

### 3.6. Necesidades de los interesados y usuarios

**Tabla 6.** Necesidades de los interesados y usuarios

| Necesidad | Prioridad |
|---|---|
| Conocer cuánta agua le queda y hasta cuándo alcanza | Alta |
| Saber cuántos litros faltan para llegar al próximo llenado y qué recortar | Alta |
| Operar sin conexión a internet | Alta |
| Recibir avisos antes de quedarse sin agua | Alta |
| Ubicar los puntos de cisterna y conocer los cortes anunciados | Media |
| Medir el nivel real del tanque con un sensor | Media |
| Consultar los recibos y controlar el consumo | Media |
| Participar en la Liga del Agua, las misiones de ahorro y los reportes de vecinos | Baja |

## 4. Vista General del Producto

### 4.1. Perspectiva del producto

AguardApp es un producto autónomo que opera como una aplicación Android nativa. No depende de sistemas preexistentes en el hogar del usuario: la base de datos local del teléfono es la fuente de verdad del depósito, y los módulos opcionales se conectan con servicios externos: Supabase (Liga del Agua, reportes, cisternas y Mi familia), Firebase o Bluetooth (sensor del tanque), Google Maps (mapas), la oficina virtual de EPS Tacna (recibos), la API propia de avisos de cortes y la API de la Autoridad Nacional del Agua (represas).

**Figura 4.** Perspectiva del producto

```mermaid
flowchart LR
    U["Usuario"] --> APP
    subgraph DEV["Teléfono Android"]
        APP["AguardApp<br/>(Kotlin + Compose)"]
        DB[("Room<br/>Fuente de verdad")]
        APP <--> DB
    end
    APP -- "datos anónimos" --> SB[("Supabase")]
    APP -- "lecturas" --> FB[("Firebase")]
    ESP["Sensor ESP32"] -- "Wi-Fi" --> FB
    ESP -. "Bluetooth" .-> APP
    APP -- "mapas" --> MAP["Google Maps"]
    APP -- "avisos" --> AV["API de avisos"]
    APP -- "recibos" --> EPS["Oficina virtual EPS"]
```

### 4.2. Resumen de capacidades

- Gestión del depósito del hogar: nivel actual, hora de agotamiento, déficit y recomendaciones de recorte, sin conexión.
- Avisos dentro de la aplicación, notificaciones con la aplicación cerrada y widget del tanque.
- Lectura del nivel real del tanque desde un sensor IoT y detección de posibles fugas.
- Ubicación de los puntos de cisterna en un mapa, con los reportes de los vecinos.
- Liga del Agua, Guardián del Agua y meta de consumo para promover el ahorro.
- Consulta de los recibos y de los avisos de cortes de EPS Tacna, y estado de las represas.
- Mi familia: tanque compartido entre los teléfonos del hogar.

### 4.3. Suposiciones y dependencias

- Los usuarios cuentan con un teléfono Android 7.0 o superior.
- Supabase y Firebase se mantienen disponibles en su plan gratuito durante el desarrollo y el piloto.
- EPS Tacna no publica cronogramas por sector consultables; el próximo llenado se calcula con la hora habitual que declara el hogar.
- Los avisos de cortes dependen de las publicaciones de EPS Tacna, SUNASS y Facebook, y los recibos, de la oficina virtual pública de EPS Tacna.
- El sensor del tanque es opcional; sin él, el nivel se estima con los llenados registrados.

### 4.4. Costos y precios

Los costos del proyecto se determinaron en el Informe de Factibilidad (FD01, Versión 3.0, 2026). Al emplearse herramientas gratuitas y de código abierto, el costo principal corresponde al recurso humano. El resumen es el siguiente:

**Tabla 7.** Resumen de costos del proyecto

| Categoría | Total (S/) |
|---|---:|
| Costos de personal | 16,000.00 |
| Costos generales | 850.00 |
| Costos operativos durante el desarrollo | 800.00 |
| Costos del ambiente | 70.00 |
| **Inversión total del proyecto** | **17,720.00** |

### 4.5. Licenciamiento e instalación

AguardApp se distribuye como una aplicación gratuita para los hogares de Tacna. El sistema se construye con software libre y de código abierto, y con servicios en su plan gratuito, utilizados conforme a sus licencias y condiciones de uso, por lo que no requiere la compra de licencias comerciales. El código fuente es propiedad del equipo de desarrollo y se documenta para su posible registro. La instalación se realiza con el APK que GitHub Actions publica en cada versión.

## 5. Características del producto

Los requerimientos del producto se priorizan con el método **MoSCoW**.

**MUST (Indispensables)**

- Configuración del hogar y registro de llenados.
- Cálculo del nivel actual, de la hora de agotamiento y del déficit hasta el próximo llenado.
- Recomendaciones de recorte y declaración de "me quedé sin agua" para aprender el consumo real.
- Operación sin conexión con base de datos local (Room) como fuente de verdad.

**SHOULD (Importantes)**

- Avisos del depósito, notificaciones fuera de la aplicación y widget del tanque.
- Mapa de puntos de cisterna y lectura del nivel desde el sensor IoT.
- Consulta de los avisos de cortes y de los recibos de EPS Tacna.

**COULD (Opcionales)**

- Liga del Agua, reportes de vecinos y Guardián del Agua.
- Mi familia, detección de fugas y represas de Tacna.

**Figura 5.** Priorización MoSCoW de las características

```mermaid
mindmap
  root((MoSCoW))
    MUST
      Configurar el hogar
      Registrar llenados
      Nivel, agotamiento y déficit
      Recortes y me quedé sin agua
      Operación sin conexión
    SHOULD
      Avisos, notificaciones y widget
      Mapa de cisternas
      Sensor IoT del tanque
      Avisos y recibos de EPS
    COULD
      Liga del Agua y reportes
      Guardián del Agua
      Mi familia y fugas
      Represas de Tacna
```

## 6. Restricciones

- El proyecto debe ejecutarse durante el semestre 2026-II, con una inversión que no exceda S/ 17,720.00, cubierta con recursos propios.
- La aplicación debe ser compatible con dispositivos Android 7.0 o superior, sin requerir hardware de gama alta.
- La solución debe construirse con tecnologías gratuitas o en su plan gratuito (Kotlin, Jetpack Compose, Room, Koin, Retrofit, Supabase, Firebase y Google Maps).
- La arquitectura debe ser MVVM + DDD, con la capa de dominio independiente de Android.
- La gestión del depósito no debe depender de internet ni de una cuenta de usuario.

## 7. Rangos de calidad

- La gestión del depósito debe funcionar en su totalidad sin conexión, tomando los datos locales como fuente de verdad.
- Las pantallas deben responder en un máximo de 2 segundos en condiciones normales, con los cálculos hechos en el propio teléfono.
- La lógica del dominio debe estar cubierta por pruebas automáticas que se ejecuten en cada cambio.
- El ranking de la Liga del Agua debe usar la mediana y exigir al menos 5 hogares por distrito, y un reporte de vecinos debe confirmarse por al menos 2 hogares, para resistir datos erróneos.
- La privacidad debe garantizarse enviando a la nube solo datos anónimos y con consentimiento, nunca la ubicación del usuario.

## 8. Precedencia y Prioridad

Los requerimientos se priorizan con el método MoSCoW. Tienen máxima prioridad (MUST) las funcionalidades del módulo Depósito: configurar el hogar, registrar llenados, calcular el nivel y el déficit, y recomendar recortes, todo sin conexión. Estas capacidades constituyen el producto mínimo viable. Los avisos, las notificaciones, el mapa, el sensor y los servicios de EPS (SHOULD) se abordan una vez consolidado el depósito, y las funciones opcionales (COULD), como la Liga del Agua, el Guardián del Agua y Mi familia, se implementan si el tiempo y los recursos lo permiten.

**Figura 6.** Orden de prioridad

```mermaid
flowchart LR
    M["MUST<br/>Depósito sin conexión"] --> S["SHOULD<br/>Avisos, mapa, sensor y EPS"] --> C["COULD<br/>Liga, Guardián y familia"]
```

## 9. Otros requerimientos del producto

### a) Estándares legales

- **Ley N.° 29733 – Protección de Datos Personales:** el sistema aplica la privacidad por diseño: el depósito se guarda solo en el teléfono, lo que se envía a la nube es anónimo y con consentimiento, y el usuario puede borrar lo enviado desde la aplicación.
- **Licenciamiento y propiedad intelectual:** se emplea software libre conforme a sus licencias y servicios externos según sus condiciones de uso; el código fuente es propiedad del equipo y se documenta para su eventual registro.

### b) Estándares de comunicación

- **Comunicación app – nube:** protocolo HTTPS con TLS 1.2 o superior.
- **Acceso a datos en la nube:** API REST de Supabase (PostgREST y funciones RPC) y API REST de Firebase Realtime Database.
- **Comunicación con el sensor:** Bluetooth Low Energy, con el texto `porcentaje;distanciaCm`.

### c) Estándares de cumplimiento de la plataforma

- **Aplicación móvil:** lineamientos de Material Design 3 y políticas de Google Play para Android.
- Interfaz construida con Jetpack Compose, con permisos opcionales que se piden con una explicación.

### d) Estándares de calidad y seguridad

- **Calidad:** aplicación de la norma ISO/IEC 25010 para evaluar funcionalidad, usabilidad, fiabilidad y mantenibilidad; gestión del código con Git y revisión por pares; pruebas automáticas en GitHub Actions.
- **Seguridad:** tablas de Supabase sin acceso directo, solo mediante funciones que validan cada envío; identidad del hogar mediante un UUID local e inmutable; cifrado de datos en tránsito con HTTPS/TLS; respaldo automático desactivado y versionado del esquema local con migraciones automáticas.

## 10. Conclusiones

El sistema AguardApp constituye una solución tecnológica pertinente, viable y alineada con una necesidad real de la ciudad de Tacna: gestionar la reserva domiciliaria de agua y anticipar la falta de agua durante el racionamiento.

El análisis de viabilidad técnica, económica, operativa, legal, social y ambiental realizado en el Informe de Factibilidad (FD01) respalda la decisión de avanzar al desarrollo, con una inversión estimada de S/ 17,720.00. La aplicación terminada, centrada en el módulo Depósito y ampliada con módulos opcionales, cumple la visión planteada sin depender de internet ni de cuentas de usuario.

## 11. Recomendaciones

- Mantener la metodología ágil con entregas parciales que permitan validar las funcionalidades con usuarios reales.
- Gestionar con EPS Tacna la publicación de cronogramas por sector, para calcular el próximo llenado sin depender de la hora que declara el hogar.
- Realizar pruebas en dispositivos físicos y con el sensor instalado en un tanque real.
- Reclutar entre 20 y 30 hogares piloto para validar la Liga del Agua y los reportes de vecinos, y medir los indicadores de impacto.
- Documentar adecuadamente el código fuente y mantener las pruebas automáticas en cada cambio.

## 12. Bibliografía

- Congreso de la República del Perú. (2011). *Ley N.° 29733 – Ley de Protección de Datos Personales*. Lima, Perú.
- Sommerville, I. (2016). *Ingeniería de Software* (10.ª ed.). Pearson Educación.
- Pressman, R. S. (2014). *Ingeniería del Software: Un Enfoque Práctico* (8.ª ed.). McGraw-Hill.
- ISO/IEC. (2011). *ISO/IEC 25010:2011 – Systems and software engineering – SQuaRE*. Ginebra, Suiza.
- Superintendencia Nacional de Servicios de Saneamiento (Sunass). (s. f.). *Información sobre el servicio de agua potable en Tacna*.

## 13. Webgrafía

- Documentación de Kotlin para Android: <https://developer.android.com/kotlin>
- Documentación de Jetpack Compose: <https://developer.android.com/compose>
- Documentación de Room (Android): <https://developer.android.com/training/data-storage/room>
- Documentación oficial de Supabase: <https://supabase.com/docs>
- Documentación de Firebase Realtime Database: <https://firebase.google.com/docs/database>
- Documentación de Maps Compose: <https://developers.google.com/maps/documentation/android-sdk/maps-compose>
