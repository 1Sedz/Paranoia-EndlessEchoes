package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** Tessellated attack paths with an animated luminous core and fading gold fringe. */
final class GoldCombatVisual {
    private static final int GOLD = 0xffb527;
    private GoldCombatVisual() {}

    static void dao(ShaderInstance shader, Camera camera, Matrix4f view, InkEcho fx, float partial){
        if(fx.warning()){
            float t=fx.age()+partial-(fx.mark()-20);
            var dir=Vec3.directionFromRotation(0,fx.getYRot());
            double reach=0;
            for(int i=1;i<=24;i++)reach+=InkEcho.shadowSpeed(fx.mark(),i);
            var eye=fx.position().add(0,.7,0);
            var wall=fx.level().clip(new net.minecraft.world.level.ClipContext(eye,eye.add(dir.scale(reach)),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,net.minecraft.world.level.ClipContext.Fluid.NONE,fx));
            var start=fx.getPosition(partial).subtract(camera.getPosition()).add(0,.09,0);
            var out=begin();
            frame(out,view,start,start.add(dir.scale(eye.distanceTo(wall.getLocation()))),new Vec3(dir.z,0,-dir.x),.38,blink(t,20));
            finish(out,shader,t);return;
        }
        var owner=fx.level().getEntity(fx.owner());if(owner==null)return;
        var move=switch(fx.kind()){
            case InkEcho.STEP->Perpetrator.Move.DASH;
            case InkEcho.FAN_AIM->Perpetrator.Move.FAN;
            case InkEcho.CAST_AIM->Perpetrator.Move.CAST;
            default->Perpetrator.Move.BLOSSOM;
        };
        float time=fx.age()+partial;
        if(move==Perpetrator.Move.FAN)time*=Perpetrator.FAN_RELEASE/3f;
        else if(move==Perpetrator.Move.CAST)time*=Perpetrator.CAST_RELEASE/6f;
        else if(move==Perpetrator.Move.BLOSSOM)time+=2;
        else if(time<3){
            var out=begin();var from=owner.getPosition(partial).subtract(camera.getPosition()).add(0,.09,0);
            var f=Vec3.directionFromRotation(0,fx.getYRot());
            frame(out,view,from,from.add(f.scale(16)),new Vec3(f.z,0,-f.x),.58,blink(time,3));finish(out,shader,time);return;
        }else time-=3;
        drawMove(shader,camera,view,null,move,time,owner.getPosition(partial).subtract(camera.getPosition()),Vec3.directionFromRotation(fx.getXRot(),fx.getYRot()));
    }
    static void draw(ShaderInstance shader, Camera camera, Matrix4f view, Perpetrator boss, float partial) {
        drawMove(shader,camera,view,boss,boss.move(),boss.moveAge()+partial,boss.getPosition(partial).subtract(camera.getPosition()),Vec3.directionFromRotation(0,boss.getYRot()));
    }
    private static void drawMove(ShaderInstance shader,Camera camera,Matrix4f view,Perpetrator boss,Perpetrator.Move state,float t,Vec3 a,Vec3 f){
        var side = new Vec3(f.z, 0, -f.x);
        BufferBuilder out = begin();
        switch (state) {
            case AIM, HIGH_AIM, BACK_AIM -> {
                var ground = a.add(0, .09, 0);
                Vec3 ray = boss.dashRay();
                float blink = blink(t, state == Perpetrator.Move.AIM ? Perpetrator.AIM_TICKS : Perpetrator.HIGH_AIM_TICKS);
                if (state != Perpetrator.Move.BACK_AIM) {
                    if (state == Perpetrator.Move.HIGH_AIM) {
                        var ledge = ray.y >= 0 ? ground.add(0, ray.y + .5, 0) : ground.add(ray.x, .35, ray.z);
                        if (ray.y >= 0) frame(out, view, ground, ledge.add(f.scale(.95)), side, .58, blink);
                        if (ray.y < 0 || Math.abs(ray.x) + Math.abs(ray.z) > .15)
                            frame(out, view, ray.y >= 0 ? ledge : ground,
                                ray.y >= 0 ? ground.add(ray).add(0, .5, 0) : ledge, side, .58, blink);
                    } else frame(out, view, ground, ground.add(ray), side, .58, blink);
                }
                if (state != Perpetrator.Move.AIM) {
                    var mark = ground.add(ray);
                    frame(out, view, mark.subtract(f.scale(.73)), mark.add(f.scale(.73)), side, .73, blink);
                }
            }
            case BACK_SHADOW -> {
                if (t < 9) flutter(out, view, a.add(0,.85,0), t, 16, .7, pulse(t, 0, 2, 9));
            }
            case BREAKOUT -> {
                if (t < Perpetrator.BREAKOUT_HIT)
                    frame(out, view, a.subtract(f.scale(3.1)).add(0,.1,0), a.add(f.scale(3.1)).add(0,.1,0), side, 3.1, blink(t, Perpetrator.BREAKOUT_HIT));
                else {
                    float age = t - Perpetrator.BREAKOUT_HIT;
                    float fade = 1 - EntranceScene.phase(age, 0, 16);
                    double radius = Perpetrator.BREAKOUT_RADIUS * (.22f + .78f * EntranceScene.phase(age, 0, 9));
                    var center = a.add(0, .95, 0);
                    arc(out, view, center, f, side, 0, Mth.TWO_PI, radius, .19, fade);
                    arc(out, view, center, f, new Vec3(0,1,0), 0, Mth.TWO_PI, radius*.74, .10, fade*.74f);
                    arc(out, view, center, side, new Vec3(0,1,0), 0, Mth.TWO_PI, radius*.79, .12, fade*.68f);
                    flutter(out, view, center, age, 36, radius*.91, fade);
                }
            }
            case DASH -> {
                var cut = a.add(0, .96, 0);
                ribbon(out, view, cut.subtract(f.scale(Math.min(6, 1.1 + t * 1.3))), cut.add(f.scale(.9)), new Vec3(0, 1, 0), .41, .96f);
                ribbon(out, view, cut.subtract(f.scale(Math.min(6, .8 + t * 1.4))), cut.add(f.scale(.8)), side, .53, .92f);
            }
            case LIFT -> {
                if (t < 5) frame(out, view, a.add(0,.08,0), a.add(f.scale(2.8)).add(0,.08,0), side, .68, blink(t, 5));
                arc(out, view, a.add(f.scale(.55)).add(0, 1.04, 0), f, new Vec3(0, 1, 0), -1.28, 1.6, 1.7, .29, pulse(t, 3, 8, 14));
            }
            case BLOSSOM -> {
                if (t < 8) frame(out, view, a.add(0, .08, 0), a.add(f.scale(3)).add(0, .08, 0), side, .9, blink(t, 8));
                for (int i = 0; i < 8; i++) {
                    float alpha = pulse(t, 7 + i*2, 8 + i*2, 15 + i*2);
                    if (alpha == 0) continue;
                    double angle = (i * 2.5132741);
                    var petal = side.scale(Math.cos(angle)).add(0, Math.sin(angle), 0);
                    arc(out, view, a.add(f.scale(1.12)).add(0, 1.04, 0), f, petal, -.96, 1.1, 1.65, .20, alpha);
                }
            }
            case SPIN -> {
                float angle = EntranceScene.phase(t, 4, 11) * Mth.TWO_PI;
                arc(out, view, a.add(0, 1.06, 0), f, new Vec3(0, 1, 0), 1.8-angle, 4.05-angle,
                    1.58, .22, pulse(t, 3, 8, 15));
            }
            case FLY -> {
                var at = a.add(0, .98, 0);
                for (int i = 0; i < 4; i++) {
                    var p = at.add(side.scale((i-1.5)*.23)).add(0, (i-1.5)*.18, 0);
                    ribbon(out, view, p.subtract(f.scale(.40)), p.add(f.scale(1.9-i*.26)), side, .11, pulse(t, 0, 3, 21));
                }
            }
            case READ_GRID -> {
                var eye = camera.getPosition();
                for (int wave = 0; wave < 2; wave++) {
                    int impact = Perpetrator.gridImpact(wave);
                    int warning = Perpetrator.gridWarning(wave);
                    if (t < warning || t >= impact + 6) continue;
                    var width = wave == 0 ? new Vec3(0, 0, 1) : new Vec3(1, 0, 0);
                    for (int line = 0; line < Perpetrator.GRID_LINES; line++) {
                        for (var segment : boss.gridPreview(wave, line)) {
                            var p = segment.start().subtract(eye).add(0, .035, 0);
                            var q = segment.end().subtract(eye).add(0, .035, 0);
                            float fade = 1 - EntranceScene.phase(t, impact, impact + 6);
                            float glow = EntranceScene.phase(t, warning, impact);
                            var off = width.scale(Perpetrator.GRID_HALF_WIDTH);
                            int fill = EchoMesh.alpha(0xff6320, (.24f + .35f * glow) * fade);
                            vertex(out,view,p.subtract(off),0,2,fill); vertex(out,view,p.add(off),0,3,fill);
                            vertex(out,view,q.add(off),1,3,fill); vertex(out,view,q.subtract(off),1,2,fill);
                            if (t < impact) frame(out, view, p, q, width, Perpetrator.GRID_HALF_WIDTH,
                                blink(t - warning, Perpetrator.GRID_WARNING));
                            else ribbon(out, view, p, q, width, Perpetrator.GRID_HALF_WIDTH, fade);
                        }
                    }
                }
            }
            case WAVE -> {
                if (t <= 10) arc(out, view, a.add(f.scale(t * 1.5)).add(0, .88, 0), f, side, -1.12, 1.12, 1.55, .28, pulse(t, 0, 2, 11));
            }
            case CHOP -> arc(out, view, a.add(f.scale(1.1)).add(0, 1.36, 0), f, new Vec3(0, 1, 0), -.78, 1.15, 1.67, .24, pulse(t, 4, 7, 14));
            case BACK_GRAB -> {
                if (t < 10) flutter(out, view, a.add(f.scale(.45)).add(0,.87,0), t, 14, .61, pulse(t, 0, 2, 10));
            }
            case FAN, CAST -> {
                boolean fan = state == Perpetrator.Move.FAN;
                int release = fan ? Perpetrator.FAN_RELEASE : Perpetrator.CAST_RELEASE;
                int spread = fan ? 2 : 0;
                if (t < release) for (int i = -spread; i <= spread; i++) {
                    var ray = (boss==null?f:boss.dashRay()).yRot(i * .14f);
                    var from = a.add(0, boss==null?1.42:1.22, 0);
                    ribbon(out, view, from, from.add(ray.scale(17)), side, .05, .3f + .5f * blink(t, release));
                }
            }
            case GRAB -> {
                ribbon(out, view, a.add(0, 1.18, 0), a.add(f.scale(1.9)).add(0, 1.28, 0), side, .18,
                    pulse(t, Perpetrator.GRAB_PIERCE - 2, Perpetrator.GRAB_PIERCE, Perpetrator.GRAB_PIERCE + 5));
            }
            case WIPE -> {
                if (t < 8) {
                    var impact = boss.throwImpact().subtract(camera.getPosition());
                    var up = new Vec3(0, 1, 0);
                    float fade = 1 - EntranceScene.phase(t, 0, 8);
                    arc(out, view, impact.add(f.scale(.13 * t)), side, up, 0, Mth.TWO_PI, .39 + .18 * t, .075, fade);
                    arc(out, view, impact.add(f.scale(.25 + .19 * t)), side, up, 0, Mth.TWO_PI, .25 + .23 * t, .11, fade * .66f);
                    ribbon(out, view, impact, impact.add(f.scale(.9 + .28 * t)), up, .19, fade);
                }
            }
            case QUAKE -> {
                if (t <= 17) {
                    float r = Math.min(8, t*.5f);
                    var ground = a.add(0, .15, 0);
                    arc(out, view, ground, f, side, 0, Math.PI * 2, Math.max(.45, r), .26, .94f - .034f*t);
                    arc(out, view, ground, f, side, 0, Math.PI * 2, Math.max(.3, r-.39), .095, .48f - .021f*t);
                }
            }
            case STAGGER -> {
                var arm = a.add(0, 1.25, 0);
                ribbon(out, view, arm.add(side.scale(-.82)), arm.add(side.scale(.82)), new Vec3(0,1,0), .24, pulse(t, 0, 2, 11));
            }
            case REARM -> arc(out, view, a.add(0,.06,0), f, side, 0, Math.PI * 2, .77, .19, pulse(t, 0, 13, 31));
            case SHADOW -> {
                if (t < 19) flutter(out, view, a.add(0, .65, 0), t, 13, .89, pulse(t, 0, 4, 19));
            }
            default -> {}
        }
        finish(out, shader, t);
    }

    static void shadow(ShaderInstance shader, Camera camera, Matrix4f view, float partial) {
        float t = EchoClient.shadowAge(partial);
        var player = Minecraft.getInstance().player;
        if (t < 0 || player == null) return;
        var a = player.getPosition(partial).subtract(camera.getPosition());
        var f = new Vec3(1, 0, 0); var side = new Vec3(0, 0, 1);
        var out = begin();
        arc(out, view, a.add(0,.06,0), f, side, 0, Math.PI*2, .69, .22, pulse(t, 0, 26, 41));
        if (t >= 30) flutter(out, view, a.add(Vec3.directionFromRotation(0, player.getYRot()+180).scale(2.2)).add(0,.52,0), t-30, 10, .5, pulse(t, 30, 37, 41));
        finish(out, shader, t);
    }
    private static void flutter(BufferBuilder out, Matrix4f view, Vec3 center, float time, int count, double width, float alpha) {
        for (int i = 0; i < count; i++) {
            double a = i * 2.39996 + time * .15;
            double r = width * (.45 + .11 * (i % 5)) + .045 * time;
            var c = center.add(Math.cos(a)*r, .046*time + Math.sin(a*.84)*.47, Math.sin(a)*r);
            var w = new Vec3(Math.cos(a), .32, Math.sin(a)).scale(.125 + .047 * Mth.sin(time*2.4f+i));
            for (int side : new int[]{-1,1}) {
                var tip = c.add(w.scale(side)).add(0,.07,0);
                ribbon(out, view, c.add(0,-.035,0), tip, new Vec3(0,1,0), .052, alpha);
            }
        }
    }
    private static float blink(float t, float end) {
        float speed = .79f + .38f * Mth.clamp(t / end, 0, 1);
        return .30f + .69f * (.5f + .5f * Mth.cos(t * speed));
    }
    private static void frame(BufferBuilder out, Matrix4f view, Vec3 start, Vec3 end, Vec3 side, double half, float alpha) {
        var axis = end.subtract(start).normalize();
        if (axis.lengthSqr() < .01) return;
        var left = side.scale(half);
        var a = start.add(left); var b = end.add(left);
        var c = end.subtract(left); var d = start.subtract(left);
        ribbon(out, view, a, b, side, .046, alpha);
        ribbon(out, view, d, c, side, .046, alpha);
        ribbon(out, view, a, d, axis, .054, alpha);
        ribbon(out, view, b, c, axis, .054, alpha);
        double inset = Math.min(.25, start.distanceTo(end) * .33);
        for (int i : new int[]{-1, 1}) {
            var p = start.add(side.scale(i * half));
            var q = end.add(side.scale(i * half));
            ribbon(out, view, p.subtract(axis.scale(.055)), p.add(axis.scale(inset)), side, .095, alpha);
            ribbon(out, view, q.add(axis.scale(.055)), q.subtract(axis.scale(inset)), side, .095, alpha);
        }
    }
    private static float pulse(float t, float start, float peak, float end) {
        return EntranceScene.phase(t, start, peak) * (1 - EntranceScene.phase(t, peak, end));
    }
    private static BufferBuilder begin() {
        return Tesselator.getInstance().begin(VertexFormat.Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
    }
    private static void finish(BufferBuilder out, ShaderInstance shader, float t) {
        var data = out.build();
        if (data == null) return;
        shader.safeGetUniform("Ribbon").set(1, t);
        try { BufferUploader.drawWithShader(data); }
        finally { shader.safeGetUniform("Ribbon").set(0f, 0f); }
    }
    private static void ribbon(BufferBuilder out, Matrix4f m, Vec3 a, Vec3 b, Vec3 perpendicular, double width, float alpha) {
        if (alpha <= .005f) return;
        var off = perpendicular.scale(width);
        quad(out, m, a.subtract(off), a.add(off), b.add(off), b.subtract(off), 0, 1, alpha);
    }
    private static void arc(BufferBuilder out, Matrix4f m, Vec3 at, Vec3 x, Vec3 y, double start, double end, double radius, double width, float alpha) {
        if (alpha <= .005f) return;
        int steps = Math.max(12, (int)(Math.abs(end-start)*6));
        for (int i = 0; i < steps; i++) {
            float u = i/(float)steps, v = (i+1f)/steps;
            double a = start+(end-start)*u, b = start+(end-start)*v;
            Vec3 p = x.scale(Math.cos(a)).add(y.scale(Math.sin(a)));
            Vec3 q = x.scale(Math.cos(b)).add(y.scale(Math.sin(b)));
            quad(out, m, at.add(p.scale(radius-width)), at.add(p.scale(radius+width)), at.add(q.scale(radius+width)), at.add(q.scale(radius-width)), u, v, alpha);
        }
    }
    private static void quad(BufferBuilder out, Matrix4f m, Vec3 a, Vec3 b, Vec3 c, Vec3 d, float u, float v, float alpha) {
        int color = EchoMesh.alpha(GOLD, alpha);
        vertex(out, m, a, u, 0, color); vertex(out, m, b, u, 1, color);
        vertex(out, m, c, v, 1, color); vertex(out, m, d, v, 0, color);
    }
    private static void vertex(BufferBuilder out, Matrix4f m, Vec3 p, float u, float v, int color) {
        out.addVertex(m,(float)p.x,(float)p.y,(float)p.z).setUv(u,v).setColor(color);
    }
}
