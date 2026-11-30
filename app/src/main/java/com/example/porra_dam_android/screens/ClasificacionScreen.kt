package com.example.porra_dam_android.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.porra_dam_android.model.Participante
import com.example.porra_dam_android.model.TipoParticipante
import com.example.porra_dam_android.viewmodel.ClasificacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ClasificacionScreen(
    alias: String,
    vm: ClasificacionViewModel,
    onIrAPerfilParaEditar: (Participante) -> Unit,
    modifier: Modifier = Modifier
) {
    val listaVisible = vm.visibles

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color.White)
    ) {
        // Cabecera y filtros
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Clasificación",
                    style = MaterialTheme.typography.headlineMedium,
                    fontWeight = FontWeight.Bold
                )
                FilterChip(
                    selected = vm.soloTop3,
                    onClick = { vm.alternarSoloTop3() },
                    label = { Text("Top 3") },
                    leadingIcon = {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = Color(0xFFFBBF24),
                            modifier = Modifier.size(16.dp)
                        )
                    }
                )
            }

            OutlinedTextField(
                value = vm.busqueda,
                onValueChange = vm::cambiarBusqueda,
                placeholder = { Text("Buscar participante...", fontSize = 14.sp) },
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

            // Filtro por categoría (TipoParticipante)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChip(
                    selected = vm.filtroTipo == null,
                    onClick = { vm.cambiarFiltroTipo(null) },
                    label = { Text("Todos") }
                )
                TipoParticipante.entries.forEach { tipo ->
                    FilterChip(
                        selected = vm.filtroTipo == tipo,
                        onClick = { vm.cambiarFiltroTipo(tipo) },
                        label = { Text(tipo.etiqueta) }
                    )
                }
            }
        }

        // Cabecera de la tabla
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(text = "#", color = Color(0xFF475569), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.width(28.dp))
            Text(text = "Participante", color = Color(0xFF475569), fontWeight = FontWeight.SemiBold, fontSize = 12.sp, modifier = Modifier.weight(1f))
            Text(text = "Puntos", color = Color(0xFF475569), fontWeight = FontWeight.SemiBold, fontSize = 12.sp)
            Spacer(modifier = Modifier.width(68.dp))
        }

        HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)

        // Lista LazyColumn con key única
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(bottom = 24.dp)
        ) {
            items(listaVisible, key = { it.id }) { participante ->
                ItemClasificacion(
                    participante = participante,
                    onEditar = { onIrAPerfilParaEditar(participante) },
                    onBorrar = { vm.borrarParticipante(participante.id) }
                )
                HorizontalDivider(color = Color(0xFFF1F5F9), thickness = 1.dp)
            }
        }
    }
}

@Composable
fun ItemClasificacion(
    participante: Participante,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    val backgroundColor = if (participante.esUsuario) Color(0xFFDCFCE7) else Color.Transparent

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(backgroundColor)
            .padding(horizontal = 20.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Posición
        Text(
            text = participante.posicion.toString(),
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp,
            modifier = Modifier.width(28.dp)
        )

        // Avatar
        Box(
            modifier = Modifier
                .size(32.dp)
                .clip(CircleShape)
                .background(Color(participante.colorHex)),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = participante.nombre.firstOrNull()?.toString()?.uppercase() ?: "?",
                color = Color.White,
                fontWeight = FontWeight.Bold,
                fontSize = 14.sp
            )
        }

        Spacer(modifier = Modifier.width(12.dp))

        // Nombre, categoría y corona
        Column(modifier = Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    text = participante.nombre,
                    fontWeight = if (participante.esUsuario) FontWeight.Bold else FontWeight.Medium,
                    fontSize = 14.sp
                )
                if (participante.posicion == 1) {
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.Filled.Star,
                        contentDescription = "Líder",
                        tint = Color(0xFFFBBF24),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
            Text(
                text = "${participante.tipo.etiqueta} • ${participante.correo}",
                fontSize = 11.sp,
                color = Color(0xFF475569)
            )
        }

        // Puntos
        Text(
            text = "${participante.puntos} pts",
            fontWeight = FontWeight.Bold,
            fontSize = 14.sp
        )

        Spacer(modifier = Modifier.width(8.dp))

        // Acciones Editar y Borrar
        IconButton(onClick = onEditar, modifier = Modifier.size(30.dp)) {
            Icon(
                Icons.Default.Edit,
                contentDescription = "Editar participante",
                tint = Color(0xFF475569),
                modifier = Modifier.size(16.dp)
            )
        }
        IconButton(onClick = onBorrar, modifier = Modifier.size(30.dp)) {
            Icon(
                Icons.Default.Delete,
                contentDescription = "Borrar participante",
                tint = Color(0xFFDC2626),
                modifier = Modifier.size(16.dp)
            )
        }
    }
}
