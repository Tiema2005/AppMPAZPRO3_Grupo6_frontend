package com.example.appmpazpro3_grupo6.repository

import com.example.appmpazpro3_grupo6.data.remote.ConfirmacionRecuperacionMPAZ
import com.example.appmpazpro3_grupo6.data.remote.SolicitudRecuperacionMPAZ
import com.example.appmpazpro3_grupo6.data.remote.SesionEstudiantesMPAZ

class RecuperacionContrasenaRepository {

    private val api = SesionEstudiantesMPAZ.cliente.api

    suspend fun solicitar(correo: String) {
        val respuesta = api.solicitarRecuperacion(
            SolicitudRecuperacionMPAZ(correo.trim().lowercase())
        )
        if (!respuesta.isSuccessful) {
            throw ErrorCuentaRemota(
                when (respuesta.code()) {
                    400 -> "Revisa el correo electrónico."
                    503 -> "El envío de correos aún no está configurado en el servidor."
                    else -> "No se pudo solicitar el código. Código ${respuesta.code()}."
                }
            )
        }
    }

    suspend fun confirmar(codigo: String, nuevaContrasena: String) {
        val respuesta = api.confirmarRecuperacion(
            ConfirmacionRecuperacionMPAZ(codigo.trim().uppercase(), nuevaContrasena)
        )
        if (!respuesta.isSuccessful) {
            throw ErrorCuentaRemota(
                when (respuesta.code()) {
                    400 -> "El código es incorrecto, venció o la contraseña no es válida."
                    else -> "No se pudo cambiar la contraseña. Código ${respuesta.code()}."
                }
            )
        }
    }
}
