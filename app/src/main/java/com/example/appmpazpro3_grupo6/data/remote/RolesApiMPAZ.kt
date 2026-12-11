package com.example.appmpazpro3_grupo6.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.PUT
import retrofit2.http.POST
import retrofit2.http.Path

data class ModificarRolMPAZ(val rol: String)
data class VincularApoderadoMPAZ(val apoderadoId: Long?)

data class CrearInvitacionMPAZ(val correo: String, val rol: String)
data class InvitacionRegistroMPAZ(val codigo: String, val correo: String, val rol: String, val venceEn: String)

interface RolesApiMPAZ {
    @POST("api/roles/invitaciones")
    suspend fun crearInvitacion(@Body datos: CrearInvitacionMPAZ): Response<InvitacionRegistroMPAZ>

    @POST("api/roles/usuarios")
    suspend fun crearUsuario(@Body datos: RegistroEstudianteMPAZ): Response<EstudianteRespuestaMPAZ>

    @GET("api/roles/usuarios")
    suspend fun listarUsuarios(): Response<List<EstudianteRespuestaMPAZ>>

    @GET("api/roles/alumnos")
    suspend fun listarAlumnos(): Response<List<EstudianteRespuestaMPAZ>>

    @GET("api/roles/alumnos/{id}/progreso")
    suspend fun progresoAlumno(@Path("id") id: Long):
        Response<List<ProgresoRemotoMPAZ>>

    @PUT("api/roles/usuarios/{id}/rol")
    suspend fun cambiarRol(
        @Path("id") id: Long,
        @Body datos: ModificarRolMPAZ
    ): Response<EstudianteRespuestaMPAZ>

    @PUT("api/roles/alumnos/{id}/apoderado")
    suspend fun vincularApoderado(
        @Path("id") id: Long,
        @Body datos: VincularApoderadoMPAZ
    ): Response<EstudianteRespuestaMPAZ>
}
