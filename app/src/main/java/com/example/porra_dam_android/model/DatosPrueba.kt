package com.example.porra_dam_android.model

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import org.json.JSONArray
import java.io.IOException
import kotlin.math.abs

/**
 * Object singleton que centraliza la carga de datos externos desde assets JSON
 * y proporciona datos iniciales y reglas de puntuación.
 */
object DatosPrueba {
    var partidos: List<Partido> = emptyList()
        private set
    var resultados: List<Partido> = emptyList()
        private set
    var clasificacion: List<Participante> = emptyList()
        private set

    private var cargado = false

    val equiposDisponibles = listOf(
        "Atlético de Madrid",
        "Real Madrid",
        "FC Barcelona",
        "Villarreal CF",
        "Sevilla FC",
        "Real Sociedad",
        "Betis",
        "Valencia CF",
        "Athletic Club",
        "Celta de Vigo"
    )

    val coloresAvatar = listOf(
        0xFF16A34A,
        0xFF2563EB,
        0xFFD97706,
        0xFF9333EA,
        0xFFDC2626,
        0xFF0D9488
    )

    fun cargarDatos(context: Context, forzarRecarga: Boolean = false) {
        if (cargado && !forzarRecarga) return
        partidos = leerPartidosJson(context, "partidos.json")
        resultados = leerPartidosJson(context, "resultados.json")
        clasificacion = leerClasificacionJson(context, "clasificacion.json")
        cargado = true
    }

    /**
     * Lectura de partidos desde assets usando JSONArray/JSONObject nativo de Android
     * (con fallback a Gson).
     */
    fun leerPartidosJson(context: Context, filename: String): List<Partido> {
        return try {
            val texto = context.assets.open(filename)
                .bufferedReader()
                .use { it.readText() }
            val array = JSONArray(texto)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                Partido(
                    id = o.getInt("id"),
                    equipoLocal = o.getString("equipoLocal"),
                    equipoVisitante = o.getString("equipoVisitante"),
                    golesLocal = if (o.has("golesLocal") && !o.isNull("golesLocal")) o.getInt("golesLocal") else null,
                    golesVisitante = if (o.has("golesVisitante") && !o.isNull("golesVisitante")) o.getInt("golesVisitante") else null,
                    pronosticoLocal = if (o.has("pronosticoLocal") && !o.isNull("pronosticoLocal")) o.getInt("pronosticoLocal") else null,
                    pronosticoVisitante = if (o.has("pronosticoVisitante") && !o.isNull("pronosticoVisitante")) o.getInt("pronosticoVisitante") else null,
                    jornada = o.optInt("jornada", 1)
                )
            }
        } catch (e: Exception) {
            cargarJsonConGson(context, filename, object : TypeToken<List<Partido>>() {}) ?: emptyList()
        }
    }

    /**
     * Lectura de participantes desde assets usando JSONArray/JSONObject nativo de Android.
     */
    fun leerClasificacionJson(context: Context, filename: String): List<Participante> {
        return try {
            val texto = context.assets.open(filename)
                .bufferedReader()
                .use { it.readText() }
            val array = JSONArray(texto)
            List(array.length()) { i ->
                val o = array.getJSONObject(i)
                val tipoStr = o.optString("tipo", TipoParticipante.ESTUDIANTE.name)
                val tipo = runCatching { TipoParticipante.valueOf(tipoStr) }
                    .getOrDefault(TipoParticipante.ESTUDIANTE)
                Participante(
                    id = o.optString("id", "p-${i + 1}"),
                    posicion = o.optInt("posicion", i + 1),
                    nombre = o.getString("nombre"),
                    correo = o.optString("correo", "${o.getString("nombre").lowercase().replace(" ", "")}@dam.es"),
                    tipo = tipo,
                    puntos = o.getInt("puntos"),
                    esUsuario = o.optBoolean("esUsuario", false),
                    colorHex = o.optLong("colorHex", coloresAvatar[i % coloresAvatar.size])
                )
            }
        } catch (e: Exception) {
            cargarJsonConGson(context, filename, object : TypeToken<List<Participante>>() {}) ?: emptyList()
        }
    }

    private fun <T> cargarJsonConGson(context: Context, filename: String, typeToken: TypeToken<T>): T? {
        return try {
            val jsonString = context.assets.open(filename).bufferedReader().use { it.readText() }
            Gson().fromJson(jsonString, typeToken.type)
        } catch (e: IOException) {
            e.printStackTrace()
            null
        }
    }

    /**
     * Calcula los puntos de un partido individual.
     */
    fun calcularPuntosPartido(partido: Partido): Int {
        val gl = partido.golesLocal ?: return 0
        val gv = partido.golesVisitante ?: return 0
        val pl = partido.pronosticoLocal ?: return 0
        val pv = partido.pronosticoVisitante ?: return 0
        return maxOf(0, 8 - (abs(gl - pl) + abs(gv - pv)) * 2)
    }

    fun calcularPuntosJornada(listaResultados: List<Partido> = resultados): Int {
        return listaResultados.sumOf { calcularPuntosPartido(it) }
    }
}
