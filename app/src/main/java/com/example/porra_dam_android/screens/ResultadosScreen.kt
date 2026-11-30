package com.example.porra_dam_android.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.porra_dam_android.model.DatosPrueba
import com.example.porra_dam_android.model.FiltroResultado
import com.example.porra_dam_android.model.Partido
import com.example.porra_dam_android.viewmodel.ResultadosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ResultadosScreen(
    alias: String,
    vm: ResultadosViewModel,
    onPuntosActualizados: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    val totalPuntos = vm.totalPuntosJornada
    val resultadosVisibles = vm.visibles

    LaunchedEffect(totalPuntos) {
        onPuntosActualizados(totalPuntos)
    }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cabecera
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Resultados",
                        style = MaterialTheme.typography.headlineMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Button(
                        onClick = { vm.abrirNuevoResultado() },
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp)
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("Añadir", fontSize = 12.sp)
                    }
                }

                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Resultados oficiales y puntos obtenidos, $alias",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF334155)
                )

                Spacer(modifier = Modifier.height(12.dp))

                // Buscador por equipo
                OutlinedTextField(
                    value = vm.busqueda,
                    onValueChange = vm::cambiarBusqueda,
                    placeholder = { Text("Filtrar por equipo...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (vm.busqueda.isNotEmpty()) {
                            IconButton(onClick = { vm.cambiarBusqueda("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Spacer(modifier = Modifier.height(8.dp))

                // Chips de filtro por puntos obtenidos
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FiltroResultado.entries.forEach { opcion ->
                        FilterChip(
                            selected = vm.filtro == opcion,
                            onClick = { vm.cambiarFiltro(opcion) },
                            label = { Text(opcion.etiqueta) }
                        )
                    }
                }
            }

            // LazyColumn con key estable
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(resultadosVisibles, key = { it.id }) { partido ->
                    ItemResultado(
                        partido = partido,
                        onEditar = { vm.iniciarEdicion(partido) },
                        onBorrar = { vm.borrarResultado(partido.id) }
                    )
                }
            }
        }

        Surface(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp),
            shape = RoundedCornerShape(16.dp),
            color = Color(0xFFF8FAFC),
            border = BorderStroke(1.dp, Color(0xFFE2E8F0))
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Star, contentDescription = null, tint = Color(0xFFFBBF24))
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = "Total jornada", fontWeight = FontWeight.Medium)
                }
                Text(
                    text = "+$totalPuntos pts",
                    color = Color(0xFF16A34A),
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
        }

        vm.resultadoEditando?.let { actual ->
            DialogoEditarResultado(
                partido = actual,
                onDismiss = vm::cancelarEdicion,
                onConfirmar = { local, visitante, gl, gv, pl, pv ->
                    vm.guardarResultado(local, visitante, gl, gv, pl, pv)
                }
            )
        }
    }
}

@Composable
fun ItemResultado(
    partido: Partido,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    val puntosPartido = DatosPrueba.calcularPuntosPartido(partido)

    val pointsColor = when (puntosPartido) {
        8 -> Color(0xFF15803D)
        0 -> Color(0xFFDC2626)
        else -> Color(0xFF1E293B)
    }

    val pointsBgColor = when (puntosPartido) {
        8 -> Color(0xFFDCFCE7)
        0 -> Color(0xFFFEE2E2)
        else -> Color(0xFFE2E8F0)
    }

    val pointsText = if (puntosPartido > 0) "+$puntosPartido" else "0"

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                // Escudos y nombres
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = getEscudo(partido.equipoLocal)),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = partido.equipoLocal, fontSize = 14.sp)
                    }
                    Spacer(modifier = Modifier.height(16.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = getEscudo(partido.equipoVisitante)),
                            contentDescription = null,
                            modifier = Modifier.size(24.dp)
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(text = partido.equipoVisitante, fontSize = 14.sp)
                    }
                }

                // Marcador oficial
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 20.dp)
                ) {
                    Text(text = partido.golesLocal?.toString() ?: "-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    Spacer(modifier = Modifier.height(20.dp))
                    Text(text = partido.golesVisitante?.toString() ?: "-", fontWeight = FontWeight.Bold, fontSize = 16.sp)
                }

                // Puntos obtenidos
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = pointsBgColor
                ) {
                    Text(
                        text = pointsText,
                        color = pointsColor,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Tu pronóstico + Botones Editar y Borrar
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = pointsBgColor
                ) {
                    Text(
                        text = "Tu porra: ${partido.pronosticoLocal ?: 0} - ${partido.pronosticoVisitante ?: 0}",
                        color = pointsColor,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                }

                Row {
                    IconButton(onClick = onEditar, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar resultado",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onBorrar, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Borrar resultado",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoEditarResultado(
    partido: Partido,
    onDismiss: () -> Unit,
    onConfirmar: (String, String, Int, Int, Int, Int) -> Unit
) {
    var local by remember(partido) { mutableStateOf(partido.equipoLocal) }
    var visitante by remember(partido) { mutableStateOf(partido.equipoVisitante) }
    var golesL by remember(partido) { mutableStateOf((partido.golesLocal ?: 0).toString()) }
    var golesV by remember(partido) { mutableStateOf((partido.golesVisitante ?: 0).toString()) }
    var porraL by remember(partido) { mutableStateOf((partido.pronosticoLocal ?: 0).toString()) }
    var porraV by remember(partido) { mutableStateOf((partido.pronosticoVisitante ?: 0).toString()) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (partido.id == 0) "Nuevo resultado" else "Editar resultado") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = local,
                    onValueChange = { local = it },
                    label = { Text("Equipo local") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = visitante,
                    onValueChange = { visitante = it },
                    label = { Text("Equipo visitante") },
                    singleLine = true
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = golesL,
                        onValueChange = { golesL = it },
                        label = { Text("Goles L") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = golesV,
                        onValueChange = { golesV = it },
                        label = { Text("Goles V") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = porraL,
                        onValueChange = { porraL = it },
                        label = { Text("Tu Porra L") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = porraV,
                        onValueChange = { porraV = it },
                        label = { Text("Tu Porra V") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onConfirmar(
                        local,
                        visitante,
                        golesL.toIntOrNull() ?: 0,
                        golesV.toIntOrNull() ?: 0,
                        porraL.toIntOrNull() ?: 0,
                        porraV.toIntOrNull() ?: 0
                    )
                },
                enabled = local.isNotBlank() && visitante.isNotBlank()
            ) {
                Text("Guardar")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}
