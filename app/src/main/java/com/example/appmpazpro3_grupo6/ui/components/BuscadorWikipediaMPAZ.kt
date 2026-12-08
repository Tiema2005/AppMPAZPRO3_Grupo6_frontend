package com.example.appmpazpro3_grupo6.ui.components

import android.net.Uri
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.appmpazpro3_grupo6.data.remote.WikipediaApi
import com.example.appmpazpro3_grupo6.data.remote.WikipediaPagina
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

@Composable
fun BuscadorWikipediaMPAZ(
    modifier: Modifier = Modifier
) {
    var consulta by rememberSaveable { mutableStateOf("") }
    var cargando by remember { mutableStateOf(false) }
    var mensaje by remember { mutableStateOf<String?>(null) }
    var resultados by remember {
        mutableStateOf<List<WikipediaPagina>>(emptyList())
    }

    val scope = rememberCoroutineScope()
    val uriHandler = LocalUriHandler.current

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        HorizontalDivider()

        Text(
            text = "Explorar Wikipedia",
            fontWeight = FontWeight.Bold
        )

        Text(
            text = "Busca temas para aprender más sobre tus asignaturas."
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = consulta,
                onValueChange = { consulta = it },
                label = { Text("Tema de estudio") },
                singleLine = true,
                modifier = Modifier.weight(1f)
            )

            Button(
                enabled = consulta.isNotBlank() && !cargando,
                onClick = {
                    val termino = consulta.trim()

                    scope.launch {
                        cargando = true
                        mensaje = null
                        resultados = emptyList()

                        try {
                            val respuesta = WikipediaApi.servicio
                                .buscarPaginas(
                                    consulta = termino,
                                    limite = 5
                                )

                            resultados = respuesta.pages.orEmpty()

                            if (resultados.isEmpty()) {
                                mensaje = "No encontramos resultados para este tema."
                            }
                        } catch (error: CancellationException) {
                            throw error
                        } catch (error: Exception) {
                            mensaje = "No pudimos consultar Wikipedia. Revisa tu conexión e inténtalo nuevamente."
                        } finally {
                            cargando = false
                        }
                    }
                }
            ) {
                Text("Buscar")
            }
        }

        if (cargando) {
            CircularProgressIndicator()
            Text("Buscando artículos...")
        }

        mensaje?.let { texto ->
            Text(texto)
        }

        resultados.forEach { pagina ->
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = pagina.title,
                    fontWeight = FontWeight.SemiBold
                )

                if (!pagina.description.isNullOrBlank()) {
                    Text(pagina.description)
                }

                TextButton(
                    onClick = {
                        val ruta = Uri.encode(
                            pagina.key.replace(' ', '_')
                        )
                        uriHandler.openUri(
                            "https://es.wikipedia.org/wiki/$ruta"
                        )
                    }
                ) {
                    Text("Leer artículo en Wikipedia")
                }

                HorizontalDivider()
            }
        }
    }
}