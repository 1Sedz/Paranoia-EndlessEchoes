package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import io.netty.buffer.ByteBuf;

final class EchoNetwork {
    private EchoNetwork() {}

    // Client handlers are installed only by the client event subscriber.
    interface Receiver {
        void sanity(Player player, SanityState packet);
        void song(Player player, Song packet);
        void mist(Mist packet);
        void entrance(Entrance packet);
        void bossControl(BossControlState packet);
    }
    static Receiver receiver;

    static void register(RegisterPayloadHandlersEvent event) {
        var registrar = event.registrar("6");
        registrar.playToServer(Struggle.TYPE,StreamCodec.unit(Struggle.INSTANCE),(packet,context)->{
            if(context.player() instanceof net.minecraft.server.level.ServerPlayer p)ShadowGrip.press(p);
        });
        registrar.playToClient(BossControlState.TYPE, BossControlState.CODEC, (packet, context) -> { if (receiver != null) receiver.bossControl(packet); });
        registrar.playToClient(Entrance.TYPE, Entrance.CODEC, (packet, context) -> { if (receiver != null) receiver.entrance(packet); });
        registrar.playToClient(Mist.TYPE, Mist.CODEC, (packet, context) -> { if (receiver != null) receiver.mist(packet); });
        registrar.playToClient(SanityState.TYPE, SanityState.CODEC, EchoNetwork::sanity);
        registrar.playToClient(Song.TYPE, Song.CODEC, EchoNetwork::song);
        registrar.playToServer(Guide.TYPE, StreamCodec.unit(Guide.INSTANCE), (packet, context) -> {
            if (context.player() instanceof net.minecraft.server.level.ServerPlayer player
                && !RelicMechanics.score(player).isEmpty() && !player.getCooldowns().isOnCooldown(GeneratedMod.SCORE.get())) {
                player.getCooldowns().addCooldown(GeneratedMod.SCORE.get(), 10);
                GuideCompat.open(player);
            }
        });
    }

    private static void sanity(SanityState packet, IPayloadContext context) {
        if (receiver != null) receiver.sanity(context.player(), packet);
    }
    private static void song(Song packet, IPayloadContext context) {
        if (receiver != null) receiver.song(context.player(), packet);
    }

    record SanityState(boolean equipped, float value, int frozen, boolean collapse) implements CustomPacketPayload {
        static final Type<SanityState> TYPE = new Type<>(GeneratedMod.id("sanity"));
        static final StreamCodec<ByteBuf, SanityState> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SanityState::equipped, ByteBufCodecs.FLOAT, SanityState::value,
            ByteBufCodecs.VAR_INT, SanityState::frozen, ByteBufCodecs.BOOL, SanityState::collapse, SanityState::new);
        @Override public Type<SanityState> type() { return TYPE; }
    }

    record Mist(double x, double z, int exposure) implements CustomPacketPayload {
        static final Type<Mist> TYPE = new Type<>(GeneratedMod.id("persecution_mist"));
        static final StreamCodec<ByteBuf, Mist> CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, Mist::x, ByteBufCodecs.DOUBLE, Mist::z,
            ByteBufCodecs.VAR_INT, Mist::exposure, Mist::new);
        @Override public Type<Mist> type() { return TYPE; }
    }

    record Entrance(int entityId, int remaining, double x, double y, double z) implements CustomPacketPayload {
        static final Type<Entrance> TYPE = new Type<>(GeneratedMod.id("persecution_entrance"));
        static final StreamCodec<ByteBuf, Entrance> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Entrance::entityId, ByteBufCodecs.VAR_INT, Entrance::remaining,
            ByteBufCodecs.DOUBLE, Entrance::x, ByteBufCodecs.DOUBLE, Entrance::y, ByteBufCodecs.DOUBLE, Entrance::z, Entrance::new);
        @Override public Type<Entrance> type() { return TYPE; }
    }

    record BossControlState(int entityId, int mode, int ticks) implements CustomPacketPayload {
        static final Type<BossControlState> TYPE = new Type<>(GeneratedMod.id("boss_control"));
        static final StreamCodec<ByteBuf, BossControlState> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, BossControlState::entityId, ByteBufCodecs.VAR_INT, BossControlState::mode,
            ByteBufCodecs.VAR_INT, BossControlState::ticks, BossControlState::new);
        @Override public Type<BossControlState> type() { return TYPE; }
    }

    enum Struggle implements CustomPacketPayload {
        INSTANCE;
        static final Type<Struggle> TYPE=new Type<>(GeneratedMod.id("struggle"));
        @Override public Type<Struggle> type(){return TYPE;}
    }
    enum Guide implements CustomPacketPayload {
        INSTANCE;
        static final Type<Guide> TYPE = new Type<>(GeneratedMod.id("open_guide"));
        @Override public Type<Guide> type() { return TYPE; }
    }

    record Song(int entityId, long start, int elapsed, boolean offhand) implements CustomPacketPayload {
        static final Type<Song> TYPE = new Type<>(GeneratedMod.id("first_song"));
        static final StreamCodec<ByteBuf, Song> CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, Song::entityId, ByteBufCodecs.VAR_LONG, Song::start,
            ByteBufCodecs.VAR_INT, Song::elapsed, ByteBufCodecs.BOOL, Song::offhand, Song::new);
        @Override public Type<Song> type() { return TYPE; }
    }
}
