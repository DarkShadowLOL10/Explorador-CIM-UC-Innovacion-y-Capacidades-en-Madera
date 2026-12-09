package com.example.innovamadera_grupo2.ui.components

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.innovamadera_grupo2.R

// Componente insignia oficial Pontificia Universidad Católica de Chile (Badge azul / dorado)
@Composable
fun EscudoUC(
    modifier: Modifier = Modifier,
    size: Dp = 160.dp
) {
    Box(
        modifier = modifier
            .size(size)
            .shadow(16.dp, RoundedCornerShape(32.dp))
            .clip(RoundedCornerShape(32.dp))
            .background(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        Color(0xFF0055A5), // Azul Cobalto Eléctrico UC
                        Color(0xFF001F3F)  // Azul Noche Profundo
                    )
                )
            )
            .border(
                width = 2.dp,
                brush = Brush.linearGradient(
                    colors = listOf(
                        Color(0xFFD4AF37), // Dorado
                        Color(0xFF85C1E9), // Brillo azul celaje
                        Color(0xFFD4AF37)
                    )
                ),
                shape = RoundedCornerShape(32.dp)
            ),
        contentAlignment = Alignment.Center
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_puc_official),
            contentDescription = "Escudo Oficial Pontificia Universidad Católica de Chile",
            modifier = Modifier
                .size(size * 0.82f)
                .padding(4.dp)
        )
    }
}
