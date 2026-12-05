package com.example

import net.fabricmc.api.ModInitializer
import net.minecraft.resources.Identifier
import org.slf4j.Logger
import org.slf4j.LoggerFactory
import net.fabricmc.fabric.api.networking.v1.*
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component

object ExampleMod : ModInitializer {
	const val MOD_ID = "last-verge"

	// This logger is used to write text to the console and the log file.
	// It is considered best practice to use your mod id as the logger's name.
	// That way, it's clear which mod wrote info, warnings, and errors.
	@JvmField
	val LOGGER: Logger = LoggerFactory.getLogger(MOD_ID)

	override fun onInitialize() {
		ServerPlayConnectionEvents.JOIN.register {
			handler, sender, server ->
			val player: ServerPlayer = handler.player
			player.sendSystemMessage(Component.literal("Welcome to Last Verge!"))	
		}

		LOGGER.info("Hello Fabric world!")
	}

	@JvmStatic
	fun id(path: String): Identifier {
		return Identifier.fromNamespaceAndPath(MOD_ID, path)
	}
}
