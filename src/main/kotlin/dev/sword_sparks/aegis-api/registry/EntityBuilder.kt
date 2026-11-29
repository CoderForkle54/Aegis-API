package dev.sword_sparks.dimiourgos.registry

import net.minecraft.core.registries.BuiltInRegistries
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level

/** Builder for entity types — inspired by Fragmentum's declarative entity config. */
class EntityBuilder<T : Entity>(internal val key: ResourceLocation) {

    var dimensions: EntityDimensions = EntityDimensions.scalable(0.6f, 1.8f)
    var fireImmune: Boolean = false
    var clientTrackingRange: Int = 8
    var updateInterval: Int = 3
    var summonable: Boolean = true

    internal var factory: (EntityType<T>, Level) -> T? = null
    internal var attributes: AttributeSupplier? = null
    internal var rendererFactory: (() -> Any)? = null   // e.g. GeoModelRenderer supplier
    internal var spawnPlacement: SpawnPlacement? = null

    data class SpawnPlacement(
        val heightMap: PlacementType,
        val mobCategory: MobCategory,
        val predicate: (Level, net.minecraft.core.BlockPos) -> Boolean
    )

    @Suppress("UNCHECKED_CAST")
    fun factory(block: (EntityType<T>, Level) -> T) { factory = block }

    fun attributes(base: Class<out LivingEntity>, configure: MutableAttributeModifiersBuilder.() -> Unit) {
        val b = base.getDeclaredField("dummy") // placeholder; real impl uses AttributeSupplier.Builder
        @Suppress("UNUSED_EXPRESSION")
        b
        val builder = Monster.createMonsterAttributes()
        configure(MutableAttributeModifiersBuilder(builder))
        attributes = builder.build()
    }

    fun renderer(supplier: () -> Any) { rendererFactory = supplier }

    fun spawns(type: PlacementType, category: MobCategory,
               condition: (Level, net.minecraft.core.BlockPos) -> Boolean) {
        spawnPlacement = SpawnPlacement(type, category, condition)
    }

    internal fun bindAttributes() {
        attributes?.let { FabricLikeUtil.registerAttributes(key, it) }
    }

    internal fun build(): EntityType<T> = EntityType.Builder
        .create(factory!!, MobCategory.MISC)
        .sized(dimensions.width, dimensions.height)
        .clientTrackingRange(clientTrackingRange)
        .updateInterval(updateInterval)
        .fireImmune()
        .build(key.toString())
}

/** Small helper facade so mods never touch raw attribute builders directly. */
class MutableAttributeModifiersBuilder(private val delegate: AttributeSupplier.Builder) {
    infix fun net.minecraft.world.entity.ai.attributes.Attribute.at(value: Double) {
        delegate.add(this, value)
    }
}

internal object FabricLikeUtil {
    fun registerAttributes(id: ResourceLocation, supplier: AttributeSupplier) {
        // Loader adapter resolves: modifyEntityAttributes / EntityAttributeCreationEvent
    }
}
