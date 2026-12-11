package com.example.appmpazpro3_grupo6.ui.screens

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.appmpazpro3_grupo6.ui.components.MPAZTextField
import com.example.appmpazpro3_grupo6.ui.theme.MPAZCoral
import com.example.appmpazpro3_grupo6.validation.ValidadorFormulario
import com.example.appmpazpro3_grupo6.viewmodel.RolesViewModel

private val rolesRegistro = listOf("ESTUDIANTE", "APODERADO", "DOCENTE", "ADMINISTRADOR")

@Composable
internal fun SelectorRolRegistro(rol: String, habilitado: Boolean, permitirEstudiante: Boolean = true,
                                 onSeleccionar: (String) -> Unit) {
    var abierto by remember { mutableStateOf(false) }
    OutlinedButton(enabled = habilitado, modifier = Modifier.fillMaxWidth(), onClick = { abierto = true }) {
        Text("Rol: ${rol.lowercase().replaceFirstChar { it.uppercase() }}")
    }
    if (abierto) AlertDialog(
        onDismissRequest = { abierto = false },
        title = { Text("Seleccionar rol", Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        text = { Column {
            rolesRegistro.filter { permitirEstudiante || it != "ESTUDIANTE" }.forEach { opcion ->
                Row(verticalAlignment = Alignment.CenterVertically) {
                    RadioButton(selected = rol == opcion, onClick = { onSeleccionar(opcion); abierto = false })
                    TextButton(onClick = { onSeleccionar(opcion); abierto = false }) {
                        Text(opcion.lowercase().replaceFirstChar { it.uppercase() })
                    }
                }
            }
        } },
        confirmButton = { TextButton(onClick = { abierto = false }) { Text("Cerrar") } }
    )
}

@Composable
internal fun GestionRegistroRoles(modelo: RolesViewModel, cargando: Boolean, error: String?, mensaje: String?) {
    var modo by remember { mutableStateOf(0) } // 1 = crear, 2 = invitar
    var rol by remember { mutableStateOf("ESTUDIANTE") }
    var nombre by remember { mutableStateOf("") }
    var correo by remember { mutableStateOf("") }
    var clave by remember { mutableStateOf("") }
    var repetir by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }
    var enviado by remember { mutableStateOf(false) }
    val invitacion by modelo.invitacion.collectAsState()
    val contexto = LocalContext.current
    fun abrir(nuevo: Int) {
        modelo.limpiarInvitacion()
        modo = nuevo; rol = if (nuevo == 1) "ESTUDIANTE" else "APODERADO"
        nombre = ""; correo = ""; clave = ""; repetir = ""; errorLocal = null; enviado = false
    }
    fun cerrar() {
        modo = 0; clave = ""; repetir = ""; enviado = false; modelo.limpiarInvitacion()
    }
    LaunchedEffect(cargando, mensaje, modo, enviado) {
        if (modo == 1 && enviado && !cargando && mensaje == "Usuario creado correctamente.") cerrar()
    }
    OutlinedButton(enabled = !cargando, onClick = { abrir(1) }, modifier = Modifier.fillMaxWidth()) { Text("Crear usuario") }
    OutlinedButton(enabled = !cargando, onClick = { abrir(2) }, modifier = Modifier.fillMaxWidth()) { Text("Generar invitación de registro") }
    if (modo != 0) AlertDialog(
        onDismissRequest = { if (!cargando) cerrar() },
        title = { Text(if (modo == 1) "Crear usuario" else "Invitación de registro", Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
        text = {
            Column(Modifier.heightIn(max = 420.dp).verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                val codigo = invitacion
                if (modo == 2 && codigo != null) {
                    Text("Invitación para ${codigo.correo} · ${codigo.rol}")
                    Text("Válida durante 30 minutos y para un solo registro. Compártela únicamente con su destinatario.")
                    Text(codigo.codigo)
                    OutlinedButton(onClick = {
                        val clipboard = contexto.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                        clipboard.setPrimaryClip(ClipData.newPlainText("Invitación MPAZ", codigo.codigo))
                    }) { Text("Copiar código") }
                } else {
                    if (modo == 1) MPAZTextField(nombre, { nombre = it }, "Nombre completo", enabled = !cargando)
                    MPAZTextField(correo, { correo = it }, "Correo electrónico", tipoTeclado = KeyboardType.Email, enabled = !cargando)
                    if (modo == 1) {
                        MPAZTextField(clave, { clave = it }, "Contraseña", esContrasena = true, enabled = !cargando)
                        MPAZTextField(repetir, { repetir = it }, "Confirmar contraseña", esContrasena = true, enabled = !cargando)
                    }
                    SelectorRolRegistro(rol, !cargando, permitirEstudiante = modo == 1) { rol = it }
                    if (rol == "ADMINISTRADOR") Text("Este rol permite gestionar todos los usuarios.", color = MPAZCoral)
                    if (modo == 1) Text("La cuenta se creará sin cambiar tu sesión actual.")
                    if (cargando) CircularProgressIndicator()
                    (errorLocal ?: error.takeIf { enviado })?.let { Text(it, color = MPAZCoral) }
                }
            }
        },
        confirmButton = {
            if (modo == 2 && invitacion != null) TextButton(onClick = { cerrar() }) { Text("Listo") }
            else TextButton(enabled = !cargando, onClick = {
                errorLocal = when {
                    correo.trim().length > 180 || !android.util.Patterns.EMAIL_ADDRESS.matcher(correo.trim()).matches() -> "Ingresa un correo válido"
                    modo == 1 -> ValidadorFormulario.validarNombrePerfil(nombre)
                        ?: if (clave.length < 8 || clave.toByteArray(Charsets.UTF_8).size > 72) "Usa entre 8 caracteres y 72 bytes"
                        else if (clave != repetir) "Las contraseñas no coinciden" else null
                    else -> null
                }
                if (errorLocal == null) {
                    enviado = true
                    if (modo == 1) modelo.crearUsuario(nombre, correo, clave, rol)
                    else modelo.generarInvitacion(correo, rol)
                }
            }) { Text(if (modo == 1) "Crear" else "Generar") }
        },
        dismissButton = { TextButton(enabled = !cargando, onClick = { cerrar() }) { Text("Cerrar") } }
    )
}
