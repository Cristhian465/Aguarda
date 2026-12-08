# AguardApp — Documento de Diccionario de Datos

> **Universidad Privada de Tacna** · Facultad de Ingeniería · Escuela Profesional de Ingeniería de Sistemas
> **Curso:** Soluciones Móviles I · **Docente:** Mag. Alberto Johnatan Flor Rodríguez
> **Sistema:** AguardApp: sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna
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

## Introducción

Este documento describe los datos que guarda AguardApp: cada tabla con sus campos, el tipo de dato, la longitud y las restricciones, las relaciones entre las tablas, las reglas de negocio que cuidan esos datos y los objetos de base de datos (funciones, índices, migraciones y consultas) que los manejan.

AguardApp guarda sus datos en tres lugares. En el teléfono usa Room sobre SQLite con tres bases: `aguardapp.db` (versión 6, nueve tablas), `liga.db` (marcas de nivel de la Liga del Agua) y `sensor.db` (última lectura del sensor del tanque). En la nube usa Supabase (PostgreSQL) para los puntos de cisterna, la Liga del Agua, los reportes de vecinos, el modo familia y el Guardián del Agua. El servicio de avisos de cortes, escrito en Python, guarda los avisos que recoge de EPS Tacna, SUNASS y Facebook en una base SQLite propia (`cortes.sqlite3`).

La aplicación funciona sin cuentas de usuario. En el teléfono, cada registro se asocia a un identificador local (UUID) que se crea una sola vez. En Supabase no se guardan nombres, correos, teléfonos ni ubicaciones: los hogares se identifican con el hash SHA-256 de un código secreto o de un token anónimo, y las tablas solo se pueden leer y escribir mediante funciones que validan cada envío.

## Modelo lógico

La base principal del teléfono es `aguardapp.db`. Las tablas del depósito se relacionan con el usuario mediante el campo `usuarioId` y las del Guardián del Agua mediante el campo `hogar`. Estas relaciones son lógicas: Room no declara claves foráneas, y la aplicación mantiene la coherencia desde sus repositorios. Las fechas y horas se guardan como texto en formato ISO 8601.

**Figura 1.** Modelo lógico de `aguardapp.db` (versión 6)

```mermaid
erDiagram
    USUARIO ||--o| PERFIL_HOGAR : configura
    USUARIO ||--o{ EVENTO_LLENADO : registra
    USUARIO ||--o{ NOVEDAD_DEPOSITO : declara
    USUARIO ||--o| PLAN_RECORTES : planifica
    USUARIO ||--o{ GUARDIAN_APORTE : aporta
    USUARIO ||--o{ GUARDIAN_MEMORIA : recuerda

    USUARIO {
      TEXT id PK
      INTEGER bienvenidaCompletada
    }
    PERFIL_HOGAR {
      TEXT usuarioId PK
      TEXT tipoReservorio
      REAL capacidadLitros
      INTEGER habitantes
      INTEGER duchasPorDia
      INTEGER usaLavadora
      INTEGER riegaJardin
      TEXT horaProximoLlenado
      REAL consumoPorHabitosLitrosHora
      REAL consumoVigenteLitrosHora
    }
    EVENTO_LLENADO {
      TEXT id PK
      TEXT usuarioId
      TEXT momento
      REAL litros
    }
    NOVEDAD_DEPOSITO {
      TEXT id PK
      TEXT usuarioId
      TEXT momento
      TEXT inicioObservado
      REAL litrosObservados
    }
    PLAN_RECORTES {
      TEXT usuarioId PK
      TEXT llenado
      TEXT hasta
      TEXT recortes
    }
    GUARDIAN_APORTE {
      TEXT hogar PK
      TEXT clave PK
      TEXT mision
      TEXT fecha
      TEXT autor
      INTEGER mio
      INTEGER activo
      INTEGER revision
      INTEGER pendiente
    }
    GUARDIAN_MEMORIA {
      TEXT hogar PK
      TEXT clave PK
      TEXT valor
    }
    PRESA {
      TEXT nombre PK
      TEXT distrito
      TEXT uso
      REAL volumenHm3
      REAL latitud
      REAL longitud
    }
    NOTIFICACION_RECIBIDA {
      INTEGER id PK
      TEXT tipo
      TEXT titulo
      TEXT mensaje
      TEXT recibidaEn
      INTEGER leida
    }
```

Las bases `liga.db` y `sensor.db` tienen una tabla cada una y no se relacionan con otras tablas.

**Figura 2.** Modelo lógico de `liga.db` y `sensor.db`

```mermaid
erDiagram
    MARCA_NIVEL {
      INTEGER id PK
      TEXT momento
      REAL litros
    }
    LECTURA_SENSOR {
      INTEGER id PK
      REAL porcentaje
      REAL distanciaCm
      INTEGER medidaEnMillis
    }
```

En Supabase, las tablas del modo familia sí declaran claves foráneas hacia `familia_hogar`, con borrado en cascada. La Liga del Agua y los reportes de vecinos se relacionan por el hash anónimo del hogar (`hogar_hash`), que no es una clave foránea.

**Figura 3.** Modelo lógico de la base en la nube (Supabase)

```mermaid
erDiagram
    FAMILIA_HOGAR ||--o{ FAMILIA_MIEMBRO : tiene
    FAMILIA_HOGAR ||--o{ FAMILIA_EVENTO : comparte
    FAMILIA_HOGAR ||--o{ FAMILIA_INVITACION : genera
    FAMILIA_HOGAR ||--o{ GUARDIAN_APORTE : acumula
    LIGA_RESUMEN }o--o{ REPORTE_AGUA : "mismo hogar_hash"

    FAMILIA_HOGAR {
      text familia_hash PK
      jsonb perfil
      jsonb sensor_guardian
      integer etapa_guardian
      timestamptz creado_en
    }
    FAMILIA_MIEMBRO {
      text familia_hash PK
      uuid miembro_id PK
      text apodo
      timestamptz visto_en
    }
    FAMILIA_EVENTO {
      uuid id PK
      text familia_hash FK
      text tipo
      text momento
      numeric litros
      text inicio_observado
      uuid autor_id
      timestamptz creado_en
    }
    FAMILIA_INVITACION {
      text codigo PK
      text familia_hash FK
      uuid secreto
      timestamptz vence_en
    }
    FAMILIA_INTENTO_FALLIDO {
      timestamptz creado_en
    }
    GUARDIAN_APORTE {
      text hogar PK
      text clave PK
      text mision
      date dia
      uuid autor_id
      text apodo
      boolean activo
      integer revision
    }
    LIGA_RESUMEN {
      text hogar_hash PK
      date semana PK
      text ubigeo
      numeric litros_persona_dia
      smallint puntaje
      boolean verificado
      timestamptz actualizado_en
    }
    REPORTE_AGUA {
      bigint id PK
      text hogar_hash
      text tipo
      text ubigeo
      text punto_id
      timestamptz creado_en
    }
    PUNTO_CISTERNA {
      text id PK
      text nombre
      float8 latitud
      float8 longitud
      text horario_inicio
      text horario_fin
      text estado
    }
```

## Diccionario de datos

En las tablas de Room, los tipos de Kotlin se guardan así en SQLite: `String` como TEXT, `Double` como REAL, y `Int`, `Long` y `Boolean` como INTEGER (un `Boolean` se guarda como 0 o 1). SQLite no fija una longitud para TEXT, por eso se indica "Variable". Un campo es NOT NULL cuando su tipo en Kotlin no admite nulos.

### Tabla usuario

Base `aguardapp.db`. Guarda al único usuario local del teléfono.

**Tabla 1.** Diccionario de la tabla `usuario`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador local del usuario (UUID creado una sola vez) | TEXT | 36 | PK, NOT NULL |
| bienvenidaCompletada | Indica si el usuario ya pasó la pantalla de bienvenida | INTEGER | 1 (0 o 1) | NOT NULL |

### Tabla perfil_hogar

Base `aguardapp.db`. Guarda el depósito y los hábitos del hogar que se ingresan en "Configurar hogar".

**Tabla 2.** Diccionario de la tabla `perfil_hogar`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| usuarioId | Usuario dueño del perfil | TEXT | 36 | PK, NOT NULL |
| tipoReservorio | Tipo de depósito: TANQUE_ELEVADO, CISTERNA o BIDONES | TEXT | Variable | NOT NULL |
| capacidadLitros | Capacidad total del depósito en litros | REAL | 8 bytes | NOT NULL, mayor que 0 |
| habitantes | Personas que viven en el hogar | INTEGER | 8 bytes | NOT NULL, mayor que 0 |
| duchasPorDia | Duchas por persona al día | INTEGER | 8 bytes | NOT NULL, 0 o más |
| usaLavadora | Indica si el hogar usa lavadora | INTEGER | 1 (0 o 1) | NOT NULL |
| riegaJardin | Indica si el hogar riega jardín | INTEGER | 1 (0 o 1) | NOT NULL |
| horaProximoLlenado | Hora habitual en que llega el agua (HH:MM) | TEXT | 5 | NOT NULL |
| consumoPorHabitosLitrosHora | Consumo estimado con los hábitos declarados, en litros por hora | REAL | 8 bytes | NULL |
| consumoVigenteLitrosHora | Consumo aprendido con la última declaración de "me quedé sin agua" | REAL | 8 bytes | NULL |

### Tabla evento_llenado

Base `aguardapp.db`. Cada vez que llega el agua, o que el sensor envía una lectura nueva, se registra un llenado.

**Tabla 3.** Diccionario de la tabla `evento_llenado`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador del llenado (UUID) | TEXT | 36 | PK, NOT NULL |
| usuarioId | Usuario que registró el llenado | TEXT | 36 | NOT NULL |
| momento | Fecha y hora del llenado (ISO 8601) | TEXT | Variable | NOT NULL |
| litros | Litros que quedaron en el depósito | REAL | 8 bytes | NOT NULL, entre 0 y la capacidad |

### Tabla novedad_deposito

Base `aguardapp.db`. Guarda cada declaración de "me quedé sin agua".

**Tabla 4.** Diccionario de la tabla `novedad_deposito`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador de la declaración (UUID) | TEXT | 36 | PK, NOT NULL |
| usuarioId | Usuario que declaró | TEXT | 36 | NOT NULL |
| momento | Fecha y hora en que se registró la declaración (ISO 8601) | TEXT | Variable | NOT NULL |
| inicioObservado | Inicio del intervalo observado: el último llenado | TEXT | Variable | NOT NULL |
| litrosObservados | Litros que se consumieron en el intervalo | REAL | 8 bytes | NOT NULL |

### Tabla plan_recortes

Base `aguardapp.db` (desde la versión 3). Guarda los recortes que el usuario eligió en "Qué recortar" para el periodo actual.

**Tabla 5.** Diccionario de la tabla `plan_recortes`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| usuarioId | Usuario dueño del plan | TEXT | 36 | PK, NOT NULL |
| llenado | Momento del llenado al que corresponde el plan (ISO 8601) | TEXT | Variable | NOT NULL |
| hasta | Momento del próximo llenado previsto (ISO 8601) | TEXT | Variable | NOT NULL |
| recortes | Nombres de los recortes elegidos, separados por comas | TEXT | Variable | NOT NULL |

### Tabla presa

Base `aguardapp.db` (desde la versión 4). Copia local de las represas de Tacna que se muestran en la pantalla Represas.

**Tabla 6.** Diccionario de la tabla `presa`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| nombre | Nombre de la represa | TEXT | Variable | PK, NOT NULL |
| distrito | Distrito donde se ubica | TEXT | Variable | NOT NULL |
| uso | Uso principal del agua | TEXT | Variable | NOT NULL |
| volumenHm3 | Volumen almacenado en hectómetros cúbicos | REAL | 8 bytes | NULL |
| latitud | Latitud de la represa | REAL | 8 bytes | NOT NULL |
| longitud | Longitud de la represa | REAL | 8 bytes | NOT NULL |

### Tabla guardian_aporte

Base `aguardapp.db` (desde la versión 5). Cada misión completada del Guardián del Agua, con su estado de sincronización con la familia.

**Tabla 7.** Diccionario de la tabla `guardian_aporte`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| hogar | Hogar del aporte: "individual" o el hash de la familia | TEXT | Variable | PK (compuesta), NOT NULL |
| clave | Misión, inicio del periodo y participante (`MISION/fecha/autor`) | TEXT | Variable | PK (compuesta), NOT NULL |
| mision | Código de la misión (por ejemplo DUCHA, CARGA, FUGA o MES) | TEXT | Variable | NOT NULL |
| fecha | Día en que se completó (AAAA-MM-DD) | TEXT | 10 | NOT NULL |
| autor | Apodo de quien completó la misión | TEXT | Variable | NOT NULL |
| mio | Indica si la completó este teléfono | INTEGER | 1 (0 o 1) | NOT NULL |
| activo | Indica si la misión sigue marcada como completada | INTEGER | 1 (0 o 1) | NOT NULL |
| revision | Número de cambio del aporte, para resolver conflictos | INTEGER | 8 bytes | NOT NULL |
| pendiente | Indica si falta enviarlo a la familia | INTEGER | 1 (0 o 1) | NOT NULL |

### Tabla guardian_memoria

Base `aguardapp.db` (desde la versión 5). Datos auxiliares del Guardián del Agua, como los retos importados de versiones anteriores.

**Tabla 8.** Diccionario de la tabla `guardian_memoria`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| hogar | Hogar al que pertenece el dato | TEXT | Variable | PK (compuesta), NOT NULL |
| clave | Nombre del dato | TEXT | Variable | PK (compuesta), NOT NULL |
| valor | Valor guardado | TEXT | Variable | NOT NULL |

### Tabla notificacion_recibida

Base `aguardapp.db` (desde la versión 6). Historial de notificaciones que se muestra en la campana de Inicio.

**Tabla 9.** Diccionario de la tabla `notificacion_recibida`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador de la notificación | INTEGER | 8 bytes | PK, NOT NULL, AUTOINCREMENT |
| tipo | Tipo: AGUA_REGRESO, TANQUE_BAJO, NUEVO_AVISO o RACHA | TEXT | Variable | NOT NULL |
| titulo | Título mostrado | TEXT | Variable | NOT NULL |
| mensaje | Texto mostrado | TEXT | Variable | NOT NULL |
| recibidaEn | Fecha y hora de envío (ISO 8601) | TEXT | Variable | NOT NULL |
| leida | Indica si el usuario ya la vio | INTEGER | 1 (0 o 1) | NOT NULL |

### Tabla marca_nivel

Base `liga.db`. Marcas de nivel que el usuario toma en "Mi tanque" de la Liga del Agua.

**Tabla 10.** Diccionario de la tabla `marca_nivel`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador de la marca | INTEGER | 8 bytes | PK, NOT NULL, AUTOINCREMENT |
| momento | Fecha y hora de la marca (ISO 8601) | TEXT | Variable | NOT NULL |
| litros | Litros que había en el tanque | REAL | 8 bytes | NOT NULL |

### Tabla lectura_sensor

Base `sensor.db`. Última lectura del sensor del tanque, una por canal, para mostrarla sin conexión, en el widget y en las notificaciones.

**Tabla 11.** Diccionario de la tabla `lectura_sensor`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Canal del sensor: 0 para Firebase y Bluetooth, o el número del canal de ThingSpeak | INTEGER | 8 bytes | PK, NOT NULL |
| porcentaje | Nivel del tanque en porcentaje | REAL | 8 bytes | NOT NULL, entre 0 y 100 |
| distanciaCm | Distancia medida por el sensor ultrasónico, en centímetros | REAL | 8 bytes | NULL |
| medidaEnMillis | Momento de la medición en milisegundos desde 1970 | INTEGER | 8 bytes | NOT NULL |

### Tabla punto_cisterna

Base Supabase. Puntos de reparto de agua en cisterna que se muestran en el mapa. La aplicación solo la lee.

**Tabla 12.** Diccionario de la tabla `punto_cisterna`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Código del punto (PC-01, PC-02, …) | text | 5 | PK, NOT NULL |
| nombre | Nombre o referencia del punto | text | Variable | NOT NULL |
| latitud | Latitud del punto | float8 | 8 bytes | NOT NULL |
| longitud | Longitud del punto | float8 | 8 bytes | NOT NULL |
| horario_inicio | Hora de inicio del reparto (HH:MM) | text | 5 | NOT NULL |
| horario_fin | Hora de fin del reparto (HH:MM) | text | 5 | NOT NULL |
| estado | Estado del reparto: activo, en ruta o terminado | text | Variable | NOT NULL |

### Tabla liga_resumen

Base Supabase. Resumen semanal anónimo que cada hogar envía a la Liga del Agua.

**Tabla 13.** Diccionario de la tabla `liga_resumen`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| hogar_hash | Hash SHA-256 del token anónimo del hogar | text | 64 | PK (compuesta), NOT NULL |
| semana | Lunes de la semana del resumen | date | 4 bytes | PK (compuesta), NOT NULL |
| ubigeo | Distrito: 230101, 230102, 230104, 230108 o 230110 | text | 6 | NOT NULL, CHECK |
| litros_persona_dia | Litros por persona al día | numeric | 6,1 | NOT NULL, entre 0 y 1000 |
| puntaje | Puntaje semanal del hogar | smallint | 2 bytes | NOT NULL, entre 0 y 100 |
| verificado | Indica si el consumo se tomó de un recibo reciente | boolean | 1 byte | NOT NULL, DEFAULT false |
| actualizado_en | Fecha y hora del último envío | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla reporte_agua

Base Supabase. Reportes de vecinos como "sin agua en mi cuadra" o "llegó la cisterna".

**Tabla 14.** Diccionario de la tabla `reporte_agua`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador del reporte | bigint | 8 bytes | PK, IDENTITY |
| hogar_hash | Hash SHA-256 del token anónimo del hogar | text | 64 | NOT NULL |
| tipo | sin_agua, volvio_agua, cisterna_llego o cisterna_se_fue | text | Variable | NOT NULL, CHECK |
| ubigeo | Distrito del reporte | text | 6 | NOT NULL, CHECK |
| punto_id | Cisterna del reporte, con formato PC-NN | text | 5 | NULL, CHECK; obligatorio solo en reportes de cisterna |
| creado_en | Fecha y hora del reporte | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla familia_hogar

Base Supabase. Cada familia (hogar compartido) del modo familia.

**Tabla 15.** Diccionario de la tabla `familia_hogar`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| familia_hash | Hash SHA-256 del secreto de la familia | text | 64 | PK, NOT NULL |
| perfil | Perfil del hogar compartido (depósito y hábitos) | jsonb | Menos de 4000 bytes | NULL, CHECK de tamaño |
| sensor_guardian | Canal y clave de lectura de ThingSpeak del hogar | jsonb | Variable | NULL |
| etapa_guardian | Etapa más alta alcanzada por la represa del Guardián (0 a 3) | integer | 4 bytes | NOT NULL, DEFAULT 0 |
| creado_en | Fecha y hora de creación | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla familia_miembro

Base Supabase. Teléfonos que forman parte de una familia.

**Tabla 16.** Diccionario de la tabla `familia_miembro`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| familia_hash | Familia a la que pertenece | text | 64 | PK (compuesta), FK a familia_hogar, ON DELETE CASCADE |
| miembro_id | Identificador del teléfono (UUID) | uuid | 16 bytes | PK (compuesta), NOT NULL |
| apodo | Apodo que eligió el miembro | text | 1 a 30 | NOT NULL, CHECK de longitud |
| visto_en | Última sincronización del miembro | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla familia_evento

Base Supabase. Llenados y "me quedé sin agua" compartidos por la familia en los últimos 120 días.

**Tabla 17.** Diccionario de la tabla `familia_evento`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador del evento (el mismo UUID del teléfono) | uuid | 16 bytes | PK, NOT NULL |
| familia_hash | Familia del evento | text | 64 | NOT NULL, FK a familia_hogar, ON DELETE CASCADE |
| tipo | llenado o sin_agua | text | Variable | NOT NULL, CHECK |
| momento | Fecha y hora del evento (AAAA-MM-DDTHH:MM) | text | Variable | NOT NULL, CHECK de formato |
| litros | Litros del llenado o consumidos | numeric | Variable | NOT NULL, entre 0 y 100000 |
| inicio_observado | Inicio del intervalo de un sin_agua | text | Variable | NULL; obligatorio solo si tipo es sin_agua |
| autor_id | Miembro que registró el evento | uuid | 16 bytes | NOT NULL |
| creado_en | Fecha y hora en que llegó a Supabase | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla familia_invitacion

Base Supabase. Códigos de invitación vigentes.

**Tabla 18.** Diccionario de la tabla `familia_invitacion`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| codigo | Código de invitación | text | 10 | PK, NOT NULL |
| familia_hash | Familia que invita | text | 64 | NOT NULL, FK a familia_hogar, ON DELETE CASCADE |
| secreto | Secreto de la familia que recibe quien se une | uuid | 16 bytes | NOT NULL |
| vence_en | Vencimiento del código (15 minutos) | timestamptz | 8 bytes | NOT NULL |

### Tabla familia_intento_fallido

Base Supabase. Registra los códigos de invitación incorrectos para frenar a quien prueba códigos al azar.

**Tabla 19.** Diccionario de la tabla `familia_intento_fallido`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| creado_en | Fecha y hora del intento | timestamptz | 8 bytes | NOT NULL, DEFAULT now() |

### Tabla guardian_aporte (Supabase)

Base Supabase. Misiones del Guardián del Agua compartidas por la familia.

**Tabla 20.** Diccionario de la tabla `guardian_aporte` en Supabase

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| hogar | Familia del aporte | text | 64 | PK (compuesta), FK a familia_hogar, ON DELETE CASCADE |
| clave | Misión, inicio del periodo y participante | text | Variable | PK (compuesta), NOT NULL |
| mision | Código de la misión | text | Variable | NOT NULL, validada por la función |
| dia | Día en que se completó | date | 4 bytes | NOT NULL |
| autor_id | Miembro que la completó | uuid | 16 bytes | NOT NULL |
| apodo | Apodo del miembro | text | Variable | NOT NULL |
| activo | Indica si sigue completada | boolean | 1 byte | NOT NULL |
| revision | Número de cambio del aporte | integer | 4 bytes | NOT NULL |

### Tabla cortes

Base `cortes.sqlite3` del servicio de avisos. Avisos de cortes de agua recogidos de EPS Tacna, SUNASS y Facebook.

**Tabla 21.** Diccionario de la tabla `cortes`

| Campo | Descripción | Tipo de Dato | Longitud | Restricciones |
|---|---|---|---|---|
| id | Identificador del aviso en su fuente | TEXT | Variable | PK, NOT NULL |
| fuente | Origen del aviso: EPS, SUNASS o Facebook | TEXT | Variable | NOT NULL |
| url | Enlace a la publicación original | TEXT | Variable | NOT NULL |
| titulo | Título del aviso | TEXT | Variable | NOT NULL |
| tipo | PROGRAMADO, IMPREVISTO o POR_CONFIRMAR | TEXT | Variable | NOT NULL |
| distrito | Distrito afectado | TEXT | Variable | NULL |
| sector | Sector o zona afectada | TEXT | Variable | NULL |
| motivo | Motivo del corte | TEXT | Variable | NULL |
| inicio | Inicio del corte | TEXT | Variable | NULL |
| reposicion_estimada | Hora estimada de reposición | TEXT | Variable | NULL |
| restablecido | Momento en que se restableció el servicio | TEXT | Variable | NULL |
| publicado | Fecha de publicación del aviso | TEXT | Variable | NULL |
| categoria | Categoría del aviso (por ejemplo CORTE) | TEXT | Variable | NULL |
| detalle | Texto completo del aviso | TEXT | Variable | NULL |
| distrito_busqueda | Distrito en minúsculas y sin tildes, para buscar | TEXT | Variable | NOT NULL |

## Relaciones entre entidades

Las relaciones entre las tablas son las siguientes:

- **usuario – perfil_hogar (1 a 0..1):** un usuario configura como máximo un perfil de hogar; `perfil_hogar.usuarioId` toma el valor de `usuario.id`.
- **usuario – evento_llenado (1 a muchos):** un usuario registra muchos llenados, por `evento_llenado.usuarioId`.
- **usuario – novedad_deposito (1 a muchos):** un usuario declara muchas veces "me quedé sin agua", por `novedad_deposito.usuarioId`.
- **usuario – plan_recortes (1 a 0..1):** un usuario tiene como máximo un plan de recortes vigente.
- **hogar – guardian_aporte y guardian_memoria (1 a muchos):** los datos del Guardián se agrupan por `hogar`, que es "individual" o el hash de la familia cuando el teléfono se une a una.
- **familia_hogar – familia_miembro, familia_evento, familia_invitacion y guardian_aporte (1 a muchos):** son claves foráneas reales en Supabase; al borrar la familia se borra todo lo suyo.
- **evento_llenado y novedad_deposito – familia_evento:** cuando el teléfono está en una familia, sus llenados y declaraciones se suben a `familia_evento` con el mismo identificador, y los de los demás miembros se copian a las tablas locales.
- **liga_resumen – reporte_agua:** ambas guardan el mismo `hogar_hash`; por eso "Salir y borrar mis datos" elimina las filas del hogar en las dos tablas.
- **punto_cisterna – reporte_agua:** un reporte de cisterna guarda el código del punto en `punto_id`.

**Figura 4.** Flujo de datos entre el teléfono y la nube

```mermaid
flowchart LR
    subgraph TEL[Teléfono]
      A[(aguardapp.db)]
      L[(liga.db)]
      S[(sensor.db)]
    end
    subgraph SUP[Supabase]
      F[(familia_hogar, familia_miembro y familia_evento)]
      G[(guardian_aporte)]
      R[(liga_resumen y reporte_agua)]
      P[(punto_cisterna)]
    end
    C[(cortes.sqlite3 del servicio de avisos)]
    A -- familia_sincronizar --> F
    A -- guardian_tablero --> G
    L -- enviar_resumen --> R
    A -- enviar_reporte --> R
    P -- lectura REST --> A
    C -- API de avisos --> A
    SEN[Firebase, ThingSpeak o Bluetooth] --> S
```

## Reglas de negocio

### Depósito

- Los litros de un llenado están entre 0 y la capacidad del depósito; el nivel nunca baja de cero ni supera la capacidad.
- Dos llenados separados por menos de 6 horas se consideran un relleno y no cuentan para calcular el consumo.
- Un "me quedé sin agua" registrado menos de 1 hora después del llenado no cuenta para el consumo.
- Al declarar que se quedó sin agua, el consumo nuevo no puede variar más de 30 % respecto del anterior; al registrar un llenado se descarta el consumo aprendido.
- Los avisos del depósito no se guardan: se calculan a partir del perfil, los llenados y el plan de recortes.

### Sensor y notificaciones

- Una lectura del sensor se guarda como llenado solo si es más reciente que el último nivel registrado y si el tanque tiene al menos 1 litro.
- La tabla `lectura_sensor` guarda una sola lectura por canal; cada lectura nueva reemplaza a la anterior.
- Cada notificación enviada se guarda en `notificacion_recibida`; la campana muestra las 100 más recientes.

### Liga del Agua y reportes

- Solo se acepta el resumen de la semana en curso, en hora de Perú, y un hogar tiene un solo resumen por semana.
- Un distrito necesita al menos 5 hogares para mostrar puntaje; los hogares verificados pesan el doble.
- Un reporte de vecinos se muestra cuando al menos 2 hogares coinciden; se rechaza el mismo reporte en 3 horas y más de 10 reportes por hora de un hogar, y el servidor lo borra a los 2 días.

### Modo familia y Guardián del Agua

- Una familia tiene como máximo 10 miembros y 5 códigos de invitación activos; cada código vence a los 15 minutos y sirve una sola vez.
- Los eventos de la familia se conservan 120 días y un envío tiene como máximo 300 eventos.
- Si el último miembro sale de la familia, se borran todos sus datos.
- Cada misión del Guardián otorga su XP una vez por periodo y por participante, o una vez por hogar si es compartida; un aporte solo lo reemplaza una revisión más nueva de su autor.

### Privacidad

- Ninguna tabla guarda nombres, correos, teléfonos ni ubicaciones de los usuarios.
- En Supabase las tablas tienen seguridad por filas activada y sin permisos para el rol anónimo; la aplicación solo usa las funciones autorizadas.

## Objetos de la Base de Datos

### Procedimientos Almacenados

Supabase expone funciones de PostgreSQL (RPC) con `security definer`, que la aplicación llama con la clave pública.

**Tabla 22.** Funciones de Supabase

| Nombre | Tipo | Tabla Relacionada | Descripción |
|---|---|---|---|
| enviar_resumen | Función RPC | liga_resumen | Guarda o actualiza el resumen semanal del hogar |
| ranking_semana | Función RPC | liga_resumen | Ranking de una semana; se mantiene para versiones anteriores |
| ranking_mes | Función RPC | liga_resumen | Ranking mensual de distritos por mediana |
| borrar_mis_datos | Función RPC | liga_resumen, reporte_agua | Borra todo lo que envió el hogar |
| enviar_reporte | Función RPC | reporte_agua | Guarda un reporte y aplica los límites de envío |
| reportes_recientes | Función RPC | reporte_agua | Reportes confirmados por 2 hogares o más |
| familia_crear | Función RPC | familia_hogar, familia_miembro | Crea la familia con el perfil del hogar |
| familia_invitar | Función RPC | familia_invitacion | Genera un código de invitación de 10 caracteres |
| familia_unirse | Función RPC | familia_invitacion, familia_miembro | Canjea un código y agrega al miembro |
| familia_sincronizar | Función RPC | familia_evento, familia_hogar | Sube eventos y perfil, y devuelve los de la familia |
| familia_salir | Función RPC | familia_miembro, familia_hogar | Saca al teléfono y borra la familia si queda vacía |
| familia_reiniciar | Función RPC | familia_hogar y relacionadas | Cambia el secreto y deja solo a quien lo pide |
| guardian_tablero | Función RPC | guardian_aporte, familia_hogar | Sincroniza los aportes y calcula la etapa de la represa |
| guardian_sincronizar | Función interna | guardian_aporte | Valida y guarda los aportes; la llama guardian_tablero |
| guardian_sensor | Función RPC | familia_hogar | Guarda o lee el canal de ThingSpeak del hogar |
| familia_hash | Función interna | familia_hogar | Calcula el hash del secreto de la familia |
| familia_exigir_miembro | Función interna | familia_miembro | Corta la operación si el teléfono ya no es miembro |

### Objetos de la Base de Datos - Índices, migraciones y consultas

**Tabla 23.** Índices, migraciones y consultas de AguardApp

| Nombre | Tipo | Tabla Relacionada | Descripción |
|---|---|---|---|
| reporte_agua_creado_en_idx | Índice | reporte_agua | Acelera el borrado y la consulta por fecha |
| reporte_agua_hogar_idx | Índice | reporte_agua | Acelera los límites de envío por hogar |
| familia_evento_hogar_idx | Índice | familia_evento | Acelera la lectura de eventos por familia y fecha |
| cortes_distrito | Índice | cortes | Acelera la búsqueda de avisos por distrito |
| AutoMigration 1→2 a 5→6 | Migración de Room | aguardapp.db | Agrega tablas conservando los datos; los esquemas se exportan en app/schemas |
| fallbackToDestructiveMigration | Migración de Room | lectura_sensor | Si cambia el esquema, se recrea la tabla, porque solo guarda una copia |
| DepositoDao | DAO de Room | perfil_hogar, evento_llenado, novedad_deposito, plan_recortes | Consultas y guardado del depósito |
| FamiliaDao | DAO de Room | perfil_hogar, evento_llenado, novedad_deposito | Aplica en una transacción lo que llega de la familia |
| GuardianDao | DAO de Room | guardian_aporte, guardian_memoria | Aportes pendientes, memoria y traspaso a la familia |
| NotificacionDao | DAO de Room | notificacion_recibida | Historial y marcado de leídas |
| PresaDao, LigaDao, LecturaSensorDao, UsuarioDao | DAO de Room | presa, marca_nivel, lectura_sensor, usuario | Lectura y guardado de cada tabla |

### Eventos

AguardApp no usa disparadores (triggers) ni eventos programados dentro de las bases de datos. Las tareas periódicas se hacen fuera de ellas:

**Tabla 24.** Tareas periódicas relacionadas con los datos

| Nombre | Tipo | Tabla Relacionada | Descripción |
|---|---|---|---|
| RevisarNotificacionesWorker | Tarea de WorkManager (cada 30 min) | lectura_sensor, notificacion_recibida | Lee el sensor, decide qué notificar y guarda cada notificación |
| Limpieza de reportes | Dentro de enviar_reporte | reporte_agua | Borra los reportes de más de 2 días en cada envío |
| Limpieza de eventos | Dentro de familia_sincronizar | familia_evento | Borra los eventos de más de 120 días |
| Limpieza de invitaciones | Dentro de familia_invitar y familia_unirse | familia_invitacion, familia_intento_fallido | Borra códigos vencidos e intentos de más de 1 hora |
| Sincronización de avisos | Servicio de avisos (Python) | cortes | Importa periódicamente los avisos de EPS, SUNASS y Facebook |

## CONCLUSIONES

- AguardApp reparte sus datos según su uso: lo personal se queda en el teléfono con Room, lo compartido entre teléfonos o entre vecinos va a Supabase, y los avisos públicos de cortes viven en el servicio de avisos.
- La base principal del teléfono llegó a la versión 6 sin perder datos, porque cada versión agregó tablas con migraciones automáticas.
- Los datos que salen del teléfono son anónimos: los hogares se identifican con un hash, y las tablas de Supabase solo se usan mediante funciones que validan cada envío.
- Las reglas de negocio se aplican en dos niveles: en el dominio de la aplicación, para el depósito y el Guardián, y en las funciones y restricciones CHECK de Supabase, para la Liga, los reportes y la familia.

## RECOMENDACIONES

- Guardar el script de creación de `punto_cisterna` junto con los demás archivos de `supabase/`, para poder recrear toda la base en la nube.
- Declarar claves foráneas en Room entre `usuario` y las tablas del depósito si en el futuro hay varios usuarios en el mismo teléfono.
- Mantener exportados los esquemas de Room en `app/schemas/` y probar cada migración nueva antes de publicarla.
- Programar en Supabase una limpieza periódica de `reporte_agua` y `familia_evento`, para no depender de que lleguen envíos nuevos.

## BIBLIOGRAFÍA

- Android Developers. Guardar contenido en una base de datos local con Room: <https://developer.android.com/training/data-storage/room>
- Android Developers. Migrar la base de datos de Room: <https://developer.android.com/training/data-storage/room/migrating-db-versions>
- Supabase. Database Functions: <https://supabase.com/docs/guides/database/functions>
- Supabase. Row Level Security: <https://supabase.com/docs/guides/database/postgres/row-level-security>
- PostgreSQL. Data Types: <https://www.postgresql.org/docs/current/datatype.html>
- SQLite. Datatypes In SQLite: <https://www.sqlite.org/datatype3.html>
