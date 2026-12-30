package dev.justwin;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;

/** Authoritative playhead and stage basis. No per-actor traffic. */
public record Cue(Act act, int tick, Vec3 anchor, float yaw, int targetX, int targetZ,
                  boolean realRoom, int beds, int health, boolean vertical, int elapsed, int variant,
                  boolean waiting, int exitY) implements CustomPacketPayload {
    public static final Type<Cue> TYPE = new Type<>(ResourceLocation.fromNamespaceAndPath("justwin", "cue"));
    public static final StreamCodec<RegistryFriendlyByteBuf, Cue> CODEC = StreamCodec.ofMember(Cue::write, Cue::new);

    private Cue(RegistryFriendlyByteBuf b) {
        this(b.readEnum(Act.class), b.readVarInt(), b.readVec3(), b.readFloat(),
                b.readInt(), b.readInt(), b.readBoolean(), b.readVarInt(), b.readVarInt(),
                b.readBoolean(), b.readVarInt(), b.readVarInt(), b.readBoolean(), b.readVarInt());
    }

    private void write(RegistryFriendlyByteBuf b) {
        b.writeEnum(act);
        b.writeVarInt(tick);
        b.writeVec3(anchor);
        b.writeFloat(yaw);
        b.writeInt(targetX);
        b.writeInt(targetZ);
        b.writeBoolean(realRoom);
        b.writeVarInt(beds);
        b.writeVarInt(health);
        b.writeBoolean(vertical);
        b.writeVarInt(elapsed);
        b.writeVarInt(variant);
        b.writeBoolean(waiting);
        b.writeVarInt(exitY);
    }

    public boolean fast() { return act==Act.REEL; }
    public int distance() { return 754 + (variant*31)%202; }
    public Cue at(Vec3 pos, float angle) {
        return new Cue(act, tick, pos, angle, targetX, targetZ, realRoom, beds, health, vertical, elapsed, variant, waiting, exitY);
    }

    @Override public Type<Cue> type() { return TYPE; }
}
