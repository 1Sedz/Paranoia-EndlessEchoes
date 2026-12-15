package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

class EchoButterfly extends Mob {
    private static final EntityDataAccessor<Integer> MELT_AGE = SynchedEntityData.defineId(EchoButterfly.class, EntityDataSerializers.INT);
    static final int MELT_TICKS = 46;
    static final double BODY_HEIGHT = .43;
    private static final DustParticleOptions RED_DUST = new DustParticleOptions(new Vector3f(.86f, .045f, .16f), .62f);
    private static final DustParticleOptions GOLD_DUST = new DustParticleOptions(new Vector3f(1, .65f, .12f), .62f);
    private static final DustParticleOptions INK_DUST = new DustParticleOptions(new Vector3f(.16f, .08f, .18f), .9f);
    private Vec3 drift = Vec3.ZERO;
    private Vec3 sink, meltOrigin;
    private int generation = -1;
    boolean admit(int currentGeneration, boolean loadedFromDisk) {
        if (loadedFromDisk && Math.max(0, generation) < currentGeneration) return false;
        generation = currentGeneration;
        return true;
    }

    EchoButterfly(EntityType<? extends EchoButterfly> type, Level level) { super(type, level); setNoGravity(true); }
    static net.minecraft.world.entity.ai.attributes.AttributeSupplier.Builder stats() {
        return Mob.createMobAttributes().add(Attributes.MAX_HEALTH, 5).add(Attributes.FOLLOW_RANGE, 22);
    }
    @Override public boolean causeFallDamage(float distance, float multiplier, net.minecraft.world.damagesource.DamageSource source) {
        return false;
    }
    @Override public boolean hurt(net.minecraft.world.damagesource.DamageSource source, float amount) {
        return !source.is(net.minecraft.tags.DamageTypeTags.IS_FALL) && super.hurt(source, amount);
    }
    boolean golden() { return this instanceof Golden; }
    int meltAge() { return entityData.get(MELT_AGE); }
    boolean melting() { return meltAge() > 0; }
    @Override public boolean isPushable() { return false; }
    @Override public void push(net.minecraft.world.entity.Entity other) {}
    @Override protected void doPush(net.minecraft.world.entity.Entity other) {}
    @Override protected void pushEntities() {}
    @Override public boolean isPushedByFluid() { return false; }
    @Override protected MovementEmission getMovementEmission() { return MovementEmission.NONE; }
    @Override public void travel(Vec3 input) {
        if (!level().isClientSide && !melting()) move(net.minecraft.world.entity.MoverType.SELF, getDeltaMovement());
    }
    @Override protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder); builder.define(MELT_AGE, 0);
    }
    void melt(Vec3 target) {
        sink = target;
        meltOrigin = position();
        entityData.set(MELT_AGE, 1);
        setDeltaMovement(Vec3.ZERO);
        setInvulnerable(true);
    }
    @Override public void tick() {
        super.tick();
        if (!isAlive()) return;
        if (level().isClientSide) {
            if (melting() || tickCount % 3 == 0) {
                double height = BODY_HEIGHT * (1 - .72 * meltAge() / MELT_TICKS);
                level().addParticle(melting() && random.nextBoolean() ? INK_DUST : golden() ? GOLD_DUST : RED_DUST,
                    getX() + (random.nextDouble() - .5) * .16, getY() + height - .025,
                    getZ() + (random.nextDouble() - .5) * .16, 0, -.06, 0);
            }
            return;
        }
        if (sink != null) {
            int age = meltAge() + 1;
            if (age >= MELT_TICKS) { discard(); return; }
            entityData.set(MELT_AGE, age);
            double t = net.minecraft.util.Mth.clamp((age - 8d) / (MELT_TICKS - 9), 0, 1);
            var at = meltOrigin.lerp(sink, t * t * (3 - 2 * t)).add(0, .35 * Math.sin(t * Math.PI), 0);
            setPos(at.x, at.y, at.z);
            return;
        }
        var target = level().getNearestPlayer(getX(), getY(), getZ(), golden() ? 30 : 8,
            candidate -> candidate.isAlive() && !candidate.isSpectator() && !((net.minecraft.world.entity.player.Player) candidate).isCreative());
        if (tickCount % 24 == 1 || horizontalCollision || verticalCollision || drift.lengthSqr() < .001) {
            drift = new Vec3(random.nextDouble() - .5, (random.nextDouble() - .53) * .4, random.nextDouble() - .5).normalize().scale(.095);
            if (horizontalCollision) drift = drift.add(0, .12, 0);
        }
        Vec3 wish = drift.add(0, Math.sin(tickCount * .20) * .028, 0);
        if (target != null && target.isAlive() && !target.isSpectator() && !target.isCreative()) {
            var vector = target.position().add(0, 1.4, 0).subtract(position());
            // Slow down only on arrival; the outer pursuit can overtake a sprinting player.
            if (golden()) wish = vector.lengthSqr() > 2.25
                ? vector.normalize().scale(Math.min(.47, .12 + .10 * vector.length())) : wish.scale(.65);
            else wish = vector.normalize().scale(-.19).add(0, .045, 0);
            if (horizontalCollision) wish = wish.scale(.35).add(drift.x, .14, drift.z);
        }
        if (!level().getBlockState(blockPosition().below()).isAir() || isInWater()) wish = wish.add(0, .12, 0);
        if (getY() > level().getMaxBuildHeight() - 10) wish = wish.add(0, -.25, 0);
        setDeltaMovement(getDeltaMovement().lerp(wish, .37));
        setYRot((float) Math.toDegrees(Math.atan2(-wish.x, wish.z)));
        setYBodyRot(getYRot());
    }

    @Override public void addAdditionalSaveData(CompoundTag tag) {
        super.addAdditionalSaveData(tag);
        if (generation >= 0) tag.putInt("PersecutionGeneration", generation);
        if (sink != null) {
            tag.putInt("MeltAge", meltAge());
            tag.putDouble("SX", sink.x); tag.putDouble("SY", sink.y); tag.putDouble("SZ", sink.z);
            tag.putDouble("OX", meltOrigin.x); tag.putDouble("OY", meltOrigin.y); tag.putDouble("OZ", meltOrigin.z);
        }
    }
    @Override public void readAdditionalSaveData(CompoundTag tag) {
        super.readAdditionalSaveData(tag);
        if (tag.contains("PersecutionGeneration")) generation = tag.getInt("PersecutionGeneration");
        if (tag.getInt("MeltAge") > 0 || tag.getInt("Melt") > 0) {
            melt(new Vec3(tag.getDouble("SX"), tag.getDouble("SY"), tag.getDouble("SZ")));
            if (tag.contains("OX")) meltOrigin = new Vec3(tag.getDouble("OX"), tag.getDouble("OY"), tag.getDouble("OZ"));
            entityData.set(MELT_AGE, net.minecraft.util.Mth.clamp(tag.getInt("MeltAge"), 1, MELT_TICKS - 1));
        }
    }
    static final class Golden extends EchoButterfly implements net.minecraft.world.entity.monster.Enemy {
        Golden(EntityType<? extends Golden> type, Level level) { super(type, level); }
    }
}
