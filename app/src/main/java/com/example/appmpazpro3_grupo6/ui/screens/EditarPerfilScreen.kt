package com.example.appmpazpro3_grupo6.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.appmpazpro3_grupo6.ui.components.MPAZBackground
import com.example.appmpazpro3_grupo6.ui.components.MPAZButton
import com.example.appmpazpro3_grupo6.ui.components.MPAZCard
import com.example.appmpazpro3_grupo6.ui.components.MPAZScreenHeader
import com.example.appmpazpro3_grupo6.ui.components.MPAZTextField
import com.example.appmpazpro3_grupo6.ui.theme.MPAZCoral
import com.example.appmpazpro3_grupo6.validation.ValidadorFormulario

@Composable
fun EditarPerfilScreen(
    idCuenta: Long,
    nombreActual: String,
    correo: String,
    curso: String,
    guardando: Boolean,
    mensajeError: String?,
    onGuardar: (String) -> Unit,
    onVolver: () -> Unit
) {
    var nombre by rememberSaveable(idCuenta) { mutableStateOf(nombreActual) }
    var errorNombre by remember { mutableStateOf<String?>(null) }

    MPAZBackground {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MPAZScreenHeader(
                titulo = "Editar perfil",
                subtitulo = "Actualiza tu nombre de usuario",
                onVolverClick = onVolver
            )
            MPAZCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                MPAZTextField(
                    valor = nombre,
                    onValorChange = {
                        nombre = it
                        errorNombre = null
                    },
                    etiqueta = "Nombre",
                    mensajeError = errorNombre,
                    enabled = !guardando
                )
                Spacer(Modifier.height(12.dp))
                MPAZTextField(
                    valor = correo,
                    onValorChange = {},
                    etiqueta = "Correo de la cuenta",
                    readOnly = true
                )
                Spacer(Modifier.height(12.dp))
                MPAZTextField(
                    valor = curso,
                    onValorChange = {},
                    etiqueta = "Curso",
                    readOnly = true
                )
                Spacer(Modifier.height(10.dp))
                Text("El correo y el curso se mantienen para conservar tu progreso.")
                if (!mensajeError.isNullOrBlank()) {
                    Spacer(Modifier.height(12.dp))
                    Text(mensajeError, color = MPAZCoral)
                }
                Spacer(Modifier.height(20.dp))
                if (guardando) CircularProgressIndicator()
                MPAZButton(
                    texto = "Guardar cambios",
                    enabled = !guardando,
                    onClick = {
                        errorNombre = ValidadorFormulario.validarNombrePerfil(nombre)
                        if (errorNombre == null) onGuardar(nombre.trim())
                    }
                )
            }
        }
    }
}
