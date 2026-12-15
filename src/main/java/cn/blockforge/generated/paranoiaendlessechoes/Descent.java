package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.*;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.resources.PlayerSkin;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.PlayerModelPart;
import net.neoforged.neoforge.client.GlStateBackup;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import org.joml.Matrix4f;
import java.io.IOException;

/** Local arms are composited after the world filter; their UVs always come from the wearer's skin. */
final class Descent {
    private static ShaderInstance shader;
    static void register(RegisterShadersEvent e) throws IOException {
        e.registerShader(new ShaderInstance(e.getResourceProvider(), GeneratedMod.id("descent"),
            DefaultVertexFormat.POSITION_TEX_COLOR), s -> shader=s);
    }
    static void draw(GuiGraphics gui,float t) {
        var mc=Minecraft.getInstance();
        if(shader==null || mc.player==null || t>=Sanity.FALL_CUT)return;
        float inspect=EntranceScene.phase(t,5,31)*(1-EntranceScene.phase(t,54,72));
        float cover=EntranceScene.phase(t,55,76)*(1-EntranceScene.phase(t,94,108));
        float brace=EntranceScene.phase(t,94,108);
        float scale=mc.options.screenEffectScale().get().floatValue();
        float jolt=DramaVisual.pulse(t,32,34,51,64)*scale;
        var state=new GlStateBackup();gui.flush();RenderSystem.backupGlState(state);
        var old=RenderSystem.getShader();int tex=RenderSystem.getShaderTexture(0);
        try {
            RenderSystem.disableDepthTest();RenderSystem.depthMask(false);RenderSystem.disableCull();
            RenderSystem.enableBlend();RenderSystem.defaultBlendFunc();RenderSystem.setShader(()->shader);
            RenderSystem.setShaderTexture(0,mc.player.getSkin().texture());
            float h=gui.guiHeight(),x=gui.guiWidth()*.5f;
            boolean slim=mc.player.getSkin().model()==PlayerSkin.Model.SLIM;
            for(int i=0;i<2;i++) {
                boolean right=i==0;
                float px=right?.47f-.39f*inspect-.21f*brace+.014f*jolt*Mth.sin(2.7f*t):-.48f+.43f*cover+.19f*brace;
                float py=right?1.18f-.85f*inspect-.41f*brace+.011f*jolt*Mth.cos(3*t):1.19f-1.15f*cover-.36f*brace;
                float angle=right?-.45f+.09f*inspect+.046f*jolt*Mth.sin(1.9f*t):.48f+.27f*cover;
                float unit=h*(right?.063f:.068f);
                Matrix4f arm=new Matrix4f(gui.pose().last().pose()).translate(x+h*px,h*py,50)
                    .rotateZ(angle).rotateX(-.42f+.14f*inspect).rotateY(right?-.69f+.94f*inspect+.20f*Mth.sin(t*.14f):.46f)
                    .scale(unit,unit,unit*.25f);
                shader.safeGetUniform("Fault").set(t,right?jolt:0f);
                var out=Tesselator.getInstance().begin(VertexFormat.Mode.QUADS,DefaultVertexFormat.POSITION_TEX_COLOR);
                int w=slim?3:4;
                box(out,arm,right?40:32,right?16:48,w,0);
                if(mc.player.isModelPartShown(right?PlayerModelPart.RIGHT_SLEEVE:PlayerModelPart.LEFT_SLEEVE))
                    box(out,arm,right?40:48,right?32:48,w,.24f);
                BufferUploader.drawWithShader(out.buildOrThrow());
            }
        } finally {
            RenderSystem.setShaderTexture(0,tex);RenderSystem.setShader(()->old);RenderSystem.restoreGlState(state);
        }
    }
    // The wrist is at local y=0. Draw only the faces towards the viewer, without touching the GUI depth buffer.
    private static void box(BufferBuilder b,Matrix4f m,int u,int v,int w,float pad){
        float x=w*.5f+pad,z=2+pad,y=-pad,Y=12+pad;
        face(b,m,-x,y,z,x,y,z,x,Y,z,-x,Y,z,u+4,v+16,w,-12,235);
        if(m.m02()>0)face(b,m,x,y,z,x,y,-z,x,Y,-z,x,Y,z,u+4+w,v+16,4,-12,177);
        else face(b,m,-x,y,-z,-x,y,z,-x,Y,z,-x,Y,-z,u,v+16,4,-12,186);
        if(m.m12()<0)face(b,m,-x,y,-z,x,y,-z,x,y,z,-x,y,z,u+4+w,v,w,4,252);
        else face(b,m,-x,Y,z,x,Y,z,x,Y,-z,-x,Y,-z,u+4,v,w,4,150);
    }
    private static void face(BufferBuilder b,Matrix4f m,float x,float y,float z,float a,float c,float d,float e,float f,float g,float i,float j,float k,int u,int v,int w,int h,int l){
        b.addVertex(m,x,y,z).setUv(u/64f,v/64f).setColor(l,l,l,255);
        b.addVertex(m,a,c,d).setUv((u+w)/64f,v/64f).setColor(l,l,l,255);
        b.addVertex(m,e,f,g).setUv((u+w)/64f,(v+h)/64f).setColor(l,l,l,255);
        b.addVertex(m,i,j,k).setUv(u/64f,(v+h)/64f).setColor(l,l,l,255);
    }
}
