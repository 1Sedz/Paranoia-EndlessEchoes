package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.monster.MagmaCube;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelAccessor;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.LivingExperienceDropEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.level.BlockEvent;
import net.neoforged.neoforge.event.level.ExplosionEvent;

final class Trials {
    private static final String RUN = GeneratedMod.MOD_ID + "_trial";
    private static final String MARK = GeneratedMod.MOD_ID + "_trial_mob";
    private static final String COUNTER = GeneratedMod.MOD_ID + "_arena_index";
    private static final int FLOOR = 80;
    private static final int RADIUS = 10;
    private static final int LIMIT = 20 * 180;
    private static final int[] COMBAT_X = {-5, 5, -5, 5, 0, 0};
    private static final int[] COMBAT_Z = {-5, -5, 5, 5, -5, 5};
    private static final int[] NOTE_X = {0, 6, 0, -6};
    private static final int[] NOTE_Z = {-6, 0, 6, 0};
    private static final int[] MIRROR_HEIGHT = {5, 1, 1, 1};
    private static final int[] MIRROR_X = {0, 7, 0, -7};
    private static final int[] MIRROR_Z = {-7, 0, 7, 0};
    private static final BlockPos EXIT = new BlockPos(0, 1, 9);

    private static CompoundTag run(ServerPlayer player) { return player.getPersistentData().getCompound(RUN); }
    static boolean hasRun(ServerPlayer player) { return player.getPersistentData().contains(RUN); }
    private static BlockPos origin(CompoundTag run) { return BlockPos.of(run.getLong("origin")); }

    static boolean canEnter(ServerPlayer player, RelicKind kind) {
        if (!Rituals.ready(player, kind)) return false;
        var destination = player.server.getLevel(kind.dimension);
        if (destination == null) {
            player.displayClientMessage(RelicMechanics.text("unavailable"), true);
            return false;
        }
        if (destination.getDifficulty() == Difficulty.PEACEFUL && enemies(kind).length != 0) {
            player.displayClientMessage(RelicMechanics.text("trial_spawn_failed"), true);
            return false;
        }
        return true;
    }

    static boolean enter(ServerPlayer player, RelicKind kind) {
        if (!canEnter(player, kind)) return false;
        var destination = player.server.getLevel(kind.dimension);
        var score = RelicMechanics.score(player);
        UUID scoreId = RelicMechanics.identity(score, true);
        if (scoreId == null) return false;
        var tag = new CompoundTag();
        // Command storage persists the allocator across restarts without occupying any block.
        var storage = player.server.getCommandStorage();
        var counterKey = GeneratedMod.id(COUNTER);
        var counter = storage.get(counterKey).copy();
        int index = counter.getInt("next");
        if (index < 0 || index >= 1_000_000) return false;
        counter.putInt("next", index + 1);
        storage.set(counterKey, counter);
        var origin = new BlockPos(32 + (index % 1024) * 64, FLOOR, 32 + (index / 1024) * 64);
        tag.putLong("origin", origin.asLong());
        tag.putLong("return", player.blockPosition().asLong());
        tag.putFloat("yaw", player.getYRot());
        tag.putFloat("pitch", player.getXRot());
        tag.putString("kind", kind.id);
        tag.putUUID("score", scoreId);
        tag.putUUID("token", UUID.randomUUID());
        tag.putInt("time", LIMIT);
        build(destination, origin, kind);
        player.getPersistentData().put(RUN, tag);
        if (player.changeDimension(new DimensionTransition(destination, Vec3.atBottomCenterOf(origin.above()), Vec3.ZERO,
            180, 0, DimensionTransition.PLACE_PORTAL_TICKET)) == null) {
            player.getPersistentData().remove(RUN);
            return false;
        }
        player.setPortalCooldown();
        player.sendSystemMessage(kind.text("trial"));
        player.sendSystemMessage(RelicMechanics.text("trial_exit"));
        RelicMechanics.pulse(player, kind, false);
        return true;
    }

    private static void build(ServerLevel level, BlockPos origin, RelicKind kind) {
        for (int x = -RADIUS; x <= RADIUS; x++) for (int z = -RADIUS; z <= RADIUS; z++) {
            level.setBlock(origin.offset(x, 0, z), (x == 0 || z == 0 ? kind.accent : Blocks.SMOOTH_STONE).defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 9, z), Blocks.BARRIER.defaultBlockState(), 3);
            if (Math.abs(x) == RADIUS || Math.abs(z) == RADIUS) for (int y = 1; y <= 8; y++)
                level.setBlock(origin.offset(x, y, z), Blocks.BARRIER.defaultBlockState(), 3);
        }
        for (int x : new int[]{-8, 8}) for (int z : new int[]{-8, 8}) {
            for (int y = 1; y <= 3; y++) level.setBlock(origin.offset(x, y, z), kind.focus.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 4, z), Blocks.SEA_LANTERN.defaultBlockState(), 3);
        }
        level.setBlock(origin.offset(EXIT), Blocks.LODESTONE.defaultBlockState(), 3);
        if (sequence(kind).length > 0) for (int i = 0; i < 4; i++) {
            var note = notePos(origin, kind, i);
            level.setBlock(note.below(), kind.focus.defaultBlockState(), 3);
            level.setBlock(note, Blocks.NOTE_BLOCK.defaultBlockState(), 3);
        }
        if (kind == RelicKind.FALSE_RETURN) for (int h = 1; h <= 4; h++) {
            for (int x = -1; x <= 1; x++) level.setBlock(origin.offset(x, h, -h - 3), kind.focus.defaultBlockState(), 3);
        }
        if (kind == RelicKind.HARM) for (int z : new int[]{-3, 3}) {
            level.setBlock(origin.offset(0, 1, z), Blocks.REDSTONE_LAMP.defaultBlockState(), 3);
        }
        if (kind == RelicKind.LOVE) for (int x : new int[]{-3, 3}) {
            level.setBlock(origin.offset(x, 0, 0), Blocks.AMETHYST_BLOCK.defaultBlockState(), 3);
            level.setBlock(origin.offset(x, 1, 0), Blocks.AMETHYST_CLUSTER.defaultBlockState(), 3);
        }
        if (kind == RelicKind.MALADY) for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) {
            level.setBlock(origin.offset(x, 1, z), Blocks.COBWEB.defaultBlockState(), 3);
        }
        if (kind == RelicKind.SIN) for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) {
            level.setBlock(origin.offset(x, 0, z), Blocks.MAGMA_BLOCK.defaultBlockState(), 3);
        }
        if (kind == RelicKind.BETRAYAL) for (int x : new int[]{-3, 3}) for (int z : new int[]{-3, 3}) {
            for (int y = 1; y <= 2; y++) level.setBlock(origin.offset(x, y, z), Blocks.IRON_BLOCK.defaultBlockState(), 3);
        }
    }

    private static BlockPos notePos(BlockPos origin, RelicKind kind, int i) {
        return kind == RelicKind.FALSE_RETURN ? origin.offset(MIRROR_X[i], MIRROR_HEIGHT[i], MIRROR_Z[i])
            : origin.offset(NOTE_X[i], 1, NOTE_Z[i]);
    }

    private static int[] sequence(RelicKind kind) {
        return switch (kind) {
            case REFORM -> new int[]{0, 1, 2, 3};
            case VOID -> new int[]{3, 1, 0, 2, 3};
            case FALSE_RETURN -> new int[]{2, 3, 1, 0, 2, 1};
            default -> new int[0];
        };
    }

    private static EntityType<?>[] enemies(RelicKind kind) {
        return switch (kind) {
            case HARM -> new EntityType<?>[]{EntityType.ZOMBIE, EntityType.ZOMBIE, EntityType.HUSK};
            case LOVE -> new EntityType<?>[]{EntityType.SPIDER, EntityType.ZOMBIE};
            case SIN -> new EntityType<?>[]{EntityType.BLAZE, EntityType.BLAZE, EntityType.MAGMA_CUBE};
            case BETRAYAL -> new EntityType<?>[]{EntityType.SKELETON, EntityType.STRAY, EntityType.BOGGED, EntityType.SKELETON};
            case MALADY -> new EntityType<?>[]{EntityType.CAVE_SPIDER, EntityType.CAVE_SPIDER, EntityType.HUSK, EntityType.HUSK};
            case RETURN -> new EntityType<?>[]{EntityType.VINDICATOR, EntityType.SKELETON, EntityType.HUSK, EntityType.SPIDER, EntityType.PILLAGER, EntityType.VINDICATOR};
            default -> new EntityType<?>[0];
        };
    }

    private static AABB bounds(BlockPos p) { return new AABB(p).inflate(11, 14, 11); }
    private static boolean marked(Entity mob, CompoundTag run) {
        return mob.getPersistentData().hasUUID(MARK) && mob.getPersistentData().getUUID(MARK).equals(run.getUUID("token"));
    }

    private static boolean spawn(ServerPlayer player, CompoundTag run, RelicKind kind) {
        var level = player.serverLevel();
        var center = origin(run);
        var mobs = enemies(kind);
        if (mobs.length == 0) return true;
        if (level.getDifficulty() == Difficulty.PEACEFUL) return false;
        for (int i = 0; i < mobs.length; i++) {
            if (!(mobs[i].create(level) instanceof Mob mob)) return false;
            mob.moveTo(center.getX() + COMBAT_X[i] + .5, center.getY() + 1, center.getZ() + COMBAT_Z[i] + .5, 0, 0);
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.TRIGGERED, null);
            if (mob instanceof MagmaCube cube) cube.setSize(1, true);
            mob.setGlowingTag(true);
            mob.setPersistenceRequired();
            mob.getPersistentData().putUUID(MARK, run.getUUID("token"));
            mob.getPersistentData().putInt("paranoia_target", i);
            if (!level.addFreshEntity(mob)) return false;
            mob.setTarget(player);
        }
        return true;
    }

    static void tick(ServerPlayer player) {
        if (!hasRun(player)) {
            if (isEcho(player.level()) && !player.isSpectator()) returnToWorld(player, new CompoundTag());
            return;
        }
        var tag = run(player);
        if (tag.contains("outcome")) {
            leave(player, tag);
            return;
        }
        var kind = RelicKind.byId(tag.getString("kind"));
        if (kind == null || !player.level().dimension().equals(kind.dimension)) {
            abort(player, "trial_failed");
            return;
        }
        var center = origin(tag);
        int time = tag.getInt("time");
        if (time <= 0 || !validLoadout(player, tag, kind) || !bounds(center).contains(player.position())) {
            abort(player, "trial_failed");
            return;
        }
        if (time == LIMIT - 20 && !spawn(player, tag, kind)) { abort(player, "trial_spawn_failed"); return; }
        tag.putInt("time", time - 1);
        if (time % 20 == 0) {
            int total = Math.max(sequence(kind).length, enemies(kind).length);
            if (tag.getInt("progress") >= total) { finish(player, kind); return; }
            player.displayClientMessage(RelicMechanics.text("trial_progress", tag.getInt("progress"), total, time / 20), true);
        }
    }

    static boolean handleClick(ServerPlayer player, BlockPos pos) {
        if (!hasRun(player)) return false;
        var tag = run(player);
        var kind = RelicKind.byId(tag.getString("kind"));
        if (kind == null || tag.contains("outcome") || !player.level().dimension().equals(kind.dimension)) return false;
        var center = origin(tag);
        if (pos.equals(center.offset(EXIT))) { abort(player, "trial_abandoned"); return true; }
        int[] sequence = sequence(kind);
        if (sequence.length == 0) return false;
        for (int i = 0; i < NOTE_X.length; i++) if (pos.equals(notePos(center, kind, i))) {
            if (!validLoadout(player, tag, kind)) { abort(player, "trial_failed"); return true; }
            int progress = tag.getInt("progress");
            if (progress >= sequence.length) return true;
            var note = Vec3.atCenterOf(pos.above());
            player.serverLevel().sendParticles(ParticleTypes.NOTE, note.x, note.y - 0.25, note.z, 1, 0, 0, 0, 0);
            player.serverLevel().playSound(null, pos, SoundEvents.NOTE_BLOCK_HARP.value(), SoundSource.BLOCKS, 0.8f, 0.7f + i * 0.25f);
            if (sequence[progress] != i) {
                tag.putInt("progress", 0);
                player.displayClientMessage(RelicMechanics.text("trial_wrong"), true);
            } else {
                tag.putInt("progress", progress + 1);
                RelicMechanics.pulse(player, kind, false);
                if (progress + 1 == sequence.length) finish(player, kind);
            }
            return true;
        }
        return false;
    }

    static void onMobDeath(LivingDeathEvent event) {
        var mob = event.getEntity();
        if (!mob.getPersistentData().hasUUID(MARK)) return;
        for (var nearby : mob.level().players()) if (nearby instanceof ServerPlayer player && hasRun(player)) {
            var run = run(player);
            if (!marked(mob, run)) continue;
            var kind = RelicKind.byId(run.getString("kind"));
            if (kind == null || !player.level().dimension().equals(kind.dimension)) return;
            int index = mob.getPersistentData().getInt("paranoia_target");
            int kills = run.getInt("kills") | (1 << index);
            run.putInt("kills", kills);
            run.putInt("progress", Integer.bitCount(kills));
            return;
        }
    }

    private static boolean validLoadout(ServerPlayer player, CompoundTag tag, RelicKind kind) {
        return player.isAlive() && !player.isSpectator() && tag.hasUUID("score")
            && tag.getUUID("score").equals(RelicMechanics.identity(RelicMechanics.score(player), false))
            && RelicMechanics.relics(player).contains(kind);
    }

    private static void finish(ServerPlayer player, RelicKind kind) {
        if (!validLoadout(player, run(player), kind)) {
            abort(player, "trial_failed");
            return;
        }
        RelicMechanics.invert(RelicMechanics.score(player), kind);
        RelicMechanics.pulse(player, kind, true);
        abort(player, "trial_won");
    }

    private static void removeMobs(ServerPlayer player, CompoundTag tag) {
        var kind = RelicKind.byId(tag.getString("kind"));
        if (kind == null || !tag.hasUUID("token")) return;
        var level = player.server.getLevel(kind.dimension);
        if (level != null) for (var mob : level.getEntitiesOfClass(Mob.class, bounds(origin(tag)).inflate(6), e -> marked(e, tag))) mob.discard();
    }

    static void closeForPersecution(ServerPlayer player) {
        if (!hasRun(player)) return;
        removeMobs(player, run(player));
        player.getPersistentData().remove(RUN);
    }

    private static void abort(ServerPlayer player, String message) {
        var tag = run(player);
        removeMobs(player, tag);
        tag.putString("outcome", message);
        leave(player, tag);
    }

    private static void leave(ServerPlayer player, CompoundTag tag) {
        if (!returnToWorld(player, tag)) return;
        player.getPersistentData().remove(RUN);
        player.sendSystemMessage(RelicMechanics.text(tag.getString("outcome")));
    }

    private static boolean returnToWorld(ServerPlayer player, CompoundTag run) {
        var overworld = player.server.overworld();
        var spawn = overworld.getSharedSpawnPos();
        var dest = run.contains("return") ? findSafe(overworld, BlockPos.of(run.getLong("return"))) : null;
        if (dest == null) dest = findSafe(overworld, overworld.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, spawn));
        if (dest == null) dest = spawn;
        var point = Vec3.atBottomCenterOf(dest);
        var transition = new DimensionTransition(overworld, point, Vec3.ZERO,
            run.getFloat("yaw"), run.getFloat("pitch"), DimensionTransition.PLACE_PORTAL_TICKET);
        if (player.changeDimension(transition) == null) return false;
        player.resetFallDistance();
        player.setPortalCooldown();
        return true;
    }

    private static BlockPos findSafe(ServerLevel level, BlockPos near) {
        for (BlockPos at : BlockPos.withinManhattan(near, 4, 3, 4)) {
            if (!level.getWorldBorder().isWithinBounds(at) || level.isOutsideBuildHeight(at.above())) continue;
            var feet = level.getBlockState(at);
            var head = level.getBlockState(at.above());
            var floor = level.getBlockState(at.below());
            if (feet.isAir() && head.isAir() && floor.isFaceSturdy(level, at.below(), Direction.UP)
                && !floor.is(Blocks.MAGMA_BLOCK) && !floor.is(Blocks.CACTUS) && !floor.is(Blocks.CAMPFIRE)
                && !floor.is(Blocks.SOUL_CAMPFIRE)) return at.immutable();
        }
        return null;
    }

    static void onClone(PlayerEvent.Clone event) {
        if (!(event.getOriginal() instanceof ServerPlayer old) || !(event.getEntity() instanceof ServerPlayer player) || !hasRun(old)) return;
        player.getPersistentData().put(RUN, run(old).copy());
        if (event.isWasDeath()) run(player).putBoolean("death", true);
    }

    static void onRespawn(PlayerEvent.PlayerRespawnEvent event) {
        if (event.getEntity() instanceof ServerPlayer player && hasRun(player) && run(player).getBoolean("death")) {
            // Let the respawn finish before changing dimension on the next player tick.
            removeMobs(player, run(player));
            run(player).putString("outcome", "trial_failed");
        }
    }

    static void onPlayerDefeat(LivingDeathEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player) || !hasRun(player) || !isEcho(player.level())) return;
        event.setCanceled(true);
        player.setHealth(Math.max(1, player.getMaxHealth() / 2));
        player.clearFire();
        player.removeEffect(net.minecraft.world.effect.MobEffects.POISON);
        player.removeEffect(net.minecraft.world.effect.MobEffects.WITHER);
        player.invulnerableTime = 40;
        var tag = run(player);
        removeMobs(player, tag);
        tag.putString("outcome", "trial_defeated");
    }

    static boolean isEcho(LevelAccessor accessor) {
        if (!(accessor instanceof Level level)) return false;
        for (var kind : RelicKind.values()) if (kind.dimension.equals(level.dimension())) return true;
        return false;
    }

    static void onBreak(BlockEvent.BreakEvent event) {
        if (isEcho(event.getLevel())) event.setCanceled(true);
    }

    static void onPlace(BlockEvent.EntityPlaceEvent event) {
        if (isEcho(event.getLevel())) event.setCanceled(true);
    }

    static void onExplosion(ExplosionEvent.Detonate event) {
        if (isEcho(event.getLevel())) event.getAffectedBlocks().clear();
    }

    static void onDrops(LivingDropsEvent event) {
        if (event.getEntity().getPersistentData().hasUUID(MARK)) event.setCanceled(true);
    }

    static void onExperience(LivingExperienceDropEvent event) {
        if (event.getEntity().getPersistentData().hasUUID(MARK)) event.setDroppedExperience(0);
    }

    static void onLogout(PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) Rituals.clear(player);
    }
}
