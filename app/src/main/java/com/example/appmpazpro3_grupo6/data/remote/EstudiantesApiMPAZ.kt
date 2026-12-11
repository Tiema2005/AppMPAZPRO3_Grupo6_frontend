package com.example.appmpazpro3_grupo6.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT

data class RegistroEstudianteMPAZ(
    val nombre: String,
    val correo: String,
    val contrasena: String,
    val rol: String? = null,
    val codigoInvitacion: String? = null
)

data class ActualizarPerfilMPAZ(val nombre: String)

data class SolicitudRecuperacionMPAZ(val correo: String)

data class ConfirmacionRecuperacionMPAZ(
    val codigo: String,
    val nuevaContrasena: String
)

data class LoginEstudianteMPAZ(
    val correo: String,
    val contrasena: String
)

data class EstudianteRespuestaMPAZ(
    val id: Long,
    val nombre: String,
    val correo: String,
    val curso: String,
    val rol: String? = null
)

interface EstudiantesApiMPAZ {

    @POST("api/estudiantes/registro")
    suspend fun registrar(
        @Body datos: RegistroEstudianteMPAZ
    ): Response<EstudianteRespuestaMPAZ>

    @POST("api/estudiantes/login")
    suspend fun iniciarSesion(
        @Body datos: LoginEstudianteMPAZ
    ): Response<EstudianteRespuestaMPAZ>

    @GET("api/estudiantes/perfil")
    suspend fun obtenerPerfil(): Response<EstudianteRespuestaMPAZ>

    @PUT("api/estudiantes/perfil")
    suspend fun actualizarPerfil(
        @Body datos: ActualizarPerfilMPAZ
    ): Response<EstudianteRespuestaMPAZ>

    @POST("api/estudiantes/recuperacion/solicitar")
    suspend fun solicitarRecuperacion(
        @Body datos: SolicitudRecuperacionMPAZ
    ): Response<Unit>

    @POST("api/estudiantes/recuperacion/confirmar")
    suspend fun confirmarRecuperacion(
        @Body datos: ConfirmacionRecuperacionMPAZ
    ): Response<Unit>

    @POST("api/estudiantes/logout")
    suspend fun cerrarSesion(): Response<Unit>
}
