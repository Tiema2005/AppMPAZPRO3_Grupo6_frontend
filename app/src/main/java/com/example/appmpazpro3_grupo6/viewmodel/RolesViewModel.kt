package com.example.appmpazpro3_grupo6.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmpazpro3_grupo6.data.remote.EstudianteRespuestaMPAZ
import com.example.appmpazpro3_grupo6.data.remote.InvitacionRegistroMPAZ
import com.example.appmpazpro3_grupo6.data.remote.ProgresoRemotoMPAZ
import com.example.appmpazpro3_grupo6.repository.RolesRepositoryMPAZ
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RolesViewModel(
    private val repo: RolesRepositoryMPAZ = RolesRepositoryMPAZ()
) : ViewModel() {
    private val _alumnos = MutableStateFlow<List<EstudianteRespuestaMPAZ>>(emptyList())
    val alumnos = _alumnos.asStateFlow()
    private val _usuarios = MutableStateFlow<List<EstudianteRespuestaMPAZ>>(emptyList())
    val usuarios = _usuarios.asStateFlow()
    private val _progreso = MutableStateFlow<List<ProgresoRemotoMPAZ>>(emptyList())
    val progreso = _progreso.asStateFlow()
    private val _progresosPorAlumno = MutableStateFlow<Map<Long, List<ProgresoRemotoMPAZ>>>(emptyMap())
    val progresosPorAlumno = _progresosPorAlumno.asStateFlow()
    private val _alumnoSeleccionado = MutableStateFlow<Long?>(null)
    val alumnoSeleccionado = _alumnoSeleccionado.asStateFlow()
    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    private val _invitacion = MutableStateFlow<InvitacionRegistroMPAZ?>(null)
    val invitacion = _invitacion.asStateFlow()
    fun limpiarInvitacion() { _invitacion.value = null }
    fun generarInvitacion(correo: String, rol: String) = ejecutar {
        _invitacion.value = null
        _invitacion.value = repo.crearInvitacion(correo, rol)
    }
    fun crearUsuario(nombre: String, correo: String, contrasena: String, rol: String) = ejecutar {
        repo.crearUsuario(nombre, correo, contrasena, rol)
        _mensaje.value = "Usuario creado correctamente."
        _usuarios.value = repo.usuarios()
        _alumnos.value = repo.alumnos()
    }

    private fun limpiarProgresos() {
        _progresosPorAlumno.value = emptyMap()
        _progreso.value = emptyList()
        _alumnoSeleccionado.value = null
    }

    fun cargar(rol: String) = ejecutar {
        limpiarInvitacion()
        limpiarProgresos()
        _alumnos.value = emptyList()
        _usuarios.value = emptyList()
        _alumnos.value = repo.alumnos()
        _usuarios.value = if (rol == "ADMINISTRADOR") repo.usuarios() else emptyList()
    }

    fun consultarProgreso(id: Long) = ejecutar {
        val resultado = repo.progreso(id)
        _alumnoSeleccionado.value = id
        _progreso.value = resultado
        _progresosPorAlumno.value = _progresosPorAlumno.value + (id to resultado)
    }

    fun ocultarProgreso(id: Long) {
        _progresosPorAlumno.value = _progresosPorAlumno.value - id
        if (_alumnoSeleccionado.value == id) {
            _alumnoSeleccionado.value = null
            _progreso.value = emptyList()
        }
    }

    fun cambiarRol(id: Long, rol: String) = ejecutar {
        repo.cambiarRol(id, rol)
        limpiarProgresos()
        _mensaje.value = "Rol actualizado correctamente."
        _usuarios.value = repo.usuarios()
        _alumnos.value = repo.alumnos()
    }

    fun vincularApoderado(alumnoId: Long, apoderadoId: Long?) = ejecutar {
        repo.vincularApoderado(alumnoId, apoderadoId)
        ocultarProgreso(alumnoId)
        _mensaje.value = if (apoderadoId == null) {
            "Apoderado desvinculado."
        } else {
            "Apoderado vinculado correctamente."
        }
        _alumnos.value = repo.alumnos()
    }

    private fun ejecutar(accion: suspend () -> Unit) {
        if (_cargando.value) return
        viewModelScope.launch {
            _cargando.value = true
            _error.value = null
            _mensaje.value = null
            try {
                accion()
            } catch (e: CancellationException) {
                throw e
            } catch (e: Exception) {
                _error.value = e.message ?: "No fue posible consultar el servidor."
            } finally {
                _cargando.value = false
            }
        }
    }
}
