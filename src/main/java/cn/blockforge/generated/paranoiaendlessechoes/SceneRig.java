package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import org.joml.Vector3f;

/** Six cross-sections along each limb, skinned around an elbow or knee. No extra runtime dependency. */
final class SceneRig {
    private SceneRig() {}
    static boolean articulated(Perpetrator boss) {
        return boss.intro() <= Perpetrator.INTRO_TICKS-EntranceScene.BREAK;
    }
    private record Limb(int u,int v,int ou,int ov,float x,boolean arm) {}
    private static final Limb[] LIMBS={new Limb(40,16,40,32,-.5f,true),new Limb(32,48,48,48,.5f,true),
        new Limb(0,16,0,32,0,false),new Limb(16,48,0,48,0,false)};
    static float bend(Perpetrator b,int joint,float t){
        boolean arm=joint<2,left=(joint&1)>0;
        if(b.intro()>0)return (arm?(left?-.37f:-.79f):.33f)*DramaVisual.pulse(t,EntranceScene.BREAK,EntranceScene.DRAW,EntranceScene.DRAW+3,EntranceScene.DURATION);
        return switch(b.move()){
            case SEVER -> arm?(left?-.87f:-.28f)*DramaVisual.pulse(t,18,49,97,130):(left?1.08f:1.55f)*DramaVisual.kneel(b,t);
            case DEVOUR -> arm?-.58f*DramaVisual.pulse(t,0,6,8,15):.51f*DramaVisual.pulse(t,120,134,140,152);
            case AIM,HIGH_AIM,BACK_AIM,GRID_WINDUP,READ_STANCE -> (arm?(left?-.42f:-.78f):left?1.02f:.61f)*EntranceScene.phase(t,0,9);
            case GRAB,BACK_GRAB -> arm?-.51f*(1-EntranceScene.phase(t,3,9)):left?.25f:1.49f*DramaVisual.pulse(t,17,23,24,Perpetrator.GRAB_KICK);
            case GUARD -> arm?(left?-.52f:-.73f):.27f;
            case WIPE -> arm?(left?-1.07f:-.5f)*DramaVisual.pulse(t,2,9,28,39):.18f;
            case LIFT,CHOP,WAVE,BLOSSOM -> arm?-.68f*(1-EntranceScene.phase(t,3,8))-.17f:.4f*DramaVisual.pulse(t,0,5,10,19);
            case SPIN,READ_LEAP,QUAKE_JUMP -> (arm?-.71f:1.25f)*DramaVisual.pulse(t,0,4,9,14);
            case QUAKE -> (arm?-.54f:left?.93f:.66f)*(1-EntranceScene.phase(t,35,57));
            case KNEEL,REARM -> (arm?-.46f:1.63f)*(b.move()==Perpetrator.Move.KNEEL?1:1-EntranceScene.phase(t,11,32));
            case STAGGER,FLY,RETREAT,BREAKOUT,RECOVER -> (arm?-.61f:.74f)*(1-EntranceScene.phase(t,8,22));
            case IDLE,WAIT -> arm?(left?-.12f:-.28f):0;
            case FAN, CAST -> (arm?-1.26f:1.72f)*DramaVisual.pulse(t,0,3,7,11);
            case BLIND -> arm? left?-.96f*DramaVisual.pulse(t,16,34,56,94):-.66f*DramaVisual.pulse(t,16,34,49,62)-1.14f*DramaVisual.pulse(t,65,70,75,90):(left?1.35f:1.51f)*DramaVisual.kneel(b,t);
            case FINALE -> (arm?-.62f:1.1f)*DramaVisual.pulse(t,5,34,43,81);
            case ENDING -> arm ? -.73f*DramaVisual.pulse(t,21,43,55,72)-.24f*Coda.prone(t)
                -(left?.53f:.89f)*DramaVisual.pulse(t,498,525,543,567)-.31f*Coda.twitch(t)
                -.55f*DramaVisual.pulse(t,639,661,675,695)-.64f*Coda.bend(t)
                : (left?1.33f:1.05f)*DramaVisual.pulse(t,86,114,left?131:122,155)
                    +(left?1.42f:1.22f)*DramaVisual.pulse(t,514,544,564,594)+.51f*Coda.bend(t)
                    +.57f*DramaVisual.pulse(t,588,600,642,657)*Math.max(0,(left?1:-1)*net.minecraft.util.Mth.sin((t-588)*.145f));
            default -> 0;
        };
    }
    private static ModelPart joint(PlayerModel<?> m,int i){return switch(i){case 0->m.rightArm;case 1->m.leftArm;case 2->m.rightLeg;default->m.leftLeg;};}
    static Vector3f hand(PlayerModel<?> m,Perpetrator b,int i,float t){
        var p=new PoseStack();joint(m,i).translateAndRotate(p);
        var at=deform(LIMBS[i].x,9.28f,-.24f,bend(b,i,t));
        return p.last().pose().transformPosition(at.div(16));
    }
    static void draw(Perpetrator b,PlayerModel<?> m,PoseStack s,MultiBufferSource buffers,float t,int light,int overlay,int color){
        drawParts(b,m,s,buffers.getBuffer(RenderType.entityCutoutNoCull(PerpetratorRenderer.sceneSkin(b))),t,light,overlay,color);
    }
    static void drawParts(Perpetrator b,PlayerModel<?> m,PoseStack s,VertexConsumer out,float t,int light,int overlay,int color){
        for(int i=0;i<4;i++){
            if(i==0&&b.move()==Perpetrator.Move.SEVER&&t<97)continue;
            var limb=LIMBS[i];s.pushPose();joint(m,i).translateAndRotate(s);
            float y=limb.arm?-2:0,w=limb.arm?3:4,f=bend(b,i,t);
            skin(s,out,limb.x-w*.5f,y,-2,w,12,4,limb.u,limb.v,0,f,light,overlay,color);
            skin(s,out,limb.x-w*.5f,y,-2,w,12,4,limb.ou,limb.ov,.25f,f,light,overlay,color);
            s.popPose();
        }
    }
    static void collapse(PoseStack s,MultiBufferSource buffers,PlayerModel<?> model,float t){
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(GeneratedMod.id("textures/entity/perpetrator.png")));
        int light=net.minecraft.client.renderer.LightTexture.FULL_BRIGHT, overlay=net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
        float knees=EntranceScene.phase(t,3,53), chest=EntranceScene.phase(t,25,81);
        float hips=.75f*(1-knees), neck=hips+.75f*(1-chest), sink=EntranceScene.phase(t,86,111);
        for(int i=0;i<5;i++){
            boolean leg=i>=2&&i<4;
            float crush=leg?knees:i==4?chest:EntranceScene.phase(t,15+i*7,63+i*7);
            float width=1+.48f*crush;
            if(crush>=1)continue;
            s.pushPose();s.translate(0,leg?hips:neck,.45);
            s.scale(-width,crush-1,width);
            if(leg)s.translate(0,-.75,0);
            if(i<2)s.translate((i==0?-.16:.16)*crush,0,0);
            if(i==4){model.body.render(s,out,light,overlay);model.jacket.render(s,out,light,overlay);}
            else{
                joint(model,i).render(s,out,light,overlay);
                (switch(i){case 0->model.rightSleeve;case 1->model.leftSleeve;case 2->model.rightPants;default->model.leftPants;}).render(s,out,light,overlay);
            }
            s.popPose();
        }
        // Rotate about the centre of the same head; its bottom rides the neck down.
        float roll=EntranceScene.phase(t,44,85);
        double angle=roll*1.42;
        s.pushPose();s.translate(.23*roll,neck+.25*(Math.sin(angle)+Math.cos(angle))-.72*sink,.45+.18*roll);
        s.mulPose(Axis.ZP.rotation((float)-angle));s.translate(0,-.25,0);s.scale(-1,-1,1);
        model.head.render(s,out,light,overlay);model.hat.render(s,out,light,overlay);s.popPose();
    }
    static void assemble(PoseStack s,MultiBufferSource buffers,PlayerModel<?> model,float bottom,float t){
        var out=buffers.getBuffer(RenderType.entityCutoutNoCull(GeneratedMod.id("textures/entity/perpetrator.png")));
        s.pushPose();s.translate(0,1.50,.45);s.scale(-1,-1,1);
        for(int i=0;i<4;i++){
            var limb=LIMBS[i];var j=joint(model,i);s.pushPose();j.translateAndRotate(s);
            float w=limb.arm?3:4,y=limb.arm?-2:0;
            clipped(s,out,limb.x-w/2,y,-2,w,12,4,limb.u,limb.v,0,bottom-j.y);
            clipped(s,out,limb.x-w/2,y,-2,w,12,4,limb.ou,limb.ov,.25f,bottom-j.y);
            s.popPose();
        }
        clipped(s,out,-4,0,-2,8,12,4,16,16,0,bottom);
        clipped(s,out,-4,0,-2,8,12,4,16,32,.25f,bottom);
        clipped(s,out,-4,-8,-4,8,8,8,0,0,0,bottom);
        clipped(s,out,-4,-8,-4,8,8,8,32,0,.5f,bottom);
        s.popPose();
    }
    private static void clipped(PoseStack s,VertexConsumer out,float x,float y,float z,float w,float h,float d,
                                int u,int v,float inflate,float level){
        float a=x-inflate,b=y-inflate,c=z-inflate,X=x+w+inflate,Y=y+h+inflate,Z=z+d+inflate;
        if(level>=Y)return;
        float from=Math.max(b,level),v0=v+d+h*(from-b)/(Y-b),V=v+d+h;
        int light=net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,overlay=net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY,color=0xffffffff;
        face(s,out,a,from,Z,X,from,Z,X,Y,Z,a,Y,Z,u+d+w+d,v0,u+d+w+d+w,V,0,0,1,0,light,overlay,color);
        face(s,out,X,from,c,a,from,c,a,Y,c,X,Y,c,u+d,v0,u+d+w,V,0,0,-1,0,light,overlay,color);
        face(s,out,a,from,c,a,from,Z,a,Y,Z,a,Y,c,u,v0,u+d,V,-1,0,0,0,light,overlay,color);
        face(s,out,X,from,Z,X,from,c,X,Y,c,X,Y,Z,u+d+w,v0,u+d+w+d,V,1,0,0,0,light,overlay,color);
        face(s,out,X,from,Z,a,from,Z,a,from,c,X,from,c,u+d,v,u+d+w,v+d,0,-1,0,0,light,overlay,from>b?0xffffc96d:color);
        face(s,out,X,Y,c,a,Y,c,a,Y,Z,X,Y,Z,u+d+w,v,u+d+w+w,v+d,0,1,0,0,light,overlay,color);
    }
    static void skin(PoseStack s,VertexConsumer out,float x,float y,float z,float w,float h,float d,int u,int v,
                     float inflate,float bend,int light,int overlay,int color){
        float a=x-inflate,b=y-inflate,c=z-inflate,X=x+w+inflate,Y=y+h+inflate,Z=z+d+inflate;
        face(s,out,a,b,Z,X,b,Z,X,Y,Z,a,Y,Z,u+d+w+d,v+d,u+d+w+d+w,v+d+h,0,0,1,bend,light,overlay,color);
        face(s,out,X,b,c,a,b,c,a,Y,c,X,Y,c,u+d,v+d,u+d+w,v+d+h,0,0,-1,bend,light,overlay,color);
        face(s,out,a,b,c,a,b,Z,a,Y,Z,a,Y,c,u,v+d,u+d,v+d+h,-1,0,0,bend,light,overlay,color);
        face(s,out,X,b,Z,X,b,c,X,Y,c,X,Y,Z,u+d+w,v+d,u+d+w+d,v+d+h,1,0,0,bend,light,overlay,color);
        face(s,out,X,b,Z,a,b,Z,a,b,c,X,b,c,u+d,v,u+d+w,v+d,0,-1,0,bend,light,overlay,color);
        face(s,out,X,Y,c,a,Y,c,a,Y,Z,X,Y,Z,u+d+w,v,u+d+w+w,v+d,0,1,0,bend,light,overlay,color);
    }
    private static Vector3f deform(float x,float y,float z,float angle){
        float blend=EntranceScene.phase(y,3.65f,6.35f),a=angle*blend,d=y-5;
        float c=(float)Math.cos(a),s=(float)Math.sin(a);
        return new Vector3f(x,5+d*c-z*s,d*s+z*c);
    }
    private static void face(PoseStack s,VertexConsumer out,float ax,float ay,float az,float bx,float by,float bz,
                             float cx,float cy,float cz,float dx,float dy,float dz,float u,float v,float U,float V,
                             float nx,float ny,float nz,float bend,int light,int overlay,int color){
        int n=bend!=0&&Math.abs(ay-dy)>1?6:1;
        for(int i=0;i<n;i++){
            float p=(float)i/n,q=(float)(i+1)/n;
            vertex(s,out,ax+(dx-ax)*p,ay+(dy-ay)*p,az+(dz-az)*p,U,v+(V-v)*p,nx,ny,nz,bend,light,overlay,color);
            vertex(s,out,bx+(cx-bx)*p,by+(cy-by)*p,bz+(cz-bz)*p,u,v+(V-v)*p,nx,ny,nz,bend,light,overlay,color);
            vertex(s,out,bx+(cx-bx)*q,by+(cy-by)*q,bz+(cz-bz)*q,u,v+(V-v)*q,nx,ny,nz,bend,light,overlay,color);
            vertex(s,out,ax+(dx-ax)*q,ay+(dy-ay)*q,az+(dz-az)*q,U,v+(V-v)*q,nx,ny,nz,bend,light,overlay,color);
        }
    }
    private static void vertex(PoseStack s,VertexConsumer out,float x,float y,float z,float u,float v,
                               float nx,float ny,float nz,float bend,int light,int overlay,int color){
        var p=deform(x,y,z,bend);float a=bend*EntranceScene.phase(y,3.65f,6.35f),c=(float)Math.cos(a),d=(float)Math.sin(a);
        out.addVertex(s.last(),p.x/16,p.y/16,p.z/16).setColor(color).setUv(u/64,v/64).setOverlay(overlay)
            .setLight(light).setNormal(s.last(),nx,c*ny-d*nz,d*ny+c*nz);
    }
}
