package com.example.porra_dam_android.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.ui.graphics.vector.ImageVector

enum class Pestanas(val titulo: String, val icono: ImageVector) {
    JORNADA("Jornada", Icons.Default.DateRange),
    RESULTADOS("Resultados", Icons.Default.CheckCircle),
    CLASIFICACION("Clasificación", Icons.AutoMirrored.Filled.List),
    PERFIL("Perfil", Icons.Default.Person)
}