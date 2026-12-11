package com.example.appmpazpro3_grupo6.repository

import com.example.appmpazpro3_grupo6.data.remote.EstudianteRespuestaMPAZ
import com.example.appmpazpro3_grupo6.data.remote.ModificarRolMPAZ
import com.example.appmpazpro3_grupo6.data.remote.ProgresoRemotoMPAZ
import com.example.appmpazpro3_grupo6.data.remote.SesionEstudiantesMPAZ
import com.example.appmpazpro3_grupo6.data.remote.VincularApoderadoMPAZ
import retrofit2.Response
import com.example.appmpazpro3_grupo6.data.remote.CrearInvitacionMPAZ
import com.example.appmpazpro3_grupo6.data.remote.InvitacionRegistroMPAZ
import com.example.appmpazpro3_grupo6.data.remote.RegistroEstudianteMPAZ
import com.example.appmpazpro3_grupo6.data.remote.RolesApiMPAZ

class RolesRepositoryMPAZ(
    private val api: RolesApiMPAZ = SesionEstudiantesMPAZ.cliente.rolesApi
) {

    suspend fun alumnos(): List<EstudianteRespuestaMPAZ> =
        obtener(api.listarAlumnos())

    suspend fun usuarios(): List<EstudianteRespuestaMPAZ> =
        obtener(api.listarUsuarios())

    suspend fun progreso(id: Long): List<ProgresoRemotoMPAZ> =
        obtener(api.progresoAlumno(id))

    suspend fun cambiarRol(id: Long, rol: String): EstudianteRespuestaMPAZ =
        obtener(api.cambiarRol(id, ModificarRolMPAZ(rol)))

    suspend fun vincularApoderado(id: Long, apoderadoId: Long?):
        EstudianteRespuestaMPAZ = obtener(
            api.vincularApoderado(id, VincularApoderadoMPAZ(apoderadoId))
        )

    suspend fun crearInvitacion(correo: String, rol: String): InvitacionRegistroMPAZ =
        obtener(api.crearInvitacion(CrearInvitacionMPAZ(correo.trim().lowercase(), rol)), "El correo ya está registrado.")

    suspend fun crearUsuario(nombre: String, correo: String, contrasena: String, rol: String): EstudianteRespuestaMPAZ =
        obtener(api.crearUsuario(RegistroEstudianteMPAZ(nombre.trim(), correo.trim().lowercase(), contrasena, rol)), "El correo ya está registrado.")

    private fun <T> obtener(respuesta: Response<T>, conflicto: String = "Hay vinculaciones pendientes. Revisa los usuarios asignados."): T {
        if (!respuesta.isSuccessful) {
            val detalle = when (respuesta.code()) {
                401 -> "Tu sesión expiró. Vuelve a iniciar sesión."
                403 -> "No tienes permisos para realizar esta acción."
                404 -> "El servidor aún no dispone de esta función o el registro no existe."
                409 -> conflicto
                else -> "No se pudo completar la operación (${respuesta.code()})."
            }
            throw ErrorCuentaRemota(detalle)
        }
        return respuesta.body() ?: throw ErrorCuentaRemota(
            "El servidor no devolvió la información solicitada."
        )
    }
}
