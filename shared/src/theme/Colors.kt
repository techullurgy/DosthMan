package com.techullurgy.dosthman.shared.theme

import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.ui.graphics.Color

// Layered-glass palette: brand orange accent on deep warm charcoal, with
// stacked surface tones so panels read as floating cards without hard dividers.
val DosthManPrimary = Color(0xFFF24C00)
val DosthManOnPrimary = Color(0xFF1E0700)
val DosthManPrimaryContainer = Color(0xFF5A1C00)
val DosthManOnPrimaryContainer = Color(0xFFFFDBCF)

// Deeper brand orange: end stop of brand gradients so a white mark stays readable in both themes.
val DosthManPrimaryDeep = Color(0xFFB83700)

val DosthManSecondary = Color(0xFFE7BEAF)
val DosthManOnSecondary = Color(0xFF442A20)
val DosthManSecondaryContainer = Color(0xFF3A2A24)
val DosthManOnSecondaryContainer = Color(0xFFFFDBCF)

val DosthManTertiary = Color(0xFF41ECC4)
val DosthManOnTertiary = Color(0xFF021712)
val DosthManTertiaryContainer = Color(0xFF064133)
val DosthManOnTertiaryContainer = Color(0xFFBEF9EB)

val DosthManBackground = Color(0xFF0D0C0B)
val DosthManOnBackground = Color(0xFFF5F2F0)

val DosthManSurface = Color(0xFF151311)
val DosthManOnSurface = Color(0xFFF5F2F0)
val DosthManSurfaceVariant = Color(0xFF221F1C)
val DosthManOnSurfaceVariant = Color(0xFFCDB9AF)

val DosthManSurfaceContainerLowest = Color(0xFF090807)
val DosthManSurfaceContainerLow = Color(0xFF151311)
val DosthManSurfaceContainer = Color(0xFF1B1916)
val DosthManSurfaceContainerHigh = Color(0xFF232019)
val DosthManSurfaceContainerHighest = Color(0xFF2D2924)

val DosthManOutline = Color(0xFF8F7E76)
val DosthManOutlineVariant = Color(0xFF3B3430)

val DosthManError = Color(0xFFFFB4AB)
val DosthManOnError = Color(0xFF690005)
val DosthManErrorContainer = Color(0xFF4A0A10)
val DosthManOnErrorContainer = Color(0xFFFFDAD6)

// Semantic status colours used by response status pills.
val DosthManSuccess = Color(0xFF4FDE94)
val DosthManWarning = Color(0xFFF8A663)
val DosthManInfo = Color(0xFF64D2FF)

val DosthManDarkColorScheme = darkColorScheme(
    primary = DosthManPrimary,
    onPrimary = DosthManOnPrimary,
    primaryContainer = DosthManPrimaryContainer,
    onPrimaryContainer = DosthManOnPrimaryContainer,
    secondary = DosthManSecondary,
    onSecondary = DosthManOnSecondary,
    secondaryContainer = DosthManSecondaryContainer,
    onSecondaryContainer = DosthManOnSecondaryContainer,
    tertiary = DosthManTertiary,
    onTertiary = DosthManOnTertiary,
    tertiaryContainer = DosthManTertiaryContainer,
    onTertiaryContainer = DosthManOnTertiaryContainer,
    background = DosthManBackground,
    onBackground = DosthManOnBackground,
    surface = DosthManSurface,
    onSurface = DosthManOnSurface,
    surfaceVariant = DosthManSurfaceVariant,
    onSurfaceVariant = DosthManOnSurfaceVariant,
    surfaceContainerLowest = DosthManSurfaceContainerLowest,
    surfaceContainerLow = DosthManSurfaceContainerLow,
    surfaceContainer = DosthManSurfaceContainer,
    surfaceContainerHigh = DosthManSurfaceContainerHigh,
    surfaceContainerHighest = DosthManSurfaceContainerHighest,
    outline = DosthManOutline,
    outlineVariant = DosthManOutlineVariant,
    error = DosthManError,
    onError = DosthManOnError,
    errorContainer = DosthManErrorContainer,
    onErrorContainer = DosthManOnErrorContainer,
)

// Light palette: the same brand orange on warm off-white. Surface tiers step from white
// (lowest) to warm grey (highest) so cards still read as layered without hard dividers.
val DosthManLightColorScheme = lightColorScheme(
    primary = DosthManPrimary,
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFFFDBCF),
    onPrimaryContainer = Color(0xFF3A0A00),
    secondary = Color(0xFF8A5140),
    onSecondary = Color(0xFFFFFFFF),
    secondaryContainer = Color(0xFFFFE9E2),
    onSecondaryContainer = Color(0xFF3A1F15),
    tertiary = Color(0xFF00695A),
    onTertiary = Color(0xFFFFFFFF),
    tertiaryContainer = Color(0xFFBEF9EB),
    onTertiaryContainer = Color(0xFF002019),
    background = Color(0xFFFFFBF8),
    onBackground = Color(0xFF201A17),
    surface = Color(0xFFFFFBF8),
    onSurface = Color(0xFF201A17),
    surfaceVariant = Color(0xFFF7E9E1),
    onSurfaceVariant = Color(0xFF5A4B44),
    surfaceContainerLowest = Color(0xFFFFFFFF),
    surfaceContainerLow = Color(0xFFFFF5F0),
    surfaceContainer = Color(0xFFFCEFE8),
    surfaceContainerHigh = Color(0xFFF7E8E0),
    surfaceContainerHighest = Color(0xFFF0DED5),
    outline = Color(0xFF85706A),
    outlineVariant = Color(0xFFE3D1C8),
    error = Color(0xFFBA1A1A),
    onError = Color(0xFFFFFFFF),
    errorContainer = Color(0xFFFFDAD6),
    onErrorContainer = Color(0xFF410002),
)

enum class ColorToken(val color: Color, val contentColor: Color) {
    Green50(Color(0xFFEAFBF2), Color.Black),
    Green100(Color(0xFFC3F4DA), Color.Black),
    Green200(Color(0xFF9CECC3), Color.Black),
    Green300(Color(0xFF76E5AC), Color.Black),
    Green400(Color(0xFF4FDE94), Color.Black),
    Green500(Color(0xFF29D67D), Color.Black),
    Green600(Color(0xFF21B066), Color.White),
    Green700(Color(0xFF1A8950), Color.White),
    Green800(Color(0xFF136339), Color.White),
    Green900(Color(0xFF0B3C23), Color.White),
    Green950(Color(0xFF04150C), Color.White),

    Orange50(Color(0xFFFEF1E7), Color.Black),
    Orange100(Color(0xFFFCD8BB), Color.Black),
    Orange200(Color(0xFFFABF8F), Color.Black),
    Orange300(Color(0xFFF8A663), Color.Black),
    Orange400(Color(0xFFF68D37), Color.Black),
    Orange500(Color(0xFFF2730C), Color.Black),
    Orange600(Color(0xFFC85F09), Color.White),
    Orange700(Color(0xFF9C4A07), Color.White),
    Orange800(Color(0xFF703505), Color.White),
    Orange900(Color(0xFF442003), Color.White),
    Orange950(Color(0xFF180C01), Color.White),

    Yellow50(Color(0xFFFEFDE7), Color.Black),
    Yellow100(Color(0xFFFCFBBB), Color.Black),
    Yellow200(Color(0xFFFAF88F), Color.Black),
    Yellow300(Color(0xFFF8F563), Color.Black),
    Yellow400(Color(0xFFF6F237), Color.Black),
    Yellow500(Color(0xFFF2EE0C), Color.Black),
    Yellow600(Color(0xFFC8C509), Color.White),
    Yellow700(Color(0xFF9C9907), Color.White),
    Yellow800(Color(0xFF706E05), Color.White),
    Yellow900(Color(0xFF444303), Color.White),
    Yellow950(Color(0xFF181801), Color.White),

    Teal50(Color(0xFFE8FDF8), Color.Black),
    Teal100(Color(0xFFBEF9EB), Color.Black),
    Teal200(Color(0xFF94F4DE), Color.Black),
    Teal300(Color(0xFF6AF0D1), Color.Black),
    Teal400(Color(0xFF41ECC4), Color.Black),
    Teal500(Color(0xFF17E8B7), Color.Black),
    Teal600(Color(0xFF13BE96), Color.White),
    Teal700(Color(0xFF0F9575), Color.White),
    Teal800(Color(0xFF0B6B54), Color.White),
    Teal900(Color(0xFF064133), Color.White),
    Teal950(Color(0xFF021712), Color.White),

    Pink50(Color(0xFFFCE8FD), Color.Black),
    Pink100(Color(0xFFF7BEF9), Color.Black),
    Pink200(Color(0xFFF194F4), Color.Black),
    Pink300(Color(0xFFEC6AF0), Color.Black),
    Pink400(Color(0xFFE641EC), Color.Black),
    Pink500(Color(0xFFE117E8), Color.Black),
    Pink600(Color(0xFFB913BE), Color.White),
    Pink700(Color(0xFF900F95), Color.White),
    Pink800(Color(0xFF680B6B), Color.White),
    Pink900(Color(0xFF3F0641), Color.White),
    Pink950(Color(0xFF170217), Color.White),

    Red50(Color(0xFFFDE8EC), Color.Black),
    Red100(Color(0xFFF9BECB), Color.Black),
    Red200(Color(0xFFF494A9), Color.Black),
    Red300(Color(0xFFF06A87), Color.Black),
    Red400(Color(0xFFEC4166), Color.Black),
    Red500(Color(0xFFE81744), Color.Black),
    Red600(Color(0xFFBE1338), Color.White),
    Red700(Color(0xFF950F2C), Color.White),
    Red800(Color(0xFF6B0B1F), Color.White),
    Red900(Color(0xFF410613), Color.White),
    Red950(Color(0xFF170207), Color.White),

    Blue50(Color(0xFFEAE7FD), Color.Black),
    Blue100(Color(0xFFC3BCFA), Color.Black),
    Blue200(Color(0xFF9D91F7), Color.Black),
    Blue300(Color(0xFF7766F4), Color.Black),
    Blue400(Color(0xFF513BF1), Color.Black),
    Blue500(Color(0xFF2911ED), Color.Black),
    Blue600(Color(0xFF230EC4), Color.White),
    Blue700(Color(0xFF1B0B99), Color.White),
    Blue800(Color(0xFF14086E), Color.White),
    Blue900(Color(0xFF0C0543), Color.White),
    Blue950(Color(0xFF040218), Color.White),

    Purple50(Color(0xFFF4E8FD), Color.Black),
    Purple100(Color(0xFFE1BEF9), Color.Black),
    Purple200(Color(0xFFCE94F4), Color.Black),
    Purple300(Color(0xFFBB6AF0), Color.Black),
    Purple400(Color(0xFFA841EC), Color.Black),
    Purple500(Color(0xFF961CE8), Color.Black),
    Purple600(Color(0xFF7A13BE), Color.White),
    Purple700(Color(0xFF5F0F95), Color.White),
    Purple800(Color(0xFF440B6B), Color.White),
    Purple900(Color(0xFF2A0641), Color.White),
    Purple950(Color(0xFF0F0217), Color.White),

    NeutralBlack50(Color(0xFF383331), Color.White),
    NeutralBlack100(Color(0xFF3F3A38), Color.White),
    NeutralBlack200(Color(0xFF464140), Color.White),
    NeutralBlack300(Color(0xFF4D4947), Color.White),
    NeutralBlack400(Color(0xFF54504F), Color.White),
    NeutralBlack500(Color(0xFF5B5857), Color.White),
    NeutralBlack600(Color(0xFF62605F), Color.White),
    NeutralBlack700(Color(0xFF696867), Color.White),
    NeutralBlack800(Color(0xFF71706F), Color.White),
    NeutralBlack900(Color(0xFF787878), Color.White),
    NeutralBlack950(Color(0xFF808080), Color.White),

    NeutralWhite50(Color(0xFFFFFEFE), Color.Black),
    NeutralWhite100(Color(0xFFFEFDFC), Color.Black),
    NeutralWhite200(Color(0xFFFEFCFB), Color.Black),
    NeutralWhite300(Color(0xFFFEFBF9), Color.Black),
    NeutralWhite400(Color(0xFFFDFAF8), Color.Black),
    NeutralWhite500(Color(0xFFFDF9F6), Color.Black),
    NeutralWhite600(Color(0xFFFCF8F5), Color.Black),
    NeutralWhite700(Color(0xFFFCF7F3), Color.Black),
    NeutralWhite800(Color(0xFFFCF6F2), Color.Black),
    NeutralWhite900(Color(0xFFFBF5F0), Color.Black),
    NeutralWhite950(Color(0xFFFBF4EF), Color.Black),

    NeutralTransparent(Color(0x00000000), Color.Black)
}
