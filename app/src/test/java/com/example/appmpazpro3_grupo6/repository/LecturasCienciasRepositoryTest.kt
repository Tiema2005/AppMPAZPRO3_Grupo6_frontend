package com.example.appmpazpro3_grupo6.repository

import com.example.appmpazpro3_grupo6.data.remote.WikipediaApi
import com.example.appmpazpro3_grupo6.data.remote.WikipediaPagina
import com.example.appmpazpro3_grupo6.data.remote.WikipediaRespuesta
import io.mockk.coEvery
import io.mockk.mockk
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test

class LecturasCienciasRepositoryTest {

    private val api = mockk<WikipediaApi>()
    private val repositorio = LecturasCienciasRepository(api)

    @Test
    fun obtieneTituloYDescripcionDesdeWikipedia() = runBlocking {
        coEvery {
            api.buscarPaginas("Fotosíntesis", 10)
        } returns WikipediaRespuesta(
            pages = listOf(
                WikipediaPagina(
                    key = "Fotosíntesis",
                    title = "Fotosíntesis",
                    description = "Proceso de transformación de energía luminosa"
                )
            )
        )

        val lectura = repositorio.obtenerLectura("Fotosíntesis")

        assertNotNull(lectura)
        assertEquals("Fotosíntesis", lectura?.titulo)
        assertEquals(
            "Proceso de transformación de energía luminosa",
            lectura?.descripcion
        )
        assertEquals(
            "https://es.wikipedia.org/wiki/Fotos%C3%ADntesis",
            lectura?.urlFuente
        )
    }

    @Test
    fun conservaEnlaceCuandoWikipediaNoEncuentraArticulo() = runBlocking {
        coEvery {
            api.buscarPaginas("Tema inexistente", 10)
        } returns WikipediaRespuesta(pages = emptyList())

        val lectura = repositorio.obtenerLectura("Tema_inexistente")

        assertNotNull(lectura)
        assertEquals("Tema inexistente", lectura?.titulo)
        assertNull(lectura?.descripcion)
        assertEquals(
            "https://es.wikipedia.org/wiki/Tema_inexistente",
            lectura?.urlFuente
        )
    }

    @Test
    fun conservaLecturaAlternativaSiFallaLaConexion() = runBlocking {
        coEvery {
            api.buscarPaginas("Fotosíntesis", 10)
        } throws java.io.IOException("Sin conexión")

        val lectura = repositorio.obtenerLectura("Fotosíntesis")

        assertNotNull(lectura)
        assertEquals("Fotosíntesis", lectura?.titulo)
        assertNull(lectura?.descripcion)
    }
}