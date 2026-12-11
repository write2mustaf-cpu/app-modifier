package com.webtoapp.core.appmodifier

enum class ButtonShape {
    CIRCLE,
    SQUARE,
    CAPSULE
}

data class ButtonDesign(
    val shape: ButtonShape = ButtonShape.CIRCLE,
    val text: String = "",
    val iconPath: String? = null,
    val colorStart: String = "#5B3FD1",
    val colorEnd: String = "#8B5CF6",
    val borderColor: String = "#40FFFFFF",
    val borderWidthDp: Int = 1,
    val elevationDp: Int = 6,
    val pressAnimation: Boolean = true,
    val idleFade: Boolean = true
) {

    fun normalized(): ButtonDesign = copy(
        shape = shape,
        text = text.take(24),
        borderWidthDp = borderWidthDp.coerceIn(0, 8),
        elevationDp = elevationDp.coerceIn(0, 24),
        colorStart = sanitizeColor(colorStart, "#5B3FD1"),
        colorEnd = sanitizeColor(colorEnd, "#8B5CF6"),
        borderColor = sanitizeColor(borderColor, "#40FFFFFF")
    )

    private fun sanitizeColor(value: String, fallback: String): String {
        val trimmed = value.trim()
        if (!COLOR_PATTERN.matches(trimmed)) return fallback
        return trimmed.uppercase()
    }

    companion object {
        private val COLOR_PATTERN = Regex("^#([0-9a-fA-F]{6}|[0-9a-fA-F]{8})$")

        val PRESETS: List<Pair<String, ButtonDesign>> = listOf(
            "default" to ButtonDesign(),
            "minimal" to ButtonDesign(
                shape = ButtonShape.CIRCLE,
                colorStart = "#FF1F2933",
                colorEnd = "#FF111827",
                borderColor = "#33FFFFFF",
                elevationDp = 4,
                idleFade = true
            ),
            "pill" to ButtonDesign(
                shape = ButtonShape.CAPSULE,
                text = "Menu",
                colorStart = "#FF0EA5E9",
                colorEnd = "#FF2563EB",
                borderColor = "#40FFFFFF",
                elevationDp = 8
            ),
            "tile" to ButtonDesign(
                shape = ButtonShape.SQUARE,
                colorStart = "#FF10B981",
                colorEnd = "#FF059669",
                borderColor = "#33FFFFFF",
                borderWidthDp = 2,
                elevationDp = 6
            )
        )
    }
}
