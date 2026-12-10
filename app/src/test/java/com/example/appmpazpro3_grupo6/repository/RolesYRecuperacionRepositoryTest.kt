package com.example.appmpazpro3_grupo6.repository

import com.example.appmpazpro3_grupo6.data.remote.ClienteEstudiantesMPAZ
import kotlinx.coroutines.runBlocking
import okhttp3.mockwebserver.MockResponse
import okhttp3.mockwebserver.MockWebServer
import org.junit.*
import org.junit.Assert.*
import java.util.concurrent.TimeUnit

class RolesYRecuperacionRepositoryTest {
    private lateinit var server: MockWebServer
    private lateinit var roles: RolesRepositoryMPAZ
    private lateinit var recuperacion: RecuperacionContrasenaRepository
    private lateinit var cuenta: CuentaRemotaRepository
    private val alumno = """{"id":19,"nombre":"Prueba","correo":"prueba@example.test","curso":"3 Basico","rol":"ESTUDIANTE"}"""

    @Before fun preparar() {
        server = MockWebServer()
        server.start()
        val cliente = ClienteEstudiantesMPAZ.crear(server.url("/").toString())
        roles = RolesRepositoryMPAZ(cliente.rolesApi)
        recuperacion = RecuperacionContrasenaRepository(cliente.api)
        cuenta = CuentaRemotaRepository(cliente)
    }
    @After fun limpiar() { server.shutdown() }
    private fun responder(codigo: Int, cuerpo: String? = null) {
        val r = MockResponse().setResponseCode(codigo)
        if (cuerpo != null) r.addHeader("Content-Type", "application/json").setBody(cuerpo)
        server.enqueue(r)
    }
    private fun solicitud(ruta: String, metodo: String): String {
        val r = requireNotNull(server.takeRequest(3, TimeUnit.SECONDS))
        assertEquals(ruta, r.path)
        assertEquals(metodo, r.method)
        return r.body.readUtf8()
    }
    private suspend fun error(mensaje: String, accion: suspend () -> Unit) {
        val e = runCatching { accion() }.exceptionOrNull()
        assertTrue(e is ErrorCuentaRemota)
        assertEquals(mensaje, e?.message)
    }
    @Test fun rolesConsultasYMutaciones() = runBlocking {
        responder(200, "[$alumno]")
        assertEquals(19L, roles.alumnos().single().id)
        solicitud("/api/roles/alumnos", "GET")
        responder(200, "[$alumno]")
        assertEquals("ESTUDIANTE", roles.usuarios().single().rol)
        solicitud("/api/roles/usuarios", "GET")
        responder(200, """[{"id":1,"asignatura":"Matematica","ejerciciosRespondidos":2,"respuestasCorrectas":1,"porcentajeAcierto":50.0}]""")
        assertEquals(1, roles.progreso(19).single().respuestasCorrectas)
        solicitud("/api/roles/alumnos/19/progreso", "GET")
        responder(200, alumno.replace("ESTUDIANTE", "DOCENTE"))
        assertEquals("DOCENTE", roles.cambiarRol(19, "DOCENTE").rol)
        assertTrue(solicitud("/api/roles/usuarios/19/rol", "PUT").contains("DOCENTE"))
        responder(200, alumno)
        assertEquals(19L, roles.vincularApoderado(19, 18).id)
        assertTrue(solicitud("/api/roles/alumnos/19/apoderado", "PUT").contains("18"))
        responder(200, alumno)
        assertEquals(19L, roles.vincularApoderado(19, null).id)
        solicitud("/api/roles/alumnos/19/apoderado", "PUT")
        Unit
    }
    @Test fun rolesTraducenErroresYRechazanCuerpoVacio() = runBlocking {
        val casos = mapOf(
            401 to "Tu sesión expiró. Vuelve a iniciar sesión.",
            403 to "No tienes permisos para realizar esta acción.",
            404 to "El servidor aún no dispone de esta función o el registro no existe.",
            409 to "Hay vinculaciones pendientes. Revisa los usuarios asignados.",
            500 to "No se pudo completar la operación (500)."
        )
        for ((codigo, mensaje) in casos) {
            responder(codigo)
            error(mensaje) { roles.usuarios() }
        }
        responder(204)
        error("El servidor no devolvió la información solicitada.") { roles.alumnos() }
    }
    @Test fun recuperacionNormalizaDatosYRespetaContrasena() = runBlocking {
        responder(202)
        recuperacion.solicitar("  PRUEBA@EXAMPLE.TEST  ")
        assertTrue(solicitud("/api/estudiantes/recuperacion/solicitar", "POST").contains("prueba@example.test"))
        responder(204)
        recuperacion.confirmar(" abcd2345efgh ", "NuevaClave123!")
        val body = solicitud("/api/estudiantes/recuperacion/confirmar", "POST")
        assertTrue(body.contains("ABCD2345EFGH"))
        assertTrue(body.contains("NuevaClave123!"))
    }
    @Test fun recuperacionTraduceErroresHttp() = runBlocking {
        for ((codigo, mensaje) in mapOf(
            400 to "Revisa el correo electrónico.",
            429 to "Demasiadas solicitudes. Espera un minuto e inténtalo nuevamente.",
            503 to "El envío de correos aún no está configurado en el servidor.",
            500 to "No se pudo solicitar el código. Código 500."
        )) {
            responder(codigo)
            error(mensaje) { recuperacion.solicitar("prueba@example.test") }
        }
        for ((codigo, mensaje) in mapOf(
            400 to "El código es incorrecto, venció o la contraseña no es válida.",
            429 to "Demasiados intentos. Espera un minuto e inténtalo nuevamente.",
            500 to "No se pudo cambiar la contraseña. Código 500."
        )) {
            responder(codigo)
            error(mensaje) { recuperacion.confirmar("ABCD2345EFGH", "NuevaClave123!") }
        }
    }
    @Test fun actualizarPerfilNormalizaNombreYConservaRol() = runBlocking {
        responder(200, alumno.replace("ESTUDIANTE", "APODERADO"))
        assertEquals("APODERADO", cuenta.actualizarPerfil("  Prueba  ").rol)
        assertEquals("""{"nombre":"Prueba"}""", solicitud("/api/estudiantes/perfil", "PUT"))
    }
    @Test fun actualizarPerfilTraduceErrores() = runBlocking {
        for ((codigo, mensaje) in mapOf(
            400 to "Revisa el nombre ingresado.",
            401 to "Tu sesión expiró. Inicia sesión nuevamente.",
            500 to "No se pudo actualizar el perfil. Código 500."
        )) {
            responder(codigo)
            error(mensaje) { cuenta.actualizarPerfil("Prueba") }
        }
        responder(204)
        error("El servidor no devolvió el perfil actualizado.") { cuenta.actualizarPerfil("Prueba") }
    }
}
