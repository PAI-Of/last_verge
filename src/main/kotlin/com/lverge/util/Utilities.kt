package com.lverge.util

import net.minecraft.world.Container
import net.minecraft.world.item.ItemStack

object ContainerUtils {
    fun contains(container: Container, stack: ItemStack): Boolean {
        for (i in 0 until container.containerSize) {
            val slot = container.getItem(i)
            if (!slot.isEmpty && ItemStack.isSameItemSameComponents(slot, stack)) {
                return true
            }
        }
        return false
    }
}