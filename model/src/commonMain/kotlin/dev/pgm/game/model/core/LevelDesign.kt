package dev.pgm.game.model.core

/**
 * Diseño de un nivel: lo que cambia de un nivel a otro.
 *
 * La estructura (6 vigas en zigzag, escaleras de los bordes) es la misma para que
 * la física y la IA de los barriles sigan siendo válidas; varían el ritmo,
 * las escaleras intermedias, la ambientación y dónde aparece el pez dorado.
 *
 * @property middleLadderShift desplazamiento de las escaleras intermedias respecto al centro.
 * @property spawnIntervalMs tiempo entre lanzamientos de barril.
 * @property ambientColor color ARGB que tiñe el fondo (ambientación del nivel).
 * @property powerUpPlatform viga (0..4) donde aparece el pez dorado.
 * @property powerUpX posición horizontal del pez dorado.
 * @property brokenMiddleLadders si las escaleras intermedias están rotas (solo para barriles):
 *   el gato tiene que cruzar cada viga entera hasta la escalera del extremo.
 */
data class LevelDesign(
    val name: String,
    val middleLadderShift: Float,
    val spawnIntervalMs: Long,
    val ambientColor: Long,
    val powerUpPlatform: Int,
    val powerUpX: Float,
    val brokenMiddleLadders: Boolean = true,
)

object LevelDesigns {

    private val designs = listOf(
        LevelDesign("NIGHT SHIFT", middleLadderShift = 80f, spawnIntervalMs = 2500, ambientColor = 0x4D000000, powerUpPlatform = 2, powerUpX = 300f, brokenMiddleLadders = false),
        LevelDesign("RUSTY SUNSET", middleLadderShift = -60f, spawnIntervalMs = 2150, ambientColor = 0x55B34700, powerUpPlatform = 1, powerUpX = 420f),
        LevelDesign("TOXIC FOG", middleLadderShift = 130f, spawnIntervalMs = 1850, ambientColor = 0x5527AE60, powerUpPlatform = 3, powerUpX = 200f),
        LevelDesign("BLOOD MOON", middleLadderShift = 0f, spawnIntervalMs = 1600, ambientColor = 0x608B0000, powerUpPlatform = 4, powerUpX = 330f),
    )

    /** Tras el nivel 4 se repiten los diseños, cada vuelta con barriles más seguidos y sin atajos. */
    fun forLevel(level: Int): LevelDesign {
        val index = (level - 1).coerceAtLeast(0)
        val base = designs[index % designs.size]
        val lap = index / designs.size
        return base.copy(
            spawnIntervalMs = (base.spawnIntervalMs - lap * 150L).coerceAtLeast(MIN_SPAWN_INTERVAL_MS),
            // Las escaleras intermedias solo están abiertas en el nivel 1, para aprender
            brokenMiddleLadders = base.brokenMiddleLadders || lap > 0,
        )
    }

    private const val MIN_SPAWN_INTERVAL_MS = 1000L
}
