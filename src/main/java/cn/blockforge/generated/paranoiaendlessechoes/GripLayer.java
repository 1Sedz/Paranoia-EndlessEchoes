package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.phys.Vec3;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import static cn.blockforge.generated.paranoiaendlessechoes.Coda.*;
import static cn.blockforge.generated.paranoiaendlessechoes.EntranceScene.phase;

/** World-space stunt double. Hand, sleeve, prop and lens share the same contact points. */
final class GripLayer {
    private static final int LIGHT=LightTexture.FULL_BRIGHT, NO=OverlayTexture.NO_OVERLAY;
    private static final Vec3 UP=new Vec3(0,1,0);
    static Vec3 wrist(float t,Vec3 base,boolean main,int sign){
        float kneel=charge(t),guard=window(t,44,61,64,78),thrust=window(t,69,85,258,287);
        float wipe=window(t,279,296,317,334),stroke=phase(t,295,319);
        float reach=window(t,891,925,940,987),check=check(t,sign<0),push=window(t,1102,1122,1133,1157);
        double h=1.06-.42*kneel-.07*steps(t)/3-.69*down(t)+.16*sit(t)-.44*slump(t);
        var hand=base.add(sign*(.37-.18*kneel),h,-.38-.12*kneel);
        if(main){
            hand=hand.lerp(base.add(-sign*.13,1.38,-.56),guard);
            double angle=prone(t)*Math.PI*.5;
            var hold=heart(t).add(.095*sign,.43*Math.sin(angle)+.025*breath(t),.43*Math.cos(angle)+.18*prone(t));
            hand=hand.lerp(hold,thrust).lerp(base.add(sign*(.05+.39*stroke),1.28,-.54),wipe);
            hand=hand.lerp(base.add(sign*.09,.79,-.48),reach);
        }else{
            hand=hand.lerp(base.add(sign*.31,.19,-.52),kneel);
            hand=hand.lerp(base.add(sign*.37,.32,-.81),pin(t));
            hand=hand.lerp(base.add(sign*.08,1.27,-.59),wipe);
            hand=hand.lerp(base.add(sign*.19,1.02,-.25),window(t,445,467,481,510));
        }
        hand=hand.lerp(base.add(sign*.49,.115,-.56),window(t,681,711,1009,1040)*(main?1-reach:1));
        hand=hand.lerp(base.add(sign*.14,.88,-.49),check);
        return hand.lerp(base.add(sign*.43,.13,-.26),push);
    }
    static Vec3 shoulders(float t,Vec3 base){
        double y=1.37-.57*charge(t)-.48*pin(t)-.29*slump(t)-1.13*down(t)+.62*sit(t)+.026*breath(t);
        return base.add(0,y,-.13*charge(t)-.41*pin(t)+.14*down(t)-.16*slump(t));
    }
    // Use the actual (possibly wall-clipped) camera. Bound each skin section
    // separately so an obstructing upper arm never hides the hand as well.
    private static boolean clear(Vec3 lens,Vec3 a,Vec3 b,double radius){
        var axis=b.subtract(a);
        double u=Math.clamp(lens.subtract(a).dot(axis)/Math.max(1e-8,axis.lengthSqr()),0,1);
        return lens.distanceToSqr(a.add(axis.scale(u)))>radius*radius;
    }
    static void draw(DramaVisual g,AbstractClientPlayer player,float t,Vec3 base,Vec3 lens){
        boolean wide=t>=WIDE&&t<RETURN;
        if(player!=Minecraft.getInstance().player)return;
        int primary=player.getMainArm()==HumanoidArm.RIGHT?1:-1;
        float prone=down(t),crouch=charge(t),pin=pin(t);
        var shoulder=shoulders(t,base);
        var hip=base.add(0,.78-.39*crouch-.35*pin-.56*prone,-.45*prone);
        var out=g.buffers.getBuffer(RenderType.entityCutoutNoCull(player.getSkin().texture()));
        boolean slim=player.getSkin().model()==net.minecraft.client.resources.PlayerSkin.Model.SLIM;
        int width=slim?3:4;
        boolean outside=wide && clear(lens,shoulder,hip,.46);
        boolean inspectWound=t>425 && t<675 && clear(lens,shoulder,hip,.28);
        if(outside||inspectWound){
            piece(g.s,out,shoulder,hip,8,4,16,20,12,0);
            piece(g.s,out,shoulder,hip,8,4,16,36,12,.23f);
        }
        var crown=shoulder.add(0,.035,.4);
        if(outside && clear(lens,crown,shoulder,.53))piece(g.s,out,crown,shoulder.add(0,0,-.06),8,8,0,8,8,0);
        for(int sign:new int[]{-1,1}){
            boolean main=sign==primary,right=sign==1;
            var hand=wrist(t,base,main,sign);var pivot=shoulder.add(sign*.31,0,0);
            var elbow=joint(pivot,hand,new Vec3(.62*sign,-1,.1),.365);
            boolean upper=clear(lens,pivot,elbow,.30),lower=clear(lens,elbow,hand,.30);
            for(int layer=0;layer<2;layer++){
                int u=right?40:layer==0?32:48,v=right?20+layer*16:52;
                if(upper)piece(g.s,out,pivot,elbow,width,4,u,v,6,layer*.23f);
                if(lower)piece(g.s,out,elbow,hand,width,4,u,v+6,6,layer*.23f);
            }
            if(outside||crouch>0||pin>0||sit(t)>.5f){
                var thigh=hip.add(.126*sign,0,0);
                var foot=base.add(sign*.16,.10,-1.23*prone+(right?.41:-.39)*crouch+.27*pin);
                var knee=joint(thigh,foot,new Vec3(.19*sign,.43,-1),.39);
                if(right)knee=knee.lerp(base.add(.14,.119,.01),crouch);
                int u=right?0:16,v=right?20:52;
                if(clear(lens,thigh,knee,.30))piece(g.s,out,thigh,knee,4,4,u,v,6,0);
                if(clear(lens,knee,foot,.30))piece(g.s,out,knee,foot,4,4,u,v+6,6,0);
            }
        }
        if(t>=DROP||player.getMainHandItem().isEmpty())return;
        var h=wrist(t,base,true,primary);
        var dir=new Vec3(primary*.29,.78,-.52).lerp(new Vec3(primary*.88,.39,-.15),window(t,45,61,64,77));
        dir=dir.lerp(heart(t).subtract(h).normalize(),window(t,66,81,261,282));
        dir=dir.lerp(new Vec3(-primary,.04,-.17),window(t,274,294,316,333));
        dir=dir.lerp(new Vec3(.32*primary,-.7,-.43),phase(t,335,374));
        g.s.pushPose();g.s.translate(h.x,h.y,h.z);
        g.s.mulPose(new Quaternionf().rotationTo(new Vector3f(1,1,0).normalize(),dir.normalize().toVector3f()));
        g.s.mulPose(new Quaternionf().rotationAxis(.51f,.7071f,.7071f,0));
        g.s.scale(1.13f,1.13f,1.13f);g.s.translate(.29,.29,0);
        Minecraft.getInstance().getItemRenderer().renderStatic(player.getMainHandItem(),ItemDisplayContext.NONE,LIGHT,NO,g.s,g.buffers,player.level(),player.getId());
        g.s.popPose();
    }
    private static Vec3 joint(Vec3 a,Vec3 b,Vec3 pole,double length){
        var axis=b.subtract(a).normalize();var offset=pole.subtract(axis.scale(pole.dot(axis))).normalize();
        return a.lerp(b,.5).add(offset.scale(Math.sqrt(Math.max(.002,length*length-a.distanceToSqr(b)*.25))));
    }
    private static void piece(PoseStack s,com.mojang.blaze3d.vertex.VertexConsumer out,Vec3 a,Vec3 b,int w,int d,int u,int v,int height,float padding){
        var delta=b.subtract(a);if(delta.lengthSqr()<.00001)return;
        s.pushPose();s.translate(a.x,a.y,a.z);
        s.mulPose(Axis.YP.rotation((float)Math.atan2(delta.x,delta.z)));
        s.mulPose(Axis.XP.rotation((float)Math.atan2(delta.horizontalDistance(),delta.y)));
        s.scale(1,(float)(delta.length()+.042)*16/height,1);
        SceneRig.skin(s,out,-w*.5f,-.26f,-d*.5f,w,height,d,u,v-d,padding,0,LIGHT,NO,0xffffffff);
        s.popPose();
    }
}
