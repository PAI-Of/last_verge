package com.lverge

import java.util.UUID
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.effect.*
import net.minecraft.core.BlockPos
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.networking.v1.*
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents

private val already_told = mutableSetOf<UUID>()

fun playerDeathListener() {
	ServerLivingEntityEvents.AFTER_DEATH.register {
		entity, damageSource ->
		if (entity !is ServerPlayer) return@register
		
		val pos: BlockPos = entity.blockPosition()
		val exactPos = entity.position()
		val dimention = entity.level()
		
		// expecting it is a player
	 	entity.sendSystemMessage(Component.literal("Player died at: $pos"))
	}
}

fun lowHealthChecker(){
	ServerTickEvents.END_SERVER_TICK.register { server ->
		for (player in server.playerList.players) {
			val onVerge = player.isAlive && player.health <= 6.0f
			if (onVerge && already_told.add(player.uuid)){
				player.sendSystemMessage(Component.literal("Given Buff! RUN!"))
				
				player.addEffect(MobEffectInstance(MobEffects.HASTE, 100, 1, true, false))
				player.addEffect(MobEffectInstance(MobEffects.SPEED, 100, 1, true, false))
				player.addEffect(MobEffectInstance(MobEffects.STRENGTH, 100, 1, true, false))
			
			} else if (!onVerge){
				already_told.remove(player.uuid)
			}
		}
	}	
}

object Main : ModInitializer {
	const val MOD_ID = "last-verge"

	override fun onInitialize() {
		ServerPlayConnectionEvents.JOIN.register {
			handler, sender, server ->
			val player: ServerPlayer = handler.player
			player.sendSystemMessage(Component.literal("Welcome to Last Verge!"))
			val currentHp: Float = player.health
			lowHealthChecker()
			playerDeathListener()
		}
	}
	fun id(path: String): Identifier {
		return Identifier.fromNamespaceAndPath(MOD_ID, path)
	}
}
