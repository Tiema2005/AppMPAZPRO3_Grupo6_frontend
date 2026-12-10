package com.example.appmpazpro3_grupo6.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmpazpro3_grupo6.data.remote.EstudianteRespuestaMPAZ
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
    private val _alumnoSeleccionado = MutableStateFlow<Long?>(null)
    val alumnoSeleccionado = _alumnoSeleccionado.asStateFlow()
    private val _cargando = MutableStateFlow(false)
    val cargando = _cargando.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()
    private val _mensaje = MutableStateFlow<String?>(null)
    val mensaje = _mensaje.asStateFlow()

    fun cargar(rol: String) = ejecutar {
        _alumnos.value = repo.alumnos()
        _usuarios.value = if (rol == "ADMINISTRADOR") repo.usuarios() else emptyList()
    }

    fun consultarProgreso(id: Long) = ejecutar {
        _alumnoSeleccionado.value = id
        _progreso.value = repo.progreso(id)
    }

    fun cambiarRol(id: Long, rol: String) = ejecutar {
        repo.cambiarRol(id, rol)
        _mensaje.value = "Rol actualizado correctamente."
        _usuarios.value = repo.usuarios()
        _alumnos.value = repo.alumnos()
    }

    fun vincularApoderado(alumnoId: Long, apoderadoId: Long?) = ejecutar {
        repo.vincularApoderado(alumnoId, apoderadoId)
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
