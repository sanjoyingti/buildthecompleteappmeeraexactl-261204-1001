package com.aibuilt.buildthecompleteappmeeraexactl.ui.theme

import androidx.compose.ui.graphics.Color

/** Her chosen colours (indexes into the palettes below). */
data class Look(
    val outfitColor: Int = 0,
    val underwearColor: Int = 1
) {
    val outfit: Color get() = Palettes.outfit[outfitColor % Palettes.outfit.size]
    val underwear: Color get() = Palettes.underwear[underwearColor % Palettes.underwear.size]
}

object Palettes {
    val hair = listOf(
        Color(0xFF3B2A1E), Color(0xFF6B4A2A), Color(0xFF1E1A1A), Color(0xFFB0752E),
        Color(0xFFC9A15B), Color(0xFF8E3B2F), Color(0xFFE0C9A0), Color(0xFF5E2C6B)
    )
    val hairNames = listOf("Chestnut", "Caramel", "Black", "Honey", "Blonde", "Auburn", "Platinum", "Plum")

    val skin = listOf(
        Color(0xFFF9E2CE), Color(0xFFF3D3BC), Color(0xFFE8BE9E), Color(0xFFD9A87F),
        Color(0xFFC08B5F), Color(0xFF9A6A43), Color(0xFF6F4A2E)
    )
    val skinNames = listOf("Porcelain", "Fair", "Warm", "Golden", "Tan", "Bronze", "Deep")

    val outfit = listOf(
        Color(0xFFE75A8C), Color(0xFF9C6BB0), Color(0xFF4C7DE0), Color(0xFF2E9E7B),
        Color(0xFFE8A33D), Color(0xFFD9455A), Color(0xFFF4F0F3), Color(0xFF2B2B33)
    )
    val outfitNames = listOf("Rose", "Lilac", "Blue", "Green", "Amber", "Red", "Cream", "Black")

    val underwear = listOf(
        Color(0xFFE75A8C), Color(0xFFF4EFF2), Color(0xFF2B2B33), Color(0xFF9C6BB0), Color(0xFFD9455A)
    )
    val underwearNames = listOf("Rose", "White", "Black", "Lilac", "Red")

    val room = listOf(
        Color(0xFFF7E9E1), Color(0xFFEFE3F2), Color(0xFFE3EDF5), Color(0xFFE9EFE1),
        Color(0xFFFFF3E0), Color(0xFF2A2230)
    )
    val roomNames = listOf("Warm cream", "Soft lilac", "Cool blue", "Sage", "Peach", "Night")

    fun safe(list: List<Color>, index: Int): Color = list[index.coerceIn(0, list.size - 1)]
}
