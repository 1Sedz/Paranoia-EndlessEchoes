package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class EntranceScene {
    static final int DURATION = 120, FORM = 29, BREAK = 75, DRAW = 87, READY = 108;
    private record Watch(Perpetrator boss, Vec3 anchor) {}
    private static final Map<ServerPlayer, Watch> WATCHES = new WeakHashMap<>();
    private EntranceScene() {}

    static float ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }
    static float phase(float age, float start, float end) { return ease((age - start) / (end - start)); }
    static void start(ServerPlayer player, Perpetrator boss) {
        player.closeContainer();
        player.stopUsingItem();
        player.stopRiding();
        if (player.isFallFlying()) player.stopFallFlying();
        player.setDeltaMovement(Vec3.ZERO);
        WATCHES.put(player, new Watch(boss, player.position()));
        sync(player, boss);
    }
    public static boolean locked(ServerPlayer player) {
        var watch = WATCHES.get(player);
        return watch != null && watch.boss.isAlive() && watch.boss.intro() > 0 && watch.boss.level() == player.level()
            && player.isAlive() && !player.isSpectator() && !player.isCreative();
    }
    static void tick(ServerPlayer player) {
        var watch = WATCHES.get(player);
        if (watch == null) return;
        if (!locked(player)) { stop(player); return; }
        player.setDeltaMovement(Vec3.ZERO);
        player.setSprinting(false);
        player.resetFallDistance();
        if (player.position().distanceToSqr(watch.anchor) > .0144) {
            player.connection.teleport(watch.anchor.x, watch.anchor.y, watch.anchor.z, player.getYRot(), player.getXRot());
        }
        if (watch.boss.intro() % 16 == 0) sync(player, watch.boss);
    }
    static void stop(ServerPlayer player) {
        if (WATCHES.remove(player) != null) PacketDistributor.sendToPlayer(player, new EchoNetwork.Entrance(-1, 0, 0, 0, 0));
    }
    static void forget(ServerPlayer player) { WATCHES.remove(player); }
    private static void sync(ServerPlayer player, Perpetrator boss) {
        PacketDistributor.sendToPlayer(player, new EchoNetwork.Entrance(boss.getId(), boss.intro(), boss.getX(), boss.getY(), boss.getZ()));
    }
}
