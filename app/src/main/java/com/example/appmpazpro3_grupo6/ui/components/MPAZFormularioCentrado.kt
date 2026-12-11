package com.example.appmpazpro3_grupo6.ui.components

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.appmpazpro3_grupo6.ui.theme.MPAZCoral
import com.example.appmpazpro3_grupo6.ui.theme.MPAZTexto
import com.example.appmpazpro3_grupo6.ui.theme.MPAZTextoSecundario

/** Centra el formulario si cabe y permite desplazarlo cuando el teclado reduce el espacio. */
@Composable
fun MPAZFormularioCentrado(
    titulo: String,
    subtitulo: String,
    onVolver: () -> Unit,
    contenido: @Composable ColumnScope.() -> Unit
) {
    MPAZBackground {
        BoxWithConstraints(Modifier.fillMaxSize().safeDrawingPadding().imePadding()) {
            val alturaDisponible = maxHeight
            Column(
                modifier = Modifier.fillMaxWidth().verticalScroll(rememberScrollState())
                    .heightIn(min = alturaDisponible).padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(16.dp, Alignment.CenterVertically)
            ) {
                Row(
                    Modifier.widthIn(max = 480.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    TextButton(onClick = onVolver, modifier = Modifier.width(48.dp), contentPadding = PaddingValues(0.dp)) {
                        Text("←", fontSize = 24.sp, color = MPAZCoral)
                    }
                    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(titulo, fontSize = 27.sp, fontWeight = FontWeight.Black,
                            color = MPAZTexto, textAlign = TextAlign.Center)
                        Text(subtitulo, fontSize = 15.sp, color = MPAZTextoSecundario,
                            textAlign = TextAlign.Center)
                    }
                    Spacer(Modifier.width(48.dp))
                }
                contenido()
            }
        }
    }
}
