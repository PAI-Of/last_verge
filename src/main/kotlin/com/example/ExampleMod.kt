package com.example

import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import net.fabricmc.fabric.api.networking.v1.*
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import java.util.UUID

private val already_told = mutableSetOf<UUID>()

fun lowHealthChecker(){
	ServerTickEvents.END_SERVER_TICK.register { server ->
		for (player in server.playerList.players) {
			val onVerge = player.isAlive && player.health <= 6.0f
			if (onVerge && already_told.add(player.uuid)){
				player.sendSystemMessage(Component.literal("gonna die"))
			} else if (!onVerge){
				already_told.remove(player.uuid)
			}
		}
	}	
}

object ExampleMod : ModInitializer {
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
