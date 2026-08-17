package com.maxrave.simpmusic.ui.theme

import androidx.compose.material3.ColorScheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.runtime.Composable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.sp
import com.maxrave.simpmusic.shiroikuma.ColorSlot
import com.maxrave.simpmusic.shiroikuma.LocalOngakuUi
import com.maxrave.simpmusic.shiroikuma.SkFonts
import org.jetbrains.compose.resources.Font
import simpmusic.composeapp.generated.resources.Res
import simpmusic.composeapp.generated.resources.poppins_medium

/** The app's text font: the device's own with "Use system font" on ([LocalSystemFont]), Poppins otherwise. */
@Composable
fun fontFamily(): FontFamily = if (LocalSystemFont.current) FontFamily.Default else poppinsFontFamily()

/** Poppins whatever the setting says, for designs drawn in it, such as the listening receipt. */
@Composable
fun poppinsFontFamily(): FontFamily =
    FontFamily(
        Font(Res.font.poppins_medium, FontWeight.Normal, FontStyle.Normal),
    )

/**
 * When true, [typo] keeps the original always-light text colors (pure white titles, #A8A8A8 body)
 * regardless of theme. Immersive screens drawn over dark artwork provide `true` so their text stays
 * readable at light theme. Everything else leaves it false and gets theme-aware colors.
 */
val LocalForceDarkText = staticCompositionLocalOf { false }

@Composable
fun typo(
    colorScheme: ColorScheme = MaterialTheme.colorScheme,
    forceDark: Boolean = LocalForceDarkText.current,
): Typography {
    val fontFamily = fontFamily()

    // Titles were pure white, everything else muted gray (#A8A8A8) in the old dark-only palette.
    // forceDark keeps that; otherwise both come from the scheme (theme-aware light/dark).
    //
    // shiroikuma fork: the forceDark pair is hardcoded and therefore invisible to any colour
    // scheme, which is what left every immersive screen white-on-grey while the app was otherwise
    // black-yellow. With our theme on, both come from the UI page's slots in both branches.
    val skUi = LocalOngakuUi.current
    val titleColor =
        when {
            skUi.enabled -> skUi.c(ColorSlot.TEXT)
            forceDark -> Color.White
            else -> colorScheme.onBackground
        }
    val bodyColor =
        when {
            skUi.enabled -> skUi.c(ColorSlot.TEXT_DIM)
            forceDark -> Color(0xFFA8A8A8)
            else -> colorScheme.onSurfaceVariant
        }

    // Right-to-left layouts only. Compose gives every paragraph the layout's direction unless told
    // otherwise (TextStyle.resolveTextDirection), so a Latin title or URL was laid out right-to-left:
    // its closing punctuation jumped to the front, and titles mixing Latin with Hebrew came out
    // scrambled. Content lets each paragraph take its direction from its own text. Content alone
    // would also move Latin text to the left edge, so Right keeps it on the layout's start edge,
    // where a TextView keeps it with gravity START.
    val rtl = LocalLayoutDirection.current == LayoutDirection.Rtl
    val textDirection = if (rtl) TextDirection.Content else TextDirection.Unspecified
    val textAlign = if (rtl) TextAlign.Right else TextAlign.Unspecified

    val typo =
        Typography(
            /***
             * This typo().is use for the title of the Playlist, Artist, Song, Album, etc. in Home, Mood, Genre, Playlist, etc.
             */
            titleSmall =
                TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = titleColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            titleMedium =
                TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = titleColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            titleLarge =
                TextStyle(
                    fontSize = 25.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = titleColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            bodySmall =
                TextStyle(
                    fontSize = 11.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            bodyMedium =
                TextStyle(
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            bodyLarge =
                TextStyle(
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            displayLarge =
                TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Normal,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            headlineMedium =
                TextStyle(
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            headlineLarge =
                TextStyle(
                    fontSize = 23.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            labelMedium =
                TextStyle(
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            labelSmall =
                TextStyle(
                    fontSize = 14.sp,
                    fontWeight = FontWeight.SemiBold,
                    fontFamily = fontFamily,
                    color = bodyColor,
                    textDirection = textDirection,
                    textAlign = textAlign,
                ),
            // ...
        )
    // shiroikuma fork: the UI page's font, size and weight, applied to every style in one place so
    // the whole app scales together rather than each screen deciding for itself. Off, upstream's
    // typography is returned untouched.
    val ui = skUi
    if (!ui.enabled) return typo
    val custom = SkFonts.family(ui.fontId)
    val scale = ui.fontScalePct / 100f

    fun TextStyle.sk(heavy: Boolean) =
        copy(
            fontFamily = custom ?: fontFamily,
            fontSize = fontSize * scale,
            fontWeight = FontWeight(if (heavy) ui.titleWeight else ui.fontWeight),
        )
    return typo.copy(
        titleSmall = typo.titleSmall.sk(true),
        titleMedium = typo.titleMedium.sk(true),
        titleLarge = typo.titleLarge.sk(true),
        bodySmall = typo.bodySmall.sk(false),
        bodyMedium = typo.bodyMedium.sk(false),
        bodyLarge = typo.bodyLarge.sk(false),
        displayLarge = typo.displayLarge.sk(false),
        headlineMedium = typo.headlineMedium.sk(true),
        headlineLarge = typo.headlineLarge.sk(true),
        labelMedium = typo.labelMedium.sk(true),
        labelSmall = typo.labelSmall.sk(true),
    )
}
