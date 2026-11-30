package com.example.porra_dam_android.navigation

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.porra_dam_android.screens.ClasificacionScreen
import com.example.porra_dam_android.screens.JornadaScreen
import com.example.porra_dam_android.screens.PerfilScreen
import com.example.porra_dam_android.screens.ResultadosScreen
import com.example.porra_dam_android.viewmodel.ClasificacionViewModel
import com.example.porra_dam_android.viewmodel.JornadaViewModel
import com.example.porra_dam_android.viewmodel.ResultadosViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaPrincipal(
    alias: String,
    onCerrarSesion: () -> Unit = {},
    modifier: Modifier = Modifier,
    jornadaVm: JornadaViewModel = viewModel(),
    resultadosVm: ResultadosViewModel = viewModel(),
    clasificacionVm: ClasificacionViewModel = viewModel()
) {
    var pestana by rememberSaveable { mutableStateOf(Pestanas.JORNADA) }

    val puntosUsuario = resultadosVm.totalPuntosJornada

    LaunchedEffect(alias, puntosUsuario) {
        clasificacionVm.actualizarUsuarioActivo(alias, puntosUsuario)
    }

    BackHandler(enabled = pestana != Pestanas.JORNADA) {
        pestana = Pestanas.JORNADA
    }

    Scaffold(
        modifier = modifier,
        topBar = {
            TopAppBar(
                title = {
                    Text("Porra DAM", fontWeight = FontWeight.Bold, fontSize = 20.sp)
                },
                navigationIcon = {
                    IconButton(onClick = { pestana = Pestanas.PERFIL }) {
                        Icon(Icons.Filled.Menu, contentDescription = "Menú")
                    }
                },
                actions = {
                    Surface(
                        color = Color(0xFFC8F6D5),
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.padding(end = 16.dp)
                    ) {
                        Text(
                            text = "$puntosUsuario pts",
                            color = Color(0xFF1B5E20),
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = Color(0xFF1E293B),
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        },
        bottomBar = {
            NavigationBar(
                containerColor = Color.White
            ) {
                Pestanas.entries.forEach { p ->
                    NavigationBarItem(
                        selected = pestana == p,
                        onClick = { pestana = p },
                        icon = { Icon(p.icono, contentDescription = null) },
                        label = { Text(p.titulo, fontSize = 10.sp) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = Color(0xFF1B5E20),
                            selectedTextColor = Color(0xFF1B5E20),
                            unselectedIconColor = Color(0xFF475569),
                            unselectedTextColor = Color(0xFF475569),
                            indicatorColor = Color(0xFFE8F5E9)
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        val screenModifier = Modifier
            .padding(innerPadding)
            .background(Color(0xFFF1F5F9))

        when (pestana) {
            Pestanas.JORNADA -> JornadaScreen(
                alias = alias,
                vm = jornadaVm,
                onGuardarPronosticos = { partidosGuardados ->
                    resultadosVm.sincronizarConJornada(partidosGuardados)
                    clasificacionVm.actualizarUsuarioActivo(alias, resultadosVm.totalPuntosJornada)
                },
                modifier = screenModifier
            )
            Pestanas.RESULTADOS -> ResultadosScreen(
                alias = alias,
                vm = resultadosVm,
                onPuntosActualizados = { nuevosPuntos ->
                    clasificacionVm.actualizarUsuarioActivo(alias, nuevosPuntos)
                },
                modifier = screenModifier
            )
            Pestanas.CLASIFICACION -> ClasificacionScreen(
                alias = alias,
                vm = clasificacionVm,
                onIrAPerfilParaEditar = { participante ->
                    clasificacionVm.cargarParaEditar(participante)
                    pestana = Pestanas.PERFIL
                },
                modifier = screenModifier
            )
            Pestanas.PERFIL -> PerfilScreen(
                alias = alias,
                puntosTotales = puntosUsuario,
                vm = clasificacionVm,
                onCerrarSesion = onCerrarSesion,
                modifier = screenModifier
            )
        }
    }
}
