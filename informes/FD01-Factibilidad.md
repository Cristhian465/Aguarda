# AguardApp — Informe de Factibilidad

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

1. [Descripción del Proyecto](#1-descripción-del-proyecto)
2. [Riesgos](#2-riesgos)
3. [Análisis de la Situación actual](#3-análisis-de-la-situación-actual)
4. [Estudio de Factibilidad](#4-estudio-de-factibilidad)
5. [Análisis Financiero](#5-análisis-financiero)
6. [Conclusiones](#6-conclusiones)

---

## 1. Descripción del Proyecto

### 1.1. Nombre del proyecto

AguardApp: sistema móvil para la gestión de la reserva domiciliaria de agua y la anticipación de cortes durante el racionamiento hídrico en Tacna.

### 1.2. Duración del proyecto

4 meses (agosto a diciembre de 2026).

### 1.3. Descripción

AguardApp es una aplicación Android nativa, desarrollada con Kotlin y Jetpack Compose, cuyo propósito es ayudar a los hogares de Tacna a administrar el agua de su depósito durante el racionamiento del servicio. La aplicación calcula cuánta agua le queda al hogar y hasta qué hora le alcanza, avisa antes de que se acabe y recomienda recortes de consumo. Además, reúne en un solo lugar los puntos de reparto de agua en cisterna, los avisos de cortes de EPS Tacna, los reportes de los vecinos y los recibos del hogar.

El sistema funciona sin conexión: el depósito del hogar se guarda en una base de datos local (Room) y no necesita cuenta de usuario. Los módulos que usan internet son opcionales y envían a la nube (Supabase) solo datos anónimos y con consentimiento: la Liga del Agua (una competencia de ahorro entre distritos), los reportes de vecinos y el modo Mi familia, que comparte el tanque entre los teléfonos del hogar. El nivel del tanque también puede leerse desde un sensor IoT (ESP32 con sensor ultrasónico) por internet o directamente por Bluetooth.

La importancia del proyecto radica en que Tacna, ubicada en una de las regiones más áridas del país, enfrenta un racionamiento crónico del agua potable; contar con información confiable y anticipada sobre la reserva del hogar reduce el riesgo de quedarse sin agua y fomenta un uso más responsable del recurso.

### 1.4. Objetivos

#### 1.4.1. Objetivo general

Desarrollar una aplicación móvil que permita a los hogares de Tacna conocer y planificar el uso del agua de su depósito durante el racionamiento, anticipando cuándo se quedarán sin agua y reuniendo la información que necesitan para actuar a tiempo.

#### 1.4.2. Objetivos Específicos

- **Gestionar el depósito del hogar:** calcular el nivel actual y proyectar hasta cuándo alcanza el agua.
- **Anticipar la falta de agua:** calcular el déficit de litros hasta el próximo llenado, avisar al usuario dentro y fuera de la aplicación y recomendar recortes de consumo.
- **Aprender el consumo real:** ajustar la estimación con el historial de llenados, las declaraciones de "me quedé sin agua" y el nivel medido por el sensor IoT.
- **Orientar al hogar cuando falta agua:** mostrar en un mapa dónde y en qué horario reparten agua las cisternas, los avisos de cortes de EPS Tacna y lo que reportan los vecinos.
- **Promover el ahorro:** motivar al hogar con la Liga del Agua, el Guardián del Agua y una meta de consumo basada en sus recibos.
- **Operar sin conexión y con privacidad:** gestionar el depósito sin internet y enviar a la nube solo datos anónimos y con consentimiento.

## 2. Riesgos

**Tabla 1.** Riesgos del proyecto y su mitigación

| Riesgo | Descripción | Mitigación |
|---|---|---|
| Disponibilidad de datos oficiales | EPS Tacna no publica cronogramas por sector en un formato que se pueda consultar. | El próximo llenado se calcula con la hora habitual que declara el hogar, y los avisos de cortes se reúnen con una API propia que lee los comunicados de EPS Tacna, SUNASS y Facebook. |
| Dependencia de servicios gratuitos | El plan gratuito de Supabase pausa el proyecto tras varios días de inactividad, y Firebase y Google Maps tienen cuotas de uso. | El depósito funciona sin conexión; los módulos en la nube son opcionales y la app guarda una copia local de los puntos de cisterna y de la última lectura del sensor. |
| Adopción de usuarios | El ranking de la Liga del Agua y los reportes de vecinos necesitan varios hogares por distrito. | Un distrito compite desde 5 hogares y un reporte se muestra desde 2; la app indica cuántos hogares le faltan a cada distrito. |
| Conexión con el sensor | El ESP32 puede quedarse sin Wi-Fi o el hogar puede no tener sensor. | El sensor es opcional: la lectura llega por internet (Firebase o ThingSpeak) o por Bluetooth, y sin sensor el nivel se estima con los llenados registrados. |
| Restricción de tiempo | El tiempo limitado del semestre puede afectar el alcance. | Se priorizó el módulo Depósito y los demás módulos se agregaron después de estabilizarlo. |

## 3. Análisis de la Situación actual

### 3.1. Planteamiento del problema

La ciudad de Tacna se abastece de agua potable bajo un esquema de racionamiento por sectores, en el que el servicio se brinda solo durante algunas horas al día y en horarios que varían según la zona. En la actualidad, los hogares guardan agua en tanques, cisternas o bidones, pero no saben cuánta les queda ni hasta qué hora les alcanzará.

Esta incertidumbre lleva a que las familias se queden sin agua de forma imprevista y tengan que recurrir a la compra de agua de emergencia mediante camiones cisterna o bidones, a un costo considerablemente mayor. La información sobre cortes, cisternas y consumo se difunde de manera dispersa (comunicados, redes sociales y el recibo mensual) y no siempre coincide con la realidad de cada zona, lo que agrava la desconfianza y la mala planificación del consumo.

La ausencia de una herramienta que muestre el estado de la reserva del hogar y reúna los avisos de cortes, los puntos de cisterna y el consumo facturado deriva en desperdicio del recurso, gastos innecesarios y estrés en las familias. AguardApp surge para resolver esta necesidad, poniendo en manos del ciudadano información confiable y disponible sin conexión.

### 3.2. Consideraciones de hardware y software

#### 3.2.1. Hardware

El proyecto no requiere infraestructura de hardware especializada. Del lado del usuario final basta con un teléfono inteligente con Android 7.0 o superior. De forma opcional, el hogar puede instalar en su tanque un sensor formado por un ESP32 y un sensor ultrasónico HC-SR04, que mide el nivel del agua y lo envía por Wi-Fi o por Bluetooth. Para el desarrollo, el equipo utiliza sus propias computadoras portátiles y un dispositivo Android adicional destinado a las pruebas en equipo físico. Los servicios en la nube (Supabase y Firebase) son administrados, y la API de avisos de cortes se ejecuta en un servidor virtual pequeño.

#### 3.2.2. Software

La solución se construye con tecnologías gratuitas y de código abierto, o con servicios en su plan gratuito, lo que hace innecesaria la compra de licencias. La siguiente tabla resume el stack tecnológico y su justificación:

**Tabla 2.** Tecnologías del proyecto

| Capa | Tecnología | Justificación |
|---|---|---|
| Lenguaje y plataforma | Kotlin · Android (API 24 a 36) | Lenguaje oficial de Android; compatible con teléfonos de gama básica. |
| Interfaz | Jetpack Compose + Material 3 | Interfaz declarativa con un tema propio. |
| Arquitectura | MVVM + DDD | Separa la interfaz, el dominio y los datos; el dominio se prueba sin Android. |
| Base de datos local | Room (SQLite) | El depósito funciona sin conexión. |
| Inyección de dependencias | Koin | Configuración simple de las dependencias por módulo. |
| Nube | Supabase (PostgreSQL) con Retrofit | Liga del Agua, reportes de vecinos, puntos de cisterna y Mi familia, con datos anónimos. |
| Mapas | Google Maps Compose | Puntos de cisterna, distritos, represas y ubicación del usuario. |
| IoT | ESP32 + HC-SR04, Firebase Realtime Database y Bluetooth Low Energy | Lectura del nivel real del tanque. |
| Segundo plano y widget | WorkManager y Jetpack Glance | Notificaciones con la app cerrada y widget del tanque. |
| Avisos de cortes | API propia en Python (FastAPI + SQLite) | Reúne los comunicados de EPS Tacna, SUNASS y Facebook. |
| Control de versiones e integración continua | Git, GitHub y GitHub Actions | Trabajo colaborativo, pruebas automáticas y publicación del APK. |

## 4. Estudio de Factibilidad

El estudio de factibilidad determina la viabilidad del proyecto desde las perspectivas técnica, económica, operativa, legal, social y ambiental, con el fin de sustentar la decisión de continuar con su desarrollo e implantación.

### 4.1. Factibilidad Técnica

El proyecto es técnicamente factible. El equipo de desarrollo posee las competencias necesarias en Kotlin, Jetpack Compose, Room, Koin, Retrofit y en el consumo de servicios en la nube. Las tecnologías seleccionadas son maduras, gratuitas y de amplia comunidad, y están disponibles sin necesidad de adquisiciones especiales.

La viabilidad técnica está respaldada por la aplicación terminada: el módulo Depósito calcula el nivel, el agotamiento y el déficit sin conexión, y sobre él funcionan el mapa de cisternas, el sensor del tanque, la Liga del Agua, los recibos y avisos de EPS, las notificaciones, el widget, Mi familia, el Guardián del Agua y las represas. El proyecto cuenta con 212 pruebas automáticas en 35 archivos, que GitHub Actions ejecuta en cada cambio antes de publicar el APK.

Respecto al hardware y software, el sistema corre sobre teléfonos Android de gama de entrada y utiliza servicios administrados en la nube, por lo que no exige equipos servidores costosos ni redes especializadas. El acceso a internet solo es necesario para los módulos opcionales, ya que la gestión del depósito funciona sin conexión.

### 4.2. Factibilidad Económica

El estudio de factibilidad económica determina los costos de desarrollo del sistema y los contrasta con los beneficios esperados. Dado que se emplean herramientas gratuitas y de código abierto, el costo principal corresponde al recurso humano (el equipo de desarrollo). A continuación se detallan los costos por categoría.

#### 4.2.1. Costos Generales

Comprenden los materiales de oficina y de uso diario, así como el dispositivo de pruebas necesario para el desarrollo.

**Tabla 3.** Costos generales

| Concepto | Total (S/) |
|---|---:|
| Útiles de oficina | 150.00 |
| Impresiones y anillados | 100.00 |
| Smartphone Android de pruebas | 600.00 |
| **Total** | **850.00** |

#### 4.2.2. Costos operativos durante el desarrollo

Corresponden a los servicios necesarios para la operatividad del equipo durante los cuatro meses de desarrollo.

**Tabla 4.** Costos operativos durante el desarrollo

| Concepto | Mensual (S/) | Meses | Total (S/) |
|---|---:|---:|---:|
| Internet | 120.00 | 4 | 480.00 |
| Energía eléctrica (equipos) | 80.00 | 4 | 320.00 |
| **Total** | | | **800.00** |

#### 4.2.3. Costos del ambiente

Corresponden a los requerimientos técnicos para la implantación del software: base de datos en la nube, mapas, lectura del sensor y dominio. La mayoría se cubre con planes gratuitos.

**Tabla 5.** Costos del ambiente

| Concepto | Total (S/) |
|---|---:|
| Base de datos en la nube (Supabase, plan gratuito) | 0.00 |
| Lectura del sensor (Firebase Realtime Database, plan gratuito) | 0.00 |
| Mapas (Google Maps SDK para Android, sin costo) | 0.00 |
| Dominio .pe (anual) | 70.00 |
| **Total** | **70.00** |

#### 4.2.4. Costos de personal

Incluyen los gastos generados por el recurso humano necesario para el desarrollo del sistema. El equipo está conformado por cuatro integrantes, cada uno responsable de un grupo de módulos de la aplicación, con una dedicación equivalente a la de un practicante de desarrollo durante cuatro meses. No se considera personal para la operación y funcionamiento posterior del sistema.

**Tabla 6.** Costos de personal

| Rol | Integrante | Costo mensual (S/) | Meses | Total (S/) |
|---|---|---:|---:|---:|
| Desarrollador Recibos EPS, Mi familia y Represas | Cristhian Mamani | 1,000.00 | 4 | 4,000.00 |
| Desarrollador Mapa y Liga del Agua | Dayan Jahuira | 1,000.00 | 4 | 4,000.00 |
| Desarrollador Depósito, Sensor y Notificaciones | Iker Sierra | 1,000.00 | 4 | 4,000.00 |
| Desarrollador Avisos EPS y Guardián del Agua | Jimmy Llica | 1,000.00 | 4 | 4,000.00 |
| **Total** | | | | **16,000.00** |

#### 4.2.5. Costos totales del desarrollo del sistema

La inversión total requerida para el desarrollo del sistema, sumando todas las categorías, asciende a **S/ 17,720.00**. Dado que el proyecto se realiza en el marco académico, este monto representa una valorización del esfuerzo y los recursos empleados.

**Tabla 7.** Costos totales del desarrollo del sistema

| Categoría | Total (S/) |
|---|---:|
| Costos de personal | 16,000.00 |
| Costos generales | 850.00 |
| Costos operativos durante el desarrollo | 800.00 |
| Costos del ambiente | 70.00 |
| **Inversión total del proyecto** | **17,720.00** |

### 4.3. Factibilidad Operativa

El proyecto es operativamente factible. La aplicación está diseñada para ser altamente intuitiva y de uso cotidiano por parte de cualquier ciudadano, sin requerir conocimientos técnicos. Al operar sin conexión, funciona incluso en los sectores con cobertura de datos deficiente, que son justamente los más afectados por el racionamiento.

El sistema no requiere la contratación de personal adicional para su operación: el depósito se gestiona en el propio teléfono, y los avisos de cortes se recogen de forma automática de las publicaciones de EPS Tacna, SUNASS y Facebook. El mantenimiento posterior es mínimo, dado el uso de infraestructura administrada en la nube. Los beneficiarios (los hogares de Tacna) tienen la capacidad de usar y mantener el sistema en funcionamiento con un teléfono de gama básica.

### 4.4. Factibilidad Legal

El proyecto se alinea con el marco legal peruano vigente y no presenta conflictos legales:

- **Ley N.° 29733 – Ley de Protección de Datos Personales:** el sistema aplica la privacidad por diseño. El depósito del hogar se guarda solo en el teléfono; a la nube se envían datos anónimos (un código del hogar, el distrito y los litros por persona), nunca la ubicación, el nombre ni los datos de contacto, y las tablas solo se usan mediante funciones que validan cada envío.
- **Licenciamiento de software:** todas las tecnologías utilizadas son gratuitas y de código abierto, empleadas conforme a sus licencias. El código fuente es propiedad del equipo y podrá documentarse para su eventual registro.
- **Consentimiento:** la aplicación no pide cuentas de usuario. La Liga del Agua y los reportes requieren un consentimiento explícito, y el usuario puede borrar lo enviado con "Salir y borrar mis datos". Los permisos de ubicación, notificaciones y Bluetooth son opcionales y se piden con una explicación.

### 4.5. Factibilidad Social

El impacto social del proyecto es altamente positivo y contribuye directamente a varios Objetivos de Desarrollo Sostenible (ODS):

- **ODS 6 – Agua Limpia y Saneamiento:** AguardApp facilita el acceso equitativo a la información sobre el abastecimiento de agua, ayudando a las familias a asegurar el recurso durante el racionamiento, especialmente en los sectores periféricos más vulnerables.
- **ODS 11 – Ciudades y Comunidades Sostenibles:** la aplicación reduce la incertidumbre y el estrés de las familias, mejora la planificación del consumo doméstico y fomenta la organización comunitaria mediante los reportes de vecinos y la Liga del Agua.
- **ODS 12 – Producción y Consumo Responsables:** al informar el nivel de reserva y recomendar recortes, promueve un consumo consciente y responsable del agua en una región de extrema escasez hídrica.
- **ODS 9 – Industria, Innovación e Infraestructura:** la solución introduce innovación tecnológica (aplicación móvil, sensor IoT, datos colaborativos y computación en la nube) al servicio de un problema social concreto de la ciudad de Tacna.

### 4.6. Factibilidad Ambiental

El impacto ambiental del proyecto es netamente positivo:

- **Conservación del recurso hídrico:** al mostrar el nivel de la reserva y proyectar su agotamiento, la aplicación incentiva el ahorro y evita el desperdicio del agua, un recurso especialmente escaso en Tacna, ubicada en una zona desértica.
- **Reducción de traslados:** la información de cisternas cercanas y horarios reduce viajes y esperas innecesarias para conseguir agua, disminuyendo el consumo de combustible asociado.
- **Bajo impacto material:** es una solución exclusivamente de software que no genera residuos físicos ni requiere hardware de alto consumo; corre sobre dispositivos que los usuarios ya poseen.

## 5. Análisis Financiero

El análisis financiero contrasta la inversión y los costos del proyecto con los beneficios económicos que genera, con el fin de estimar su rentabilidad.

> **Nota:** al tratarse de una solución de bien público sin fines de lucro, los beneficios se valorizan a partir del ahorro y del valor generado para los hogares beneficiarios; las cifras son estimaciones que deben ajustarse con datos reales del piloto.

### 5.1. Justificación de la Inversión

#### 5.1.1. Beneficios del Proyecto

Los beneficios tangibles del proyecto, valorizados de forma anual sobre la base de los hogares beneficiarios, son los siguientes:

**Tabla 8.** Beneficios tangibles anuales

| Beneficio tangible | Valor anual (S/) |
|---|---:|
| Ahorro por evitar la compra de agua de emergencia (bidones y cisternas) | 6,300.00 |
| Ahorro de tiempo valorizado (menos viajes y esperas por agua) | 2,900.00 |
| Reducción de pérdidas por desperdicio de agua (mejor planificación) | 1,600.00 |
| **Total de beneficios anuales** | **10,800.00** |

Entre los beneficios intangibles se encuentran: la tranquilidad y previsibilidad para las familias, el fortalecimiento de la organización vecinal a través de los reportes de vecinos y de la Liga del Agua, la generación de una cultura de ahorro de agua y la disponibilidad de información confiable para la toma de decisiones del hogar.

#### 5.1.2. Criterios de Inversión

Para evaluar la conveniencia de la inversión se calcularon la relación beneficio/costo (B/C), el valor actual neto (VAN) y la tasa interna de retorno (TIR), considerando un horizonte de tres años y un costo de oportunidad del capital (COK) del 12 % anual. Los costos operativos anuales posteriores a la implantación se estiman en S/ 2,100.00 (hosting en la nube, dominio y mantenimiento).

##### 5.1.2.1. Relación Beneficio/Costo (B/C)

La relación B/C compara el valor presente de los beneficios frente al valor presente de los costos (inversión más costos operativos), descontados al COK del 12 %.

**Tabla 9.** Relación beneficio/costo

| Concepto | Valor (S/) |
|---|---:|
| Valor presente de los beneficios (3 años) | 25,940.00 |
| Valor presente de los costos (inversión + operativos) | 22,764.00 |
| **Relación B/C** | **1.14** |

**Interpretación:** como la relación B/C es 1.14, mayor que 1, se acepta el proyecto: por cada sol invertido se recupera ese sol y se genera un beneficio adicional.

##### 5.1.2.2. Valor Actual Neto (VAN)

El VAN calcula el valor presente de los flujos de beneficio neto generados en tres años, descontados al COK del 12 % anual, menos la inversión inicial.

**Tabla 10.** Flujo neto y valor actual neto

| Año | Beneficios (S/) | Costos op. (S/) | Flujo neto (S/) |
|---|---:|---:|---:|
| 0 (Inversión) | 0.00 | 17,720.00 | -17,720.00 |
| Año 1 | 10,800.00 | 2,100.00 | 8,700.00 |
| Año 2 | 10,800.00 | 2,100.00 | 8,700.00 |
| Año 3 | 10,800.00 | 2,100.00 | 8,700.00 |
| **VAN (COK = 12 %)** | | | **S/ 3,176.00** |

**Interpretación:** el VAN es positivo (S/ 3,176.00 > 0), lo que confirma que el proyecto genera valor por encima del costo de oportunidad del capital; por lo tanto, se acepta.

##### 5.1.2.3. Tasa Interna de Retorno (TIR)

La TIR es la tasa que hace que el VAN sea igual a cero; indica la rentabilidad promedio anual del capital invertido en el proyecto.

**Tabla 11.** Tasa interna de retorno

| Indicador | Valor |
|---|---|
| TIR calculada | 22.2 % anual |
| Costo de oportunidad del capital (COK) | 12.0 % anual |
| **Resultado** | **TIR (22.2 %) > COK (12 %)** |

**Interpretación:** la TIR del 22.2 % supera el costo de oportunidad del 12 %, lo que significa que el capital invertido en AguardApp rinde más que en la mejor alternativa de referencia; el proyecto es rentable.

## 6. Conclusiones

- **El proyecto es técnicamente FACTIBLE.** El equipo domina las tecnologías seleccionadas (Kotlin, Jetpack Compose, Room, Koin, Retrofit, Supabase y Firebase), todas gratuitas o en su plan gratuito, y la aplicación terminada, con 212 pruebas automáticas, valida la arquitectura propuesta.
- **El proyecto es económicamente VIABLE.** Con una inversión total de S/ 17,720.00, un VAN de S/ 3,176.00, una TIR del 22.2 % y una relación B/C de 1.14, los indicadores financieros respaldan la inversión y confirman que el proyecto genera valor.
- **El proyecto es operativamente FACTIBLE.** La aplicación es intuitiva, funciona sin conexión y no requiere personal adicional para su operación; los hogares beneficiarios pueden usarla y mantenerla con un teléfono de gama básica.
- **El proyecto es legalmente FACTIBLE.** El sistema cumple con la Ley N.° 29733 de Protección de Datos Personales mediante la privacidad por diseño (el depósito queda en el teléfono y lo que se comparte es anónimo y con consentimiento). No existen barreras legales para su desarrollo.
- **El proyecto es social y ambientalmente POSITIVO.** AguardApp genera un impacto social y ambiental positivo: promueve el acceso equitativo al agua, el consumo responsable del recurso y la organización comunitaria, contribuyendo a los ODS 6, 9, 11 y 12.

En conclusión, el análisis integral demuestra que el proyecto AguardApp es viable y factible en todas sus dimensiones, por lo que se recomienda continuar con su desarrollo e implantación.
