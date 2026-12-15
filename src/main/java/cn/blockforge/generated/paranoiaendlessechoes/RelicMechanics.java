package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.EnumSet;
import java.util.UUID;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingHealEvent;
import net.neoforged.neoforge.event.entity.player.PlayerXpEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;
import top.theillusivec4.curios.api.CuriosApi;

public final class RelicMechanics {
    static final String SCORE_SLOT = "paranoia_score";
    static final String RELIC_SLOT = "paranoia_echo";
    private static final String TRANSIENT = GeneratedMod.MOD_ID + "_tempo";
    private static final String MASK = "paranoia_inversions";
    private static final String SCORE_ID = "paranoia_identity";

    private RelicMechanics() {}

    static Component text(String key, Object... args) {
        return Component.translatable("relic." + GeneratedMod.MOD_ID + "." + key, args);
    }

    static boolean wears(Player player, net.minecraft.world.item.Item item) {
        return CuriosApi.getCuriosInventory(player).map(inv -> inv.findCurios(RELIC_SLOT).stream()
            .anyMatch(slot -> slot.stack().is(item))).orElse(false);
    }

    static ItemStack score(ServerPlayer player) {
        return CuriosApi.getCuriosInventory(player).flatMap(inv -> inv.findCurio(SCORE_SLOT, 0))
            .map(result -> result.stack()).filter(stack -> stack.is(GeneratedMod.SCORE.get())).orElse(ItemStack.EMPTY);
    }

    static EnumSet<RelicKind> relics(ServerPlayer player) {
        var result = EnumSet.noneOf(RelicKind.class);
        CuriosApi.getCuriosInventory(player).ifPresent(inv -> {
            for (var slot : inv.findCurios(RELIC_SLOT)) {
                if (slot.stack().getItem() instanceof RelicItem relic) result.add(relic.kind);
            }
        });
        return result;
    }

    static int mask(ItemStack score) { return score.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getInt(MASK) & 511; }
    static boolean inverted(ItemStack score, RelicKind kind) { return (mask(score) & (1 << kind.ordinal())) != 0; }
    static UUID identity(ItemStack score, boolean create) {
        var tag = score.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag();
        if (tag.hasUUID(SCORE_ID)) return tag.getUUID(SCORE_ID);
        if (!create || score.isEmpty()) return null;
        UUID id = UUID.randomUUID();
        CustomData.update(DataComponents.CUSTOM_DATA, score, data -> data.putUUID(SCORE_ID, id));
        return id;
    }
    static void invert(ItemStack score, RelicKind kind) {
        int next = mask(score) | (1 << kind.ordinal());
        CustomData.update(DataComponents.CUSTOM_DATA, score, data -> data.putInt(MASK, next));
    }

    private static int state(ServerPlayer player, RelicKind kind) {
        return 0; // Dormant; keep inversion data intact for old saves.
    }

    public static boolean drawsHostiles(net.minecraft.world.entity.LivingEntity observer, net.minecraft.world.entity.LivingEntity target) {
        return observer instanceof Enemy && target instanceof ServerPlayer player && state(player, RelicKind.HARM) == 1;
    }

    private static CompoundTag tempo(ServerPlayer player) {
        var data = player.getPersistentData();
        if (!data.contains(TRANSIENT)) data.put(TRANSIENT, new CompoundTag());
        return data.getCompound(TRANSIENT);
    }
    private static long time(ServerPlayer player) { return player.serverLevel().getGameTime(); }
    private static boolean cooldown(ServerPlayer player, String key, int ticks) {
        var tag = tempo(player);
        long now = time(player);
        if (now < tag.getLong(key)) return false;
        tag.putLong(key, now + ticks);
        return true;
    }

    static void onTick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !player.isAlive()) return;
        if (Trials.hasRun(player)) Trials.tick(player);
        if (player.tickCount % 10 != 0) return;
        if ((Sanity.memory(player)&1)==0&&!player.isSpectator()&&!player.level().getEntitiesOfClass(Perpetrator.class,
            player.getBoundingBox().inflate(32),b->b.isAlive()&&b.move()!=Perpetrator.Move.RELIC&&player.hasLineOfSight(b)).isEmpty()) Sanity.remember(player,1);
        if (player.tickCount % 20 != 0) return;
        int reform = state(player, RelicKind.REFORM);
        if (reform != 0 && player.isSprinting()) player.addEffect(new MobEffectInstance(
            reform == 1 ? MobEffects.DIG_SLOWDOWN : MobEffects.DIG_SPEED, 35, 0, false, false, true));
        int voidState = state(player, RelicKind.VOID);
        if (voidState != 0 && player.serverLevel().getMaxLocalRawBrightness(player.blockPosition()) <= 5) {
            if (voidState == 1) player.addEffect(new MobEffectInstance(MobEffects.WEAKNESS, 35, 0, false, false, true));
            else player.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 35, 0, false, false, true));
        }
    }

    static void onDamage(LivingDamageEvent.Pre event) {
        float damage = event.getNewDamage();
        if (damage <= 0) return;
        var source = event.getSource();
        if (event.getEntity() instanceof Enemy && source.getEntity() instanceof ServerPlayer player) {
            if (state(player, RelicKind.HARM) == 2) damage *= 1.50f;
            int betrayal = state(player, RelicKind.BETRAYAL);
            if (source.is(DamageTypeTags.IS_PROJECTILE) && betrayal != 0) damage *= betrayal == 1 ? 0.75f : 1.25f;
        }
        if (event.getEntity() instanceof ServerPlayer player) {
            if ((source.getEntity() != null || source.getDirectEntity() != null || source.getSourcePosition() != null)
                && state(player, RelicKind.HARM) == 1) damage *= 1.50f;
            int sin = state(player, RelicKind.SIN);
            if (source.is(DamageTypeTags.IS_FIRE) && sin != 0) damage *= sin == 1 ? 1.40f : 0.60f;
            int fake = state(player, RelicKind.FALSE_RETURN);
            if (source.is(DamageTypeTags.IS_FALL) && fake != 0) damage *= fake == 1 ? 1.50f : 0.35f;
            int end = state(player, RelicKind.RETURN);
            if (source.getEntity() instanceof Enemy && end != 0 && cooldown(player, "return", 100)) {
                damage *= end == 1 ? 1.25f : 0.65f;
                pulse(player, RelicKind.RETURN, end == 2);
            }
        }
        event.setNewDamage(damage);
    }

    static void onDeath(LivingDeathEvent event) {
        Trials.onPlayerDefeat(event);
        Trials.onMobDeath(event);
        if (!(event.getEntity() instanceof Enemy) || !(event.getSource().getEntity() instanceof ServerPlayer player)) return;
        int love = state(player, RelicKind.LOVE);
        if (love == 0 || !cooldown(player, "love", 80)) return;
        if (love == 1) player.causeFoodExhaustion(8);
        player.heal(love == 1 ? 1 : 3);
        pulse(player, RelicKind.LOVE, love == 2);
    }

    static void onHeal(LivingHealEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        int malady = state(player, RelicKind.MALADY);
        if (malady != 0) event.setAmount(event.getAmount() * (malady == 1 ? 0.65f : 1.25f));
    }

    static void onXp(PlayerXpEvent.XpChange event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || event.getAmount() < 4) return;
        int reform = state(player, RelicKind.REFORM);
        if (reform != 0) event.setAmount(event.getAmount() + (reform == 1 ? -1 : 1) * (event.getAmount() / 4));
    }

    static void pulse(ServerPlayer player, RelicKind kind, boolean inverted) {
        var level = player.serverLevel();
        int rgb = inverted ? 0x61f1e4 : kind.color;
        var dust = new DustParticleOptions(new Vector3f(((rgb >> 16) & 255) / 255f,
            ((rgb >> 8) & 255) / 255f, (rgb & 255) / 255f), 0.9f);
        for (int i = 0; i < 12; i++) {
            double angle = i * Math.PI / 6;
            level.sendParticles(dust, player.getX() + Math.cos(angle), player.getY() + 0.9,
                player.getZ() + Math.sin(angle), 1, 0, 0, 0, 0);
        }
        level.sendParticles(ParticleTypes.NOTE, player.getX(), player.getY() + 1.5, player.getZ(), 4, 0.4, 0.2, 0.4, 0.5);
        level.playSound(null, player.blockPosition(), SoundEvents.NOTE_BLOCK_CHIME.value(), SoundSource.PLAYERS, 0.65f, inverted ? 1.5f : 0.78f);
    }
}
