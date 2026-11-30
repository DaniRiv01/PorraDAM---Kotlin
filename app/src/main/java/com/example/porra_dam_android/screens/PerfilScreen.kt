package com.example.porra_dam_android.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.porra_dam_android.model.FormularioParticipante
import com.example.porra_dam_android.model.Participante
import com.example.porra_dam_android.model.TipoParticipante
import com.example.porra_dam_android.viewmodel.ClasificacionViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PerfilScreen(
    alias: String,
    puntosTotales: Int,
    vm: ClasificacionViewModel,
    onCerrarSesion: () -> Unit,
    modifier: Modifier = Modifier
) {
    val formulario = vm.formulario
    val sePuedeEnviar = vm.sePuedeEnviar
    val listaVisible = vm.visibles

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFFF1F5F9))
            .padding(horizontal = 16.dp)
    ) {
        // LazyColumn principal que contiene el resumen de perfil, formulario y lista filtrada
        LazyColumn(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentPadding = PaddingValues(vertical = 16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            item {
                TarjetaPerfilActivo(
                    alias = alias,
                    puntosTotales = puntosTotales,
                    onCerrarSesion = onCerrarSesion
                )
            }

            item {
                FormularioGestionParticipante(
                    formulario = formulario,
                    sePuedeEnviar = sePuedeEnviar,
                    onCambio = vm::cambiarFormulario,
                    onEnviar = vm::enviarFormulario,
                    onLimpiar = vm::limpiarFormulario
                )
            }

            item {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Participantes registrados (${listaVisible.size})",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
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
            }

            items(listaVisible, key = { it.id }) { participante ->
                TarjetaParticipanteEditable(
                    participante = participante,
                    onEditar = { vm.cargarParaEditar(participante) },
                    onBorrar = { vm.borrarParticipante(participante.id) }
                )
            }
        }
    }
}

@Composable
private fun TarjetaPerfilActivo(
    alias: String,
    puntosTotales: Int,
    onCerrarSesion: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color(0xFF1E293B))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(Color(0xFF16A34A)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = alias.firstOrNull()?.uppercase() ?: "U",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 18.sp
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "Tu perfil: $alias",
                    color = Color.White,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    maxLines = 1
                )
                Text(
                    text = "Puntos en la jornada: $puntosTotales pts",
                    color = Color(0xFFC8F6D5),
                    fontSize = 12.sp
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            FilledTonalButton(
                onClick = onCerrarSesion,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.filledTonalButtonColors(
                    containerColor = Color(0xFF334155),
                    contentColor = Color.White
                )
            ) {
                Text("Cambiar alias", fontSize = 12.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun FormularioGestionParticipante(
    formulario: FormularioParticipante,
    sePuedeEnviar: Boolean,
    onCambio: (FormularioParticipante) -> Unit,
    onEnviar: () -> Unit,
    onLimpiar: () -> Unit
) {
    val esEdicion = formulario.idEdicion != null

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = Color.White)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = if (esEdicion) "Editar participante" else "Alta de participante / socio",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )

            OutlinedTextField(
                value = formulario.nombre,
                onValueChange = { onCambio(formulario.copy(nombre = it)) },
                label = { Text("Nombre o alias") },
                leadingIcon = { Icon(Icons.Default.Person, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Text,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formulario.correo,
                onValueChange = { onCambio(formulario.copy(correo = it)) },
                label = { Text("Correo electrónico") },
                placeholder = { Text("nombre@dam.es") },
                leadingIcon = { Icon(Icons.Default.Email, contentDescription = null) },
                singleLine = true,
                isError = formulario.correo.isNotEmpty() && "@" !in formulario.correo,
                supportingText = {
                    if (formulario.correo.isNotEmpty() && "@" !in formulario.correo) {
                        Text("Introduce un correo con @")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next
                ),
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = formulario.puntosTexto,
                onValueChange = { onCambio(formulario.copy(puntosTexto = it)) },
                label = { Text("Puntos iniciales") },
                leadingIcon = { Icon(Icons.Default.Star, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Number,
                    imeAction = ImeAction.Done
                ),
                modifier = Modifier.fillMaxWidth()
            )

            Text(
                text = "Tipo de participante",
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF475569)
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                TipoParticipante.entries.forEach { tipo ->
                    FilterChip(
                        selected = formulario.tipo == tipo,
                        onClick = { onCambio(formulario.copy(tipo = tipo)) },
                        label = { Text(tipo.etiqueta) }
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Recibir avisos de la jornada",
                    modifier = Modifier.weight(1f),
                    fontSize = 14.sp
                )
                Switch(
                    checked = formulario.recibeAvisos,
                    onCheckedChange = { onCambio(formulario.copy(recibeAvisos = it)) }
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = onEnviar,
                    enabled = sePuedeEnviar,
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF16A34A))
                ) {
                    Text(if (esEdicion) "Guardar cambios" else "Añadir")
                }
                OutlinedButton(
                    onClick = onLimpiar,
                    modifier = Modifier.weight(1f)
                ) {
                    Text(if (esEdicion) "Cancelar" else "Limpiar")
                }
            }
        }
    }
}

@Composable
fun TarjetaParticipanteEditable(
    participante: Participante,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (participante.esUsuario) Color(0xFFDCFCE7) else Color.White
        )
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(Color(participante.colorHex)),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = participante.nombre.firstOrNull()?.uppercase() ?: "?",
                    color = Color.White,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "${participante.posicion}º · ${participante.nombre}",
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                Text(
                    text = "${participante.correo} • ${participante.tipo.etiqueta} • ${participante.puntos} pts",
                    fontSize = 12.sp,
                    color = Color(0xFF475569)
                )
            }
            IconButton(onClick = onEditar) {
                Icon(Icons.Default.Edit, contentDescription = "Editar", tint = Color(0xFF475569))
            }
            IconButton(onClick = onBorrar) {
                Icon(Icons.Default.Delete, contentDescription = "Borrar", tint = Color(0xFFDC2626))
            }
        }
    }
}
