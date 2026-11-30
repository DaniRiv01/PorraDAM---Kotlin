package com.example.porra_dam_android.model

/**
 * Categoría o rol de un participante/socio en la porra.
 */
enum class TipoParticipante(val etiqueta: String) {
    ESTUDIANTE("Estudiante"),
    PROFESORADO("Profesorado"),
    INVITADO("Invitado")
}

/**
 * Filtros disponibles para la pantalla de Jornada.
 */
enum class FiltroJornada(val etiqueta: String) {
    TODOS("Todos"),
    CON_PRONOSTICO("Pronosticados"),
    PENDIENTES("Pendientes")
}

/**
 * Filtros disponibles para la pantalla de Resultados.
 */
enum class FiltroResultado(val etiqueta: String) {
    TODOS("Todos"),
    PLENO("Pleno (+8)"),
    PUNTUADOS("Con puntos"),
    FALLADOS("Sin puntos (0)")
}

/**
 * Modelo inmutable de un partido (uso de val y copy para recomposición en Compose).
 */
data class Partido(
    val id: Int,
    val equipoLocal: String,
    val equipoVisitante: String,
    val golesLocal: Int? = null,
    val golesVisitante: Int? = null,
    val pronosticoLocal: Int? = null,
    val pronosticoVisitante: Int? = null,
    val jornada: Int = 1
) {
    val tienePronostico: Boolean
        get() = pronosticoLocal != null && pronosticoVisitante != null
}

/**
 * Modelo inmutable de un participante / socio de la porra.
 */
data class Participante(
    val id: String = "",
    val posicion: Int = 0,
    val nombre: String = "",
    val correo: String = "",
    val tipo: TipoParticipante = TipoParticipante.ESTUDIANTE,
    val puntos: Int = 0,
    val esUsuario: Boolean = false,
    val colorHex: Long = 0xFF16A34A
)

/**
 * Modelo para el formulario de Perfil y gestión de participantes/socios.
 */
data class FormularioParticipante(
    val idEdicion: String? = null,
    val nombre: String = "",
    val correo: String = "",
    val puntosTexto: String = "0",
    val tipo: TipoParticipante = TipoParticipante.ESTUDIANTE,
    val recibeAvisos: Boolean = true
)
