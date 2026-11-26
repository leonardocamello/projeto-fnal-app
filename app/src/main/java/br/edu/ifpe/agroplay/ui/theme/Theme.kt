package br.edu.ifpe.agroplay.ui.theme

import android.app.Activity
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.platform.LocalView
import androidx.core.view.WindowCompat

private val DarkColorScheme = darkColorScheme(
    primary = ButtonWhite, // Botões principais em branco
    onPrimary = OnButtonDark, // Texto do botão em preto
    secondary = AgroGreen,
    onSecondary = OnButtonDark,
    background = BackgroundBlack,
    surface = SurfaceDark,
    onBackground = TextWhite,
    onSurface = TextWhite,
    outline = BorderGray,
    error = AgroGreenDark // Usando um tom de verde ou vermelho para erro? Manual diz "Mensagens claras", manteremos error padrão ou verde.
)

@Composable
fun AgroplayTheme(
    content: @Composable () -> Unit
) {
    val colorScheme = DarkColorScheme
    val view = LocalView.current
    
    if (!view.isInEditMode) {
        SideEffect {
            val window = (view.context as Activity).window
            window.statusBarColor = BackgroundBlack.toArgb()
            window.navigationBarColor = BackgroundBlack.toArgb()
            val controller = WindowCompat.getInsetsController(window, view)
            controller.isAppearanceLightStatusBars = false
        }
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = Typography,
        content = content
    )
}
