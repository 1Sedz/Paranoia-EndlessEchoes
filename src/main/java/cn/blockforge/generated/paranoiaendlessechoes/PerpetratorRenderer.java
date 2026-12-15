package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelLayers;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.client.model.geom.builders.CubeDeformation;
import net.minecraft.client.model.geom.builders.LayerDefinition;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import org.joml.Vector3f;

final class PerpetratorRenderer extends MobRenderer<Perpetrator, PlayerModel<Perpetrator>> {
    private static final ResourceLocation SKIN = GeneratedMod.id("textures/entity/perpetrator.png");
    private static final ResourceLocation SHELL = GeneratedMod.id("textures/entity/perpetrator_shadow.png");
    private static final ResourceLocation BLADE = GeneratedMod.id("textures/item/tang_dao.png");
    private static final ResourceLocation ELECTRIC = ResourceLocation.withDefaultNamespace("textures/entity/creeper/creeper_armor.png");
    private static final ResourceLocation BORDER = ResourceLocation.withDefaultNamespace("textures/misc/forcefield.png");

    private final PlayerModel<Perpetrator> apparition;
    PerpetratorRenderer(EntityRendererProvider.Context context) {
        super(context, new EntranceModel(context.bakeLayer(ModelLayers.PLAYER_SLIM)), .46f);
        apparition = new PlayerModel<>(context.bakeLayer(ModelLayers.PLAYER_SLIM), true);
        addLayer(new RenderLayer<Perpetrator, PlayerModel<Perpetrator>>(this) {
            private final PlayerModel<Perpetrator> shell = new PlayerModel<>(LayerDefinition.create(
                PlayerModel.createMesh(new CubeDeformation(.62f), true), 64, 64).bakeRoot(), true);
            @Override public void render(PoseStack stack, MultiBufferSource buffers, int light, Perpetrator boss,
                float swing, float amount, float partial, float age, float yaw, float pitch) {
                int mask=CodaVisual.mask(boss);
                if(mask!=0)getParentModel().renderToBuffer(stack,buffers.getBuffer(RenderType.entityCutoutNoCull(sceneSkin(boss))),
                    LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,mask);
                if (!boss.readWardVisible()) return;
                // Keep the electric shell aligned with the animated joints, including the crouch and leap.
                getParentModel().copyPropertiesTo(shell);
                shell.setAllVisible(false);
                shell.head.visible = shell.body.visible = shell.leftArm.visible = shell.rightArm.visible =
                    shell.leftLeg.visible = shell.rightLeg.visible = true;
                shell.renderToBuffer(stack, electricity(buffers, age), LightTexture.FULL_BRIGHT, OverlayTexture.NO_OVERLAY, 0xffffbd52);
            }
        });
        addLayer(new RenderLayer<Perpetrator, PlayerModel<Perpetrator>>(this) {
            private final ItemStack prop = GeneratedMod.TANG_DAO.get().getDefaultInstance();
            @Override public void render(PoseStack stack, MultiBufferSource buffers, int light, Perpetrator boss,
                float swing, float amount, float partial, float age, float yaw, float pitch) {
                float t = elapsed(boss, partial);
                var move = boss.move();
                float combat = boss.intro()>0?t:boss.poseTime(partial);
                if (move == Perpetrator.Move.READ_GRID || boss.butterflyDash() || boss.isInvisible()) return;
                var sceneModel=getParentModel();
                if(SceneRig.articulated(boss)){
                    int overlay=net.minecraft.client.renderer.entity.LivingEntityRenderer.getOverlayCoords(boss,0);
                    int mask=CodaVisual.mask(boss);
                    SceneRig.draw(boss,sceneModel,stack,buffers,combat,mask==0?light:LightTexture.FULL_BRIGHT,overlay,mask==0?0xffffffff:mask);
                    if(mask!=0)return;
                    if(!CodaVisual.negative(boss)){
                        var gold=goldMask(boss.eyes());
                        if(gold!=null){
                            var out=buffers.getBuffer(RenderType.entityTranslucentEmissive(gold,false));
                            sceneModel.renderToBuffer(stack,out,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xffffffff);
                            SceneRig.drawParts(boss,sceneModel,stack,out,combat,LightTexture.FULL_BRIGHT,OverlayTexture.NO_OVERLAY,0xffffffff);
                        }
                    }
                }
                if (move!=Perpetrator.Move.ENDING && boss.eyes()>0 && sceneModel.head.visible)
                    DramaVisual.eyes(boss,sceneModel,stack,buffers,age,light);
                if (boss.casting()) return;
                if (boss.scene() && move != Perpetrator.Move.FINALE) {
                    DramaVisual.blade(boss,combat,stack,buffers,
                        SceneRig.hand(sceneModel,boss,0,combat),SceneRig.hand(sceneModel,boss,1,combat));
                    return;
                }
                boolean rearm = move == Perpetrator.Move.REARM && combat >= 7 && boss.getMainHandItem().isEmpty();
                boolean guard = move == Perpetrator.Move.GUARD;
                boolean quake = move == Perpetrator.Move.QUAKE;
                boolean equipped = !boss.getMainHandItem().isEmpty();
                if (move == Perpetrator.Move.READ_GRID || !rearm && !guard && !quake && !boss.sheathed() && !equipped
                    && (boss.intro() <= 0 || t < EntranceScene.BREAK)) return;
                float charge = boss.guardCharge();
                boolean drawn = rearm || !boss.sheathed() && !guard && !quake && (equipped || t >= EntranceScene.DRAW);
                stack.pushPose();
                if (guard) {
                    float sweep = EntranceScene.phase(combat, 0, 2) * (1 - EntranceScene.phase(combat, 6, 8));
                    renderBlade(stack,buffers,SceneRig.hand(sceneModel,boss,0,combat),new Vector3f(.93f,-.44f+.28f*sweep,-.13f),age,charge);
                    stack.popPose();return;
                } else if (quake && !drawn) {
                    float pull = EntranceScene.phase(combat, 34, 45);
                    var grip = new Vector3f(-.28f, .65f, -.49f).lerp(SceneRig.hand(sceneModel,boss,0,combat), pull);
                    var axis = new Vector3f(0, 1, 0).lerp(new Vector3f(-.14f, .28f, -1), EntranceScene.phase(combat, 44, 58));
                    renderBlade(stack, buffers, grip, axis, age, charge);
                    stack.popPose();
                    return;
                } else if (drawn && (move == Perpetrator.Move.GRAB || move == Perpetrator.Move.WIPE && !boss.backWipe())) {
                    var model = getParentModel();
                    var grip = SceneRig.hand(model,boss,0,combat);
                    var blade = new Vector3f(0, .31f, -1);
                    if (move == Perpetrator.Move.GRAB) {
                        var target = boss.level().getEntity(boss.throwTargetId());
                        if (target != null) {
                            Vec3 delta = target.getPosition(partial).subtract(boss.getPosition(partial));
                            float angle = (180 - Mth.rotLerp(partial, boss.yBodyRotO, boss.yBodyRot)) * Mth.DEG_TO_RAD;
                            var shoulder = new Vector3f((float)delta.x, (float)delta.y + target.getBbHeight() * .77f, (float)delta.z).rotateY(-angle);
                            shoulder.set(-shoulder.x, 1.501f - shoulder.y, shoulder.z);
                            float insert = EntranceScene.phase(combat, 5, Perpetrator.GRAB_PIERCE)
                                * (1 - EntranceScene.phase(combat, 20, 25));
                            blade.lerp(shoulder.sub(grip).normalize(), insert);
                        }
                        blade.lerp(new Vector3f(-.8f, -.15f, .65f), EntranceScene.phase(combat, 22, 27));
                    } else {
                        var crook = SceneRig.hand(model,boss,1,combat).add(0, -.13f, .035f);
                        var across = crook.sub(grip).normalize();
                        float wipe = EntranceScene.phase(combat, 1, 8) * (1 - EntranceScene.phase(combat, 32, 40));
                        blade.set(-.8f, -.15f, .65f).lerp(new Vector3f(.2f, .50f, -.70f), EntranceScene.phase(combat, 0, 8));
                        blade.lerp(across, wipe);
                    }
                    renderBlade(stack, buffers, grip, blade, age, charge);
                    stack.popPose();
                    return;
                } else if (drawn) {
                    var axis=bladeAngle(move,combat);
                    if(boss.intro()>0)axis.set(.87f,.18f,.41f).lerp(new Vector3f(-.83f,-.44f,-.52f),EntranceScene.phase(t,EntranceScene.DRAW,EntranceScene.DRAW+10))
                        .lerp(restBlade(),EntranceScene.phase(t,EntranceScene.DRAW+11,EntranceScene.DURATION));
                    renderBlade(stack,buffers,SceneRig.hand(sceneModel,boss,0,combat),axis,age,charge);
                    stack.popPose();return;
                } else {
                    // At the left hip until the right hand reaches the hilt.
                    getParentModel().body.translateAndRotate(stack);
                    stack.translate(.27, .56, .10);
                    stack.mulPose(Axis.ZP.rotationDegrees(-114));
                    stack.mulPose(Axis.YP.rotationDegrees(90));
                    stack.translate(0, -.36, 0);
                }
                Minecraft client = Minecraft.getInstance();
                client.getEntityRenderDispatcher().getItemInHandRenderer()
                    .renderItem(boss, prop, ItemDisplayContext.THIRD_PERSON_RIGHT_HAND, false, stack, buffers, light);
                if (charge > 0) {
                    var model = client.getItemRenderer().getModel(prop, boss.level(), boss, boss.getId());
                    model.getTransforms().getTransform(ItemDisplayContext.THIRD_PERSON_RIGHT_HAND).apply(false, stack);
                    // Match the held model's lower-left hilt to upper-right point.
                    bladeElectricity(stack, buffers, new Vector3f(-.19f, -.19f, 0), new Vector3f(1, 1, 0), 1.14f, age, charge);
                }
                stack.popPose();
            }
        });
    }

    // Wrist directions are authored in body space. Only the grip follows the deformed forearm.
    private static Vector3f restBlade() { return new Vector3f(-.19f,.28f,-1); }
    static Vector3f recoilBlade(float t) {
        return restBlade().lerp(new Vector3f(-.23f,.14f,-1), DramaVisual.pulse(t,0,5,8,20));
    }
    private static Vector3f bladeAngle(Perpetrator.Move move,float t) {
        var rest=restBlade();
        return switch(move){
            case STAGGER -> recoilBlade(t);
            case AIM,HIGH_AIM,BACK_AIM,READ_STANCE,GRID_WINDUP -> rest.lerp(new Vector3f(-.76f,-.12f,.82f),EntranceScene.phase(t,0,9));
            case LIFT -> new Vector3f(-.42f,.74f,-.58f).lerp(new Vector3f(.25f,-1,-.35f),EntranceScene.phase(t,4,10)).lerp(rest,EntranceScene.phase(t,12,19));
            case CHOP -> new Vector3f(-.19f,-1,.44f).lerp(new Vector3f(.22f,.79f,-1),EntranceScene.phase(t,3,8)).lerp(rest,EntranceScene.phase(t,9,19));
            case WAVE -> new Vector3f(-1,-.22f,-.34f).lerp(new Vector3f(1,.13f,-.55f),EntranceScene.phase(t,0,6)).lerp(rest,EntranceScene.phase(t,7,18));
            case BLOSSOM -> new Vector3f(Mth.sin((t-8)*1.63f),.55f*Mth.cos((t-8)*1.63f),-.65f).lerp(rest,EntranceScene.phase(t,22,26));
            case QUAKE_JUMP -> new Vector3f(-.15f,-1,-.27f).lerp(new Vector3f(-.14f,1,-.25f),EntranceScene.phase(t,6,13));
            case SPIN,FAN,CAST -> new Vector3f(-1,-.28f,.13f).lerp(rest,EntranceScene.phase(t,8,13));
            case BACK_GRAB,RETREAT -> new Vector3f(-.92f,.12f,.61f);
            case REARM -> new Vector3f(0,1,0).lerp(rest,EntranceScene.phase(t,8,24));
            default -> rest;
        };
    }

    // The texture's lower-left is the pommel, and its upper-right is the point.
    static void renderBlade(PoseStack pose, MultiBufferSource buffers, Vector3f grip, Vector3f axis, float age, float charge) {
        var along = new Vector3f(axis).normalize();
        var normal = Math.abs(along.z) > .88f ? new Vector3f(1, 0, 0) : new Vector3f(0, 0, 1);
        var cross = normal.cross(along, new Vector3f()).normalize();
        float length = 1.48f;
        var out = buffers.getBuffer(RenderType.entityCutoutNoCull(BLADE));
        bladeVertex(out, pose.last(), grip, along, cross, length, 0, 1);
        bladeVertex(out, pose.last(), grip, along, cross, length, 1, 1);
        bladeVertex(out, pose.last(), grip, along, cross, length, 1, 0);
        bladeVertex(out, pose.last(), grip, along, cross, length, 0, 0);
        if (charge > 0) bladeElectricity(pose, buffers, grip, along, length, age, charge);
    }

    private static VertexConsumer electricity(MultiBufferSource buffers, float age) {
        return buffers.getBuffer(RenderType.energySwirl(ELECTRIC, Mth.frac(age * .022f), Mth.frac(age * .013f)));
    }

    private static void bladeElectricity(PoseStack stack, MultiBufferSource buffers, Vector3f grip, Vector3f axis,
                                         float length, float age, float charge) {
        var along = new Vector3f(axis).normalize();
        var normal = Math.abs(along.z) > .88f ? new Vector3f(1, 0, 0) : new Vector3f(0, 0, 1);
        var cross = normal.cross(along, new Vector3f()).normalize();
        normal = along.cross(cross, new Vector3f());
        var out = buffers.getBuffer(RenderType.energySwirl(BORDER, Mth.frac(age * .012f), Mth.frac(-age * .031f)));
        int color = 0xff000000 | Math.round(64 + 191 * charge) << 16 | Math.round(26 * charge) << 8 | Math.round(39 * charge);
        float width = .091f + .020f * charge;
        for (int face = 0; face < 4; face++) {
            float angle = face * Mth.HALF_PI;
            var side = new Vector3f(cross).mul(Mth.cos(angle)).fma(Mth.sin(angle), normal);
            var offset = new Vector3f(cross).mul(-Mth.sin(angle)).fma(Mth.cos(angle), normal).mul(width * .58f);
            for (int vertex = 0; vertex < 4; vertex++) {
                boolean tip = vertex >= 2;
                float edge = vertex == 0 || vertex == 3 ? -1 : 1;
                float taper = tip ? .49f : 1f;
                var p = new Vector3f(grip).fma((tip ? .80f : -.04f) * length, along)
                    .fma(edge * width * taper, side).fma(taper, offset);
                EchoMesh.vertex(out, stack.last(), p.x, p.y, p.z, (face + (edge < 0 ? 0 : 1)) * .25f, tip ? 0 : 1.25f, color);
            }
        }
    }

    private static void bladeVertex(VertexConsumer out, PoseStack.Pose pose, Vector3f grip, Vector3f along,
                                    Vector3f cross, float length, float u, float v) {
        var p = new Vector3f(grip).fma((u - v + .62f) * length * .5f, along)
            .fma((u + v - 1) * length * .5f, cross);
        EchoMesh.vertex(out, pose, p.x, p.y, p.z, u, v, 0xffffffff);
    }

    private static float elapsed(Perpetrator boss, float partial) { return Perpetrator.INTRO_TICKS - boss.intro() + partial; }
    private static ResourceLocation inverse;
    private static final ResourceLocation[] GOLD_MASKS=new ResourceLocation[3];
    private static boolean maskFailed;
    static void resetMasks(){
        var textures=Minecraft.getInstance().getTextureManager();
        for(int i=0;i<GOLD_MASKS.length;i++){
            if(GOLD_MASKS[i]!=null)textures.release(GOLD_MASKS[i]);
            GOLD_MASKS[i]=null;
        }
        maskFailed=false;
    }
    // Extract only the gold pixels from the actual skin, including the bent sleeves and trouser legs.
    private static ResourceLocation goldMask(int eyes){
        int missing=eyes==0||eyes>=103?0:eyes==1?1:2;
        if(maskFailed||GOLD_MASKS[missing]!=null)return GOLD_MASKS[missing];
        var mc=Minecraft.getInstance();
        try(var stream=mc.getResourceManager().open(SKIN)){
            var image=com.mojang.blaze3d.platform.NativeImage.read(stream);
            for(int y=0;y<image.getHeight();y++)for(int x=0;x<image.getWidth();x++){
                int pixel=image.getPixelRGBA(x,y),r=pixel&255,g=pixel>>8&255,b=pixel>>16&255;
                int u=x*64/image.getWidth(),v=y*64/image.getHeight();
                boolean pupil=(u==10||u==13)&&(v==13||v==14);
                boolean damaged=missing==2||missing==1&&u==10;
                int opacity=pupil?(damaged?0:112):r>148&&g>110&&g>b*1.35&&r>=g-10?61:0;
                image.setPixelRGBA(x,y,(pixel&0xffffff)|((pixel>>>24)*opacity/255<<24));
            }
            GOLD_MASKS[missing]=mc.getTextureManager().register("echo_gilt",new net.minecraft.client.renderer.texture.DynamicTexture(image));
        }catch(java.io.IOException error){maskFailed=true;com.mojang.logging.LogUtils.getLogger().warn("Could not sample gold trim",error);}
        return GOLD_MASKS[missing];
    }
    static ResourceLocation sceneSkin(Perpetrator b){
        // Tint the real skin in the flashback so hair and clothing keep their cutouts.
        int mask=CodaVisual.mask(b);
        if(mask!=0)return mask==CodaVisual.SILHOUETTE?SKIN:EchoMesh.COLOR;
        if(!CodaVisual.negative(b))return SKIN;
        if(inverse==null){
            var mc=Minecraft.getInstance();
            try(var stream=mc.getResourceManager().open(SKIN)){
                var pixels=com.mojang.blaze3d.platform.NativeImage.read(stream);
                for(int y=0;y<pixels.getHeight();y++)for(int x=0;x<pixels.getWidth();x++)
                    pixels.setPixelRGBA(x,y,pixels.getPixelRGBA(x,y)^0x00ffffff);
                inverse=mc.getTextureManager().register("echo_negative",new net.minecraft.client.renderer.texture.DynamicTexture(pixels));
            }catch(java.io.IOException ex){inverse=SKIN;}
        }
        return inverse;
    }
    @Override public ResourceLocation getTextureLocation(Perpetrator boss) { return boss.intro() > Perpetrator.INTRO_TICKS - EntranceScene.BREAK ? SHELL : sceneSkin(boss); }
    @Override protected RenderType getRenderType(Perpetrator boss, boolean visible, boolean translucent, boolean outline) {
        // The silhouette layer already draws the full skin; avoid a second, untinted pass.
        if (boss.move() == Perpetrator.Move.READ_GRID || CodaVisual.mask(boss) == CodaVisual.SILHOUETTE) return null;
        return super.getRenderType(boss, visible, translucent, outline);
    }
    @Override protected float getShadowRadius(Perpetrator boss) {
        if (boss.move() == Perpetrator.Move.RELIC) return .16f;
        return boss.intro() > 0 || boss.move() == Perpetrator.Move.READ_GRID ? 0 : super.getShadowRadius(boss);
    }
    @Override protected int getBlockLightLevel(Perpetrator boss, net.minecraft.core.BlockPos pos) {
        return Math.max(super.getBlockLightLevel(boss, pos), boss.intro() > 0 ? 9 : 0);
    }

    @Override public boolean shouldRender(Perpetrator boss, net.minecraft.client.renderer.culling.Frustum frustum, double x, double y, double z) {
        return super.shouldRender(boss, frustum, x, y, z) || boss.scene() && boss.distanceToSqr(x,y,z) < 96*96;
    }
    @Override public void render(Perpetrator boss, float yaw, float partial, PoseStack stack, MultiBufferSource buffers, int light) {
        if (boss.intro() <= 0) {
            var move = boss.move();
            float time = boss.poseTime(partial);
            if (boss.scene() && DramaVisual.scene(boss, time, partial, stack, buffers, apparition)) return;
            if (move == Perpetrator.Move.SHADOW) {
                if (time < 9) {
                    stack.pushPose();
                    stack.scale(1, Math.max(.04f, 1 - time / 9f), 1);
                    super.render(boss, yaw, partial, stack, buffers, light);
                    stack.popPose();
                }
                return;
            }
            if (boss.butterflyDash()) {
                if (move == Perpetrator.Move.DASH || time < 7) renderDashWings(stack, buffers, boss, time);
                return;
            }
            if (move == Perpetrator.Move.QUAKE && time < 16) renderLiftedTiles(boss, time, stack, buffers);
            stack.pushPose();
            if (boss.scene()) DramaVisual.transform(boss, time, stack);
            if ((move==Perpetrator.Move.FAN || move==Perpetrator.Move.CAST) && time<11) {
                float roll=EntranceScene.phase(time,0,10);
                stack.translate(0,.91-.22*Mth.sin(roll*Mth.PI),0);
                stack.mulPose(Axis.YP.rotationDegrees(-yaw));
                stack.mulPose(Axis.XP.rotationDegrees(-360*roll));
                stack.mulPose(Axis.YP.rotationDegrees(yaw));
                stack.translate(0,-.91,0);
            }
            float fade = EntranceScene.phase(time, 0, 5);
            stack.translate(0, Mth.lerp(fade, drop(boss.previousMove(), boss.previousAge()), drop(move, time)), 0);
            if (boss.previousMove() == Perpetrator.Move.BACK_SHADOW && time < 5) {
                float reform = EntranceScene.phase(time, 0, 5);
                renderDashWings(stack, buffers, boss, 5 - time);
                stack.scale(.87f + .13f * reform, .57f + .43f * reform, .87f + .13f * reform);
            }
            if (move == Perpetrator.Move.SPIN || move == Perpetrator.Move.FLY || boss.previousMove() == Perpetrator.Move.FLY && fade < 1) {
                float tilt = move == Perpetrator.Move.SPIN ? 360 * EntranceScene.phase(time, 4, 11)
                    : move == Perpetrator.Move.FLY ? -53 * fade : -53 * (1 - fade);
                if (move == Perpetrator.Move.FLY && boss.previousMove() == Perpetrator.Move.FLY) tilt = -53;
                stack.translate(0, .97, 0);
                stack.mulPose(Axis.YP.rotationDegrees(-yaw));
                stack.mulPose(Axis.XP.rotationDegrees(tilt));
                stack.mulPose(Axis.YP.rotationDegrees(yaw));
                stack.translate(0, -.97, 0);
            }
            boolean onStage = move == Perpetrator.Move.ENDING && time >= Coda.STAGE && time < Coda.RECALLED;
            super.render(boss, yaw, partial, stack, buffers, onStage ? LightTexture.FULL_BRIGHT : light);
            stack.popPose();
            if (onStage) {
                stack.pushPose();
                stack.mulPose(Axis.YP.rotationDegrees(-boss.getYRot()));
                CodaVisual.spotlight(new DramaVisual(stack, buffers), time);
                stack.popPose();
            }
            return;
        }
        float t = elapsed(boss, partial);
        var out = buffers.getBuffer(RenderType.entityTranslucent(EchoMesh.COLOR));
        stack.pushPose();
        var offset = boss.shadowOffset();
        float detach = 1 - EntranceScene.phase(t, 0, 12);
        stack.translate(offset.x * detach, offset.y * detach, offset.z * detach);
        pool(out, stack.last(), t);
        stack.popPose();
        stack.pushPose();
        stack.mulPose(Axis.YP.rotationDegrees(180 - yaw));
        if (t >= EntranceScene.BREAK && t < EntranceScene.READY) goldMotes(out, stack, t);
        stack.popPose();
        if (t < EntranceScene.FORM) return;
        float rise = EntranceScene.phase(t, EntranceScene.FORM, EntranceScene.BREAK - 6);
        float impact = EntranceScene.phase(t, EntranceScene.BREAK, EntranceScene.BREAK + 5)
            * (1 - EntranceScene.phase(t, EntranceScene.BREAK + 6, EntranceScene.DRAW));
        stack.pushPose();
        stack.translate(0, -.09f * impact, 0);
        if (t < EntranceScene.BREAK) stack.scale(1.13f - .13f * rise, .035f + .965f * rise, 1.04f);
        super.render(boss, yaw, partial, stack, buffers, light);
        stack.popPose();
    }

    private static void renderDashWings(PoseStack stack, MultiBufferSource buffers, Perpetrator boss, float t) {
        var forward = net.minecraft.world.phys.Vec3.directionFromRotation(0, boss.getYRot());
        var side = new net.minecraft.world.phys.Vec3(forward.z, 0, -forward.x);
        for (int i = 0; i < 19; i++) {
            float wave = i * 2.39996f + t * .65f;
            float lag = (i / 18f) * Math.min(3.4f, .45f + t * .73f);
            float spread = .28f + i * .022f;
            var at = forward.scale(.34 - lag + .18 * Mth.cos(wave)).add(side.scale(Mth.sin(wave) * spread));
            stack.pushPose();
            stack.translate(at.x, .94 + Mth.cos(wave) * spread + .16 * Mth.sin(i * 1.3f), at.z);
            stack.mulPose(Axis.YP.rotationDegrees(180 - boss.getYRot() + 38 * Mth.sin(wave)));
            stack.mulPose(Axis.XP.rotationDegrees(21 + 27 * Mth.cos(wave)));
            float size = .19f + .075f * (i % 4);
            stack.scale(size, size, size);
            ButterflyRenderer.goldWings(stack, buffers, t + i * 4.1f, 1 - i * .028f);
            stack.popPose();
        }
    }

    private static float drop(Perpetrator.Move move, float t) {
        return switch (move) {
            case AIM -> -.13f * EntranceScene.phase(t, 0, 10);
            case HIGH_AIM, BACK_AIM -> -.43f * EntranceScene.phase(t, 0, 17);
            case RETREAT -> -.092f * Mth.sin(Mth.PI * EntranceScene.phase(t, 0, 13));
            case BREAKOUT -> -.21f * EntranceScene.phase(t, 0, 9) * (1 - EntranceScene.phase(t, 10, 17));
            case FLY -> .16f;
            case KNEEL -> -.57f;
            case REARM -> -.57f * (1 - EntranceScene.phase(t, 11, 32));
            case QUAKE -> -.29f * (1 - EntranceScene.phase(t, 41, 57));
            default -> 0;
        };
    }

    private static void renderLiftedTiles(Perpetrator boss, float t, PoseStack stack, MultiBufferSource buffers) {
        var ground = boss.blockPosition().below();
        var renderer = Minecraft.getInstance().getBlockRenderer();
        for (int x = -2; x <= 2; x++) for (int z = -2; z <= 2; z++) {
            if (x*x + z*z > 4) continue;
            var pos = ground.offset(x, 0, z);
            var state = boss.level().getBlockState(pos);
            if (state.isAir() || state.getRenderShape() != net.minecraft.world.level.block.RenderShape.MODEL) continue;
            float life = Mth.clamp((t - (float)Math.sqrt(x*x+z*z)) / 13f, 0, 1);
            if (life <= 0 || life >= 1) continue;
            float lift = Mth.sin(life * Mth.PI);
            stack.pushPose();
            stack.translate(pos.getX() + .5 - boss.getX(), pos.getY() - .12 - boss.getY() + lift * (1.2f + (x*x + z*z) * .16f), pos.getZ() + .5 - boss.getZ());
            stack.mulPose(Axis.XP.rotationDegrees(lift * (z == 0 ? 11 : z * 17)));
            stack.mulPose(Axis.ZP.rotationDegrees(lift * x * 17));
            stack.scale(.87f, .87f, .87f);
            stack.translate(-.5, 0, -.5);
            renderer.renderSingleBlock(state, stack, buffers, net.minecraft.client.renderer.LightTexture.FULL_BRIGHT,
                net.minecraft.client.renderer.texture.OverlayTexture.NO_OVERLAY);
            stack.popPose();
        }
    }

    private static void pool(VertexConsumer out, PoseStack.Pose p, float t) {
        float fade = 1 - EntranceScene.phase(t, EntranceScene.BREAK + 10, EntranceScene.DURATION - 3);
        float spread = Mth.lerp(EntranceScene.phase(t, 1, 32), .25f, 1f);
        for (int ring = 0; ring < 3; ring++) {
            float r = spread * (.72f - ring * .19f), y = .022f + ring * .006f;
            for (int i = 0; i < 20; i++) {
                float a = i * Mth.TWO_PI / 20, b = (i + 1) * Mth.TWO_PI / 20;
                float u = r * (1 + .13f*Mth.sin(3*a + t*.17f + ring) + .08f*Mth.sin(7*a - t*.28f));
                float v = r * (1 + .13f*Mth.sin(3*b + t*.17f + ring) + .08f*Mth.sin(7*b - t*.28f));
                int color = EchoMesh.alpha(ring == 0 ? 0x301224 : ring == 1 ? 0x150819 : 0x08050d, fade * (.48f + ring * .2f));
                EchoMesh.quad(out,p,0,y,0,Mth.cos(a)*u,y,Mth.sin(a)*u,Mth.cos(b)*v,y,Mth.sin(b)*v,0,y,0,color);
            }
        }
    }

    private static void goldMotes(VertexConsumer out, PoseStack stack, float t) {
        float time = t - EntranceScene.BREAK;
        float speed = 1 - (float)Math.exp(-time * .11f);
        float alpha = 1 - EntranceScene.phase(t, EntranceScene.BREAK + 9, EntranceScene.READY);
        for (int i = 0; i < 22; i++) {
            float angle = i * 2.39996f;
            float span = .43f + .19f*(i%5);
            float y = .27f + (i % 7)*.21f;
            stack.pushPose();
            stack.translate(Mth.cos(angle)*(.20f+span*speed), y+(.09f+i%4*.025f)*time-.0044f*time*time,
                Mth.sin(angle)*(.17f+span*speed));
            stack.mulPose(Axis.YP.rotationDegrees(i*49f+time*9));
            stack.mulPose(Axis.ZP.rotationDegrees(i*13f+time*11));
            float w = i < 8 ? .10f : .035f;
            var p = stack.last();
            EchoMesh.quad(out,p,-w,-w,0,w,-w*.5f,0,w*.65f,w*1.5f,0,-w*.1f,w*1.2f,0,
                EchoMesh.alpha(i % 4 == 0 ? 0xffbe42 : 0xc58122, alpha));
            EchoMesh.quad(out,p,w,-w*.5f,.006f,w*1.12f,-w*.44f,.006f,w*.75f,w*1.5f,.006f,w*.65f,w*1.5f,.006f,
                EchoMesh.alpha(0xffeab2, alpha * .67f));
            stack.popPose();
        }
    }

    private static final class EntranceModel extends PlayerModel<Perpetrator> {
        EntranceModel(ModelPart root) { super(root, true); }
        @Override public void setupAnim(Perpetrator boss, float limb, float amount, float age, float yaw, float pitch) {
            for (var part : new ModelPart[]{body, head, hat, leftArm, rightArm, leftLeg, rightLeg}) part.resetPose();
            setAllVisible(true);
            super.setupAnim(boss, limb, amount, age, yaw, pitch);
            if (boss.intro() <= 0) {
                float t = boss.poseTime(Mth.frac(age));
                float blend = EntranceScene.phase(t, 0, boss.move() == Perpetrator.Move.GUARD ? 2 : 5);
                if (blend < 1 && boss.previousMove() != boss.move()) {
                    angles(restAngles);
                    combatPose(boss.previousMove(), Math.max(0, boss.previousAge() - 2));
                    angles(priorAngles);
                    loadAngles(restAngles, restAngles, 1);
                    combatPose(boss.previousMove(), boss.previousAge());
                    angles(oldAngles);
                    float carry = Math.min(2.5f, t * .78f);
                    for (int i = 0; i < oldAngles.length; i++)
                        oldAngles[i] += Mth.clamp((oldAngles[i] - priorAngles[i]) * carry, -.32f, .32f);
                    loadAngles(restAngles, restAngles, 1);
                    combatPose(boss.move(), t);
                    angles(newAngles);
                    loadAngles(oldAngles, newAngles, blend);
                } else combatPose(boss.move(), t);
                if(boss.scene()) DramaVisual.pose(boss,t,this);
                if(boss.move()==Perpetrator.Move.QUAKE || boss.previousMove()==Perpetrator.Move.QUAKE && blend<1){
                    // Rotate around the pelvis, not the vanilla neck pivot. Carry both shoulders with the chest.
                    float lean=body.xRot, twist=body.yRot;
                    float depth=-12*Mth.sin(lean);
                    body.setPos(depth*Mth.sin(twist),12-12*Mth.cos(lean),depth*Mth.cos(twist));
                    head.setPos(body.x,body.y,body.z);
                    for(var arm:new ModelPart[]{leftArm,rightArm}){
                        float side=arm==leftArm?5:-5;
                        arm.setPos(body.x+side*Mth.cos(twist)+2*Mth.sin(lean)*Mth.sin(twist),body.y+2*Mth.cos(lean),
                            body.z-side*Mth.sin(twist)+2*Mth.sin(lean)*Mth.cos(twist));
                    }
                }
                copyClothes();
                if(SceneRig.articulated(boss)){
                    rightArm.visible=leftArm.visible=rightLeg.visible=leftLeg.visible=false;
                    rightSleeve.visible=leftSleeve.visible=rightPants.visible=leftPants.visible=false;
                }
                return;
            }
            float t = elapsed(boss, Mth.frac(age));
            float rise = EntranceScene.phase(t, EntranceScene.FORM, EntranceScene.BREAK - 4);
            float shock = EntranceScene.phase(t, EntranceScene.BREAK - 1, EntranceScene.BREAK + 4)
                * (1 - EntranceScene.phase(t, EntranceScene.BREAK + 5, EntranceScene.DRAW));
            float grip = EntranceScene.phase(t, EntranceScene.BREAK + 3, EntranceScene.DRAW);
            float draw = EntranceScene.phase(t, EntranceScene.DRAW, EntranceScene.DRAW + 11);
            float ready = EntranceScene.phase(t, EntranceScene.DRAW + 12, EntranceScene.DURATION);
            body.xRot = .37f*(1-rise) + .17f*shock;
            body.yRot = -.28f*grip*(1-draw) + .25f*draw*(1-ready);
            head.xRot = .58f*(1-rise) - .14f*shock;
            head.yRot = -.15f*draw*(1-ready);
            rightArm.xRot = Mth.lerp(ready, Mth.lerp(draw, Mth.lerp(rise,-.9f,-.10f)-.93f*grip, -1.32f), 0);
            rightArm.yRot = Mth.lerp(ready, Mth.lerp(draw,-.87f*grip,.72f), 0);
            rightArm.zRot = Mth.lerp(ready, Mth.lerp(draw,.06f-.24f*grip + .48f*shock,.92f), 0);
            leftArm.xRot = -.56f*(1-rise)-.28f*grip*(1-ready);
            leftArm.zRot = -.41f*shock-.30f*draw*(1-ready);
            leftLeg.xRot = .21f*(1-rise)+.15f*shock;
            rightLeg.xRot = -.27f*(1-rise)-.09f*shock;
            copyClothes();
            if(SceneRig.articulated(boss)){
                rightArm.visible=leftArm.visible=rightLeg.visible=leftLeg.visible=false;
                rightSleeve.visible=leftSleeve.visible=rightPants.visible=leftPants.visible=false;
            }
        }
        private void copyClothes() {
            hat.copyFrom(head); jacket.copyFrom(body);
            leftSleeve.copyFrom(leftArm); rightSleeve.copyFrom(rightArm);
            leftPants.copyFrom(leftLeg); rightPants.copyFrom(rightLeg);
        }
        private final float[] restAngles = new float[18], priorAngles = new float[18], oldAngles = new float[18], newAngles = new float[18];
        private ModelPart[] joints;
        private void angles(float[] result) {
            if (joints == null) joints = new ModelPart[]{body, head, rightArm, leftArm, rightLeg, leftLeg};
            for (int i = 0; i < joints.length; i++) {
                result[i * 3] = joints[i].xRot; result[i * 3 + 1] = joints[i].yRot; result[i * 3 + 2] = joints[i].zRot;
            }
        }
        private void loadAngles(float[] from, float[] to, float t) {
            for (int i = 0; i < joints.length; i++) {
                joints[i].xRot = Mth.lerp(t, from[i * 3], to[i * 3]);
                joints[i].yRot = Mth.lerp(t, from[i * 3 + 1], to[i * 3 + 1]);
                joints[i].zRot = Mth.lerp(t, from[i * 3 + 2], to[i * 3 + 2]);
            }
        }
        private void combatPose(Perpetrator.Move move, float t) {
            if (move == Perpetrator.Move.IDLE) {
                float breath = .03f * Mth.sin(t * .28f);
                rightArm.xRot = rightArm.xRot * .56f - .44f + breath;
                rightArm.zRot = .23f;
                leftArm.xRot = leftArm.xRot * .65f - .19f - breath;
                return;
            }
            rightLeg.xRot = leftLeg.xRot = 0;
            rightArm.xRot = -.51f; rightArm.yRot = -.15f; rightArm.zRot = .24f;
            leftArm.xRot = -.34f; leftArm.zRot = -.18f; head.xRot = 0;
            switch (move) {
                case AIM, HIGH_AIM, BACK_AIM -> {
                    boolean low = move != Perpetrator.Move.AIM;
                    int duration = low ? Perpetrator.HIGH_AIM_TICKS : Perpetrator.AIM_TICKS;
                    float load = EntranceScene.phase(t, 0, low ? 17 : 10);
                    float drive = EntranceScene.phase(t, duration - 5, duration);
                    body.xRot = (low ? .88f : .38f) * load + .18f * drive;
                    body.yRot = -.52f * load + .38f * drive;
                    head.xRot = -.62f * load * (low ? 1 : .44f);
                    head.yRot -= .45f * body.yRot;
                    rightArm.xRot = -.51f + .58f * load - 1.27f * drive;
                    rightArm.yRot = -.15f - .73f * load + .36f * drive;
                    rightArm.zRot = .24f + .23f * load;
                    leftArm.xRot = -.34f - (low ? 1.12f : .53f) * load;
                    leftArm.zRot = -.18f - .25f * load;
                    leftLeg.xRot = -(low ? 1.08f : .71f) * load;
                    rightLeg.xRot = (low ? .77f : .55f) * load - .36f * drive;
                }
                case BACK_SHADOW -> {
                    body.xRot = .88f; head.xRot = -.39f;
                    leftArm.xRot = -1.12f; rightArm.xRot = -.82f;
                    leftLeg.xRot = -.79f; rightLeg.xRot = .55f;
                }
                case BACK_GRAB -> {
                    float reach = EntranceScene.phase(t, 1, 8);
                    float hold = EntranceScene.phase(t, 8, 16);
                    float coil = EntranceScene.phase(t, 17, 24);
                    float kick = EntranceScene.phase(t, 24, Perpetrator.GRAB_KICK);
                    leftArm.xRot = -.34f - 1.08f * reach - .21f * hold + .62f * kick;
                    leftArm.yRot = .59f * reach - .37f * kick;
                    rightArm.xRot = -.51f + .54f * reach + .49f * coil;
                    rightArm.zRot = .24f + .34f * coil;
                    body.xRot = .24f * hold - .32f * kick;
                    body.yRot = -.18f * reach + .98f * coil - .27f * kick;
                    body.zRot = -.24f * kick;
                    head.yRot -= .68f * coil;
                    leftLeg.xRot = -.15f + .35f * kick;
                    rightLeg.xRot = .71f * coil - 2.23f * kick;
                    rightLeg.yRot = .52f * coil - .37f * kick;
                }
                case BREAKOUT -> {
                    float coil = EntranceScene.phase(t, 0, 9);
                    float burst = EntranceScene.phase(t, 9, Perpetrator.BREAKOUT_HIT + 1);
                    float settle = 1 - EntranceScene.phase(t, 15, 29);
                    body.xRot = (.59f * coil - .86f * burst) * settle;
                    head.xRot = (.28f * coil - .46f * burst) * settle;
                    rightArm.xRot = -.51f - (.66f * coil + .9f * burst) * settle;
                    leftArm.xRot = -.34f - (.71f * coil + .84f * burst) * settle;
                    rightArm.zRot = .24f + .91f * burst * settle;
                    leftArm.zRot = -.18f - .91f * burst * settle;
                    leftLeg.xRot = -.48f * coil * settle; rightLeg.xRot = .27f * coil * settle;
                }
                case GRAB -> {
                    float parry = EntranceScene.phase(t, 0, 5) * (1 - EntranceScene.phase(t, 6, 12));
                    float thrust = EntranceScene.phase(t, 5, Perpetrator.GRAB_PIERCE);
                    float lift = EntranceScene.phase(t, Perpetrator.GRAB_PIERCE, 19);
                    float turn = EntranceScene.phase(t, 19, 25);
                    float kick = EntranceScene.phase(t, 25, Perpetrator.GRAB_KICK);
                    leftArm.xRot = -.34f - .92f * parry + .46f * turn;
                    leftArm.yRot = .65f * parry - .47f * turn;
                    leftArm.zRot = -.18f - .45f * parry - .36f * kick;
                    rightArm.xRot = Mth.lerp(turn, -.64f - .85f * thrust - .68f * lift, .53f);
                    rightArm.yRot = -.12f + .39f * turn;
                    rightArm.zRot = .12f + .63f * turn;
                    body.yRot = -.25f - .14f * thrust + 1.56f * turn - .22f * kick;
                    body.xRot = .12f * thrust - .26f * kick;
                    body.zRot = -.26f * kick;
                    head.yRot = -.86f * turn;
                    rightLeg.xRot = .19f * turn - 1.85f * kick;
                    rightLeg.yRot = .77f * turn - .61f * kick;
                    rightLeg.zRot = .13f * turn + .22f * kick;
                    leftLeg.xRot = -.16f + .35f * kick;
                    leftLeg.yRot = .52f * turn;
                }
                case WIPE -> {
                    float finishKick = 1 - EntranceScene.phase(t, 0, 7);
                    float wipe = EntranceScene.phase(t, 3, 9) * (1 - EntranceScene.phase(t, 32, 40));
                    float stroke = EntranceScene.phase(t, 9, 25) * (1 - EntranceScene.phase(t, 27, 36));
                    body.yRot = .92f * finishKick - .23f * wipe;
                    body.xRot = -.13f * finishKick + .12f * wipe;
                    head.xRot = .31f * wipe;
                    rightArm.xRot = -.51f - .39f * wipe + .48f * finishKick;
                    rightArm.yRot = -.15f - .58f * wipe + .96f * stroke;
                    rightArm.zRot = .24f + .31f * wipe - .37f * stroke;
                    leftArm.xRot = -.34f - .95f * wipe;
                    leftArm.yRot = .56f * wipe;
                    leftArm.zRot = -.18f - .39f * wipe;
                    rightLeg.xRot = -1.42f * finishKick;
                    leftLeg.xRot = .2f * finishKick;
                }
                case LIFT -> {
                    float sweep = EntranceScene.phase(t, 4, 9), rest = EntranceScene.phase(t, 12, 19);
                    float follow = EntranceScene.phase(t, 7, 11) * (1 - rest);
                    rightArm.xRot = Mth.lerp(rest, .47f - 2.74f * sweep, -.45f) - .29f * follow;
                    rightArm.zRot = .42f + sweep * .53f * (1 - rest);
                    body.xRot = .34f * (1 - sweep) - .17f * follow;
                    body.yRot = -.28f * (1 - sweep) + .37f * follow;
                    leftLeg.xRot = -.41f * sweep * (1 - rest); rightLeg.xRot = .32f * follow;
                }
                case BLOSSOM -> {
                    float a = t < 8 ? -.64f : Mth.sin((t - 8) * 1.63f);
                    float end = 1 - EntranceScene.phase(t, 22, 26);
                    rightArm.xRot = -.90f - .99f * a * end; rightArm.yRot = -.42f + .9f * a * end;
                    rightArm.zRot = .53f + .38f * Mth.cos(t * 1.63f) * end; body.yRot = .39f * a * end;
                }
                case DASH -> {
                    float reach = EntranceScene.phase(t, 0, 3);
                    body.xRot = .44f; rightArm.xRot = -1.47f * reach; rightArm.zRot = .84f;
                    leftArm.xRot = .68f; rightLeg.xRot = -.64f; leftLeg.xRot = .43f;
                }
                case SPIN -> {
                    float tuck = t < 11 ? Mth.sin(Mth.PI * EntranceScene.phase(t, 3, 11)) : 0;
                    body.xRot = .25f * tuck; head.xRot = .42f * tuck;
                    rightArm.xRot = -1.36f - .65f * tuck; rightArm.zRot = .58f; leftArm.xRot = -.51f - .38f * tuck;
                    rightLeg.xRot = -.72f * tuck; leftLeg.xRot = -.47f * tuck;
                }
                case RECOVER -> {
                    float settle = 1 - EntranceScene.phase(t, 0, 13);
                    body.xRot = .22f * settle; leftLeg.xRot = -.24f * settle; rightArm.xRot = -.47f - .62f * settle;
                }
                case RETREAT -> {
                    float push = Mth.sin(Mth.PI * EntranceScene.phase(t, 0, 12));
                    body.xRot = -.22f * push; head.xRot = .08f * push;
                    rightLeg.xRot = .49f * push; leftLeg.xRot = -.40f * push;
                    rightArm.xRot = -.70f; rightArm.yRot = -.31f; leftArm.xRot = -.65f * push;
                }
                case GUARD -> {
                    rightArm.xRot = -1.29f; rightArm.yRot = -.8f; rightArm.zRot = .51f;
                    leftArm.xRot = -.99f; leftArm.yRot = .58f; leftArm.zRot = -.38f;
                    body.xRot = .17f; leftLeg.xRot = -.29f; rightLeg.xRot = .17f;
                }
                case READ_STANCE -> {
                    float push = 1 - EntranceScene.phase(t, 4, 12);
                    body.xRot = .20f - .39f * push; body.yRot = -.31f; head.xRot = .17f;
                    rightArm.xRot = -.96f; rightArm.yRot = -.76f; leftArm.xRot = -.55f; leftArm.zRot = -.21f;
                    leftLeg.xRot = -.27f - .28f * push; rightLeg.xRot = .21f + .23f * push;
                }
                case GRID_WINDUP -> {
                    float crouch = EntranceScene.phase(t, 0, 8);
                    body.xRot = .39f * crouch; body.yRot = -.37f * crouch; head.xRot = .15f * crouch;
                    rightArm.xRot = -1.04f; rightArm.yRot = -.64f; leftArm.xRot = -.58f;
                    leftLeg.xRot = -.47f * crouch; rightLeg.xRot = .32f * crouch;
                }
                case READ_LEAP -> {
                    float jump = EntranceScene.phase(t, 0, 7);
                    body.xRot = -.23f * jump; rightArm.xRot = -1.95f * jump; leftArm.xRot = -.92f * jump;
                    leftLeg.xRot = -.76f * jump; rightLeg.xRot = .36f * jump;
                }
                case WAVE -> {
                    float slash = EntranceScene.phase(t, 0, 5), settle = EntranceScene.phase(t, 7, 18);
                    body.yRot = Mth.lerp(settle, -.67f + slash * 1.41f, -.03f);
                    rightArm.yRot = Mth.lerp(settle, -.96f + slash * 2.05f, -.15f);
                    rightArm.xRot = Mth.lerp(settle, -1.24f, -.51f);
                    leftLeg.xRot = -.35f * slash * (1 - settle);
                }
                case CHOP -> {
                    float chop = EntranceScene.phase(t, 3, 8), settle = EntranceScene.phase(t, 9, 19);
                    rightArm.xRot = Mth.lerp(settle, -2.72f + 3f * chop, -.51f);
                    body.xRot = (-.15f + .54f * chop) * (1 - settle);
                    head.xRot = .22f * chop * (1 - settle);
                    leftLeg.xRot = -.49f * chop * (1 - settle); rightLeg.xRot = .25f * chop * (1 - settle);
                }
                case QUAKE_JUMP -> { body.xRot = -Mth.sin(t * .21f) * .76f; rightArm.xRot = -2.5f; leftLeg.xRot = -.87f; rightLeg.xRot = .55f; }
                case QUAKE -> {
                    float pull = EntranceScene.phase(t, 34, 45);
                    float stand = EntranceScene.phase(t, 41, 57);
                    float ready = EntranceScene.phase(t, 49, 60);
                    body.xRot = (.53f + .13f * DramaVisual.pulse(t,22,33,35,44)) * (1 - stand); body.yRot = -.24f * pull * (1 - ready);
                    rightArm.xRot = Mth.lerp(ready, -1.02f - .94f * pull, -.51f);
                    rightArm.yRot = -.35f * (1 - ready); rightArm.zRot = .27f + .43f * pull * (1 - ready);
                    leftArm.xRot = -.34f - .43f * pull * (1 - ready);
                    leftLeg.xRot = -.47f * (1 - stand); rightLeg.xRot = .22f * (1 - stand);
                    head.xRot = .31f * (1 - stand);
                }
                case STAGGER -> {
                    float recoil = (1 - EntranceScene.phase(t, 6, 20));
                    float brace = EntranceScene.phase(t, 9, 22) * (1 - EntranceScene.phase(t, 41, 60));
                    body.xRot = -.20f * recoil + .27f * brace; head.xRot = .23f * brace;
                    rightArm.xRot = -.58f - 1.13f * recoil; leftArm.zRot = -.27f - .67f * recoil;
                    leftLeg.xRot = .22f * brace + .18f * recoil; rightLeg.xRot = -.19f * brace - .14f * recoil;
                }
                case FLY -> {
                    float drag = .10f * Mth.sin(t * .58f);
                    body.xRot = -.04f; head.xRot = .70f;
                    rightArm.xRot = -1.32f + drag; leftArm.xRot = -1.16f - drag;
                    rightArm.zRot = .29f; leftArm.zRot = -.32f;
                    rightLeg.xRot = -.68f - drag; leftLeg.xRot = -.58f + drag;
                }
                case KNEEL, REARM -> {
                    float down = move == Perpetrator.Move.KNEEL ? EntranceScene.phase(t, 0, 7) : 1 - EntranceScene.phase(t, 11, 32);
                    body.xRot = .36f * down; head.xRot = .70f * down;
                    leftLeg.xRot = -1.28f * down; rightLeg.xRot = -1.51f * down;
                    leftLeg.zRot = -.25f * down; rightLeg.zRot = .25f * down;
                    rightArm.xRot = move == Perpetrator.Move.REARM ? -.4f - 1.40f * EntranceScene.phase(t, 7, 19) : -.22f;
                }
                case FAN, CAST -> {
                    float release=move==Perpetrator.Move.FAN?Perpetrator.FAN_RELEASE:Perpetrator.CAST_RELEASE;
                    float tuck=DramaVisual.pulse(t,0,3,7,10);
                    float lift=EntranceScene.phase(t,5,release-2);
                    float cut=EntranceScene.phase(t,release-2,release+1);
                    float returnArm=1-EntranceScene.phase(t,release+1,release+5);
                    float reach = move == Perpetrator.Move.FAN ? 1f : .48f;
                    body.yRot = (.57f * lift - 1.1f * cut) * returnArm;
                    body.xRot = (-.18f * lift + .48f * cut) * returnArm;
                    head.xRot = (-.24f * lift + .50f * cut) * returnArm;
                    rightArm.xRot = -.51f + (-2.2f * lift + 2.6f * cut) * returnArm;
                    rightArm.zRot = .24f + .78f * reach * (lift - cut) * returnArm;
                    leftArm.xRot = -.34f - 1.15f * (lift - cut) * returnArm;
                    leftArm.zRot = -.18f - 1.1f * reach * (lift - cut) * returnArm;
                    leftLeg.xRot = -.38f * lift * returnArm-1.76f*tuck;
                    rightLeg.xRot = .28f * lift * returnArm-1.46f*tuck;
                    head.xRot+=.81f*tuck;rightArm.xRot-=1.23f*tuck;leftArm.xRot-=1.02f*tuck;
                }
                case FINALE -> {
                    float weight = EntranceScene.phase(t, 1, 16) * (1 - EntranceScene.phase(t, 31, 44));
                    head.xRot = .57f * weight; body.xRot = .36f * weight; leftArm.xRot = -.70f * weight;
                    rightArm.xRot = -2.16f * EntranceScene.phase(t, 19, 32) * (1 - EntranceScene.phase(t, 34, 44));
                }
                default -> {}
            }
        }
    }
}
