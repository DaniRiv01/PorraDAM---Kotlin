package com.example.porra_dam_android.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.porra_dam_android.model.DatosPrueba
import com.example.porra_dam_android.model.FiltroJornada
import com.example.porra_dam_android.model.Partido

class JornadaViewModel(application: Application) : AndroidViewModel(application) {

    val partidos = mutableStateListOf<Partido>()

    var filtro by mutableStateOf(FiltroJornada.TODOS)
        private set

    var busqueda by mutableStateOf("")
        private set

    var partidoEditando by mutableStateOf<Partido?>(null)
        private set

    val visibles: List<Partido>
        get() = partidos.filter { partido ->
            val cumpleFiltro = when (filtro) {
                FiltroJornada.TODOS -> true
                FiltroJornada.CON_PRONOSTICO -> partido.tienePronostico
                FiltroJornada.PENDIENTES -> !partido.tienePronostico
            }
            val cumpleBusqueda = busqueda.isBlank() ||
                partido.equipoLocal.contains(busqueda, ignoreCase = true) ||
                partido.equipoVisitante.contains(busqueda, ignoreCase = true)
            cumpleFiltro && cumpleBusqueda
        }

    init {
        DatosPrueba.cargarDatos(application)
        cargar(DatosPrueba.partidos)
    }

    fun cargar(lista: List<Partido>) {
        if (partidos.isEmpty()) {
            partidos.addAll(lista)
        }
    }

    fun cambiarFiltro(nuevo: FiltroJornada) {
        filtro = nuevo
    }

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    fun actualizarPronostico(partidoId: Int, golesLocal: Int?, golesVisitante: Int?) {
        val index = partidos.indexOfFirst { it.id == partidoId }
        if (index != -1) {
            val actual = partidos[index]
            partidos[index] = actual.copy(
                pronosticoLocal = golesLocal,
                pronosticoVisitante = golesVisitante
            )
        }
    }

    fun limpiarPronostico(partidoId: Int) {
        actualizarPronostico(partidoId, null, null)
    }

    fun iniciarEdicion(partido: Partido) {
        partidoEditando = partido
    }

    fun cancelarEdicion() {
        partidoEditando = null
    }

    fun guardarPartido(equipoLocal: String, equipoVisitante: String, pronosticoLocal: Int?, pronosticoVisitante: Int?) {
        val editando = partidoEditando
        if (editando != null && editando.id != 0) {
            val index = partidos.indexOfFirst { it.id == editando.id }
            if (index != -1) {
                partidos[index] = editando.copy(
                    equipoLocal = equipoLocal.trim(),
                    equipoVisitante = equipoVisitante.trim(),
                    pronosticoLocal = pronosticoLocal,
                    pronosticoVisitante = pronosticoVisitante
                )
            }
        } else {
            val nuevoId = (partidos.maxOfOrNull { it.id } ?: 0) + 1
            partidos.add(
                Partido(
                    id = nuevoId,
                    equipoLocal = equipoLocal.trim(),
                    equipoVisitante = equipoVisitante.trim(),
                    pronosticoLocal = pronosticoLocal,
                    pronosticoVisitante = pronosticoVisitante
                )
            )
        }
        partidoEditando = null
    }

    fun abrirNuevoPartido() {
        partidoEditando = Partido(
            id = 0,
            equipoLocal = DatosPrueba.equiposDisponibles.first(),
            equipoVisitante = DatosPrueba.equiposDisponibles.getOrElse(1) { "Real Madrid" },
            pronosticoLocal = 0,
            pronosticoVisitante = 0
        )
    }

    fun borrarPartido(partidoId: Int) {
        partidos.removeAll { it.id == partidoId }
    }

    fun restaurarPorDefecto() {
        partidos.clear()
        partidos.addAll(DatosPrueba.partidos)
    }
}
