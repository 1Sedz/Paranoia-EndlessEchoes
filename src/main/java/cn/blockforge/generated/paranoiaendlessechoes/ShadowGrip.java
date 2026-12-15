package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.WeakHashMap;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.ai.attributes.*;
import net.neoforged.neoforge.network.PacketDistributor;

public final class ShadowGrip {
    private static final WeakHashMap<ServerPlayer,ShadowGrip> ACTIVE=new WeakHashMap<>();
    private static final WeakHashMap<ServerPlayer,Long> SHIELDS=new WeakHashMap<>();
    private static final net.minecraft.resources.ResourceLocation SLOW=GeneratedMod.id("shadow_grip");
    private final Perpetrator source;
    private int mask, clicks, remaining=100, age;
    private long last=-1;
    private ShadowGrip(Perpetrator b){source=b;}
    static boolean contains(ServerPlayer p,Perpetrator b,int bit){var g=ACTIVE.get(p);return g!=null&&g.source==b&&(g.mask&bit)!=0;}
    static boolean protectedNow(ServerPlayer p){return p.level().getGameTime()<SHIELDS.getOrDefault(p,0L);}
    static void shield(ServerPlayer p,int ticks){SHIELDS.put(p,p.level().getGameTime()+ticks);}
    static int attach(ServerPlayer p,Perpetrator b){
        var g=ACTIVE.computeIfAbsent(p,k->new ShadowGrip(b));
        if(g.source!=b||g.mask==15)return 0;
        if(g.mask==0){shield(p,12);p.closeContainer();p.stopRiding();}else g.remaining+=40;
        int bit;do bit=1<<p.getRandom().nextInt(4);while((g.mask&bit)!=0);
        g.mask|=bit;
        if(blocked(p,p.getUsedItemHand()))p.stopUsingItem();
        g.speed(p);g.sync(p);b.playSound(SoundEvents.WARDEN_AMBIENT,1.3f,.52f);return bit;
    }
    private void speed(ServerPlayer p){
        var attr=p.getAttribute(Attributes.MOVEMENT_SPEED);if(attr==null)return;
        attr.removeModifier(SLOW);int legs=Integer.bitCount(mask&12);
        if(legs>0)attr.addTransientModifier(new AttributeModifier(SLOW,-.5*legs,AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
    }
    public static boolean arms(ServerPlayer p){var g=ACTIVE.get(p);return g!=null&&(g.mask&3)!=0;}
    public static boolean blocked(ServerPlayer p,InteractionHand hand){var g=ACTIVE.get(p);return g!=null&&blocked(g.mask,p.getMainArm(),hand);}
    static boolean blocked(int mask,HumanoidArm main,InteractionHand hand){return (mask&((main==HumanoidArm.RIGHT)==(hand==InteractionHand.MAIN_HAND)?2:1))!=0;}
    private void sync(ServerPlayer p){
        PacketDistributor.sendToPlayer(p,new EchoNetwork.BossControlState(source.getId(),256+mask+(clicks<<10),remaining));
    }
    static void press(ServerPlayer p){
        var g=ACTIVE.get(p);if(g==null||g.last==p.level().getGameTime())return;
        g.last=p.level().getGameTime();
        if(++g.clicks>=Integer.bitCount(g.mask)*10){
            p.serverLevel().sendParticles(GoldButterflyParticle.TYPE.get(),p.getX(),p.getY()+.9,p.getZ(),25,.46,.55,.46,.1);
            clear(p,g.source);shield(p,14);
        }else g.sync(p);
    }
    static void clear(ServerPlayer p,Perpetrator b){
        var g=ACTIVE.get(p);if(g==null||g.source!=b)return;
        ACTIVE.remove(p);g.mask=0;g.speed(p);g.remaining=0;g.sync(p);
    }
    static void tick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event){
        if(!(event.getEntity() instanceof ServerPlayer p))return;
        var g=ACTIVE.get(p);if(g==null)return;
        if(!p.isAlive()||!g.source.isAlive()||g.source.level()!=p.level()||!g.source.valid(p)){clear(p,g.source);return;}
        if((g.mask&12)==12){p.setDeltaMovement(0,Math.min(0,p.getDeltaMovement().y),0);p.hurtMarked=true;}
        if(++g.age%20==0)g.source.inkHit(p,.18f*Integer.bitCount(g.mask));
        if(--g.remaining<=0){clear(p,g.source);g.source.inkHit(p,.85f);}else if(g.age%10==0)g.sync(p);
    }
}
