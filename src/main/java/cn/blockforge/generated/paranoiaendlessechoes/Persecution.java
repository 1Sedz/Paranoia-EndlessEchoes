package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobSpawnEvent;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.network.PacketDistributor;

final class Persecution {
    static final ResourceKey<Level> DIMENSION = ResourceKey.create(Registries.DIMENSION, GeneratedMod.id("first_persecution"));
    private static final String ENTRY = GeneratedMod.MOD_ID + "_persecution_entry";
    private static final String RETURN = GeneratedMod.MOD_ID + "_persecution_return";
    static final int RADIUS = 256;
    static final int MIST_CLOSE = 42, MIST_RETURN = 62;
    private static final java.util.Map<ServerPlayer, FogVisit> visits = new java.util.WeakHashMap<>();
    private static final class FogVisit {
        int exposure;
        Vec3 lastSafe;
    }

    static CompoundTag state(ServerLevel level) { return level.getServer().getCommandStorage().get(GeneratedMod.id("persecution")); }
    static void save(ServerLevel level, CompoundTag state) { level.getServer().getCommandStorage().set(GeneratedMod.id("persecution"), state); }
    static boolean inside(double x, double z, double cx, double cz, int radius) {
        double dx = x - cx, dz = z - cz;
        return dx * dx + dz * dz <= (double) radius * radius;
    }
    static boolean enter(ServerPlayer player) {
        var level = player.server.getLevel(DIMENSION);
        if (level == null || player.serverLevel() == level) return false;
        LostCitiesCompat.configure(player.server.overworld());
        var data = player.getPersistentData();
        var state = state(level).copy();
        var entry = data.getCompound(ENTRY);
        if (entry.isEmpty()) {
            double x = player.getX(), y = player.getY(), z = player.getZ();
            if (state.contains("x") && !inside(x, z, state.getDouble("x"), state.getDouble("z"), RADIUS - 16)) {
                x = state.getDouble("x"); y = state.getDouble("y"); z = state.getDouble("z");
            }
            y = Mth.clamp(y, level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 3);
            entry.putDouble("x", x); entry.putDouble("y", y); entry.putDouble("z", z);
            entry.putBoolean("streetLanding", true);
            data.put(ENTRY, entry);
        }
        var pos = new Vec3(entry.getDouble("x"), entry.getDouble("y"), entry.getDouble("z"));
        if (entry.getBoolean("streetLanding") || !state.contains("x")) {
            pos = streetLanding(level, pos);
            entry.putDouble("y", pos.y);
            entry.putBoolean("streetLanding", true);
        }
        var floor = BlockPos.containing(pos);
        if (!level.getBlockState(floor).isAir() || !level.getBlockState(floor.above()).isAir() || level.getBlockState(floor.below()).isAir()) {
            for (var at : BlockPos.betweenClosed(floor.offset(-1, -1, -1), floor.offset(1, 1, 1))) {
                if (at.getY() == floor.getY() - 1) level.setBlockAndUpdate(at, Blocks.STONE.defaultBlockState());
                else level.setBlockAndUpdate(at, Blocks.AIR.defaultBlockState());
            }
            // An entry deep in solid terrain gets a clear path upward rather than sealing the player in.
            int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, floor.getX(), floor.getZ());
            if (surface > floor.getY() + 2) for (int y = floor.getY(); y <= surface; y++) {
                var at = new BlockPos(floor.getX(), y, floor.getZ());
                level.setBlockAndUpdate(at.east(), Blocks.STONE.defaultBlockState());
                level.setBlockAndUpdate(at, Blocks.LADDER.defaultBlockState().setValue(net.minecraft.world.level.block.LadderBlock.FACING, net.minecraft.core.Direction.WEST));
            }
        }
        if (!state.contains("x")) {
            state.putDouble("x", pos.x); state.putDouble("y", pos.y); state.putDouble("z", pos.z);
            save(level, state);
        }
        var origin = new CompoundTag();
        origin.putString("dimension", player.level().dimension().location().toString());
        origin.putDouble("x", player.getX()); origin.putDouble("y", player.getY()); origin.putDouble("z", player.getZ());
        data.put(RETURN, origin);
        if (player.changeDimension(new DimensionTransition(level, pos, Vec3.ZERO, player.getYRot(), 0,
            DimensionTransition.PLACE_PORTAL_TICKET)) == null) return false;
        Trials.closeForPersecution(player);
        player.resetFallDistance();
        player.setPortalCooldown();
        PacketDistributor.sendToPlayer(player, new EchoNetwork.Mist(state.getDouble("x"), state.getDouble("z"), 0));
        return true;
    }

    private static Vec3 streetLanding(ServerLevel level, Vec3 entry) {
        var column = BlockPos.containing(entry);
        for (int delta = 0; delta <= 18; delta++) {
            for (int y : new int[]{71 + delta, 71 - delta}) {
                var at = column.atY(y);
                if (level.getBlockState(at).isAir() && level.getBlockState(at.above()).isAir()
                    && level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP))
                    return new Vec3(entry.x, y, entry.z);
            }
        }
        int surface = level.getHeight(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, column.getX(), column.getZ());
        return new Vec3(entry.x, Mth.clamp(surface, level.getMinBuildHeight() + 2, level.getMaxBuildHeight() - 3), entry.z);
    }

    static boolean leave(ServerPlayer player) {
        if (!DIMENSION.equals(player.level().dimension()) || Sanity.locked(player)) return false;
        var origin = player.getPersistentData().getCompound(RETURN);
        var id = net.minecraft.resources.ResourceLocation.tryParse(origin.getString("dimension"));
        var world = id == null ? null : player.server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
        var pos = new Vec3(origin.getDouble("x"), origin.getDouble("y"), origin.getDouble("z"));
        if (world == null || Trials.hasRun(player) || !world.dimension().equals(Level.OVERWORLD)) {
            world = player.server.overworld();
            pos = Vec3.atBottomCenterOf(world.getSharedSpawnPos());
        }
        var landing = BlockPos.containing(pos);
        if (!world.getBlockState(landing).isAir() || !world.getBlockState(landing.above()).isAir() || world.getBlockState(landing.below()).isAir())
            pos = Vec3.atBottomCenterOf(world.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, landing));
        if (player.changeDimension(new DimensionTransition(world, pos, Vec3.ZERO, player.getYRot(), 0, DimensionTransition.PLACE_PORTAL_TICKET)) == null) return false;
        if (!RelicMechanics.score(player).isEmpty()) player.getAttribute(Sanity.VALUE).setBaseValue(Sanity.MAX);
        return true;
    }

    static void tick(ServerPlayer player) {
        EntranceScene.tick(player);
        BossControl.tick(player);
        var level = player.serverLevel();
        if (!DIMENSION.equals(level.dimension())) {
            visits.remove(player);
            return;
        }
        var state = state(level);
        if (!state.contains("x")) return;
        double cx = state.getDouble("x"), cz = state.getDouble("z");
        var visit = visits.computeIfAbsent(player, p -> new FogVisit());
        boolean exposed = !player.isSpectator() && !Sanity.locked(player) && !EntranceScene.locked(player)
            && !inside(player.getX(), player.getZ(), cx, cz, RADIUS);
        if (exposed) {
            int elapsed = ++visit.exposure;
            if (elapsed == 1 || elapsed == MIST_CLOSE || elapsed % 10 == 0)
                PacketDistributor.sendToPlayer(player, new EchoNetwork.Mist(cx, cz, elapsed));
            if (elapsed >= MIST_RETURN && player.isAlive() && !Sanity.locked(player)) {
                var safe = safeReturn(level, player, visit, cx, cz);
                player.stopRiding();
                if (player.isFallFlying()) player.stopFallFlying();
                player.setDeltaMovement(Vec3.ZERO);
                player.connection.teleport(safe.x, safe.y, safe.z, player.getYRot(), player.getXRot());
                player.resetFallDistance();
                visit.exposure = 0;
                PacketDistributor.sendToPlayer(player, new EchoNetwork.Mist(cx, cz, -1));
            }
        } else {
            if (!player.isSpectator() && player.onGround() && !player.isInWater()
                && inside(player.getX(), player.getZ(), cx, cz, RADIUS - 4)) visit.lastSafe = player.position();
            if (visit.exposure != 0 || player.tickCount % 20 == 0)
                PacketDistributor.sendToPlayer(player, new EchoNetwork.Mist(cx, cz, 0));
            visit.exposure = 0;
        }
        if (!player.isSpectator() && player.tickCount % 20 == 0) GuideDiscoveries.unlock(player, "first_persecution");
        House.tick(level, player, state);
        GuideDiscoveries.tick(level, player, state);
        PersecutionMobs.tickPlayer(level, player, state);
    }

    private static Vec3 safeReturn(ServerLevel level, ServerPlayer player, FogVisit visit, double cx, double cz) {
        if (visit.lastSafe != null && level.hasChunkAt(BlockPos.containing(visit.lastSafe))
            && level.noCollision(player, player.getBoundingBox().move(visit.lastSafe.subtract(player.position())))
            && !level.noCollision(player, player.getBoundingBox().move(visit.lastSafe.subtract(player.position()).add(0, -.08, 0))))
            return visit.lastSafe;
        double dx = player.getX() - cx, dz = player.getZ() - cz;
        double scale = (RADIUS - 7) / Math.hypot(dx, dz);
        return Vec3.atBottomCenterOf(level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,
            BlockPos.containing(cx + dx * scale, 0, cz + dz * scale)));
    }

    static void logout(net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            visits.remove(player);
            EntranceScene.forget(player);
        }
    }

    private static boolean disallowed(net.minecraft.world.entity.MobSpawnType reason) {
        if (reason == null) return false;
        return switch (reason) {
            case NATURAL, CHUNK_GENERATION, PATROL, REINFORCEMENT, EVENT, STRUCTURE, JOCKEY, SPAWNER, TRIAL_SPAWNER -> true;
            default -> false;
        };
    }

    static void onSpawn(MobSpawnEvent.PositionCheck event) {
        if (DIMENSION.equals(event.getLevel().getLevel().dimension()) && disallowed(event.getSpawnType()))
            event.setResult(MobSpawnEvent.PositionCheck.Result.FAIL);
    }

    static void onJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!event.getLevel().isClientSide && DIMENSION.equals(event.getLevel().dimension())
            && event.getEntity() instanceof net.minecraft.world.entity.Mob mob && (mob instanceof net.minecraft.world.entity.animal.Bee || disallowed(mob.getSpawnType()))) event.setCanceled(true);
    }

    // Inspect only block-entity positions, including packed ones from older saves. Do not
    // query neighbours or write blocks while the chunk is still being promoted to FULL.
    private static final java.util.Map<ServerLevel,java.util.Set<BlockPos>> nests = new java.util.WeakHashMap<>();
    static void loaded(net.neoforged.neoforge.event.level.ChunkEvent.Load event) {
        if (!(event.getLevel() instanceof ServerLevel world) || !DIMENSION.equals(world.dimension())) return;
        var chunk = event.getChunk();
        for (var pos : chunk.getBlockEntitiesPos()) {
            var state = chunk.getBlockState(pos);
            if (state.is(net.minecraft.world.level.block.Blocks.BEE_NEST) || state.is(net.minecraft.world.level.block.Blocks.BEEHIVE))
                nests.computeIfAbsent(world, k -> new java.util.HashSet<>()).add(pos.immutable());
        }
    }
    static void clearNests(net.neoforged.neoforge.event.tick.LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel world) || !DIMENSION.equals(world.dimension())) return;
        var pending = nests.remove(world);
        if (pending == null) return;
        for (var pos : pending) if (world.hasChunkAt(pos) && world.getBlockState(pos).getBlock() instanceof net.minecraft.world.level.block.BeehiveBlock)
            world.removeBlock(pos, false);
    }

    static void onStart(ServerStartedEvent event) {
        LostCitiesCompat.configure(event.getServer().overworld());
        var level = event.getServer().getLevel(DIMENSION);
        if (level != null) PersecutionMobs.loadResident(level);
    }

    static void clonePlayer(ServerPlayer prior, ServerPlayer next) {
        if (prior.getPersistentData().contains(ENTRY)) next.getPersistentData().put(ENTRY, prior.getPersistentData().getCompound(ENTRY).copy());
    }
}
