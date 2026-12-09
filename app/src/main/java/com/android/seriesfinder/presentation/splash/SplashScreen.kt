package com.android.seriesfinder.presentation.splash

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.android.seriesfinder.ui.theme.Amber
import com.android.seriesfinder.ui.theme.Background
import com.android.seriesfinder.ui.theme.OnBackground
import com.android.seriesfinder.ui.theme.OnSurfaceVariant
import com.android.seriesfinder.ui.theme.SurfaceVariant
import kotlinx.coroutines.delay

private const val SPLASH_DURATION_MILLIS = 1300L

@Composable
fun SplashScreen(onFinished: () -> Unit) {
    LaunchedEffect(Unit) {
        delay(SPLASH_DURATION_MILLIS)
        onFinished()
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(
                Brush.radialGradient(
                    colors = listOf(SurfaceVariant, Background),
                    radius = 900f,
                ),
            ),
        contentAlignment = Alignment.Center,
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            SeriesLogo(modifier = Modifier.size(104.dp))
            androidx.compose.foundation.layout.Spacer(Modifier.height(18.dp))
            Text(
                text = buildAnnotatedString {
                    withStyle(SpanStyle(color = OnBackground, fontWeight = FontWeight.ExtraBold)) {
                        append("Series")
                    }
                    withStyle(SpanStyle(color = Amber, fontWeight = FontWeight.ExtraBold)) {
                        append("Finder")
                    }
                },
                fontSize = 22.sp,
            )
            androidx.compose.foundation.layout.Spacer(Modifier.height(6.dp))
            Text(
                text = "BUSCA · DESCUBRE · MIRA",
                color = OnSurfaceVariant,
                fontSize = 10.sp,
                letterSpacing = 2.sp,
            )
        }
    }
}

/**
 * Logo dibujado con Canvas: una tele con antenas y una lupa, en ámbar.
 * Deja claro que la app es un buscador de series.
 */
@Composable
private fun SeriesLogo(modifier: Modifier = Modifier) {
    Canvas(modifier = modifier) {
        val w = size.width
        val h = size.height
        val stroke = w * 0.045f
        val amber = Amber
        val screenBg = Background

        // Cuerpo de la tele (rectángulo redondeado)
        val bodyLeft = w * 0.08f
        val bodyTop = h * 0.30f
        val bodyW = w * 0.66f
        val bodyH = h * 0.52f
        drawRoundRect(
            color = amber,
            topLeft = Offset(bodyLeft, bodyTop),
            size = Size(bodyW, bodyH),
            cornerRadius = androidx.compose.ui.geometry.CornerRadius(w * 0.08f, w * 0.08f),
            style = Stroke(width = stroke),
        )

        // Antenas
        drawLine(
            color = amber,
            start = Offset(bodyLeft + bodyW * 0.28f, bodyTop),
            end = Offset(bodyLeft + bodyW * 0.14f, h * 0.12f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
        drawLine(
            color = amber,
            start = Offset(bodyLeft + bodyW * 0.62f, bodyTop),
            end = Offset(bodyLeft + bodyW * 0.78f, h * 0.12f),
            strokeWidth = stroke,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )

        // Botón de play dentro de la pantalla
        val triLeft = bodyLeft + bodyW * 0.22f
        val triTop = bodyTop + bodyH * 0.28f
        val triH = bodyH * 0.44f
        val play = Path().apply {
            moveTo(triLeft, triTop)
            lineTo(triLeft, triTop + triH)
            lineTo(triLeft + triH * 0.9f, triTop + triH / 2f)
            close()
        }
        drawPath(play, color = amber)

        // Lupa (círculo relleno de fondo + borde ámbar) sobre la esquina
        val lensCenter = Offset(w * 0.74f, h * 0.70f)
        val lensRadius = w * 0.15f
        drawCircle(color = screenBg, radius = lensRadius + stroke, center = lensCenter)
        drawCircle(
            color = amber,
            radius = lensRadius,
            center = lensCenter,
            style = Stroke(width = stroke * 1.1f),
        )
        // Mango de la lupa
        drawLine(
            color = amber,
            start = Offset(lensCenter.x + lensRadius * 0.7f, lensCenter.y + lensRadius * 0.7f),
            end = Offset(w * 0.96f, h * 0.92f),
            strokeWidth = stroke * 1.3f,
            cap = androidx.compose.ui.graphics.StrokeCap.Round,
        )
    }
}
