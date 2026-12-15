package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.GlStateBackup;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;
import org.lwjgl.opengl.GL11;

final class WhisperVisual {
    private static final int LINES = 18;
    private static final int BOSS_TITLE = LINES;
    private static final String[] BOSS_LINES = {"加害者", "混沌中的凶手", "遵从了风声鹤唳者的妄想而来", "没有用的，主人……", "人生……层层叠叠……", "你根本没有解决最重要的事情……", "所以我们……还会再见的……"};
    private static final int WHISPER_WIDTH = 384, ROW_HEIGHT = 48;
    private static final int ATLAS_WIDTH = 640, BOSS_ROW_HEIGHT = 128;
    private static final int ATLAS_HEIGHT = BOSS_TITLE * ROW_HEIGHT + BOSS_LINES.length * BOSS_ROW_HEIGHT;
    private static final float BOSS_GLYPH_SCALE = 4f;
    private static final int PADDING = 14;
    private static final float FADE_IN = 9, DISSOLVE_START = 27, DISSOLVE_LENGTH = 17, LIFETIME = 59;
    private static final Random RANDOM = new Random();
    private static final ArrayList<Whisper> ACTIVE = new ArrayList<>(5);
    private static final int[] INK_WIDTH = new int[BOSS_TITLE + BOSS_LINES.length];
    private static ClientLevel level;
    private static TextureTarget atlas;
    private static ShaderInstance shader;
    private static boolean queued, atlasDirty = true, failed;
    private static float cadence, nextBeat = 0.70f;
    private static int previous = -1;

    private WhisperVisual() {}

    static void registerShader(RegisterShadersEvent event) throws IOException {
        event.registerShader(new ShaderInstance(event.getResourceProvider(), GeneratedMod.id("whisper"),
            DefaultVertexFormat.POSITION_TEX_COLOR), loaded -> shader = loaded);
    }

    static void invalidate() {
        atlasDirty = true;
        failed = false;
    }

    static void clear() {
        ACTIVE.clear();
        queued = false;
        cadence = 0;
        nextBeat = 0.70f;
        previous = -1;
    }

    private static void selectLevel(ClientLevel current) {
        if (level != current) {
            clear();
            level = current;
        }
    }

    static void tick(ClientLevel current, boolean eligible, float sanity, int clock) {
        selectLevel(current);
        if (current == null || !eligible || sanity <= 0 || sanity >= 100) {
            clear();
            return;
        }
        ACTIVE.removeIf(whisper -> clock - whisper.start >= LIFETIME);
        // Integrating the rate makes a sudden SAN drop affect the very next appearance.
        float loss = 1 - sanity / 100;
        cadence += Mth.lerp(loss * loss, 1f / 120, 1f / 15);
        if (cadence >= nextBeat) {
            cadence -= nextBeat;
            nextBeat = 0.83f + RANDOM.nextFloat() * 0.34f;
            queued = true;
        }
    }

    static void render(RenderLevelStageEvent event, boolean equipped, float sanity, float shown, int clock, int freeze) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_LEVEL) return;
        var mc = Minecraft.getInstance();
        selectLevel(mc.level);

        if (level == null || mc.player == null || !mc.player.isAlive() || failed || shader == null) return;
        var bosses = level.getEntitiesOfClass(Perpetrator.class, mc.player.getBoundingBox().inflate(60),
            boss -> boss.isAlive() && (boss.intro() > 0 || boss.move() != Perpetrator.Move.IDLE));
        boolean whispers = equipped && !mc.options.hideGui && sanity > 0 && sanity < 100 && (queued || !ACTIVE.isEmpty());
        var skills=level.getEntitiesOfClass(InkEcho.class,mc.player.getBoundingBox().inflate(36),
            fx->fx.warning()||fx.kind()==InkEcho.STEP||fx.kind()==InkEcho.BLOOM||fx.kind()==InkEcho.FAN_AIM||fx.kind()==InkEcho.CAST_AIM);
        if (!whispers && bosses.isEmpty() && skills.isEmpty() && EchoClient.shadowAge(0) < 0) return;

        var state = new GlStateBackup();
        var previousShader = RenderSystem.getShader();
        int previousTexture = RenderSystem.getShaderTexture(0);
        RenderSystem.backupGlState(state);
        try {
            if (atlasDirty) bakeAtlas(mc);
            if (queued) {
                queued = false;
                spawn(event.getCamera(), clock);
            }

            RenderSystem.enableDepthTest();
            RenderSystem.depthFunc(GL11.GL_LEQUAL);
            RenderSystem.depthMask(false);
            RenderSystem.disableCull();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
            RenderSystem.setShader(() -> shader);
            RenderSystem.setShaderTexture(0, atlas.getColorTextureId());

            float time = clock + event.getPartialTick().getGameTimeDeltaPartialTick(false);
            float loss = Mth.clamp(1 - shown / 100, 0, 1);
            float motion = mc.options.screenEffectScale().get().floatValue();
            var camera = event.getCamera();
            shader.safeGetUniform("GoldTime").set(-1f);
            shader.safeGetUniform("Ribbon").set(0f, 0f);
            if (whispers) {
                shader.safeGetUniform("Collapse").set(0f);
                for (Whisper whisper : ACTIVE) draw(whisper, camera, event.getModelViewMatrix(), time - whisper.start, loss, motion);
            }
            for (var boss : bosses) {
                if (boss.move()==Perpetrator.Move.RELIC) {
                    drawRelicGlow(camera,event.getModelViewMatrix(),boss,time-clock);
                    if(boss.moveAge()>0) drawBossTitle(camera,event.getModelViewMatrix(),boss,time-clock);
                } else if (boss.intro()>0) drawBossTitle(camera,event.getModelViewMatrix(),boss,time-clock);
                else GoldCombatVisual.draw(shader, camera, event.getModelViewMatrix(), boss, time - clock);
            }
            for(var fx:skills)GoldCombatVisual.dao(shader,camera,event.getModelViewMatrix(),fx,time-clock);
            GoldCombatVisual.shadow(shader, camera, event.getModelViewMatrix(), time - clock);
        } catch (RuntimeException error) {
            failed = true;
            clear();
            LogUtils.getLogger().error("Could not render the world whispers", error);
        } finally {
            RenderSystem.setShaderTexture(0, previousTexture);
            RenderSystem.setShader(() -> previousShader);
            RenderSystem.restoreGlState(state);
        }
    }

    // The atlas is drawn with Minecraft's current font, so language packs and resource-pack fonts still work.
    private static void bakeAtlas(Minecraft mc) {
        var projection = RenderSystem.getProjectionMatrix();
        var sorting = RenderSystem.getVertexSorting();
        var modelView = RenderSystem.getModelViewStack();
        var color = RenderSystem.getShaderColor().clone();
        float fogStart = RenderSystem.getShaderFogStart(), fogEnd = RenderSystem.getShaderFogEnd();
        modelView.pushMatrix().identity();
        try (var storage = new ByteBufferBuilder(32768)) {
            if (atlas == null) {
                atlas = new TextureTarget(ATLAS_WIDTH, ATLAS_HEIGHT, false, Minecraft.ON_OSX);
                atlas.setFilterMode(GL11.GL_LINEAR);
                atlas.setClearColor(0, 0, 0, 0);
            }
            atlas.clear(Minecraft.ON_OSX);
            atlas.bindWrite(true);
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setProjectionMatrix(new Matrix4f().setOrtho(0, ATLAS_WIDTH, ATLAS_HEIGHT, 0, -100, 100),
                VertexSorting.ORTHOGRAPHIC_Z);
            RenderSystem.setShaderColor(1, 1, 1, 1);
            RenderSystem.setShaderFogStart(10_000);
            RenderSystem.setShaderFogEnd(20_000);
            var buffer = MultiBufferSource.immediate(storage);
            for (int i = 0; i < INK_WIDTH.length; i++) {
                var line = i >= BOSS_TITLE ? Component.literal(BOSS_LINES[i - BOSS_TITLE]) : Component.translatable(
                    "relic." + GeneratedMod.MOD_ID + ".whisper." + i);
                var glyphs = line.getVisualOrderText();
                int width = Math.max(1, mc.font.width(glyphs));
                boolean boss = i >= BOSS_TITLE;
                int rowHeight = boss ? BOSS_ROW_HEIGHT : ROW_HEIGHT;
                int rowY = boss ? BOSS_TITLE * ROW_HEIGHT + (i - BOSS_TITLE) * BOSS_ROW_HEIGHT : i * ROW_HEIGHT;
                float scale = boss ? Math.min(BOSS_GLYPH_SCALE, (ATLAS_WIDTH - PADDING * 2f) / width)
                    : Math.min(1.7f, (WHISPER_WIDTH - PADDING * 2f) / width);
                INK_WIDTH[i] = Mth.ceil(width * scale);
                var transform = new Matrix4f().translation(PADDING, Math.round(rowY + (rowHeight - mc.font.lineHeight * scale) / 2), 0)
                    .scale(scale, scale, 1);
                mc.font.drawInBatch(glyphs, 0, 0, 0xffffffff, false, transform, buffer,
                    Font.DisplayMode.NORMAL, 0, LightTexture.FULL_BRIGHT);
            }
            buffer.endBatch();
            atlasDirty = false;
        } finally {
            mc.getMainRenderTarget().bindWrite(true);
            RenderSystem.setProjectionMatrix(projection, sorting);
            modelView.popMatrix();
            RenderSystem.applyModelViewMatrix();
            RenderSystem.setShaderColor(color[0], color[1], color[2], color[3]);
            RenderSystem.setShaderFogStart(fogStart);
            RenderSystem.setShaderFogEnd(fogEnd);
        }
    }

    private static void spawn(Camera camera, int clock) {
        Vec3 eye = camera.getPosition();
        for (int attempt = 0; attempt < 4; attempt++) {
            Vec3 direction = new Vec3(camera.getLookVector())
                .add(new Vec3(camera.getLeftVector()).scale((RANDOM.nextFloat() - 0.5) * 0.72))
                .add(new Vec3(camera.getUpVector()).scale((RANDOM.nextFloat() - 0.5) * 0.45)).normalize();
            Vec3 end = eye.add(direction.scale(3.4 + RANDOM.nextDouble() * 2.0));
            var hit = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, camera.getEntity()));
            double distance = hit.getType() == HitResult.Type.MISS ? eye.distanceTo(end) : eye.distanceTo(hit.getLocation()) - 0.36;
            if (distance < 0.85) continue;
            int line = RANDOM.nextInt(previous < 0 ? LINES : LINES - 1);
            if (previous >= 0 && line >= previous) line++;
            previous = line;
            if (ACTIVE.size() >= 5) ACTIVE.removeFirst();
            float width = 1.30f * Mth.clamp(INK_WIDTH[line] / 160f, 0.48f, 1.55f) * Math.min(1, (float) distance / 3.4f);
            ACTIVE.add(new Whisper(eye.add(direction.scale(distance)), clock, line, width,
                RANDOM.nextFloat() * Mth.TWO_PI, motes(INK_WIDTH[line])));
            return;
        }
    }

    private static void drawRelicGlow(Camera camera, Matrix4f view, Perpetrator boss, float partial) {
        float t=boss.tickCount+partial, age=boss.moveAge()>0?boss.moveAge()+partial:t;
        float beat=Coda.heartbeat(age), half=DramaVisual.HALF;
        var center=boss.getPosition(partial).subtract(camera.getPosition()).add(0,Coda.hover(t),0);
        float yaw=DramaVisual.spin(t)-boss.getYRot()*Mth.DEG_TO_RAD;
        Vec3[] axes={new Vec3(half,0,0).yRot(yaw),new Vec3(0,half,0),new Vec3(0,0,half).yRot(yaw)};
        var buffer=begin();
        int gold=EchoMesh.alpha(0xffb231,.64f+.35f*beat);
        // A soft camera-facing band along each edge. Depth testing hides the far edges.
        for(int i=0;i<3;i++)for(int j=0;j<4;j++){
            var mid=center.add(axes[(i+1)%3].scale((j&1)==0?-1:1)).add(axes[(i+2)%3].scale(j<2?-1:1));
            var off=axes[i].cross(mid).normalize().scale(half*(.36+.15*beat));
            Vec3 a=mid.subtract(axes[i]), b=mid.add(axes[i]);
            glowVertex(buffer,view,a.subtract(off),0,0,gold);glowVertex(buffer,view,a.add(off),0,1,gold);
            glowVertex(buffer,view,b.add(off),1,1,gold);glowVertex(buffer,view,b.subtract(off),1,0,gold);
        }
        shader.safeGetUniform("Ribbon").set(2f,age);
        try {BufferUploader.drawWithShader(buffer.buildOrThrow());}
        finally {shader.safeGetUniform("Ribbon").set(0f,0f);}
    }

    private static void glowVertex(BufferBuilder out,Matrix4f view,Vec3 p,float u,float v,int color){
        out.addVertex(view,(float)p.x,(float)p.y,(float)p.z).setUv(u,v).setColor(color);
    }

    private static void drawBossTitle(Camera camera, Matrix4f view, Perpetrator boss, float partial) {
        float age = EntranceScene.DURATION - boss.intro() + partial;
        float alpha = EntranceScene.phase(age, EntranceScene.BREAK - 6, EntranceScene.BREAK + 8)
            * (1 - EntranceScene.phase(age, EntranceScene.READY, EntranceScene.DURATION));
        boolean relic=boss.move()==Perpetrator.Move.RELIC;
        if(relic){age=boss.moveAge()+partial;alpha=1-EntranceScene.phase(age,Coda.FADE,Coda.SHATTER);}
        float shake=relic?(.005f+.013f*Coda.heartbeat(age))*Minecraft.getInstance().options.screenEffectScale().get().floatValue():0;
        if (alpha <= .005f) return;
        var facing = Vec3.directionFromRotation(0, boss.getYRot());
        var at = boss.getPosition(partial).subtract(camera.getPosition());
        for (int i = relic?3:0; i < (relic?BOSS_LINES.length:3); i++) {
            int row = BOSS_TITLE + i, y = BOSS_TITLE * ROW_HEIGHT + i * BOSS_ROW_HEIGHT;
            var anchor = at.add(facing.scale(i == 0 ? -.76 : .62)).add(0, i == 0 ? 2.39 : i == 1 ? 1.02 : .74, 0);
            float pixel = (i == 0 ? .043f : .0125f) * 1.7f / BOSS_GLYPH_SCALE;
            if(relic){
                float begin=4+(i-3)*42;
                alpha=EntranceScene.phase(age,begin,begin+25)*(1-EntranceScene.phase(age,Coda.FADE,Coda.SHATTER));
                if(alpha<.005f)continue;
                anchor=at.add(0,2.13-(i-3)*.225,0)
                    .add(new Vec3(camera.getLeftVector()).scale(shake*(Mth.sin(age*2.31f+i*4)+.39f*Mth.sin(age*3.57f-i))))
                    .add(new Vec3(camera.getUpVector()).scale(shake*.68f*Mth.sin(age*2.83f+i*5)));
                pixel=.0041f;
            }
            var plane = new Matrix4f(view).translate((float)anchor.x, (float)anchor.y, (float)anchor.z)
                .rotate(camera.rotation()).scale(pixel, pixel, pixel);
            shader.safeGetUniform("Row").set(y / (float)ATLAS_HEIGHT, (y + BOSS_ROW_HEIGHT) / (float)ATLAS_HEIGHT);
            shader.safeGetUniform("Effect").set(0f, alpha, 0, 0);
            shader.safeGetUniform("Collapse").set(0f);
            shader.safeGetUniform("GoldTime").set(age * .14f + i * .65f);
            shader.safeGetUniform("Motes").set(0f);
            var buffer = begin();
            float half = INK_WIDTH[row] / 2f + PADDING;
            quad(buffer, plane, -half, half, BOSS_ROW_HEIGHT / 2f, -BOSS_ROW_HEIGHT / 2f,
                0, y, half * 2, y + BOSS_ROW_HEIGHT, 0xffffffff);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
    }

    private static void draw(Whisper whisper, Camera camera, Matrix4f view, float age, float loss, float motion) {
        if (age <= 0 || age >= LIFETIME) return;
        Vec3 relative = whisper.anchor.subtract(camera.getPosition());
        if (relative.lengthSqr() > 144 || relative.dot(new Vec3(camera.getLookVector())) < 0.22) return;
        float phase = whisper.phase;
        float tension = loss * loss;
        float rate = Mth.lerp(loss, 0.21f, 2.55f);
        float shake = Mth.lerp(tension, 0.003f, 0.061f) * motion * whisper.width;
        float driftX = shake * (Mth.sin(age * rate + phase) + 0.27f * Mth.sin(age * rate * 2.1f));
        float driftY = shake * (0.58f * Mth.sin(age * rate * 1.39f - phase));
        float fade = smooth(age / FADE_IN);
        float crumble = Mth.clamp((age - DISSOLVE_START) / DISSOLVE_LENGTH, 0, 1);
        float inkWidth = INK_WIDTH[whisper.line];
        float pixel = whisper.width / inkWidth * Mth.lerp(fade, 0.91f, 1f);
        var plane = new Matrix4f(view).translate((float) relative.x, (float) relative.y, (float) relative.z)
            .rotate(camera.rotation()).translate(driftX, (0.030f * Mth.sin(age * 0.12f + phase) + driftY), 0)
            .scale(pixel, pixel, pixel);
        int core = Mth.color(Mth.lerp(loss, 0.92f, 0.25f), Mth.lerp(loss, 0.89f, 0.24f), Mth.lerp(loss, 0.94f, 0.29f));
        int y = whisper.line * ROW_HEIGHT;
        shader.safeGetUniform("Row").set(y / (float) ATLAS_HEIGHT, (y + ROW_HEIGHT) / (float) ATLAS_HEIGHT);
        shader.safeGetUniform("Effect").set(Mth.lerp(tension, 0.38f, 3.15f), fade, crumble, phase);
        shader.safeGetUniform("Motes").set(0f);
        if (crumble < 1) {
            var buffer = begin();
            float half = inkWidth / 2 + PADDING;
            quad(buffer, plane, -half, half, ROW_HEIGHT / 2f, -ROW_HEIGHT / 2f,
                0, y, inkWidth + PADDING * 2, y + ROW_HEIGHT, 0xff000000 | core);
            BufferUploader.drawWithShader(buffer.buildOrThrow());
        }
        if (crumble <= 0) return;
        shader.safeGetUniform("Motes").set(1f);
        BufferBuilder buffer = null;
        for (var mote : whisper.motes) {
            float elapsed = age - DISSOLVE_START - mote.born;
            if (elapsed <= 0 || elapsed >= mote.life) continue;
            float progress = elapsed / mote.life;
            float opacity = smooth(elapsed / 2.4f) * (1 - smooth(progress)) * 0.88f;
            float x = mote.sourceX - inkWidth / 2 + mote.vx * elapsed;
            float mY = mote.sourceY + mote.vy * elapsed + 0.65f * Mth.sin(elapsed * 0.32f + mote.sourceX);
            float split = mote.size * Mth.lerp(progress, 1.10f, 0.45f);
            float sourceX = PADDING + mote.sourceX;
            float sourceY = y + ROW_HEIGHT / 2f - mote.sourceY;
            if (buffer == null) buffer = begin();
            quad(buffer, plane, x - split, x + split, mY + split, mY - split,
                sourceX - mote.size, sourceY - mote.size, sourceX + mote.size, sourceY + mote.size,
                (Math.round(opacity * 255) << 24) | core);
        }
        if (buffer != null) BufferUploader.drawWithShader(buffer.buildOrThrow());
    }

    private static BufferBuilder begin() {
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    }

    private static void quad(BufferBuilder out, Matrix4f pose, float l, float r, float top, float bottom,
                             float u0, float v0, float u1, float v1, int color) {
        float left = u0 / ATLAS_WIDTH, right = u1 / ATLAS_WIDTH;
        float hi = 1 - v0 / ATLAS_HEIGHT, lo = 1 - v1 / ATLAS_HEIGHT;
        out.addVertex(pose, l, top, 0).setUv(left, hi).setColor(color);
        out.addVertex(pose, l, bottom, 0).setUv(left, lo).setColor(color);
        out.addVertex(pose, r, bottom, 0).setUv(right, lo).setColor(color);
        out.addVertex(pose, r, top, 0).setUv(right, hi).setColor(color);
    }

    private static Mote[] motes(int width) {
        var motes = new Mote[Mth.clamp(width, 34, 115)];
        for (int i = 0; i < motes.length; i++) {
            float x = (i + RANDOM.nextFloat()) / motes.length * width;
            motes[i] = new Mote(x, (RANDOM.nextFloat() - 0.5f) * 15, RANDOM.nextFloat() * (DISSOLVE_LENGTH - 3),
                11 + RANDOM.nextFloat() * 11, (RANDOM.nextFloat() - 0.5f) * 2.7f,
                -0.30f + RANDOM.nextFloat() * 2.0f, 0.8f + RANDOM.nextFloat() * 1.25f);
        }
        return motes;
    }

    private static float smooth(float t) { t = Mth.clamp(t, 0, 1); return t * t * (3 - 2 * t); }

    private record Whisper(Vec3 anchor, int start, int line, float width, float phase, Mote[] motes) {}
    private record Mote(float sourceX, float sourceY, float born, float life, float vx, float vy, float size) {}
}
