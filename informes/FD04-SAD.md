# FD04 — Documento de Arquitectura de Software (SAD)

## Proyecto AguardApp

**Sistema:** AguardApp — sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna.  
**Curso:** Soluciones Móviles I  
**Docente:** Mag. Alberto Johnatan Flor Rodríguez  
**Versión:** 3.0  
**Fecha:** 08/12/2026  
**Lugar:** Tacna — Perú, 2026

### Integrantes

- Jahuira Pilco, Dayan Elvis (2022075749)
- Llica Mamani, Jimmy Mijair (2023076789)
- Mamani Cori, Cristhian Carlos (2023077282)
- Sierra Ruiz, Iker Alberto (2023077090)

---

## Control de versiones

| Versión | Hecha por | Revisada por | Aprobada por | Fecha | Motivo |
|---|---|---|---|---|---|
| 1.0 | DJ - JL - CM - IS | AFR | AFR | 30/09/2026 | Versión 1 |
| 2.0 | DJ - JL - CM - IS | - | - | 11/11/2026 | Versión 2 |
| 3.0 | DJ - JL - CM - IS | - | - | 08/12/2026 | Versión 3 |

---

# 1. Introducción

## 1.1. Propósito — Modelo 4+1

Este documento presenta una visión global de la arquitectura del sistema AguardApp utilizando el modelo de vistas 4+1 de Kruchten. Describe las decisiones arquitectónicas significativas mediante cinco vistas complementarias: casos de uso, lógica, implementación o desarrollo, procesos y despliegue físico.

**Figura 1.** Vistas del modelo 4+1

```mermaid
flowchart TB
    UC[Vista de Casos de Uso] --> LOG[Vista Lógica]
    UC --> DEV[Vista de Implementación]
    UC --> PROC[Vista de Procesos]
    UC --> DEP[Vista de Despliegue]
    LOG <--> DEV
    LOG <--> PROC
    DEV <--> DEP
    PROC <--> DEP
```

## 1.2. Alcance

El documento describe la arquitectura de AguardApp, una aplicación Android nativa de un solo módulo (`app`) organizada en doce paquetes de funcionalidad (`feature/…`). El núcleo es el módulo Depósito, que funciona sin conexión sobre Room. A su alrededor se suman: el mapa de cisternas con reportes de vecinos (Google Maps y Supabase), el sensor del tanque (ESP32 por Firebase, ThingSpeak o Bluetooth Low Energy) con detección de fugas, la Liga del Agua con ranking de distritos (Supabase), Recibos EPS (oficina virtual de EPS Tacna), Avisos EPS (API propia con FastAPI), las notificaciones con WorkManager, el widget con Jetpack Glance, Mi familia y el Guardián del Agua (sincronizados con Supabase) y las represas de Tacna (Autoridad Nacional del Agua). El documento cubre la organización en capas y paquetes, la interacción entre objetos, el modelo de datos, los componentes, los procesos y el despliegue.

## 1.3. Definiciones, siglas y abreviaturas

**Tabla 1.** Definiciones, siglas y abreviaturas

| Término | Definición |
|---|---|
| SAD | Software Architecture Document (Documento de Arquitectura de Software). |
| Modelo 4+1 | Modelo de Kruchten con cinco vistas arquitectónicas complementarias. |
| MVVM | Model-View-ViewModel, patrón de la capa de presentación. |
| DDD | Domain-Driven Design: el código se organiza alrededor del dominio (modelos, repositorios y casos de uso). |
| Jetpack Compose | Kit de interfaz declarativa de Android. |
| Room | Biblioteca de persistencia local sobre SQLite. |
| Koin | Biblioteca de inyección de dependencias para Kotlin. |
| Retrofit | Cliente HTTP para Android que convierte una API REST en una interfaz de Kotlin. |
| WorkManager | Biblioteca de Android que ejecuta tareas periódicas aunque la aplicación esté cerrada. |
| Jetpack Glance | Biblioteca para construir widgets de la pantalla de inicio con un estilo similar a Compose. |
| Supabase | Servicio en la nube con base de datos PostgreSQL; la aplicación llama a sus funciones (RPC) mediante REST con una clave pública (anon) y seguridad por fila. |
| RPC | Llamada a una función almacenada en la base de datos de Supabase. |
| IoT | Internet de las cosas: dispositivos físicos que envían datos por internet. |
| ESP32 | Microcontrolador con WiFi y Bluetooth que lee el sensor ultrasónico HC-SR04 del tanque. |
| BLE | Bluetooth Low Energy: Bluetooth de bajo consumo con el que el ESP32 envía la lectura directamente al teléfono. |
| Firebase Realtime Database | Base de datos en la nube de Google donde el ESP32 guarda las mediciones del sensor; la aplicación las lee mediante su API REST. |
| ThingSpeak | Servicio IoT de canales de datos; el hogar puede configurar su propio canal en Mi familia. |
| FastAPI | Framework de Python con el que se construyó la API de avisos de agua y saneamiento. |
| EPS Tacna | Empresa prestadora de servicios de agua potable y saneamiento de Tacna. |
| ANA | Autoridad Nacional del Agua; publica el inventario de presas. |
| Android Keystore | Almacén de claves del sistema Android, usado para cifrar la sesión de EPS. |
| UiState | Clase de datos con todo lo que una pantalla necesita mostrar. |
| QA | Quality Attribute (atributo de calidad del software). |

## 1.4. Organización del documento

El documento se organiza en cuatro secciones: introducción; objetivos y restricciones arquitectónicas; representación de la arquitectura mediante las vistas del modelo 4+1; y atributos de calidad del software.

---

# 2. Objetivos y restricciones arquitectónicas

## 2.1. Priorización de requerimientos

### 2.1.1. Requerimientos funcionales

**Tabla 2.** Requerimientos funcionales priorizados

| ID | Descripción | Prioridad |
|---|---|---|
| RF-01 | Mostrar la bienvenida y pedir el consentimiento la primera vez | Alta |
| RF-02 | Configurar el hogar (depósito, habitantes, hábitos y hora del próximo llenado) | Alta |
| RF-03 | Registrar un llenado completo o parcial | Alta |
| RF-04 | Consultar el depósito: nivel, hasta cuándo alcanza y consumo | Alta |
| RF-05 | Calcular el déficit hasta el próximo llenado | Alta |
| RF-06 | Recomendar recortes de consumo | Media |
| RF-07 | Declarar que se quedó sin agua y ajustar el consumo | Media |
| RF-08 | Operar sin conexión en la gestión del depósito | Alta |
| RF-09 | Consultar los avisos del depósito (déficit, nivel bajo, sin llenado) | Media |
| RF-10 | Consultar el mapa de cisternas | Media |
| RF-11 | Consultar el nivel del sensor del tanque | Media |
| RF-12 | Completar misiones del Guardián del Agua | Media |
| RF-13 | Ver el nivel del tanque en un widget | Baja |
| RF-14 | Consultar avisos de agua y saneamiento | Media |
| RF-15 | Recibir notificaciones fuera de la app | Media |
| RF-16 | Medir el consumo en la Liga del Agua | Media |
| RF-17 | Competir en el ranking de distritos | Media |
| RF-18 | Reportar el estado del agua | Media |
| RF-19 | Consultar los recibos de EPS Tacna | Media |
| RF-20 | Compartir el tanque con la familia | Baja |
| RF-21 | Consultar las represas de Tacna | Baja |
| RF-22 | Detectar posibles fugas | Baja |

### 2.1.2. Requerimientos no funcionales — atributos de calidad

**Tabla 3.** Requerimientos no funcionales priorizados

| ID | Atributo | Descripción | Prioridad |
|---|---|---|---|
| RNF-01 | Disponibilidad | Depósito, avisos del depósito y Guardián del Agua al 100 % sin conexión, con Room como única fuente de verdad; las funciones en línea muestran el motivo y la última copia guardada. | Alta |
| RNF-02 | Rendimiento | Respuesta de las pantallas en menos de 2 s; cálculos en el dispositivo y red fuera del hilo principal. | Media |
| RNF-03 | Privacidad y seguridad | Sin cuentas; UUID local y código anónimo ante la nube; consentimiento para la Liga; sesión de EPS cifrada con Android Keystore; respaldo automático desactivado. | Alta |
| RNF-04 | Usabilidad y accesibilidad | Material 3, una sola familia tipográfica, botones grandes y errores claros debajo de cada campo. | Alta |
| RNF-05 | Compatibilidad | Android 7.0 (API 24) o superior; probado contra la API 36. | Media |
| RNF-06 | Mantenibilidad | MVVM + DDD; dominio en Kotlin puro; un paquete por funcionalidad; Koin por módulos; pruebas unitarias del dominio. | Alta |
| RNF-07 | Exactitud del cálculo | Consumo estimado con el historial real y tope ante errores del usuario. | Alta |
| RNF-08 | Consumo de batería y datos | Sensor cada 20 s solo con Mi depósito visible, notificaciones cada 30 min y widget cada hora. | Media |

## 2.2. Restricciones

- La gestión del depósito debe funcionar sin conexión, con la base de datos local como única fuente de verdad.
- El dominio (`domain/`) no puede depender de Android, Room ni Koin: es Kotlin puro.
- Solo se usan tecnologías gratuitas y servicios en su cuota gratuita: Google Maps, Supabase, Firebase, ThingSpeak y el servicio de mapas de la ANA. El único servicio propio es la API de avisos (FastAPI + SQLite), que solo publica comunicados.
- No hay cuentas de usuario: el hogar se identifica con un UUID local y, ante Supabase, con un token anónimo o con el código secreto de la familia.
- Las claves de los servicios están en el código: la de Google Maps en `AndroidManifest.xml`; la URL y la clave anon de Supabase en `SupabaseApi.kt`; la URL de Firebase del sensor en `SensorTanqueApi.kt`; y la URL de la API de avisos en `ModuloCortes.kt`. No se usa `BuildConfig` ni archivos de propiedades.
- El tráfico HTTP sin cifrar está bloqueado (`network_security_config.xml`), salvo para el host de la oficina virtual de EPS Tacna, que solo atiende por HTTP.
- El esquema de `aguardapp.db` se exporta en `app/schemas/` (versiones 1 a 6) y cada cambio se aplica con `AutoMigration`, que conserva los datos.
- Las pantallas no contienen lógica de negocio: solo pintan el `UiState` y llaman funciones del ViewModel.

---

# 3. Representación de la arquitectura del sistema

## 3.1. Vista de casos de uso

El actor principal es el jefe de hogar, que usa la aplicación en su propio teléfono; el integrante de la familia se une al hogar desde otro teléfono. Participan como actores secundarios el sensor del tanque, Supabase, la oficina virtual de EPS Tacna, la API de avisos y el servicio de la ANA.

**Figura 2.** Casos de uso del sistema

```mermaid
flowchart LR
    JH(["Jefe de hogar"])
    FAMI(["Integrante<br/>de la familia"])

    subgraph SYS["Sistema AguardApp"]
        direction TB
        CU01(["CU-01 Ver bienvenida y aceptar"])
        CU02(["CU-02 Configurar el hogar"])
        CU03(["CU-03 Registrar llenado"])
        CU04(["CU-04 Consultar mi depósito"])
        CU05(["CU-05 Consultar qué recortar"])
        CU06(["CU-06 Declarar que se quedó sin agua"])
        CU07(["CU-07 Consultar avisos"])
        CU08(["CU-08 Consultar el mapa de cisternas"])
        CU09(["CU-09 Consultar el nivel del sensor"])
        CU10(["CU-10 Medir el consumo en la Liga"])
        CU11(["CU-11 Competir en el ranking"])
        CU12(["CU-12 Reportar el estado del agua"])
        CU13(["CU-13 Consultar los recibos EPS"])
        CU14(["CU-14 Completar misiones del Guardián"])
        CU15(["CU-15 Consultar avisos EPS"])
        CU16(["CU-16 Compartir el tanque con la familia"])
        CU17(["CU-17 Consultar las represas"])
        CU18(["CU-18 Revisar notificaciones"])
    end

    SEN(["Sensor del tanque"])
    NUBE(["Supabase"])
    EPSP(["Oficina virtual EPS"])
    API(["API de avisos"])
    ANA(["Servicio de la ANA"])

    JH --> CU01 & CU02 & CU03 & CU04 & CU05 & CU06 & CU07 & CU08 & CU09
    JH --> CU10 & CU11 & CU12 & CU13 & CU14 & CU15 & CU16 & CU17 & CU18
    FAMI --> CU16
    CU05 -. "«extend»" .-> CU04
    CU09 -. "«extend»" .-> CU04
    CU12 -. "«extend»" .-> CU08
    CU09 --- SEN
    CU08 & CU11 & CU12 & CU14 & CU16 --- NUBE
    CU13 --- EPSP
    CU15 & CU18 --- API
    CU17 --- ANA
```

## 3.2. Vista lógica

### 3.2.1. Diagrama de subsistemas / paquetes

Cada funcionalidad es un paquete `feature/…` con sus capas `domain`, `data` y `presentation`; las más pequeñas reúnen el dominio en uno o dos archivos. El paquete `core` contiene lo común: arranque, navegación, base de datos, inyección de dependencias y tema visual.

**Figura 3.** Diagrama de paquetes

```mermaid
flowchart TB
  subgraph APP[Aplicación AguardApp - módulo app]
    MAIN[AguardApplication / MainActivity / App]
    subgraph CORE[core]
      NAV[navigation: Rutas, AppNavHost, InicioScreen, InicioViewModel]
      DI[di: AppModule y siete archivos Modulo*]
      DB[db: AguardAppDatabase]
      DATA[data: Usuario]
      UI[ui: theme y componentes]
      UTIL[util: Reloj y UUID]
    end
    subgraph AGUA[Gestión del agua en casa]
      BIEN[bienvenida]
      DEP[deposito]
      SEN[sensor]
      WID[widget]
      NOT[notificaciones]
    end
    subgraph AHO[Ahorro y comunidad]
      AHORRO[ahorro: Guardián del Agua]
      LIGA[liga: Liga del Agua y ranking]
      FAM[familia: Mi familia]
    end
    subgraph INFO[Información de la ciudad]
      MAPA[mapa: cisternas, distritos y reportes]
      CORTES[cortes: Avisos EPS]
      EPS[eps: Recibos EPS]
      REP[represas]
    end

    MAIN --> NAV
    MAIN --> DI
    NAV --> AGUA
    NAV --> AHO
    NAV --> INFO
    DI --> DB
    SEN --> DEP
    WID --> SEN
    WID --> DEP
    NOT --> DEP
    NOT --> SEN
    NOT --> CORTES
    NOT --> AHORRO
    LIGA --> DEP
    LIGA --> EPS
    LIGA --> AHORRO
    MAPA --> DEP
    MAPA --> LIGA
    FAM --> DEP
    AHORRO --> FAM
    AHORRO --> SEN
    SEN --> FAM
    BIEN --> DATA
  end
```

Las flechas indican qué paquete usa a otro. Las dependencias entre funcionalidades se hacen siempre a través de las interfaces del dominio (por ejemplo, `DepositoRepository` o `SensorRepository`), nunca a través de las clases de datos.

### 3.2.2. Diagramas de secuencia — vista de diseño

#### Módulo 1: Inicio y bienvenida

##### 1.1. Inicio de la aplicación y elección de la primera pantalla

**Figura 4.** Secuencia de inicio de la aplicación

```mermaid
sequenceDiagram
    actor U as Usuario
    participant APP as AguardApplication
    participant DI as AppModule
    participant DB as AguardAppDatabase
    participant WM as WorkManager
    participant MA as MainActivity / App
    participant IVM as InicioViewModel
    participant NAV as AppNavHost
    U->>APP: Abre la aplicación
    APP->>DI: iniciarAplicacion(context)
    DI->>DB: crear(context)
    DI->>DB: usuarioDao().obtener()
    alt Primera vez
        DI->>DB: guardar(UsuarioEntity(nuevoUuid()))
    end
    DI-->>APP: Koin iniciado con los diez módulos
    APP->>WM: programarRevisionNotificaciones() cada 30 min
    APP->>MA: onCreate() → setContent { App() }
    MA->>IVM: crea y observa uiState
    IVM->>DB: usuarioDao().observarBienvenidaCompletada().first()
    IVM->>DB: perfil del hogar
    alt Bienvenida pendiente
        IVM-->>NAV: rutaInicial = bienvenida
    else Hogar sin configurar
        IVM-->>NAV: rutaInicial = configurar_hogar
    else Todo listo
        IVM-->>NAV: rutaInicial = inicio
    end
    MA->>NAV: AppNavHost(rutaInicial)
```

##### 1.2. Aceptar y empezar

**Figura 5.** Secuencia de aceptación de la bienvenida

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as BienvenidaScreen
    participant VM as BienvenidaViewModel
    participant DAO as UsuarioDao
    participant NAV as AppNavHost
    Note over S: La casilla empieza sin marcar y "Empezar" está deshabilitado
    U->>S: Marca el consentimiento
    S->>VM: onAlternarConsentimiento()
    VM-->>S: consentimiento = true ("Empezar" se habilita)
    U->>S: Toca "Empezar"
    S->>VM: onEmpezar()
    VM->>DAO: completarBienvenida()
    DAO-->>VM: OK
    VM-->>S: uiState.listo = true
    S->>NAV: onListo()
    NAV-->>U: Configurar hogar (o Inicio si ya había perfil)
```

#### Módulo 2: Depósito

##### 2.1. Configuración del hogar

**Figura 6.** Secuencia de configuración del hogar

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as ConfiguracionScreen
    participant VM as ConfiguracionViewModel
    participant EC as EstimarConsumo
    participant R as DepositoRepositoryImpl
    participant DAO as DepositoDao
    U->>S: Elige tipo, capacidad y hora (4 números, 24 h)
    S->>VM: onTipoChange() / onCapacidadChange() / onHoraChange()
    U->>S: Ajusta habitantes y hábitos
    S->>VM: onHabitantesChange() / onDuchasChange() / onLavadoraChange() / onRiegoChange()
    VM->>EC: porHabitos(habitos, habitantes)
    EC-->>VM: Consumo estimado (L/h)
    VM-->>S: uiState con el consumo estimado
    U->>S: Toca "Guardar"
    S->>VM: onGuardar()
    alt Falta la hora o no es válida
        VM-->>S: errorHora debajo del campo (no se guarda)
    end
    VM->>R: guardarPerfil(configuracion)
    R->>EC: porHabitos(...)
    R->>DAO: guardarPerfil(PerfilHogarEntity)
    DAO-->>R: OK
    R-->>VM: Result.success
    VM-->>S: guardado = true
    S-->>U: Navega a Inicio (o vuelve atrás si estaba editando)
```

##### 2.2. Registro de un llenado (completo o parcial)

**Figura 7.** Secuencia de registro de un llenado

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as RegistrarLlenadoScreen
    participant VM as RegistrarLlenadoViewModel
    participant R as DepositoRepositoryImpl
    participant DAO as DepositoDao
    U->>S: Elige llenado completo o parcial
    S->>VM: (parcial) onLitrosChange(texto)
    VM-->>S: errorLitros si es 0 o supera la capacidad
    U->>S: Confirma
    S->>VM: onGuardar()
    VM->>R: registrarLlenado(ahora, litros)
    R->>R: valida: no futuro, 0 < litros <= capacidad
    R->>DAO: guardarLlenado(EventoLlenadoEntity)
    R->>DAO: guardarPerfil(consumoVigente = null)
    DAO-->>R: OK
    R-->>VM: Result.success
    VM-->>S: guardado = true
    S-->>U: popBackStack() a la pantalla anterior
```

##### 2.3. Monitoreo reactivo del depósito

**Figura 8.** Secuencia del monitoreo reactivo del depósito

```mermaid
sequenceDiagram
    participant S as DepositoScreen
    participant VM as DepositoViewModel
    participant R as DepositoRepositoryImpl
    participant DAO as DepositoDao
    participant AD as ArmarDeposito
    participant CD as CalcularDeficit
    participant CR as CalcularRecortes
    S->>VM: collectAsStateWithLifecycle()
    loop Cada cambio en Room o cada minuto
        VM->>R: observarPerfil() + observarDeposito() + observarPlanRecortes()
        R->>DAO: perfil, llenados, novedades y plan (Flow)
        DAO-->>R: Datos locales
        R->>AD: invoke(perfil, historial, ahora)
        AD-->>R: Deposito (consumo estimado)
        R-->>VM: PerfilHogar, Deposito y PlanRecortes
        VM->>CD: proximoLlenado(hora, ahora)
        VM->>CR: evaluar(perfil, deposito, plan, ahora)
        CR->>CD: litrosQueFaltan(deposito, proximo, ahora)
        CR-->>VM: Déficit y lo que falta con los recortes
        VM->>R: litrosPorHabitanteDia()
        VM-->>S: DepositoUiState(vista)
    end
```

##### 2.4. Declaración de "me quedé sin agua"

**Figura 9.** Secuencia de la declaración de "me quedé sin agua"

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as SinAguaScreen
    participant VM as SinAguaViewModel
    participant R as DepositoRepositoryImpl
    participant AD as ArmarDeposito
    participant DSA as DeclararSinAgua
    participant DAO as DepositoDao
    S->>VM: init → previsualizarSinAgua(ahora)
    VM->>R: previsualizarSinAgua(ahora)
    R->>AD: invoke(perfil, historial, ahora)
    AD-->>R: Deposito vigente
    R->>DSA: invoke(deposito, intervalos, ahora)
    DSA-->>R: Consumo nuevo (tope ±30 %)
    R-->>VM: PrevisualizacionSinAgua
    VM-->>S: Comparación proyectado vs. ocurrido
    U->>S: Elige "Se acabó ahora" o escribe la hora (4 números, 24 h)
    S->>VM: onOpcionChange() / onHoraChange()
    VM->>VM: si la hora es posterior a la actual, se toma como de ayer
    VM->>R: previsualizarSinAgua(momento escrito)
    R-->>VM: Comparación actualizada
    U->>S: Toca "Registrar"
    S->>VM: onRegistrar()
    VM->>VM: valida: hora completa, que exista y posterior al último llenado
    VM->>R: declararSinAgua(momento)
    R->>DAO: guardarNovedad(intervalo observado)
    R->>DAO: guardarPerfil(consumoVigente = nuevo)
    DAO-->>R: OK
    R-->>VM: Result.success
    VM-->>S: listo = true
    S-->>U: Vuelve a Mi depósito con el depósito en cero
```

##### 2.5. Qué recortar

**Figura 10.** Secuencia de qué recortar

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as QueRecortarScreen
    participant VM as QueRecortarViewModel
    participant R as DepositoRepository
    participant CR as CalcularRecortes
    U->>S: Toca "¿Qué puedo recortar?"
    S->>VM: QueRecortarViewModel()
    VM->>R: observarPerfil(), observarDeposito(), observarPlanRecortes()
    R-->>VM: Hogar, depósito y plan guardado
    VM->>CR: evaluar(perfil, deposito, plan, ahora)
    CR-->>VM: Déficit, recortes con litros y los ya marcados
    VM-->>S: Lista con casillas
    U->>S: Marca una recomendación
    S->>VM: onAlternar(recomendacion)
    VM->>VM: SituacionRecortes(deficit, sugeridos, elegidas)
    VM-->>S: Ahorras X L / Aún te faltan Y L (en vivo)
    VM->>CR: nuevoPlan(perfil, deposito, elegidas, ahora)
    CR-->>VM: PlanRecortes (vigente hasta el próximo llenado)
    VM->>R: guardarPlanRecortes(plan)
    R-->>VM: Result.success
```

##### 2.6. Avisos

**Figura 11.** Secuencia de los avisos del depósito

```mermaid
sequenceDiagram
    actor U as Usuario
    participant DS as DepositoScreen
    participant S as AvisosScreen
    participant VM as AvisosViewModel
    participant R as DepositoRepository
    participant CD as CalcularDeficit
    participant CR as CalcularRecortes
    participant NAV as AppNavHost
    U->>DS: Toca "Ver avisos"
    DS->>NAV: navigate(avisos)
    S->>VM: collectAsStateWithLifecycle()
    VM->>R: observarPerfil() + observarDeposito() + observarPlanRecortes()
    R-->>VM: PerfilHogar, Deposito y PlanRecortes
    alt Sin perfil
        VM-->>S: Lista vacía
    else Sin llenados
        VM-->>S: Aviso SIN_LLENADO
    else Con depósito
        VM->>CD: proximoLlenado(hora, ahora)
        VM->>CR: evaluar(perfil, deposito, plan, ahora)
        CR-->>VM: Déficit que queda con los recortes elegidos
        VM->>VM: nivelEn(ahora): ¿menos del 20 %?
        VM-->>S: Avisos DEFICIT y/o NIVEL_BAJO (o lista vacía)
    end
    U->>S: Toca un aviso
    alt DEFICIT
        S->>NAV: que_recortar
    else SIN_LLENADO
        S->>NAV: registrar_llenado/completo
    else NIVEL_BAJO
        S->>NAV: popBackStack() a Mi depósito
    end
```

#### Módulo 3: Mapa de cisternas

##### 3.1. Consulta del mapa de cisternas

**Figura 12.** Secuencia de la consulta del mapa de cisternas

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as MapaScreen
    participant VM as MapaViewModel
    participant MR as MapaRepositoryImpl
    participant SB as Supabase
    participant CL as CopiaCisternasLocal
    participant DR as DistritosRepositoryImpl
    participant RR as RankingRepository
    participant GM as Google Maps
    U->>S: Abre Mapa desde Inicio
    S->>VM: collectAsStateWithLifecycle()
    VM->>MR: obtenerPuntosCisterna()
    MR->>SB: GET rest/v1/punto_cisterna
    alt Hay conexión
        SB-->>MR: Puntos con horario y estado
        MR->>CL: guardar(copia)
    else Sin conexión
        MR->>CL: leer()
        CL-->>MR: Última copia guardada
    end
    MR-->>VM: Puntos de cisterna
    VM->>DR: obtenerDistritos()
    DR-->>VM: Límites de los distritos (GeoJSON del teléfono)
    VM->>RR: ranking(mes) para colorear los distritos
    VM-->>S: MapaUiState(puntos, distritos, centro)
    alt Permiso de ubicación pendiente
        S->>U: Pide el permiso de ubicación
        U-->>S: Lo concede o lo niega
        S->>VM: onPermisoDeUbicacion(concedido)
        VM->>VM: BuscarCisternasCercanas
    end
    S->>GM: GoogleMap(cámara en Tacna, marcadores y capa de distritos)
    S-->>U: Mapa con las cisternas y el panel de la lista
    U->>S: Toca un distrito
    S->>VM: onTocarDistrito(punto)
    VM-->>S: Tarjeta del distrito con su puesto y los reportes recientes
```

##### 3.2. Reporte del estado del agua

**Figura 13.** Secuencia del envío de un reporte de vecinos

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as MapaScreen
    participant VM as MapaViewModel
    participant RP as ReportesRepositoryImpl
    participant SB as Supabase (RPC)
    U->>S: Toca "Reportar"
    S->>VM: onAbrirReporte()
    U->>S: Elige el tipo y el distrito o la cisterna
    S->>VM: onElegirTipoReporte(tipo) / onElegirDistritoDelReporte(ubigeo) / onElegirCisternaDelReporte(id)
    U->>S: Toca "Enviar"
    S->>VM: onEnviarReporte()
    VM->>RP: enviar(tipo, ubigeo, puntoId)
    RP->>SB: rpc/enviar_reporte (token anónimo, sin ubicación)
    SB-->>RP: OK o límite de reportes
    RP-->>VM: Result
    VM->>RP: recientes()
    RP->>SB: rpc/reportes_recientes
    SB-->>RP: Reportes de las últimas horas
    VM-->>S: Reporte enviado y avisos de vecinos actualizados
```

#### Módulo 4: Sensor del tanque

##### 4.1. Lectura del sensor y actualización del nivel

**Figura 14.** Secuencia de la lectura del sensor del tanque

```mermaid
sequenceDiagram
    participant ESP as ESP32 + HC-SR04
    participant NUBE as Firebase o ThingSpeak
    participant TSE as TarjetaSensor
    participant VM as SensorViewModel
    participant BLE as SensorBluetoothBle
    participant SR as SensorRepositoryImpl
    participant LDB as sensor.db
    participant R as DepositoRepository
    alt Fuente Bluetooth (predeterminada)
        TSE->>VM: onConectarBluetooth()
        VM->>BLE: conectar()
        BLE->>ESP: Busca el servicio BLE durante 15 s y se suscribe
        loop Cada aviso del ESP32
            ESP-->>BLE: texto porcentaje#59;distanciaCm
            BLE-->>VM: LecturaSensor con la hora del teléfono
            VM->>SR: guardarLectura(lectura)
            SR->>LDB: guarda la última lectura
        end
    else Fuente internet
        ESP->>NUBE: Publica cada medición
        loop Cada 20 s mientras Mi depósito está visible
            VM->>SR: actualizarDesdeApi()
            SR->>NUBE: GET tanque/ultima.json (o el canal del hogar)
            NUBE-->>SR: porcentaje, distancia y hora
            SR->>LDB: guarda la última lectura
            SR-->>VM: Result(LecturaSensor) o el motivo del error
        end
    end
    VM->>R: observarDeposito().first()
    alt La lectura es más reciente que el último nivel
        VM->>R: registrarLlenado(hora de la lectura, litros medidos)
        R-->>VM: Result.success
    end
    VM-->>TSE: SensorUiState(%, litros, antigüedad, conexión, error)
```

#### Módulo 5: Liga del Agua

##### 5.1. Envío del resumen semanal y consulta del ranking

**Figura 15.** Secuencia del envío del resumen semanal y del ranking de la Liga

```mermaid
sequenceDiagram
    actor U as Jefe de hogar
    participant S as LigaScreen
    participant VM as RankingLigaViewModel
    participant RH as ResumenDelHogar
    participant CP as CalcularPuntaje
    participant RR as RankingRepository
    participant SB as Supabase (RPC)
    U->>S: Abre "Ranking", elige su distrito y acepta participar
    S->>VM: onElegirDistrito(ubigeo) y onParticipar()
    VM->>VM: actualizar()
    VM->>RH: observar().first()
    RH->>CP: resumen(marcas, llenados, días con retos, habitantes, hoy, base del recibo)
    CP-->>RH: ResumenSemanal con PuntajeHogar
    RH-->>VM: DatosDelHogar (resumen y si está verificado)
    VM->>RR: enviar(EnvioSemanal: código anónimo, distrito, litros, puntaje)
    RR->>SB: rpc/enviar_resumen
    SB-->>RR: OK
    VM->>RR: ranking(mesDeLaLiga(hoy))
    RR->>SB: rpc/ranking_mes
    SB-->>RR: PosicionDistrito (mediana y hogares)
    RR-->>VM: Posiciones del mes
    VM->>VM: armarRanking() y duelosDelMes()
    VM-->>S: Ranking con medallas, "Tu distrito" y duelos
```

#### Módulo 6: Recibos EPS

##### 6.1. Actualización del último recibo

**Figura 16.** Secuencia de la actualización del último recibo de EPS

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as RecibosEpsScreen
    participant VM as EpsViewModel
    participant CE as ConsultaEpsPortal
    participant AS as AlmacenSesionEps
    participant CP as ClientePortalEps
    participant EPS as Oficina virtual EPS
    participant LP as LectorPdfEps
    participant RL as RecibosLocales
    U->>S: Toca "Actualizar último recibo"
    S->>VM: actualizar()
    VM->>CE: actualizar()
    CE->>AS: leer sesión (cifrada con Android Keystore)
    alt Sin sesión o sesión vencida
        CE-->>VM: ErrorEps de sesión
        VM-->>S: Formulario con el usuario recordado
        U->>S: Escribe la clave
        S->>VM: vincular(usuario, clave)
        VM->>CE: vincular(usuario, clave)
        CE->>CP: inicia sesión (HTTP solo a ese host)
        CP->>EPS: formulario de acceso
        EPS-->>CP: cookies de sesión
        CE->>AS: guarda cookies y usuario (sin la clave)
    end
    CE->>CP: abre el recibo del último mes
    CP->>EPS: CargarRecibo / MostrarRecibo
    EPS-->>CP: PDF del recibo
    CE->>LP: leer(pdf)
    LP->>LP: texto digital con PDFBox o reconocimiento con ML Kit
    LP-->>CE: extraerReciboEps(): mes, m³, cargo, deuda y total
    CE-->>VM: ReciboEps
    VM->>RL: guardar en el historial por mes
    VM-->>S: Recibo, evolución y meta mensual
```

#### Módulo 7: Notificaciones y widget

##### 7.1. Revisión periódica y widget del tanque

**Figura 17.** Secuencia de la revisión periódica de notificaciones

```mermaid
sequenceDiagram
    participant WM as WorkManager
    participant W as RevisarNotificacionesWorker
    participant RN as RevisarNotificaciones
    participant F as FuentesNotificacionesImpl
    participant EV as evaluarNotificaciones
    participant N as NotificadorAndroid
    participant B as BandejaNotificacionesRoom
    loop Cada 30 min, aunque la app esté cerrada
        WM->>W: doWork()
        W->>RN: invoke()
        RN->>F: nivelActual() y avisoMasReciente()
        F-->>RN: Porcentaje del tanque y último aviso de EPS
        RN->>F: racha(hoy) y horaLlenado()
        RN->>EV: estado guardado + datos nuevos
        EV-->>RN: Notificaciones que corresponden (sin repetir)
        RN->>N: mostrar(notificacion)
        RN->>B: guardar(notificacion, recibidaEn)
    end
    Note over W,RN: Al cambiar Mi depósito se llama a soloNivelDelDeposito() sin usar internet
```

El widget sigue un flujo más corto: cada hora, o al tocarlo, `NivelTanqueWidget` pide a `ObtenerEstadoTanque` el porcentaje, los litros, la capacidad y si el sensor envió una lectura en los últimos 10 minutos, y dibuja el tanque con Jetpack Glance. Primero intenta una lectura nueva del sensor (`actualizarDesdeApi()`); si no la obtiene, usa la última lectura guardada en `sensor.db`, y la capacidad sale del perfil del hogar en Room.

#### Módulo 8: Avisos EPS

##### 8.1. Consulta de avisos de agua y saneamiento

**Figura 18.** Secuencia de la consulta de Avisos EPS

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as CortesScreen
    participant VM as CortesViewModel
    participant PC as PreferenciasCortes
    participant CR as CortesRepositoryImpl
    participant API as API de avisos (FastAPI)
    participant BD as SQLite del servidor
    U->>S: Abre Avisos EPS desde Inicio
    S->>VM: collectAsStateWithLifecycle()
    VM->>PC: sector elegido
    VM->>CR: obtenerAvisos(filtros, desde = 0)
    CR->>API: GET avisos?ambito=provincia-tacna&sector&tipo&periodo
    API->>BD: consulta paginada
    BD-->>API: Comunicados
    API-->>CR: Lista de avisos
    CR-->>VM: List<CorteAgua>
    VM-->>S: Avisos con su sector, tipo y fecha
    U->>S: Cambia un filtro o llega al final de la lista
    S->>VM: filtros nuevos o página siguiente
    VM->>CR: obtenerAvisos(filtros, desde)
```

#### Módulo 9: Mi familia y Guardián del Agua

##### 9.1. Unirse a una familia y sincronizar el tanque

**Figura 19.** Secuencia de unión a una familia y sincronización

```mermaid
sequenceDiagram
    actor I as Integrante de la familia
    participant S as Pantalla Mi familia
    participant VM as FamiliaViewModel
    participant FR as FamiliaRepositoryImpl
    participant PF as PreferenciasFamilia
    participant SB as Supabase (RPC)
    participant DAO as FamiliaDao
    I->>S: Escanea el QR o escribe el código y su apodo
    S->>VM: onCodigoEscaneado(texto) / onApodo(texto)
    S->>VM: unirse()
    VM->>FR: unirse(codigo, apodo)
    FR->>SB: rpc/familia_unirse
    SB-->>FR: secreto del hogar y miembro
    FR->>PF: guarda secreto, miembro y apodo
    VM->>FR: sincronizar()
    FR->>DAO: eventos locales (llenados y "me quedé sin agua")
    FR->>SB: rpc/familia_sincronizar(eventos, perfil)
    SB-->>FR: eventos y perfil de los demás teléfonos
    FR->>DAO: aplica los cambios en el depósito
    FR-->>VM: EstadoSincronizacion
    VM-->>S: Miembros y última sincronización
```

##### 9.2. Completar una misión del Guardián del Agua

**Figura 20.** Secuencia de una misión del Guardián del Agua

```mermaid
sequenceDiagram
    actor U as Usuario
    participant S as AhorroScreen
    participant VM as AhorroViewModel
    participant GR as GuardianRepository
    participant DAO as GuardianDao
    participant SB as Supabase (RPC)
    U->>S: Abre una misión y la marca como cumplida
    S->>VM: cambia la misión
    VM->>GR: cambiar(hogar, mision, fecha, activo, evidencia)
    GR->>DAO: guarda el movimiento y el aporte (pendiente)
    DAO-->>VM: Flow con XP, racha, nivel y etapa de la represa
    VM-->>S: Anillo de XP, racha y represa actualizados
    opt El hogar está en una familia
        VM->>GR: sincronizar(hogar)
        GR->>SB: rpc/guardian_tablero(aportes pendientes)
        SB-->>GR: aportes de todos y etapa compartida
        GR->>DAO: confirma los aportes
    end
```

### 3.2.3. Diagrama de colaboración

**Figura 21.** Diagrama de colaboración de Mi depósito

```mermaid
flowchart TB
    S[DepositoScreen]
    VM[DepositoViewModel]
    R[DepositoRepositoryImpl]
    AD[ArmarDeposito / EstimarConsumo]
    CD[CalcularDeficit]
    CR[CalcularRecortes]
    ROOM[(Room / SQLite)]
    SVM[SensorViewModel]
    W[RevisarNotificacionesWorker]

    S -- 1: observa uiState --> VM
    VM -- 2: observarPerfil / observarDeposito / observarPlanRecortes --> R
    R -- 3: consulta Flow --> ROOM
    ROOM -- 4: perfil, llenados, novedades, plan --> R
    R -- 5: arma el depósito --> AD
    VM -- 6: próximo llenado --> CD
    VM -- 7: déficit con recortes --> CR
    CR -- 8: litrosQueFaltan --> CD
    VM -- 9: DepositoUiState --> S
    SVM -- 10: registrarLlenado con la lectura --> R
    R -- 11: cambio en el depósito --> W
```

### 3.2.4. Diagrama de objetos

Ejemplo de un hogar con un tanque de 1 100 L, 4 personas, 2 duchas por día y lavadora, que llenó a las 5:10 a.m. Sin historial, el consumo sale de los hábitos: (4 × (60 + 2 × 30) + 100) / 12 = 48,3 L/h. A las 2:00 p.m. quedan 1 100 − 48,3 × 8,83 ≈ 673 L, y el tanque se agota a las 3:56 a.m. del día siguiente; como el agua vuelve a las 5:00 a.m., el déficit es de 48,3 × 15 − 673 ≈ 52 L.

**Figura 22.** Diagrama de objetos de un hogar de ejemplo

```mermaid
classDiagram
    class perfilCasa {
      usuarioId = "3f2a…"
      tipoReservorio = TANQUE_ELEVADO
      capacidad = 1100 L
      habitantes = 4
      horaProximoLlenado = 05:00
    }
    class habitosCasa {
      duchasPorDia = 2
      usaLavadora = true
      riegaJardin = false
    }
    class llenadoHoy {
      momento = 2026-10-02T05:10
      litros = 1100 L
    }
    class depositoHoy {
      consumo = 48.3 L/h (por hábitos)
      nivelEn(14:00) = 673 L
      agotamientoProyectado = 2026-10-03T03:56
    }
    class lecturaSensor {
      porcentaje = 61.2
      distanciaCm = 44.0
      litros = 673 L
    }
    perfilCasa --> habitosCasa
    depositoHoy --> llenadoHoy
    perfilCasa ..> depositoHoy
    lecturaSensor ..> llenadoHoy : se registra como nivel
```

### 3.2.5. Diagrama de clases

**Figura 23.** Diagrama de clases del depósito, el mapa y el sensor

```mermaid
classDiagram
    class DepositoRepository {
      <<interface>>
      +observarPerfil() Flow~PerfilHogar?~
      +guardarPerfil(configuracion) Result
      +observarDeposito() Flow~Deposito?~
      +litrosPorHabitanteDia() Double?
      +registrarLlenado(momento, litros) Result
      +declararSinAgua(momento) Result
      +previsualizarSinAgua(momento) Result
      +observarPlanRecortes() Flow~PlanRecortes?~
      +guardarPlanRecortes(plan) Result
    }
    class DepositoRepositoryImpl
    class DepositoDao {
      <<Room>>
    }
    class ArmarDeposito
    class DeclararSinAgua
    class EstimarConsumo {
      +porHabitos()
      +litrosPorHabitanteDia()
    }
    class CalcularDeficit {
      +proximoLlenado()
      +litrosQueFaltan()
    }
    class CalcularRecortes {
      +evaluar()
      +nuevoPlan()
    }
    class DepositoViewModel
    class MapaRepository {
      <<interface>>
      +centroDelMapa() Coordenada
      +obtenerPuntosCisterna() List~PuntoCisterna~
    }
    class ReportesRepository {
      <<interface>>
      +recientes() Result
      +enviar(tipo, ubigeo, puntoId) Result
    }
    class MapaRepositoryImpl
    class ReportesRepositoryImpl
    class MapaViewModel
    class SensorRepository {
      <<interface>>
      +observarUltimaLectura() Flow~LecturaSensor?~
      +actualizarDesdeApi() Result~LecturaSensor~
      +lecturasEntre(desde, hasta) Result
      +guardarLectura(lectura)
    }
    class SensorBluetooth {
      <<interface>>
      +conexion StateFlow
      +lecturas Flow~LecturaSensor~
      +conectar()
      +desconectar()
    }
    class SensorRepositoryImpl
    class SensorBluetoothBle
    class SensorTanqueApi
    class ThingSpeakApi
    class CanalHogar
    class SensorViewModel {
      +onConectarBluetooth()
      +onUsarMedicion()
    }
    class detectarFuga {
      <<función>>
    }
    class FugaViewModel

    DepositoRepositoryImpl ..|> DepositoRepository
    DepositoRepositoryImpl --> DepositoDao
    DepositoRepositoryImpl --> ArmarDeposito
    DepositoRepositoryImpl --> DeclararSinAgua
    ArmarDeposito --> EstimarConsumo
    DeclararSinAgua --> EstimarConsumo
    DepositoViewModel --> DepositoRepository
    DepositoViewModel --> CalcularRecortes
    CalcularRecortes --> CalcularDeficit
    MapaRepositoryImpl ..|> MapaRepository
    ReportesRepositoryImpl ..|> ReportesRepository
    MapaViewModel --> MapaRepository
    MapaViewModel --> ReportesRepository
    MapaViewModel --> DepositoRepository
    SensorRepositoryImpl ..|> SensorRepository
    SensorBluetoothBle ..|> SensorBluetooth
    SensorRepositoryImpl --> SensorTanqueApi
    SensorRepositoryImpl --> ThingSpeakApi
    SensorRepositoryImpl --> CanalHogar
    SensorViewModel --> SensorRepository
    SensorViewModel --> SensorBluetooth
    SensorViewModel --> DepositoRepository
    FugaViewModel --> SensorRepository
    FugaViewModel --> DepositoRepository
    FugaViewModel ..> detectarFuga
```

**Figura 24.** Diagrama de clases de los módulos complementarios

```mermaid
classDiagram
    class LigaRepository {
      <<interface>>
      +observarMarcas() Flow
      +guardarMarca(marca)
    }
    class RankingRepository {
      <<interface>>
      +enviar(envio) Result
      +ranking(mes) Result
      +borrarMisDatos(token) Result
    }
    class ResumenDelHogar
    class CalcularPuntaje
    class RankingLigaViewModel
    class LigaViewModel
    class ConsultaEps {
      <<interface>>
      +vincular(usuario, clave)
      +actualizar() ReciboEps
      +consultarHistorial() List
      +descargarUltimoPdf() ByteArray
      +desvincular()
    }
    class ConsultaEpsPortal
    class RecibosLocales
    class EpsViewModel
    class CortesRepository {
      <<interface>>
      +obtenerAvisos(filtros, desde) List
    }
    class CortesViewModel
    class FamiliaRepository {
      <<interface>>
      +crear(apodo) Result
      +unirse(codigo, apodo) Result
      +invitar() Result
      +sincronizar() Result
      +salir() Result
      +reiniciar() Result
    }
    class FamiliaViewModel
    class GuardianRepository {
      +preparar(hogar)
      +cambiar(hogar, mision, fecha, activo, evidencia)
      +sincronizar(hogar)
    }
    class AhorroViewModel
    class RevisarNotificaciones
    class FuentesNotificaciones {
      <<interface>>
    }
    class Notificador {
      <<interface>>
    }
    class BandejaNotificaciones {
      <<interface>>
    }
    class ObtenerEstadoTanque
    class RepresasRepository {
      <<interface>>
      +presas Flow
      +actualizar() Boolean
    }
    class RepresasViewModel

    RankingLigaViewModel --> ResumenDelHogar
    RankingLigaViewModel --> RankingRepository
    ResumenDelHogar --> LigaRepository
    ResumenDelHogar --> CalcularPuntaje
    ResumenDelHogar --> RecibosLocales
    LigaViewModel --> LigaRepository
    ConsultaEpsPortal ..|> ConsultaEps
    EpsViewModel --> ConsultaEps
    EpsViewModel --> RecibosLocales
    CortesViewModel --> CortesRepository
    FamiliaViewModel --> FamiliaRepository
    AhorroViewModel --> GuardianRepository
    RevisarNotificaciones --> FuentesNotificaciones
    RevisarNotificaciones --> Notificador
    RevisarNotificaciones --> BandejaNotificaciones
    RepresasViewModel --> RepresasRepository
```

### 3.2.6. Diagrama de base de datos

La aplicación usa tres bases locales SQLite administradas con Room:

- **`aguardapp.db` (versión 6):** la base principal, con nueve tablas. Cada versión agregó tablas con `AutoMigration`, que conserva los datos: la 3 agregó `plan_recortes`, la 4 agregó `presa`, la 5 agregó `guardian_aporte` y `guardian_memoria` (e importó los retos históricos de las preferencias antiguas) y la 6 agregó `notificacion_recibida`. Los esquemas de cada versión se exportan en `app/schemas/`.
- **`liga.db` (versión 1):** guarda las marcas de nivel que el usuario toma en "Mi tanque" de la Liga del Agua.
- **`sensor.db` (versión 1):** guarda la última lectura del sensor, una por canal, para mostrarla sin conexión, en el widget y en las notificaciones.

Las relaciones del diagrama son lógicas: las tablas del depósito guardan el `usuarioId` y las del Guardián el `hogar`, pero no se declaran claves foráneas. Las fechas y horas se guardan como texto ISO. Los avisos del depósito no tienen tabla, porque se calculan a partir del depósito. Otros datos pequeños se guardan en `SharedPreferences`: la copia de los puntos de cisterna, las preferencias de la Liga y su token anónimo, el historial de recibos de EPS, el sector de Avisos EPS, el estado de las notificaciones, la familia y el canal del sensor del hogar.

**Figura 25.** Modelo de datos de `aguardapp.db` (versión 6)

```mermaid
erDiagram
    USUARIO ||--o| PERFIL_HOGAR : configura
    USUARIO ||--o{ EVENTO_LLENADO : registra
    USUARIO ||--o{ NOVEDAD_DEPOSITO : declara
    USUARIO ||--o| PLAN_RECORTES : planifica
    USUARIO ||--o{ GUARDIAN_APORTE : aporta
    USUARIO ||--o{ GUARDIAN_MEMORIA : recuerda

    USUARIO {
      string id PK
      boolean bienvenidaCompletada
    }
    PERFIL_HOGAR {
      string usuarioId PK
      string tipoReservorio
      double capacidadLitros
      int habitantes
      int duchasPorDia
      boolean usaLavadora
      boolean riegaJardin
      string horaProximoLlenado
      double consumoPorHabitosLitrosHora
      double consumoVigenteLitrosHora
    }
    EVENTO_LLENADO {
      string id PK
      string usuarioId
      string momento
      double litros
    }
    NOVEDAD_DEPOSITO {
      string id PK
      string usuarioId
      string momento
      string inicioObservado
      double litrosObservados
    }
    PLAN_RECORTES {
      string usuarioId PK
      string llenado
      string hasta
      string recortes
    }
    GUARDIAN_APORTE {
      string hogar PK
      string clave PK
      string mision
      string fecha
      string autor
      boolean mio
      boolean activo
      int revision
      boolean pendiente
    }
    GUARDIAN_MEMORIA {
      string hogar PK
      string clave PK
      string valor
    }
    PRESA {
      string nombre PK
      string distrito
      string uso
      double volumenHm3
      double latitud
      double longitud
    }
    NOTIFICACION_RECIBIDA {
      long id PK
      string tipo
      string titulo
      string mensaje
      string recibidaEn
      boolean leida
    }
```

**Figura 26.** Modelo de datos de `liga.db` y `sensor.db`

```mermaid
erDiagram
    MARCA_NIVEL {
      long id PK
      string momento
      double litros
    }
    LECTURA_SENSOR {
      int id PK
      double porcentaje
      double distanciaCm
      long medidaEnMillis
    }
```

En Supabase, la base en la nube guarda solo datos anónimos: los puntos de cisterna (`punto_cisterna`), los resúmenes semanales de la Liga, los reportes de vecinos, las familias con sus eventos compartidos y los aportes del Guardián. La aplicación no lee esas tablas directamente (salvo los puntos de cisterna): llama a funciones RPC que validan cada envío.

## 3.3. Vista de implementación — desarrollo

### 3.3.1. Diagrama de arquitectura de software / paquetes

**Figura 27.** Capas de la arquitectura MVVM + DDD

```mermaid
flowchart LR
    subgraph P[Presentación - MVVM]
      UI[Screens Jetpack Compose y widget Glance]
      VM[ViewModels + UiState]
    end
    subgraph DOM[Dominio - Kotlin puro]
      MOD[model]
      REPI[repository: interfaces]
      UC[usecase]
    end
    subgraph D[Datos]
      IMPL[RepositoryImpl de cada feature]
      MAP[mapper]
      ROOM[local: Room DAO, entidades y SharedPreferences]
      REM[remote: Retrofit, HttpURLConnection y jsoup]
      BLE[bluetooth: SensorBluetoothBle]
      WRK[WorkManager: RevisarNotificacionesWorker]
    end

    UI --> VM
    VM --> UC
    VM --> REPI
    IMPL -. implementa .-> REPI
    IMPL --> MAP
    IMPL --> ROOM
    IMPL --> REM
    IMPL --> BLE
    WRK --> UC
    UC --> MOD
```

**Figura 28.** Estructura de carpetas del código

```
app/src/main/java/com/example/aguardapp/
├── AguardApplication.kt · MainActivity.kt · App.kt
├── core/
│   ├── data/Usuario.kt          (entidad y DAO del usuario local)
│   ├── db/AguardAppDatabase.kt  (Room, versión 6)
│   ├── di/                      (AppModule y ModuloCortes, ModuloFamilia, ModuloLiga,
│   │                             ModuloNotificaciones, ModuloRecibos, ModuloReportes,
│   │                             ModuloWidget)
│   ├── navigation/              (Rutas, AppNavHost, InicioScreen, InicioViewModel)
│   ├── ui/theme/                (colores, tema, tipografía, barra de estado)
│   ├── ui/componentes/          (cabeceras, mosaicos, filas de acceso y animaciones)
│   └── util/Reloj.kt            (hora actual y UUID)
└── feature/
    ├── bienvenida/      presentation/
    ├── deposito/        domain/ (model, repository, usecase)
    │                    data/ (local, mapper) · presentation/ (componentes)
    ├── sensor/          domain/ (RecibirLecturasBluetooth, DetectarFuga)
    │                    data/ (local: sensor.db · remote: SensorTanqueApi,
    │                    ThingSpeakApi · bluetooth/ · CanalHogar)
    │                    presentation/ (TarjetaSensor, SensorViewModel, FugaViewModel)
    ├── mapa/            domain/ (model, repository, usecase)
    │                    data/ (remote: Supabase · CopiaCisternas)
    │                    presentation/ (MapaScreen, distritos, lista y reporte)
    ├── liga/            domain/ (marcas, puntaje, ranking, duelos)
    │                    data/ (local: liga.db · remote: SupabaseApi)
    │                    presentation/ (LigaScreen, LigaViewModel, RankingLigaViewModel)
    ├── eps/             domain/ (ConsultaEps, extracción y alineación de campos)
    │                    data/ (ClientePortalEps, AlmacenSesionEps, LectorPdfEps,
    │                    RecibosLocales)
    │                    presentation/ (RecibosEpsScreen, TarjetaEps, VisorPdfEps)
    ├── cortes/          domain/ · data/remote/ (API de avisos) · presentation/
    ├── notificaciones/  domain/ (evaluarNotificaciones, RevisarNotificaciones)
    │                    data/ (Worker, NotificadorAndroid, bandeja en Room)
    ├── widget/          domain/ (ObtenerEstadoTanque) · presentation/ (Glance)
    ├── familia/         domain/ · data/ (local: FamiliaDao · remote: FamiliaApi)
    ├── ahorro/          domain/ (Guardian, ProgresoAhorro)
    │                    data/ (GuardianRepository, GuardianDao)
    │                    presentation/ (AhorroScreen, calendario, insignias, niveles)
    └── represas/        domain/ · data/ (local: presa · remote: AnaApi)
```

Los casos de uso se agrupan por tema: `CalcularDeposito.kt` contiene `ArmarDeposito`, `DeclararSinAgua` e `HistorialDeposito`; `EstimarConsumo.kt` contiene también `ParametrosConsumo`, con todas las constantes del cálculo; y `CalcularRecortes.kt` contiene `SituacionRecortes` y `RecorteSugerido`. Ningún archivo concentra varias responsabilidades: las pantallas grandes se dividen en archivos de tarjetas y secciones.

### 3.3.2. Diagrama de arquitectura del sistema / componentes

**Figura 29.** Diagrama de componentes

```mermaid
flowchart LR
    subgraph DEVICE[Teléfono Android]
      subgraph APK[AguardApp]
        UI[Jetpack Compose + Navigation]
        GL[Widget Glance]
        VM[ViewModels]
        KOIN[Koin: 10 módulos]
        DOMAIN[Dominio]
        REPO[Repositorios]
        MAPS[Google Maps Compose]
        RETRO[Retrofit + Gson]
        HTTP[HttpURLConnection]
        JS[jsoup + PDFBox + ML Kit]
        BLEC[Bluetooth LE]
        WMG[WorkManager]
      end
      LOCAL[(SQLite: aguardapp.db, liga.db, sensor.db)]
      PREF[(SharedPreferences y archivo cifrado)]
    end
    ESP[ESP32 + HC-SR04]
    GMAPS[(Google Maps)]
    SB[(Supabase)]
    FB[(Firebase / ThingSpeak)]
    AV[(API de avisos FastAPI)]
    EPS[(Oficina virtual EPS Tacna)]
    ANA[(Servicio de presas de la ANA)]

    UI --> VM
    GL --> DOMAIN
    UI --> MAPS
    VM --> DOMAIN
    VM --> REPO
    WMG --> DOMAIN
    KOIN -. inyecta .-> REPO
    KOIN -. inyecta .-> VM
    REPO <--> LOCAL
    REPO <--> PREF
    REPO --> RETRO
    REPO --> HTTP
    REPO --> JS
    REPO --> BLEC
    RETRO -- HTTPS --> SB
    RETRO -- HTTPS --> AV
    RETRO -- HTTPS --> ANA
    HTTP -- HTTPS --> FB
    JS -- HTTP solo a ese host --> EPS
    BLEC -- BLE --> ESP
    ESP -- WiFi --> FB
    MAPS -- HTTPS --> GMAPS
```

**Tabla 4.** Módulos de inyección de dependencias (Koin)

| Módulo | Archivo | Registra |
|---|---|---|
| `moduloApp` | `AppModule.kt` | Reloj, `UsuarioDao`, `DepositoRepository`, `MapaRepository`, ubicación, distritos, `GuardianRepository` y DAO de presas |
| `moduloRed` | `AppModule.kt` | `SensorRepository` (Firebase, ThingSpeak y `sensor.db`), `SensorBluetooth`, fuente del sensor, `CanalHogar`, fugas, cliente de la ANA y `RepresasRepository` |
| `moduloViewModels` | `AppModule.kt` | ViewModels de Inicio, bienvenida, depósito, mapa, sensor, fugas, Ahorro y represas |
| `moduloLiga` | `ModuloLiga.kt` | `liga.db`, `LigaRepository`, `ResumenDelHogar`, `RankingRepository` y ViewModels de la Liga |
| `moduloRecibos` | `ModuloRecibos.kt` | `RecibosLocales`, lector de recibos por foto, `ConsultaEps` y ViewModels de recibos |
| `moduloReportes` | `ModuloReportes.kt` | APIs de reportes y de cisternas de Supabase y `ReportesRepository` |
| `moduloFamilia` | `ModuloFamilia.kt` | `FamiliaApi`, `FamiliaRepository` y `FamiliaViewModel` |
| `moduloCortes` | `ModuloCortes.kt` | Preferencias de Avisos EPS, `CortesRepository` y `CortesViewModel` |
| `moduloNotificaciones` | `ModuloNotificaciones.kt` | Estado, `Notificador`, bandeja en Room, fuentes, `RevisarNotificaciones` y ViewModels |
| `moduloWidget` | `ModuloWidget.kt` | `ObtenerEstadoTanque` |

**Inyección de dependencias:** antes de iniciar Koin, `iniciarAplicacion` crea la base de datos y el usuario local; después carga los diez módulos de la Tabla 4. Cada pantalla obtiene su ViewModel con `koinViewModel()`; el tipo de llenado (completo o parcial) llega a `RegistrarLlenadoViewModel` con `parametersOf`. El widget y el worker, que no tienen ViewModel, obtienen sus casos de uso directamente de Koin. Los casos de uso sin estado se crean dentro del ViewModel o del repositorio que los usa.

**Recibos EPS:** el conector reproduce el acceso de la oficina virtual con jsoup, sin ejecutar JavaScript, y sigue las funciones `CargarRecibo` y `MostrarRecibo` hasta el PDF. El acceso HTTP se permite solo al host exacto `oficinavirtual.epstacna.com.pe`, incluidas sus redirecciones; la interfaz advierte que ese portal no cifra el tráfico. La contraseña no se guarda: las cookies y el usuario se cifran con AES/GCM y una clave de Android Keystore en `noBackupFilesDir`. Un `Mutex` serializa vincular, actualizar y desvincular. El PDF se lee en el teléfono con PDFBox (texto digital) o con ML Kit (imagen), `AlinearCamposEps` asocia cada cifra con su etiqueta y el archivo temporal se borra al terminar.

**Avisos EPS:** la API de avisos es un servicio propio con FastAPI y SQLite. Un importador en Python, que se ejecuta como proceso aparte, reúne los comunicados de EPS Tacna, SUNASS, Facebook y Radio Uno; reconoce el texto de las imágenes con Tesseract y guarda los avisos con su sector, tipo y fecha.

**Figura 30.** Componentes de la API de avisos

```mermaid
flowchart LR
    Pantalla[Avisos EPS en Android] -->|Retrofit| API[FastAPI]
    API -->|Consulta| Base[(SQLite)]
    Fuentes[EPS Tacna, SUNASS, Facebook y Radio Uno] -->|Comunicados, RSS y CSV| Importador[Importador Python]
    Importador -->|Texto de las imágenes| OCR[Tesseract]
    Importador -->|Importa y actualiza| Base
```

## 3.4. Vista de procesos

### 3.4.1. Diagrama de actividad del sistema

**Figura 31.** Diagrama de actividad del sistema

```mermaid
flowchart TD
    A([Inicio]) --> B[Iniciar Room y Koin; crear el usuario local si no existe]
    B --> B2[Programar la revisión de notificaciones cada 30 min]
    B2 --> C{¿Bienvenida completada?}
    C -- No --> D[Mostrar bienvenida]
    D --> E
    C -- Sí --> E{¿Hogar configurado?}
    E -- No --> F[Configurar hogar]
    F --> G
    E -- Sí --> G[Mostrar Inicio]
    G --> K{¿Módulo elegido?}
    K -- Mi depósito --> H[Leer perfil, llenados, novedades y plan desde Room]
    H --> I[Estimar consumo y calcular nivel, agotamiento y déficit]
    I --> J[Actualizar la interfaz]
    J --> K2{¿Acción del usuario?}
    K2 -- Registrar llenado --> L[Guardar llenado]
    K2 -- Sin agua --> M[Guardar novedad y nuevo consumo]
    K2 -- Qué recortar --> N[Guardar el plan marcado]
    K2 -- Ninguna, pasa un minuto --> H
    J -. en paralelo, cada 20 s o por Bluetooth .-> S1[Recibir lectura del sensor]
    S1 --> S2{¿Más reciente que el último nivel?}
    S2 -- Sí --> L
    S2 -- No --> J
    L --> H
    M --> H
    N --> H
    K -- Mapa --> P[Cargar cisternas y distritos; reportar]
    K -- Liga del Agua --> Q[Medir consumo, enviar resumen y ver ranking]
    K -- Recibos EPS --> R[Actualizar o importar recibos]
    K -- Avisos EPS --> T[Consultar comunicados filtrados]
    K -- Ahorro --> U[Completar misiones y sincronizar con la familia]
    K -- Represas --> V[Ver presas guardadas y actualizar]
    P & Q & R & T & U & V --> G
```

Las operaciones con la base de datos y con la red se ejecutan en corrutinas fuera del hilo principal (`Dispatchers.IO`); las pantallas observan `StateFlow` y se recomponen solo cuando cambia su estado. La consulta del sensor por internet es un `Flow` que se repite cada 20 s y solo está activo mientras Mi depósito es visible (`SharingStarted.WhileSubscribed`); la conexión Bluetooth se cierra al salir de la pantalla. En segundo plano trabajan dos procesos: WorkManager ejecuta `RevisarNotificacionesWorker` cada 30 min aunque la aplicación esté cerrada, y el widget se actualiza cada hora. Además, cada cambio en Mi depósito dispara una revisión inmediata de las notificaciones del nivel, sin usar internet.

## 3.5. Vista de despliegue — vista física

### 3.5.1. Diagrama de despliegue

**Figura 32.** Diagrama de despliegue

```mermaid
flowchart TB
    subgraph PHONE[Dispositivo Android 7.0+]
      direction LR
      subgraph PROC[Proceso de la app com.example.aguardapp]
        APP[AguardApp APK]
        WID[Widget en la pantalla de inicio]
      end
      DB[(Almacenamiento interno: aguardapp.db, liga.db, sensor.db)]
      APP <--> DB
      WID --> DB
    end
    subgraph TANK[Tanque del hogar]
      ESP[ESP32 + sensor ultrasónico HC-SR04]
    end
    subgraph CLOUD[Internet]
      direction LR
      GM[(Google Maps Platform)]
      SB[(Supabase: PostgreSQL + RPC)]
      FB[(Firebase Realtime Database / ThingSpeak)]
      EPS[(Oficina virtual EPS Tacna)]
      ANA[(Servicio de presas de la ANA)]
    end
    subgraph SRV[Servidor de avisos]
      API[FastAPI + SQLite]
      IMP[Importador Python + Tesseract]
      IMP --> API
    end
    APP -- HTTPS: mapa --> GM
    APP -- HTTPS: cisternas, Liga, reportes, familia y Guardián --> SB
    APP -- HTTPS: última lectura e historial --> FB
    APP -- HTTP: recibos --> EPS
    APP -- HTTPS: presas --> ANA
    APP -- HTTPS: avisos --> API
    ESP -- WiFi --> FB
    ESP -- Bluetooth LE --> APP
```

La aplicación se distribuye como un único APK firmado, que un flujo de GitHub Actions compila y publica en cada versión; no requiere cuenta de usuario. La gestión del depósito funciona sin internet; el resto de módulos necesita conexión y, sin ella, muestra la última copia guardada. El prototipo del sensor es un ESP32 con un sensor ultrasónico HC-SR04 que mide la distancia hasta el agua y calcula el porcentaje de llenado. Lo publica en Firebase (o en el canal de ThingSpeak del hogar) o lo envía al teléfono por Bluetooth Low Energy con el texto `porcentaje;distanciaCm`; la fuente activa se fija en el código y por defecto es Bluetooth. La API de avisos se ejecuta en un equipo aparte con FastAPI; en desarrollo se inicia con `backend/iniciar.ps1` y el teléfono se conecta por USB con `adb reverse`.

---

# 4. Atributos de calidad del software

## 4.1. Escenario de funcionalidad

Los atributos de calidad (QA) son propiedades medibles que indican en qué grado el sistema satisface las necesidades de sus interesados. AguardApp entrega de forma completa los veintidós requerimientos funcionales: el módulo Depósito (configurar el hogar, registrar llenados, consultar el nivel y el déficit, ver qué recortar, declarar que se quedó sin agua y los avisos del depósito), el mapa de cisternas con reportes de vecinos, el sensor del tanque con detección de fugas, la Liga del Agua con su ranking, Recibos EPS, Avisos EPS, las notificaciones, el widget, Mi familia, el Guardián del Agua y las represas de Tacna. El dominio está cubierto por 212 pruebas unitarias en 35 archivos de prueba, que se ejecutan sin fallos.

## 4.2. Escenario de usabilidad

Un usuario sin experiencia configura su hogar y registra un llenado en menos de un minuto: los controles son botones grandes, la capacidad, los habitantes y las duchas se ajustan con controles que no permiten salir del rango, la hora se escribe con 4 números (el ":" se agrega solo) y, si falta un dato al tocar Guardar, el formulario no se guarda y muestra el error exacto debajo del campo. Inicio reúne todos los módulos en mosaicos de color con su icono, cada pantalla tiene un botón de regreso y el diseño usa Material 3 con una sola familia tipográfica.

## 4.3. Escenario de confiabilidad

Sin conexión, la gestión del depósito y el Guardián del Agua funcionan igual porque no dependen de la red. El mapa muestra la última copia de las cisternas, las represas se ven desde Room, los recibos desde el historial local y el sensor desde su última lectura; cada módulo en línea indica el motivo del error sin afectar al resto de la aplicación. Las validaciones del dominio y del repositorio impiden datos incoherentes (llenados en el futuro, litros mayores que la capacidad, agotamientos anteriores al último llenado), el tope de ±30 % evita que un error del usuario desordene la estimación del consumo y las migraciones automáticas conservan los datos al actualizar la aplicación. La sincronización de la familia y del Guardián guarda los cambios como pendientes y los envía cuando vuelve la conexión.

## 4.4. Escenario de rendimiento

Las consultas del depósito se resuelven en la base local y los cálculos (nivel, agotamiento, déficit, puntaje) son operaciones simples en memoria, por lo que las pantallas responden en menos de 2 s. La pantalla Mi depósito se refresca cada minuto sin bloquear la interfaz. La consulta al sensor es una petición pequeña cada 20 s, solo mientras la pantalla está visible; el historial del sensor se guarda en memoria para no repetir la misma consulta, y la lectura de recibos en PDF se ejecuta fuera del hilo principal.

## 4.5. Escenario de mantenibilidad

El dominio es Kotlin puro y no depende de Android, por lo que se prueba con pruebas unitarias simples. Cada funcionalidad vive en su propio paquete `feature/…` y cada grupo de funcionalidades tiene su propio módulo de Koin, lo que permitió agregar la Liga, los recibos, las notificaciones, el widget, la familia y el Guardián sin cambiar el dominio del depósito. Los archivos se mantienen pequeños y separados por responsabilidad (pantalla, tarjetas, ViewModel y textos), y la base de datos crece con migraciones automáticas.

## 4.6. Otros escenarios

**Privacidad:** no hay cuentas de usuario. El depósito permanece en el teléfono; ante Supabase el hogar se identifica con un token anónimo o con el código secreto de la familia, la Liga envía su resumen solo con consentimiento y los reportes de vecinos nunca envían la ubicación. Los permisos son internet, ubicación (opcional, al abrir el mapa), notificaciones (Android 13+, opcional) y dispositivos cercanos por Bluetooth (solo al conectar el sensor, sin ubicar al usuario). La consulta EPS no guarda la contraseña, cifra la sesión con Android Keystore y procesa el PDF dentro del teléfono. Las claves en el código son públicas o de solo lectura (la clave anon de Supabase, con seguridad por fila). El respaldo automático de Android está desactivado (`allowBackup="false"`, y `backup_rules.xml` y `data_extraction_rules.xml` excluyen todos los datos), de modo que la base local no se copia a la nube ni a otro teléfono. El consentimiento de la bienvenida empieza sin marcar: el usuario debe aceptarlo de forma explícita.

**Consumo de batería y datos:** las tareas periódicas están limitadas: sensor cada 20 s solo con Mi depósito visible, notificaciones cada 30 min con WorkManager y widget cada hora. La revisión inmediata de notificaciones al cambiar el depósito usa solo datos del teléfono.
