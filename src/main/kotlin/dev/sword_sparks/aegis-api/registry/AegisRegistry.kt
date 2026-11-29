package dev.sword_sparks.aegis-api.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.core.particles.ParticleType;

/**
 * Declarative, Fragmentum-style registry. Everything is expressed as a
 * builder lambda — no static initializer noise.
 */
class AegisRegistry(val modId: String) {

    internal val entities = mutableMapOf<String, EntityBuilder<*>>()
    internal val blocks   = mutableMapOf<String, BlockBuilder>()
    internal val items    = mutableMapOf<String, ItemBuilder>()
    internal val blockEntities = mutableMapOf<String, BlockEntityBuilder>()
    internal val particles = mutableMapOf<String, ParticleBuilder>()

    fun <T : net.minecraft.world.entity.Entity> entity(
        name: String,
        configure: EntityBuilder<T>.() -> Unit
    ): EntityBuilder<T> {
        val builder = EntityBuilder<T>(key(name))
        builder.configure()
        entities[name] = builder
        return builder
    }

    fun block(name: String, configure: BlockBuilder.() -> Unit): BlockBuilder {
        val builder = BlockBuilder(key(name))
        builder.configure()
        blocks[name] = builder
        return builder
    }

    fun item(name: String, configure: ItemBuilder.() -> Unit): ItemBuilder {
        val builder = ItemBuilder(key(name))
        builder.configure()
        items[name] = builder
        return builder
    }

    fun blockEntity(name: String, configure: BlockEntityBuilder.() -> Unit): BlockEntityBuilder {
        val builder = BlockEntityBuilder(key(name))
        builder.configure()
        blockEntities[name] = builder
        return builder
    }

    fun particle(name: String, configure: ParticleBuilder.() -> Unit): ParticleBuilder {
        val builder = ParticleBuilder(key(name))
        builder.configure()
        particles[name] = builder
        return builder
    }

    fun key(name: String): ResourceLocation = ResourceLocation.fromNamespaceAndPath(modId, name)

    /* -------- platform binding hooks (called by Aegis during setup) -------- */

    internal fun bindAttributesAndPlacements() {
        entities.values.forEach(EntityBuilder<*>::bindAttributes)
    }

    internal fun bindRenderers(renderers: com.aegis.api.render.AegisRenderers) {
        entities.values.forEach { renderers.register(it.key, it.rendererFactory) }
        blocks.values.forEach { renderers.registerBlock(it.key, it.renderLayer, it.rendererFactory) }
        particles.values.forEach { renderers.registerParticle(it.key, it.emissive) }
    }

    /** Collect every registered object for DeferredRegister submission. */
    fun collectEntityTypes(): Map<ResourceLocation, EntityType<*>> =
        entities.mapValues { (_, b) -> b.build() }

    fun collectBlocks(): Map<ResourceLocation, Block> =
        blocks.mapValues { (_, b) -> b.build() }

    fun collectItems(): Map<ResourceLocation, Item> =
        items.mapValues { (_, b) -> b.build() }

    fun collectBlockEntities(): Map<ResourceLocation, BlockEntityType<*>> =
        blockEntities.mapValues { (_, b) -> b.build() }

    fun collectParticles(): Map<ResourceLocation, ParticleType<*>> =
        particles.mapValues { (_, b) -> b.build() }
}
