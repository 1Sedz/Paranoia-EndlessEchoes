package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.*;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.*;
import net.minecraft.server.level.*;
import net.minecraft.sounds.*;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.*;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.*;
import net.minecraft.world.phys.*;

/** Server-driven, transient parts of a move. Only a returning butterfly is a target. */
final class InkEcho extends Entity {
    static final int KNIFE=0, OUT=1, BACK=2, SHADE=3, FLIGHT=4, RETURN=5, CLAIMED=6, BURST=7, STEP=8, BLOOM=9, BIND=10, FAN_AIM=11, CAST_AIM=12;
    private static final EntityDataAccessor<Integer> KIND=SynchedEntityData.defineId(InkEcho.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> OWNER=SynchedEntityData.defineId(InkEcho.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> CLOCK=SynchedEntityData.defineId(InkEcho.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> MARK=SynchedEntityData.defineId(InkEcho.class,EntityDataSerializers.INT);
    private static final EntityDataAccessor<Integer> TARGET=SynchedEntityData.defineId(InkEcho.class,EntityDataSerializers.INT);
    int target(){return entityData.get(TARGET);}
    private LivingEntity caster;
    private ServerPlayer victim;
    private Vec3 velocity=Vec3.ZERO;
    private final Set<Integer> struck=new HashSet<>();
    private int wait, generation;
    InkEcho(EntityType<? extends InkEcho> type, Level level) { super(type,level); noPhysics=true; setNoGravity(true); }
    @Override protected void defineSynchedData(SynchedEntityData.Builder b) { b.define(KIND,0); b.define(OWNER,-1); b.define(CLOCK,0); b.define(MARK,-1); b.define(TARGET,-1); }
    @Override protected void readAdditionalSaveData(CompoundTag tag) {}
    @Override protected void addAdditionalSaveData(CompoundTag tag) {}
    int kind(){return entityData.get(KIND);}
    int owner(){return entityData.get(OWNER);}
    int mark(){return entityData.get(MARK);}
    int age(){return entityData.get(CLOCK);}
    private void begin(int kind){entityData.set(KIND,kind);entityData.set(CLOCK,0);struck.clear();}
    static InkEcho spawn(LivingEntity owner,int kind,Vec3 at,Vec3 speed){
        var e=new InkEcho(PersecutionMobs.INK.get(),owner.level());
        e.caster=owner; e.begin(kind); e.setPos(at); e.velocity=speed;
        e.entityData.set(OWNER,owner.getId());
        if(owner instanceof Perpetrator b) e.generation=b.generation;
        e.look(speed); owner.level().addFreshEntity(e);return e;
    }
    static void volley(LivingEntity owner,Vec3 dir,boolean cast){
        Vec3 at=owner.position().add(0,owner instanceof Player?1.42:1.22,0);
        int n=cast?0:2;
        for(int i=-n;i<=n;i++)spawn(owner,cast?OUT:KNIFE,at,dir.normalize().yRot(i*(n==1?.105f:.14f)).scale(cast?1.12:1.37));
        owner.level().playSound(null,owner.blockPosition(),SoundEvents.TRIDENT_THROW.value(),SoundSource.PLAYERS,1.2f,cast?.71f:1.48f);
    }
    static Vec3 fanOffset(float yaw,int index){
        return Vec3.directionFromRotation(0,yaw+(index-1.5f)*42).scale(2.55);
    }
    boolean warning(){return kind()==SHADE && mark()>=50 && age()>=mark()-20 && age()<mark();}
    static double shadowSpeed(int mark,int t){return Math.min(1.68,.31+.105*((mark-50)/40)+.065*t);}
    static void shade(Perpetrator boss,ServerPlayer p,int index){
        Vec3 offset=fanOffset(boss.getYRot(),index);
        var at=boss.position().add(offset);
        var floor=boss.level().clip(new ClipContext(at.add(0,2,0),at.add(0,-4,0),ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,boss));
        if(floor.getType()!=HitResult.Type.MISS) at=floor.getLocation();
        var e=spawn(boss,SHADE,at,Vec3.ZERO);e.victim=p;e.wait=50+40*index;e.entityData.set(MARK,e.wait);
    }
    private void look(Vec3 v){if(v.lengthSqr()>.00001){setYRot((float)Math.toDegrees(Math.atan2(-v.x,v.z)));setXRot((float)-Math.toDegrees(Math.atan2(v.y,v.horizontalDistance())));}}
    @Override public boolean isPickable(){return kind()==RETURN;}
    @Override public boolean isAttackable(){return isPickable();}
    @Override public boolean canBeHitByProjectile(){return isPickable();}
    @Override public boolean hurt(DamageSource source,float amount){
        if(kind()!=RETURN||!(source.getEntity() instanceof ServerPlayer p)||!p.isAlive()||p.isSpectator())return false;
        victim=p;begin(CLAIMED);playSound(SoundEvents.AMETHYST_BLOCK_CHIME,1,1.6f);return true;
    }
    private Vec3 dest;
    private int steps;
    @Override public void lerpTo(double x,double y,double z,float yaw,float pitch,int count){dest=new Vec3(x,y,z);steps=2;setYRot(yaw);setXRot(pitch);}
    @Override public void tick(){
        super.tick();
        if(!(level() instanceof ServerLevel w)){if(steps>0)setPos(position().lerp(dest,1.0/steps--));return;}
        if(caster==null||!caster.isAlive()||caster.level()!=w||tickCount>860||caster instanceof Perpetrator b&&b.generation!=generation){discard();return;}
        int t=age()+1;entityData.set(CLOCK,t);
        switch(kind()){
            case FAN_AIM,CAST_AIM -> {setPos(caster.position());if(t>=(kind()==FAN_AIM?3:6))discard();}
            case STEP,BLOOM -> {setPos(caster.position());if(t>=(kind()==STEP?11:28))discard();}
            case SHADE,FLIGHT,BURST -> shadow(w,(Perpetrator)caster,t);
            case RETURN,CLAIMED -> {
                LivingEntity to=kind()==RETURN?caster:victim;
                if(to==null||!to.isAlive()||to.level()!=w){discard();return;}
                Vec3 delta=to.position().add(0,1.13,0).subtract(position());
                if(delta.length()<.44 && (kind()==CLAIMED || t>25)){to.heal(kind()==RETURN?10f/3f:4);playSound(SoundEvents.AMETHYST_BLOCK_CHIME,.8f,1.4f);discard();return;}
                double speed=kind()==RETURN?Math.min(.088,.046+t*.00042):.11;
                Vec3 drift=delta.normalize().yRot(net.minecraft.util.Mth.HALF_PI).scale(.026*Math.sin(t*.14+getId()));
                velocity=delta.normalize().scale(Math.min(delta.length(),speed)).add(drift).add(0,.022*Math.cos(t*.23),0);
                look(velocity);setPos(position().add(velocity));
            }
            default -> blade(w,t);
        }
    }
    private void shadow(ServerLevel w,Perpetrator b,int t){
        if(victim==null||!b.valid(victim)){discard();return;}
        if(kind()==BURST){
            if(t>=9){
                int count=1+random.nextInt(2);
                for(int i=0;i<count;i++)spawn(b,RETURN,position().add(i==0?-.42:.42,.62,0),Vec3.ZERO);
                discard();
            }
            return;
        }
        if(kind()==SHADE){
            if(t<=wait-13){
                Vec3 aim=victim.position().subtract(position()).multiply(1,0,1);
                velocity=aim.lengthSqr()<.001?Vec3.directionFromRotation(0,b.getYRot()):aim.normalize();look(velocity);
            }
            if(t==wait-20)w.playSound(null,this,SoundEvents.WARDEN_LISTENING,SoundSource.HOSTILE,1.15f,.62f);
            if(t>=wait){
                begin(FLIGHT);
                w.playSound(null,this,SoundEvents.PHANTOM_SWOOP,SoundSource.HOSTILE,1.35f,.58f);
                w.playSound(null,this,SoundEvents.ENDERMAN_SCREAM,SoundSource.HOSTILE,.64f,.71f+.04f*((wait-50)/40));
            }
            return;
        }
        Vec3 step=velocity.scale(shadowSpeed(wait,t));
        Vec3 a=position().add(0,.7,0),z=a.add(step);
        var wall=w.clip(new ClipContext(a,z,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        if(wall.getType()!=HitResult.Type.MISS)z=wall.getLocation();
        var box=victim.getBoundingBox().inflate(.38);
        if(box.contains(a)||box.clip(a,z).isPresent()){
            victim.setDeltaMovement(velocity.scale(.92).add(0,.31,0));victim.hurtMarked=true;
            victim.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,48,1,false,false,true),b);
            var back=victim.position().add(0,1,0).add(velocity.scale(.39));
            for(int i=-12;i<=12;i++){
                var ray=velocity.yRot(i*.083f).scale(.19+random.nextDouble()*.28);
                w.sendParticles(i%4==0?GoldButterflyParticle.TYPE.get():net.minecraft.core.particles.ParticleTypes.SQUID_INK,
                    back.x,back.y,back.z,0,ray.x,random.nextDouble()*.33-.06,ray.z,1);
            }
            setPos(back.add(0,-.7,0));begin(BURST);return;
        }
        setPos(z.add(0,-.7,0));
        if(wall.getType()!=HitResult.Type.MISS||t>=24||victim.position().subtract(position()).dot(velocity)<-1.6)begin(BURST);
    }
    private void blade(ServerLevel w,int t){
        boolean back=kind()==BACK,knife=kind()==KNIFE;
        if(back){
            var aim=caster.position().add(0,1.2,0).subtract(position());
            if(aim.length()<1.45||t>46){playSound(SoundEvents.TRIDENT_RETURN,1,1.3f);discard();return;}
            velocity=aim.normalize().scale(1.42);look(velocity);
        }
        Vec3 a=position(),end=a.add(velocity);
        var wall=w.clip(new ClipContext(a,end,ClipContext.Block.COLLIDER,ClipContext.Fluid.NONE,this));
        boolean blocked=wall.getType()!=HitResult.Type.MISS;
        Vec3 z=blocked?wall.getLocation():end;
        double r=knife?.17:.48;
        for(var target:w.getEntitiesOfClass(LivingEntity.class,new AABB(a,z).inflate(r))){
            if(target==caster||!target.isAlive()||target.isSpectator()||caster.isAlliedTo(target)||target instanceof EchoButterfly
                ||caster instanceof Player pl&&target instanceof Player other&&!pl.canHarmPlayer(other)
                ||caster instanceof Perpetrator boss&&!boss.valid(target))continue;
            var box=target.getBoundingBox().inflate(r);
            if(!box.contains(a)&&box.clip(a,z).isEmpty()||!struck.add(target.getId()))continue;
            if(caster instanceof Perpetrator boss)boss.inkHit(target,knife?.64f:back?.95f:1.14f);
            else if(caster instanceof ServerPlayer player){
                if(TangDao.strike(player,target,knife?10:back?15:18)){
                    if(knife)target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN,45,1));
                    if(back&&!(target instanceof Perpetrator)){target.setDeltaMovement(velocity.scale(.47).add(0,.21,0));target.hurtMarked=true;}
                }
            }
            if(knife){discard();return;}
        }
        setPos(z);
        if(blocked||t>=17&&!back){if(kind()==OUT){begin(BACK);playSound(SoundEvents.TRIDENT_RETURN,.74f,.72f);}else discard();}
    }
}
