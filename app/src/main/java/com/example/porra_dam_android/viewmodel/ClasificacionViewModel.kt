package com.example.porra_dam_android.viewmodel

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import com.example.porra_dam_android.model.DatosPrueba
import com.example.porra_dam_android.model.FormularioParticipante
import com.example.porra_dam_android.model.Participante
import com.example.porra_dam_android.model.TipoParticipante
import java.util.UUID

class ClasificacionViewModel(application: Application) : AndroidViewModel(application) {

    val participantes = mutableStateListOf<Participante>()

    var filtroTipo by mutableStateOf<TipoParticipante?>(null)
        private set

    var busqueda by mutableStateOf("")
        private set

    var soloTop3 by mutableStateOf(false)
        private set

    var formulario by mutableStateOf(FormularioParticipante())
        private set

    val sePuedeEnviar: Boolean
        get() = formulario.nombre.isNotBlank() &&
            "@" in formulario.correo &&
            formulario.puntosTexto.toIntOrNull() != null

    val clasificacionOrdenada: List<Participante>
        get() = participantes
            .sortedWith(compareByDescending<Participante> { it.puntos }.thenBy { it.nombre })
            .mapIndexed { index, participante ->
                participante.copy(posicion = index + 1)
            }

    val visibles: List<Participante>
        get() = clasificacionOrdenada.filter { participante ->
            val cumpleTipo = filtroTipo == null || participante.tipo == filtroTipo
            val cumpleTop3 = !soloTop3 || participante.posicion <= 3
            val cumpleBusqueda = busqueda.isBlank() ||
                participante.nombre.contains(busqueda, ignoreCase = true) ||
                participante.correo.contains(busqueda, ignoreCase = true)
            cumpleTipo && cumpleTop3 && cumpleBusqueda
        }

    init {
        DatosPrueba.cargarDatos(application)
        cargar(DatosPrueba.clasificacion)
    }

    fun cargar(lista: List<Participante>) {
        if (participantes.isEmpty()) {
            participantes.addAll(lista)
        }
    }

    fun actualizarUsuarioActivo(alias: String, puntosJornada: Int) {
        val index = participantes.indexOfFirst { it.esUsuario }
        if (index != -1) {
            val actual = participantes[index]
            val nuevoNombre = if (alias.isNotBlank()) "Tú · $alias" else actual.nombre
            participantes[index] = actual.copy(
                nombre = nuevoNombre,
                puntos = puntosJornada
            )
        } else if (alias.isNotBlank()) {
            participantes.add(
                Participante(
                    id = UUID.randomUUID().toString(),
                    nombre = "Tú · $alias",
                    correo = "${alias.lowercase().replace(" ", "")}@dam.es",
                    tipo = TipoParticipante.ESTUDIANTE,
                    puntos = puntosJornada,
                    esUsuario = true,
                    colorHex = 0xFF16A34A
                )
            )
        }
    }

    fun cambiarFiltroTipo(tipo: TipoParticipante?) {
        filtroTipo = tipo
    }

    fun cambiarBusqueda(texto: String) {
        busqueda = texto
    }

    fun alternarSoloTop3() {
        soloTop3 = !soloTop3
    }

    fun cambiarFormulario(nuevo: FormularioParticipante) {
        formulario = nuevo
    }

    fun limpiarFormulario() {
        formulario = FormularioParticipante()
    }

    fun cargarParaEditar(participante: Participante) {
        formulario = FormularioParticipante(
            idEdicion = participante.id,
            nombre = participante.nombre.removePrefix("Tú · "),
            correo = participante.correo,
            puntosTexto = participante.puntos.toString(),
            tipo = participante.tipo
        )
    }

    fun enviarFormulario() {
        if (!sePuedeEnviar) return
        val puntos = formulario.puntosTexto.toIntOrNull() ?: 0
        val idEdicion = formulario.idEdicion

        if (idEdicion != null) {
            val index = participantes.indexOfFirst { it.id == idEdicion }
            if (index != -1) {
                val actual = participantes[index]
                val nombreFinal = if (actual.esUsuario) {
                    "Tú · ${formulario.nombre.trim()}"
                } else {
                    formulario.nombre.trim()
                }
                participantes[index] = actual.copy(
                    nombre = nombreFinal,
                    correo = formulario.correo.trim(),
                    puntos = puntos,
                    tipo = formulario.tipo
                )
            }
        } else {
            val color = DatosPrueba.coloresAvatar[participantes.size % DatosPrueba.coloresAvatar.size]
            participantes.add(
                Participante(
                    id = UUID.randomUUID().toString(),
                    nombre = formulario.nombre.trim(),
                    correo = formulario.correo.trim(),
                    tipo = formulario.tipo,
                    puntos = puntos,
                    esUsuario = false,
                    colorHex = color
                )
            )
        }
        formulario = FormularioParticipante()
    }

    fun borrarParticipante(id: String) {
        participantes.removeAll { it.id == id }
        if (formulario.idEdicion == id) {
            limpiarFormulario()
        }
    }
}
