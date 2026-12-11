# Cierre técnico EFT — MPAZ PRO 3.º

Fecha de corte: 11-12-2026. Registro de resultados, no garantía de calificación.

| Área | Resultado |
|---|---|
| Android JVM | 213 aprobadas, 7 omitidas, 0 fallos/errores |
| Backend | 36 aprobadas, 0 omitidas, 0 fallos/errores |
| JaCoCo | 87,20% ponderado de instrucciones de repository, viewmodel, validation y data.remote; no cobertura global |
| AWS | Elastic IP 3.214.253.72, HTTPS operativo y ciclo de apagado/encendido comprobado |
| PostgreSQL | Migración 03 aplicada después de respaldo; 19 usuarios existentes al momento de migrar |
| API | Estado 200 y tres rutas administrativas sin sesión 401; controles de acceso y recuperación probados previamente |
| APK | Firma v3 y SHA-256 registrados en LT-76 |
| Interfaz instrumentada | 14 aprobadas el 23-11-2026 (histórico) |

## Validación funcional manual

El 11-12-2026 los integrantes informaron haber seguido y completado los pasos de prueba del APK vigente en celulares. Se registran como comprobaciones reportadas por el equipo, no como ejecución independiente de pruebas instrumentadas:

- Instalación, registro y acceso con los cuatro roles.
- Creación de usuarios, invitaciones, gestión de roles y vinculación de apoderados.
- Edición de perfil, recuperación de contraseña y mejoras de presentación del progreso.
- Actividades, metas, Wikipedia y recursos nativos (cámara, galería, voz y lectura).

No se dispone aquí de un acta individual por dispositivo, capturas de cada caso ni tiempos de ejecución; conservar evidencias reales y no incluir claves, códigos, correos o datos de menores.

## Publicación y planificación de cierre

- Release [v1.0.0-eft](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/tag/v1.0.0-eft) publicado el 11-12-2026, asociado a `075aebb`.
- APK distribuido como [`MPAZ_PRO3.apk`](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/download/v1.0.0-eft/MPAZ_PRO3.apk); el nombre de la copia académica es `MPAZ_PRO3_Release.apk`.
- Código backend del cierre: `2882dc6`.
- [Jira LT](https://duocuc-team-nnxwv1bq.atlassian.net/jira/software/projects/LT/list): seis épicas nuevas, LT-80 a LT-85 (EP-14 a EP-19), con tareas específicas de la EFT registradas retrospectivamente. El acceso depende de permisos.

## Pendientes de entrega

- Confirmar los requisitos del docente sobre arquitectura modular, Jira frente a Trello y canal de entrega del proyecto.
- Realizar entrega grupal y formularios individuales en AVA.
- Conservar la JKS privada y confirmar el canal de entrega con el docente.
- Verificar disponibilidad y presupuesto de AWS antes de la defensa.
- Incorporar evidencias de colaboración reales y preparar demostración individual.

Los informes actualizados se reúnen en la carpeta de entrega académica final. No mezclar los informes del 10-12-2026 con los resultados de esta versión.
