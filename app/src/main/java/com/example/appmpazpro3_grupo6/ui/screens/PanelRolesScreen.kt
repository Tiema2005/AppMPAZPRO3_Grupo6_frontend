package com.example.appmpazpro3_grupo6.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
    val progreso by modelo.progreso.collectAsState()
    val alumnoSeleccionado by modelo.alumnoSeleccionado.collectAsState()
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
                if (usuarios.isEmpty() && !cargando) {
                    Text("No hay usuarios disponibles.", color = MPAZTextoSecundario)
                }
                usuarios.forEach { usuario ->
                    TarjetaUsuario(usuario, idActual, cargando) { nuevoRol ->
                        modelo.cambiarRol(usuario.id, nuevoRol)
                    }
                }
            }

            Text("Alumnos disponibles", fontWeight = FontWeight.Bold, color = MPAZTexto)
            if (alumnos.isEmpty() && !cargando) {
                Text("No tienes alumnos asignados.", color = MPAZTextoSecundario)
            }
            alumnos.forEach { alumno ->
                MPAZCard(modifier = Modifier.fillMaxWidth()) {
                    Text(alumno.nombre, fontWeight = FontWeight.Bold, color = MPAZTexto)
                    Text("${alumno.curso} · ${alumno.correo}", color = MPAZTextoSecundario)
                    Spacer(Modifier.height(10.dp))
                    OutlinedButton(
                        enabled = !cargando,
                        onClick = { modelo.consultarProgreso(alumno.id) }
                    ) { Text("Ver progreso") }
                    if (rol == "ADMINISTRADOR") {
                        var apoderadoId by remember(alumno.id) { mutableStateOf("") }
                        val esValido = apoderadoId.trim().toLongOrNull()?.let { it > 0 } == true
                        OutlinedTextField(
                            value = apoderadoId,
                            onValueChange = { apoderadoId = it.filter(Char::isDigit) },
                            label = { Text("ID del apoderado") },
                            modifier = Modifier.fillMaxWidth(),
                            singleLine = true
                        )
                        OutlinedButton(
                            enabled = esValido && !cargando,
                            onClick = { modelo.vincularApoderado(alumno.id, apoderadoId.toLong()) }
                        ) { Text("Vincular apoderado") }
                        OutlinedButton(
                            enabled = !cargando,
                            onClick = { modelo.vincularApoderado(alumno.id, null) }
                        ) { Text("Quitar apoderado") }
                    }
                }
            }

            if (alumnoSeleccionado != null) {
                MPAZCard(modifier = Modifier.fillMaxWidth()) {
                    Text("Progreso del alumno #$alumnoSeleccionado", fontWeight = FontWeight.Bold)
                    if (progreso.isEmpty() && !cargando) {
                        Text("Aún no registra progreso en asignaturas.")
                    }
                    progreso.forEach { item ->
                        Spacer(Modifier.height(6.dp))
                        Text("${item.asignatura}: ${item.respuestasCorrectas}/${item.ejerciciosRespondidos} aciertos")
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
    MPAZCard(modifier = Modifier.fillMaxWidth()) {
        Text("#${usuario.id} · ${usuario.nombre}", fontWeight = FontWeight.Bold, color = MPAZTexto)
        Text("${usuario.correo} · ${usuario.rol ?: "ESTUDIANTE"}", color = MPAZTextoSecundario)
        Box {
            OutlinedButton(
                enabled = usuario.id != idActual && !cargando,
                onClick = { menuAbierto = true }
            ) {
                Text(if (usuario.id == idActual) "Tu cuenta" else "Modificar rol")
            }
            DropdownMenu(
                expanded = menuAbierto,
                onDismissRequest = { menuAbierto = false }
            ) {
                rolesDisponibles.forEach { rol ->
                    DropdownMenuItem(
                        text = { Text(nombreRol(rol)) },
                        onClick = {
                            menuAbierto = false
                            onCambiarRol(rol)
                        }
                    )
                }
            }
        }
    }
}

private fun nombreRol(rol: String) = when (rol) {
    "ADMINISTRADOR" -> "administración"
    "DOCENTE" -> "docente"
    "APODERADO" -> "apoderados"
    else -> "estudiante"
}
