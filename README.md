# 🦉 MPAZ PRO 3.º

**Aplicación móvil educativa para estudiantes de Tercero Básico**

**Duoc UC | Desarrollo de Aplicaciones Móviles | Grupo 6**

**Versión:** 1.0  
**Plataforma:** Android  
**Estado:** Cierre técnico del 11-12-2026: backend AWS actualizado, APK Release firmado y pruebas automatizadas aprobadas; validación funcional en celulares confirmada por el equipo.

---

## 1. Descripción del proyecto

**MPAZ PRO 3.º** es una aplicación móvil educativa desarrollada para estudiantes de Tercero Básico de la Escuela Escritora Marcela Paz.

Su propósito es proporcionar una experiencia de aprendizaje interactiva, intuitiva y accesible, permitiendo a los estudiantes reforzar sus conocimientos mediante ejercicios organizados por asignatura y nivel de dificultad.

La aplicación incorpora una interfaz desarrollada con Jetpack Compose, navegación entre pantallas, registro e inicio de sesión, seguimiento del progreso académico, metas de estudio e integración con contenido educativo de Wikipedia.

El proyecto utiliza una arquitectura MVVM en Android y dispone de integración con un backend desarrollado mediante Spring Boot y PostgreSQL.

## 2. Objetivo general

Desarrollar una aplicación educativa Android que contribuya al fortalecimiento de los aprendizajes de estudiantes de Tercero Básico, mediante actividades interactivas, seguimiento del progreso y acceso a contenidos complementarios.

### Objetivos específicos

- Proporcionar actividades educativas organizadas por asignatura.
- Incorporar tres niveles de dificultad para el aprendizaje progresivo.
- Implementar registro, inicio de sesión y gestión del perfil estudiantil.
- Registrar avances y resultados de los ejercicios.
- Permitir crear y administrar metas personales de estudio.
- Complementar las actividades mediante contenidos de Wikipedia.
- Implementar pruebas unitarias, instrumentadas y de integración.
- Generar una versión APK firmada para dispositivos Android compatibles.

## 3. Asignaturas y actividades

La aplicación incluye cuatro asignaturas:

| Asignatura | Contenido |
|---|---|
| 📖 Lenguaje y Comunicación | Comprensión, vocabulario y habilidades lingüísticas |
| 🔢 Matemática | Operaciones, cálculo y resolución de problemas |
| 🧪 Ciencias Naturales | Seres vivos, naturaleza y fenómenos científicos |
| 🌎 Historia y Geografía | Orientación, mapas, patrimonio y entorno |

### Organización de los ejercicios

El banco de preguntas contiene **60 ejercicios**, distribuidos de la siguiente manera:

| Dificultad | Ejercicios por asignatura |
|---|---:|
| Fácil ⭐ | 5 |
| Medio ⭐⭐ | 5 |
| Difícil ⭐⭐⭐ | 5 |
| **Total por asignatura** | **15** |

Las cuatro asignaturas suman 60 ejercicios.

Cada actividad incorpora una pregunta, alternativas de respuesta, identificación de la respuesta correcta y contenido de apoyo para el aprendizaje.

## 4. Funcionalidades implementadas

### 4.1. Bienvenida

- Pantalla inicial con la mascota educativa MPAZ.
- Diseño adaptable a distintos tamaños de pantalla.
- Navegación hacia el inicio de sesión.

### 4.2. Registro por roles

- Ingreso de nombre completo.
- Validación de correo electrónico.
- Ingreso y confirmación de contraseña.
- Curso correspondiente a Tercero Básico.
- Validaciones de formularios.
- Selector de los cuatro roles. Registro libre de estudiante y registro de los demás roles con invitación autorizada.
- Creación directa de usuarios e invitaciones desde el panel administrativo.

### 4.3. Inicio de sesión

- Autenticación mediante correo y contraseña.
- Validación de campos obligatorios.
- Mensajes de error y estados de carga.
- Integración con el backend Spring Boot.
- Navegación según el rol autenticado.

### 4.4. Perfil del estudiante

- Visualización de nombre y curso.
- Edición del nombre del perfil mediante la API.
- Fotografía de perfil desde la galería.
- Captura de fotografía mediante la cámara.
- Objetivo educativo personal.
- Progreso general de aprendizaje.
- Avance por asignatura.
- Resultados y rendimiento académico.
- Acceso a asignaturas, metas y modo estudio.
- Opción de cerrar sesión.

### 4.5. Actividades educativas

- Selección de las cuatro asignaturas.
- Selección del nivel de dificultad.
- Resolución de ejercicios.
- Retroalimentación educativa.
- Registro y consulta del progreso.
- Visualización de resultados.

### 4.6. Metas de estudio

- Crear metas educativas.
- Consultar las metas registradas.
- Editar su título y descripción.
- Marcar metas como completadas.
- Eliminar metas.
- Integración con operaciones CRUD mediante Spring Boot.

### 4.7. Modo estudio

- Pantalla y controles dedicados al estudio.
- Activación y desactivación del modo.
- Persistencia de preferencias con DataStore.
- Componentes visuales educativos reutilizables.

### 4.8. Contenido externo de Wikipedia

MPAZ PRO 3.º incorpora una integración con la API REST de Wikipedia en español.

Las actividades educativas contienen referencias a artículos relacionados con sus temas.

Esta integración permite consultar información complementaria y abrir el artículo correspondiente como fuente de apoyo.

Se implementaron componentes, repositorios y ViewModel reutilizables para utilizar esta funcionalidad en distintas asignaturas.

### 4.9. Roles y recuperación de contraseña

| Rol | Funciones diferenciadas |
|---|---|
| Estudiante | Actividades educativas, metas y progreso propio. |
| Docente | Consulta de alumnos del mismo curso y su progreso. |
| Apoderado | Consulta de alumnos vinculados y su progreso. |
| Administrador | Consulta de usuarios, creación de cuentas e invitaciones, gestión de roles y vinculación de apoderados. |

El registro público permite elegir rol: estudiante sin invitación; docente, apoderado y administrador con invitación de un solo uso, ligada al correo y rol, válida durante 30 minutos. Un administrador autenticado puede crear usuarios de los cuatro roles directamente. Los formularios de recuperación y perfil se centran; el progreso se despliega debajo de cada alumno de manera independiente y la vinculación se realiza mediante selector de apoderados. Los permisos se verifican en el backend. La recuperación envía un código de 12 caracteres por correo, válido durante 10 minutos y de un solo uso. El cambio de contraseña invalida las sesiones anteriores. La API limita solicitudes abusivas mediante HTTP 429.

### 4.10. Accesibilidad y recursos nativos

La aplicación incorpora cámara, selector de imágenes, reconocimiento de voz con permiso de micrófono y lectura de preguntas mediante TextToSpeech. La ejecución requiere los servicios y permisos correspondientes del dispositivo. El equipo informó haber completado las comprobaciones funcionales en celular el 11-12-2026.

## 5. Tecnologías utilizadas

### Aplicación Android

| Tecnología | Uso |
|---|---|
| Kotlin | Lenguaje principal |
| Android Studio | Entorno de desarrollo |
| Jetpack Compose | Interfaces declarativas |
| Material Design 3 | Componentes visuales |
| Navigation Compose | Navegación |
| MVVM | Organización de la aplicación |
| ViewModel y StateFlow | Gestión del estado |
| Kotlin Coroutines | Operaciones asíncronas |
| Retrofit | Consumo de servicios REST |
| OkHttp | Cliente HTTP y gestión de cookies |
| Gson | Conversión de datos JSON |
| DataStore Preferences | Persistencia de preferencias |
| Activity Result API | Acceso a cámara y galería |
| FileProvider | Gestión segura de URI de archivos |
| Gradle | Compilación y dependencias |

### Backend e integración

- Java y Spring Boot.
- API REST para estudiantes, metas y progreso.
- PostgreSQL para persistencia remota.
- Wikipedia REST API para contenido educativo externo.

### Calidad y gestión

- JUnit.
- MockK.
- Robolectric.
- MockWebServer.
- AndroidX Test.
- Espresso.
- Jetpack Compose UI Test.
- JaCoCo.
- Git y GitHub.
- Jira.

## 6. Arquitectura de software

La aplicación utiliza una arquitectura basada en **Model-View-ViewModel (MVVM)**, junto con repositorios y servicios de comunicación.

### Capa de presentación

Contiene las pantallas construidas con Jetpack Compose, los componentes reutilizables y los elementos de navegación.

### Capa ViewModel

Gestiona los estados de interfaz, operaciones asíncronas y comunicación entre las pantallas y los repositorios.

### Capa Repository

Organiza el acceso a fuentes de información locales y remotas, incluyendo estudiantes, progreso, metas y contenido externo.

### Capa de datos

Contiene modelos, interfaces Retrofit, clientes HTTP y mecanismos de persistencia.

### Backend

Spring Boot expone los servicios REST y realiza las operaciones de persistencia con PostgreSQL.

**Flujo general:**

Interfaz Compose → ViewModel → Repository → Retrofit / OkHttp → Spring Boot → PostgreSQL.

La integración con Wikipedia utiliza un cliente Retrofit independiente.

## 7. Estructura del proyecto

Carpeta principal:

`app/src/main/java/com/example/appmpazpro3_grupo6/`

| Carpeta | Responsabilidad |
|---|---|
| `data/remote` | Clientes Retrofit, API y DTO |
| `model` | Modelos de datos |
| `navigation` | Rutas y navegación |
| `repository` | Acceso a datos locales y remotos |
| `ui/components` | Componentes Compose reutilizables |
| `ui/screens` | Pantallas de la aplicación |
| `ui/theme` | Colores y estilos |
| `ui/utils` | Utilidades nativas |
| `validation` | Validadores de formularios |
| `viewmodel` | Gestión de estados y lógica de presentación |

Las pruebas se encuentran en:

- `app/src/test/`: pruebas unitarias y de integración ejecutables en la JVM.
- `app/src/androidTest/`: pruebas instrumentadas en dispositivos Android o emuladores.

## 8. Comunicación con Spring Boot

- Backend: [AppMPAZPRO3_Grupo6_backend](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_backend).
- URL configurada al cierre: `https://3-214-253-72.sslip.io/`.
- Archivo: `app/src/main/java/com/example/appmpazpro3_grupo6/data/remote/ClienteEstudiantesMPAZ.kt`.
- Comprobación pública: `GET /api/estado` (200); `GET /api/roles/yo` sin sesión (401).

Retrofit y OkHttp consumen la API y conservan las cookies de sesión en memoria. Spring Boot valida la sesión y los permisos en cada operación correspondiente. No se utiliza JWT.

| Método y ruta | Función |
|---|---|
| `GET /api/estado` | Estado del servicio |
| `POST /api/estudiantes/registro` | Registrar cuenta por rol |
| `POST /api/estudiantes/login` | Iniciar sesión |
| `GET /api/estudiantes/perfil` | Consultar perfil |
| `PUT /api/estudiantes/perfil` | Editar nombre |
| `POST /api/estudiantes/logout` | Cerrar sesión |
| `POST /api/estudiantes/recuperacion/solicitar` | Solicitar código |
| `POST /api/estudiantes/recuperacion/confirmar` | Cambiar contraseña |
| `GET, POST /api/metas` | Listar y crear metas |
| `GET, PUT, DELETE /api/metas/{id}` | Consultar, actualizar y eliminar meta |
| `GET, POST /api/progreso` | Listar y guardar progreso |
| `GET /api/progreso/asignatura/{asignatura}` | Consultar por asignatura |
| `GET, PUT /api/progreso/{id}` | Consultar y actualizar progreso |
| `GET, PUT /api/progreso/detalle` | Consultar y guardar progreso detallado |
| `GET /api/roles/yo` | Identidad y rol actuales |
| `GET /api/roles/usuarios` | Listar usuarios (administrador) |
| `POST /api/roles/usuarios` | Crear cuenta (administrador) |
| `POST /api/roles/invitaciones` | Generar invitación (administrador) |
| `PUT /api/roles/usuarios/{id}/rol` | Cambiar rol (administrador) |
| `GET /api/roles/alumnos` | Listar alumnos autorizados |
| `GET /api/roles/alumnos/{id}/progreso` | Consultar progreso autorizado |
| `PUT /api/roles/alumnos/{id}/apoderado` | Vincular o desvincular apoderado (administrador) |

AWS EC2 aloja Spring Boot detrás de Caddy (HTTPS); PostgreSQL reside en Amazon RDS. La Elastic IP 3.214.253.72 se conserva mientras permanezca reservada y asociada; se comprobó un ciclo de apagado y encendido. Caddy gestiona el certificado público HTTPS. No liberar la IP. El APK no requiere USB ni un PC encendido, pero las funciones remotas requieren EC2 y RDS disponibles. La disponibilidad depende del laboratorio y su presupuesto.

## 9. Requisitos de ejecución

### Requisitos Android

- Android 13 o superior.
- API mínima: 33.
- API objetivo: 37.
- Dispositivo Android compatible o emulador.

### Requisitos de desarrollo

- Android Studio.
- JDK compatible con el proyecto.
- Android SDK.
- Gradle Wrapper incluido en el repositorio.
- Conexión a Internet para dependencias y servicios externos.

### Requisitos para funcionalidades remotas

- Backend Spring Boot funcionando.
- PostgreSQL configurado.
- Acceso de red desde Android al backend.
- Conexión a Internet para consultar Wikipedia.

## 10. Instalación y ejecución desde Android Studio

1. Clonar el repositorio desde GitHub.
2. Abrir el proyecto en Android Studio.
3. Sincronizar las dependencias de Gradle.
4. Seleccionar un emulador o dispositivo Android compatible.
5. Configurar la dirección del backend según el entorno.
6. Ejecutar la aplicación mediante Run.

Repositorio:

https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend

### Compilación Debug

En PowerShell, desde la raíz del proyecto, ejecutar:

`.\gradlew.bat :app:assembleDebug`

### Compilación Release

`.\gradlew.bat :app:assembleRelease`

La generación de una APK release instalable requiere una firma digital válida.

## 11. Pruebas y calidad de software

Resultados registrados el 11-12-2026 sobre la versión de registro por roles:

| Suite | Total | Aprobadas | Fallos/errores | Omitidas |
|---|---:|---:|---:|---:|
| Android JVM | 220 | 213 | 0 | 7 |
| Backend | 36 | 36 | 0 | 0 |
| **Total** | **256** | **249** | **0** | **7** |

Las siete pruebas de integración real se omiten por defecto mediante `MPAZ_REAL_INTEGRATION`. No se cuentan como aprobadas. No habilitarlas contra datos de producción sin revisar sus operaciones.

```powershell
.\gradlew.bat :app:testDebugUnitTest :app:createDebugUnitTestCoverageReport --console=plain
```

Informe: `app/build/reports/coverage/test/debug/index.html`.

### Cobertura JaCoCo (instrucciones)

| Paquete de lógica | Cobertura |
|---|---:|
| `repository` | 90,19% |
| `viewmodel` | 86,30% |
| `validation` | 91,26% |
| `data.remote` | 68,52% |
| **Ponderada por instrucciones** | **87,20%** |

Es una medición de los cuatro paquetes seleccionados, no la cobertura global del APK (incluye UI y navegación; no se reporta aquí el porcentaje global actualizado). No se afirma cobertura del 80% de toda la aplicación.

### Pruebas instrumentadas anteriores

El 23-11-2026 se documentaron 14/14 pruebas aprobadas en Motorola moto g34 5G, Android 15 (ver [LT-72](docs/LT72_pruebas_interfaz.md)). Este resultado es histórico y no corresponde a una ejecución del Release de diciembre. Para repetirlas con un dispositivo conectado:

```powershell
.\gradlew.bat :app:connectedDebugAndroidTest
```

### Verificaciones funcionales remotas

En AWS se comprobaron los cuatro roles, recuperación por correo, invalidación de sesión anterior, restricciones de acceso, límites HTTP 429 y CRUD de metas con eliminación de la meta temporal. El 11-12-2026 se comprobó la nueva migración y los endpoints administrativos sin sesión (401). El equipo confirmó pruebas funcionales en celulares, incluyendo registro por roles, acceso, creación de usuarios, vinculación, recuperación, Wikipedia, metas y recursos nativos. Este registro manual no es un informe instrumentado ni una certificación de seguridad.

## 12. APK Release firmada

Artefacto del cierre del 11-12-2026:

| Característica | Valor |
|---|---|
| Archivo publicado | `MPAZ_PRO3.apk` |
| Firma | APK Signature Scheme v3, RSA 2048 bits |
| Verificación | `Verifies`; alineación verificada |
| SHA-256 | `92182E0B5B6240D258A9481C6922BEF3CBF7966D10CC75AA0B58558DA55CEA2B` |

**[Descargar APK firmado](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/download/v1.0.0-eft/MPAZ_PRO3.apk)** · [Ver Release v1.0.0-eft](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/tag/v1.0.0-eft).

Publicado el 11-12-2026 sobre el commit frontend `075aebb`; backend desplegado correspondiente al código de `2882dc6`. La copia de entrega académica se conserva como `MPAZ_PRO3_Release.apk`, con el mismo contenido y hash. El APK no requiere Android Studio para instalarse; necesita Android 13 o superior y el backend disponible para funciones remotas. Consultar [LT-76](docs/LT76_apk_release.md) para reproducir la firma.

La clave `MPAZ_PRO3_FINAL.jks` (alias `mpazpro3`) se conserva fuera de GitHub, bajo custodia del equipo. No se publican contraseñas ni claves privadas. Para actualizar instalaciones futuras se debe usar la misma firma y un versionCode compatible. La nueva clave no permite actualizar una instalación firmada con la clave anterior o de depuración; una desinstalación podría borrar los datos locales.

## 13. Limitaciones conocidas

- Pruebas físicas confirmadas por el equipo; conservar capturas sin datos personales y repetir el recorrido de demostración antes de la evaluación.
- El backend académico depende de la disponibilidad de EC2, RDS y del presupuesto del laboratorio. La Elastic IP permanece fija mientras el recurso se conserve; genera cargos aun sin EC2 en ejecución.
- Wikipedia y los servicios de correo requieren conectividad y disponibilidad externa.
- Los límites de recuperación son locales a una instancia y no sustituyen una auditoría de seguridad. Persisten posibles diferencias de tiempo de respuesta entre cuentas y escenarios de concurrencia por revisar.
- El backend se despliega como una aplicación Spring Boot modular con una base de datos; no son microservicios desplegados de forma independiente.

## 14. Gestión del proyecto y evidencias

El proyecto fue desarrollado de forma colaborativa, utilizando GitHub para control de versiones y Jira para planificación y seguimiento.

### Épicas principales

| Épica | Descripción |
|---|---|
| EP-09 | Microservicios y persistencia remota |
| EP-10 | Integración de Android con los microservicios |
| EP-11 | Integración de API externa |
| EP-12 | Pruebas automatizadas y cobertura |
| EP-13 | APK firmado, evidencias y defensa |
| EP-14 / LT-80 | Gestión avanzada de usuarios y seguridad |
| EP-15 / LT-81 | Mejoras de interfaz y experiencia de usuario |
| EP-16 / LT-82 | Infraestructura AWS y seguridad HTTPS |
| EP-17 / LT-83 | Registro por roles e invitaciones |
| EP-18 / LT-84 | Validación integral de la aplicación |
| EP-19 / LT-85 | Cierre técnico y entrega final EFT |

### Actividades de entrega

| Ticket Jira | Trabajo |
|---|---|
| LT-72 | Pruebas instrumentadas de interfaz |
| LT-77 | Correcciones finales de las pantallas e ícono |
| LT-76 | Generación y verificación del APK firmado |
| LT-75 | Actualización del README y recopilación de evidencias |
| LT-105 | Publicación del APK, revisión de requisitos y entrega AVA |
| LT-106 | Consolidación de evidencias y ZIP académico |
| LT-107 | Documentación y publicación de código definitivo |
| LT-108 | Generación y verificación del APK Release definitivo |

[Tablero Jira del equipo](https://duocuc-team-nnxwv1bq.atlassian.net/jira/software/projects/LT/list) (requiere permisos de acceso). Las nuevas actividades se registraron el 11-12-2026 como documentación retrospectiva del trabajo realizado; no se afirma que sus fechas de creación correspondan a las de implementación.

### Documentación complementaria

- `docs/LT72_pruebas_interfaz.md`: documentación de pruebas instrumentadas.
- `docs/LT76_apk_release.md`: generación y verificación de la APK firmada.
- `docs/cierre_eft.md`: resultados y checklist de demostración de la versión actual.
- Historial de commits y Pull Requests de GitHub.
- Capturas y resultados adjuntos a las actividades correspondientes de Jira.

Las evidencias incluyen pruebas de compilación, resultados de pruebas automatizadas, integración de ramas, firma digital y verificación de integridad de la APK.

## 15. Equipo de desarrollo

**Duoc UC — Grupo 6**

- Emanuel Toledo
- Felipe Escobar
- Ervin Millanguir

El proyecto se desarrolló mediante trabajo colaborativo, con distribución de actividades en Jira y registro de contribuciones a través de GitHub.

## 16. Estado del proyecto

Cierre técnico del 11-12-2026: 249 pruebas aprobadas, siete omitidas, cobertura de instrucciones de lógica seleccionada 87,20%, APK firmado y validación funcional en celulares confirmada por el equipo. AWS usa Elastic IP y HTTPS. La entrega académica y la demostración se ajustarán a la pauta del docente.

---

**MPAZ PRO 3.º — Aprender, practicar y crecer cada día. 🦉**
