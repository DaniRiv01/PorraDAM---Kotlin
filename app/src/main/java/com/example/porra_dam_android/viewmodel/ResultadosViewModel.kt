package com.example.porra_dam_android.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.porra_dam_android.model.DatosPrueba
import com.example.porra_dam_android.model.FiltroResultado
import com.example.porra_dam_android.model.Partido

class ResultadosViewModel(application: Application) : AndroidViewModel(application) {

    val resultados = mutableStateListOf<Partido>()

    var filtro by mutableStateOf(FiltroResultado.TODOS)
        private set

    var busqueda by mutableStateOf("")
        private set

    var resultadoEditando by mutableStateOf<Partido?>(null)
        private set

    val visibles: List<Partido>
        get() = resultados.filter { partido ->
            val puntos = DatosPrueba.calcularPuntosPartido(partido)
            val cumpleFiltro = when (filtro) {
                FiltroResultado.TODOS -> true
                FiltroResultado.PLENO -> puntos == 8
                FiltroResultado.PUNTUADOS -> puntos > 0
                FiltroResultado.FALLADOS -> puntos == 0
            }
            val cumpleBusqueda = busqueda.isBlank() ||
                partido.equipoLocal.contains(busqueda, ignoreCase = true) ||
                partido.equipoVisitante.contains(busqueda, ignoreCase = true)
            cumpleFiltro && cumpleBusqueda
        }

    val totalPuntosJornada: Int
        get() = DatosPrueba.calcularPuntosJornada(resultados)

    init {
        DatosPrueba.cargarDatos(application)
        cargar(DatosPrueba.resultados)
    }

    fun cargar(lista: List<Partido>) {
        if (resultados.isEmpty()) {
            resultados.addAll(lista)
        }
    }

    fun cambiarFiltro(nuevo: FiltroResultado) {
        filtro = nuevo
    }

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    fun sincronizarConJornada(partidosJornada: List<Partido>) {
        partidosJornada.forEach { partido ->
            val index = resultados.indexOfFirst {
                it.equipoLocal.equals(partido.equipoLocal, ignoreCase = true) &&
                    it.equipoVisitante.equals(partido.equipoVisitante, ignoreCase = true)
            }
            if (index != -1) {
                val actual = resultados[index]
                resultados[index] = actual.copy(
                    pronosticoLocal = partido.pronosticoLocal ?: actual.pronosticoLocal ?: 0,
                    pronosticoVisitante = partido.pronosticoVisitante ?: actual.pronosticoVisitante ?: 0
                )
            } else if (partido.tienePronostico) {
                val nuevoId = (resultados.maxOfOrNull { it.id } ?: 100) + 1
                resultados.add(
                    partido.copy(
                        id = nuevoId,
                        golesLocal = partido.golesLocal ?: 0,
                        golesVisitante = partido.golesVisitante ?: 0
                    )
                )
            }
        }
    }

    fun iniciarEdicion(partido: Partido) {
        resultadoEditando = partido
    }

    fun abrirNuevoResultado() {
        resultadoEditando = Partido(
            id = 0,
            equipoLocal = DatosPrueba.equiposDisponibles.first(),
            equipoVisitante = DatosPrueba.equiposDisponibles.getOrElse(1) { "Real Madrid" },
            golesLocal = 0,
            golesVisitante = 0,
            pronosticoLocal = 0,
            pronosticoVisitante = 0
        )
    }

    fun cancelarEdicion() {
        resultadoEditando = null
    }

    fun guardarResultado(
        equipoLocal: String,
        equipoVisitante: String,
        golesLocal: Int,
        golesVisitante: Int,
        pronosticoLocal: Int,
        pronosticoVisitante: Int
    ) {
        val editando = resultadoEditando
        if (editando != null && editando.id != 0) {
            val index = resultados.indexOfFirst { it.id == editando.id }
            if (index != -1) {
                resultados[index] = editando.copy(
                    equipoLocal = equipoLocal.trim(),
                    equipoVisitante = equipoVisitante.trim(),
                    golesLocal = golesLocal,
                    golesVisitante = golesVisitante,
                    pronosticoLocal = pronosticoLocal,
                    pronosticoVisitante = pronosticoVisitante
                )
            }
        } else {
            val nuevoId = (resultados.maxOfOrNull { it.id } ?: 100) + 1
            resultados.add(
                Partido(
                    id = nuevoId,
                    equipoLocal = equipoLocal.trim(),
                    equipoVisitante = equipoVisitante.trim(),
                    golesLocal = golesLocal,
                    golesVisitante = golesVisitante,
                    pronosticoLocal = pronosticoLocal,
                    pronosticoVisitante = pronosticoVisitante
                )
            )
        }
        resultadoEditando = null
    }

    fun borrarResultado(partidoId: Int) {
        resultados.removeAll { it.id == partidoId }
    }
}
