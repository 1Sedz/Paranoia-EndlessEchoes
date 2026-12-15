package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;

final class EchoMesh {
    static final ResourceLocation COLOR = ResourceLocation.withDefaultNamespace("textures/block/white_concrete.png");
    private EchoMesh() {}

    static void vertex(VertexConsumer out, PoseStack.Pose pose, float x, float y, float z, float u, float v, int color) {
        out.addVertex(pose, x, y, z).setColor(color).setUv(u, v).setOverlay(OverlayTexture.NO_OVERLAY)
            .setLight(LightTexture.FULL_BRIGHT).setNormal(pose, 0, 1, 0);
    }
    static void quad(VertexConsumer out, PoseStack.Pose p, float ax, float ay, float az, float bx, float by, float bz,
                     float cx, float cy, float cz, float dx, float dy, float dz, int color) {
        vertex(out,p,ax,ay,az,.5f,.5f,color); vertex(out,p,bx,by,bz,.5f,.5f,color);
        vertex(out,p,cx,cy,cz,.5f,.5f,color); vertex(out,p,dx,dy,dz,.5f,.5f,color);
    }
    static void box(VertexConsumer out, PoseStack.Pose p, float x, float y, float z, float X, float Y, float Z, int color) {
        int dark = dim(color, .65f), medium = dim(color, .83f);
        quad(out,p,x,Y,z,x,Y,Z,X,Y,Z,X,Y,z,color);
        quad(out,p,x,y,z,X,y,z,X,y,Z,x,y,Z,dark);
        quad(out,p,x,y,z,x,Y,z,X,Y,z,X,y,z,medium);
        quad(out,p,X,y,Z,X,Y,Z,x,Y,Z,x,y,Z,dark);
        quad(out,p,x,y,Z,x,Y,Z,x,Y,z,x,y,z,medium);
        quad(out,p,X,y,z,X,Y,z,X,Y,Z,X,y,Z,medium);
    }
    private static int dim(int color, float light) {
        return color & 0xff000000 | (int)((color >> 16 & 255)*light) << 16 | (int)((color >> 8 & 255)*light) << 8 | (int)((color & 255)*light);
    }
    static int alpha(int color, float alpha) {
        return color & 0xffffff | (int)(255 * net.minecraft.util.Mth.clamp(alpha, 0, 1)) << 24;
    }
}
