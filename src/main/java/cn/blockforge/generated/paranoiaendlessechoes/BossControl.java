package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

public final class BossControl {
    static final int ROOT = 1, STUN = 2, GRAB = 3, LAND = 4, SHADOW = 5, REBUFF = 6, AIR_STUN = 7;
    static final int STUN_TICKS = 20, SCENE = 8;
    private static final int LAND_TIMEOUT = 60;
    private record Hold(net.minecraft.world.entity.LivingEntity owner, int mode, long end, Vec3 at) {}
    private static final WeakHashMap<ServerPlayer, Hold> LOCKS = new WeakHashMap<>();
    private static final WeakHashMap<net.minecraft.world.entity.LivingEntity, Hold> MOB_ROOTS = new WeakHashMap<>();
    private static final net.neoforged.neoforge.registries.DeferredRegister<net.minecraft.world.effect.MobEffect> EFFECTS =
        net.neoforged.neoforge.registries.DeferredRegister.create(net.minecraft.core.registries.Registries.MOB_EFFECT, GeneratedMod.MOD_ID);
    static final net.neoforged.neoforge.registries.DeferredHolder<net.minecraft.world.effect.MobEffect, net.minecraft.world.effect.MobEffect> STUN_EFFECT =
        EFFECTS.register("quake_stun", () -> new net.minecraft.world.effect.MobEffect(net.minecraft.world.effect.MobEffectCategory.HARMFUL, 0xffc34e) {}
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.MOVEMENT_SPEED, GeneratedMod.id("stun_movement"), -1,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL)
            .addAttributeModifier(net.minecraft.world.entity.ai.attributes.Attributes.JUMP_STRENGTH, GeneratedMod.id("stun_jump"), -1,
                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    static void register(net.neoforged.bus.api.IEventBus bus) { GeneratedMod.registerWithLegacyIds(EFFECTS, bus); }
    private BossControl() {}

    static void root(net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity owner, int ticks) {
        if (target instanceof ServerPlayer player) apply(player, owner, ROOT, ticks);
        else {
            MOB_ROOTS.put(target, new Hold(owner, ROOT, target.level().getGameTime() + ticks, target.position()));
            target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
        }
    }
    static void stun(net.minecraft.world.entity.LivingEntity target, Perpetrator owner, int ticks) {
        if (target instanceof ServerPlayer player) apply(player, owner, STUN, ticks);
        else {
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(STUN_EFFECT, ticks, 0, false, false, true), owner);
            root(target, owner, ticks);
        }
    }
    static void airborneStun(net.minecraft.world.entity.LivingEntity target, Perpetrator owner, int ticks) {
        if (target instanceof ServerPlayer player) {
            apply(player, owner, AIR_STUN, ticks);
        } else {
            target.addEffect(new net.minecraft.world.effect.MobEffectInstance(STUN_EFFECT, ticks, 0, false, false, true), owner);
            MOB_ROOTS.put(target, new Hold(owner, AIR_STUN, target.level().getGameTime() + ticks, target.position()));
        }
    }
    static void thrown(net.minecraft.world.entity.LivingEntity target, Perpetrator owner) {
        if (target instanceof ServerPlayer player) apply(player, owner, LAND, LAND_TIMEOUT);
        else MOB_ROOTS.put(target, new Hold(owner, LAND, target.level().getGameTime() + LAND_TIMEOUT, target.position()));
    }
    private static boolean touchedDown(net.minecraft.world.entity.LivingEntity target, Hold h) {
        return target.level().getGameTime() >= h.end - LAND_TIMEOUT + 5
            && (target.onGround() || target.isInLiquid() || target.onClimbable());
    }
    static void releaseRoot(net.minecraft.world.entity.LivingEntity target, net.minecraft.world.entity.LivingEntity owner) {
        if (target instanceof ServerPlayer player) {
            var hold = LOCKS.get(player);
            if (hold != null && hold.mode == ROOT && hold.owner == owner) clear(player);
        } else {
            var hold = MOB_ROOTS.get(target);
            if (hold != null && hold.owner == owner && hold.mode == ROOT) MOB_ROOTS.remove(target);
        }
    }
    static void tickMob(net.neoforged.neoforge.event.tick.EntityTickEvent.Post event) {
        if (!(event.getEntity() instanceof net.minecraft.world.entity.LivingEntity target) || target.level().isClientSide) return;
        var h = MOB_ROOTS.get(target);
        if (h == null) return;
        if (!target.isAlive() || !h.owner.isAlive() || target.level() != h.owner.level() || target.level().getGameTime() >= h.end) {
            MOB_ROOTS.remove(target); return;
        }
        if (h.mode == LAND) {
            if (touchedDown(target, h) && h.owner instanceof Perpetrator boss) stun(target, boss, STUN_TICKS);
        } else if (h.mode == AIR_STUN) {
            if (target.onGround() && target.getDeltaMovement().y <= 0) root(target, h.owner, (int)(h.end - target.level().getGameTime()));
        } else pin(target, h);
    }
    static void apply(ServerPlayer player, net.minecraft.world.entity.LivingEntity owner, int mode, int ticks) {
        var old = active(player);
        if (old != null && old.mode == GRAB && mode != LAND && mode != GRAB) return;
        if (old != null && (old.mode == STUN || old.mode == AIR_STUN || old.mode == LAND) && mode == ROOT) return;
        if ((mode == STUN || mode == AIR_STUN) && !player.addEffect(
            new net.minecraft.world.effect.MobEffectInstance(STUN_EFFECT, ticks, 0, false, false, true), owner)) {
            if (old != null && old.mode == LAND) clear(player);
            return;
        }
        LOCKS.put(player, new Hold(owner, mode, player.level().getGameTime() + ticks, player.position()));
        if (locksInput(mode)) {
            player.closeContainer();
            player.stopUsingItem();
            player.stopRiding();
            player.setSprinting(false);
            if (player.isFallFlying()) player.stopFallFlying();
        }
        if (mode == ROOT || mode == STUN || mode == REBUFF) {
            player.setDeltaMovement(0, Math.min(0, player.getDeltaMovement().y), 0);
            player.hurtMarked = true;
        }
        send(player, owner.getId(), mode, ticks);
    }
    static void release(ServerPlayer player, Perpetrator boss) {
        var hold = LOCKS.get(player);
        if (hold != null && hold.owner == boss) clear(player);
    }
    private static void clear(ServerPlayer player) {
        LOCKS.remove(player);
        send(player, -1, 0, 0);
    }
    static void forget(ServerPlayer player) { LOCKS.remove(player); }
    private static Hold active(ServerPlayer player) {
        var h = LOCKS.get(player);
        return h != null && player.isAlive() && player.level() == h.owner.level() && h.owner.isAlive()
            && player.level().getGameTime() < h.end ? h : null;
    }
    static boolean locksInput(int mode) { return mode >= ROOT && mode <= LAND || mode == REBUFF || mode == AIR_STUN || mode == SCENE; }
    public static boolean locked(ServerPlayer player) { var h = active(player); return h != null && locksInput(h.mode); }
    public static boolean blocksMovementPacket(ServerPlayer player) { var h = active(player); return h != null && (h.mode == GRAB || h.mode==SCENE); }
    static void tick(ServerPlayer player) {
        if (!LOCKS.containsKey(player)) return;
        var h = active(player);
        if (h == null) { clear(player); return; }
        if (h.mode == LAND && touchedDown(player, h) && h.owner instanceof Perpetrator boss) {
            stun(player, boss, STUN_TICKS);
        } else if (h.mode == AIR_STUN && player.onGround() && player.getDeltaMovement().y <= 0) {
            int remaining = (int)(h.end - player.level().getGameTime());
            LOCKS.put(player, new Hold(h.owner, STUN, h.end, player.position()));
            send(player, h.owner.getId(), STUN, remaining);
        } else if (h.mode == ROOT || h.mode == STUN || h.mode == REBUFF) pin(player, h);
    }
    private static void pin(net.minecraft.world.entity.LivingEntity target, Hold h) {
        target.setDeltaMovement(0, Math.min(0, target.getDeltaMovement().y), 0);
        if (target.getY() > h.at.y + .035 || Math.hypot(target.getX() - h.at.x, target.getZ() - h.at.z) > .025) {
            double y = Math.min(target.getY(), h.at.y);
            var at = new Vec3(h.at.x, y, h.at.z);
            if (!target.level().noCollision(target, target.getBoundingBox().move(at.subtract(target.position())))) return;
            if (target instanceof ServerPlayer player) player.connection.teleport(at.x, at.y, at.z, player.getYRot(), player.getXRot());
            else target.teleportTo(at.x, at.y, at.z);
        }
    }
    private static void send(ServerPlayer player, int id, int mode, int ticks) {
        PacketDistributor.sendToPlayer(player, new EchoNetwork.BossControlState(id, mode, ticks));
    }
}
