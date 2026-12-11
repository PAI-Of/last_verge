package com.lverge

// self 
import com.lverge.network.DirectionConverstion
import com.lverge.network.TransferPayload
import com.lverge.util.ContainerUtils

// fabric
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking

// minecraft
import net.minecraft.core.BlockPos
import net.minecraft.server.level.ServerPlayer
import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack 
import net.minecraft.world.level.block.ChestBlock
import net.minecraft.world.level.block.entity.ChestBlockEntity
import net.minecraft.world.level.block.state.properties.ChestType

object LastVergeServer {
    private const val RAD = 5
    
    fun register() {
        ServerPlayNetworking.registerGlobalReceiver(TransferPayload.TYPE) { payload, context ->
            val player = context.player()
            context.server().execute {
                val containers = collectContainers(player)
                if (containers.isEmpty()) return@execute
                
                when (payload.direction){
                    DirectionConverstion.DEPOSIT -> depositPlayerToChests(player, containers)
                    DirectionConverstion.EXTRACT -> extractChestsToPlayer(player, containers)
                }
            }
        }
    }
        
    fun collectContainers(player: ServerPlayer): List<Container> {
        val dimension = player.level()
        val origin = player.blockPosition()
        val seen = mutableSetOf<BlockPos>()
        val outcome = mutableListOf<Container>()

        for (dx in -RAD..RAD) {
            for (dy in -RAD..RAD) {
                for (dz in -RAD..RAD) {
                    val pos = origin.offset(dx, dy, dz)
                    if (pos in seen) continue

                    val blockEntity = dimension.getBlockEntity(pos) as? ChestBlockEntity ?: continue

                    val state = blockEntity.blockState
                    val chestBlock = state.block as? ChestBlock ?: continue
                    val container = ChestBlock.getContainer(
                        chestBlock, state, dimension, pos, true
                    ) ?: continue

                    seen.add(pos)

                    if (state.getValue(ChestBlock.TYPE) != ChestType.SINGLE) {
                        val other = pos.relative(ChestBlock.getConnectedDirection(state))
                        seen.add(other)
                    }

                    outcome.add(container)
                }
            }
        }
        return outcome
    }
    
    fun depositPlayerToChests(player: ServerPlayer, containers: List<Container>){
        val inventory = player.inventory
        
        for (slot in 0 until inventory.containerSize) {
            val stack = inventory.getItem(slot)
            if (stack.isEmpty) continue
            
            // merge if MATCH + ALLOWED
            for (container in containers){
                for (i in 0 until container.containerSize){
                    val target = container.getItem(i)
                    if (target.isEmpty || !ItemStack.isSameItemSameComponents(stack, target)) continue
                    if (target.count >= target.maxStackSize) continue
                    
                    val moved = minOf(stack.count, target.maxStackSize - target.count)
                    target.grow(moved)
                    stack.shrink(moved)
                    container.setChanged()
                    
                    if (stack.isEmpty) break
                }
                if (stack.isEmpty) break
            }

            // merge if CHEST contains MATCHING ITEM
            if (!stack.isEmpty){
                for (container in containers){
                    if (!ContainerUtils.contains(container, stack)) continue
                    
                    for (i in 0 until container.containerSize){
                        if (!container.getItem(i).isEmpty) continue
                        container.setItem(i, stack.copy())
                        stack.shrink(stack.count)
                        container.setChanged()
                        break
                    }
                    if (stack.isEmpty) break
                }
            }
            
            // push into any EMPTY CHEST
            if (!stack.isEmpty){
                for (container in containers){
                    for (i in 0 until container.containerSize){
                        if (!container.getItem(i).isEmpty) continue
                        container.setItem(i, stack.copy())
                        stack.shrink(stack.count)
                        container.setChanged()
                        break
                    }
                    if (stack.isEmpty) break
                }
            }

            if (stack.isEmpty) inventory.setItem(slot, ItemStack.EMPTY)
        }
    
        player.containerMenu.broadcastChanges()
    }
    
    fun extractChestsToPlayer(player: ServerPlayer, containers: List<Container>){
        val inventory = player.inventory
        val playerItems = (0 until inventory.containerSize)
            .map { inventory.getItem(it) }
            .filter { !it.isEmpty }
            .distinctBy { it.item to it.components }
            
        for (container in containers){
            for (i in 0 until container.containerSize){
                val source = container.getItem(i)
                if (source.isEmpty) continue
                
                val matchesPlayer = playerItems.any {
                    ItemStack.isSameItemSameComponents(it, source)
                }
                
                if (!matchesPlayer) continue
                
                if (source.maxStackSize == 1){
                    if (inventory.add(source.copyWithCount(1))){
                        source.shrink(1)
                        container.setChanged()
                    }
                    continue
                }
                // OLD: bug-dupe (kept for memory) it was funny XD
                // var remaining = source.maxStackSize 
                // while (remaining > 0 && !source.isEmpty){
                //     val copy = source.copyWithCount(minOf(remaining, source.count))
                    
                //     if (!inventory.add(copy)) break 
                    
                //     val moved = copy.count
                //     source.shrink(moved)
                //     remaining -= moved
                //     container.setChanged()
                // }
                
                var remaining = source.maxStackSize 
                while (remaining > 0 && !source.isEmpty){
                    val copy = source.copyWithCount(minOf(remaining, source.count))
                    val toMove = copy.count
                    
                    if (!inventory.add(copy)) break 
                    
                    val moved = toMove - copy.count
                    source.shrink(moved)
                    remaining -= moved
                    container.setChanged()
                    if (moved <= 0) break
                }
            }
        }
        player.containerMenu.broadcastChanges()
    }
}