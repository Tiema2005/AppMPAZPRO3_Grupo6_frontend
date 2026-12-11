# LT-76 — APK Release: actualización del 11-12-2026

## Artefacto vigente

- Archivo publicado: [`MPAZ_PRO3.apk`](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/download/v1.0.0-eft/MPAZ_PRO3.apk).
- [Release v1.0.0-eft](https://github.com/Tiema2005/AppMPAZPRO3_Grupo6_frontend/releases/tag/v1.0.0-eft), commit `075aebb`.
- Copia de entrega: `MPAZ_PRO3_Release.apk` (mismo contenido que `MPAZ_PRO3_Registro_Roles.apk`).
- SHA-256: `92182E0B5B6240D258A9481C6922BEF3CBF7966D10CC75AA0B58558DA55CEA2B`.
- Firma: v3, RSA 2048, 1 firmante; `Verifies` y alineación comprobada.
- Certificado SHA-256: `65cf4f93684fa0374508b2779fc789fac5670ba66074f8a4a622120d0dd6c9bb`.
- Código: versión con registro por roles, mejoras visuales e IP fija, documentada en README.
- Clave privada: `MPAZ_PRO3_FINAL.jks`, alias `mpazpro3`, custodia del equipo fuera de Git. La clave de la primera firma no se ha reutilizado.

## Reproducción de la firma

Con Android SDK Build Tools 36.0.0 y JDK disponible, desde la raíz del frontend, ajustar las rutas a la instalación local. La contraseña se introduce en la solicitud interactiva, nunca en el comando.

```powershell
.\gradlew.bat :app:assembleRelease
$tools = "D:\Android\Sdk\build-tools\36.0.0"
$ks = "D:\Claves_MPAZ\MPAZ_PRO3_FINAL.jks"
& "$tools\zipalign.exe" -P 16 -f 4 app/build/outputs/apk/release/app-release-unsigned.apk MPAZ_aligned.apk
& "$tools\apksigner.bat" sign --ks $ks --ks-key-alias mpazpro3 --out MPAZ_PRO3_Release.apk MPAZ_aligned.apk
& "$tools\apksigner.bat" verify --verbose --print-certs MPAZ_PRO3_Release.apk
& "$tools\zipalign.exe" -c -P 16 4 MPAZ_PRO3_Release.apk
Get-FileHash MPAZ_PRO3_Release.apk -Algorithm SHA256
```

Detenerse si un comando falla. No sustituir el archivo de entrega sin verificar la firma. El equipo confirmó instalación y comprobaciones funcionales en teléfonos el 11-12-2026. Para actualizar una versión con firma distinta se necesita una instalación limpia, que puede borrar datos locales; no desinstalar sin autorización y respaldo.

## Registro histórico (primera firma de noviembre)

La sección siguiente se conserva como evidencia anterior, no como especificación del APK vigente.

﻿##### Primera versión firmada

#### Proyecto
MPAZ PRO 3 - Grupo 6

#### Version
- Version: 1.0
- VersionCode: 1
- Tipo: APK Release
- Android minimo: 13
- Identificador: com.example.appmpazpro3_grupo6

#### Generacion
La APK fue generada desde Android Studio mediante
Generate Signed App Bundle or APK.

Resultado: BUILD SUCCESSFUL.

#### Firma digital
- Esquema: APK Signature Scheme V2
- Resultado: Verifies
- Algoritmo: RSA
- Longitud de clave: 2048 bits
- Firmantes: 1

#### Archivo generado
MPAZ_PRO3_v1.0_firmada.apk

Tamano: 49420063 bytes

#### Verificacion SHA-256
F4E95252FD5340ADA02EE8D9440217CD1608E6E668D82B3DF8CB41E4ED6CDCBD

El hash del archivo original coincide con el
de la copia destinada a entrega.

#### Seguridad
La clave privada de firma se conserva fuera
del repositorio GitHub.

No se incluyen contrasenas ni archivos JKS.

#### Validaciones pendientes
- Instalar la APK firmada en un dispositivo compatible.
- Configurar el backend para acceso fuera del emulador.
- Verificar login, registro, metas y progreso remoto.

#### Evidencias
Las capturas de compilacion, verificacion de
firma digital y SHA-256 se registraron en Jira LT-76.

#### Resultado
APK v1.0 firmada y verificada correctamente.
Pendiente validacion funcional completa en dispositivo.
