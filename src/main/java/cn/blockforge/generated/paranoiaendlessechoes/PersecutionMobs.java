package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.Comparator;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.level.TicketType;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.event.entity.EntityAttributeCreationEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.player.AttackEntityEvent;
import net.neoforged.neoforge.registries.DeferredRegister;

final class PersecutionMobs {
    private static final DeferredRegister<EntityType<?>> TYPES = DeferredRegister.create(Registries.ENTITY_TYPE, GeneratedMod.MOD_ID);
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<EchoButterfly>> RED = TYPES.register("butterfly",
        () -> EntityType.Builder.<EchoButterfly>of(EchoButterfly::new, MobCategory.AMBIENT).sized(.5f, .9f).clientTrackingRange(8).updateInterval(2).build(GeneratedMod.id("butterfly").toString()));
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<EchoButterfly.Golden>> GOLD = TYPES.register("golden_butterfly",
        () -> EntityType.Builder.<EchoButterfly.Golden>of(EchoButterfly.Golden::new, MobCategory.MONSTER).sized(.5f, .9f).clientTrackingRange(8).updateInterval(2).build(GeneratedMod.id("golden_butterfly").toString()));
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<Perpetrator>> BOSS = TYPES.register("perpetrator",
        () -> EntityType.Builder.<Perpetrator>of(Perpetrator::new, MobCategory.MONSTER).sized(.6f, 1.95f).clientTrackingRange(12).updateInterval(1).build(GeneratedMod.id("perpetrator").toString()));
    static final net.neoforged.neoforge.registries.DeferredHolder<EntityType<?>, EntityType<InkEcho>> INK = TYPES.register("ink_echo",
        () -> EntityType.Builder.<InkEcho>of(InkEcho::new, MobCategory.MISC).sized(.54f,.65f).noSave().clientTrackingRange(10).updateInterval(1).build(GeneratedMod.id("ink_echo").toString()));
    private static final TicketType<Integer> HUNT = TicketType.create("persecution_hunt", Comparator.<Integer>naturalOrder(), 40);

    private static final net.neoforged.neoforge.common.world.chunk.TicketController RESIDENT =
        new net.neoforged.neoforge.common.world.chunk.TicketController(GeneratedMod.id("perpetrator_resident"));

    static void register(IEventBus bus) {
        GeneratedMod.registerWithLegacyIds(TYPES, bus);
        GoldButterflyParticle.register(bus);
        bus.addListener(PersecutionMobs::attributes);
        bus.addListener((net.neoforged.neoforge.common.world.chunk.RegisterTicketControllersEvent event) -> event.register(RESIDENT));
    }
    private static void attributes(EntityAttributeCreationEvent event) {
        event.put(RED.get(), EchoButterfly.stats().build()); event.put(GOLD.get(), EchoButterfly.stats().build()); event.put(BOSS.get(), Perpetrator.stats().build());
    }
    static void keepLoaded(ServerLevel level, Perpetrator boss) {
        var at = boss.chunkPosition();
        level.getChunkSource().addRegionTicket(HUNT, at, 2, boss.getId());
        var previous = boss.residentChunk;
        if (!at.equals(previous)) {
            RESIDENT.forceChunk(level, boss, at.x, at.z, true, true);
            if (previous != null) RESIDENT.forceChunk(level, boss, previous.x, previous.z, false, true);
            boss.residentChunk = at;
        }
        if (!level.dimension().equals(Persecution.DIMENSION)) return;
        var prior = ecology(level);
        if (!prior.hasUUID("Boss") || !boss.getUUID().equals(prior.getUUID("Boss")) || prior.getLong("Chunk") == boss.chunkPosition().toLong()) return;
        var data = prior.copy(); data.putLong("Chunk", boss.chunkPosition().toLong()); saveEcology(level, data);
    }
    static void loadResident(ServerLevel level) {
        var data = ecology(level);
        if (data.hasUUID("Boss") && level.getEntity(data.getUUID("Boss")) == null && data.contains("Chunk"))
            level.getChunkSource().addRegionTicket(HUNT, new ChunkPos(data.getLong("Chunk")), 2, -1);
    }
    private static final net.minecraft.resources.ResourceLocation ECOLOGY = GeneratedMod.id("persecution_ecology");
    private static CompoundTag ecology(ServerLevel level) { return level.getServer().getCommandStorage().get(ECOLOGY); }
    private static void saveEcology(ServerLevel level, CompoundTag data) { level.getServer().getCommandStorage().set(ECOLOGY, data); }
    static boolean bossPresent(ServerLevel level) {
        if (ecology(level).hasUUID("Boss")) return true;
        for (var entity : level.getAllEntities()) if (entity instanceof Perpetrator boss && !boss.isRemoved()) return true;
        return false;
    }
    static void leave(ServerLevel level, Perpetrator boss) {
        var at = boss.residentChunk == null ? boss.chunkPosition() : boss.residentChunk;
        RESIDENT.forceChunk(level, boss, at.x, at.z, false, true);
        level.getChunkSource().removeRegionTicket(HUNT, at, 2, boss.getId());
        if (!level.dimension().equals(Persecution.DIMENSION)) return;
        var prior = ecology(level);
        if (!prior.hasUUID("Boss") || !boss.getUUID().equals(prior.getUUID("Boss"))) return;
        var data = prior.copy();
        data.remove("Boss"); data.remove("Chunk");
        saveEcology(level, data);
    }
    static void onEntityJoin(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level) || !level.dimension().equals(Persecution.DIMENSION)) return;
        if (event.getEntity() instanceof EchoButterfly butterfly) {
            if (bossPresent(level) || !butterfly.admit(ecology(level).getInt("Generation"), event.loadedFromDisk()))
                event.setCanceled(true);
        } else if (event.getEntity() instanceof Perpetrator boss && !event.isCanceled()) {
            var prior = ecology(level);
            if (prior.hasUUID("Boss")) return;
            var data = prior.copy();
            data.putInt("Generation", data.getInt("Generation") + 1);
            data.putUUID("Boss", boss.getUUID()); data.putLong("Chunk", boss.chunkPosition().toLong());
            saveEcology(level, data);
        }
    }
    static void tickPlayer(ServerLevel level, ServerPlayer player, CompoundTag state) {
        if (player.isSpectator() || player.isCreative() || (player.tickCount + player.getId()) % 80 != 0) return;
        if (bossPresent(level)) { loadResident(level); return; }
        if (!level.getGameRules().getBoolean(net.minecraft.world.level.GameRules.RULE_DOMOBSPAWNING)
            || EntranceScene.locked(player) || level.random.nextInt(4) == 0) return;
        var resident = level.getEntitiesOfClass(EchoButterfly.class, player.getBoundingBox().inflate(42), b -> !b.melting());
        int totalBudget = 14 - resident.size();
        if (totalBudget <= 0) return;
        var random = level.random;
        boolean golden = level.getDifficulty() != Difficulty.PEACEFUL && random.nextInt(5) < 3;
        int speciesBudget = (golden ? 10 : 8) - (int) resident.stream().filter(b -> b.golden() == golden).count();
        if (speciesBudget <= 0) return;
        for (int attempt = 0; attempt < 6; attempt++) {
            if (spawnGroup(level, player, state, golden, Math.min(totalBudget, speciesBudget))) break;
        }
    }
    private static boolean spawnGroup(ServerLevel level, ServerPlayer player, CompoundTag state, boolean golden, int budget) {
        var random = level.random;
        double a = random.nextDouble() * Math.PI * 2, r = 12 + random.nextDouble() * 15;
        int x = net.minecraft.util.Mth.floor(player.getX() + Math.cos(a) * r), z = net.minecraft.util.Mth.floor(player.getZ() + Math.sin(a) * r);
        if (!Persecution.inside(x, z, state.getDouble("x"), state.getDouble("z"), Persecution.RADIUS - 10)) return false;
        if (!level.hasChunk(x >> 4, z >> 4)) return false;
        var floor = level.getHeightmapPos(Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, new BlockPos(x, 0, z));
        int baseY = player.getBlockY();
        BlockPos perch = null;
        for (int step = 0; step <= 24 && perch == null; step++) {
            int y = baseY + (step % 2 == 0 ? step / 2 : -(step + 1) / 2);
            var at = floor.atY(y);
            if (!level.getBlockState(at).isAir() || !level.getBlockState(at.below()).isFaceSturdy(level, at.below(), net.minecraft.core.Direction.UP)) continue;
            if (golden ? level.getBrightness(LightLayer.BLOCK, at) == 0 : (
                level.getBrightness(LightLayer.SKY, at) >= 9 && level.getBlockState(at.below()).is(BlockTags.ANIMALS_SPAWNABLE_ON))) perch = at;
        }
        if (perch == null) return false;
        int count = Math.min(budget, golden ? 6 + random.nextInt(3) : 3 + random.nextInt(3));
        int spawned = 0;
        for (int i = 0; i < count * 4 && spawned < count; i++) {
            var at = perch.offset(random.nextInt(5) - 2, random.nextInt(3), random.nextInt(5) - 2);
            if (!level.hasChunk(at.getX() >> 4, at.getZ() >> 4) || !level.getBlockState(at).isAir()
                || golden && level.getBrightness(LightLayer.BLOCK, at) != 0) continue;
            EchoButterfly mob = golden ? GOLD.get().create(level) : RED.get().create(level);
            if (mob == null) continue;
            mob.moveTo(at.getX() + random.nextDouble() * .4 + .3, at.getY() + .05, at.getZ() + random.nextDouble() * .4 + .3, random.nextFloat() * 360, 0);
            if (level.noCollision(mob) && level.addFreshEntity(mob)) spawned++;
        }
        return spawned > 0;
    }
    static void onAttack(AttackEntityEvent event) {
        if (!event.isCanceled() && event.getEntity() instanceof ServerPlayer player && event.getTarget() instanceof EchoButterfly butterfly && !butterfly.melting()
            && !player.getMainHandItem().is(GeneratedMod.TANG_DAO.get())) trigger(player);
    }
    static void onHurt(LivingDamageEvent.Post event) {
        if (event.getNewDamage() > 0 && event.getEntity() instanceof ServerPlayer player && player.isAlive()) trigger(player);
    }
    private static void trigger(ServerPlayer player) {
        var level = player.serverLevel();
        if (!level.dimension().equals(Persecution.DIMENSION) || player.isSpectator() || player.isCreative()
            || Sanity.locked(player) || EntranceScene.locked(player)) return;
        var nearby = level.getEntitiesOfClass(EchoButterfly.class, player.getBoundingBox().inflate(12),
            b -> b.isAlive() && !b.melting() && b.distanceToSqr(player) <= 144);
        if (nearby.size() < 6 || bossPresent(level)) return;
        var boss = BOSS.get().create(level);
        if (boss == null) return;
        Vec3 at = sceneSite(level, player, boss);
        if (at == null) return;
        var towards = player.position().subtract(at);
        float yaw = (float)Math.toDegrees(Math.atan2(-towards.x, towards.z));
        boss.moveTo(at.x, at.y, at.z, yaw, 0);
        boss.setYBodyRot(yaw);
        boss.setYHeadRot(yaw);
        boss.begin(player);
        if (!level.addFreshEntity(boss)) return;
        keepLoaded(level, boss);
        Sanity.remember(player,1);
        EntranceScene.start(player, boss);
        clearButterflies(level, nearby, at.add(0, .04, 0));
        level.playSound(null, boss.blockPosition(), SoundEvents.WARDEN_EMERGE, SoundSource.HOSTILE, .75f, .61f);
    }
    static void clearButterflies(ServerLevel level, java.util.Collection<EchoButterfly> animate, Vec3 at) {
        var butterflies = new java.util.ArrayList<EchoButterfly>();
        for (var entity : level.getAllEntities()) if (entity instanceof EchoButterfly b && !b.melting()) butterflies.add(b);
        for (var butterfly : butterflies) {
            if (animate.contains(butterfly)) butterfly.melt(at);
            else butterfly.discard();
        }
    }
    private static Vec3 sceneSite(ServerLevel level, ServerPlayer player, Perpetrator boss) {
        for (double distance : new double[]{3.6, 2.7, 1.9, 1.2}) for (int angle : new int[]{180, 150, 210, 110, 250, 65, 295, 0}) {
            var column = BlockPos.containing(player.position().add(Vec3.directionFromRotation(0, player.getYRot() + angle).scale(distance)));
            for (int dy : new int[]{0, -1, 1, -2, 2, -3}) {
                var pos = column.offset(0, dy, 0);
                if (!level.hasChunkAt(pos) || !level.getWorldBorder().isWithinBounds(pos)
                    || !level.getBlockState(pos.below()).isFaceSturdy(level, pos.below(), net.minecraft.core.Direction.UP)) continue;
                var at = Vec3.atBottomCenterOf(pos);
                if (player.position().subtract(at).horizontalDistanceSqr() < 1.21
                    || !level.getFluidState(pos).isEmpty() || !level.noCollision(boss, boss.getBoundingBox().move(at.subtract(boss.position())))) continue;
                var eye = player.getEyePosition();
                boolean visible = true;
                for (double aim : new double[]{.17, 1.2}) {
                    if (level.clip(new net.minecraft.world.level.ClipContext(eye, at.add(0, aim, 0),
                        net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, player))
                        .getType() != net.minecraft.world.phys.HitResult.Type.MISS) { visible = false; break; }
                }
                if (visible) return at;
            }
        }
        return null;
    }
    static void shadow(ServerLevel level, Perpetrator boss) {
        int age = Perpetrator.INTRO_TICKS - boss.intro();
        if (age < EntranceScene.BREAK && age % 4 == 0)
            level.sendParticles(GoldButterflyParticle.TYPE.get(), boss.getX(), boss.getY() + .06, boss.getZ(), 5, .41, .035, .41, .01);
        if (age == EntranceScene.BREAK) {
            level.sendParticles(GoldButterflyParticle.TYPE.get(), boss.getX(), boss.getY() + .85, boss.getZ(), 26, .38, .48, .35, .07);
            level.playSound(null, boss.blockPosition(), SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.HOSTILE, 1f, .62f);
        }
        if (age == EntranceScene.DRAW + 5)
            level.playSound(null, boss.blockPosition(), SoundEvents.ARMOR_EQUIP_IRON.value(), SoundSource.HOSTILE, .9f, 1.27f);
    }
    static void rejoin(ServerLevel world, Perpetrator boss, ServerPlayer player) {
        for (double distance : new double[]{2.8, 2, 1.3, .8}) for (int offset : new int[]{0, 24, -24, 50, -50, 80, -80}) {
            var candidate = BlockPos.containing(player.position().add(Vec3.directionFromRotation(0, player.getYRot() + 180 + offset).scale(distance)));
            if (!world.hasChunkAt(candidate) || !world.getWorldBorder().isWithinBounds(candidate)) continue;
            for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3, 4, -4, 5, -5}) {
                var at = candidate.offset(0, dy, 0);
                if (!world.getBlockState(at.below()).isFaceSturdy(world, at.below(), net.minecraft.core.Direction.UP)) continue;
                var pos = Vec3.atBottomCenterOf(at);
                if (!world.noCollision(boss, boss.getBoundingBox().move(pos.subtract(boss.position())))) continue;
                boss.teleportTo(pos.x, pos.y, pos.z);
                return;
            }
        }
        var fallback = sceneSite(world, player, boss);
        if (fallback != null) boss.teleportTo(fallback.x, fallback.y, fallback.z);
    }
}
