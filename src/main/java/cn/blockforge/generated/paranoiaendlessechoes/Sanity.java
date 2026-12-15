package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.RangedAttribute;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class Sanity {
    static final int MAX = 100;
    static final int FALL_CUT = 112, FREEZE_TICKS = FALL_CUT + Persecution.MIST_RETURN;
    private static final String KEY = GeneratedMod.MOD_ID + "_sanity";
    private static final DeferredRegister<Attribute> ATTRIBUTES = DeferredRegister.create(Registries.ATTRIBUTE, GeneratedMod.MOD_ID);
    static final net.neoforged.neoforge.registries.DeferredHolder<Attribute, Attribute> VALUE = ATTRIBUTES.register("sanity",
        () -> new RangedAttribute("attribute.name." + GeneratedMod.MOD_ID + ".sanity", MAX, 0, MAX).setSyncable(true));

    // Bits 0 and 1: met / defeated. Bit 2: returned using a blank score.
    static final net.neoforged.neoforge.registries.DeferredHolder<Attribute,Attribute> MEMORY=ATTRIBUTES.register("memory",
        ()->new RangedAttribute("attribute.name." + GeneratedMod.MOD_ID + ".memory",0,0,7).setSyncable(true));
    static int memory(net.minecraft.world.entity.player.Player player){
        return player==null||player.getAttribute(MEMORY)==null?0:(int)player.getAttributeBaseValue(MEMORY);
    }
    static void remember(ServerPlayer player,int bits){player.getAttribute(MEMORY).setBaseValue(memory(player)|bits);}
    private Sanity() {}

    static void register(IEventBus modBus) {
        GeneratedMod.registerWithLegacyIds(ATTRIBUTES, modBus);
        modBus.addListener((net.neoforged.neoforge.event.entity.EntityAttributeModificationEvent e) -> {e.add(EntityType.PLAYER, VALUE);e.add(EntityType.PLAYER,MEMORY);});
    }

    private static CompoundTag data(ServerPlayer player) {
        var persistent = player.getPersistentData();
        if (!persistent.contains(KEY)) persistent.put(KEY, new CompoundTag());
        return persistent.getCompound(KEY);
    }

    private static boolean active(ServerPlayer player) { return !RelicMechanics.score(player).isEmpty(); }
    private static float value(ServerPlayer player) { return (float) player.getAttributeBaseValue(VALUE); }

    static void onDamage(LivingDamageEvent.Post event) {
        float damage = event.getNewDamage();
        if (!(damage > 0)) return;
        if (event.getEntity() instanceof ServerPlayer victim) lose(victim, damage);
        // The causing entity also covers player-owned projectiles. Never double-charge self damage.
        if (event.getSource().getEntity() instanceof ServerPlayer attacker && attacker != event.getEntity() && attacker.isAlive())
            lose(attacker, damage);
    }

    private static void lose(ServerPlayer player, float damage) {
        if (!active(player) || locked(player)) return;
        float previous = value(player);
        float next = Mth.clamp(previous - damage, 0, MAX);
        if (next == previous) return;
        player.getAttribute(VALUE).setBaseValue(next);
        var data = data(player);
        boolean collapse = next == 0;
        if (collapse) {
            if (player.getHealth() <= 0) player.setHealth(1);
            beginCollapse(player, data);
        } else sync(player, data, true, false);
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        SongRitual.tick(player);
        var data = data(player);
        boolean equipped = active(player);
        int frozen = data.getInt("frozen");
        if (equipped && value(player) == 0 && frozen == 0 && !data.getBoolean("spent")) {
            beginCollapse(player, data);
            frozen = FREEZE_TICKS;
        } else if (equipped && value(player) > 0) data.remove("spent");
        if (equipped && frozen > 0) {
            freeze(player, data);
            data.putInt("frozen", --frozen);
            if (frozen == 0) {
                data.putBoolean("spent", true);
                Persecution.enter(player);
                sync(player, data, true, false);
            }
        } else if (frozen > 0) {
            data.remove("frozen");
            sync(player, data, false, false);
        }
        if (!data.contains("sent") || data.getBoolean("equipped") != equipped || (equipped && data.getFloat("value") != value(player))) {
            sync(player, data, equipped, false);
        }
        Persecution.tick(player);
    }

    public static boolean locked(ServerPlayer player) { return player.getPersistentData().getCompound(KEY).getInt("frozen") > 0; }

    static void protect(net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && (locked(player) || EntranceScene.locked(player))) event.setCanceled(true);
    }

    private static void beginCollapse(ServerPlayer player, CompoundTag data) {
        player.closeContainer();
        player.stopUsingItem();
        player.stopRiding();
        if (player.isFallFlying()) player.stopFallFlying();
        data.putInt("frozen", FREEZE_TICKS);
        anchor(data, player);
        sync(player, data, true, true);
    }

    private static void anchor(CompoundTag data, ServerPlayer player) {
        data.putString("dimension", player.level().dimension().location().toString());
        data.putDouble("x", player.getX());
        data.putDouble("y", player.getY());
        data.putDouble("z", player.getZ());
        data.putFloat("yaw", player.getYRot());
        data.putFloat("pitch", player.getXRot());
    }

    private static void freeze(ServerPlayer player, CompoundTag data) {
        player.stopRiding();
        player.setSprinting(false);
        player.setDeltaMovement(Vec3.ZERO);
        if (!data.getString("dimension").equals(player.level().dimension().location().toString())) anchor(data, player);
        double x = data.getDouble("x"), y = data.getDouble("y"), z = data.getDouble("z");
        if (player.position().distanceToSqr(x, y, z) > 0.0144) {
            player.connection.teleport(x, y, z, data.getFloat("yaw"), data.getFloat("pitch"));
        }
    }

    private static void sync(ServerPlayer player, CompoundTag data, boolean equipped, boolean collapse) {
        float value = equipped ? value(player) : MAX;
        data.putBoolean("sent", true);
        data.putBoolean("equipped", equipped);
        data.putFloat("value", value);
        PacketDistributor.sendToPlayer(player, new EchoNetwork.SanityState(equipped, value, equipped ? data.getInt("frozen") : 0, collapse));
    }

    static void onClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer prior) || !(event.getEntity() instanceof ServerPlayer next)) return;
        next.getAttribute(VALUE).setBaseValue(value(prior));
        remember(next,memory(prior));
        next.getPersistentData().putLong(HouseCharm.READY,prior.getPersistentData().getLong(HouseCharm.READY));
        var state = data(prior).copy();
        state.remove("sent");
        state.remove("dimension");
        state.remove("frozen");
        if (event.isWasDeath() && prior.serverLevel().dimension().equals(Persecution.DIMENSION)) {
            next.getAttribute(VALUE).setBaseValue(MAX);
            state.remove("spent");
        }
        next.getPersistentData().put(KEY, state);
        Persecution.clonePlayer(prior, next);
        SongRitual.clonePlayer(prior, next);
    }

    static void onLogin(PlayerEvent.PlayerLoggedInEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) data(player).remove("sent");
    }

    static void onDimensionChange(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) data(player).remove("sent");
    }
}
