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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.appmpazpro3_grupo6.ui.components.MPAZBackground
import com.example.appmpazpro3_grupo6.ui.components.MPAZButton
import com.example.appmpazpro3_grupo6.ui.components.MPAZCard
import com.example.appmpazpro3_grupo6.ui.components.MPAZScreenHeader
import com.example.appmpazpro3_grupo6.ui.components.MPAZSecondaryButton
import com.example.appmpazpro3_grupo6.ui.components.MPAZTextField
import com.example.appmpazpro3_grupo6.ui.theme.MPAZCoral
import com.example.appmpazpro3_grupo6.viewmodel.RecuperacionContrasenaViewModel

@Composable
fun RecuperarContrasenaScreen(
    onVolver: () -> Unit,
    modelo: RecuperacionContrasenaViewModel = viewModel()
) {
    var correo by rememberSaveable { mutableStateOf("") }
    var codigo by rememberSaveable { mutableStateOf("") }
    var nueva by remember { mutableStateOf("") }
    var repetida by remember { mutableStateOf("") }
    var errorLocal by remember { mutableStateOf<String?>(null) }
    val procesando by modelo.procesando.collectAsState()
    val solicitado by modelo.solicitado.collectAsState()
    val completado by modelo.completado.collectAsState()
    val errorRemoto by modelo.error.collectAsState()

    MPAZBackground {
        Column(
            modifier = Modifier.fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            MPAZScreenHeader(
                titulo = "Recuperar contraseña",
                subtitulo = "Protege el acceso a tu cuenta",
                onVolverClick = onVolver
            )
            MPAZCard(modifier = Modifier.widthIn(max = 480.dp).fillMaxWidth()) {
                if (completado) {
                    Text("Tu contraseña fue actualizada. Ya puedes iniciar sesión.")
                    Spacer(Modifier.height(16.dp))
                    MPAZButton(texto = "Volver al inicio", onClick = onVolver)
                } else {
                    MPAZTextField(
                        valor = correo,
                        onValorChange = { correo = it; errorLocal = null },
                        etiqueta = "Correo electrónico",
                        tipoTeclado = KeyboardType.Email,
                        enabled = !procesando && !solicitado
                    )
                    Spacer(Modifier.height(16.dp))
                    if (!solicitado) {
                        Text("Recibirás un código de 12 caracteres si el correo tiene una cuenta registrada.")
                        Spacer(Modifier.height(16.dp))
                        MPAZButton(
                            texto = "Solicitar código",
                            enabled = !procesando,
                            onClick = {
                                val valido = Regex("""^[^\s@]+@[^\s@]+\.[^\s@]+$""")
                                    .matches(correo.trim())
                                if (!valido) errorLocal = "Ingresa un correo válido."
                                else modelo.solicitar(correo)
                            }
                        )
                    } else {
                        Text("Si existe la cuenta, revisa tu correo. El código vence en 10 minutos.")
                        Spacer(Modifier.height(16.dp))
                        MPAZTextField(
                            valor = codigo,
                            onValorChange = { codigo = it.uppercase().take(12); errorLocal = null },
                            etiqueta = "Código de recuperación",
                            enabled = !procesando
                        )
                        Spacer(Modifier.height(12.dp))
                        MPAZTextField(
                            valor = nueva,
                            onValorChange = { nueva = it; errorLocal = null },
                            etiqueta = "Nueva contraseña",
                            esContrasena = true,
                            enabled = !procesando
                        )
                        Spacer(Modifier.height(12.dp))
                        MPAZTextField(
                            valor = repetida,
                            onValorChange = { repetida = it; errorLocal = null },
                            etiqueta = "Repetir contraseña",
                            esContrasena = true,
                            enabled = !procesando
                        )
                        Spacer(Modifier.height(18.dp))
                        MPAZButton(
                            texto = "Actualizar contraseña",
                            enabled = !procesando,
                            onClick = {
                                errorLocal = when {
                                    codigo.length != 12 -> "El código debe tener 12 caracteres."
                                    nueva.length !in 8..72 -> "La contraseña debe tener entre 8 y 72 caracteres."
                                    nueva != repetida -> "Las contraseñas no coinciden."
                                    else -> null
                                }
                                if (errorLocal == null) modelo.confirmar(codigo, nueva)
                            }
                        )
                    }
                    if (procesando) {
                        Spacer(Modifier.height(14.dp))
                        CircularProgressIndicator()
                    }
                    val mensaje = errorLocal ?: errorRemoto
                    if (!mensaje.isNullOrBlank()) {
                        Spacer(Modifier.height(12.dp))
                        Text(mensaje, color = MPAZCoral)
                    }
                    Spacer(Modifier.height(14.dp))
                    MPAZSecondaryButton(texto = "Volver al inicio de sesión", onClick = onVolver)
                }
            }
        }
    }
}
