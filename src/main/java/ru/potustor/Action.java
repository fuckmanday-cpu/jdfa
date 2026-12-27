package ru.potustor;

import net.minecraft.network.RegistryByteBuf;
import net.minecraft.network.codec.PacketCodec;
import net.minecraft.network.codec.PacketCodecs;
import net.minecraft.network.packet.CustomPayload;
import net.minecraft.util.Identifier;

public record Action(int id) implements CustomPayload {
    public static final CustomPayload.Id<Action> ID = new CustomPayload.Id<>(Identifier.of("potustor", "action"));
    public static final PacketCodec<RegistryByteBuf, Action> CODEC =
            PacketCodec.tuple(PacketCodecs.VAR_INT, Action::id, Action::new);

    @Override
    public CustomPayload.Id<? extends CustomPayload> getId() {
        return ID;
    }
}
