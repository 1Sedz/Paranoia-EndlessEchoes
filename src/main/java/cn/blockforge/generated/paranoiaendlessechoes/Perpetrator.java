package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class Perpetrator extends Monster {
    enum Move { IDLE, AIM, DASH, GRAB, QUAKE_JUMP, QUAKE, LIFT, BLOSSOM, SPIN, WAVE, CHOP,
        STAGGER, FLY, KNEEL, REARM, FINALE, SHADOW, RECOVER, RETREAT, GUARD, READ_STANCE, READ_LEAP, READ_GRID, WIPE,
        HIGH_AIM, BACK_AIM, BACK_SHADOW, BACK_GRAB, BREAKOUT, GRID_WINDUP, FAN, CAST, WAIT, SEVER, BLIND, DEVOUR, ENDING, RELIC }
    private static final EntityDataAccessor<Integer> PENETRATION = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> EYES = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private long nextSpecial;
    private boolean castNext, resetOnLoad;
    int generation;
    private UUID challenger;
    private ServerPlayer actor;
    private Move pendingScene;
    int penetration() { return entityData.get(PENETRATION); }
    int eyes() { return entityData.get(EYES); }
    boolean offstage() { return move()==Move.WAIT || move()==Move.RELIC || move()==Move.ENDING; }
    boolean scene() { return switch(move()) { case SEVER,BLIND,DEVOUR,FINALE,ENDING,RELIC -> true; default -> false; }; }
    boolean casting() { return !scene() && !level().getEntitiesOfClass(InkEcho.class,getBoundingBox().inflate(34), e -> e.owner()==getId() && (e.kind()==InkEcho.OUT||e.kind()==InkEcho.BACK)).isEmpty(); }
    static final int GRAB_PIERCE = 11, GRAB_KICK = 28, WIPE_TICKS = 40;
    static final int AIM_TICKS = 16, HIGH_AIM_TICKS = 26, BACK_SHADOW_TICKS = 18, BREAKOUT_HIT = 12;
    static final double DASH_RANGE = 16, BREAKOUT_RADIUS = 3.5, RETREAT_LENGTH = 1.5;
    private static final int REST = 32;
    static final int INTRO_TICKS = EntranceScene.DURATION;
    private static final EntityDataAccessor<Integer> INTRO = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> SHADOW_OFFSET = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> MOVE = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> AGE = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> POISE = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Float> HEALTH = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.FLOAT);
    private static final EntityDataAccessor<Vector3f> DASH_RAY = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.VECTOR3);
    private static final net.minecraft.resources.ResourceLocation PIERCE = GeneratedMod.id("perpetrator_pierce");
    private static final float MAX_POISE = 100, THROW_POISE = MAX_POISE * .20f;
    private static final int THROW_POISE_TICKS = 100;
    private static final int MAX_GUARD_CHARGE = 5;
    private static final double GUARD_COUNTER_RANGE = 3, CLOSE_DASH_RANGE = 2.5;
    private static final long QUAKE_RETRY_TICKS = 120;
    private record BlockedPoise(DamageSource source, float damage) {}
    private BlockedPoise deferredGuardPoise;
    private ServerPlayer lastGuardAttacker;
    private boolean guardThrow;
    private long nextQuake;
    private double firstDashClosest;
    private static final EntityDataAccessor<Integer> GUARD_CHARGE = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Float> THROW_POISE_PENDING = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.FLOAT);
    private long throwPoiseUntil;
    private static final EntityDataAccessor<Vector3f> GRID = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.VECTOR3);
    private static final EntityDataAccessor<Integer> PREVIOUS = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> THROW_TARGET = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.INT);
    private static final EntityDataAccessor<Vector3f> THROW_IMPACT = SynchedEntityData.defineId(Perpetrator.class, EntityDataSerializers.VECTOR3);
    static final double GRID_SPACING = 2, GRID_HALF_LENGTH = 20, GRID_HALF_WIDTH = .32;
    static final int GRID_LINES = 9, GRID_WARNING = 30, GRID_WAVE_INTERVAL = 20, GRID_END = 66;
    private Vec3 gridSnapshotCenter;
    private long gridPreviewTick = Long.MIN_VALUE;
    private final java.util.List<java.util.List<GridSegment>> gridPreview = new java.util.ArrayList<>(GRID_LINES * 2);
    net.minecraft.world.level.ChunkPos residentChunk;
    private UUID hunted;
    private LivingEntity grabbed, nonlethalTarget, spinVictim;
    private final Set<UUID> struck = new HashSet<>(), rooted = new HashSet<>();
    private Vec3 direction = new Vec3(0, 0, 1), origin = Vec3.ZERO;
    private int actionAge, cooldown, repeat, flightLimit, reductionSteps = 4;
    private int obstructionTicks;
    private boolean brokeObstruction;
    private long nextBreakout;
    private float spinDamage;
    private boolean opening = true, finale, phaseTwo, readPending, counter, elevatedDash;
    private boolean executionPlayed, shadowPlayed, reformAfterShadow;
    static final int FAN_RELEASE=11, CAST_RELEASE=14, SHADOW_RISE=112, SHADOW_END=326, REFORM_END=310;
    private double flightSpeed, flightY;
    private Vec3 dashVector = new Vec3(0, 0, 1), targetPosition = Vec3.ZERO, targetVelocity = Vec3.ZERO;
    private double dashRemaining;
    private Vec3 dashEnd = Vec3.ZERO, dashLift = Vec3.ZERO;
    private LivingEntity dashTarget;
    private record GoldTrace(Vec3 surface, long expires) {}
    private final java.util.ArrayDeque<GoldTrace> traces = new java.util.ArrayDeque<>();
    private final java.util.Map<BlockPos, Long> traceCells = new java.util.HashMap<>();
    private final java.util.Map<UUID, Long> traceHits = new java.util.HashMap<>();

    record GridSegment(Vec3 start, Vec3 end) {}
    private Vec3 gridCenter() { var p = entityData.get(GRID); return new Vec3(p.x, p.y, p.z); }
    static int gridWarning(int wave) { return wave * GRID_WAVE_INTERVAL; }
    static int gridImpact(int wave) { return gridWarning(wave) + GRID_WARNING; }
    private static Vec3 gridLine(Vec3 center, int wave, int line, double along) {
        double offset = (line - (GRID_LINES - 1) * .5) * GRID_SPACING;
        return wave == 0 ? center.add(along, 0, offset) : center.add(offset, 0, along);
    }
    private java.util.List<GridSegment> gridSurface(int wave, int line) {
        var center = gridCenter();
        var segments = new java.util.ArrayList<GridSegment>();
        double runStart = -GRID_HALF_LENGTH, runY = Double.NaN;
        for (double d = -GRID_HALF_LENGTH; d < GRID_HALF_LENGTH; d += .25) {
            var p = gridLine(center, wave, line, d + .125);
            double surface = Double.NaN;
            if (level().hasChunkAt(BlockPos.containing(p))) {
                var ground = level().clip(new net.minecraft.world.level.ClipContext(p.add(0, 1.25, 0), p.add(0, -3, 0),
                    net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
                if (ground.getType() != net.minecraft.world.phys.HitResult.Type.MISS && ground.getDirection() == net.minecraft.core.Direction.UP)
                    surface = ground.getLocation().y;
            }
            if (Double.compare(surface, runY) == 0) continue;
            if (!Double.isNaN(runY)) segments.add(gridSegment(center, wave, line, runStart, d, runY));
            runStart = d;
            runY = surface;
        }
        if (!Double.isNaN(runY)) segments.add(gridSegment(center, wave, line, runStart, GRID_HALF_LENGTH, runY));
        return segments;
    }
    private static GridSegment gridSegment(Vec3 center, int wave, int line, double from, double to, double y) {
        center = new Vec3(center.x, y, center.z);
        return new GridSegment(gridLine(center, wave, line, from), gridLine(center, wave, line, to));
    }
    java.util.List<GridSegment> gridPreview(int wave, int line) {
        long sample = level().getGameTime() / 4;
        var center = gridCenter();
        if (sample != gridPreviewTick || !center.equals(gridSnapshotCenter)) {
            gridPreviewTick = sample;
            gridSnapshotCenter = center;
            gridPreview.clear();
            for (int i = 0; i < GRID_LINES * 2; i++) gridPreview.add(null);
        }
        int index = wave * GRID_LINES + line;
        var segments = gridPreview.get(index);
        if (segments == null) {
            segments = gridSurface(wave, line);
            gridPreview.set(index, segments);
        }
        return segments;
    }
    boolean poiseLocked() {
        return switch (move()) {
            case STAGGER, FLY, KNEEL, REARM -> true;
            default -> false;
        };
    }
    boolean butterflyDash() { return move() == Move.DASH || move() == Move.BACK_SHADOW; }
    Vec3 dashRay() { var p = entityData.get(DASH_RAY); return new Vec3(p.x, p.y, p.z); }
    boolean backWipe() { return move() == Move.WIPE && previousMove() == Move.BACK_GRAB; }
    @Override public boolean isPickable() { return move()!=Move.RELIC && !butterflyDash() && super.isPickable(); }
    @Override public boolean isAttackable() { return !butterflyDash() && super.isAttackable(); }
    @Override public boolean canBeHitByProjectile() { return !butterflyDash() && super.canBeHitByProjectile(); }
    boolean sheathed() { return move() == Move.READ_STANCE || move() == Move.READ_LEAP; }
    boolean readWardVisible() { return sheathed() || move() == Move.GRID_WINDUP; }
    private boolean readInvulnerable() { return readWardVisible() || move() == Move.READ_GRID; }
    @Override public boolean isInvulnerableTo(DamageSource source) {
        return readInvulnerable() || super.isInvulnerableTo(source);
    }
    float guardCharge() { return entityData.get(GUARD_CHARGE) / (float) MAX_GUARD_CHARGE; }
    private boolean chargeGuard(ServerLevel world, ServerPlayer attacker) {
        lastGuardAttacker = attacker;
        entityData.set(GUARD_CHARGE, Math.min(MAX_GUARD_CHARGE, entityData.get(GUARD_CHARGE) + 1));
        return tryGuardThrow(world);
    }

    private boolean tryGuardThrow(ServerLevel world) {
        if (entityData.get(GUARD_CHARGE) < MAX_GUARD_CHARGE || poiseLocked()
            || butterflyDash() || move() == Move.GRAB || move() == Move.BACK_GRAB || move() == Move.WIPE
            || move() == Move.GRID_WINDUP || move() == Move.READ_LEAP || move() == Move.READ_GRID
            || move() == Move.SHADOW || move() == Move.FINALE) return false;
        var first = lastGuardAttacker;
        if (tryGuardThrowAt(world, first)) return true;
        var nearby = world.getEntitiesOfClass(ServerPlayer.class, getBoundingBox().inflate(GUARD_COUNTER_RANGE),
            p -> p != first && valid(p) && distanceToSqr(p) <= GUARD_COUNTER_RANGE * GUARD_COUNTER_RANGE);
        nearby.sort(java.util.Comparator.comparingDouble(this::distanceToSqr));
        for (var target : nearby) if (tryGuardThrowAt(world, target)) return true;
        return false;
    }

    private boolean tryGuardThrowAt(ServerLevel world, ServerPlayer target) {
        if (!valid(target) || distanceToSqr(target) > GUARD_COUNTER_RANGE * GUARD_COUNTER_RANGE || !hasLineOfSight(target)) return false;
        Vec3 front = Vec3.directionFromRotation(0, target.getYRot());
        Vec3 near = null;
        for (float angle : new float[]{0, .5f, -.5f, 1f, -1f, Mth.HALF_PI, -Mth.HALF_PI, Mth.PI}) {
            var at = target.position().add(front.yRot(angle).scale(.98));
            if (freeAt(world, at) && clearRay(world, at.add(0, .85, 0), target.position().add(0, .85, 0))) {
                near = at;
                break;
            }
        }
        if (near == null) return false;
        cancelParticipants();
        opening = false; counter = false; repeat = 0;
        setTarget(target);
        var start = position();
        teleportTo(near.x, near.y, near.z);
        for (int i = 0; i <= 4; i++) sparks(world, start.lerp(near, i * .25).add(0, .85, 0), 6, .16);
        sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1.25f, 1.48f);
        startGrab(target, false);
        guardThrow = true;
        return true;
    }

    Perpetrator(EntityType<? extends Perpetrator> type, Level level) { super(type, level); }
    static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder stats() {
        return createMonsterAttributes().add(Attributes.MAX_HEALTH, 200).add(Attributes.ARMOR, 0)
            .add(Attributes.ATTACK_DAMAGE, 5).add(Attributes.MOVEMENT_SPEED, .33).add(Attributes.FOLLOW_RANGE, 96)
            .add(Attributes.KNOCKBACK_RESISTANCE, 1).add(Attributes.EXPLOSION_KNOCKBACK_RESISTANCE, 1);
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(INTRO, 0); builder.define(SHADOW_OFFSET, new Vector3f()); builder.define(MOVE, 0);
        builder.define(AGE, 0); builder.define(POISE, MAX_POISE); builder.define(THROW_POISE_PENDING, 0f); builder.define(HEALTH, 1f);
        builder.define(GRID, new Vector3f()); builder.define(PREVIOUS, 0); builder.define(THROW_TARGET, -1);
        builder.define(THROW_IMPACT, new Vector3f()); builder.define(DASH_RAY, new Vector3f());
        builder.define(GUARD_CHARGE, 0);
        builder.define(PENETRATION, 0);
        builder.define(EYES, 0);
    }
    int intro() { return entityData.get(INTRO); }
    int moveAge() { return entityData.get(AGE); }
    private float previousFrame=-1, clientFrame=-1;
    float poseTime(float partial) {
        if(move()!=Move.ENDING)return moveAge()+partial;
        return Coda.frame(clientFrame<0?moveAge()+partial:Mth.lerp(partial,previousFrame,clientFrame));
    }
    private void advanceSceneClock(){
        if(move()!=Move.ENDING){previousFrame=clientFrame=-1;return;}
        if(clientFrame<0||Math.abs(moveAge()-clientFrame)>20)clientFrame=moveAge()-1;
        previousFrame=clientFrame;
        float error=moveAge()-clientFrame-1;
        clientFrame+=Mth.clamp(1+.12f*error,0,1.35f);
    }
    Move move() { return Move.values()[entityData.get(MOVE)]; }
    Move previousMove() { return Move.values()[entityData.get(PREVIOUS) & 255]; }
    int previousAge() { return entityData.get(PREVIOUS) >>> 8; }
    int throwTargetId() { return entityData.get(THROW_TARGET); }
    Vec3 throwImpact() {
        var offset = entityData.get(THROW_IMPACT);
        return position().add(offset.x, offset.y, offset.z);
    }
    float poise() { return entityData.get(POISE) / MAX_POISE; }
    float pendingPoise() { return entityData.get(THROW_POISE_PENDING) / MAX_POISE; }
    private void grantThrowPoise(ServerLevel world) {
        float pending = Math.min(THROW_POISE, MAX_POISE - entityData.get(POISE));
        entityData.set(THROW_POISE_PENDING, pending);
        throwPoiseUntil = pending > 0 ? world.getGameTime() + THROW_POISE_TICKS : 0;
    }
    private void clearThrowPoise() {
        throwPoiseUntil = 0;
        entityData.set(THROW_POISE_PENDING, 0f);
    }
    private void confirmThrowPoise(long now) {
        if (throwPoiseUntil == 0) return;
        if (now < throwPoiseUntil && !poiseLocked() && poise()>0)
            entityData.set(POISE, Math.min(MAX_POISE, entityData.get(POISE) + entityData.get(THROW_POISE_PENDING)));
        clearThrowPoise();
    }
    float shownHealth() { return entityData.get(HEALTH); }
    Vector3f shadowOffset() { return entityData.get(SHADOW_OFFSET); }
    void begin(ServerPlayer player) {
        hunted = player.getUUID(); entityData.set(INTRO, INTRO_TICKS);
        var offset = player.position().subtract(position());
        if (player.onGround() && Math.abs(offset.y) < .7)
            entityData.set(SHADOW_OFFSET, offset.toVector3f());
        setNoAi(true); setInvulnerable(true); setNoGravity(true); setPersistenceRequired();
    }
    private void arm() {
        if (getMainHandItem().isEmpty()) {
            setItemSlot(EquipmentSlot.MAINHAND, GeneratedMod.TANG_DAO.get().getDefaultInstance());
            setDropChance(EquipmentSlot.MAINHAND, 0);
        }
    }
    @Override public void remove(Entity.RemovalReason reason) {
        if (!isRemoved() && level() instanceof ServerLevel world) {
            cancelParticipants();
            if (!reason.shouldSave()) PersecutionMobs.leave(world, this);
        }
        super.remove(reason);
    }
    @Override protected boolean shouldDespawnInPeaceful() { return false; }
    @Override public boolean isPushable() { return false; }
    @Override protected void pushEntities() {}
    @Override public void knockback(double strength, double x, double z) {}
    @Override public boolean causeFallDamage(float distance, float multiplier, DamageSource source) { return false; }
    @Override public boolean removeWhenFarAway(double distance) { return false; }
    private boolean exposed() {
        return switch (move()) {
            case AIM, HIGH_AIM, BACK_AIM, GRAB, BACK_GRAB, BREAKOUT, WIPE, QUAKE_JUMP, QUAKE, LIFT, BLOSSOM, SPIN, WAVE, CHOP,
                RECOVER, STAGGER, FLY, KNEEL, REARM, FAN, CAST -> true;
            default -> false;
        };
    }
    static void checkPlayerSwing(net.neoforged.neoforge.event.entity.player.AttackEntityEvent event) {
        if(event.getEntity() instanceof ServerPlayer s && ShadowGrip.blocked(s,net.minecraft.world.InteractionHand.MAIN_HAND)){event.setCanceled(true);return;}
        if (!(event.getTarget() instanceof Perpetrator boss) || !(event.getEntity() instanceof ServerPlayer player)
            || !boss.isAlive() || boss.intro() > 0 || !boss.valid(player)) return;
        if (boss.scene() || boss.move()==Move.WAIT || boss.pendingScene!=null) {
            if(boss.move()==Move.DEVOUR && boss.moveAge()<158) boss.repel(player);
            event.setCanceled(true);return;
        }
        if (boss.butterflyDash() || BossControl.locked(player)) { event.setCanceled(true); return; }
        float charge = player.getAttackStrengthScale(.5f);
        if (player.getAttackStrengthScale(2.5f) < .999f) {
            event.setCanceled(true);
            player.resetAttackStrengthTicker();
            BossControl.apply(player, boss, BossControl.REBUFF, 4);
            if (!boss.exposed()) {
                float damage = (float)player.getAttributeValue(Attributes.ATTACK_DAMAGE) * (.2f + .8f * charge * charge);
                boss.blockHit(player.serverLevel(), player, player.damageSources().playerAttack(player), damage, true);
            } else {
                boss.sound(player.serverLevel(), SoundEvents.SHIELD_BLOCK, .85f, 1.54f);
                boss.chargeGuard(player.serverLevel(), player);
            }
        }
    }
    @Override public boolean hurt(DamageSource source, float amount) {
        if(move()==Move.DEVOUR && actionAge<158 && source.getEntity() instanceof ServerPlayer p)repel(p);
        if (intro() > 0 || !isAlive() || amount <= 0 || butterflyDash() || scene() || pendingScene!=null || move()==Move.WAIT) return false;
        if (!exposed()) {
            if (level() instanceof ServerLevel world && source.getEntity() instanceof LivingEntity attacker && valid(attacker))
                blockHit(world, attacker, source, amount, false);
            return false;
        }
        return super.hurt(source, amount);
    }
    private void blockHit(ServerLevel world, LivingEntity attacker, DamageSource source, float amount, boolean quick) {
        if (move() != Move.IDLE && move() != Move.RETREAT && move() != Move.GUARD && move() != Move.READ_STANCE) return;
        sound(world, SoundEvents.SHIELD_BLOCK, quick ? .85f : 1.1f, quick ? 1.54f : 1.24f);
        if (attacker instanceof ServerPlayer player && physical(source)) {
            boolean grabbedOnBlock = chargeGuard(world, player);
            if (!poiseLocked() && poise() > 0) {
                float armor = (float)getAttributeValue(Attributes.ARMOR), toughness = (float)getAttributeValue(Attributes.ARMOR_TOUGHNESS);
                float damage = source.is(DamageTypeTags.BYPASSES_ARMOR) ? amount
                    : net.minecraft.world.damagesource.CombatRules.getDamageAfterAbsorb(this, amount, source, armor, toughness);
                if (grabbedOnBlock) deferredGuardPoise = new BlockedPoise(source, damage);
                else reducePoise(world, source, damage / 6f, damage);
            }
            if (grabbedOnBlock || poiseLocked() || pendingScene != null) return;
        }
        if (move() == Move.READ_STANCE) {
            setTarget(attacker);
            arm(); counter = true; repeat = 0;
            aim(world, attacker);
        } else if (move() == Move.IDLE) {
            setTarget(attacker);
            face(attacker.position()); direction = forward();
            int wait = cooldown;
            enter(Move.GUARD);
            cooldown = Math.max(0, wait - 8);
        }
    }
    static void reduceDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        if(event.getEntity() instanceof Perpetrator b && (b.pendingScene!=null||b.scene()||b.move()==Move.WAIT)){event.setNewDamage(0);return;}
        if (event.getEntity() instanceof Perpetrator boss && boss.poise() > 0
            && boss.move() != Move.KNEEL && boss.move() != Move.REARM)
            event.setNewDamage(event.getNewDamage() * (1 - boss.reductionSteps * .20f));
        if(event.getEntity() instanceof Perpetrator b && event.getNewDamage()>0 && !b.scene()) {
            float floor=b.phaseTwo?.01f:b.getMaxHealth()/2;
            if(b.getHealth()-event.getNewDamage() <= (b.phaseTwo?0:floor)) {
                // A lethal blow is capped here, so Post would otherwise skip its poise break.
                if (b.canStartShadow() && physical(event.getSource()) && !b.poiseLocked() && !b.guardThrow) {
                    float before = b.entityData.get(POISE);
                    float after = Math.max(0, before - b.poiseDamage(event.getNewDamage()));
                    if (breaksSegment(before, after)) {
                        b.entityData.set(POISE, after);
                        b.pendingScene = Move.BLIND;
                        b.reformAfterShadow = true;
                    }
                }
                event.setNewDamage(Math.max(0,b.getHealth()-floor));
                if (b.pendingScene == null) b.pendingScene=!b.phaseTwo?Move.SEVER:b.finale?Move.ENDING:Move.FINALE;
                if(event.getSource().getEntity() instanceof ServerPlayer p)b.challenger=p.getUUID();
            }
        }
    }
    static void capThrowDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Pre event) {
        if(event.getEntity() instanceof ServerPlayer p && ShadowGrip.protectedNow(p)) { event.setNewDamage(0); return; }
        if (!(event.getSource().getEntity() instanceof Perpetrator boss)) return;
        if(event.getEntity() == boss.nonlethalTarget) event.setNewDamage(Math.min(event.getNewDamage(), Math.max(0, event.getEntity().getHealth() - 1)));
        // Execution is scheduled by fallen(), after death prevention such as totems.
    }
    static void onDamage(net.neoforged.neoforge.event.entity.living.LivingDamageEvent.Post event) {
        if (event.getEntity() instanceof Perpetrator boss && boss.level() instanceof ServerLevel world && boss.isAlive() && event.getNewDamage() > 0)
            boss.damaged(world, event.getSource(), event.getNewDamage());
    }
    private void damaged(ServerLevel world, DamageSource source, float amount) {
        if (source.getEntity() instanceof ServerPlayer p) { entityData.set(PENETRATION, 0); challenger=p.getUUID(); }
        if(pendingScene!=null)return;
        // Pending throw poise is not real poise: it cannot absorb incoming damage.
        if (source.getEntity() instanceof LivingEntity attacker && valid(attacker)) setTarget(attacker);
        if (!physical(source) || poise() <= 0 || poiseLocked() || guardThrow) return;
        // Count the post-armor blow before the boss-specific reduction.
        reducePoise(world, source, poiseDamage(amount), amount);
    }
    private float poiseDamage(float amount) { return amount / ((1 - reductionSteps * .20f) * 3f); }
    private boolean canStartShadow() { return phaseTwo && !finale && !shadowPlayed && pendingScene == null; }
    private static boolean breaksSegment(float before, float after) {
        return crosses(before,after,75) || crosses(before,after,50) || crosses(before,after,25) || crosses(before,after,0);
    }
    private static boolean physical(DamageSource source) {
        return !source.is(DamageTypeTags.WITCH_RESISTANT_TO) && !source.is(DamageTypeTags.IS_FIRE)
            && (source.is(DamageTypeTags.IS_PROJECTILE) || source.is(DamageTypeTags.IS_EXPLOSION)
                || source.getDirectEntity() instanceof LivingEntity);
    }
    private void reducePoise(ServerLevel world, DamageSource source, float poiseDamage, float amount) {
        float before = entityData.get(POISE), after = Math.max(0, before - poiseDamage);
        entityData.set(POISE, after);
        boolean broken = breaksSegment(before, after);
        if (broken && canStartShadow()) {
            pendingScene=Move.BLIND;
            if(source.getEntity() instanceof ServerPlayer p)challenger=p.getUUID();
            return;
        }
        if (after == 0) {
            counter = false;
            cancelParticipants();
            var attacker = source.getSourcePosition();
            direction = attacker == null ? forward().scale(-1) : horizontal(position().subtract(attacker), forward().scale(-1));
            flightLimit = Mth.clamp(8 + Mth.ceil(amount * .45f), 9, 31);
            flightSpeed = Mth.clamp(.43 + amount * .038, .46, 1.7);
            embed(world, direction.scale(-1));
            enter(Move.FLY);
            flightY = getY();
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
            sparks(world, position().add(0, 1, 0), 45, .54);
            sound(world, SoundEvents.ANVIL_LAND, 1f, .87f);
        } else if (broken) {
            reductionSteps = Math.max(0, reductionSteps - 1);
            counter = false;
            cancelParticipants();
            direction = forward().scale(-1);
            enter(Move.STAGGER);
            sound(world, SoundEvents.SHIELD_BLOCK, 1f, 1.44f);
        }
    }
    private static boolean crosses(float before, float after, float mark) { return before > mark && after <= mark; }

    @Override public void tick() {
        super.tick();
        if (!(level() instanceof ServerLevel world)) {advanceSceneClock();return;}
        entityData.set(HEALTH, getHealth() / getMaxHealth());
        if (!isAlive()) { cancelParticipants(); return; }
        if (tickCount == 1 && world.dimension().equals(Persecution.DIMENSION))
            PersecutionMobs.clearButterflies(world, java.util.List.of(), position());
        if (!chunkPosition().equals(residentChunk) || tickCount % 12 == 0) PersecutionMobs.keepLoaded(world, this);
        if (intro() > 0) {
            setDeltaMovement(Vec3.ZERO);
            PersecutionMobs.shadow(world, this);
            entityData.set(INTRO, intro() - 1);
            if (intro() == 0) {
                setNoAi(false); setInvulnerable(false); setNoGravity(false);
                arm();
                if (hunted != null && world.getPlayerByUUID(hunted) instanceof ServerPlayer player) EntranceScene.stop(player);
            }
            return;
        }
        if (stageTick(world)) return;
        if (throwPoiseUntil != 0 && world.getGameTime() >= throwPoiseUntil) clearThrowPoise();
        tickTraces(world);
        if (tryGuardThrow(world)) return;
        Move move = move();
        if (readPending && !poiseLocked() && !butterflyDash() && move != Move.GRAB && move != Move.BACK_GRAB && move != Move.WIPE) {
            startRead(world);
            return;
        }
        if (move != Move.IDLE) {
            getNavigation().stop();
            entityData.set(AGE, ++actionAge);
            act(world, move, actionAge);
            return;
        }
        arm();
        if (actionAge < 40) entityData.set(AGE, ++actionAge);
        if (cooldown > 0) cooldown--;
        var target = getTarget();
        if (!valid(target) || tickCount % 10 == 0) {
            var best = world.getNearestPlayer(this, 96);
            if (valid(best) && (!valid(target) || best.distanceToSqr(this) < target.distanceToSqr(this))) target = best;
            if (!valid(target) && hunted != null && world.getPlayerByUUID(hunted) instanceof ServerPlayer player && valid(player)) target = player;
            if (!valid(target)) target = world.players().stream().filter(this::valid)
                .min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            setTarget(target);
        }
        if (!valid(target)) { obstructionTicks = 0; getNavigation().stop(); return; }
        double distance = distanceToSqr(target);
        boolean sight = hasLineOfSight(target);
        double rise = Math.abs(getY() - target.getY());
        double horizontal = position().subtract(target.position()).horizontalDistance();
        if (tickCount % 5 == 0 && checkObstruction(world, target, sight)) return;
        face(target.position());
        if (!opening && nextSpecial == 0) nextSpecial = world.getGameTime() + 100;
        if (target instanceof ServerPlayer p) challenger=p.getUUID();
        if (!opening && cooldown == 0 && sight && rise < 6 && horizontal <= 21 && target instanceof ServerPlayer
            && world.getGameTime() >= nextSpecial) {
            nextSpecial = world.getGameTime() + (second() ? 154 : 200);
            counter = false; repeat = 0;
            entityData.set(DASH_RAY,target.position().add(0,.98,0).subtract(position().add(0,1.22,0)).normalize().toVector3f());
            direction=forward().scale(-1);targetPosition=target.position().add(0,.98,0);
            enter(castNext ? Move.CAST : Move.FAN); castNext=!castNext;
            sound(world, SoundEvents.TRIDENT_RETURN,1,.66f);
        } else if (cooldown == 0 && rise > 12 && horizontal <= 32 && target instanceof ServerPlayer && target.onGround()
            && rearSite(world, target) != null) {
            opening = false; repeat = 0; aim(world, target);
        } else if (cooldown == 0 && !opening && distance > 32 * 32 && target instanceof ServerPlayer player) {
            enter(Move.SHADOW);
            BossControl.apply(player, this, BossControl.SHADOW, 40);
            sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, 1f, .72f);
        } else if (cooldown == 0 && !opening && second() && horizontal >= 4.5 && horizontal <= 7.5
            && rise < 1.25 && sight && world.getGameTime() >= nextQuake && startQuake(world, target)) {
            // Mid-range ground pursuit gives quake an opening even if every dash lands and becomes a grab.
        } else if (cooldown == 0 && rise <= 12 && horizontal <= DASH_RANGE
            && (sight || rise >= 2 && clearElevatedRoute(world, target.position()))
            && (opening || rise >= 2 || distance > 4.25 * 4.25)) {
            opening = false; repeat = 0;
            aim(world, target);
        } else if (cooldown == 0 && distance <= 4.25 * 4.25 && sight && rise < 2) {
            startClose(world);
        } else if (distance > 4.5 * 4.5 && tickCount % 5 == 0) {
            getNavigation().moveTo(target, cooldown == 0 ? 1.14 : .77);
        } else if (distance <= 4.5 * 4.5) {
            getNavigation().stop();
            if (cooldown > 0) {
                var orbit = forward().yRot((getId() % 2 == 0 ? 1 : -1) * Mth.HALF_PI);
                var adjust = forward().scale(Mth.clamp((Math.sqrt(distance) - 4) * .09, -.11, .10));
                stepSafely(world, orbit.scale(.085).add(adjust));
            }
        }
    }

    private void act(ServerLevel world, Move action, int t) {
        switch (action) {
            case FAN, CAST -> {
                boolean cast=action==Move.CAST;
                int release=cast?CAST_RELEASE:FAN_RELEASE;
                if(t<=10){
                    double step=.14+.29*Math.sin(Math.PI*(t-.5)/10);
                    if(stepSafely(world,direction.scale(step)) && (t&1)==1)sparks(world,position().add(0,.25,0),4,.16);
                }
                if(t==release){
                    Vec3 ray=targetPosition.subtract(position().add(0,1.22,0)).normalize();
                    entityData.set(DASH_RAY,ray.toVector3f());InkEcho.volley(this,ray,cast);
                }
                if(t>=release+4)idle(4);
            }
            case AIM, HIGH_AIM, BACK_AIM -> windup(world, action, t);
            case DASH -> dash(world, t);
            case BACK_SHADOW -> {
                if (t <= 5) sparks(world, position().add(0, .9, 0), 10, .38);
                if (t >= BACK_SHADOW_TICKS) {
                    var at = valid(dashTarget) && dashTarget.onGround() ? rearSite(world, dashTarget) : null;
                    if (at == null || hit(dashTarget, .7f, true, true) <= 0) { recover(16); return; }
                    teleportTo(at.x, at.y, at.z);
                    setNoGravity(true);
                    setDeltaMovement(Vec3.ZERO);
                    sparks(world, at.add(0, .9, 0), 22, .48);
                    sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, 1.1f, 1.36f);
                    startGrab(dashTarget, true);
                }
            }
            case GRAB, BACK_GRAB -> grab(world, t, action == Move.BACK_GRAB);
            case BREAKOUT -> {
                if (t == 1 || t == 7) sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, 1.3f, .55f + t * .07f);
                if (t == BREAKOUT_HIT) breakout(world);
                if (t >= 29) idle(12);
            }
            case WIPE -> {
                if (t == 11 || t == 24) sound(world, SoundEvents.ARMOR_EQUIP_LEATHER.value(), .85f, t == 11 ? .84f : 1.08f);
                if (t >= WIPE_TICKS) { entityData.set(THROW_TARGET, -1); retreat(); }
            }
            case QUAKE_JUMP -> {
                if (t == 1) sound(world, SoundEvents.TRIDENT_RIPTIDE_2.value(), .9f, .86f);
                if (t > 6 && (onGround() || getDeltaMovement().y <= 0 && supported(world))) {
                    origin = position(); enter(Move.QUAKE); quakeCore(world);
                } else if (t > 40 || isInLiquid()) recover(12);
            }
            case QUAKE -> {
                if (t <= 16) quakeRing(world, t);
                if (t == 42) {
                    sound(world, SoundEvents.ARMOR_EQUIP_IRON.value(), .9f, 1.32f);
                    sparks(world, position().add(direction.scale(.52)).add(0, .35, 0), 16, .24);
                }
                if (t >= 60) retreat();
            }
            case LIFT -> {
                if (t <= 4 && valid(getTarget()) && distanceToSqr(getTarget()) > 4) stepSafely(world, direction.scale(.22));
                if (t >= 5 && t <= 8) {
                    Vec3 start = position();
                    move(MoverType.SELF, direction.scale(.46));
                    trace(world, start, position().add(direction.scale(1.25)));
                    for (var target : along(world, start, position().add(direction.scale(1.25)), .83))
                        if (struck.add(target.getUUID()) && hit(target, 1f, false, false) > 0) launch(target, direction, .62, .57);
                    if (t == 5) sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1, 1.25f);
                }
                if (t >= 19) retreat();
            }
            case BLOSSOM -> {
                if (t <= 7 && valid(getTarget()) && distanceToSqr(getTarget()) > 2.25) stepSafely(world, direction.scale(.18));
                if (t >= 8 && t <= 22 && t % 2 == 0) {
                    int cut = (t - 8) / 2;
                    var ray = direction.yRot((cut % 4 - 1.5f) * .22f);
                    stepSafely(world, direction.scale(t <= 14 ? .11 : -.04).add(direction.yRot(Mth.HALF_PI).scale(cut % 2 == 0 ? .12 : -.12)));
                    trace(world, position(), position().add(ray.scale(3)));
                    for (var target : along(world, position(), position().add(ray.scale(3)), .78)) {
                        if (hit(target, .8f, false, true) > 0 && rooted.add(target.getUUID()))
                            BossControl.root(target, this, 26 - t);
                    }
                    sparks(world, position().add(ray.scale(1.6)).add(0, 1.1, 0), 6, .24);
                    sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, .48f, 1.3f + cut * .075f);
                }
                if (t >= 30) { cancelParticipants(); retreat(); }
            }
            case SPIN -> {
                if (t == 4) {
                    setDeltaMovement(0, .33, 0);
                    sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1.08f, 1.52f);
                }
                if (t >= 4 && t <= 12) {
                    var start = position();
                    move(MoverType.SELF, direction.scale(.39));
                    var base = position().with(net.minecraft.core.Direction.Axis.Y, origin.y);
                    trace(world, start.with(net.minecraft.core.Direction.Axis.Y, origin.y), base.add(direction.scale(1.35)));
                    for (var target : along(world, base, base.add(direction.scale(1.45)), 1.12)) {
                        if (!struck.contains(target.getUUID())) {
                            float damage = hit(target, 1.2f, false, true);
                            if (damage > 0) {
                                struck.add(target.getUUID());
                                if (!valid(spinVictim) || target == getTarget() || spinVictim != getTarget() && damage > spinDamage) spinVictim = target;
                                spinDamage = Math.max(spinDamage, damage);
                            }
                        }
                    }
                }
                if (t >= 13 && (onGround() || t >= 20)) {
                    var victim = valid(spinVictim) ? spinVictim : getTarget();
                    if (valid(victim)) face(victim.position());
                    spinVictim = null;
                    direction = forward(); origin = position();
                    enter(spinDamage > 0 ? Move.WAVE : Move.CHOP);
                }
            }
            case WAVE -> {
                if (t == 1) sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1.15f, .76f);
                if (t <= 9) {
                    Vec3 a = origin.add(direction.scale((t - 1) * 1.5));
                    Vec3 b = origin.add(direction.scale(t * 1.5));
                    sparks(world, b.add(0, .7, 0), 9, .36);
                    trace(world, a, b);
                    for (var target : along(world, a, b, 1.25)) if (struck.add(target.getUUID())
                        && hit(target, .8f, false, true) > 0)
                        target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, Math.max(1, Math.round(spinDamage * 20)), 0), this);
                }
                if (t >= 20) retreat();
            }
            case CHOP -> {
                if (t >= 5 && t <= 7) stepSafely(world, direction.scale(.24));
                if (t == 7) {
                    sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1f, .9f);
                    trace(world, position(), position().add(direction.scale(3.6)));
                    for (var target : along(world, position(), position().add(direction.scale(3.6)), .48)) hit(target, .6f, false, false);
                }
                if (t >= 20) retreat();
            }
            case STAGGER -> {
                if (t <= 8) move(MoverType.SELF, direction.scale(.36 * (1 - t / 10.0)));
                if (t == 16) sound(world, SoundEvents.ANVIL_HIT, .69f, 1.4f);
                if (t >= 60) idle(6);
            }
            case FLY -> {
                boolean moved = flightSpeed > 0;
                double stride = flightSpeed * (1 - .55 * Math.min(1, t / (double)flightLimit));
                for (int i = 0; moved && i < 4; i++) moved = travel(world, direction.scale(stride / 4), true);
                if (!moved && flightSpeed > 0) { flightSpeed = 0; setDeltaMovement(0, -.20, 0); }
                if (t % 2 == 0) sparks(world, position().add(0, .7, 0), 6, .29);
                if (getY() != flightY) setPos(getX(), flightY, getZ());
                setDeltaMovement(Vec3.ZERO);
                if (!moved || t >= flightLimit) {
                    setNoGravity(false);
                    enter(Move.KNEEL);
                    sparks(world, position().add(0, .24, 0), 28, .52);
                }
            }
            case KNEEL -> {
                entityData.set(POISE, Math.min(MAX_POISE, t * MAX_POISE / 160));
                if (t >= 160) enter(Move.REARM);
            }
            case REARM -> {
                if (t % 3 == 0) sparks(world, position().add(0, .06, 0), 7, .46);
                if (t == 16) { arm(); sound(world, SoundEvents.ARMOR_EQUIP_IRON.value(), 1, .95f); }
                if (t >= 34) { reductionSteps = 4; retreat(); }
            }
            case FINALE -> {
                if (t == 1 || t == 31) sound(world, SoundEvents.AMETHYST_CLUSTER_HIT, 1, t == 1 ? .57f : 1.33f);
                if (t % 3 == 0) sparks(world, position().add(0, .2 + (t % 17) * .075, 0), 9, .6);
                if (t >= 44) idle(8);
            }
            case SHADOW -> {
                if (t <= 10) sparks(world, position().add(0, 1.05, 0), 24, .52);
                if (t >= 40) {
                    if (getTarget() instanceof ServerPlayer player && valid(player)) PersecutionMobs.rejoin(world, this, player);
                    sparks(world, position().add(0, .9, 0), 32, .55);
                    sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, 1.5f, 1.32f);
                    idle(3);
                }
            }
            case RECOVER -> { if (t >= cooldown) retreat(); }
            case RETREAT -> {
                if (t == 1) sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, .55f, .84f);
                if (t <= 9) {
                    Vec3 at = origin.add(direction.scale(RETREAT_LENGTH * EntranceScene.phase(t, 0, 9)));
                    if (!stepSafely(world, at.subtract(position()).multiply(1, 0, 1))) { idle(REST); return; }
                    if (t % 2 == 1) sparks(world, position().add(0, .21, 0), 5, .19);
                }
                if (t >= 13) idle(REST);
            }
            case GUARD -> {
                if (t >= 8) {
                    var target = getTarget();
                    if (!valid(target) || cooldown > 0 || !hasLineOfSight(target) || random.nextFloat() >= .28f) {
                        idle(Math.max(10, cooldown)); return;
                    }
                    face(target.position()); direction = forward(); repeat = 0;
                    if (Math.abs(getY() - target.getY()) <= 12 && distanceToSqr(target) > 4.3 * 4.3
                        && position().subtract(target.position()).horizontalDistance() <= DASH_RANGE) aim(world, target);
                    else if (distanceToSqr(target) <= 4.3 * 4.3 && Math.abs(getY() - target.getY()) < 2) startClose(world);
                    else idle(10);
                }
            }
            case READ_STANCE -> {
                if (t <= 8) {
                    for (int i = 0; i < 2; i++) if (!travel(world, direction.scale(.25), false, true)) break;
                    sparks(world, position().add(0, .43, 0), 9, .32);
                }
                if (t == 8) sound(world, SoundEvents.ARMOR_EQUIP_IRON.value(), 1, .77f);
                if (t >= 40) launchGrid(world);
            }
            case GRID_WINDUP -> {
                if (t % 4 == 1) sparks(world, position().add(0, .38, 0), 8, .30);
                if (t >= 14) launchGrid(world);
            }
            case READ_LEAP -> {
                if (t <= 8) sparks(world, position().add(0, .8, 0), 10, .32);
                if (t >= 9) {
                    sparks(world, position().add(0, 1, 0), 48, .65);
                    enter(Move.READ_GRID);
                    setNoGravity(true); setDeltaMovement(Vec3.ZERO);
                }
            }
            case READ_GRID -> {
                for (int wave = 0; wave < 2; wave++)
                    if (t >= gridWarning(wave) && t < gridImpact(wave) && (t - gridWarning(wave)) % 5 == 1)
                        gridButterflies(world, wave, false);
                if (t == gridImpact(0)) gridWave(world, 0);
                if (t == gridImpact(1)) gridWave(world, 1);
                if (t == GRID_END) {
                    setNoGravity(false);
                    var target = getTarget();
                    if (target instanceof ServerPlayer player && valid(player) && distanceToSqr(player) < 144)
                        PersecutionMobs.rejoin(world, this, player);
                    sparks(world, position().add(0, 1, 0), 35, .54);
                    recover(13);
                }
            }
            default -> {}
        }
    }

    private void windup(ServerLevel world, Move move, int t) {
        if (!valid(dashTarget)) { recover(12); return; }
        int duration = move == Move.AIM ? AIM_TICKS : HIGH_AIM_TICKS;
        targetVelocity = targetVelocity.lerp(dashTarget.position().subtract(targetPosition).multiply(1, 0, 1), .42);
        targetPosition = dashTarget.position();
        if (t <= duration - 4) updateDashRay(move);
        if (t == 1 || t == duration - 5) sound(world, SoundEvents.TRIDENT_RETURN, t == 1 ? .84f : 1.14f, t == 1 ? .78f : 1.42f);
        if (t < duration) return;
        if (move == Move.BACK_AIM) {
            enter(Move.BACK_SHADOW);
            sound(world, SoundEvents.AMETHYST_BLOCK_CHIME, 1.3f, .61f);
            return;
        }
        elevatedDash = move == Move.HIGH_AIM;
        dashEnd = position().add(dashRay());
        dashVector = dashRay().normalize();
        dashRemaining = dashRay().length();
        if (elevatedDash) {
            double rise = dashEnd.y - getY();
            // Rise past the ledge before cutting across it; on the way down, clear the near edge first.
            dashLift = rise >= 0 ? position().add(0, rise + .5, 0) : new Vec3(dashEnd.x, getY() + .35, dashEnd.z);
            setNoGravity(true);
            setDeltaMovement(Vec3.ZERO);
        }
        enter(Move.DASH);
        sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1.16f, 1.47f);
    }

    private void dash(ServerLevel world, int t) {
        Vec3 start = position();
        double stride = t == 1 ? 1.05 : t == 2 ? 1.7 : 2.15;
        boolean blocked = false, passedClose = false;
        for (int i = 0; i < 5 && stride > .001; i++) {
            if (elevatedDash) {
                if (dashLift != null && position().distanceToSqr(dashLift) < .0025) dashLift = null;
                Vec3 remaining = (dashLift == null ? dashEnd : dashLift).subtract(position());
                dashRemaining = remaining.length();
                dashVector = remaining.normalize();
            }
            double step = Math.min(.45, Math.min(stride, dashRemaining));
            if (step <= .001) break;
            if (!travel(world, dashVector.scale(step), false)) { blocked = true; break; }
            stride -= step;
            dashRemaining -= step;
            // Brake after passing close enough to follow up, instead of always sliding the full 16 blocks.
            if (repeat == 0 && !elevatedDash && valid(dashTarget) && distanceToSqr(dashTarget) <= 2.25 * 2.25
                && dashTarget.position().subtract(position()).dot(dashVector) <= 0) {
                passedClose = true;
                break;
            }
        }
        if (elevatedDash) setDeltaMovement(Vec3.ZERO);
        sparks(world, start.lerp(position(), .5).add(0, .9, 0), 8, .26);
        trace(world, start, position());
        if (repeat == 0 && valid(dashTarget))
            firstDashClosest = Math.min(firstDashClosest, dashProximity(dashTarget.position(), start, position()));
        var candidates = alongDash(world, start, position());
        candidates.sort(java.util.Comparator.comparing((LivingEntity e) -> e != dashTarget).thenComparingDouble(e -> e.distanceToSqr(start)));
        for (var target : candidates) {
            if (!struck.add(target.getUUID()) || hit(target, 1.2f, false, true) <= 0) continue;
            if (target.isAlive()) { startGrab(target, false); return; }
        }
        if (!passedClose && !blocked && t < (elevatedDash ? 22 : 10) && (dashRemaining > .01 || elevatedDash && dashLift != null)) return;
        boolean canFollow = valid(dashTarget) && Math.abs(dashTarget.getY() - getY()) <= 12 && hasLineOfSight(dashTarget);
        if (canFollow && !blocked && repeat + 1 < (second() ? 3 : 2)
            && random.nextFloat() < (second() ? .74f - repeat * .16f : .34f)) {
            float branch = random.nextFloat();
            if (repeat == 0 && firstDashClosest <= CLOSE_DASH_RANGE * CLOSE_DASH_RANGE && distanceToSqr(dashTarget) <= 8 * 8
                && Math.abs(dashTarget.getY() - getY()) <= 1.25 && supported(world)) {
                if (branch < .36f && startQuake(world, dashTarget)) return;
                if (branch >= .36f && branch < .65f && distanceToSqr(dashTarget) <= 5 * 5) {
                    face(dashTarget.position());
                    startDance(Move.SPIN);
                    return;
                }
            }
            repeat++;
            aim(world, dashTarget);
        } else if (!(canFollow && second() && distanceToSqr(dashTarget) <= 8 * 8 && startQuake(world, dashTarget))) recover(18);
    }

    private static double dashProximity(Vec3 target, Vec3 start, Vec3 end) {
        Vec3 path = end.subtract(start), offset = target.subtract(start);
        double length = path.lengthSqr();
        return length < .0001 ? offset.lengthSqr() : offset.subtract(path.scale(Mth.clamp(offset.dot(path) / length, 0, 1))).lengthSqr();
    }

    private boolean startQuake(ServerLevel world, LivingEntity target) {
        if (world.getGameTime() < nextQuake || Math.abs(target.getY() - getY()) > 1.25 || isInLiquid() || !supported(world)) return false;
        face(target.position());
        direction = forward();
        counter = false;
        enter(Move.QUAKE_JUMP);
        setOnGround(false);
        setDeltaMovement(direction.scale(.33).add(0, .72, 0));
        nextQuake = world.getGameTime() + QUAKE_RETRY_TICKS;
        return true;
    }

    private boolean supported(ServerLevel world) {
        // A horizontal scripted move can clear onGround even while there is still a floor under her.
        var box = getBoundingBox();
        var sole = new AABB(box.minX + .025, box.minY - .15, box.minZ + .025,
            box.maxX - .025, box.minY + .012, box.maxZ - .025);
        return world.getBlockCollisions(this, sole).iterator().hasNext();
    }

    private java.util.List<LivingEntity> alongDash(ServerLevel world, Vec3 start, Vec3 end) {
        Vec3 path = end.subtract(start);
        double length2 = path.lengthSqr();
        return world.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(1.28, 1.8, 1.28), e -> {
            if (!valid(e) || !hasLineOfSight(e)) return false;
            Vec3 rel = e.position().subtract(start);
            double k = length2 < .0001 ? 0 : Mth.clamp(rel.dot(path) / length2, 0, 1);
            Vec3 offset = rel.subtract(path.scale(k));
            return Math.abs(offset.y) < (elevatedDash ? .92 : 1.25) && offset.horizontalDistanceSqr() < .92;
        });
    }

    private void startGrab(LivingEntity target, boolean rear) {
        grabbed = target;
        origin = target.position();
        face(origin);
        direction = forward();
        if (!rear) {
            var near = origin.subtract(direction.scale(.98));
            if (freeAt((ServerLevel)level(), near)) teleportTo(near.x, near.y, near.z);
        }
        setDeltaMovement(Vec3.ZERO);
        entityData.set(THROW_TARGET, target.getId());
        enter(rear ? Move.BACK_GRAB : Move.GRAB);
        if (target instanceof ServerPlayer player) BossControl.apply(player, this, BossControl.GRAB, GRAB_KICK + 4);
        else target.addEffect(new MobEffectInstance(BossControl.STUN_EFFECT, GRAB_KICK, 0, false, false), this);
    }

    private void startRead(ServerLevel world) {
        readPending = false; phaseTwo = true; opening = false;
        nextSpecial = world.getGameTime() + 140; castNext = true;
        cancelParticipants();
        var target = getTarget();
        if (!valid(target)) target = world.players().stream().filter(this::valid)
            .filter(p -> distanceToSqr(p) <= 96 * 96).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        setTarget(target);
        if (valid(target)) face(target.position());
        direction = forward().scale(-1);
        enter(Move.READ_STANCE);
        sound(world, SoundEvents.TRIDENT_RETURN, 1.3f, .66f);
    }
    private void launchGrid(ServerLevel world) {
        var target = getTarget();
        origin = valid(target) && distanceToSqr(target) <= 32 * 32 ? target.position() : position();
        entityData.set(GRID, origin.toVector3f());
        enter(Move.READ_LEAP);
        setDeltaMovement(0, .72, 0);
        sound(world, SoundEvents.TRIDENT_RIPTIDE_2.value(), 1, 1.38f);
    }
    private void gridButterflies(ServerLevel world, int wave, boolean impact) {
        for (int line = 0; line < GRID_LINES; line++) for (var segment : gridPreview(wave, line)) {
            var a = segment.start(); var b = segment.end();
            int points = Math.max(1, Mth.ceil(a.distanceTo(b) / (impact ? 1 : 2.5)));
            for (int i = 0; i < points; i++) {
                var p = a.lerp(b, (i + .5) / points);
                sparks(world, p.add(0, .10, 0), impact ? 3 : 1, .11);
            }
        }
    }
    private void gridWave(ServerLevel world, int wave) {
        sound(world, SoundEvents.PLAYER_ATTACK_SWEEP, 1.5f, wave == 0 ? .74f : 1.16f);
        gridButterflies(world, wave, true);
        struck.clear();
        for (int line = 0; line < GRID_LINES; line++) {
            for (var segment : gridPreview(wave, line)) {
                var a = segment.start();
                var b = segment.end();
                long end = world.getGameTime() + 20;
                // Sample the extended grid once per block; adjacent trace hitboxes overlap for players.
                int cells = Math.max(1, Mth.ceil(a.distanceTo(b)));
                for (int i = 0; i < cells; i++) addTrace(a.lerp(b, (i + .5) / cells), end);
                for (var target : along(world, a, b, GRID_HALF_WIDTH, false)) {
                    if (target.getY() < a.y - .2 || target.getY() > a.y + .8 || struck.contains(target.getUUID())) continue;
                    double x = Mth.clamp(target.getX(), a.x, b.x), z = Mth.clamp(target.getZ(), a.z, b.z);
                    if (clearRay(world, new Vec3(x, a.y + .13, z), target.getEyePosition())) {
                        struck.add(target.getUUID());
                        hit(target, 2f, false, false);
                    }
                }
            }
        }
    }

    private void grab(ServerLevel world, int t, boolean rear) {
        if (!valid(grabbed)) { cancelParticipants(); recover(12); settleGuardPoise(world); return; }
        float lift = EntranceScene.phase(t, GRAB_PIERCE, 19);
        if (t <= GRAB_KICK) {
            Vec3 point = origin.add(direction.scale((rear ? -.16 : .10) * lift)).add(0, (rear ? .24 : .77) * lift, 0);
            if (!world.noCollision(grabbed, grabbed.getBoundingBox().move(point.subtract(grabbed.position())))) point = origin;
            grabbed.setDeltaMovement(Vec3.ZERO); grabbed.resetFallDistance();
            var towardBoss = position().subtract(point);
            float yaw = towardBoss.horizontalDistanceSqr() > .0001
                ? (float)Math.toDegrees(Math.atan2(-towardBoss.x, towardBoss.z)) : Mth.wrapDegrees(getYRot() + 180);
            if (grabbed.position().distanceToSqr(point) > .01 || t % 5 == 0 || t == 1 || t == GRAB_KICK) {
                if (grabbed instanceof ServerPlayer player) player.connection.teleport(point.x, point.y, point.z, yaw, 0);
                else grabbed.teleportTo(point.x, point.y, point.z);
            }
            grabbed.setYRot(yaw);
            grabbed.setYHeadRot(yaw);
            grabbed.setYBodyRot(yaw);
        }
        if (t == GRAB_PIERCE) {
            if (!rear) {
                trace(world, position(), origin);
                if (guardThrow) {
                    entityData.set(GUARD_CHARGE, 0);
                    lastGuardAttacker = null;
                    applyHit(grabbed, 1.5f, true, true, false, 1f);
                } else hit(grabbed, 1.5f, true, true);
            }
            sparks(world, grabbed.position().add(0, grabbed.getBbHeight() * .75, 0), 14, .24);
            sound(world, rear ? SoundEvents.ARMOR_EQUIP_LEATHER.value() : SoundEvents.TRIDENT_HIT, 1.2f, 1.2f);
        }
        if (t == GRAB_KICK) {
            if (hit(grabbed, 1f, true, true) > 0) grantThrowPoise(world);
            var impact = grabbed.position().add(0, grabbed.getBbHeight() * .51, 0);
            entityData.set(THROW_IMPACT, impact.subtract(position()).toVector3f());
            sparks(world, impact, 18, .23);
            for (int i = 0; i < 6; i++) sparks(world, impact.add(direction.scale(i * .24)), 6, .12 + i * .045);
            sound(world, SoundEvents.PLAYER_ATTACK_STRONG, 1.4f, .66f);
            sound(world, SoundEvents.GENERIC_EXPLODE.value(), .58f, 1.43f);
            if (!(grabbed instanceof ServerPlayer)) grabbed.removeEffect(BossControl.STUN_EFFECT);
            BossControl.thrown(grabbed, this);
            launch(grabbed, rear ? downLedge(world, grabbed) : direction, rear ? 1.62 : .97, rear ? .18 : .34);
            grabbed = null;
            counter = false;
            guardThrow = false;
            enter(Move.WIPE);
            settleGuardPoise(world);
        }
    }
    private void settleGuardPoise(ServerLevel world) {
        var blocked = deferredGuardPoise;
        deferredGuardPoise = null;
        if (blocked != null && isAlive() && !poiseLocked() && poise() > 0)
            reducePoise(world, blocked.source(), blocked.damage() / 6f, blocked.damage());
    }
    private void quakeCore(ServerLevel world) {
        sound(world, SoundEvents.GENERIC_EXPLODE.value(), 1.15f, .68f);
        var center = BlockPos.containing(origin).below();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (x*x + z*z > 5) continue;
            var p = center.offset(x, 0, z);
            if (!world.getBlockState(p).isAir()) sparks(world, Vec3.atBottomCenterOf(p).add(0, 1.15, 0), 5, .26);
        }
        for (var target : world.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(2, 1.6, 2),
            e -> valid(e) && e.onGround() && e.position().subtract(origin).horizontalDistanceSqr() <= 4)) {
            if (!struck.add(target.getUUID())) continue;
            var outward = horizontal(target.position().subtract(origin), direction);
            quakeHit(target, 2.6f, outward, .48, .32);
        }
    }
    private void quakeRing(ServerLevel world, int t) {
        double r = t * .5;
        if (t % 2 == 0) for (int i = 0; i < 24; i++) {
            double a = i * Math.PI / 12;
            var p = origin.add(Math.cos(a)*r, .15, Math.sin(a)*r);
            if (world.hasChunkAt(BlockPos.containing(p))) sparks(world, p, 1, .05);
        }
        for (var target : world.getEntitiesOfClass(LivingEntity.class, new AABB(origin, origin).inflate(r+1, 2.1, r+1), this::valid)) {
            Vec3 relative = target.position().subtract(origin);
            double d = relative.horizontalDistance();
            if (!target.onGround() || Math.abs(target.getY() - origin.y) > 1.25 || Math.abs(d-r) > .55
                || !struck.add(target.getUUID())) continue;
            quakeHit(target, 1.35f, horizontal(relative, direction), .30, .23);
        }
    }
    private void quakeHit(LivingEntity target, float ratio, Vec3 outward, double strength, double lift) {
        // An accepted hit can deal zero health damage (for example when a mod absorbs it).
        // Keep quake's status separate from its damage, but respect canceled/blocked hits.
        if (applyHit(target, ratio, false, true, counter).landed() && target.isAlive()) {
            launch(target, outward, strength, lift);
            BossControl.airborneStun(target, this, BossControl.STUN_TICKS);
        }
    }

    private void trace(ServerLevel world, Vec3 from, Vec3 to) {
        if (!second()) return;
        long end = world.getGameTime() + 20;
        int points = Math.max(1, Mth.ceil(from.distanceTo(to) * 2));
        for (int i = 0; i <= points && traces.size() < 256; i++) {
            var sample = from.lerp(to, i / (double)points);
            if (!world.hasChunkAt(BlockPos.containing(sample))) continue;
            var ground = world.clip(new net.minecraft.world.level.ClipContext(sample.add(0, .55, 0), sample.add(0, -2.5, 0),
                net.minecraft.world.level.ClipContext.Block.COLLIDER, net.minecraft.world.level.ClipContext.Fluid.NONE, this));
            if (ground.getType() == net.minecraft.world.phys.HitResult.Type.MISS || ground.getDirection() != net.minecraft.core.Direction.UP) continue;
            addTrace(ground.getLocation(), end);
        }
    }
    private void addTrace(Vec3 surface, long end) {
        if (traces.size() >= 512) return;
        var cell = BlockPos.containing(surface.scale(2).add(0, -.01, 0));
        if (traceCells.putIfAbsent(cell, end) == null) traces.addLast(new GoldTrace(surface, end));
    }
    private void tickTraces(ServerLevel world) {
        long now = world.getGameTime();
        if (now % 20 == 0) traceHits.values().removeIf(t -> t <= now);
        while (!traces.isEmpty() && traces.peekFirst().expires <= now) {
            var trace = traces.removeFirst(); var p = trace.surface;
            traceCells.remove(BlockPos.containing(p.scale(2).add(0, -.01, 0)));
            sparks(world, p.add(0, .17, 0), 10, .24);
            for (var target : world.getEntitiesOfClass(LivingEntity.class, new AABB(p, p).inflate(.49, .48, .49), this::valid)) {
                if (Math.abs(target.getY() - p.y) > .30 || traceHits.getOrDefault(target.getUUID(), Long.MIN_VALUE) > now) continue;
                if (hit(target, .55f, false, true, false) > 0) traceHits.put(target.getUUID(), now + 9);
            }
        }
        if (now % 6 == 0) for (var trace : traces) {
            var p = trace.surface;
            world.sendParticles(GoldButterflyParticle.TYPE.get(), p.x, p.y + .055, p.z, 1, 0, 0, 0, 0);
        }
    }

    private boolean clearElevatedRoute(ServerLevel world, Vec3 target) {
        Vec3 from = position().add(0, .65, 0), to = target.add(0, .65, 0);
        Vec3 corner = target.y >= getY() ? new Vec3(from.x, to.y + .5, from.z) : new Vec3(to.x, from.y + .35, to.z);
        // Only check the flight to the rim; the final half-block of descent can touch it.
        return clearRay(world, from, corner) && clearRay(world, corner, to.add(0, .5, 0));
    }

    private boolean clearRay(ServerLevel world, Vec3 a, Vec3 b) {
        return world.clip(new net.minecraft.world.level.ClipContext(a, b, net.minecraft.world.level.ClipContext.Block.COLLIDER,
            net.minecraft.world.level.ClipContext.Fluid.NONE, this)).getType() == net.minecraft.world.phys.HitResult.Type.MISS;
    }

    private boolean freeAt(ServerLevel world, Vec3 at) {
        var box = getBoundingBox().move(at.subtract(position())).deflate(.006);
        return world.hasChunkAt(BlockPos.containing(box.minX, box.minY, box.minZ))
            && world.hasChunkAt(BlockPos.containing(box.maxX, box.maxY, box.maxZ))
            && world.getWorldBorder().isWithinBounds(box) && world.noCollision(this, box);
    }

    private Vec3 rearSite(ServerLevel world, LivingEntity target) {
        Vec3 front = Vec3.directionFromRotation(0, target.getYRot());
        for (float angle : new float[]{0, .35f, -.35f, .7f, -.7f}) for (double d : new double[]{.92, 1.25, .72}) {
            Vec3 at = target.position().subtract(front.yRot(angle).scale(d));
            if (freeAt(world, at) && clearRay(world, at.add(0, 1.1, 0), target.position().add(0, 1.1, 0))) return at;
        }
        return null;
    }

    private Vec3 downLedge(ServerLevel world, LivingEntity victim) {
        Vec3 at = victim.position();
        // Prefer the forward edge; if the platform extends that way, find a nearby side with a real drop.
        for (double d = 1; d <= 7; d += .5) for (float angle : new float[]{0, .38f, -.38f, .78f, -.78f, 1.3f, -1.3f, 1.85f, -1.85f, Mth.PI}) {
            Vec3 ray = direction.yRot(angle), edge = at.add(ray.scale(d));
            if (world.hasChunkAt(BlockPos.containing(edge)) && clearRay(world, at.add(0, .5, 0), edge.add(0, .5, 0))
                && clearRay(world, at.add(0, 1.35, 0), edge.add(0, 1.35, 0))
                && clearRay(world, edge.add(0, .1, 0), edge.add(0, -4, 0))) return ray;
        }
        return direction;
    }

    private boolean checkObstruction(ServerLevel world, LivingEntity target, boolean sight) {
        boolean wedged = !world.noCollision(this, getBoundingBox().deflate(.035));
        boolean enclosed = onGround();
        if (enclosed) for (int i = 0; i < 8; i++) {
            if (freeAt(world, position().add(new Vec3(.9, 0, 0).yRot(i * Mth.PI / 4)))
                || freeAt(world, position().add(new Vec3(.9, 1, 0).yRot(i * Mth.PI / 4)))) { enclosed = false; break; }
        }
        boolean isolated = false;
        if (!sight && distanceToSqr(target) <= 26 * 26) {
            Vec3 side = horizontal(target.position().subtract(position()), forward()).yRot(Mth.HALF_PI).scale(.28);
            isolated = true;
            for (double offset : new double[]{-1, 0, 1}) {
                Vec3 a = position().add(side.scale(offset)).add(0, .57, 0), b = target.position().add(side.scale(offset)).add(0, .57, 0);
                if (clearRay(world, a, b) || clearRay(world, a.add(0, .75, 0), b.add(0, .75, 0))) { isolated = false; break; }
            }
            if (isolated && !wedged && !enclosed) {
                var path = getNavigation().createPath(target, 0);
                isolated = path == null || !path.canReach();
            }
        }
        if (!(wedged || enclosed || isolated)) { obstructionTicks = 0; brokeObstruction = false; return false; }
        obstructionTicks = Math.min(30, obstructionTicks + 5);
        if (obstructionTicks < 30 || brokeObstruction || world.getGameTime() < nextBreakout
            || !net.neoforged.neoforge.event.EventHooks.canEntityGrief(world, this)) return false;
        brokeObstruction = true;
        nextBreakout = world.getGameTime() + 160;
        enter(Move.BREAKOUT);
        return true;
    }

    private void breakout(ServerLevel world) {
        Vec3 center = position().add(0, .95, 0);
        sound(world, SoundEvents.GENERIC_EXPLODE.value(), 1.5f, .59f);
        sound(world, SoundEvents.AMETHYST_CLUSTER_BREAK, 1.1f, .82f);
        sparks(world, center, 32, .83);
        if (!net.neoforged.neoforge.event.EventHooks.canEntityGrief(world, this)) return;
        for (var p : BlockPos.betweenClosed(BlockPos.containing(center.add(-BREAKOUT_RADIUS, -BREAKOUT_RADIUS, -BREAKOUT_RADIUS)),
            BlockPos.containing(center.add(BREAKOUT_RADIUS, BREAKOUT_RADIUS, BREAKOUT_RADIUS)))) {
            if (p.getY() < Mth.floor(getY()) || Vec3.atCenterOf(p).distanceToSqr(center) > BREAKOUT_RADIUS * BREAKOUT_RADIUS
                || !world.hasChunkAt(p) || !world.getWorldBorder().isWithinBounds(p)) continue;
            var state = world.getBlockState(p);
            if (state.getCollisionShape(world, p).isEmpty() || !breakable(world, p, state, true)) continue;
            world.destroyBlock(p, true, this);
        }
    }

    private boolean stepSafely(ServerLevel world, Vec3 step) {
        if (!safeStep(world, step)) return false;
        move(MoverType.SELF, step);
        return true;
    }
    private boolean safeStep(ServerLevel world, Vec3 step) {
        var at = position().add(step);
        return freeAt(world, at) && !world.noCollision(this, getBoundingBox().move(step).deflate(.006).move(0, -.45, 0));
    }
    private boolean travel(ServerLevel world, Vec3 step, boolean thinOnly) { return travel(world, step, thinOnly, false); }
    private boolean travel(ServerLevel world, Vec3 step, boolean thinOnly, boolean canBreakObsidian) {
        var box = getBoundingBox().move(step).deflate(.006);
        var min = BlockPos.containing(box.minX, box.minY + .01, box.minZ);
        var max = BlockPos.containing(box.maxX, box.maxY, box.maxZ);
        if (!world.hasChunkAt(min) || !world.hasChunkAt(max) || !world.getWorldBorder().isWithinBounds(box)) return false;
        var blocks = new java.util.ArrayList<BlockPos>(6);
        for (var p : BlockPos.betweenClosed(min, max)) {
            var state = world.getBlockState(p);
            if (!intersects(world, p, state, box)) continue;
            if (!world.getGameRules().getBoolean(GameRules.RULE_MOBGRIEFING) || !breakable(world, p, state, canBreakObsidian)) return false;
            if (thinOnly) {
                var farther = BlockPos.containing(p.getX()+.5 + direction.x, p.getY()+.5, p.getZ()+.5 + direction.z);
                if (!farther.equals(p) && (!world.hasChunkAt(farther) || !world.getBlockState(farther).getCollisionShape(world, farther).isEmpty())) return false;
            }
            blocks.add(p.immutable());
        }
        for (var p : blocks) if (world.destroyBlock(p, false, this) && thinOnly)
            sparks(world, Vec3.atCenterOf(p), 6, .25);
        Vec3 old = position();
        move(MoverType.SELF, step);
        return position().distanceToSqr(old.add(step)) < .035;
    }
    private static boolean intersects(ServerLevel world, BlockPos p, BlockState state, AABB box) {
        for (var a : state.getCollisionShape(world, p).toAabbs()) if (a.move(p).intersects(box)) return true;
        return false;
    }
    private static boolean breakable(ServerLevel world, BlockPos p, BlockState state, boolean canBreakObsidian) {
        float resistance = state.getBlock().getExplosionResistance(), hardness = state.getDestroySpeed(world, p);
        return !state.hasBlockEntity() && hardness >= 0 && (canBreakObsidian
            ? resistance <= Blocks.OBSIDIAN.getExplosionResistance() && hardness <= Blocks.OBSIDIAN.defaultBlockState().getDestroySpeed(world, p)
            : resistance < Blocks.OBSIDIAN.getExplosionResistance());
    }
    private void embed(ServerLevel world, Vec3 toward) {
        if (getMainHandItem().isEmpty()) return;
        setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        for (double d : new double[]{1.6, 1, .4, 0}) for (int dy : new int[]{0, -1, 1, -2}) {
            var p = BlockPos.containing(position().add(toward.scale(d)).add(0, dy, 0));
            if (world.hasChunkAt(p) && world.getBlockState(p).isAir() && world.getFluidState(p).isEmpty()
                && world.getBlockState(p.below()).isFaceSturdy(world, p.below(), net.minecraft.core.Direction.UP)
                && world.setBlockAndUpdate(p, GeneratedMod.EMBEDDED_DAO.get().defaultBlockState())) return;
        }
        Block.popResource(world, blockPosition(), GeneratedMod.TANG_DAO.get().getDefaultInstance());
    }
    private java.util.List<LivingEntity> along(ServerLevel world, Vec3 start, Vec3 end, double width) {
        return along(world, start, end, width, true);
    }
    private java.util.List<LivingEntity> along(ServerLevel world, Vec3 start, Vec3 end, double width, boolean sight) {
        Vec3 path = end.subtract(start);
        double length2 = path.lengthSqr();
        return world.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(width + .55, 1.8, width + .55), e -> {
            if (!valid(e) || Math.abs(e.getY()-start.y) > 1.8 || sight && !hasLineOfSight(e)) return false;
            var center = new Vec3(e.getX(), start.y, e.getZ());
            double k = length2 == 0 ? 0 : Mth.clamp(center.subtract(start).dot(path)/length2, 0, 1);
            return center.distanceToSqr(start.add(path.scale(k))) <= Math.pow(width + e.getBbWidth()*.45, 2);
        });
    }
    private float hit(LivingEntity target, float ratio, boolean nonlethal, boolean rapid) {
        return hit(target, ratio, nonlethal, rapid, counter);
    }
    private float hit(LivingEntity target, float ratio, boolean nonlethal, boolean rapid, boolean doubled) {
        return applyHit(target, ratio, nonlethal, rapid, doubled).damage();
    }
    private record HitResult(boolean landed, float damage) {}
    private HitResult applyHit(LivingEntity target, float ratio, boolean nonlethal, boolean rapid, boolean doubled) {
        return applyHit(target, ratio, nonlethal, rapid, doubled, target instanceof ServerPlayer && !guardThrow ? guardCharge() : 0);
    }
    private HitResult applyHit(LivingEntity target, float ratio, boolean nonlethal, boolean rapid, boolean doubled, float bonus) {
        boolean player = target instanceof ServerPlayer;
        var armor = player ? target.getAttribute(Attributes.ARMOR) : null;
        if (armor != null && penetration() > 0) armor.addTransientModifier(new AttributeModifier(PIERCE, -penetration() / 100.0, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        final float before = target.getHealth() + target.getAbsorptionAmount();
        final int immunity = target.invulnerableTime;
        float amount = (float)getAttributeValue(Attributes.ATTACK_DAMAGE) * ratio * (second() ? 1.5f : 1)
            * (doubled ? 2 : 1) * (1 + bonus);
        if (nonlethal) nonlethalTarget = target;
        if (rapid) target.invulnerableTime = 0;
        boolean landed;
        try {
            landed = amount > 0 && target.hurt(damageSources().mobAttack(this), amount);
        } finally {
            nonlethalTarget = null;
            if (armor != null) armor.removeModifier(PIERCE);
        }
        if (!landed && rapid) target.invulnerableTime = Math.max(immunity, target.invulnerableTime);
        float dealt = Math.max(0, before - target.getHealth() - target.getAbsorptionAmount());
        if (landed && dealt > 0 && player) {
            // The kick creates its pending segment only after this hit returns.
            confirmThrowPoise(level().getGameTime());
            if (bonus > 0 && !guardThrow) {
                entityData.set(GUARD_CHARGE, 0);
                lastGuardAttacker = null;
            }
            entityData.set(PENETRATION, Math.min(50, penetration() + 10));
        }
        return new HitResult(landed, dealt);
    }
    private static void launch(LivingEntity target, Vec3 dir, double strength, double upward) {
        target.setDeltaMovement(dir.x * strength, upward, dir.z * strength);
        target.hurtMarked = true;
    }
    float inkHit(LivingEntity target,float ratio) { return pendingScene==null ? hit(target,ratio,false,true,false) : 0; }
    private void repel(ServerPlayer p){
        launch(p,horizontal(p.position().subtract(position()),forward()),1.34,.53);
        sound(p.serverLevel(),SoundEvents.SHIELD_BLOCK,1.1f,.61f);
    }
    private void clearFight(ServerLevel world){
        generation++;cancelParticipants();clearThrowPoise();
        for(var p:world.players()){BossControl.release(p,this);ShadowGrip.clear(p,this);}
        traces.clear();traceCells.clear();traceHits.clear();
        lastGuardAttacker=null;deferredGuardPoise=null;spinVictim=dashTarget=null;
        readPending=counter=elevatedDash=brokeObstruction=false;
        repeat=obstructionTicks=0;nextQuake=nextSpecial=nextBreakout=0;
        entityData.set(PENETRATION,0);entityData.set(GUARD_CHARGE,0);entityData.set(POISE,MAX_POISE);
        setNoGravity(false);setDeltaMovement(Vec3.ZERO);getNavigation().stop();reductionSteps=4;arm();
        actor=null;pendingScene=null;
    }
    private void retry(ServerLevel world){
        reformAfterShadow=false;
        clearFight(world);setTarget(null);setLastHurtByMob(null);challenger=hunted=null;
        setHealth(getMaxHealth()*(phaseTwo?.5f:1));setRemainingFireTicks(0);removeAllEffects();
        entityData.set(EYES,finale||shadowPlayed?103:phaseTwo?1:0);opening=!phaseTwo;castNext=phaseTwo;
        enter(Move.WAIT);setNoAi(true);resetOnLoad=false;
    }
    static void fallen(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event){
        if(event.isCanceled()||!(event.getEntity() instanceof ServerPlayer p))return;
        // Honour the actual death, including falls and damage from a bound shadow.
        Perpetrator candidate=null;
        for(var e:p.serverLevel().getAllEntities())if(e instanceof Perpetrator b && b.isAlive() && b.phaseTwo && !b.executionPlayed
            && !b.offstage() && b.move()!=Move.DEVOUR && b.pendingScene!=Move.ENDING && b.pendingScene!=Move.DEVOUR
            && (event.getSource().getEntity()==b || p.getUUID().equals(b.challenger)||b.actor==p||b.getTarget()==p||b.grabbed==p)) {
            if(event.getSource().getEntity()==b){candidate=b;break;}
            if(candidate==null||b.distanceToSqr(p)<candidate.distanceToSqr(p))candidate=b;
        }
        if(candidate!=null){
            event.setCanceled(true);p.setHealth(1);ShadowGrip.shield(p,208);
            candidate.executionPlayed=true;candidate.challenger=p.getUUID();candidate.pendingScene=Move.DEVOUR;
            return;
        }
        for(var e:p.serverLevel().getAllEntities())if(e instanceof Perpetrator b && b.move()!=Move.RELIC && b.move()!=Move.WAIT &&
            (p.getUUID().equals(b.challenger)||b.actor==p||b.getTarget()==p||b.grabbed==p||event.getSource().getEntity()==b))b.resetOnLoad=true;
    }
    private boolean stageTick(ServerLevel w){
        if(move()==Move.RELIC){
            if(actionAge==0){
                var near=w.players().stream().filter(p->!p.isSpectator()&&p.isAlive()&&distanceToSqr(p)<16).findFirst().orElse(null);
                if(near==null)return true;entityData.set(THROW_TARGET,near.getId());
            }
            entityData.set(AGE,++actionAge);
            if(actionAge%Coda.BEAT_TICKS==1)sound(w,SoundEvents.WARDEN_HEARTBEAT,.69f,1.4f);
            if(actionAge>=Coda.SHATTER){
                var center=position().add(0,Coda.hover(tickCount),0);
                sparks(w,center,88,.38);sound(w,SoundEvents.AMETHYST_BLOCK_BREAK,1,.67f);
                if(w.getGameRules().getBoolean(GameRules.RULE_DOMOBLOOT)) net.minecraft.world.entity.ExperienceOrb.award(w,center,400);
                discard();}
            return true;
        }
        if(resetOnLoad){retry(w);return true;}
        if(move()==Move.WAIT){
            setDeltaMovement(Vec3.ZERO);
            if(actionAge<40){actionAge++;return true;}
            var p=w.players().stream().filter(x->valid(x)&&distanceToSqr(x)<64&&hasLineOfSight(x)).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if(p!=null){setNoAi(false);challenger=p.getUUID();setTarget(p);face(p.position());idle(20);if(phaseTwo)startRead(w);}
            return true;
        }
        if(challenger==null)challenger=hunted;
        var player=challenger==null?null:w.getPlayerByUUID(challenger) instanceof ServerPlayer sp?sp:null;
        if(challenger!=null&&(player==null||!player.isAlive()||player.isRemoved()||player.isSpectator()||player.isCreative())){retry(w);return true;}
        if(!scene()&&!phaseTwo&&getHealth()<=getMaxHealth()*.5f)pendingScene=Move.SEVER;
        if(pendingScene!=null){
            var next=pendingScene;
            if (next != Move.BLIND) reformAfterShadow = false;
            if(player==null)player=w.players().stream().filter(this::valid).min(java.util.Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
            if(player==null){retry(w);return true;}
            float remainingPoise=entityData.get(POISE);int remainingSteps=Math.max(0,reductionSteps-1);
            clearFight(w);actor=player;challenger=player.getUUID();setTarget(player);face(player.position());direction=forward();
            enter(next);entityData.set(THROW_TARGET,player.getId());origin=player.position();
            if(next==Move.SEVER){phaseTwo=true;setHealth(getMaxHealth()/2);entityData.set(EYES,1);}
            if(next==Move.BLIND){
                shadowPlayed=true;
                entityData.set(POISE,remainingPoise);
                reductionSteps=remainingSteps;
                if(finale)entityData.set(EYES,1);
            }
            if(next==Move.ENDING){
                BossControl.apply(player,this,BossControl.SCENE,Coda.DURATION+20);ShadowGrip.shield(player,Coda.DURATION+20);
                stageDuel(w);
            }
            setNoAi(true);
        }
        if(!scene()){
            if(eyes()>=3&&eyes()<103){entityData.set(EYES,eyes()+1);if(eyes()==103){heal(20);sparks(w,getEyePosition(),22,.21);sound(w,SoundEvents.AMETHYST_BLOCK_CHIME,1,1.3f);}}
            return false;
        }
        if(actor==null||actor!=player){retry(w);return true;}
        setDeltaMovement(Vec3.ZERO);entityData.set(AGE,++actionAge);
        int t=actionAge;
        switch(move()){
            case SEVER -> {
                if(t==1||t==95)sound(w,SoundEvents.PLAYER_ATTACK_CRIT,1.3f,t==1?.68f:1.4f);
                if(t>=96&&t%4==0)sparks(w,position().add(direction.yRot(-Mth.HALF_PI).scale(.31)).add(0,1.3,0),3,.14);
                if(t>=136){setNoAi(false);actor=null;startRead(w);}
            }
            case BLIND -> {
                if(t==1)sound(w,SoundEvents.SHIELD_BLOCK,1,1.44f);
                if(t<=13)stepSafely(w,direction.scale(-.27*(1-t/15.)));
                if(t==31||t==46)sound(w,SoundEvents.ARMOR_EQUIP_LEATHER.value(),1,1.24f);
                if(t==63)sound(w,SoundEvents.TRIDENT_RETURN,1,1.55f);
                if(t==70){entityData.set(EYES,2);sparks(w,getEyePosition(),32,.22);sound(w,SoundEvents.WARDEN_ROAR,1,.55f);}
                if(t==94)sound(w,SoundEvents.ANVIL_LAND,.53f,.67f);
                if(t==SHADOW_RISE)for(int i=0;i<4;i++)InkEcho.shade(this,actor,i);
                if(t>=SHADOW_END){
                    setNoAi(false);entityData.set(EYES,3);
                    if (reformAfterShadow) { pendingScene=Move.FINALE; return true; }
                    if(poise()<=0){entityData.set(POISE,MAX_POISE);reductionSteps=4;}
                    entityData.set(THROW_TARGET,-1);actor=null;idle(6);
                }
            }
            case DEVOUR -> devour(w,t);
            case FINALE -> {
                if(t==1||t==93||t==167)sound(w,t==167?SoundEvents.WARDEN_EMERGE:SoundEvents.WARDEN_DIG,1,.72f);
                if(t==71||t==132)sound(w,SoundEvents.WARDEN_HEARTBEAT,1,.72f);
                if(t==277)sound(w,SoundEvents.AMETHYST_BLOCK_CHIME,1.3f,1.24f);
                if(t>=REFORM_END){finale=true;setHealth(getMaxHealth()/2);entityData.set(EYES,103);setNoAi(false);actor=null;entityData.set(THROW_TARGET,-1);idle(12);}
            }
            case ENDING -> ending(w,(int)Coda.frame(t));
            default -> {}
        }
        return true;
    }
    private void placeActor(Vec3 at){
        actor.setDeltaMovement(Vec3.ZERO);actor.fallDistance=0;actor.hurtMarked=true;
        float yaw=getYRot()+180;
        if(!level().noCollision(actor,actor.getBoundingBox().move(at.subtract(actor.position()))))at=actor.position();
        if(actor.position().distanceToSqr(at)>.0001||Math.abs(Mth.wrapDegrees(actor.getYRot()-yaw))>1)
            actor.connection.teleport(at.x,at.y,at.z,yaw,0);
    }
    private void devour(ServerLevel w,int t){
        if(t==12||t%24==0)sound(w,t==12?SoundEvents.ANVIL_LAND:SoundEvents.WARDEN_AMBIENT,1.35f,.52f+t*.002f);
        if(t<158){
            face(actor.position());direction=forward();
            double d=actor.position().subtract(position()).horizontalDistance();
            double force=Mth.clamp((Mth.clamp(d,4,8)-d)*.093,-.6,.54);
            if(Math.abs(force)>.001){actor.setDeltaMovement(actor.getDeltaMovement().multiply(.62,1,.62).add(direction.scale(force)));actor.hurtMarked=true;}
        }else{
            if(t==158){origin=actor.position();BossControl.apply(actor,this,BossControl.SCENE,60);sound(w,SoundEvents.WARDEN_SONIC_CHARGE,1.4f,.73f);}
            placeActor(origin.add(0,2.2*EntranceScene.phase(t,158,178),0));
            if(t==201)sound(w,SoundEvents.WARDEN_SONIC_BOOM,1,.51f);
            if(t>=205){BossControl.release(actor,this);ShadowGrip.shield(actor,0);actor.hurt(damageSources().genericKill(),Float.MAX_VALUE);retry(w);}
        }
    }
    private void stageDuel(ServerLevel world){
        // Prefer the current facing, then rotate the whole lane rather than putting a player in a wall.
        for(int shift=0;shift<=4;shift++)for(int i=0;i<16;i++){
            var ray=direction.yRot((i%2==0?1:-1)*((i+1)/2)*Mth.PI/8);
            Vec3 start=position().subtract(ray.scale(shift));
            boolean ok=true;
            for(int j=0;j<=10&&ok;j++){
                var at=start.add(ray.scale(j*.5));
                var box=new AABB(at.x-.39,at.y+.01,at.z-.39,at.x+.39,at.y+2,at.z+.39);
                ok=world.getWorldBorder().isWithinBounds(box)&&world.noCollision(null,box)
                    && !world.noCollision(null,box.move(0,-.15,0));
            }
            if(!ok)continue;
            setPos(start);direction=ray;origin=start.add(ray.scale(Coda.START));face(origin);placeActor(origin);return;
        }
        // A confined arena has no safe five-block run-up. Keep the original safe endpoints.
        origin=actor.position();
    }
    private void ending(ServerLevel w,int t){
        var near=position().add(direction.scale(Coda.CLOSE));
        face(position().add(direction));
        placeActor(origin.lerp(near,EntranceScene.phase(t,41,60)).add(direction.scale(.67*Coda.steps(t)-.17*EntranceScene.phase(t,429,437))));
        if(t==26||t==252||t==292||t==319)sound(w,SoundEvents.ARMOR_EQUIP_LEATHER.value(),1,.81f);
        if(t==41||t==71||t==670||t==902)sound(w,SoundEvents.TRIDENT_RETURN,1,.75f);
        if(t==62)sound(w,SoundEvents.SHIELD_BLOCK,1.4f,1.48f);
        if(t==85||t==153||t==682||t==709||t==939)sound(w,SoundEvents.PLAYER_ATTACK_CRIT,1.4f,t==153?1f:1.28f);
        if(t==346||t==367||t==386||t==607||t==631||t==654||t==1146)sound(w,SoundEvents.STONE_STEP,.7f,.77f);
        if(t==Coda.IMPACT)sound(w,SoundEvents.WARDEN_SONIC_BOOM,1,.68f);
        if(t==Coda.DROP){
            if(!actor.getMainHandItem().isEmpty()&&!actor.isCreative()){
                var held=actor.getMainHandItem();
                var drop=new net.minecraft.world.entity.item.ItemEntity(w,actor.getX(),actor.getY()+1.14,actor.getZ(),held.copy());
                drop.setThrower(actor);drop.setTarget(actor.getUUID());drop.setPickUpDelay(Coda.END-Coda.DROP);drop.setDeltaMovement(direction.scale(-.08).add(0,.13,0));
                if(w.addFreshEntity(drop))actor.setItemInHand(net.minecraft.world.InteractionHand.MAIN_HAND,ItemStack.EMPTY);
            }
        }
        if(t==403||t>=449&&t<800&&t%37==0)sound(w,SoundEvents.WARDEN_HEARTBEAT,1,.72f);
        if(t==513||t==803||t==851||t==982)sound(w,SoundEvents.AMETHYST_BLOCK_CHIME,1,.52f);
        if(t>=Coda.LASER&&t<963&&t%4==0)sound(w,SoundEvents.TRIDENT_RETURN,1.1f,1.3f+(t-Coda.LASER)*.02f);
        if(t>=Coda.END){
            var remains=position().add(direction.scale(Coda.advance(t)));
            if(w.noCollision(this,getBoundingBox().move(remains.subtract(position()))))setPos(remains);
            Sanity.remember(actor,3);
            actor.setHealth(actor.getMaxHealth()*.10f);BossControl.release(actor,this);ShadowGrip.shield(actor,20);
            actor=null;challenger=hunted=null;setTarget(null);setItemSlot(EquipmentSlot.MAINHAND,ItemStack.EMPTY);
            enter(Move.RELIC);entityData.set(THROW_TARGET,-1);setNoAi(true);setSilent(true);
        }
    }
    boolean valid(LivingEntity entity) {
        return entity != null && entity != this && !(entity instanceof Perpetrator) && !(entity instanceof EchoButterfly)
            && entity.isAlive() && entity.level() == level() && !entity.isSpectator()
            && (!(entity instanceof ServerPlayer p) || !p.isCreative() && !Sanity.locked(p) && !EntranceScene.locked(p));
    }
    private boolean second() { return phaseTwo; }
    private void startClose(ServerLevel world) {
        var next = switch (random.nextInt(second() ? 10 : 2)) {
            case 0,3,6 -> Move.LIFT;
            case 1,4,7 -> Move.BLOSSOM;
            case 2,5,8 -> Move.SPIN;
            default -> Move.GRID_WINDUP;
        };
        startDance(next);
        sound(world, SoundEvents.TRIDENT_RETURN, .7f, next == Move.GRID_WINDUP ? .75f : 1.36f);
    }
    private void startDance(Move next) {
        direction = forward(); spinDamage = 0; spinVictim = null; origin = position();
        enter(next);
    }
    private void recover(int duration) { counter = false; enter(Move.RECOVER); cooldown = duration; }
    private void retreat() {
        counter = false;
        var target = getTarget();
        if (!(level() instanceof ServerLevel world) || !valid(target) || !onGround() || !hasLineOfSight(target)
            || distanceToSqr(target) > 3.1 * 3.1) { idle(REST); return; }
        Vec3 back = horizontal(position().subtract(target.position()), forward().scale(-1));
        for (int i = 1; i <= 6; i++) {
            Vec3 step = back.scale(i * RETREAT_LENGTH / 6);
            if (!safeStep(world, step)) { idle(REST); return; }
        }
        face(target.position()); direction = back; origin = position();
        enter(Move.RETREAT);
    }
    private void enter(Move move) {
        if (move() == Move.DASH && elevatedDash) { setNoGravity(false); elevatedDash = false; }
        if (move() == Move.BACK_GRAB) setNoGravity(false);
        entityData.set(PREVIOUS, (actionAge << 8) | move().ordinal());
        actionAge = 0; entityData.set(AGE, 0); entityData.set(MOVE, move.ordinal());
        struck.clear(); getNavigation().stop();
        var movement = getDeltaMovement();
        setDeltaMovement(0, movement.y, 0);
    }
    private void idle(int wait) { enter(Move.IDLE); cooldown = wait; }
    private void cancelParticipants() {
        entityData.set(THROW_TARGET, -1);
        guardThrow = false;
        if (grabbed != null) {
            if (grabbed instanceof ServerPlayer player) BossControl.release(player, this);
            else grabbed.removeEffect(BossControl.STUN_EFFECT);
            grabbed = null;
        }
        if (level() instanceof ServerLevel world) for (UUID id : rooted)
            if (world.getEntity(id) instanceof LivingEntity target) BossControl.releaseRoot(target, this);
        rooted.clear();
    }
    private void aim(ServerLevel world, LivingEntity target) {
        dashTarget = target;
        if (repeat == 0) firstDashClosest = Double.POSITIVE_INFINITY;
        targetPosition = target.position();
        targetVelocity = Vec3.ZERO;
        double rise = Math.abs(target.getY() - getY());
        Move windup = rise > 12 ? Move.BACK_AIM : rise >= 2 ? Move.HIGH_AIM : Move.AIM;
        updateDashRay(windup);
        enter(windup);
    }
    private void updateDashRay(Move windup) {
        Vec3 lead = targetVelocity.scale(repeat == 0 ? 0 : repeat == 1 ? 9 : 13);
        if (lead.lengthSqr() > 16) lead = lead.normalize().scale(4);
        Vec3 delta = targetPosition.add(lead).subtract(position());
        Vec3 flat = delta.multiply(1, 0, 1);
        if (windup != Move.BACK_AIM && flat.horizontalDistance() > DASH_RANGE) flat = flat.normalize().scale(DASH_RANGE);
        if (windup == Move.AIM) flat = horizontal(flat, forward()).scale(DASH_RANGE);
        entityData.set(DASH_RAY, flat.add(0, windup == Move.AIM ? 0 : windup == Move.BACK_AIM ? delta.y : Mth.clamp(delta.y, -12, 12), 0).toVector3f());
        face(position().add(flat)); direction = forward();
    }
    private void face(Vec3 point) {
        var rel = point.subtract(position());
        if (rel.horizontalDistanceSqr() < .0001) return;
        float yaw = (float)Math.toDegrees(Math.atan2(-rel.x, rel.z));
        setYRot(yaw); setYHeadRot(yaw); setYBodyRot(yaw);
    }
    private Vec3 forward() { return Vec3.directionFromRotation(0, getYRot()); }
    private static Vec3 horizontal(Vec3 vec, Vec3 fallback) {
        Vec3 h = new Vec3(vec.x, 0, vec.z);
        return h.horizontalDistanceSqr() < .0001 ? fallback : h.normalize();
    }
    private void sparks(ServerLevel world, Vec3 p, int count, double spread) {
        world.sendParticles(GoldButterflyParticle.TYPE.get(), p.x, p.y, p.z, count, spread, spread * .66, spread, .035);
    }
    private void sound(ServerLevel world, SoundEvent sound, float volume, float pitch) {
        world.playSound(null, blockPosition(), sound, SoundSource.HOSTILE, volume, pitch);
    }
    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (hunted != null) tag.putUUID("Hunted", hunted);
        tag.putInt("Intro", intro()); tag.putFloat("Poise", entityData.get(POISE));
        if (throwPoiseUntil > 0) {
            tag.putFloat("ThrowPoise", entityData.get(THROW_POISE_PENDING));
            tag.putLong("ThrowPoiseUntil", throwPoiseUntil);
        }
        tag.putInt("PiercePercent", penetration());
        tag.putLong("NextSpecial", nextSpecial); tag.putBoolean("CastNext", castNext);
        tag.putBoolean("Opened", !opening); tag.putBoolean("Reformed", finale);
        tag.putInt("Eyes",eyes());tag.putBoolean("Relic",move()==Move.RELIC);
        tag.putBoolean("Retry",scene()||move()==Move.WAIT||pendingScene!=null);
        if(challenger!=null)tag.putUUID("Challenger",challenger);
        tag.putInt("GuardReduction", reductionSteps);
        tag.putInt("GuardCharge", entityData.get(GUARD_CHARGE));
        tag.putBoolean("ExecutionPlayed",executionPlayed);tag.putBoolean("ShadowPlayed",shadowPlayed);
        tag.putBoolean("PhaseTwo", phaseTwo);
        tag.putBoolean("ReadPending", readPending || readInvulnerable());
        if (move() == Move.KNEEL) tag.putInt("Kneel", actionAge);
        else if (move() == Move.FLY || move() == Move.REARM) tag.putInt("Kneel", move() == Move.REARM ? 159 : 0);
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (getAttributeBaseValue(Attributes.ARMOR)==10) getAttribute(Attributes.ARMOR).setBaseValue(0);
        if (tag.hasUUID("Hunted")) hunted = tag.getUUID("Hunted");
        entityData.set(INTRO, Mth.clamp(tag.getInt("Intro"), 0, INTRO_TICKS));
        if (tag.contains("Poise")) entityData.set(POISE, Mth.clamp(tag.getFloat("Poise"), 0, MAX_POISE));
        if (tag.getLong("ThrowPoiseUntil") > 0) {
            entityData.set(THROW_POISE_PENDING, Mth.clamp(tag.getFloat("ThrowPoise"), 0, THROW_POISE));
            throwPoiseUntil = tag.getLong("ThrowPoiseUntil");
        }
        entityData.set(PENETRATION, tag.contains("PiercePercent") ? Mth.clamp(tag.getInt("PiercePercent"), 0, 50)
            : 5 * Mth.clamp(tag.getInt("Pierce"), 0, 10));
        nextSpecial = tag.getLong("NextSpecial"); castNext=tag.getBoolean("CastNext");
        opening = !tag.getBoolean("Opened"); finale = tag.getBoolean("Reformed");
        entityData.set(EYES,tag.contains("Eyes")?tag.getInt("Eyes"):tag.getBoolean("PhaseTwo")?1:0);
        if(tag.hasUUID("Challenger"))challenger=tag.getUUID("Challenger");
        if(tag.getBoolean("Relic")){enter(Move.RELIC);setNoAi(true);return;}
        resetOnLoad=tag.getBoolean("Retry");
        if (tag.contains("GuardReduction")) reductionSteps = Mth.clamp(tag.getInt("GuardReduction"), 0, 4);
        entityData.set(GUARD_CHARGE, Mth.clamp(tag.getInt("GuardCharge"), 0, MAX_GUARD_CHARGE));
        executionPlayed=tag.getBoolean("ExecutionPlayed");shadowPlayed=tag.getBoolean("ShadowPlayed");
        phaseTwo = tag.getBoolean("PhaseTwo"); readPending = tag.getBoolean("ReadPending");
        if (intro() == 0) setNoGravity(false);
        if (tag.contains("Kneel")) { enter(Move.KNEEL); actionAge = Mth.clamp(tag.getInt("Kneel"), 0, 159); }
    }
}
