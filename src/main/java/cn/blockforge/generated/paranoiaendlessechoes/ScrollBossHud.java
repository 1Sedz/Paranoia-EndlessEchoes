package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;

/** Independent of any boss entity: callers supply a skin and a health/secondary-meter snapshot. */
final class ScrollBossHud {
    record Skin(ResourceLocation portrait, ResourceLocation clasp, ResourceLocation healthFill,
                ResourceLocation poiseFill, int metal, int highlight) {}
    record Meter(Component name, float health, float secondary, float pending, boolean secondaryLocked, boolean visible, Skin skin) {}
    private static final Skin YAN = new Skin(
        GeneratedMod.id("textures/gui/yan_portrait.png"),
        GeneratedMod.id("textures/gui/yan_butterfly_clasp.png"),
        GeneratedMod.id("textures/gui/yan_health_fill.png"),
        GeneratedMod.id("textures/gui/yan_poise_fill.png"),
        0xff84613b, 0xffffdfa1
    );
    private static final int HEIGHT = 32;
    private static final int INK = 0xff151018;
    private static final int CLOTH = 0xff312735;
    private static final Map<UUID, Track> TRACKS = new LinkedHashMap<>();
    private static Object level;
    private static final class Track {
        Meter meter;
        float open, lastOpen, health, trail, secondary, hurt, heal;
        Track(Meter m) { meter = m; health = trail = m.health; secondary = m.secondary; }
        void update(Meter m) {
            if (m.health < meter.health) hurt = 1;
            if (m.health > meter.health) heal = 1;
            meter = m;
        }
    }
    private ScrollBossHud() {}
    static void reset() { TRACKS.clear(); level = null; }
    static void tick(Minecraft mc) {
        if (level != mc.level) { reset(); level = mc.level; }
        if (mc.level == null || mc.player == null) return;
        for (var track : TRACKS.values()) {
            var m = track.meter;
            track.meter = new Meter(m.name, m.health, m.secondary, m.pending, m.secondaryLocked, false, m.skin);
        }
        for (var boss : mc.level.getEntitiesOfClass(Perpetrator.class, mc.player.getBoundingBox().inflate(66), b -> b.intro() <= 0)) {
            var meter = new Meter(boss.getDisplayName(), boss.shownHealth(), boss.poise(), boss.pendingPoise(), boss.poiseLocked(), boss.isAlive() && !boss.offstage(), YAN);
            if (meter.visible || TRACKS.containsKey(boss.getUUID()))
                TRACKS.computeIfAbsent(boss.getUUID(), id -> new Track(meter)).update(meter);
        }
        TRACKS.values().removeIf(track -> {
            var m = track.meter;
            track.lastOpen = track.open;
            track.open = Mth.clamp(track.open + (m.visible ? 1f / 18 : -1f / 20), 0, 1);
            track.health = Mth.lerp(.42f, track.health, m.health);
            track.trail = track.trail < track.health ? track.health : Mth.lerp(track.hurt > .5f ? .017f : .075f, track.trail, track.health);
            track.secondary = m.pending > 0 ? m.secondary : Mth.lerp(.43f, track.secondary, m.secondary);
            track.hurt *= .88f;
            track.heal *= .9f;
            return track.lastOpen <= 0 && track.open <= 0 && !m.visible;
        });
    }
    static void draw(GuiGraphics gui, float partial) {
        int width = Math.min(238, gui.guiWidth() - 16) & ~1;
        if (width < 84) return;
        int cx = gui.guiWidth() / 2, x = cx - width / 2, y = 9;
        for (var track : TRACKS.values()) {
            float open = EntranceScene.ease(Mth.lerp(partial, track.lastOpen, track.open));
            if (open <= .005f) continue;
            if (y > gui.guiHeight() / 3 || y + HEIGHT > gui.guiHeight()) break;
            int reveal = Math.max(1, Math.round(width * .5f * open));
            gui.enableScissor(cx - reveal, y, cx + reveal, y + HEIGHT);
            try {
                drawPlate(gui, track, x, y, width, partial);
            } finally {
                gui.disableScissor();
            }
            y += HEIGHT + 3;
        }
    }

    private static void drawPlate(GuiGraphics gui, Track track, int x, int y, int width, float partial) {
        var m = track.meter;
        var skin = m.skin;
        int start = x + 27, end = x + width - 27, span = end - start;
        int healthY = y + 14, poiseY = y + 24;
        int hp = Mth.clamp(Math.round(span * track.health), 0, span);
        int delay = Mth.clamp(Math.round(span * track.trail), hp, span);
        int poise = Mth.clamp(Math.round(span * track.secondary), 0, span);

        // Offset bands and gold edging echo the trim and folds of her dark outfit.
        gui.fill(start - 5, y + 3, end + 5, y + 28, INK);
        gui.fill(start - 3, y + 2, end + 3, y + 29, INK);
        gui.fill(start - 2, y + 3, end + 2, y + 28, CLOTH);
        gui.fill(start, y + 3, end, y + 4, skin.metal);
        gui.fill(start - 3, y + 12, end + 3, y + 22, skin.metal);
        gui.fill(start - 2, healthY - 1, end + 2, healthY + 7, INK);
        gui.fill(start, healthY, end, healthY + 6, 0xff241a24);
        gui.fill(start - 1, poiseY - 1, end + 1, poiseY + 4, INK);
        gui.fill(start, poiseY, end, poiseY + 3, 0xff211b29);

        if (delay > hp) gui.fill(start + hp, healthY, start + delay, healthY + 6, 0xffa7562a);
        drawFill(gui, skin.healthFill, start, healthY, hp, 6);
        if (track.hurt > .025f && delay > hp) {
            gui.fill(start + hp, healthY, start + delay, healthY + 6, EchoMesh.alpha(0xffdc9e, track.hurt * .85f));
        }
        if (track.heal > .025f) {
            int gleam = Math.round(hp * (1 - track.heal));
            if (gleam < hp) {
                gui.fill(start + gleam, healthY, start + Math.min(hp, gleam + 15), healthY + 6, EchoMesh.alpha(0xfff7cf, track.heal));
            }
        }

        drawFill(gui, skin.poiseFill, start, poiseY, poise, 3);
        if (m.pending > 0) {
            int endPending = Mth.clamp(Math.round(span * (m.secondary + m.pending)), poise, span);
            var clientLevel = Minecraft.getInstance().level;
            float time = (clientLevel == null ? 0 : clientLevel.getGameTime() % 10) + partial;
            float flash = .22f + .74f * (.5f + .5f * Mth.cos(time * Mth.TWO_PI / 10));
            gui.fill(start + poise, poiseY, start + endPending, poiseY + 3, EchoMesh.alpha(skin.highlight, flash));
        }
        for (int i = 1; i <= 3; i++) {
            int mark = start + Math.round(span * (i / 4f));
            // The gold notches remain visible even when the blade is empty.
            gui.fill(mark, poiseY - 1, mark + 1, poiseY, skin.highlight);
            gui.fill(mark, poiseY, mark + 1, poiseY + 3, 0xc4241924);
            gui.fill(mark, poiseY + 3, mark + 1, poiseY + 4, skin.metal);
        }

        var font = Minecraft.getInstance().font;
        Component title = m.name;
        int titleSpace = span - 12;
        if (font.width(title) > titleSpace) {
            title = Component.literal(font.plainSubstrByWidth(title.getString(), titleSpace - font.width("…")) + "…");
        }
        int titleCenter = Math.min(x + width / 2, start + 6 + titleSpace - (font.width(title) + 1) / 2);
        gui.drawCenteredString(font, title, titleCenter, y + 4, skin.highlight);

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        drawBadge(gui, skin.portrait, x, y, 32);
        drawBadge(gui, skin.clasp, x + width - 32, y, 32);
        RenderSystem.disableBlend();
        if (m.secondaryLocked) {
            gui.flush();
            gui.pose().pushPose();
            try {
                gui.pose().translate(0, 0, 20);
                drawLock(gui, x + width / 2 - 5, poiseY - 4, skin);
                gui.flush();
            } finally {
                gui.pose().popPose();
            }
        }
    }

    private static void drawLock(GuiGraphics gui, int x, int y, Skin skin) {
        gui.fill(x + 2, y, x + 8, y + 5, INK);
        gui.fill(x + 3, y + 1, x + 7, y + 5, skin.highlight);
        gui.fill(x + 4, y + 2, x + 6, y + 5, INK);
        gui.fill(x, y + 4, x + 10, y + 11, INK);
        gui.fill(x + 1, y + 5, x + 9, y + 10, skin.metal);
        gui.fill(x + 1, y + 5, x + 9, y + 6, skin.highlight);
        gui.fill(x + 4, y + 7, x + 6, y + 9, INK);
    }

    private static void drawFill(GuiGraphics gui, ResourceLocation texture, int x, int y, int filled, int height) {
        // Crop the last repeat instead of squeezing the pattern as the meter drains.
        for (int offset = 0; offset < filled; offset += 16) {
            int run = Math.min(16, filled - offset);
            gui.blit(texture, x + offset, y, run, height, 0, 0, run, 16, 16, 16);
        }
    }

    private static void drawBadge(GuiGraphics gui, ResourceLocation texture, int x, int y, int size) {
        gui.blit(texture, x, y, size, size, 0, 0, 32, 32, 32, 32);
    }
}
