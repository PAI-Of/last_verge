package com.example.client

// last verge
import com.lverge.network.DirectionConverstion
import com.lverge.network.TransferPayload

// fab
import net.fabricmc.api.ClientModInitializer
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking
import net.minecraft.client.KeyMapping
import net.minecraft.resources.Identifier
import org.lwjgl.sdl.SDLScancode

object LastVergeClient : ClientModInitializer {
	private lateinit var depositKey: KeyMapping
	private lateinit var extractKey: KeyMapping

    override fun onInitializeClient() {
        val category = KeyMapping.Category.register(
        	Identifier.fromNamespaceAndPath("lverge", "keys")
        )
        
        depositKey = KeyMappingHelper.registerKeyMapping(
        	KeyMapping("key.lverge.deposit", SDLScancode.SDL_SCANCODE_J, category)
        )
        
        extractKey = KeyMappingHelper.registerKeyMapping(
        	KeyMapping("key.lverge.extract", SDLScancode.SDL_SCANCODE_K, category)
        )
        
        ClientTickEvents.END_CLIENT_TICK.register { client ->
        	while (depositKey.consumeClick()){
				if (client.player != null){
					ClientPlayNetworking.send(TransferPayload(DirectionConverstion.DEPOSIT))
				}
        	}
        	
        	while (extractKey.consumeClick()){
        		if (client.player != null){
        			ClientPlayNetworking.send(TransferPayload(DirectionConverstion.EXTRACT))
        		}
        	}
        }
    }
}
