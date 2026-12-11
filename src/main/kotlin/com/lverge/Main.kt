package com.lverge

// java
import com.lverge.network.TransferPayload
import java.util.UUID

// minecraft
import net.minecraft.resources.Identifier
import net.minecraft.server.level.ServerPlayer
import net.minecraft.network.chat.Component
import net.minecraft.world.effect.*
import net.minecraft.core.BlockPos
import net.minecraft.core.Direction
import net.minecraft.world.level.block.Blocks
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.properties.ChestType

// fabric
import net.fabricmc.api.ModInitializer
import net.fabricmc.fabric.api.networking.v1.*
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry

private val already_told = mutableSetOf<UUID>()

fun vergeSave() {
	ServerLivingEntityEvents.ALLOW_DEATH.register { entity, _, _ ->
		if (entity !is ServerPlayer) return@register true
	
		val dimention = entity.level()
		val exactPos: BlockPos = entity.blockPosition()
		val sidePos: BlockPos = exactPos.west()
		
		val rightHSChest = Blocks.CHEST.defaultBlockState() 
			.setValue(ChestBlock.FACING, Direction.NORTH)
			.setValue(ChestBlock.TYPE, ChestType.RIGHT)
			
		val leftHSChest = Blocks.CHEST.defaultBlockState()
			.setValue(ChestBlock.FACING, Direction.NORTH)
			.setValue(ChestBlock.TYPE, ChestType.LEFT)
			
		dimention.setBlock(exactPos, rightHSChest, 3)
		dimention.setBlock(sidePos, leftHSChest, 3)
		
		val rightChest = dimention.getBlockEntity(exactPos) as? ChestBlockEntity
		val leftChest = dimention.getBlockEntity(sidePos) as? ChestBlockEntity
		
		if (rightChest != null && leftChest != null){
			val inventoryData = entity.inventory
			var chestSlot = 0
			
			for (i in 0 until inventoryData.containerSize){
				val stack = inventoryData.getItem(i)
				
				if (stack.isEmpty) continue
				if (chestSlot < 27){
					rightChest.setItem(chestSlot, stack.copy())
				} else if (chestSlot < 54){
					leftChest.setItem(chestSlot - 27, stack.copy())
				}
				chestSlot++
			}
			inventoryData.clearContent()
			rightChest.setChanged()
			leftChest.setChanged()
		}
		true
	}
}

fun vergeBoost(){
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
		PayloadTypeRegistry.serverboundPlay().register(
			TransferPayload.TYPE, 
			TransferPayload.CODEC
		)
		LastVergeServer.register()
		
		
		ServerPlayConnectionEvents.JOIN.register {
			handler, sender, server ->
			val player: ServerPlayer = handler.player
			player.sendSystemMessage(Component.literal("Welcome to Last Verge!"))
			val currentHp: Float = player.health
		}
        
		vergeBoost()
		vergeSave()
	}
	fun id(path: String): Identifier {
		return Identifier.fromNamespaceAndPath(MOD_ID, path)
	}
}
