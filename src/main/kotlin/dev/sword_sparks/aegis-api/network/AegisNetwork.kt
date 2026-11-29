package dev.sword_saprks.aegis-api.network;

import net.minecraft.resources.ResourceLocation
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.level.Level

/**
 * Channel plumbing. The loader adapter calls [registerAll] once during
 * common setup; consumers only ever call the send helpers.
 */
object AegisNetwork {

	private val channelIds = mutableListOf<ResourceLocation>()
	private val pendingInfos = mutableListOf<PacketPayload.Info<*>>()

	/** Register a payload type — idempotent. */
	fun register(info: PacketPayload.Info<*>, channelId: ResourceLocation) {
		if (pendingInfos.any { it.type == info.type }) return
		pendingInfos += info
		channelIds += channelId
		// Loader adapter maps this to:
		//  1.20.1 — SimpleChannel / PayloadRegistrar registration
		//  1.21.1 — RegisterPayloadHandlersEvent + registrar(info.type.kt, codec, handler)
	}

	fun registerAll(channelId: ResourceLocation, infos: Iterable<PacketPayload.Info<*>>) {
		infos.forEach { register(it, channelId) }
	}

	/* ------------------------- send helpers ------------------------- */

	/** Client → server. */
	fun <T : PacketPayload> sendToServer(payload: T) {
		// adapter: CHANNEL.sendToServer(...) (1.20.1) / PacketDistributor.sendToServer(...) (1.21)
	}

	/** Server → one player. */
	fun <T : PacketPayload> sendToPlayer(player: ServerPlayer, payload: T) {
	}

	/** Server → everyone tracking the given level. */
	fun <T : PacketPayload> broadcast(level: Level, payload: T) {
	}

	/** Server → everyone tracking the entity (e.g. animation sync). */
	fun <T : PacketPayload> sendToTrackers(tracked: net.minecraft.world.entity.Entity, payload: T) {
	}

	internal fun boundInfos(): List<PacketPayload.Info<*>> = pendingInfos
}
```

---

## Example packet (consumer side)

```kotlin
package com.example.packet

import com.aegis.api.network.AegisNetwork
import com.aegis.api.network.PacketPayload
import net.minecraft.network.FriendlyByteBuf
import net.minecraft.resources.ResourceLocation
import net.minecraft.world.entity.player.Player
import java.util.function.BiConsumer
import java.util.function.Function

data class SyncSentinelEnergyPayload(val entityId: Int, val energy: Float) : PacketPayload {

	override fun info(): Info<*> = INFO

	companion object {
		val ID = ResourceLocation.fromNamespaceAndPath("examplemod", "sync_sentinel_energy")

		val INFO = Info(
			SyncSentinelEnergyPayload::class.java,
			BiConsumer { p, buf: FriendlyByteBuf -> buf.writeInt(p.entityId); buf.writeFloat(p.energy) },
			Function { buf: FriendlyByteBuf -> SyncSentinelEnergyPayload(buf.readInt(), buf.readFloat()) },
			BiConsumer { player: Player, p ->
				player.level().getEntity(p.entityId)?.let { /* apply energy sync */ }
			}
		)
	}
}

fun registerPackets() = AegisNetwork.registerAll(
	ResourceLocation.fromNamespaceAndPath("examplemod", "main"),
	listOf(SyncSentinelEnergyPayload.INFO)
)
