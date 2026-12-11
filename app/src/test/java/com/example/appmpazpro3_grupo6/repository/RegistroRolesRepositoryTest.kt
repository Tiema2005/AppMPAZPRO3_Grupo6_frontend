package com.example.appmpazpro3_grupo6.repository

import com.example.appmpazpro3_grupo6.data.remote.ClienteEstudiantesMPAZ
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.Assert.*
import org.junit.Test

class RegistroRolesRepositoryTest {
    private val cuenta = """{"id":31,"nombre":"Docente","correo":"docente@example.test","curso":"3° Básico","rol":"DOCENTE"}"""
    private fun respuesta(codigo: Int, body: String) = MockResponse().setResponseCode(codigo)
        .addHeader("Content-Type", "application/json").setBody(body)
    @Test fun registroConRolEnviaCodigoEIniciaSesion() = runBlocking {
        val servidor = MockWebServer(); servidor.start()
        try {
            servidor.enqueue(respuesta(201, cuenta)); servidor.enqueue(respuesta(200, cuenta))
            val repo = CuentaRemotaRepository(ClienteEstudiantesMPAZ.crear(servidor.url("/").toString()))
            val codigo = "a".repeat(32)
            assertEquals("DOCENTE", repo.registrarConRol("Docente", "docente@example.test", "Clave1234", "DOCENTE", codigo).rol)
            val solicitud = servidor.takeRequest()
            assertEquals("/api/estudiantes/registro", solicitud.path)
            val json = solicitud.body.readUtf8()
            assertTrue(json.contains("\"rol\":\"DOCENTE\"")); assertTrue(json.contains(codigo))
            assertEquals("/api/estudiantes/login", servidor.takeRequest().path)
        } finally { servidor.shutdown() }
    }
    @Test fun invitacionRechazadaNoIntentaLogin() = runBlocking {
        val servidor = MockWebServer(); servidor.start()
        try {
            servidor.enqueue(respuesta(403, "{}"))
            val repo = CuentaRemotaRepository(ClienteEstudiantesMPAZ.crear(servidor.url("/").toString()))
            try { repo.registrarConRol("Docente", "docente@example.test", "Clave1234", "DOCENTE", "a".repeat(32)); fail("Se esperaba error") }
            catch (e: ErrorCuentaRemota) { assertTrue(e.message.orEmpty().contains("Invitación inválida")) }
            assertEquals(1, servidor.requestCount)
        } finally { servidor.shutdown() }
    }
    @Test fun adminCreaUsuarioSinIniciarOtraSesion() = runBlocking {
        val servidor = MockWebServer(); servidor.start()
        try {
            servidor.enqueue(respuesta(201, cuenta))
            val repo = RolesRepositoryMPAZ(ClienteEstudiantesMPAZ.crear(servidor.url("/").toString()).rolesApi)
            assertEquals("DOCENTE", repo.crearUsuario("Docente", "docente@example.test", "Clave1234", "DOCENTE").rol)
            val solicitud = servidor.takeRequest()
            assertEquals("/api/roles/usuarios", solicitud.path)
            assertTrue(solicitud.body.readUtf8().contains("\"rol\":\"DOCENTE\""))
            assertEquals(1, servidor.requestCount)
        } finally { servidor.shutdown() }
    }
}
