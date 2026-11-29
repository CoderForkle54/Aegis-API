package dev.sword_sparks.aegis-api.registry

import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.*
import net.minecraft.world.entity.ai.attributes.AttributeSupplier
import net.minecraft.world.entity.monster.Monster
import net.minecraft.world.level.Level

class EntityBuilder<T : Entity>(internal val key: ResourceLocation) {

    var dimensions: EntityDimensions = EntityDimensions.scalable(0.6f, 1.8f)
    var fireImmune: Boolean = false
    var clientTrackingRange: Int = 8
    var updateInterval: Int = 3

    internal var factory: ((EntityType<T>, Level) -> T)? = null
    internal var attributes: AttributeSupplier? = null
    internal var rendererFactory: (() -> Any)? = null

    fun factory(block: (EntityType<T>, Level) -> T) { factory = block }

    fun attributes(configure: AttributeDSL.() -> Unit) {
        val builder = Monster.createMonsterAttributes()
        configure(AttributeDSL(builder))
        attributes = builder.build()
    }

    fun renderer(supplier: () -> Any) { rendererFactory = supplier }

    internal fun bindAttributes() { /* loader adapter: EntityAttributeCreationEvent */ }

    internal fun build(): EntityType<T> = EntityType.Builder
        .create(factory!!, MobCategory.MISC)
        .sized(dimensions.width, dimensions.height)
        .clientTrackingRange(clientTrackingRange)
        .updateInterval(updateInterval)
        .fireImmune()
        .build(key.toString())
}

class AttributeDSL(private val delegate: AttributeSupplier.Builder) {
    infix fun net.minecraft.world.entity.ai.attributes.Attribute.at(value: Double) {
        delegate.add(this, value)
    }
}
