package fyi.nearly.core.spatial

/**
 * Maps proximity to a pulse interval for tracking feedback.
 * The closer you are, the faster the ticks — but the phone stays sparse so a
 * hunt does not buzz continuously. Returns null when there's nothing useful
 * to signal, so the device stays silent rather than vibrating aimlessly.
 */
object HapticCadence {
    const val FAR_MS = 2400L   // rare ticks when barely warm
    const val NEAR_MS = 700L   // still distinct when close, never a continuous buzz
    const val SILENT_BELOW = 0.12f

    fun intervalMs(proximity: Float): Long? {
        if (proximity < SILENT_BELOW) return null
        val p = proximity.coerceIn(0f, 1f)
        return (FAR_MS - (FAR_MS - NEAR_MS) * p).toLong().coerceIn(NEAR_MS, FAR_MS)
    }
}
