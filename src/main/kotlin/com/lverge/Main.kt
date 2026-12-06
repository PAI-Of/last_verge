package com.lverge

import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import net.fabricmc.fabric.api.networking.v1.*
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import java.util.UUID
import net.minecraft.world.effect.*


private val already_told = mutableSetOf<UUID>()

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
		}
	}
	fun id(path: String): Identifier {
		return Identifier.fromNamespaceAndPath(MOD_ID, path)
	}
}
