package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.*;
import net.minecraft.client.renderer.entity.*;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;
import static cn.blockforge.generated.paranoiaendlessechoes.InkEcho.*;
import static cn.blockforge.generated.paranoiaendlessechoes.DramaVisual.*;

final class InkRenderer extends EntityRenderer<InkEcho> {
    private final net.minecraft.client.model.geom.ModelPart steve;
    InkRenderer(EntityRendererProvider.Context c){super(c);steve=c.bakeLayer(net.minecraft.client.model.geom.ModelLayers.PLAYER);}
    @Override public boolean shouldRender(InkEcho e,net.minecraft.client.renderer.culling.Frustum f,double x,double y,double z){
        return e.kind()==SHADE&&e.distanceToSqr(x,y,z)<48*48 || super.shouldRender(e,f,x,y,z);
    }
    private void silhouette(DramaVisual g,float rise,float low,float t,boolean flight,int light){
        var s=g.s;
        int overlay=net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY;
        for(int layer=0;layer<=6;layer++){
            // Only the solid body owns depth. The blurred edges use a colour-only pass.
            var out=g.buffers.getBuffer(layer==0?RenderType.entitySolid(EchoMesh.COLOR):RenderType.entityTranslucentEmissive(EchoMesh.COLOR,false));
            s.pushPose();
            double smear=layer==0?0:.053+.017*Math.sin(t*.31+layer);
            s.translate(smear*Math.sin(layer*2.4),rise*(1.5-.38*low)+smear*Math.cos(layer*2.4),flight?-layer*.092:0);
            // Steve's model faces -Z, while both the telegraph and the dash use local +Z.
            s.scale(1,-rise,-1);
            int color=layer==0?BLACK:EchoMesh.alpha(0x110c1b,.19f-layer*.018f);
            var head=steve.getChild("head");var torso=steve.getChild("body");
            head.xRot=.25f*low;torso.xRot=.29f*low;
            head.z=torso.z=-3.4f*low;head.render(s,out,light,overlay,color);torso.render(s,out,light,overlay,color);
            for(int i=0;i<4;i++){
                boolean arm=i<2,left=(i&1)!=0;
                var limb=steve.getChild((left?"left":"right")+(arm?"_arm":"_leg"));
                limb.z=arm?-3.4f*low:0;
                limb.xRot=arm?-.24f+low*(left?-.85f:.94f):low*(left?-1.54f:.12f);
                limb.zRot=arm?(left?-.19f:.19f):0;
                s.pushPose();limb.translateAndRotate(s);
                SceneRig.skin(s,out,arm?(left?-1:-3):-2,arm?-2:0,-2,4,12,4,0,0,0,
                    arm?-.17f-low*.61f:low*(left?1.56f:1.47f),light,overlay,color);
                s.popPose();
            }
            s.popPose();
        }
    }
    @Override public ResourceLocation getTextureLocation(InkEcho e){return EchoMesh.COLOR;}
    @Override public void render(InkEcho e,float yaw,float partial,PoseStack s,MultiBufferSource buffers,int light){
        var g=new DramaVisual(s,buffers);int kind=e.kind();float t=e.age()+partial;
        s.pushPose();
        var owner=e.level().getEntity(e.owner());
        if((kind==STEP||kind==BLOOM)&&owner!=null){var d=owner.getPosition(partial).subtract(e.getPosition(partial));s.translate(d.x,d.y,d.z);}
        s.mulPose(Axis.YP.rotationDegrees(-e.getYRot()));
        switch(kind){
            case STEP,BLOOM -> {
                for(int i=0;i<32;i++){
                    double f=i/32.,a=(f-.5)*2.64+(kind==STEP?t*.23-1:0),r=kind==STEP?1.25:2.06;
                    double y=1+.56*Math.sin(a+t*.58);
                    var p=radial(a,r,y);var q=radial(a+.09,r,1+.56*Math.sin(a+.09+t*.58));
                    g.line(p,q,.048*Math.sin(Math.PI*f),GOLD);
                    g.line(p.scale(.87),q.scale(.87),.016,0xfffff3ca);
                    if(i%6==0)g.wing(p,t+i,.118,GOLD);
                }
            }
            case KNIFE,OUT,BACK -> {
                s.mulPose(Axis.XP.rotationDegrees(e.getXRot()));
                for(int i=0;i<13;i++){
                    var a=radial(i*.61-t*.8,.074+i*.008,-.14*i);var b=radial((i+1)*.61-t*.8,.082+i*.008,-.14*(i+1));
                    g.line(a,b,.023-i*.0016,kind==BACK?0xffff6643:GOLD);
                }
                if(kind==KNIFE)s.scale(.47f,.47f,.47f);else s.mulPose(Axis.XP.rotation(t*(kind==OUT?-.77f:.77f)));
                PerpetratorRenderer.renderBlade(s,buffers,new Vector3f(0,0,-.41f),new Vector3f(0,.13f,1),t,0);
            }
            case RETURN,CLAIMED -> {
                ButterflyRenderer.goldModel(s,buffers,e.tickCount+partial);
                if(kind==CLAIMED)g.dot(new Vec3(0,.055,0),.041,0xffdfffff);
            }
            case SHADE,FLIGHT -> {
                boolean fly=kind==FLIGHT;float rise=fly?1:EntranceScene.phase(t,5,38);
                if(!fly&&t<34)for(int i=0;i<8;i++){
                    float land=EntranceScene.phase(t,i*1.6f,22+i*1.6f);
                    var p=radial(i*2.4,.54*(1-land),.04+(1-land)*(1.12+i*.12));
                    s.pushPose();s.translate(p.x,p.y,p.z);s.mulPose(Axis.YP.rotation(i*2.4f+t*.08f));s.scale(.28f,.28f,.28f);
                    ButterflyRenderer.goldWings(s,buffers,t+i,1-land);s.popPose();
                }
                float anticipate=fly?1:e.warning()?EntranceScene.phase(t,e.mark()-20,e.mark()-6):0;
                if(rise>.01) silhouette(g,rise,anticipate,t,fly,light);
                for(int i=0;i<36;i++){
                    double f=(i*.618+t*.038)%1;
                    var p=radial(i*2.4+t*.08,.12+f*.41,f*(.3+rise*1.5));
                    g.dot(p,.012+.025*(1-f),i%8==0?0xff5c354e:BLACK);
                }
            }
            case BURST -> {for(int i=0;i<64;i++)g.dot(radial(i%8*Math.PI/4,t*.18+i*.005,Math.sin(i*4.)*.6),Math.max(.002,.058-t*.005),BLACK);}
            case BIND -> {} // Drawn by the affected player's layer, relative to the actual joint.
        }
        s.popPose();
    }
}
