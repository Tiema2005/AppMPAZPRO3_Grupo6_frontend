package com.example.appmpazpro3_grupo6.viewmodel

import com.example.appmpazpro3_grupo6.data.remote.EstudianteRespuestaMPAZ
import com.example.appmpazpro3_grupo6.data.remote.ProgresoRemotoMPAZ
import com.example.appmpazpro3_grupo6.repository.*
import io.mockk.*
import kotlinx.coroutines.*
import kotlinx.coroutines.test.*
import org.junit.*
import org.junit.Assert.*
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(sdk = [33])
class RolesYRecuperacionViewModelTest {
    private lateinit var dispatcher: TestDispatcher
    private lateinit var repoRoles: RolesRepositoryMPAZ
    private lateinit var repoRecuperacion: RecuperacionContrasenaRepository
    private val alumno = EstudianteRespuestaMPAZ(19, "Prueba", "prueba@example.test", "3 Basico", "ESTUDIANTE")
    @Before fun preparar() {
        dispatcher = StandardTestDispatcher()
        Dispatchers.setMain(dispatcher)
        repoRoles = mockk()
        repoRecuperacion = mockk()
    }
    @After fun limpiar() { Dispatchers.resetMain() }

    @Test fun administradorCargaUsuariosYAlumnoSeleccionado() = runTest(dispatcher) {
        coEvery { repoRoles.alumnos() } returns listOf(alumno)
        coEvery { repoRoles.usuarios() } returns listOf(alumno)
        val dato = ProgresoRemotoMPAZ(1, "Matematica", 2, 1, 50.0)
        coEvery { repoRoles.progreso(19) } returns listOf(dato)
        val vm = RolesViewModel(repoRoles)
        vm.cargar("ADMINISTRADOR")
        advanceUntilIdle()
        assertEquals(listOf(alumno), vm.alumnos.value)
        assertEquals(listOf(alumno), vm.usuarios.value)
        vm.consultarProgreso(19)
        advanceUntilIdle()
        assertEquals(19L, vm.alumnoSeleccionado.value)
        assertEquals(listOf(dato), vm.progreso.value)
        assertFalse(vm.cargando.value)
        assertNull(vm.error.value)
    }
    @Test fun progresoDeVariosAlumnosSeConservaYSeOcultaPorSeparado() = runTest(dispatcher) {
        val otro = alumno.copy(id = 20)
        val dato = ProgresoRemotoMPAZ(1, "Matematica", 2, 1, 50.0)
        coEvery { repoRoles.alumnos() } returns listOf(alumno, otro)
        coEvery { repoRoles.progreso(19) } returns listOf(dato)
        coEvery { repoRoles.progreso(20) } returns emptyList()
        val vm = RolesViewModel(repoRoles)
        vm.cargar("DOCENTE")
        advanceUntilIdle()
        vm.consultarProgreso(19)
        advanceUntilIdle()
        vm.consultarProgreso(20)
        advanceUntilIdle()
        assertEquals(mapOf(19L to listOf(dato), 20L to emptyList()), vm.progresosPorAlumno.value)
        vm.ocultarProgreso(19)
        assertEquals(setOf(20L), vm.progresosPorAlumno.value.keys)
        vm.cargar("DOCENTE")
        advanceUntilIdle()
        assertTrue(vm.progresosPorAlumno.value.isEmpty())
    }

    @Test fun errorDeOtroAlumnoNoReemplazaProgresoAnterior() = runTest(dispatcher) {
        val dato = ProgresoRemotoMPAZ(1, "Matematica", 2, 1, 50.0)
        coEvery { repoRoles.progreso(19) } returns listOf(dato)
        coEvery { repoRoles.progreso(20) } throws ErrorCuentaRemota("Sin permisos")
        val vm = RolesViewModel(repoRoles)
        vm.consultarProgreso(19)
        advanceUntilIdle()
        vm.consultarProgreso(20)
        advanceUntilIdle()
        assertEquals(mapOf(19L to listOf(dato)), vm.progresosPorAlumno.value)
        assertEquals("Sin permisos", vm.error.value)
    }

    @Test fun docenteNoSolicitaUsuariosAdministrativos() = runTest(dispatcher) {
        coEvery { repoRoles.alumnos() } returns listOf(alumno)
        val vm = RolesViewModel(repoRoles)
        vm.cargar("DOCENTE")
        advanceUntilIdle()
        assertEquals(listOf(alumno), vm.alumnos.value)
        assertTrue(vm.usuarios.value.isEmpty())
        coVerify(exactly = 0) { repoRoles.usuarios() }
    }
    @Test fun cambiarRolYVincularActualizanEstado() = runTest(dispatcher) {
        coEvery { repoRoles.alumnos() } returns listOf(alumno)
        coEvery { repoRoles.usuarios() } returns listOf(alumno.copy(rol = "DOCENTE"))
        coEvery { repoRoles.cambiarRol(19, "DOCENTE") } returns alumno.copy(rol = "DOCENTE")
        coEvery { repoRoles.vincularApoderado(19, 18) } returns alumno
        coEvery { repoRoles.vincularApoderado(19, null) } returns alumno
        val vm = RolesViewModel(repoRoles)
        vm.cambiarRol(19, "DOCENTE")
        advanceUntilIdle()
        assertEquals("Rol actualizado correctamente.", vm.mensaje.value)
        assertEquals("DOCENTE", vm.usuarios.value.single().rol)
        vm.vincularApoderado(19, 18)
        advanceUntilIdle()
        assertEquals("Apoderado vinculado correctamente.", vm.mensaje.value)
        vm.vincularApoderado(19, null)
        advanceUntilIdle()
        assertEquals("Apoderado desvinculado.", vm.mensaje.value)
        coVerify { repoRoles.vincularApoderado(19, null) }
        assertFalse(vm.cargando.value)
    }
    @Test fun rolesEvitanDuplicacionMientrasCargaYPublicanError() = runTest(dispatcher) {
        val pendiente = CompletableDeferred<List<EstudianteRespuestaMPAZ>>()
        coEvery { repoRoles.alumnos() } coAnswers { pendiente.await() }
        val vm = RolesViewModel(repoRoles)
        vm.cargar("DOCENTE")
        runCurrent()
        assertTrue(vm.cargando.value)
        vm.consultarProgreso(19)
        pendiente.completeExceptionally(ErrorCuentaRemota("Sin permisos"))
        advanceUntilIdle()
        coVerify(exactly = 0) { repoRoles.progreso(any()) }
        assertEquals("Sin permisos", vm.error.value)
        assertFalse(vm.cargando.value)
        coEvery { repoRoles.alumnos() } throws IllegalStateException()
        vm.cargar("DOCENTE")
        advanceUntilIdle()
        assertEquals("No fue posible consultar el servidor.", vm.error.value)
    }
    @Test fun recuperacionSolicitaYConfirmaSinDuplicar() = runTest(dispatcher) {
        val pendiente = CompletableDeferred<Unit>()
        coEvery { repoRecuperacion.solicitar(any()) } coAnswers { pendiente.await() }
        coEvery { repoRecuperacion.confirmar(any(), any()) } returns Unit
        val vm = RecuperacionContrasenaViewModel(repoRecuperacion)
        vm.solicitar("prueba@example.test")
        vm.solicitar("otro@example.test")
        vm.confirmar("ABCD2345EFGH", "ClaveNueva123")
        runCurrent()
        assertTrue(vm.procesando.value)
        pendiente.complete(Unit)
        advanceUntilIdle()
        assertTrue(vm.solicitado.value)
        assertFalse(vm.procesando.value)
        coVerify(exactly = 1) { repoRecuperacion.solicitar(any()) }
        coVerify(exactly = 0) { repoRecuperacion.confirmar(any(), any()) }
        vm.confirmar("ABCD2345EFGH", "ClaveNueva123")
        advanceUntilIdle()
        assertTrue(vm.completado.value)
        assertNull(vm.error.value)
        coVerify(exactly = 1) { repoRecuperacion.confirmar("ABCD2345EFGH", "ClaveNueva123") }
    }
    @Test fun recuperacionMuestraErroresYPermiteReintentar() = runTest(dispatcher) {
        coEvery { repoRecuperacion.solicitar(any()) } throws ErrorCuentaRemota("Correo invalido")
        coEvery { repoRecuperacion.confirmar(any(), any()) } throws java.io.IOException()
        val vm = RecuperacionContrasenaViewModel(repoRecuperacion)
        vm.solicitar("mal")
        advanceUntilIdle()
        assertEquals("Correo invalido", vm.error.value)
        assertFalse(vm.solicitado.value)
        vm.confirmar("ABCD2345EFGH", "ClaveNueva123")
        advanceUntilIdle()
        assertEquals("No se pudo establecer conexión con el servidor.", vm.error.value)
        assertFalse(vm.completado.value)
        assertFalse(vm.procesando.value)
        coEvery { repoRecuperacion.solicitar(any()) } throws java.io.IOException()
        vm.solicitar("prueba@example.test")
        advanceUntilIdle()
        assertEquals("No se pudo establecer conexión con el servidor.", vm.error.value)
        coEvery { repoRecuperacion.confirmar(any(), any()) } throws ErrorCuentaRemota("Codigo vencido")
        vm.confirmar("ABCD2345EFGH", "ClaveNueva123")
        advanceUntilIdle()
        assertEquals("Codigo vencido", vm.error.value)
        coEvery { repoRecuperacion.confirmar(any(), any()) } returns Unit
        vm.confirmar("ABCD2345EFGH", "ClaveNueva123")
        advanceUntilIdle()
        assertTrue(vm.completado.value)
        assertNull(vm.error.value)
    }
}
