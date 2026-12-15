package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.*;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import static cn.blockforge.generated.paranoiaendlessechoes.EntranceScene.phase;
import static cn.blockforge.generated.paranoiaendlessechoes.Perpetrator.Move.*;

/** Local coordinates: +Z faces the challenger, +X is the caster's left. */
final class DramaVisual {
    static final int BLACK=0xff0b0611, GOLD=0xffffcd56, RED=0xffa60d26;
    static final Vec3 UP=new Vec3(0,1,0);
    final PoseStack s; final MultiBufferSource buffers;
    DramaVisual(PoseStack s,MultiBufferSource buffers){this.s=s;this.buffers=buffers;}
    VertexConsumer vertices(){return buffers.getBuffer(RenderType.entityTranslucent(EchoMesh.COLOR));}
    void box(double x,double y,double z,double a,double b,double c,int color){
        EchoMesh.box(vertices(),s.last(),(float)(x-a),(float)(y-b),(float)(z-c),(float)(x+a),(float)(y+b),(float)(z+c),color);
    }
    void dot(Vec3 p,double r,int color){box(p.x,p.y,p.z,r,r,r,color);}
    static Vec3 radial(double angle,double radius,double y){return new Vec3(Math.sin(angle)*radius,y,Math.cos(angle)*radius);}
    void line(Vec3 a,Vec3 b,double width,int color){
        Vec3 d=b.subtract(a);double n=d.length();if(n<.0001||width<.0001)return;
        s.pushPose();s.translate(a.x,a.y,a.z);s.mulPose(Axis.YP.rotation((float)Math.atan2(d.x,d.z)));
        s.mulPose(Axis.XP.rotation((float)-Math.atan2(d.y,d.horizontalDistance())));
        box(0,0,n*.5,width,width,n*.5+width*.2,color);s.popPose();
    }
    void wing(Vec3 a,double time,double r,int color){
        for(int k:new int[]{-1,1}){
            var end=a.add(k*r*(.7+.3*Math.cos(time*1.18)),r*.8*Math.sin(time*1.18),r*.33);
            line(a,end,r*.24,color);line(a,end.add(0,-r*.49,-r*.55),r*.17,color);
        }
    }
    static float pulse(float t,float a,float b,float c,float d){return phase(t,a,b)*(1-phase(t,c,d));}
    static float kneel(Perpetrator b,float t){return b.move()==SEVER?pulse(t,1,12,52,75):b.move()==BLIND?pulse(t,74,102,302,326):0;}
    static void transform(Perpetrator b,float t,PoseStack s){
        s.translate(0,-.48*kneel(b,t),0);
        if(b.move()==FINALE){s.mulPose(Axis.YP.rotationDegrees(-b.getYRot()));s.translate(0,0,.45*(1-phase(t,283,310)));s.mulPose(Axis.YP.rotationDegrees(b.getYRot()));}
        if(b.move()==ENDING){
            float fall=Coda.prone(t),step=Coda.advance(t),lean=Coda.bend(t);
            float strain=pulse(t,546,562,568,593),pin=phase(t,939,953),brace=Coda.brace(t),seat=Coda.seated(t);
            s.mulPose(Axis.YP.rotationDegrees(-b.getYRot()));
            // Pivot around the hips, keeping the seated pelvis low while the shoulders rise.
            double tilt=fall*Math.PI/2;
            s.translate(-.115*brace,.75*Math.cos(tilt)+.255*fall-.55*seat-.19*lean,step+1.30*fall-.75*Math.sin(tilt)+.1*seat);
            s.mulPose(Axis.XP.rotationDegrees(-90*fall+37*strain+19*lean-8*pin));
            s.mulPose(Axis.ZP.rotationDegrees(14*brace+6*pin));
            s.mulPose(Axis.YP.rotationDegrees(56*brace+12*seat));s.translate(0,-.75,0);
            s.mulPose(Axis.YP.rotationDegrees(b.getYRot()));
        }
        if(b.move()==DEVOUR){float k=phase(t,131,144);s.translate(-Mth.sin(b.getYRot()*Mth.DEG_TO_RAD)*k*.48,0,Mth.cos(b.getYRot()*Mth.DEG_TO_RAD)*k*.48);}
    }
    static void pose(Perpetrator b,float t,PlayerModel<Perpetrator> m){
        float down=kneel(b,t);m.head.yRot=0;
        m.rightLeg.xRot=1.23f*down;m.leftLeg.xRot=-1.03f*down;
        m.body.xRot=.34f*down;m.head.xRot=.64f*down;
        switch(b.move()){
            case SEVER -> {
                m.rightArm.visible=m.rightSleeve.visible=t>=97;
                float bend=pulse(t,38,53,54,73),join=pulse(t,71,97,107,129);
                m.body.zRot=.41f*bend;m.body.yRot=.58f*bend;m.body.xRot+=.49f*bend;
                m.leftArm.xRot=-1.24f+.86f*bend-.73f*join;
                m.leftArm.yRot=.19f+1.16f*bend+.96f*join;m.leftArm.zRot=-.19f+.28f*join;
                m.head.xRot+=.39f*bend-.5f*pulse(t,28,40,42,60)+.37f*pulse(t,65,75,95,118);
                m.head.yRot=.5f*pulse(t,40,52,95,113);m.rightArm.xRot=-1.16f+.76f*phase(t,100,130);
            }
            case BLIND -> {
                float recoil=pulse(t,0,5,13,25),raise=pulse(t,23,41,72,91),wipe=pulse(t,38,49,55,63),stab=pulse(t,64,70,74,89);
                m.rightArm.xRot=-.38f-1.04f*raise-.61f*stab;m.rightArm.yRot=.17f*raise-.52f*stab;
                m.leftArm.xRot=-.26f-1.63f*wipe-.69f*pulse(t,81,100,303,326);
                m.leftArm.yRot=wipe*(1.16f-1.13f*phase(t,44,58));
                m.head.xRot-=.23f*recoil;m.body.xRot-=.52f*recoil;
                // Brace the trunk until the blade is clear; the drive belongs to the arm alone.
                m.body.xRot*=phase(t,83,102)+(1-phase(t,52,62));
                m.body.yRot=.22f*wipe-.29f*recoil;m.head.yRot=.28f*wipe;
                float settle=kneel(b,t);m.body.xRot+=.027f*settle*phase(t,98,118)*Mth.sin(t*.19f);m.rightArm.zRot=.17f+.46f*settle;
                float aim=pulse(t,49,62,76,91),drive=pulse(t,66,70,75,85);
                m.head.xRot=Mth.lerp(aim,m.head.xRot,-.08f*drive);
                m.rightArm.xRot=Mth.lerp(aim,m.rightArm.xRot,-1.98f+.27f*drive);
                m.rightArm.yRot=Mth.lerp(aim,m.rightArm.yRot,-.66f-.12f*drive);
                m.rightArm.zRot*=1-aim;
            }
            case DEVOUR -> {
                float rise=phase(t,124,143);m.body.xRot=.39f*pulse(t,7,15,111,138);
                m.rightArm.xRot=-.96f-1.6f*pulse(t,0,7,8,13)-.68f*rise;
                m.head.xRot=-.7f*pulse(t,32,65,116,136);m.leftLeg.xRot=-.78f*pulse(t,128,135,136,146);
                m.leftArm.zRot=-.85f*rise;
            }
            case ENDING -> {
                float cut=pulse(t,28,51,58,68),parry=pulse(t,57,69,79,118),fall=Coda.prone(t);
                float walk=pulse(t,588,601,644,657)*Mth.sin((t-588)*.145f),lean=Coda.bend(t);
                float prop=pulse(t,507,532,552,589),draw=pulse(t,642,662,672,696),recall=phase(t,886,908);
                float twitch=Coda.twitch(t),shock=pulse(t,80,87,92,124),pinned=phase(t,939,951);
                m.rightArm.xRot=-.43f-1.78f*cut+.56f*parry+.43f*fall+.93f*prop-.28f*twitch-1.1f*draw-1.82f*lean+1.43f*recall+.25f*walk;
                m.rightArm.zRot=.14f+1.22f*parry+.81f*fall+.23f*twitch-.31f*prop+.58f*lean-.85f*recall;
                m.rightArm.yRot=-.33f*cut-.66f*recall+.29f*draw;
                m.leftArm.xRot=-.23f-.28f*walk+.22f*fall-1.01f*shock-.63f*prop-.36f*lean;
                m.leftArm.zRot=-.12f-.72f*fall-.46f*pinned;
                m.leftLeg.xRot=.57f*walk-1.26f*prop-.44f*lean-.74f*pulse(t,88,115,133,159);
                m.rightLeg.xRot=-.57f*walk+.28f*prop+.23f*lean-.47f*pulse(t,88,119,126,161);
                m.head.xRot=.32f*fall-.35f*shock+.44f*prop+.66f*lean-.57f*pinned+.035f*Mth.sin(t*.21f);
                m.head.yRot=.35f*fall-.32f*prop-.32f*parry;
                m.body.yRot=.35f*cut-.69f*parry-.28f*draw+.22f*recall;
                m.body.xRot=.19f*shock+.19f*prop;
                float guard=pulse(t,1,14,28,47),brace=Coda.brace(t),seat=Coda.seated(t);
                m.head.xRot+=.14f*guard+.2f*brace;m.body.yRot+=.39f*guard;
                m.rightArm.xRot-=.76f*guard;m.rightArm.yRot-=.36f*guard;
                m.leftArm.xRot-=1.03f*guard;m.leftArm.yRot+=.61f*guard;
                m.leftLeg.xRot-=.3f*guard;m.rightLeg.xRot+=.24f*guard;
                m.rightArm.xRot=Mth.lerp(brace,m.rightArm.xRot,.24f-.3f*seat);
                m.rightArm.zRot=Mth.lerp(brace,m.rightArm.zRot,.37f);
                m.leftArm.xRot-=.72f*seat;m.leftArm.yRot+=.5f*seat;
                m.leftLeg.xRot-=.47f*seat;m.rightLeg.xRot-=1.62f*seat;
                m.rightLeg.zRot+=.42f*seat;m.leftLeg.zRot-=.27f*seat;
            }
            default -> {}
        }
    }
    static boolean blade(Perpetrator b,float t,PoseStack s,MultiBufferSource buffers,Vector3f right,Vector3f left){
        Vector3f axis=new Vector3f(0,1,0);Vector3f grip=right;
        switch(b.move()){
            case SEVER -> {if(t>125)return false;grip=new Vector3f(.24f,.48f,-.56f).lerp(right,phase(t,102,123));axis.lerp(new Vector3f(.1f,.2f,-1),phase(t,103,124));}
            case BLIND -> {
                axis.set(PerpetratorRenderer.recoilBlade(t)).lerp(new Vector3f(.91f,-.36f,0),phase(t,17,36))
                    .lerp(new Vector3f(left).sub(right).normalize(),pulse(t,38,46,55,63));
                float ready=pulse(t,51,62,77,90),drive=pulse(t,66,70,75,85);
                // During the reverse grip the hand slides along the flat. Aim at the eye
                // throughout the pause; shifting the aim point past the hand flips the sprite.
                var eye=new Vector3f(.123f,-.156f,-.284f).rotateX(-.08f*drive);
                var towards=new Vector3f(eye).sub(right);
                float reach=towards.length();
                if(reach>.001f)axis.lerp(towards.div(reach),ready);
                axis.lerp(new Vector3f(0,1,0),phase(t,90,99)).normalize();
                float tip=Math.max(.055f,reach-.115f+.18f*drive);
                grip=new Vector3f(right).fma((tip-1.1988f)*ready,axis);
            }
            case DEVOUR -> {float bury=pulse(t,7,13,119,139);grip.lerp(new Vector3f(-.22f,.61f,-.52f),bury);axis.set(0,-1,0).lerp(new Vector3f(0,1,.04f),phase(t,6,12)).lerp(new Vector3f(.05f,-.05f,-1),phase(t,127,149));}
            case ENDING -> {
                if(t>73&&t<692)return false;
                if(t<74)axis.set(-.25f,.37f,-1).lerp(new Vector3f(.2f,-1,-.4f),phase(t,25,49))
                    .lerp(new Vector3f(.76f,.07f,-.67f),phase(t,49,61)).lerp(new Vector3f(-1,-.29f,.18f),phase(t,61,73));
                else{
                    var neck=new Vector3f(0,1.43f,-1.03f);
                    axis.set(-.29f,.17f,-1).lerp(new Vector3f(.76f,-.74f,-.13f),phase(t,699,735))
                        .lerp(neck.sub(right).normalize(),phase(t,884,906));
                }
            }
            default -> {return false;}
        }
        PerpetratorRenderer.renderBlade(s,buffers,grip,axis,t,0);return true;
    }
    static void eyes(Perpetrator b,PlayerModel<Perpetrator> model,PoseStack s,MultiBufferSource buffers,float clock,int light){
        int state=b.eyes();if(state>=103)return;
        s.pushPose();model.head.translateAndRotate(s);
        var ink=buffers.getBuffer(RenderType.entityCutoutNoCull(EchoMesh.COLOR));
        float heal=phase(state,3,103);
        for(int side=-1;side<=1;side+=2){
            if(side>0&&state==1)continue;
            float x=.123f*side;
            stain(ink,s,x,-.21f,.081f,.14f*(1-heal),light,BLACK);
            for(int i=0;i<3;i++){
                float h=(.073f+.018f*i+.048f*Mth.sin(clock*.24f+i*1.53f))*(1-heal);
                stain(ink,s,x-.042f+i*.041f,-.086f-.14f*heal,.013f,h,light,0xff280b19);
            }
        }
        s.popPose();
    }
    private static void stain(VertexConsumer out,PoseStack s,float x,float y,float width,float h,int light,int color){
        if(h<.001f)return;
        float z=color==BLACK?-.293f:-.295f;
        for(int i=0;i<4;i++)out.addVertex(s.last(),x+(i<2?-width:width),y+(i==0||i==3?0:h),z)
            .setColor(color).setUv(.5f,.5f).setOverlay(net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY)
            .setLight(light).setNormal(s.last(),0,0,-1);
    }
    static boolean scene(Perpetrator b,float t,float partial,PoseStack s,MultiBufferSource buffers,PlayerModel<Perpetrator> prop){
        s.pushPose();s.mulPose(Axis.YP.rotationDegrees(-b.getYRot()));
        var player=b.level().getEntity(b.throwTargetId());
        Vec3 target=player==null?new Vec3(0,0,5):player.getPosition(partial).subtract(b.getPosition(partial)).yRot(b.getYRot()*Mth.DEG_TO_RAD);
        var g=new DramaVisual(s,buffers);boolean hide=false;
        switch(b.move()){
            case SEVER -> g.sever(t,b,buffers,prop);
            case BLIND -> g.shadowPrelude(t,b,buffers);
            case DEVOUR -> {g.devour(t,target);hide=t>=65&&t<126;}
            case FINALE -> {g.melt(t,b,buffers,prop);hide=t<278;}
            case ENDING -> {
                target=new Vec3(0,0,Coda.distance(t));
                if(player instanceof net.minecraft.client.player.AbstractClientPlayer p){
                    var lens=net.minecraft.client.Minecraft.getInstance().gameRenderer.getMainCamera().getPosition()
                        .subtract(b.getPosition(partial)).yRot(b.getYRot()*Mth.DEG_TO_RAD);
                    GripLayer.draw(g,p,t,target,lens);
                }
                CodaVisual.draw(g,t,target);hide=t>=954;
            }
            case RELIC -> {g.relic(b.tickCount+partial,b.moveAge()>0?t:b.tickCount+partial);hide=true;}
            default -> {}
        }
        s.popPose();return hide;
    }
    private void fountain(float t,Vec3 origin,int color,boolean pull){
        for(int i=0;i<54;i++){
            double f=(t+i*4.31)%26/26.;if(pull)f=1-f;
            var at=origin.add(radial(i*2.4,f*(.36+i%5*.15),f*.65-2.3*f*f));
            if(at.y<.02)continue;
            if((pull||color==GOLD)&&i%4==0)wing(at,t+i,.057,GOLD);else dot(at,.015+.023*f,i%3==0?BLACK:color);
        }
    }
    private void sever(float t,Perpetrator b,MultiBufferSource buffers,PlayerModel<Perpetrator> prop){
        Vec3 wound=new Vec3(-.32,1.36-.48*kneel(b,t),.02);
        if(t<131)fountain(t,wound,RED,t>94);
        if(t<34)fountain(t,new Vec3(-.12,1.61-.48*kneel(b,t),.28),RED,false);
        if(t>=97)return;
        float drop=phase(t,0,15),lift=phase(t,51,74),join=phase(t,78,97);
        var arm=wound.lerp(new Vec3(-.64,.115,.52),drop).lerp(new Vec3(.08,1.4,.54),lift).lerp(wound,join);
        s.pushPose();s.translate(arm.x,arm.y,arm.z);s.mulPose(Axis.ZP.rotation((1-join)*drop*(1.56f+.17f*Mth.sin(t*.23f))));
        s.scale(-1,-1,1);s.translate(.3125,-.125,0);
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(GeneratedMod.id("textures/entity/perpetrator.png")));
        prop.rightArm.render(s,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);prop.rightSleeve.render(s,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY);s.popPose();
    }
    private void shadowPrelude(float t,Perpetrator b,MultiBufferSource buffers){
        if(t>=70&&t<109)fountain(t-70,new Vec3(.12,1.62-.48*kneel(b,t),.27),RED,false);
        for(int i=0;i<20;i++){
            float f=phase(t,72+i*.8f,Perpetrator.SHADOW_RISE+i*.2f);
            float alpha=pulse(t,70+i*.8f,78+i*.8f,108+i*.2f,115+i*.2f);
            if(alpha<=0)continue;
            Vec3 at=new Vec3(.12,1.34,.27).lerp(InkEcho.fanOffset(0,i%4).add(0,.04,0),f)
                .add(.2*Math.sin(i+t*.16),Math.sin(f*Math.PI)*(.65+i%5*.15),.22*Math.cos(i+t*.14));
            s.pushPose();s.translate(at.x,at.y,at.z);s.mulPose(Axis.YP.rotation(i*2.4f+t*.08f));s.scale(.28f,.28f,.28f);
            ButterflyRenderer.goldWings(s,buffers,t+i,alpha);s.popPose();
        }
        for(int k=0;k<4;k++){
            float wave=pulse(t,98,124,153+k*38,160+k*38);if(wave<=0)continue;
            Vec3 at=InkEcho.fanOffset(0,k).add(0,.014,0);
            for(int j=0;j<18;j++)line(at.add(radial(j*.349,.42,.008)),at.add(radial((j+1)*.349,.42,.008)),.016*wave,j%3==0?GOLD:BLACK);
        }
    }
    private void melt(float t,Perpetrator b,MultiBufferSource buffers,PlayerModel<Perpetrator> prop){
        if(t<111)SceneRig.collapse(s,buffers,prop,t);
        float pool=pulse(t,6,80,114,159);
        if(pool>0)for(int i=0;i<48;i++){
            double a=i*Math.PI/24, r=pool*(.91+.09*Math.sin(a*5+t*.064)+.06*Math.cos(3*a));
            Vec3 at=radial(a,r*.52,.012).add(0,0,.45);
            s.pushPose();s.translate(at.x,at.y,at.z);s.mulPose(Axis.YP.rotation((float)a));
            box(0,0,0,.11*pool,.012,r*.52,BLACK);s.popPose();
        }
        if(t<112||t>=278)return;
        float edge=24.3f-32.9f*phase(t,161,276);
        if(t>=161)SceneRig.assemble(s,buffers,prop,edge,t);
        // Land at the exact height that the slice will occupy on the arrival frame.
        for(int i=0;i<156;i++){
            float land=161+114*i/155f, start=land-38-i%12;
            if(t<start||t>=land+2)continue;
            float f=phase(t,start,land),fold=phase(t,land-5,land+2);
            double y=2.04*phase(land,161,276),angle=i*2.4+(t-land)*.095;
            double rx=y<.75?.24:y<1.5?.43:.261,rz=y<1.5?.144:.262;
            double dx=Math.sin(angle),dz=Math.cos(angle),r=1/Math.max(Math.abs(dx)/rx,Math.abs(dz)/rz);
            Vec3 at=radial(angle,(1-f)*(.61+i%7*.14)+r*f,.04+y*f+(.46+.11*(i%6))*Math.sin(Math.PI*f)).add(0,0,.45);
            float size=(.17f+.024f*(i%4))*(1-.87f*fold);
            s.pushPose();s.translate(at.x,at.y,at.z);s.mulPose(Axis.YP.rotation((float)angle));s.mulPose(Axis.XP.rotation(.38f+fold));
            s.scale(size,size,size);ButterflyRenderer.goldWings(s,buffers,t+i,phase(t,start,start+6)*(1-fold));s.popPose();
        }
    }
    private void devour(float t,Vec3 target){
        box(0,.013,.49,1.34,.018,.094,BLACK);
        double radius=4*phase(t,42,126);
        var center=new Vec3(0,6.3,0).lerp(target.add(0,1,0),phase(t,185,204));
        for(int i=0;i<84*phase(t,10,68);i++){
            double f=(t*.044+i*.216)%1;
            Vec3 pos=radial(i*2.4+t*.07,(1.42+.32*Math.sin(i))*(1-f),f*6.5);
            dot(pos,.133,BLACK);line(pos,pos.add(0,-.88,0),.088,0xb3171021);
            for(int side:new int[]{-1,1})line(pos.add(0,-.23,0),pos.add(.18*side,-.91,0),.041,0x9906030d);
        }
        if(radius>.05){
            for(int i=-16;i<=16;i++){
                double r=radius*Math.sqrt(1-i*i/272.);
                for(int j=0;j<14;j++){
                    double x=(j-6.5)/7.,z=r*Math.sqrt(1-x*x);
                    boolean mouth=t>122&&Math.abs(i)<4.5*(1-x*x)&&Math.abs(x)<.83;
                    box(center.x+x*r,center.y+radius*i/16.,center.z-(mouth?z*.34:0),r/13.8,radius/31.,mouth?z*.66:z,i%4==0?0xff130c1c:BLACK);
                }
            }
            if(t>122)for(int i=-6;i<=6;i++)for(int k:new int[]{-1,1}){
                double x=i*.44,y=k*(.96-i*i*.012);
                for(int j=0;j<5;j++)box(center.x+x,center.y+y-k*j*.117,center.z+Math.sqrt(16-x*x-y*y),.19-.034*j,.063,.18,0xffffe5ba);
            }
        }
        if(t>137)for(int side:new int[]{-1,1}){
            Vec3 last=new Vec3(0,1,.8);float grow=phase(t,137,169);
            for(int i=1;i<=38;i++){
                double u=i/38.*grow;
                Vec3 p=last;
                if(u<.74)p=new Vec3(0,1,.8).lerp(target.add(side*.41,.55,0),u/.74).add(Math.sin(u*12)*side,.39*Math.sin(u*16),0);
                else p=target.add(radial((u-.74)*35+(side<0?Math.PI:0),.41,.55+(u-.74)*4.6));
                line(last,p,.096-i*.0013,BLACK);last=p;
            }
        }
    }
    static final float HALF=.14f;
    static float spin(float t){return t*.026f;}
    private static int relicTint(float light,float age,float radius){
        float beat=Coda.heartbeat(age-3*radius);
        light*=1-.085f*radius;
        return 0xff000000|Mth.color(light*(.92f+.08f*beat),light*(.57f+.24f*beat),light*(.51f+.19f*beat));
    }
    private void relic(float t,float age){
        float pulse=Coda.heartbeat(age);
        s.translate(0,Coda.hover(t),0);
        s.mulPose(Axis.YP.rotation(spin(t)));
        // A warm pulse travels from the centre to the edges without a block pattern.
        var out=buffers.getBuffer(RenderType.entitySolid(EchoMesh.COLOR));
        for(int i=0;i<6;i++){
            s.pushPose();
            if(i<4)s.mulPose(Axis.YP.rotationDegrees(i*90));
            else s.mulPose(Axis.XP.rotationDegrees(i==4?-90:90));
            float light=(i==4?1:i==5?.71f:i%2==0?.98f:.86f);
            for(int j=0;j<4;j++){
                float x=j==0||j==3?-HALF:HALF, y=j<2?-HALF:HALF;
                float X=-y,Y=x;
                for(int k=0;k<4;k++){
                    float r=k*.25f,R=r+.25f;
                    int inner=relicTint(light,age,r),outer=relicTint(light,age,R);
                    EchoMesh.vertex(out,s.last(),x*R,y*R,HALF,.5f,.5f,outer);
                    EchoMesh.vertex(out,s.last(),X*R,Y*R,HALF,.5f,.5f,outer);
                    EchoMesh.vertex(out,s.last(),X*r,Y*r,HALF,.5f,.5f,inner);
                    EchoMesh.vertex(out,s.last(),x*r,y*r,HALF,.5f,.5f,inner);
                }
            }
            s.popPose();
        }
        for(int i=0;i<4;i++){
            s.mulPose(Axis.YP.rotationDegrees(90));
            s.pushPose();s.translate(.004*pulse*Mth.sin(age*3),0,HALF+.002);
            float scale=HALF/.19f*(1+.11f*pulse);s.scale(scale,scale,.12f);
            line(new Vec3(-.042,.13,0),new Vec3(-.042,-.115,0),.011,GOLD);
            Vec3 last=new Vec3(-.042,.002,0);
            for(int j=1;j<=9;j++){
                double k=j/9.;var p=new Vec3(-.042+.105*Math.sin(k*Math.PI),.002-.117*k+.054*Math.sin(k*Math.PI),0);
                line(last,p,.012,GOLD);last=p;
            }
            s.popPose();
        }
    }
}
