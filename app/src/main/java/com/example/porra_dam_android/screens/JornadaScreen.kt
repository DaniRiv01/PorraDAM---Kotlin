package com.example.porra_dam_android.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.porra_dam_android.R
import com.example.porra_dam_android.model.DatosPrueba
import com.example.porra_dam_android.model.FiltroJornada
import com.example.porra_dam_android.model.Partido
import com.example.porra_dam_android.viewmodel.JornadaViewModel

fun getEscudo(equipo: String): Int {
    return when (equipo) {
        "Real Madrid" -> R.drawable.escudo_rma
        "Barcelona", "FC Barcelona" -> R.drawable.escudo_fcb
        "Sevilla", "Sevilla FC" -> R.drawable.escudo_sev
        "Betis" -> R.drawable.escudo_bet
        "Atlético de Madrid" -> R.drawable.escudo_atm
        "Valencia", "Valencia CF" -> R.drawable.escudo_val
        "Athletic Club" -> R.drawable.escudo_ath
        "Real Sociedad" -> R.drawable.escudo_rso
        "Villarreal", "Villarreal CF" -> R.drawable.escudo_vil
        "Celta de Vigo" -> R.drawable.escudo_cel
        else -> R.drawable.fondo_pantalla_hd
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun JornadaScreen(
    alias: String,
    vm: JornadaViewModel,
    onGuardarPronosticos: (List<Partido>) -> Unit,
    modifier: Modifier = Modifier
) {
    val partidosVisibles = vm.visibles
    var showDialog by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize()) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Cabecera
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color(0xFF1E293B))
                    .padding(horizontal = 16.dp, vertical = 20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = "Jornada 1",
                            style = MaterialTheme.typography.headlineMedium,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(2.dp))
                        Text(
                            text = "Tu porra para esta jornada, $alias",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color(0xFFCBD5E1)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilledTonalIconButton(
                            onClick = { vm.abrirNuevoPartido() },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color(0xFF334155),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Add, contentDescription = "Añadir partido")
                        }
                        FilledTonalIconButton(
                            onClick = { vm.restaurarPorDefecto() },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(
                                containerColor = Color(0xFF334155),
                                contentColor = Color.White
                            )
                        ) {
                            Icon(Icons.Default.Refresh, contentDescription = "Restaurar partidos")
                        }
                    }
                }
                Spacer(modifier = Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        Icons.Filled.DateRange,
                        contentDescription = null,
                        tint = Color(0xFF4ADE80),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Se cierra el: Sáb 12 oct • 16:00",
                        color = Color(0xFFCBD5E1),
                        fontSize = 12.sp
                    )
                }
            }

            // Buscador y Filtros
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(Color.White)
                    .padding(horizontal = 16.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = vm.busqueda,
                    onValueChange = vm::cambiarBusqueda,
                    placeholder = { Text("Buscar por equipo...", fontSize = 14.sp) },
                    leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
                    trailingIcon = {
                        if (vm.busqueda.isNotEmpty()) {
                            IconButton(onClick = { vm.cambiarBusqueda("") }) {
                                Icon(Icons.Default.Clear, contentDescription = "Limpiar búsqueda")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    FiltroJornada.entries.forEach { opcion ->
                        FilterChip(
                            selected = vm.filtro == opcion,
                            onClick = { vm.cambiarFiltro(opcion) },
                            label = { Text(opcion.etiqueta) }
                        )
                    }
                }
            }

            // Lista LazyColumn con key estable
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                contentPadding = PaddingValues(top = 12.dp, bottom = 100.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(partidosVisibles, key = { it.id }) { partido ->
                    ItemPartido(
                        partido = partido,
                        onCambioPronostico = { local, visitante ->
                            vm.actualizarPronostico(partido.id, local, visitante)
                        },
                        onLimpiarPronostico = { vm.limpiarPronostico(partido.id) },
                        onEditar = { vm.iniciarEdicion(partido) },
                        onBorrar = { vm.borrarPartido(partido.id) }
                    )
                }
            }
        }

        Button(
            onClick = {
                onGuardarPronosticos(vm.partidos)
                showDialog = true
            },
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .padding(16.dp)
                .height(56.dp),
            shape = RoundedCornerShape(28.dp),
            colors = ButtonDefaults.buttonColors(containerColor = Color.Black)
        ) {
            Text("Guardar pronósticos", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.SemiBold)
        }

        if (showDialog) {
            AlertDialog(
                onDismissRequest = { showDialog = false },
                title = { Text(text = "¡Porra guardada!") },
                text = { Text("Tus pronósticos para esta jornada se han guardado y sincronizado con Resultados y Clasificación.") },
                confirmButton = {
                    TextButton(onClick = { showDialog = false }) {
                        Text("Aceptar")
                    }
                }
            )
        }

        vm.partidoEditando?.let { partidoActual ->
            DialogoEditarPartido(
                partido = partidoActual,
                onDismiss = vm::cancelarEdicion,
                onConfirmar = { local, visitante, pLocal, pVisitante ->
                    vm.guardarPartido(local, visitante, pLocal, pVisitante)
                }
            )
        }
    }
}

@Composable
fun ItemPartido(
    partido: Partido,
    onCambioPronostico: (Int?, Int?) -> Unit,
    onLimpiarPronostico: () -> Unit,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    val golesLocal = partido.pronosticoLocal
    val golesVisitante = partido.pronosticoVisitante

    var expandedLocal by remember { mutableStateOf(false) }
    var expandedVisitante by remember { mutableStateOf(false) }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(defaultElevation = 1.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            // Barra superior de estado y acciones (Editar / Limpiar / Borrar)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = if (partido.tienePronostico) Color(0xFFDCFCE7) else Color(0xFFF1F5F9)
                ) {
                    Text(
                        text = if (partido.tienePronostico) "Pronosticado" else "Pendiente",
                        color = if (partido.tienePronostico) Color(0xFF16A34A) else Color(0xFF64748B),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (partido.tienePronostico) {
                        TextButton(onClick = onLimpiarPronostico) {
                            Text("Limpiar", fontSize = 12.sp)
                        }
                    }
                    IconButton(onClick = onEditar, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Edit,
                            contentDescription = "Editar partido",
                            tint = Color(0xFF475569),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                    IconButton(onClick = onBorrar, modifier = Modifier.size(32.dp)) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Borrar partido",
                            tint = Color(0xFFDC2626),
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Equipo Local
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = getEscudo(partido.equipoLocal)),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = partido.equipoLocal, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.clickable { expandedLocal = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = golesLocal?.toString() ?: "-", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    DropdownMenu(
                        expanded = expandedLocal,
                        onDismissRequest = { expandedLocal = false }
                    ) {
                        (0..9).forEach { num ->
                            DropdownMenuItem(
                                text = { Text(num.toString()) },
                                onClick = {
                                    onCambioPronostico(num, golesVisitante ?: 0)
                                    expandedLocal = false
                                }
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Equipo Visitante
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Image(
                        painter = painterResource(id = getEscudo(partido.equipoVisitante)),
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(text = partido.equipoVisitante, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }

                Box {
                    Surface(
                        shape = RoundedCornerShape(8.dp),
                        color = Color(0xFFF1F5F9),
                        modifier = Modifier.clickable { expandedVisitante = true }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(text = golesVisitante?.toString() ?: "-", fontWeight = FontWeight.Bold)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Filled.KeyboardArrowDown, contentDescription = null, modifier = Modifier.size(16.dp))
                        }
                    }
                    DropdownMenu(
                        expanded = expandedVisitante,
                        onDismissRequest = { expandedVisitante = false }
                    ) {
                        (0..9).forEach { num ->
                            DropdownMenuItem(
                                text = { Text(num.toString()) },
                                onClick = {
                                    onCambioPronostico(golesLocal ?: 0, num)
                                    expandedVisitante = false
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun DialogoEditarPartido(
    partido: Partido,
    onDismiss: () -> Unit,
    onConfirmar: (String, String, Int?, Int?) -> Unit
) {
    var local by remember(partido) { mutableStateOf(partido.equipoLocal) }
    var visitante by remember(partido) { mutableStateOf(partido.equipoVisitante) }
    var pLocal by remember(partido) { mutableStateOf(partido.pronosticoLocal?.toString() ?: "0") }
    var pVisitante by remember(partido) { mutableStateOf(partido.pronosticoVisitante?.toString() ?: "0") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (partido.id == 0) "Añadir partido" else "Editar partido") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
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
                        value = pLocal,
                        onValueChange = { pLocal = it },
                        label = { Text("Pronóstico L") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = pVisitante,
                        onValueChange = { pVisitante = it },
                        label = { Text("Pronóstico V") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (local.isNotBlank() && visitante.isNotBlank()) {
                        onConfirmar(
                            local,
                            visitante,
                            pLocal.toIntOrNull(),
                            pVisitante.toIntOrNull()
                        )
                    }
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
