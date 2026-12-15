package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

final class ButterflyRenderer<T extends EchoButterfly> extends EntityRenderer<T> {
    private static final ResourceLocation[] RED = frames("red"), GOLD = frames("gold");
    private static ResourceLocation[] frames(String palette) {
        return java.util.stream.IntStream.range(0, 8).mapToObj(i -> GeneratedMod.id("textures/entity/butterfly_" + palette + "_" + i + ".png"))
            .toArray(ResourceLocation[]::new);
    }
    ButterflyRenderer(EntityRendererProvider.Context context) { super(context); }
    @Override public ResourceLocation getTextureLocation(T butterfly) { return (butterfly.golden() ? GOLD : RED)[((butterfly.tickCount + butterfly.getId()) / 2) & 7]; }

    @Override public void render(T butterfly, float yaw, float partial, PoseStack pose, MultiBufferSource buffers, int light) {
        float age = butterfly.tickCount + partial;
        float decay = butterfly.melting() ? EntranceScene.ease((butterfly.meltAge() + partial) / EchoButterfly.MELT_TICKS) : 0;
        float flap = Mth.lerp(decay, 12 + Mth.sin(age * 1.35f) * 46, 2);
        pose.pushPose();
        pose.translate(0, EchoButterfly.BODY_HEIGHT * (1 - .72 * decay), 0);
        pose.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        pose.mulPose(Axis.XP.rotationDegrees((10 + 7 * Mth.sin(age * .23f)) * (1 - decay)));
        pose.scale(1 - .51f * decay, 1 - .88f * decay, 1 - .32f * decay);
        drawWings(pose, buffers, getTextureLocation(butterfly), flap, 1 - .87f * decay);
        body(pose,buffers,butterfly.golden(),age,decay);
        pose.popPose();
        super.render(butterfly, yaw, partial, pose, buffers, light);
    }
    static void goldModel(PoseStack pose,MultiBufferSource buffers,float age){
        pose.pushPose();
        pose.mulPose(Axis.YP.rotationDegrees(180));
        pose.mulPose(Axis.XP.rotationDegrees(10 + 7 * Mth.sin(age * .23f)));
        drawWings(pose,buffers,GOLD[((int)age/2)&7],12 + Mth.sin(age*1.35f)*46,1);
        body(pose,buffers,true,age,0);
        pose.popPose();
    }
    private static void body(PoseStack pose,MultiBufferSource buffers,boolean golden,float age,float decay){
        var out = buffers.getBuffer(RenderType.entityTranslucent(EchoMesh.COLOR));
        float opacity = 1 - decay * .77f;
        int chest = EchoMesh.alpha(golden ? 0xa27028 : 0x79142a, opacity);
        int dark = EchoMesh.alpha(golden ? 0x58361a : 0x380b1d, opacity);
        int eye = EchoMesh.alpha(golden ? 0xffce62 : 0xf74c65, opacity);
        int leg = EchoMesh.alpha(golden ? 0x705026 : 0x301123, opacity);
        var p = pose.last();
        EchoMesh.box(out,p,-.046f,-.037f,-.088f,.046f,.043f,.056f,chest);
        EchoMesh.box(out,p,-.040f,-.017f,-.142f,.040f,.041f,-.077f,chest);
        EchoMesh.box(out,p,-.034f,-.026f,.049f,.034f,.031f,.171f,dark);
        EchoMesh.box(out,p,-.023f,-.020f,.168f,.023f,.021f,.224f,dark);
        for (int side : new int[]{1, -1}) {
            mirrored(out,p,side,.029f,.015f,-.139f,.045f,.034f,-.100f,eye);
            mirrored(out,p,side,.025f,.037f,-.195f,.061f,.067f,-.129f,dark);
            mirrored(out,p,side,.054f,.060f,-.245f,.085f,.085f,-.190f,dark);
            mirrored(out,p,side,.077f,.077f,-.253f,.095f,.095f,-.232f,eye);
            for (int i = 0; i < 3; i++) {
                float z = -.059f + i * .051f;
                mirrored(out,p,side,.036f,-.077f,z-.016f,.094f,-.029f,z,leg);
            }
        }
        if (decay > .08f) {
            for (int i = 0; i < 4; i++) {
                float y = (age * .072f + i * .27f) % 1;
                float x = Mth.sin(i * 7.4f) * .11f, z = Mth.cos(i * 4.6f) * .16f;
                EchoMesh.box(out,p,x,-y*.55f,z,x+.021f,-y*.55f+.036f,z+.021f,
                    EchoMesh.alpha(i % 2 == 0 ? 0x271424 : eye, decay * (1 - y)));
            }
        }
    }

    static void goldWings(PoseStack pose, MultiBufferSource buffers, float age, float opacity) {
        drawWings(pose, buffers, GOLD[((int)age / 2) & 7], 9 + 50 * Mth.sin(age * 1.63f), opacity);
    }

    private static void drawWings(PoseStack pose, MultiBufferSource buffers, ResourceLocation texture, float flap, float opacity) {
        var wing = buffers.getBuffer(RenderType.entityTranslucent(texture));
        int color = EchoMesh.alpha(0xffffff, opacity);
        for (int side : new int[]{1, -1}) {
            pose.pushPose();
            pose.mulPose(Axis.ZP.rotationDegrees(side * flap));
            EchoMesh.vertex(wing, pose.last(), side * .006f, 0, -.285f, 6f/32, 1f/32, color);
            EchoMesh.vertex(wing, pose.last(), side * .45f, 0, -.285f, 25f/32, 1f/32, color);
            EchoMesh.vertex(wing, pose.last(), side * .45f, 0, .223f, 25f/32, 31f/32, color);
            EchoMesh.vertex(wing, pose.last(), side * .006f, 0, .223f, 6f/32, 31f/32, color);
            pose.popPose();
        }
    }

    private static void mirrored(VertexConsumer out, PoseStack.Pose p, int side, float x, float y, float z, float X, float Y, float Z, int color) {
        EchoMesh.box(out,p,side == 1 ? x : -X,y,z,side == 1 ? X : -x,Y,Z,color);
    }
}
