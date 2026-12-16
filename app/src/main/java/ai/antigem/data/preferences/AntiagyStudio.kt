package ai.antigem.data.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue

/**
 * Antiagy Studio: the appearance settings Antiagy adds on top of the theme the user picked.
 *
 * They are applied at one choke point, [ai.antigem.theme.ThemeManager.colors], so every screen that reads the theme
 * gets them — the Studio page does not repaint anything itself. The values are Compose snapshot state, so changing one
 * recomposes what shows it, and they are saved in the app's own preferences file so they survive a restart (the same
 * pattern as [ReplyCostSetting]).
 *
 * Settings → Antiagy Studio writes these; nothing else should.
 */
object AntiagyStudio {

    private const val PREFS = "anti_gem_sync_prefs"
    private const val KEY_AMOLED = "studio_amoled"
    private const val KEY_ACCENT = "studio_accent"
    private const val KEY_GLASS = "studio_glass"
    private const val KEY_REDUCED_MOTION = "studio_reduced_motion"
    private const val KEY_ANIMATION_SPEED = "studio_animation_speed"

    /** The theme's own accent. */
    const val ACCENT_THEME = 0L

    private var sp: SharedPreferences? = null

    /** Pure black backgrounds and near-black surfaces while the app is on its dark side. */
    var amoled by mutableStateOf(false)
        private set

    /** ARGB accent that replaces the theme's primary/secondary, or [ACCENT_THEME] for the theme's own. */
    var accent by mutableStateOf(ACCENT_THEME)
        private set

    /** 1 = the theme's surfaces as designed, 0 = the most translucent they go. */
    var glass by mutableStateOf(1f)
        private set

    /** The app's own animations are switched off (the user asked for less motion). */
    var reducedMotion by mutableStateOf(false)
        private set

    /** Duration multiplier for the app's own animations: 0.5 = twice as fast, 1 = as shipped, 1.5 = slower. */
    var animationSpeed by mutableStateOf(1f)
        private set

    /** What the app's own animations should multiply their duration by (0 when reduced motion is on). */
    val motionDurationScale: Float get() = if (reducedMotion) 0f else animationSpeed

    /** Loads the saved values once; safe to call again. */
    fun init(context: Context) {
        if (sp != null) return
        val p = context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        sp = p
        amoled = p.getBoolean(KEY_AMOLED, false)
        accent = p.getLong(KEY_ACCENT, ACCENT_THEME)
        glass = p.getFloat(KEY_GLASS, 1f)
        reducedMotion = p.getBoolean(KEY_REDUCED_MOTION, false)
        animationSpeed = p.getFloat(KEY_ANIMATION_SPEED, 1f)
    }

    // The mutators are updateX, not setX: a `var` with a Compose delegate already generates setX on the JVM, and
    // two declarations with the same signature do not compile ("Platform declaration clash").
    fun updateAmoled(on: Boolean) {
        if (amoled == on) return
        amoled = on
        sp?.edit()?.putBoolean(KEY_AMOLED, on)?.apply()
    }

    fun updateAccent(argb: Long) {
        if (accent == argb) return
        accent = argb
        sp?.edit()?.putLong(KEY_ACCENT, argb)?.apply()
    }

    fun updateGlass(value: Float) {
        val v = value.coerceIn(0f, 1f)
        if (glass == v) return
        glass = v
        sp?.edit()?.putFloat(KEY_GLASS, v)?.apply()
    }

    fun updateReducedMotion(on: Boolean) {
        if (reducedMotion == on) return
        reducedMotion = on
        sp?.edit()?.putBoolean(KEY_REDUCED_MOTION, on)?.apply()
    }

    fun updateAnimationSpeed(value: Float) {
        val v = value.coerceIn(0.5f, 1.5f)
        if (animationSpeed == v) return
        animationSpeed = v
        sp?.edit()?.putFloat(KEY_ANIMATION_SPEED, v)?.apply()
    }

    /**
     * A number that changes whenever any Studio setting changes. [ai.antigem.theme.ThemeManager] keys its colour cache
     * on it: without that, switching AMOLED would keep serving the colours resolved before the switch.
     */
    fun cacheKey(): Int {
        var h = if (amoled) 1 else 0
        h = h * 31 + accent.hashCode()
        h = h * 31 + (glass * 1000f).toInt()
        h = h * 31 + if (reducedMotion) 1 else 0
        h = h * 31 + (animationSpeed * 1000f).toInt()
        return h
    }

    // ---------------------------------------------------------------- colours

    private fun argbOf(r: Int, g: Int, b: Int): Long =
        (0xFFL shl 24) or ((r.toLong() and 0xFF) shl 16) or ((g.toLong() and 0xFF) shl 8) or (b.toLong() and 0xFF)

    private fun red(c: Long) = ((c shr 16) and 0xFF).toInt()
    private fun green(c: Long) = ((c shr 8) and 0xFF).toInt()
    private fun blue(c: Long) = (c and 0xFF).toInt()

    private fun scaleRgb(c: Long, f: Float): Long = argbOf(
        (red(c) * f).toInt().coerceIn(0, 255),
        (green(c) * f).toInt().coerceIn(0, 255),
        (blue(c) * f).toInt().coerceIn(0, 255)
    )

    private fun blend(over: Long, under: Long, amount: Float): Long {
        val a = amount.coerceIn(0f, 1f)
        fun mix(x: Int, y: Int) = (x * a + y * (1f - a)).toInt().coerceIn(0, 255)
        return argbOf(mix(red(over), red(under)), mix(green(over), green(under)), mix(blue(over), blue(under)))
    }

    private fun withAlpha(c: Long, alpha: Float): Long {
        val a = (alpha.coerceIn(0f, 1f) * 255f).toInt().coerceIn(0, 255).toLong()
        return (a shl 24) or (c and 0x00FFFFFFL)
    }

    /** Surface tokens the glass setting thins out. `background` stays opaque on purpose. */
    private val GLASS_KEYS = listOf(
        "surface_container_lowest", "surface_container_low", "surface_container",
        "surface_container_high", "surface_container_highest", "card"
    )

    /** AMOLED blacks, from the background down through the container steps. */
    private val AMOLED_STEPS = listOf(
        "surface_container_lowest" to 0xFF000000L,
        "surface_container_low" to 0xFF050608L,
        "surface_container" to 0xFF08090CL,
        "surface_container_high" to 0xFF0D0F13L,
        "surface_container_highest" to 0xFF13161BL,
        "card" to 0xFF08090CL
    )

    /**
     * [colors] (a resolved theme's token map) with the Studio settings applied. Returns [colors] itself when no Studio
     * setting is active, so the common case allocates nothing and the caller can tell "unchanged" by identity.
     */
    fun applyTo(colors: Map<String, Long>, dark: Boolean): Map<String, Long> {
        val wantsAmoled = amoled && dark
        val wantsAccent = accent != ACCENT_THEME
        val wantsGlass = glass < 0.999f
        if (!wantsAmoled && !wantsAccent && !wantsGlass) return colors

        val out = LinkedHashMap(colors)
        val surface = out["surface"] ?: (if (dark) 0xFF101317L else 0xFFF7F8F8L)

        if (wantsAmoled) {
            out["background"] = 0xFF000000L
            out["surface"] = 0xFF000000L
            AMOLED_STEPS.forEach { (k, v) -> out[k] = v }
        }

        if (wantsAccent) {
            out["primary"] = accent
            out["secondary"] = scaleRgb(accent, 0.85f)
            out["inverse_primary"] = accent
            out["primary_container"] = blend(accent, out["surface"] ?: surface, 0.22f)
            out["secondary_container"] = blend(accent, out["surface"] ?: surface, 0.14f)
        }

        if (wantsGlass) {
            // 1 -> fully opaque, 0 -> 45% opaque: thin enough to read as glass over a wallpaper, still legible
            val alpha = 0.45f + 0.55f * glass
            GLASS_KEYS.forEach { k -> out[k]?.let { out[k] = withAlpha(it, alpha) } }
        }

        return out
    }
}
