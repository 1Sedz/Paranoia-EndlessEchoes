package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderHandEvent;
import static cn.blockforge.generated.paranoiaendlessechoes.EntranceScene.phase;
import static cn.blockforge.generated.paranoiaendlessechoes.Coda.*;
import static cn.blockforge.generated.paranoiaendlessechoes.Perpetrator.Move.*;

public final class DramaClient {
    private static int activeId=-1;
    private static Object dimension;
    static void reset(){activeId=-1;dimension=null;}
    static void sceneId(int id){activeId=id;dimension=Minecraft.getInstance().level;}
    static void tick(Minecraft mc){if(mc.level!=dimension||mc.player==null||!mc.player.isAlive())reset();}
    private static Perpetrator active(){
        var mc=Minecraft.getInstance();if(mc.level==null||mc.player==null||!mc.player.isAlive()||dimension!=mc.level||activeId<0)return null;
        return mc.level.getEntity(activeId) instanceof Perpetrator b&&b.throwTargetId()==mc.player.getId()&&(b.move()==ENDING||b.move()==DEVOUR)?b:null;
    }
    static float ending(float partial){var b=active();return b!=null&&b.move()==ENDING?b.poseTime(partial):-1;}
    public record Shot(Vec3 eye,Vec3 focus,boolean side,float roll){}
    public static Shot camera(Entity e,float partial){
        if(e!=Minecraft.getInstance().player||!e.isAlive())return null;
        var b=active();if(b==null)return null;
        float t=b.poseTime(partial);var at=b.getPosition(partial);var player=e.getPosition(partial);
        var front=Vec3.directionFromRotation(0,b.getYRot());var side=front.yRot(Mth.HALF_PI);
        if(b.move()==DEVOUR){
            var focus=at.lerp(player,.56).add(0,2.24,0);
            return new Shot(focus.add(side.yRot(phase(t,0,190)*.42f).scale(8)).add(0,2-.75*phase(t,153,201),0),focus,true,0);
        }
        float yaw=b.getYRot()*Mth.DEG_TO_RAD;
        // Server teleports advance in whole ticks; the stunt double moves continuously.
        Vec3 base=new Vec3(0,0,distance(t));
        float prone=prone(t),lean=pin(t),kneel=charge(t),lying=down(t)*(1-sit(t)),hurt=slump(t);
        float tremor=shake(t),walk=window(t,332,348,381,394),rise=window(t,1108,1128,1143,1159);
        float rolling=window(t,680,705,716,748);
        int hand=Minecraft.getInstance().player.getMainArm()==HumanoidArm.RIGHT?1:-1;
        // Follow the same shoulders as the on-screen double. When lying down,
        // move towards the head, not through the chest as the torso rolls over.
        Vec3 eye=GripLayer.shoulders(t,base).add(.05*Math.sin(t*.18)*walk+.039*tremor*Math.sin(3*t),
            .27+.041*walk*Math.cos(t*.34)+.045*hurt-.04*lying-.035*rise,
            -.065+.30*lying-.09*rise);
        float roll=-4*kneel+4*lean+6*hurt+14*rolling+5*tremor*Mth.sin(2.6f*t)-6*rise;
        Vec3 focus=new Vec3(0,1.36,0);
        focus=focus.lerp(base.add(hand*.15,.50,-.72),window(t,3,23,28,42));
        focus=focus.lerp(new Vec3(-.16,1.34,.37),window(t,46,58,65,76));
        focus=focus.lerp(heart(t),phase(t,65,82));
        focus=focus.lerp(GripLayer.wrist(t,base,true,hand),.63*window(t,228,261,323,346));
        focus=focus.lerp(new Vec3(-.52,.27,.14),window(t,385,400,422,432));
        focus=focus.lerp(base.add(0,1.05,-.34),window(t,431,451,476,505));
        focus=focus.lerp(new Vec3(0,1.62-1.27*prone,advance(t)-.29*prone+.37*bend(t)),phase(t,475,504));
        focus=focus.lerp(new Vec3(-.29,1.42,advance(t)+.44),window(t,644,660,671,681));
        focus=focus.lerp(base.add(.12,.043,-.66),window(t,679,703,718,746));
        focus=focus.lerp(new Vec3(0,5.55,1.66),window(t,810,836,843,861));
        focus=focus.lerp(base.add(-.02,.255,-.42),window(t,883,901,906,920));
        focus=focus.lerp(GripLayer.wrist(t,base,true,hand),window(t,906,923,928,936)*.64);
        boolean wide=t>=WIDE&&t<RETURN;
        if(wide){
            float pull=phase(t,WIDE,945),close=phase(t,980,RETURN);
            var center=new Vec3(0,.89,1.84);
            var crane=new Vec3(1.1+6.4*pull,1.17+1.47*pull,3.4+2.2*pull);
            float open=phase(t,WIDE,940);
            eye=eye.lerp(crane,open*(1-close));
            focus=focus.lerp(center,open).lerp(new Vec3(0,.26,1.68),phase(t,960,995));
            roll=Mth.lerp(open*(1-close),roll,-7*(1-pull));
        }else if(t>=RETURN){
            focus=new Vec3(0,.26,1.68);
            for(int k:new int[]{-1,1})focus=focus.lerp(GripLayer.wrist(t,base,k==hand,k),check(t,k<0));
            focus=focus.lerp(base.add(hand*.26,.09,-.52),rise);
            focus=focus.lerp(base.add(0,1.61,-2),phase(t,1138,END));
        }
        return new Shot(at.add(eye.yRot(-yaw)),at.add(focus.yRot(-yaw)),wide,roll);
    }
    static void hand(RenderHandEvent event){
        var p=Minecraft.getInstance().player;if(p==null)return;
        if(ending(0)>=0){event.setCanceled(true);return;}
        if(!event.getItemStack().is(GeneratedMod.TANG_DAO.get()))return;
        var effect=skill(p);if(effect==null)return;
        if(effect.kind()==InkEcho.OUT||effect.kind()==InkEcho.BACK){event.setCanceled(true);return;}
        float arc=Mth.sin((effect.age()+event.getPartialTick())*(effect.kind()==InkEcho.STEP?.32f:1.56f));
        var stack=event.getPoseStack();stack.translate(-.32*arc,.12*arc,0);stack.mulPose(Axis.ZP.rotationDegrees(52*arc));
    }
    public static boolean hideProp(LivingEntity p,net.minecraft.world.item.ItemStack stack,HumanoidArm side){
        if(!(p instanceof Player)||stack.isEmpty())return false;
        if(p==Minecraft.getInstance().player&&ending(0)>=0)return true;
        if(!stack.is(GeneratedMod.TANG_DAO.get()))return false;
        var fx=skill(p);return fx!=null&&(fx.kind()==InkEcho.OUT||fx.kind()==InkEcho.BACK);
    }
    private static InkEcho skill(Entity p){
        var list=p.level().getEntitiesOfClass(InkEcho.class,p.getBoundingBox().inflate(24),x->x.owner()==p.getId()&&(x.kind()==InkEcho.BLOOM||x.kind()==InkEcho.STEP||x.kind()==InkEcho.OUT||x.kind()==InkEcho.BACK));
        return list.isEmpty()?null:list.getFirst();
    }
    public static boolean pose(LivingEntity p,PlayerModel<?> m,float partial){
        if(!(p instanceof Player))return false;
        var b=p==Minecraft.getInstance().player?active():null;
        if(b!=null&&b.move()==DEVOUR){m.head.yRot=0;m.head.xRot=.12f;m.rightArm.zRot=.83f;m.leftArm.zRot=-.83f;}
        else{
            if(!p.getMainHandItem().is(GeneratedMod.TANG_DAO.get()))return false;
            var fx=skill(p);if(fx==null)return false;
            float swing=Mth.sin((fx.age()+partial)*(fx.kind()==InkEcho.BLOOM?1.55f:.32f));
            m.rightArm.xRot=-1.44f-swing*.72f;m.rightArm.zRot=.54f+swing*.62f;m.body.yRot=swing*.61f;
        }
        m.hat.copyFrom(m.head);m.jacket.copyFrom(m.body);m.leftSleeve.copyFrom(m.leftArm);m.rightSleeve.copyFrom(m.rightArm);m.leftPants.copyFrom(m.leftLeg);m.rightPants.copyFrom(m.rightLeg);return true;
    }
    static void hud(GuiGraphics gui,float pt){
        float t=ending(pt);if(t<0)return;
        int h=gui.guiHeight(),w=gui.guiWidth();
        float scale=Minecraft.getInstance().options.screenEffectScale().get().floatValue();
        float blood=window(t,430,432,1002,1157)*scale;
        if(blood>0)for(int i=0;i<12;i++){
            int edge=(int)(h*(.19-i*.015));int color=EchoMesh.alpha(0x810813,.074f*blood);
            gui.fill(0,0,w,edge,color);gui.fill(0,h-edge,w,h,color);gui.fill(0,0,edge,h,color);gui.fill(w-edge,0,w,h,color);
        }
        float blink=window(t,795,801,804,811)+window(t,875,882,886,893)+.64f*window(t,706,712,714,725);
        int lid=(int)(h*(.054*window(t,0,18,1138,END)+.51*blink));
        gui.fill(0,0,w,lid,0xff09060c);gui.fill(0,h-lid,w,h,0xff09060c);
    }
}
