# AguardApp — Documento de Especificación de Requerimientos de Software (SRS)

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

## Índice

1. [Generalidades de la Empresa](#1-generalidades-de-la-empresa)
2. [Visionamiento de la Empresa](#2-visionamiento-de-la-empresa)
3. [Análisis de Procesos](#3-análisis-de-procesos)
4. [Especificación de Requerimientos de Software](#4-especificación-de-requerimientos-de-software)
5. [Fase de Desarrollo](#5-fase-de-desarrollo)
6. [Conclusiones](#6-conclusiones)
7. [Recomendaciones](#7-recomendaciones)
8. [Bibliografía](#8-bibliografía)
9. [Webgrafía](#9-webgrafía)

---

## 1. Generalidades de la Empresa

### 1.1. Nombre de la Empresa

AguardApp: sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna.

### 1.2. Visión

Ser un referente en el desarrollo de soluciones móviles con impacto social en la región de Tacna, aplicando buenas prácticas de ingeniería de software para resolver problemas reales de la comunidad.

### 1.3. Misión

Desarrollar aplicaciones móviles accesibles y de calidad que mejoren la vida de los ciudadanos; para este proyecto, ayudando a los hogares de Tacna a saber cuánta agua les queda en su depósito y hasta cuándo les alcanza durante el racionamiento.

### 1.4. Organigrama

**Figura 1.** Organigrama del equipo de desarrollo AguardApp

```mermaid
flowchart TB
    JP["Jefe de Proyecto:<br/>Cristhian Mamani"]
    D1["Desarrollo:<br/>Dayan Jahuira"]
    D2["Desarrollo /<br/>Líder de Pruebas:<br/>Iker Sierra"]
    D3["Desarrollo<br/>y Despliegue:<br/>Jimmy Llica"]
    JP --> D1
    JP --> D2
    JP --> D3
```

## 2. Visionamiento de la Empresa

### 2.1. Descripción del Problema

La ciudad de Tacna se abastece de agua potable bajo un esquema de racionamiento, con servicio solo durante algunas horas al día. Los hogares almacenan agua en tanques elevados, cisternas o bidones, pero no saben cuánta agua les queda ni hasta qué hora les alcanzará. La información sobre cortes, cisternas y consumo está dispersa entre comunicados, redes sociales y el recibo mensual. Por eso se quedan sin agua de forma imprevista, compran agua de emergencia a sobreprecio y no ajustan su consumo a tiempo.

### 2.2. Objetivos de Negocios

- Reducir la incertidumbre de los hogares sobre cuánta agua les queda en su depósito.
- Disminuir los gastos por compra de agua de emergencia anticipando cuándo se acabará el agua.
- Fomentar el ahorro con recomendaciones concretas, metas de consumo y una competencia entre distritos.
- Reunir en una sola aplicación los avisos de cortes, los puntos de cisterna y lo que reportan los vecinos.

### 2.3. Objetivos de Diseño

- Construir una aplicación Android nativa con Kotlin y Jetpack Compose.
- Garantizar que la gestión del depósito funcione 100 % sin conexión, con una base de datos local (Room / SQLite) como única fuente de verdad; las funciones de mapa, sensor por internet, Liga del Agua, Recibos EPS, Avisos EPS, Mi familia y represas usan internet.
- Aplicar el patrón MVVM en la presentación y una organización por dominio (DDD), con el dominio independiente de Android.
- Proteger la privacidad: los datos del depósito quedan en el teléfono; lo que se envía a la nube es anónimo y con consentimiento, y los permisos de ubicación, notificaciones y Bluetooth son opcionales.

### 2.4. Alcance del proyecto

El sistema comprende la configuración del hogar (tipo y capacidad del depósito, habitantes, hábitos de consumo y hora habitual de llegada del agua), el registro de llenados completos o parciales, el cálculo del nivel actual del depósito, la proyección de la hora de agotamiento, el cálculo del déficit de litros hasta el próximo llenado, las recomendaciones de recorte de consumo, la declaración de "me quedé sin agua", con la que la aplicación aprende el consumo real del hogar, y los avisos del depósito.

A esa base se suman: el mapa de los puntos de reparto de agua en cisterna con los reportes anónimos de los vecinos; la lectura del nivel real del tanque desde un sensor IoT (ESP32 con sensor ultrasónico) por Bluetooth clásico, con calibración desde la app y detección de posibles fugas; las notificaciones fuera de la aplicación y su bandeja; el widget del tanque; la Liga del Agua, con puntaje semanal, ranking mensual y duelos entre distritos; la consulta de los recibos de EPS Tacna; los avisos de cortes de la provincia; el Guardián del Agua; el modo Mi familia y el estado de las represas de Tacna.

La aplicación es nativa para Android y se desarrolla con Kotlin, Jetpack Compose, Room, Koin, Navigation Compose, Google Maps Compose, Retrofit, WorkManager y Jetpack Glance. No se necesita una cuenta: el hogar se identifica con un código anónimo creado en el teléfono. La consulta de recibos usa la cuenta que el propio usuario tiene en la oficina virtual de EPS Tacna.

Quedan fuera del alcance de esta versión: la consulta del sector y del cronograma oficial por sector, el inicio de sesión con Google, las notificaciones enviadas desde un servidor (push), el asistente hídrico con inteligencia artificial y la versión para iOS.

### 2.5. Viabilidad del Sistema

Según el Informe de Factibilidad (FD01, Versión 3.0), el proyecto es viable en las dimensiones técnica, económica (inversión estimada de S/ 17,720.00 con VAN positivo y TIR del 22.2 %), operativa, legal (Ley N.° 29733), social y ambiental. La versión final no agrega costos: no hay servidor propio para la aplicación y los servicios externos (Supabase, Firebase y Google Maps) se usan dentro de su plan gratuito.

### 2.6. Información obtenida del Levantamiento de Información

Para especificar los requerimientos se revisaron estas fuentes de información:

- **Hábitos de los hogares durante el racionamiento:** cómo almacenan el agua (tanque elevado, cisterna o bidones), a qué hora suele llegar y en qué actividades se consume (duchas, lavadora y riego). Con ellos se definieron el formulario del hogar y los parámetros de consumo (RN-06).
- **Comunicados de EPS Tacna y de SUNASS:** avisos de cortes, trabajos y abastecimiento por sector, que se publican en sus páginas y redes sociales. Con ellos se definieron los filtros por sector EPS, tipo y periodo de Avisos EPS (RF-14).
- **Oficina virtual y recibo de EPS Tacna:** campos del recibo (mes facturado, volumen facturado en m³ y total a pagar) y forma de acceso a la oficina virtual (RF-19).
- **Datos abiertos:** el inventario de presas de la Autoridad Nacional del Agua (RF-21) y los límites de los distritos de Tacna de OpenStreetMap, con el ubigeo del INEI (RF-10 y RF-17).

## 3. Análisis de Procesos

A partir de la observación del comportamiento de los hogares durante el racionamiento, se modelaron el proceso actual (manual) y el proceso propuesto (con AguardApp).

### a) Diagrama del Proceso Actual – Diagrama de actividades

Actualmente, el vecino llena su depósito cuando llega el agua y la usa sin saber cuánto le queda, lo que lo lleva a quedarse sin agua y comprarla de emergencia.

**Figura 2.** Proceso actual de gestión del agua en el hogar

```mermaid
flowchart TD
    A([Inicio]) --> B["Llega el agua"]
    B --> C["Llena tanques y<br/>recipientes de golpe"]
    C --> D["Usa el agua sin<br/>controlar el depósito"]
    D --> E{"¿Se quedó sin agua<br/>antes del próximo llenado?"}
    E -- Sí --> F["Compra agua de<br/>emergencia a sobreprecio"]
    E -- No --> Z([Fin])
    F --> Z
```

### b) Diagrama del Proceso Propuesto – Diagrama de actividades Inicial

Con AguardApp, el vecino configura su hogar una vez, registra cada llenado con un toque (o lo registra el sensor) y consulta en todo momento cuánta agua le queda, hasta cuándo le alcanza y cuántos litros le faltarán antes del próximo llenado. Si el agua no alcanza, la aplicación le avisa, le sugiere qué recortar y le indica a qué cisterna ir.

**Figura 3.** Proceso propuesto con AguardApp

```mermaid
flowchart TD
    S((●)) --> A1["Abrir AguardApp"]
    A1 --> D0{"¿Primera vez?"}
    D0 -- Sí --> A0["Aceptar el uso de datos<br/>en el teléfono (Bienvenida)"]
    A0 --> D1
    D0 -- No --> D1{"¿El hogar está<br/>configurado?"}
    D1 -- No --> A2["Configurar el hogar: tipo y capacidad,<br/>habitantes, hábitos y hora de llegada del agua"]
    A2 --> M1(( ))
    D1 -- Sí --> M1
    M1 --> D2{"¿Llegó el agua?"}
    D2 -- Sí --> A3["Registrar llenado<br/>(o lectura del sensor)"]
    A3 --> M2(( ))
    D2 -- No --> M2
    M2 --> A4["Calcular el nivel actual"]
    A4 --> A5["Proyectar hasta cuándo alcanza"]
    A5 --> A6["Calcular el déficit hasta<br/>el próximo llenado"]
    A6 --> AV["Avisar dentro y fuera de la app<br/>(déficit, nivel bajo, volvió el agua)"]
    AV --> D3{"¿Hay déficit?"}
    D3 -- Sí --> A7["Consultar qué recortar<br/>y la cisterna conveniente"]
    D3 -- No --> M3(( ))
    A7 --> M3
    M3 --> D4{"¿Se acabó el agua<br/>antes de lo previsto?"}
    D4 -- Sí --> A8["Declarar 'me quedé sin agua'<br/>y ajustar el consumo"]
    D4 -- No --> E((◉))
    A8 --> E
```

## 4. Especificación de Requerimientos de Software

### a) Cuadro de Requerimientos funcionales Inicial

**Tabla 1.** Requerimientos funcionales iniciales

| ID | Requerimiento | Descripción | Prioridad |
|---|---|---|---|
| RF-01 | Mostrar bienvenida | Presentar la aplicación la primera vez y pedir el consentimiento para guardar los datos del hogar en el teléfono. | Alta |
| RF-02 | Configurar el hogar | Registrar el tipo de depósito, su capacidad, los habitantes, los hábitos de consumo y la hora habitual de llegada del agua. | Alta |
| RF-03 | Registrar llenado | Registrar un llenado completo (la capacidad del depósito) o parcial (los litros indicados por el usuario). | Alta |
| RF-04 | Consultar el depósito | Mostrar el nivel actual, el porcentaje, el último llenado, hasta cuándo alcanza el agua y el consumo estimado. | Alta |
| RF-05 | Calcular el déficit | Calcular los litros que faltarán antes del próximo llenado. | Alta |
| RF-06 | Recomendar recortes | Mostrar recomendaciones de ahorro según los hábitos del hogar y recalcular en vivo los litros ganados y los que faltan. | Media |
| RF-07 | Declarar que se quedó sin agua | Registrar que el agua se acabó ahora o a una hora anterior y ajustar el consumo estimado del hogar. | Media |
| RF-08 | Operar sin conexión | Gestionar el depósito sin internet, guardando toda la información en el teléfono. | Alta |
| RF-09 | Consultar avisos | Mostrar dentro de la aplicación las alertas del depósito y llevar al usuario a la pantalla que las resuelve. | Media |
| RF-10 | Consultar el mapa de cisternas | Mostrar en un mapa los puntos de reparto de agua en cisterna de Tacna, con su horario y estado. | Media |
| RF-11 | Consultar el nivel del sensor | Leer el nivel real del tanque medido por un sensor IoT y usarlo como nivel actual del depósito. | Media |

### b) Cuadro de Requerimientos No funcionales

**Tabla 2.** Requerimientos no funcionales

| ID | Requerimiento | Descripción |
|---|---|---|
| RNF-01 | Disponibilidad | La gestión del depósito, los avisos del depósito y el Guardián del Agua operan al 100 % sin conexión, con Room como única fuente de verdad. Sin internet, las funciones en línea muestran el motivo y, cuando existe, la última copia guardada (puntos de cisterna, represas, recibos, última lectura del sensor); el resto de la aplicación sigue funcionando. |
| RNF-02 | Rendimiento | Las pantallas deben responder en un máximo de 2 segundos en condiciones normales; los cálculos se hacen en el dispositivo y las consultas de red se ejecutan fuera del hilo principal. |
| RNF-03 | Privacidad y seguridad | El depósito permanece local y el respaldo automático de Android está desactivado. El hogar se identifica con un UUID local y, ante la nube, con un código anónimo derivado; no hay cuentas. La Liga envía su resumen solo con consentimiento y los reportes de vecinos nunca envían la ubicación. Los permisos son internet, ubicación (opcional, al abrir el mapa), notificaciones (Android 13+, opcional) y dispositivos cercanos por Bluetooth (solo al conectar el sensor, sin ubicar al usuario). La consulta EPS no guarda la contraseña y cifra la sesión con Android Keystore; el acceso HTTP se permite solo para el dominio de la oficina virtual. Las claves de servicios en el código son de solo lectura o públicas (clave anon de Supabase con seguridad por fila). |
| RNF-04 | Usabilidad y accesibilidad | Interfaz con Material 3, una sola familia tipográfica, textos legibles que respetan el tamaño de letra del sistema, botones grandes y mensajes de error claros debajo de cada campo. |
| RNF-05 | Compatibilidad | Android 7.0 (API 24) o superior; probado contra la API 36. |
| RNF-06 | Mantenibilidad | Arquitectura MVVM + DDD: dominio en Kotlin puro, independiente de Android; cada funcionalidad en su paquete `feature/…`; inyección con Koin por módulos y pruebas unitarias del dominio. |
| RNF-07 | Exactitud del cálculo | La estimación del consumo debe usar el historial real del hogar cuando haya datos suficientes y limitar los cambios bruscos ante un error del usuario. |
| RNF-08 | Consumo de batería y datos | Las consultas periódicas se limitan: notificaciones cada 30 min con WorkManager, widget cada hora y revisión inmediata de notificaciones solo con datos del teléfono. |

### c) Cuadro de Requerimientos funcionales Final

Tras el análisis se mantuvieron los requerimientos iniciales, se precisaron sus validaciones y se agregaron los requerimientos RF-12 a RF-22, que amplían la aplicación con funciones de ahorro, información y comunidad:

**Tabla 3.** Requerimientos funcionales finales

| ID | Requerimiento | Descripción | Prioridad |
|---|---|---|---|
| RF-01 | Mostrar bienvenida | Se muestra solo la primera vez. La casilla de consentimiento empieza sin marcar y el botón "Empezar" queda deshabilitado hasta que el usuario la marque. | Alta |
| RF-02 | Configurar el hogar | Capacidad entre 200 y 5000 L; habitantes entre 1 y 12; hábitos (duchas por día, lavadora, riego) y hora del próximo llenado obligatoria, escrita con 4 números en formato de 24 h (el ":" se agrega solo). Capacidad (en pasos de 50 L), habitantes y duchas por día (0 a 6) se ajustan con controles que no permiten salir del rango. Si al tocar Guardar falta la hora o no es válida, no se guarda y se muestra el error debajo del campo. El consumo estimado se recalcula en vivo. Se usa al inicio y para editar desde Mi depósito. | Alta |
| RF-03 | Registrar llenado | Completo: se registran los litros de la capacidad. Parcial: los litros deben ser mayores que 0 y no superar la capacidad. No se pueden registrar llenados en el futuro. Se accede desde Inicio, Mi depósito o el aviso "¿Llegó el agua a tu casa?". | Alta |
| RF-04 | Consultar el depósito | Nivel actual en litros y porcentaje, último llenado, "Te alcanza hasta", próximo llenado, consumo en L/h y promedio en L/persona/día. Se actualiza solo cada minuto. Inicio muestra el mismo nivel en su tarjeta principal. | Alta |
| RF-05 | Calcular el déficit | Déficit = consumo por hora × horas hasta el próximo llenado − nivel actual (nunca negativo). | Alta |
| RF-06 | Recomendar recortes | Solo se sugieren las acciones que corresponden a los hábitos del hogar, con litros calculados para ese hogar; se muestra "Ahorras X L" y "Aún te faltan Y L" o "¡Con esto te alcanza hasta el próximo llenado!". Lo marcado se guarda como plan de recortes hasta el próximo llenado y se refleja en Mi depósito y en Avisos. | Media |
| RF-07 | Declarar que se quedó sin agua | Opciones "Se acabó ahora" o "Se acabó antes, a las HH:mm" (4 números en formato de 24 h). Una hora posterior a la actual se toma como del día anterior. La hora debe estar completa, existir y quedar después del último llenado; cada caso tiene su propio mensaje. Antes de registrar se muestra lo proyectado frente a lo ocurrido. El botón Registrar no permite registros duplicados. | Media |
| RF-08 | Operar sin conexión | Todas las funciones del depósito trabajan con la base local. Las funciones en línea necesitan internet; sin conexión, el resto de la aplicación funciona igual. | Alta |
| RF-09 | Consultar avisos | Se abre desde "Ver avisos" en Mi depósito. Los avisos se generan según RN-11, cada tipo con su color; al tocar uno se navega a Qué recortar, a Registrar llenado completo o de vuelta a Mi depósito. Sin avisos se indica que el depósito alcanza hasta el próximo llenado. | Media |
| RF-10 | Consultar el mapa de cisternas | Se abre desde la tarjeta "Mapa" de Inicio. Muestra sobre Google Maps los puntos de reparto leídos de la tabla `punto_cisterna` de Supabase (con una copia local para usarlos sin internet), con un marcador coloreado por estado (activo, en ruta, terminado). Con permiso de ubicación, lista las cisternas a menos de 10 km de la más cercana a la más lejana; sin permiso, lista todas. El aviso "Antes de que se acabe" cruza la hora de agotamiento del depósito con el próximo llenado y sugiere la cisterna conveniente (RN-21). La lista va en un panel deslizable; en pantalla completa se ven los límites de los cinco distritos y, al tocar uno, su tarjeta con los reportes de los vecinos y, si se activan, los colores de la Liga. | Media |
| RF-11 | Consultar el nivel del sensor | La tarjeta "Sensor del tanque" de Mi depósito se conecta por Bluetooth clásico (puerto serie) al ESP32 "Aguarda-Tanque" ya vinculado en el teléfono: "1. Vincular Bluetooth" abre los ajustes, "2. Conectar sensor" pide el permiso de dispositivos cercanos y la tarjeta muestra cada segundo los litros y la distancia medidos. "Calibrar sensor" guarda tres puntos (recipiente vacío, 1 L y 2 L) con 10 lecturas cada uno y permite borrar la calibración. No usa internet. Si el hogar configura un canal de ThingSpeak en Mi familia, sus lecturas se guardan en `sensor.db` para el widget, las notificaciones y la detección de fugas. Si no hay conexión, permiso o datos, la tarjeta muestra el motivo. | Media |
| RF-12 | Completar misiones del Guardián del Agua | Desde Ahorro se ven las misiones del día (rutas Consumo y Reserva), la racha, el nivel con su anillo de XP, el calendario y los niveles del Guardián con la represa que evoluciona. Las misiones se proponen según el contexto del hogar y otorgan XP una vez por periodo (RN-18). Funciona sin conexión. | Media |
| RF-13 | Ver el nivel del tanque en un widget | Widget 2x1 para la pantalla de inicio con el porcentaje del tanque, los litros sobre la capacidad y un ícono de conexión encendido si el sensor envió una lectura en los últimos 10 minutos. Se actualiza una vez por hora; sin conexión muestra la última lectura guardada. Al tocarlo se abre la aplicación. | Baja |
| RF-14 | Consultar avisos de agua y saneamiento | El módulo Avisos EPS de Inicio muestra los comunicados de cortes, trabajos y abastecimiento de la provincia de Tacna. El usuario filtra por sector EPS, tipo y periodo, busca calles o asociaciones, consulta la guía de sectores, amplía el texto y abre la publicación original. | Media |
| RF-15 | Recibir notificaciones fuera de la app | Una revisión periódica cada 30 min y una revisión inmediata al cambiar Mi depósito avisan, aunque la aplicación esté cerrada, cuando vuelve el agua, cuando el tanque está al 20 % o menos, cuando se publica un aviso de agua nuevo y para no perder la racha de ahorro (RN-17). Requiere el permiso de notificaciones en Android 13+, que se pide con una explicación y acceso a los ajustes si se bloquea. Cada notificación enviada se guarda y se consulta en la campana de Inicio, con las no leídas resaltadas y la opción "Marcar todas como leídas". Al tocar una notificación (en la campana o en Android) se abre su apartado: las del tanque abren Mi depósito y la de un aviso nuevo abre Avisos EPS en la tarjeta de ese aviso, resaltada. | Media |
| RF-16 | Medir el consumo en la Liga del Agua | En "Mi tanque" el usuario marca cuánta agua hay en su tanque. El consumo se calcula entre dos marcas sin llenados de por medio (RN-13). "Mi consumo" muestra los litros por persona al día de las últimas 6 semanas, la recta de tendencia por regresión lineal, la proyección de la próxima semana y el R². "Mi puntaje" muestra el puntaje semanal. | Media |
| RF-17 | Competir en el ranking de distritos | Con consentimiento explícito, el hogar envía cada semana un resumen anónimo (código, distrito, litros por persona y puntaje). El ranking mensual ordena los distritos según RN-14 y muestra medallas, la tarjeta "Tu distrito" y cuántos hogares le faltan a cada distrito para competir. Los duelos enfrentan a distritos que ya compiten y rotan cada mes. "Salir y borrar mis datos" elimina lo enviado. | Media |
| RF-18 | Reportar el estado del agua | Desde el mapa, el botón "Reportar" permite avisar "Sin agua en mi cuadra", "Ya llegó el agua a mi cuadra", "Llegó la cisterna" o "La cisterna ya se fue". Los reportes se muestran según RN-15 en la tarjeta del distrito, bajo la cisterna y como "En tu distrito". | Media |
| RF-19 | Consultar los recibos de EPS Tacna | Vincular la cuenta de la oficina virtual, actualizar el último recibo o importar el historial completo, y desvincular. Se guardan por mes el consumo en m³, el cargo del mes, la deuda y el total a pagar (RN-16). La pantalla muestra la evolución del consumo o del cargo en un gráfico, compara el último consumo con el promedio, permite definir una meta mensual, descargar o ver el PDF original y leer un recibo desde una foto con reconocimiento de texto en el teléfono. | Media |
| RF-20 | Compartir el tanque con la familia | En Mi familia, un teléfono crea la familia y genera un código o QR de invitación; otro lo escribe o lo escanea para unirse con un apodo. Los llenados, los "me quedé sin agua", el perfil del hogar y las misiones compartidas se sincronizan entre los teléfonos (RN-20). Se puede salir de la familia o sacar a todos y crear un código nuevo. | Baja |
| RF-21 | Consultar las represas de Tacna | Muestra en mapa y lista las presas del departamento de Tacna según el inventario de la Autoridad Nacional del Agua: nombre, distrito, uso y volumen útil. Se guardan en el teléfono y se ven sin conexión después de la primera carga. | Baja |
| RF-22 | Detectar posibles fugas | Con el historial del sensor de la última madrugada, la tarjeta de fugas de Mi depósito indica "sin fuga", "posible fuga" (con los litros por hora y por mes estimados) o "no concluyente", según RN-19. | Baja |

### d) Reglas de Negocio

**Tabla 4.** Reglas de negocio

| ID | Regla de negocio |
|---|---|
| RN-01 | El agua llega todos los días a la hora configurada: el próximo llenado es hoy a esa hora si aún no pasó, o mañana si ya pasó. |
| RN-02 | El nivel del depósito baja de forma lineal desde el último llenado según el consumo por hora; nunca es menor que cero ni mayor que la capacidad. |
| RN-03 | El consumo se estima en este orden: (1) el consumo aprendido en la última declaración de "me quedé sin agua", mientras no se registre un llenado nuevo ni se edite el hogar; (2) con el historial del hogar si hay datos suficientes; (3) con los hábitos declarados y (4) si no hay nada, suponiendo que el depósito dura 48 horas. |
| RN-04 | El historial alcanza para estimar con al menos un intervalo "observado" (terminó con "me quedé sin agua") o con dos intervalos entre llenados. Se usan los 5 más recientes; si entre ellos hay intervalos observados, se usan solo esos. El consumo es la mediana de los litros por hora de los intervalos elegidos. |
| RN-05 | Dos llenados separados por menos de 6 horas se consideran un relleno y no cuentan para el consumo; un "me quedé sin agua" registrado menos de 1 hora después del llenado tampoco cuenta; un intervalo de más del doble de la mediana se descarta como un llenado olvidado. |
| RN-06 | El consumo por hábitos se calcula con 60 L por persona al día más 30 L por ducha, 100 L si usa lavadora y 150 L si riega el jardín, repartidos en 12 horas de uso al día. |
| RN-07 | Al declarar que se quedó sin agua, el nuevo consumo no puede variar más de un 30 % respecto del anterior en una sola declaración. |
| RN-08 | Al registrar un llenado se descarta el consumo aprendido y se vuelve a estimar con todo el historial. |
| RN-09 | Las recomendaciones de recorte y su ahorro diario son: no lavar ropa hoy (100 L, si usa lavadora), no regar el jardín (150 L, si riega), duchas de 5 minutos (la mitad de 30 L por ducha × duchas por día × habitantes), lavar los platos en un recipiente (8 L por persona) y echar al inodoro agua ya usada (10 L por persona). El ahorro se multiplica por la parte del día de uso que falta hasta el próximo llenado, con un máximo de un día. |
| RN-10 | El usuario se identifica con un UUID local que se crea una sola vez y no cambia. |
| RN-11 | Los avisos del depósito se generan así: si el hogar no tiene llenados, solo "¿Llegó el agua a tu casa?"; si queda déficit después de descontar los recortes elegidos, "Tu reserva se agota antes de que vuelva el agua"; y si el nivel actual es menor al 20 % de la capacidad, "Te queda poca agua". Se calculan al vuelo y no se guardan. |
| RN-12 | Las lecturas del canal de ThingSpeak del hogar se guardan en `sensor.db`; el widget y las notificaciones usan la más reciente si llegó en las últimas 2 horas. Por Bluetooth, los litros se calculan en el ESP32 con los tres puntos de calibración (vacío, 1 L y 2 L) y solo se muestran en la tarjeta del sensor; mientras no esté calibrado, la tarjeta muestra solo la distancia. |
| RN-13 | Liga del Agua: el consumo se mide entre dos marcas de nivel sin llenados de por medio y requiere al menos 24 horas medidas. El puntaje semanal suma la mejora frente al consumo habitual (hasta 50 puntos, con el máximo al mejorar 20 %), los días con retos de ahorro (hasta 30) y los días con marca (hasta 20). El consumo habitual es la mediana de las 4 semanas anteriores o, si no hay, el del último recibo. La tendencia se calcula con al menos 3 semanas medidas de las últimas 6. |
| RN-14 | Ranking de distritos: el mes lo decide el lunes de la semana en curso; cada hogar cuenta una vez con el promedio de sus semanas del mes. El puntaje del distrito es la mediana de sus hogares, los hogares verificados (consumo leído de un recibo de hasta 2 meses) pesan el doble y un distrito necesita al menos 5 hogares para competir. |
| RN-15 | Reportes de vecinos: solo se envían el tipo de reporte, el distrito (o la cisterna) y el código anónimo del hogar, nunca la ubicación. Un reporte se muestra cuando al menos 2 hogares distintos coinciden, permanece 6 horas en pantalla y el servidor lo borra a los 2 días. Se rechaza el mismo reporte repetido en 3 horas y más de 10 reportes por hora de un hogar. |
| RN-16 | Recibos EPS: un recibo se guarda solo si el periodo, el consumo en m³ y el total a pagar son inequívocos y el periodo no es futuro; nunca se deduce el consumo del importe ni de las lecturas. Una nueva lectura del mismo mes actualiza su registro. La contraseña no se guarda y el acceso HTTP se limita al dominio de la oficina virtual. |
| RN-17 | Notificaciones: "Volvió el agua" se envía una vez por subida si, pasada la hora habitual de llenado, el nivel está más alto que en la revisión anterior; "Tanque al 20 %" se envía una vez cuando el nivel llega a 20 % o menos y vuelve a enviarse solo después de que suba; "Nuevo aviso" solo si el aviso más reciente es distinto del último visto; y "Racha" una vez al día desde las 7 p. m. si aún no se cumplió un reto. El nivel usado es el del sensor si envió datos en las últimas 2 horas; si no, el estimado. |
| RN-18 | Guardián del Agua: cada misión otorga su XP una vez por periodo (día, semana o mes) y por participante, o una vez por hogar si es compartida. Alcanzar el nivel N requiere 100 × (N − 1) + 25 × (N − 1) × (N − 2) / 2 XP; los niveles 1, 5, 10 y 20 desbloquean los rangos Explorador, Protector, Guardián Hídrico y Maestro del Agua. |
| RN-19 | Detección de fugas: se analizan las lecturas entre la 1:00 y las 5:00 en bloques de 30 minutos con al menos 3 lecturas, y se necesitan al menos 4 bloques. Si el nivel sube en algún tramo o un solo tramo explica más del 60 % de la bajada, el resultado es "no concluyente"; si baja 1.5 % o más, "posible fuga"; si no, "sin fuga". |
| RN-20 | Mi familia: el código de invitación vale 15 minutos. Los llenados y los "me quedé sin agua" compartidos solo se agregan, nunca se editan; el perfil del hogar es el mismo para todos los teléfonos y gana el último cambio sincronizado. |
| RN-21 | Cisterna conveniente: es la más cercana que no ha terminado ni pasó su hora de fin. Si el agua no alcanza hasta el próximo llenado, el aviso indica cuándo se acaba y a qué cisterna ir; si alcanza, la sugiere por si se necesita más. |

## 5. Fase de Desarrollo

### 5.1. Perfiles de Usuario

**Tabla 5.** Perfiles de usuario

| Perfil | Descripción | Permisos principales |
|---|---|---|
| Jefe de hogar | Persona que administra el agua de la casa | Todas las funciones: configurar el hogar, registrar llenados, consultar el depósito, los avisos, el mapa, el sensor, la Liga, los recibos, los avisos EPS, el Guardián, las represas y crear o unirse a una familia |
| Integrante de la familia | Otra persona del hogar que se une con un código o QR | Las mismas funciones en su teléfono; comparte con el jefe de hogar el tanque, los llenados y las misiones compartidas |

La aplicación no tiene cuentas ni roles: cada teléfono guarda los datos de un hogar y los integrantes de la familia se vinculan con un código anónimo. La consulta de recibos requiere, de forma opcional, la cuenta del usuario en la oficina virtual de EPS Tacna.

### 5.2. Modelo Conceptual

#### a) Diagrama de Paquetes

**Figura 4.** Diagrama de paquetes de AguardApp

```mermaid
flowchart LR
    subgraph CORE["📦 core"]
        direction TB
        C1["data · db · di"]
        C2["navigation · ui"]
        C3["util"]
    end
    subgraph BASE["Gestión del depósito"]
        direction TB
        BIEN["📦 bienvenida"]
        DEP["📦 deposito"]
    end
    subgraph AGUA["Información del agua"]
        direction TB
        MAPA["📦 mapa"]
        SEN["📦 sensor"]
        CORT["📦 cortes"]
        REP["📦 represas"]
    end
    subgraph AHO["Ahorro y comunidad"]
        direction TB
        LIGA["📦 liga"]
        AHORRO["📦 ahorro"]
        FAM["📦 familia"]
        EPS["📦 eps"]
    end
    subgraph AVI["Avisos al usuario"]
        direction TB
        NOT["📦 notificaciones"]
        WID["📦 widget"]
    end
    CORE -- navega e inyecta --> BASE & AGUA & AHO & AVI
    SEN -- registra el nivel en --> DEP
    MAPA -- usa el agotamiento de --> DEP
    LIGA -- usa llenados y recibo de --> DEP & EPS
    AHORRO -- usa contexto de --> DEP & SEN & EPS
    FAM -- sincroniza --> DEP & AHORRO
    NOT -- revisa --> DEP & SEN & CORT & AHORRO
    WID -- lee --> SEN
```

Cada paquete `feature/…` se divide internamente en `presentation`, `domain` y `data`; el dominio no depende de Android.

#### b) Diagrama de Casos de Uso

**Figura 5.** Casos de uso del sistema AguardApp

```mermaid
flowchart LR
    JH(["🧍 Jefe de hogar"])
    FAMI(["🧍 Integrante<br/>de la familia"])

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

    SEN(["📡 Sensor del tanque"])
    NUBE(["☁️ Supabase"])
    EPSP(["🏢 Oficina virtual EPS"])
    API(["📰 API de avisos"])
    ANA(["🗺️ API de la ANA"])

    JH --> CU01 & CU02 & CU03 & CU04 & CU05 & CU06 & CU07 & CU08 & CU09
    JH --> CU10 & CU11 & CU12 & CU13 & CU14 & CU15 & CU16 & CU17 & CU18
    FAMI --> CU16
    CU05 -. "«extend»" .-> CU04
    CU09 -. "«extend»" .-> CU04
    CU12 -. "«extend»" .-> CU08
    CU09 --- SEN
    CU08 & CU11 & CU12 & CU16 --- NUBE
    CU13 --- EPSP
    CU15 & CU18 --- API
    CU17 --- ANA
```

#### c) Escenarios de Caso de Uso (narrativa)

**Tabla 6.** Escenario del caso de uso CU-01

| CU-01 | Ver bienvenida y aceptar |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | Es la primera vez que se abre la aplicación. |
| **Flujo principal** | 1) La aplicación muestra qué hace y la casilla de consentimiento, sin marcar. 2) El usuario marca la casilla (recién entonces se habilita "Empezar") y toca "Empezar". 3) El sistema guarda que la bienvenida fue completada. 4) Navega a Configurar hogar (o a Inicio si el hogar ya estaba configurado). |
| **Postcondición** | La bienvenida no vuelve a mostrarse. |

**Tabla 7.** Escenario del caso de uso CU-02

| CU-02 | Configurar el hogar |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El usuario pasó la bienvenida. |
| **Flujo principal** | 1) El usuario elige el tipo de depósito (tanque elevado, cisterna o bidones). 2) Ajusta la capacidad, los habitantes y los hábitos. 3) Escribe la hora a la que suele llegar el agua (4 números, formato 24 h). 4) El sistema muestra en vivo el consumo estimado. 5) El usuario toca "Guardar". 6) El sistema valida la hora, guarda el perfil y calcula el consumo por hábitos. |
| **Flujo alternativo** | Si al tocar "Guardar" falta la hora o no es válida, no se guarda y se muestra el error debajo del campo. |
| **Postcondición** | El perfil del hogar queda guardado y la aplicación abre Inicio; al editar, se descarta el consumo aprendido. |

**Tabla 8.** Escenario del caso de uso CU-03

| CU-03 | Registrar llenado |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) Desde Inicio o Mi depósito, el usuario elige "llenado completo" o "llenado parcial". 2) Si es completo, confirma. 3) Si es parcial, escribe los litros. 4) El sistema valida y guarda el llenado con la fecha y hora actuales. 5) Vuelve a la pantalla anterior, que se actualiza sola, y revisa al instante si corresponde notificar. |
| **Flujo alternativo** | Si los litros son 0 o superan la capacidad, se muestra el error y no se guarda. |
| **Postcondición** | El depósito parte del nuevo llenado; si hay familia, el llenado se comparte en la siguiente sincronización. |

**Tabla 9.** Escenario del caso de uso CU-04

| CU-04 | Consultar mi depósito |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) El sistema obtiene el perfil y el último llenado. 2) Estima el consumo (RN-03). 3) Calcula el nivel actual, la hora de agotamiento, el próximo llenado y el déficit. 4) Muestra la información, la tarjeta del sensor y la de fugas, y la actualiza cada minuto. |
| **Flujo alternativo** | Si no hay llenados, se invita a registrar el primero. |
| **Postcondición** | El usuario sabe cuánta agua le queda y hasta cuándo. |

**Tabla 10.** Escenario del caso de uso CU-05

| CU-05 | Consultar qué recortar |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El depósito tiene déficit. |
| **Flujo principal** | 1) El usuario toca "¿Qué puedo recortar?". 2) El sistema muestra las recomendaciones que corresponden a sus hábitos. 3) El usuario marca acciones. 4) El sistema recalcula en vivo los litros ahorrados y los que faltan, y guarda el plan hasta el próximo llenado. 5) Mi depósito y Avisos muestran el déficit que queda con los recortes. |
| **Postcondición** | El usuario conoce un plan para que el agua alcance. |

**Tabla 11.** Escenario del caso de uso CU-06

| CU-06 | Declarar que se quedó sin agua |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | Existe al menos un llenado. |
| **Flujo principal** | 1) El sistema muestra lo proyectado frente a lo ocurrido. 2) El usuario elige "Se acabó ahora" o escribe la hora (HH:mm). 3) El sistema valida la hora (si es posterior a la actual, se toma como de ayer). 4) Registra el agotamiento y ajusta el consumo (RN-07). 5) Vuelve a Mi depósito. |
| **Flujo alternativo** | Si la hora está incompleta, no existe o no queda después del último llenado, se muestra el error debajo del campo y no se registra. |
| **Postcondición** | El depósito queda en cero desde ese momento y el consumo aprendido se usa en las siguientes proyecciones. |

**Tabla 12.** Escenario del caso de uso CU-07

| CU-07 | Consultar avisos |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) Desde Mi depósito, el usuario toca "Ver avisos". 2) El sistema calcula el próximo llenado, el déficit con los recortes y el nivel actual. 3) Muestra los avisos que correspondan (RN-11). 4) El usuario toca un aviso. 5) El sistema navega a Qué recortar (déficit), Registrar llenado completo (sin llenado) o Mi depósito (nivel bajo). |
| **Flujo alternativo** | Si no hay avisos, se muestra que el depósito alcanza hasta el próximo llenado. |
| **Postcondición** | El usuario conoce las alertas de su depósito y la acción para atenderlas. |

**Tabla 13.** Escenario del caso de uso CU-08

| CU-08 | Consultar el mapa de cisternas |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: Supabase) |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) El usuario toca la tarjeta "Mapa" de Inicio. 2) El sistema pide el permiso de ubicación si aún no lo tiene. 3) Descarga los puntos de cisterna y guarda una copia. 4) Muestra un marcador por punto, la lista de las más cercanas y el aviso "Antes de que se acabe" (RN-21). 5) El usuario toca una cisterna y el mapa se centra en ella. 6) En pantalla completa, toca un distrito y ve su tarjeta con los reportes de los vecinos. |
| **Flujo alternativo** | Sin permiso de ubicación, se listan todos los puntos sin distancia. Sin internet, se usa la última copia o se indica "Sin conexión". |
| **Postcondición** | El usuario sabe dónde y en qué horario reparten agua las cisternas y cuál le conviene. |

**Tabla 14.** Escenario del caso de uso CU-09

| CU-09 | Consultar el nivel del sensor |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: sensor del tanque) |
| **Precondición** | El ESP32 "Aguarda-Tanque" está encendido y vinculado en los ajustes Bluetooth del teléfono. |
| **Flujo principal** | 1) El usuario abre Mi depósito. 2) En "Sensor del tanque" toca "2. Conectar sensor" y concede el permiso de dispositivos cercanos. 3) El sistema se conecta por Bluetooth clásico y muestra cada segundo los litros y la distancia medidos. 4) Si el sensor no está calibrado, el usuario toca "Calibrar sensor" y registra el recipiente vacío, 1 L y 2 L. |
| **Flujo alternativo** | Si el ESP32 no está vinculado, Bluetooth está apagado o se niega el permiso, la tarjeta muestra el motivo y "1. Vincular Bluetooth" abre los ajustes. Si se pierde la conexión, se pide volver a conectar. |
| **Postcondición** | El usuario ve los litros que hay en el recipiente medido por el sensor. |

**Tabla 15.** Escenario del caso de uso CU-10

| CU-10 | Medir el consumo en la Liga |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) El usuario abre Liga del Agua y elige "Mi tanque". 2) Marca cuánta agua hay en su tanque. 3) El sistema guarda la marca y mide el consumo entre marcas (RN-13). 4) En "Mi consumo" muestra el gráfico de las últimas 6 semanas con la tendencia y la proyección. 5) En "Mi puntaje" muestra el puntaje de la semana y su detalle. |
| **Flujo alternativo** | Si aún no hay 24 horas medidas, se indica que falta otra marca. |
| **Postcondición** | El hogar conoce su consumo por persona y su puntaje semanal. |

**Tabla 16.** Escenario del caso de uso CU-11

| CU-11 | Competir en el ranking |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: Supabase) |
| **Precondición** | El hogar tiene un puntaje semanal y hay conexión a internet. |
| **Flujo principal** | 1) El usuario abre "Ranking" y acepta el consentimiento. 2) Elige su distrito. 3) El sistema envía el resumen semanal anónimo. 4) Descarga el ranking del mes y lo muestra con medallas y la tarjeta "Tu distrito" (RN-14). 5) En "Duelos" ve los enfrentamientos del mes. |
| **Flujo alternativo** | Si el distrito no tiene 5 hogares, se indica cuántos le faltan. Con "Salir y borrar mis datos", el sistema elimina lo enviado. |
| **Postcondición** | El hogar participa en el ranking de su distrito. |

**Tabla 17.** Escenario del caso de uso CU-12

| CU-12 | Reportar el estado del agua |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: Supabase) |
| **Precondición** | El mapa está abierto y hay conexión a internet. |
| **Flujo principal** | 1) El usuario toca "Reportar". 2) Elige el tipo de reporte y, si es de cisterna, la cisterna. 3) El sistema envía el tipo, el distrito y el código anónimo. 4) Al coincidir 2 hogares, el reporte aparece para los vecinos (RN-15). |
| **Flujo alternativo** | Si el reporte se repite o supera el límite por hora, el servidor lo rechaza y se muestra el motivo. |
| **Postcondición** | Los vecinos del distrito ven el estado del agua sin conocer quién lo reportó. |

**Tabla 18.** Escenario del caso de uso CU-13

| CU-13 | Consultar los recibos EPS |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: oficina virtual de EPS Tacna) |
| **Precondición** | El usuario tiene cuenta en la oficina virtual y hay conexión a internet. |
| **Flujo principal** | 1) En Recibos EPS, el usuario lee la advertencia de conexión sin cifrar y vincula su cuenta. 2) El sistema confirma el acceso y guarda la sesión cifrada, sin la contraseña. 3) El usuario toca "Actualizar último recibo" o "Importar historial completo". 4) El sistema descarga el PDF o el historial, extrae los campos en el teléfono y los guarda (RN-16). 5) Muestra el último recibo, la meta, la evolución del consumo y el historial. |
| **Flujo alternativo** | Si la sesión venció, se pide vincular de nuevo y la acción se reanuda. El usuario también puede leer un recibo desde una foto de la galería o de la cámara. |
| **Postcondición** | El historial de recibos queda guardado en el teléfono y sirve de referencia a la Liga. |

**Tabla 19.** Escenario del caso de uso CU-14

| CU-14 | Completar misiones del Guardián |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | El hogar está configurado. |
| **Flujo principal** | 1) El usuario abre Ahorro. 2) El sistema propone las misiones del día según el contexto del hogar (déficit, sensor, recibo, familia). 3) El usuario marca una misión cumplida. 4) El sistema suma el XP (RN-18), actualiza la racha, el nivel y el calendario y, si hay familia, comparte el aporte. |
| **Flujo alternativo** | El usuario puede corregir su propio registro dentro del mismo periodo. |
| **Postcondición** | El progreso del Guardián queda guardado en el teléfono. |

**Tabla 20.** Escenario del caso de uso CU-15

| CU-15 | Consultar avisos EPS |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: API de avisos) |
| **Precondición** | Hay conexión a internet. |
| **Flujo principal** | 1) El usuario abre Avisos EPS. 2) Elige su sector EPS, el tipo de aviso y el periodo. 3) El sistema consulta la API y muestra los comunicados con su horario de inicio y de reposición. 4) El usuario amplía un aviso o abre la publicación original. |
| **Flujo alternativo** | Si no hay conexión o avisos, se muestra el motivo; el sector elegido se recuerda para la próxima vez. |
| **Postcondición** | El usuario conoce los cortes y trabajos que afectan a su sector. |

**Tabla 21.** Escenario del caso de uso CU-16

| CU-16 | Compartir el tanque con la familia |
|---|---|
| **Actor** | Jefe de hogar e integrante de la familia (actor secundario: Supabase) |
| **Precondición** | Ambos teléfonos tienen la aplicación y conexión a internet. |
| **Flujo principal** | 1) El jefe de hogar crea la familia con su apodo. 2) Genera un código o QR. 3) El integrante lo escribe o lo escanea y se une con su apodo. 4) El sistema sincroniza el perfil, los llenados, los "me quedé sin agua" y las misiones compartidas (RN-20). 5) Ambos ven el mismo depósito. |
| **Flujo alternativo** | Si el código venció o es incorrecto, se pide uno nuevo. Un integrante puede salir, o el creador puede sacar a todos y generar un código nuevo. |
| **Postcondición** | Los teléfonos del hogar comparten el tanque. |

**Tabla 22.** Escenario del caso de uso CU-17

| CU-17 | Consultar las represas |
|---|---|
| **Actor** | Jefe de hogar (actor secundario: API de la ANA) |
| **Precondición** | Hay conexión a internet la primera vez. |
| **Flujo principal** | 1) El usuario abre Represas. 2) El sistema consulta el inventario de presas de Tacna y lo guarda. 3) Muestra las presas en el mapa y en la lista con su distrito, uso y volumen útil. |
| **Flujo alternativo** | Sin conexión, muestra los datos guardados e indica que no están actualizados. |
| **Postcondición** | El usuario conoce las presas que abastecen a la región. |

**Tabla 23.** Escenario del caso de uso CU-18

| CU-18 | Revisar notificaciones |
|---|---|
| **Actor** | Jefe de hogar |
| **Precondición** | La aplicación envió al menos una notificación. |
| **Flujo principal** | 1) El usuario toca la campana de Inicio, que muestra cuántas notificaciones no ha leído. 2) El sistema lista las notificaciones agrupadas por día. 3) El usuario toca una y queda marcada como leída, o toca "Marcar todas como leídas". |
| **Flujo alternativo** | Si no hay notificaciones, se indica que la bandeja está vacía. Desde la tarjeta de permisos se puede activar el permiso o probar una notificación. |
| **Postcondición** | El usuario revisó los avisos recibidos aunque haya tenido la aplicación cerrada. |

### 5.3. Modelo Lógico

#### a) Análisis de Objetos

Diagrama de robustez: frontera (*boundary*), controladores (*control*) y entidades (*entity*).

**Figura 6.** Análisis de objetos de AguardApp

```mermaid
flowchart LR
    U(["🧍 Jefe de hogar"])
    PANT[/"⊢○ Pantallas (Compose)"/]
    WID[/"⊢○ Widget y notificaciones"/]
    VM(("⟳ ViewModels"))
    REP(("⟳ Repositorio del depósito"))
    EST(("⟳ Casos de uso del depósito"))
    RMA(("⟳ Repositorios del mapa"))
    RSE(("⟳ Repositorio del sensor"))
    RLI(("⟳ Repositorios de la Liga"))
    REPS(("⟳ Consulta EPS"))
    RGU(("⟳ Guardián y familia"))
    PH[("Perfil del hogar")]
    LL[("Evento de llenado")]
    NV[("Novedad: sin agua")]
    PR[("Plan de recortes")]
    PC[("Punto de cisterna")]
    LS[("Lectura del sensor")]
    MN[("Marca de nivel")]
    RC[("Recibo")]
    AP[("Aporte del Guardián")]
    NOT[("Notificación recibida")]
    NUBE[/"⊢○ Servicios externos"/]

    U --> PANT
    U --> WID
    PANT --> VM
    WID --> RSE
    VM --> REP & EST & RMA & RSE & RLI & REPS & RGU
    REP --> EST
    REP --> PH & LL & NV & PR
    RMA --> PC
    RSE --> LS
    RLI --> MN
    REPS --> RC
    RGU --> AP
    WID --> NOT
    RMA & RSE & RLI & REPS & RGU --> NUBE
```

#### b) Diagrama de Actividades con objetos

**Figura 7.** Gestión del depósito domiciliario

```mermaid
flowchart TD
    S((●)) --> A1["Abrir AguardApp"]
    A1 --> A2["Consultar perfil del hogar"]
    A2 --> D1{"¿Existe perfil?"}
    D1 -- No --> A3["Configurar el hogar"]
    A3 --> A4["Guardar Perfil del hogar"]
    A4 --> M1(( ))
    D1 -- Sí --> M1
    M1 --> A5["Registrar llenado<br/>(manual o sensor)"]
    A5 --> A6["Guardar Evento de llenado"]
    A6 --> A7["Estimar consumo y calcular nivel"]
    A7 --> A8["Calcular déficit hasta el próximo llenado"]
    A8 --> D2{"¿Hay déficit?"}
    D2 -- Sí --> A9["Mostrar qué recortar<br/>y la cisterna conveniente"]
    D2 -- No --> A10["Mostrar que el agua alcanza"]
    A9 --> M2(( ))
    A10 --> M2
    M2 --> E((◉))

    OPH[["📄 Perfil del hogar"]]
    OLL[["📄 Evento de llenado"]]
    A4 -.-> OPH
    A6 -.-> OLL
    OPH -.-> A7
    OLL -.-> A7
```

#### c) Diagrama de Secuencia

**Figura 8.** Consulta del depósito y registro de un llenado

```mermaid
sequenceDiagram
    autonumber
    actor U as Jefe de hogar
    participant S as DepositoScreen
    participant VM as DepositoViewModel
    participant SL as RegistrarLlenadoScreen
    participant RL as RegistrarLlenadoViewModel
    participant R as DepositoRepository
    participant DB as Room (SQLite)
    participant D as CalcularDeficit
    participant CR as CalcularRecortes

    U->>S: Abre Mi depósito
    S->>VM: Observa uiState
    VM->>R: observarPerfil() + observarDeposito() + observarPlanRecortes()
    R->>DB: Perfil, llenados, novedades y plan
    DB-->>R: Datos locales
    R-->>VM: Perfil, Deposito (con consumo estimado) y plan
    VM->>D: proximoLlenado()
    VM->>CR: evaluar(perfil, deposito, plan, ahora)
    CR->>D: litrosQueFaltan()
    CR-->>VM: Déficit y lo que falta con los recortes
    VM-->>S: DepositoVista
    S-->>U: Nivel, "Te alcanza hasta" y déficit
    opt Registra un llenado
        U->>S: Toca "Registrar llenado parcial"
        S->>SL: Navega a registrar_llenado/parcial
        U->>SL: Escribe los litros y toca "Guardar llenado"
        SL->>RL: onGuardar()
        RL->>R: registrarLlenado(ahora, litros)
        R->>DB: INSERT evento_llenado
        R->>DB: UPSERT perfil_hogar (borra el consumo aprendido)
        DB-->>R: OK
        R-->>RL: Resultado exitoso
        DB-->>R: Flow con el nuevo llenado
        R-->>VM: Deposito actualizado
        VM-->>S: Nuevo nivel
    end
```

**Figura 9.** Envío del resumen semanal y consulta del ranking de la Liga

```mermaid
sequenceDiagram
    autonumber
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

#### d) Diagrama de Clases

**Figura 10.** Diagrama de clases del dominio del depósito

```mermaid
classDiagram
    class ConfiguracionHogar {
        tipoReservorio
        capacidad
        habitantes
        habitos
        horaProximoLlenado
    }
    class PerfilHogar {
        usuarioId
        consumoPorHabitos
        consumoVigente
    }
    class HabitosDelHogar {
        duchasPorDia
        usaLavadora
        riegaJardin
    }
    class Deposito {
        capacidad
        consumo
        llenado
        agotadoEn
        nivelTrasLlenado
        nivelEn(momento)
        agotamientoProyectado()
    }
    class EventoLlenado {
        momento
        litros
    }
    class NivelDeposito {
        litros
        capacidad
        porcentaje
    }
    class IntervaloConsumo {
        inicio
        fin
        litrosConsumidos
        clase
    }
    class Recomendacion {
        <<enumeration>>
        descripcion
    }
    class RecorteSugerido {
        recomendacion
        litros
    }
    class PlanRecortes {
        llenado
        hasta
        elegidas
        vigentePara(deposito, ahora)
    }
    class LecturaSensor {
        porcentaje
        distanciaCm
        medidaEn
    }
    class AnalisisFuga {
        estado
        litrosPorHora
        litrosAlMes
    }

    PerfilHogar "1" *-- "1" ConfiguracionHogar
    ConfiguracionHogar "1" *-- "1" HabitosDelHogar
    PerfilHogar "1" -- "0..1" Deposito : se calcula con
    Deposito "1" --> "1" EventoLlenado : último llenado
    Deposito ..> NivelDeposito : calcula
    EventoLlenado ..> IntervaloConsumo : dos llenados seguidos forman
    RecorteSugerido --> Recomendacion
    PlanRecortes --> "0..*" Recomendacion : elegidas
    PlanRecortes ..> Deposito : vale para su llenado
    LecturaSensor ..> EventoLlenado : se registra como
    LecturaSensor ..> AnalisisFuga : la madrugada produce
```

**Figura 11.** Diagrama de clases de los módulos complementarios

```mermaid
classDiagram
    class PuntoCisterna {
        id
        nombre
        coordenada
        horarioInicio
        horarioFin
        estado
    }
    class Distrito {
        ubigeo
        nombre
        poligonos
    }
    class ReporteVecinos {
        tipo
        ubigeo
        puntoId
        hogares
        haceMinutos
    }
    class MarcaNivel {
        momento
        litros
    }
    class ResumenSemanal {
        lunes
        litrosPorPersonaDia
        lineaBase
        puntaje
    }
    class PuntajeHogar {
        total
        puntosMejora
        puntosRetos
        puntosConstancia
    }
    class FilaRanking {
        puesto
        ubigeo
        hogares
        verificados
        puntaje
    }
    class ReciboGuardado {
        mes
        metrosCubicos
        totalMes
        deuda
        totalPagar
        leidoDeEps
    }
    class Mision {
        <<enumeration>>
        titulo
        xp
        ruta
        frecuencia
        compartida
    }
    class EventoCompartido {
        id
        tipo
        momento
        litros
        autor
    }
    class Notificacion {
        tipo
        titulo
        mensaje
    }
    class CorteAgua {
        titulo
        fuente
        tipo
        sectores
        inicio
        reposicionEstimada
    }
    class Presa {
        nombre
        distrito
        uso
        volumenHm3
    }

    ReporteVecinos ..> Distrito : se agrupa por
    ReporteVecinos ..> PuntoCisterna : puede referir a
    PuntoCisterna ..> Distrito : está en
    MarcaNivel ..> ResumenSemanal : se mide en
    ResumenSemanal *-- PuntajeHogar
    FilaRanking ..> Distrito : ordena
    ReciboGuardado ..> ResumenSemanal : línea base
    Mision ..> EventoCompartido : se comparte en familia
```

En el depósito, los litros de cada `RecorteSugerido` los calcula el caso de uso `CalcularRecortes` (RN-09); `PlanRecortes` se guarda en la tabla `plan_recortes` y solo vale hasta el próximo llenado. `LecturaSensor` se guarda como un `EventoLlenado` cuando es nueva (RN-12). En los módulos complementarios, `PuntoCisterna` y `ReporteVecinos` vienen de Supabase, `Distrito` de un archivo GeoJSON incluido en la aplicación, `MarcaNivel` se guarda en `liga.db`, `ReciboGuardado` en las preferencias del teléfono y `Notificacion`, `Mision` (como aportes) y `Presa` en `aguardapp.db`.

## 6. Conclusiones

- La especificación definió las funcionalidades de AguardApp mediante 22 requerimientos funcionales, 8 no funcionales, 21 reglas de negocio y 18 casos de uso, con el depósito domiciliario como núcleo.
- El módulo Depósito ofrece una solución completa y simple que funciona sin conexión ni cuentas de usuario; los demás módulos la amplían con información (mapa, avisos, represas, recibos), medición (sensor y fugas), motivación (Liga y Guardián) y comunidad (reportes y familia).
- El sensor IoT reemplaza la estimación por una medición real del tanque cuando está disponible, sin cambiar el modelo de datos del depósito: la tarjeta del sensor muestra los litros medidos por Bluetooth.
- Las reglas de privacidad (código anónimo, consentimiento, reportes sin ubicación y sesión EPS cifrada) permiten usar servicios en la nube sin exponer datos personales.
- Los diagramas de paquetes, casos de uso, robustez, actividades, secuencia y clases reflejan la arquitectura MVVM + DDD implementada en el código.

## 7. Recomendaciones

- Validar las reglas de estimación del consumo (RN-03 a RN-07), del puntaje de la Liga (RN-13) y de detección de fugas (RN-19) con hogares piloto y ajustar sus parámetros.
- Mantener la trazabilidad entre requerimientos, casos de uso y pruebas unitarias en las próximas versiones.
- Reemplazar los puntos de cisterna de prueba por los oficiales de EPS Tacna cuando estén disponibles.
- Gestionar con EPS Tacna un acceso por HTTPS a su oficina virtual para retirar la excepción de tráfico sin cifrar.
- Validar el sensor del tanque con un ESP32 y un sensor ultrasónico instalados en un tanque real.

## 8. Bibliografía

- Congreso de la República del Perú. (2011). *Ley N.° 29733 – Ley de Protección de Datos Personales*. Lima, Perú.
- Sommerville, I. (2016). *Ingeniería de Software* (10.ª ed.). Pearson Educación.
- Pressman, R. S. (2014). *Ingeniería del Software: Un Enfoque Práctico* (8.ª ed.). McGraw-Hill.
- IEEE. (1998). *IEEE Std 830-1998 – Recommended Practice for Software Requirements Specifications*.
- Evans, E. (2003). *Domain-Driven Design: Tackling Complexity in the Heart of Software*. Addison-Wesley.

## 9. Webgrafía

- Documentación de Jetpack Compose: <https://developer.android.com/compose>
- Documentación de Room: <https://developer.android.com/training/data-storage/room>
- Guía de arquitectura de apps Android: <https://developer.android.com/topic/architecture>
- Documentación de WorkManager: <https://developer.android.com/topic/libraries/architecture/workmanager>
- Documentación de Jetpack Glance: <https://developer.android.com/develop/ui/compose/glance>
- Documentación de Koin: <https://insert-koin.io/docs>
- Documentación de Maps Compose: <https://developers.google.com/maps/documentation/android-sdk/maps-compose>
- Documentación de Retrofit: <https://square.github.io/retrofit/>
- Documentación de Supabase: <https://supabase.com/docs>
- Documentación de Bluetooth en Android: <https://developer.android.com/develop/connectivity/bluetooth>
- Documentación de ML Kit (reconocimiento de texto): <https://developers.google.com/ml-kit/vision/text-recognition/v2/android>
- Documentación de Mermaid: <https://mermaid.js.org/>
