package com.macc.observer.network;

import com.macc.observer.MaccObserverAssistant;
import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

/** Client to server: requested FACING as a direction id, or -1 for vanilla. Never a whole block state. */
public record FacingPayload(int direction) implements CustomPayload {
    public static final Id<FacingPayload> ID = new Id<>(Identifier.of(MaccObserverAssistant.ID, "facing"));
    public static final PacketCodec<RegistryByteBuf, FacingPayload> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, FacingPayload::direction, FacingPayload::new);

    @Override
    public Id<? extends CustomPayload> getId() { return ID; }
}
