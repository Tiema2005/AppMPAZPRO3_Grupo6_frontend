# Cierre técnico EFT — MPAZ PRO 3.º

Fecha de corte: 10-12-2026. Este documento registra verificaciones, no una calificación ni una garantía de aprobación.

## Resultados comprobados

| Área | Resultado |
|---|---|
| Código frontend | `07fe894`, main sincronizada, Git fsck correcto |
| Código backend | `2a49413`, main sincronizada, Git fsck correcto |
| Android JVM | 208 aprobadas, 7 omitidas, 0 fallos/errores |
| Backend | 30 aprobadas, 0 omitidas, 0 fallos/errores |
| JaCoCo | 88,93% ponderado de instrucciones de cuatro paquetes de lógica; global 24% redondeado |
| API AWS | HTTPS 200, sesión ausente 401; cuatro roles y CRUD comprobados |
| Recuperación | Correo real y nuevo login; revocación anterior comprobada; HTTP 429 |
| APK | Release firmado v3, SHA-256 en LT-76 |
| Interfaz instrumentada | 14 aprobadas el 23-11-2026 (histórico) |

## Checklist de demostración pendiente en el APK actual

- [ ] Verificar presupuesto y disponibilidad del laboratorio AWS antes de la presentación.
- [ ] Instalar APK en Android 13 o superior; comprobar apertura y navegación.
- [ ] Registro, login y edición de nombre; probar validaciones y cierre de sesión.
- [ ] Iniciar sesión con los cuatro roles de prueba; comprobar pantallas, permisos y vínculos.
- [ ] Resolver una actividad y comprobar progreso; crear, consultar, editar y eliminar una meta temporal.
- [ ] Cámara y galería: seleccionar o capturar imagen; comprobar persistencia local.
- [ ] Micrófono y lectura de preguntas: probar permisos y respuesta de servicios nativos.
- [ ] Consultar contenido de Wikipedia y verificar comportamiento con error de red.
- [ ] Probar recuperación por correo desde la interfaz, usando cuenta de prueba y sin capturar códigos o contraseñas.
- [ ] Revisar rúbrica, evidencias de colaboración y canal de entrega; comprobar requisitos de distribución de APK y custodia de JKS con el docente.

## Evidencias locales

`D:/MPAZ_Entrega_Final/Evidencias/Revision_20261210_201210/`: informes de pruebas Android y backend, cobertura, firma e integridad del APK actualizado. `Disponibilidad_AWS.txt`: verificación HTTPS del mismo día a las 20:25. No usar los informes preliminares anteriores como si fueran los actuales.

Las cuentas de demostración y la clave de firma se comparten solo por canal autorizado, nunca en el repositorio público. Mantener un respaldo de la JKS y su contraseña en ubicaciones separadas y seguras.
