package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import java.util.HashMap;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.HumanoidArm;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;

final class SongVisual {
    private static final ResourceLocation PAPER = GeneratedMod.id("textures/gui/floating_song.png");
    private static final ResourceLocation MOTH = GeneratedMod.id("textures/gui/red_butterfly.png");
    private static final ResourceLocation BOOK = GeneratedMod.id("textures/item/paranoia_score.png");
    private static final Map<Integer, Show> SHOWS = new HashMap<>();
    private static ClientLevel level;

    private SongVisual() {}

    static void accept(ClientLevel current, EchoNetwork.Song packet) {
        selectLevel(current);
        if (current == null) return;
        SHOWS.compute(packet.entityId(), (id, old) -> old != null && old.serverStart == packet.start()
            ? old : new Show(packet.start(), current.getGameTime() - packet.elapsed(), packet.offhand(), motes(id * 31L + packet.start())));
    }

    private static void selectLevel(ClientLevel current) {
        if (level != current) { SHOWS.clear(); level = current; }
    }

    static void render(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_PARTICLES) return;
        var mc = Minecraft.getInstance();
        selectLevel(mc.level);
        if (level == null || SHOWS.isEmpty()) return;
        var buffers = mc.renderBuffers().bufferSource();
        var poses = event.getPoseStack();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(false);
        long now = level.getGameTime();
        var camera = event.getCamera();
        SHOWS.values().removeIf(show -> now - show.start > SongRitual.DURATION + 3);
        for (var entry : SHOWS.entrySet()) {
            if (!(level.getEntity(entry.getKey()) instanceof Player player) || !player.isAlive()) continue;
            var show = entry.getValue();
            float age = now - show.start + partial;
            if (age < 0 || age >= SongRitual.DURATION) continue;
            Vec3 eye = player.getEyePosition(partial);
            float yaw = Mth.rotLerp(partial, player.yRotO, player.getYRot()) * Mth.DEG_TO_RAD;
            Vec3 right = new Vec3(-Math.cos(yaw), 0, -Math.sin(yaw));
            Vec3 forward = player.getViewVector(partial);
            boolean rightHand = (player.getMainArm() == HumanoidArm.RIGHT) != show.offhand;
            Vec3 hand = eye.add(forward.scale(0.58)).add(right.scale(rightHand ? 0.30 : -0.30)).add(0, -0.34, 0);
            Vec3 hover = eye.add(forward.scale(1.55)).add(0, -0.09 + 0.045 * Math.sin(age * 0.15), 0);
            if (age < 55) {
                float flying = smooth(age / 17);
                Vec3 p = hand.lerp(hover, flying).add(0, 0.15 * Math.sin(Math.PI * flying), 0);
                place(poses, camera.getPosition(), p, camera.rotation());
                var out = buffers.getBuffer(RenderType.entityTranslucent(PAPER));
                float burn = Mth.clamp((age - 19) / 36, 0, 1);
                float flicker = (float) (0.5 + 0.5 * Math.sin(age * 0.43));
                int frame = Math.min(3, Math.round(flicker * 3));
                for (int col = 0; col < 32; col++) {
                    float u0 = col / 32f, u1 = (col + 1) / 32f;
                    float cut = Mth.clamp(burn * 1.28f - 0.14f + 0.07f * Mth.sin(col * 1.7f) + 0.045f * Mth.sin(col * 0.61f), 0, 1);
                    float edge = 1 - cut;
                    if (edge <= 0) continue;
                    float left = (u0 - 0.5f) * 0.67f, rightEdge = (u1 - 0.5f) * 0.67f;
                    float rim = cut > 0 ? Math.min(0.10f, edge) : 0;
                    float inner = edge - rim;
                    if (inner > 0) strip(poses, out, left, rightEdge, 0.335f, (0.5f - inner) * 0.67f,
                        u0, u1, frame / 4f, (frame + inner) / 4f, 255, 255, 255, 255);
                    if (rim > 0) strip(poses, out, left, rightEdge, (0.5f - inner) * 0.67f, (0.5f - edge) * 0.67f,
                        u0, u1, (frame + inner) / 4f, (frame + edge) / 4f, 255, 95 + (col * 19 % 90), 25, 255);
                }
                poses.popPose();
                buffers.endBatch(RenderType.entityTranslucent(PAPER));
            }
            var moths = buffers.getBuffer(RenderType.entityTranslucent(MOTH));
            for (var mote : show.motes) {
                float progress = (age - mote.born) / (mote.arrives - mote.born);
                if (progress < 0 || progress >= 1) continue;
                float arc = Mth.sin(progress * Mth.PI);
                float burnHeight = Mth.clamp((mote.born - 20) / 34, 0, 1);
                double curl = age * 0.29 + mote.phase;
                Vec3 from = hover.add(right.scale(mote.source)).add(0, -0.21 + 0.39 * burnHeight, 0);
                Vec3 to = hand.lerp(hand.add(0, 0.06, 0), progress);
                Vec3 spot = from.lerp(to, smooth(progress)).add(right.scale(Math.cos(curl) * arc * mote.swirl))
                    .add(forward.scale(Math.sin(curl) * arc * mote.swirl)).add(0, arc * (0.18 + mote.swirl * 0.55), 0);
                place(poses, camera.getPosition(), spot, camera.rotation());
                float width = mote.scale * (0.28f + 0.72f * Math.abs(Mth.sin(age * 1.15f + mote.phase)));
                strip(poses, moths, -width, width, mote.scale, -mote.scale, 0, 1, 0, 1, 255, 215, 225,
                    Math.min(255, (int) (400 * (1 - progress))));
                poses.popPose();
            }
            buffers.endBatch(RenderType.entityTranslucent(MOTH));
            if (age >= 57) {
                place(poses, camera.getPosition(), hand.add(0, 0.04, 0), camera.rotation());
                float scale = 0.16f * smooth((age - 57) / 13);
                strip(poses, buffers.getBuffer(RenderType.entityTranslucent(BOOK)), -scale, scale, scale, -scale,
                    0, 1, 0, 1, 255, 255, 255, (int)(255 * smooth((age - 57) / 10)));
                poses.popPose();
                buffers.endBatch(RenderType.entityTranslucent(BOOK));
            }
        }
    }

    private static void place(PoseStack poses, Vec3 camera, Vec3 p, org.joml.Quaternionf rotation) {
        poses.pushPose();
        poses.translate(p.x - camera.x, p.y - camera.y, p.z - camera.z);
        poses.mulPose(rotation);
    }

    private static float smooth(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }

    private static void strip(PoseStack pose, VertexConsumer out, float l, float r, float top, float bottom,
                              float u0, float u1, float v0, float v1, int red, int green, int blue, int alpha) {
        vertex(pose, out, l, top, u0, v0, red, green, blue, alpha);
        vertex(pose, out, l, bottom, u0, v1, red, green, blue, alpha);
        vertex(pose, out, r, bottom, u1, v1, red, green, blue, alpha);
        vertex(pose, out, r, top, u1, v0, red, green, blue, alpha);
    }

    private static void vertex(PoseStack pose, VertexConsumer out, float x, float y, float u, float v, int r, int g, int b, int a) {
        out.addVertex(pose.last(), x, y, 0).setColor(r, g, b, a).setUv(u, v)
            .setOverlay(OverlayTexture.NO_OVERLAY).setLight(LightTexture.FULL_BRIGHT).setNormal(pose.last(), 0, 0, 1);
    }

    private static Mote[] motes(long seed) {
        var random = new Random(seed);
        var motes = new Mote[88];
        for (int i = 0; i < motes.length; i++) {
            float born = 21 + 32 * random.nextFloat();
            float arrives = Math.max(born + 11, 54 + random.nextFloat() * 17);
            motes[i] = new Mote(born, arrives, (random.nextFloat() - 0.5f) * 0.42f,
                0.09f + random.nextFloat() * 0.42f, random.nextFloat() * Mth.TWO_PI, 0.018f + 0.034f * random.nextFloat());
        }
        return motes;
    }

    private record Mote(float born, float arrives, float source, float swirl, float phase, float scale) {}
    private record Show(long serverStart, long start, boolean offhand, Mote[] motes) {}
}
