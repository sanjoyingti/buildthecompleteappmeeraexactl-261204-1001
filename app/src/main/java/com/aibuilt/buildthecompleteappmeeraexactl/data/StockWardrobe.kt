package com.aibuilt.buildthecompleteappmeeraexactl.data

import com.aibuilt.buildthecompleteappmeeraexactl.model.Slot
import com.aibuilt.buildthecompleteappmeeraexactl.model.WearItem

/** Bundled stock. Always available, no download needed. */
object StockWardrobe {

    private fun item(id: String, name: String, slot: Slot, color: Long) =
        WearItem(id = "stock_$id", name = name, slot = slot, stock = true, colorArgb = color)

    val items: List<WearItem> = listOf(
        item("vibrator", "vibrator", Slot.INTERNAL, 0xFFE8657F),
        item("sundress", "sundress", Slot.BODY, 0xFFE58AA6),
        item("party_dress", "party dress", Slot.BODY, 0xFF8B2E52),
        item("casual_top", "top and skirt", Slot.BODY, 0xFF6FA8DC),
        item("nightdress", "nightdress", Slot.BODY, 0xFFC9B7E8),
        item("sports_wear", "sports wear", Slot.BODY, 0xFF4FB3A5),
        item("swimwear", "swimsuit", Slot.BODY, 0xFFE2555F),
        item("hat", "hat", Slot.HEAD, 0xFFF3D27A),
        item("glasses", "glasses", Slot.FACE, 0xFF2B2B33),
        item("handbag", "handbag", Slot.HAND, 0xFF6B3F2A),
        item("rose", "rose", Slot.HAND, 0xFFD8385B),
        item("phone", "phone", Slot.HAND, 0xFF1F1F25),
        item("cup", "cup", Slot.HAND, 0xFFEDE3D8)
    )

    fun bySlug(slug: String): WearItem? =
        items.firstOrNull { it.name == slug || it.id == "stock_$slug" || it.name.contains(slug, true) }

    fun slotFor(slug: String): Slot = when {
        slug.contains("hat") || slug.contains("cap") || slug.contains("crown") -> Slot.HEAD
        slug.contains("glass") || slug.contains("specs") -> Slot.FACE
        slug.contains("dress") || slug.contains("skirt") || slug.contains("top") ||
            slug.contains("shirt") || slug.contains("wear") || slug.contains("suit") || slug.contains("gown") -> Slot.BODY
        slug.contains("vibrat") || slug.contains("toy") || slug.contains("plug") -> Slot.INTERNAL
        slug.contains("bag") || slug.contains("rose") || slug.contains("cup") || slug.contains("phone") ||
            slug.contains("book") || slug.contains("wand") -> Slot.HAND
        slug.contains("wing") || slug.contains("cape") || slug.contains("backpack") -> Slot.BACK
        else -> Slot.HAND
    }
}
