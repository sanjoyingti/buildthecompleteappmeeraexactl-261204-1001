package com.aibuilt.buildthecompleteappmeeraexactl.model

/** Everything she owns out of the box. These are drawn by the engine, no files needed. */
object StockWardrobe {

    const val STOCK_PATH = "stock"

    val items: List<WearItem> = listOf(
        WearItem("stock_vibrator", "vibrator", WearSlot.INTERNAL, "Vibrator", STOCK_PATH, builtIn = true),
        WearItem("stock_hat", "hat", WearSlot.HAT, "Sun hat", STOCK_PATH, builtIn = true),
        WearItem("stock_glasses", "glasses", WearSlot.GLASSES, "Glasses", STOCK_PATH, builtIn = true),
        WearItem("stock_rose", "rose", WearSlot.HAND, "Rose", STOCK_PATH, builtIn = true),
        WearItem("stock_phone", "phone", WearSlot.HAND, "Phone", STOCK_PATH, builtIn = true),
        WearItem("stock_cup", "cup", WearSlot.HAND, "Cup", STOCK_PATH, builtIn = true),
        WearItem("stock_bag", "handbag", WearSlot.HAND, "Handbag", STOCK_PATH, builtIn = true),
        WearItem("stock_dress_red", "red dress", WearSlot.ON_BODY, "Red dress", STOCK_PATH, builtIn = true),
        WearItem("stock_dress_black", "black dress", WearSlot.ON_BODY, "Little black dress", STOCK_PATH, builtIn = true),
        WearItem("stock_skirt", "skirt and top", WearSlot.ON_BODY, "Skirt & top", STOCK_PATH, builtIn = true),
        WearItem("stock_night", "nightdress", WearSlot.ON_BODY, "Nightdress", STOCK_PATH, builtIn = true),
        WearItem("stock_swim", "swimsuit", WearSlot.ON_BODY, "Swimsuit", STOCK_PATH, builtIn = true),
        WearItem("stock_backpack", "backpack", WearSlot.BACK, "Backpack", STOCK_PATH, builtIn = true)
    )

    fun byName(name: String): WearItem? {
        val n = name.lowercase().trim()
        return items.firstOrNull { it.name == n }
            ?: items.firstOrNull { it.name.contains(n) || n.contains(it.name) }
            ?: items.firstOrNull { it.slot == slotFor(n) }
    }

    fun slotFor(name: String): WearSlot = when {
        name.contains("hat") || name.contains("cap") -> WearSlot.HAT
        name.contains("glasses") || name.contains("spectacle") -> WearSlot.GLASSES
        name.contains("vibrator") || name.contains("toy") -> WearSlot.INTERNAL
        name.contains("backpack") || name.contains("wings") -> WearSlot.BACK
        name.contains("dress") || name.contains("skirt") || name.contains("top") ||
            name.contains("suit") || name.contains("nightdress") || name.contains("swim") -> WearSlot.ON_BODY
        else -> WearSlot.HAND
    }
}
