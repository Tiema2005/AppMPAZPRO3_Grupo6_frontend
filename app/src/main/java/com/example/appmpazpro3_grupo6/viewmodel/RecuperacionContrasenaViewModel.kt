package com.example.appmpazpro3_grupo6.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.appmpazpro3_grupo6.repository.ErrorCuentaRemota
import com.example.appmpazpro3_grupo6.repository.RecuperacionContrasenaRepository
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class RecuperacionContrasenaViewModel(
    private val repositorio: RecuperacionContrasenaRepository = RecuperacionContrasenaRepository()
) : ViewModel() {
    private val _procesando = MutableStateFlow(false)
    val procesando = _procesando.asStateFlow()
    private val _solicitado = MutableStateFlow(false)
    val solicitado = _solicitado.asStateFlow()
    private val _completado = MutableStateFlow(false)
    val completado = _completado.asStateFlow()
    private val _error = MutableStateFlow<String?>(null)
    val error = _error.asStateFlow()

    fun solicitar(correo: String) {
        if (_procesando.value) return
        _procesando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                repositorio.solicitar(correo)
                _solicitado.value = true
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: ErrorCuentaRemota) {
                _error.value = ex.message
            } catch (ex: Exception) {
                _error.value = "No se pudo establecer conexión con el servidor."
            } finally {
                _procesando.value = false
            }
        }
    }

    fun confirmar(codigo: String, nuevaContrasena: String) {
        if (_procesando.value) return
        _procesando.value = true
        _error.value = null
        viewModelScope.launch {
            try {
                repositorio.confirmar(codigo, nuevaContrasena)
                _completado.value = true
            } catch (ex: CancellationException) {
                throw ex
            } catch (ex: ErrorCuentaRemota) {
                _error.value = ex.message
            } catch (ex: Exception) {
                _error.value = "No se pudo establecer conexión con el servidor."
            } finally {
                _procesando.value = false
            }
        }
    }
}
