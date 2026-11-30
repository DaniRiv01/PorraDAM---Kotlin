package com.example.porra_dam_android.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import com.example.porra_dam_android.PantallaBienvenida

@Composable
fun PorraApp() {
    var alias by rememberSaveable { mutableStateOf<String?>(null) }
    val actual = alias
    if (actual == null) {
        PantallaBienvenida(
            onEntrar = { nombre -> alias = nombre },
            modifier = Modifier,
        )
    } else {
        PantallaPrincipal(
            alias = actual,
            onCerrarSesion = { alias = null },
            modifier = Modifier,
        )
    }
}
