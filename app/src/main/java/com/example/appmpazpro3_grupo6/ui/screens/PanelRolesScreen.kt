package com.example.appmpazpro3_grupo6.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.RadioButton
import androidx.compose.material3.TextButton
import androidx.compose.foundation.selection.selectable
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmpazpro3_grupo6.data.remote.EstudianteRespuestaMPAZ
import com.example.appmpazpro3_grupo6.ui.components.MPAZBackground
import com.example.appmpazpro3_grupo6.ui.components.MPAZButton
import com.example.appmpazpro3_grupo6.ui.components.MPAZCard
import com.example.appmpazpro3_grupo6.ui.components.MPAZScreenHeader
import com.example.appmpazpro3_grupo6.ui.components.MPAZSecondaryButton
import com.example.appmpazpro3_grupo6.ui.theme.MPAZCoral
import com.example.appmpazpro3_grupo6.ui.theme.MPAZTexto
import com.example.appmpazpro3_grupo6.ui.theme.MPAZTextoSecundario
import com.example.appmpazpro3_grupo6.viewmodel.RolesViewModel

private val rolesDisponibles = listOf(
    "ESTUDIANTE", "DOCENTE", "APODERADO", "ADMINISTRADOR"
)

@Composable
fun PanelRolesScreen(
    idActual: Long,
    nombre: String,
    rol: String,
    onCerrarSesion: () -> Unit,
    onEditarPerfilClick: () -> Unit = {},
    modelo: RolesViewModel = viewModel()
) {
    val alumnos by modelo.alumnos.collectAsState()
    val usuarios by modelo.usuarios.collectAsState()
    val progresos by modelo.progresosPorAlumno.collectAsState()
    val cargando by modelo.cargando.collectAsState()
    val error by modelo.error.collectAsState()
    val mensaje by modelo.mensaje.collectAsState()

    LaunchedEffect(idActual, rol) {
        modelo.cargar(rol)
    }

    MPAZBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .safeDrawingPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            MPAZScreenHeader(
                titulo = "Panel de ${nombreRol(rol)}",
                subtitulo = "Hola, $nombre",
                onVolverClick = onCerrarSesion
            )

            if (cargando) CircularProgressIndicator()
            if (error != null) Text(error.orEmpty(), color = MPAZCoral)
            if (mensaje != null) Text(mensaje.orEmpty(), color = MPAZTexto)

            MPAZSecondaryButton(
                texto = "Editar mis datos",
                onClick = onEditarPerfilClick
            )

            MPAZSecondaryButton(
                texto = "Actualizar información",
                enabled = !cargando,
                onClick = { modelo.cargar(rol) }
            )

            if (rol == "ADMINISTRADOR") {
                Text("Gestión de usuarios", fontWeight = FontWeight.Bold, color = MPAZTexto)
                GestionRegistroRoles(modelo, cargando, error, mensaje)
                if (usuarios.isEmpty() && !cargando) {
                    Text("No hay usuarios disponibles.", color = MPAZTextoSecundario)
                }
                usuarios.forEach { usuario ->
                    key(usuario.id) {
                    TarjetaUsuario(usuario, idActual, cargando) { nuevoRol ->
                        modelo.cambiarRol(usuario.id, nuevoRol)
                    }
                    }
                }
            }

            Text("Alumnos disponibles", fontWeight = FontWeight.Bold, color = MPAZTexto)
            if (alumnos.isEmpty() && !cargando) {
                Text("No tienes alumnos asignados.", color = MPAZTextoSecundario)
            }
            alumnos.forEach { alumno ->
                key(alumno.id) {
                MPAZCard(modifier = Modifier.fillMaxWidth()) {
                    Text(alumno.nombre, fontWeight = FontWeight.Bold, color = MPAZTexto)
                    Text("${alumno.curso} · ${alumno.correo}", color = MPAZTextoSecundario)
                    Spacer(Modifier.height(10.dp))
                    val progreso = progresos[alumno.id]
                    OutlinedButton(
                        enabled = !cargando,
                        onClick = {
                            if (progreso == null) modelo.consultarProgreso(alumno.id)
                            else modelo.ocultarProgreso(alumno.id)
                        }
                    ) { Text(if (progreso == null) "Ver progreso" else "Ocultar progreso") }
                    if (progreso != null) {
                        Spacer(Modifier.height(8.dp))
                        HorizontalDivider()
                        Spacer(Modifier.height(8.dp))
                        Text("Progreso académico", fontWeight = FontWeight.Bold, color = MPAZTexto)
                        if (progreso.isEmpty()) Text("Aún no registra progreso en asignaturas.")
                        progreso.forEach { item ->
                            Spacer(Modifier.height(6.dp))
                            Text("${item.asignatura}: ${item.respuestasCorrectas}/${item.ejerciciosRespondidos} aciertos")
                        }
                    }
                    if (rol == "ADMINISTRADOR") {
                        Spacer(Modifier.height(12.dp))
                        SelectorApoderado(
                            apoderados = usuarios.filter { it.rol == "APODERADO" },
                            cargando = cargando,
                            onVincular = { modelo.vincularApoderado(alumno.id, it) },
                            onQuitar = { modelo.vincularApoderado(alumno.id, null) }
                        )
                    }
                }
                }
            }

            MPAZButton(texto = "Cerrar sesión", onClick = onCerrarSesion)
        }
    }
}

@Composable
private fun TarjetaUsuario(
    usuario: EstudianteRespuestaMPAZ,
    idActual: Long,
    cargando: Boolean,
    onCambiarRol: (String) -> Unit
) {
    var menuAbierto by remember(usuario.id) { mutableStateOf(false) }
    var seleccionado by remember(usuario.id, usuario.rol) { mutableStateOf(usuario.rol ?: "ESTUDIANTE") }
    MPAZCard(modifier = Modifier.fillMaxWidth()) {
        Text("#${usuario.id} · ${usuario.nombre}", fontWeight = FontWeight.Bold, color = MPAZTexto)
        Text("${usuario.correo} · ${usuario.rol ?: "ESTUDIANTE"}", color = MPAZTextoSecundario)
        OutlinedButton(
            enabled = usuario.id != idActual && !cargando,
            onClick = {
                seleccionado = usuario.rol ?: "ESTUDIANTE"
                menuAbierto = true
            }
        ) { Text(if (usuario.id == idActual) "Tu cuenta" else "Modificar rol") }
    }
    if (menuAbierto) {
        AlertDialog(
            onDismissRequest = { menuAbierto = false },
            title = { Text("Modificar rol", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 360.dp).verticalScroll(rememberScrollState())) {
                    Text(usuario.nombre, modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center)
                    rolesDisponibles.forEach { opcion ->
                        OpcionSeleccion(opcionRol(opcion), seleccionado == opcion) { seleccionado = opcion }
                    }
                }
            },
            confirmButton = {
                TextButton(enabled = !cargando && seleccionado != (usuario.rol ?: "ESTUDIANTE"), onClick = {
                    menuAbierto = false
                    onCambiarRol(seleccionado)
                }) { Text("Guardar") }
            },
            dismissButton = { TextButton(onClick = { menuAbierto = false }) { Text("Cancelar") } }
        )
    }
}

@Composable
private fun OpcionSeleccion(texto: String, seleccionado: Boolean, onClick: () -> Unit) {
    Row(
        Modifier.fillMaxWidth().selectable(selected = seleccionado, onClick = onClick, role = Role.RadioButton)
            .padding(vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        RadioButton(selected = seleccionado, onClick = null)
        Spacer(Modifier.width(8.dp))
        Text(texto, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun SelectorApoderado(
    apoderados: List<EstudianteRespuestaMPAZ>,
    cargando: Boolean,
    onVincular: (Long) -> Unit,
    onQuitar: () -> Unit
) {
    var abierto by remember { mutableStateOf(false) }
    var seleccionado by remember { mutableStateOf<Long?>(null) }
    var confirmarQuitar by remember { mutableStateOf(false) }
    val apoderado = apoderados.firstOrNull { it.id == seleccionado }
    OutlinedButton(enabled = !cargando && apoderados.isNotEmpty(), onClick = { abierto = true }) {
        Text(apoderado?.let { "${it.nombre} · #${it.id}" } ?: "Seleccionar apoderado")
    }
    if (apoderado != null) Text(apoderado.correo, color = MPAZTextoSecundario)
    if (apoderados.isEmpty()) Text("No hay usuarios con rol apoderado.", color = MPAZTextoSecundario)
    OutlinedButton(enabled = !cargando && apoderado != null, onClick = {
        apoderado?.let { onVincular(it.id) }
    }) { Text("Vincular apoderado") }
    OutlinedButton(enabled = !cargando, onClick = { confirmarQuitar = true }) { Text("Quitar apoderado") }
    if (abierto) {
        var provisional by remember { mutableStateOf(seleccionado) }
        AlertDialog(
            onDismissRequest = { abierto = false },
            title = { Text("Seleccionar apoderado", modifier = Modifier.fillMaxWidth(), textAlign = TextAlign.Center) },
            text = {
                Column(Modifier.fillMaxWidth().heightIn(max = 340.dp).verticalScroll(rememberScrollState())) {
                    apoderados.forEach { persona ->
                        OpcionSeleccion("${persona.nombre} · #${persona.id}\n${persona.correo}", provisional == persona.id) {
                            provisional = persona.id
                        }
                    }
                }
            },
            confirmButton = { TextButton(enabled = apoderados.any { it.id == provisional }, onClick = {
                seleccionado = provisional
                abierto = false
            }) { Text("Seleccionar") } },
            dismissButton = { TextButton(onClick = { abierto = false }) { Text("Cancelar") } }
        )
    }
    if (confirmarQuitar) {
        AlertDialog(
            onDismissRequest = { confirmarQuitar = false },
            title = { Text("Quitar apoderado") },
            text = { Text("¿Deseas desvincular al apoderado de este alumno?") },
            confirmButton = { TextButton(enabled = !cargando, onClick = {
                confirmarQuitar = false
                seleccionado = null
                onQuitar()
            }) { Text("Quitar") } },
            dismissButton = { TextButton(onClick = { confirmarQuitar = false }) { Text("Cancelar") } }
        )
    }
}

private fun opcionRol(rol: String) = when (rol) {
    "ADMINISTRADOR" -> "Administrador"
    "DOCENTE" -> "Docente"
    "APODERADO" -> "Apoderado"
    else -> "Estudiante"
}

private fun nombreRol(rol: String) = when (rol) {
    "ADMINISTRADOR" -> "administración"
    "DOCENTE" -> "docente"
    "APODERADO" -> "apoderados"
    else -> "estudiante"
}
