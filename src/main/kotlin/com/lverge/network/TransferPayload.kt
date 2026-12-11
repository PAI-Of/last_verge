package com.lverge.network

// minecraft
import net.minecraft.network.RegistryFriendlyByteBuf
import net.minecraft.network.codec.StreamCodec
import net.minecraft.network.protocol.common.custom.CustomPacketPayload
import net.minecraft.resources.Identifier

enum class DirectionConverstion {
    DEPOSIT,
    EXTRACT  
}

data class TransferPayload(val direction: DirectionConverstion): CustomPacketPayload {
    companion object {
        val ID = Identifier.fromNamespaceAndPath("lverge", "transfer")
        val TYPE = CustomPacketPayload.Type<TransferPayload>(ID)
        val CODEC: StreamCodec<RegistryFriendlyByteBuf, TransferPayload> = 
            CustomPacketPayload.codec(
                { payload, buf -> buf.writeEnum(payload.direction) }, 
                { buf -> TransferPayload(buf.readEnum(DirectionConverstion::class.java))}
            )
    }
    override fun type() = TYPE
}