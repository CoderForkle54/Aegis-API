package dev.sword_sparks.aegis-api;

import dev.sword_sparks.aegis-api.registry.AegisRegistry;
import dev.sword_sparks.aegis-api.render.AegisRenderers;
import dev.sword_sparks.aegis-api.particles.ParticleEngine;

/** Central entrypoint. Mods initialize once on mod construction. */
object Aegis {

    val RENDERERS = AegisRenderers()
    val PARTICLES = ParticleEngine()

    fun bootstrap(modId: String): AegisRegistry =
        AegisRegistry(modId).also { REGISTRIES += it }

    private val REGISTRIES = mutableListOf<AegisRegistry>()

    /** Called during client setup from the loader adapter. */
    fun onClientInit() {
        REGISTRIES.forEach { it.bindRenderers(RENDERERS) }
        PARTICLES.freeze()
    }

    /** Called during common setup from the loader adapter. */
    fun onCommonInit() {
        REGISTRIES.forEach { it.bindAttributesAndPlacements() }
    }
}
