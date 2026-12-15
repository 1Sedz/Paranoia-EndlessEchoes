package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.EchoClient;
import net.minecraft.client.Camera;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
abstract class CollapseCameraMixin {
    @Shadow private boolean detached;
    @Shadow protected abstract void setRotation(float yaw, float pitch, float roll);
    @Shadow protected abstract void setPosition(Vec3 position);

    @Inject(method = "setup", at = @At("TAIL"))
    private void endlessEchoes$collapseCamera(BlockGetter level, Entity entity, boolean thirdPerson, boolean reverse, float tick, CallbackInfo ci) {
        var shot=cn.blockforge.generated.paranoiaendlessechoes.DramaClient.camera(entity,tick);
        if(shot!=null){
            Vec3 eye=shot.eye();
            if(shot.side()){
                var hit=level.clip(new ClipContext(shot.focus(),eye,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,entity));
                if(hit.getType()!=HitResult.Type.MISS)eye=hit.getLocation().lerp(shot.focus(),.09);
            }
            Vec3 d=shot.focus().subtract(eye);detached=shot.side();setPosition(eye);
            setRotation((float)Math.toDegrees(Math.atan2(-d.x,d.z)),(float)-Math.toDegrees(Math.atan2(d.y,d.horizontalDistance())),shot.roll());return;
        }
        if (!EchoClient.cinematic(entity)) {
            if (EchoClient.sideView(entity)) {
                var focus = entity.getPosition(tick).add(0, 1.04, 0);
                var end = focus.add(Vec3.directionFromRotation(0, EchoClient.bossYaw() + 90).scale(3.5)).add(0, .7, 0);
                var hit = level.clip(new ClipContext(focus, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
                var camera = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().lerp(focus, .12);
                var direction = focus.subtract(camera);
                detached = true;
                setPosition(camera);
                setRotation((float)(Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90,
                    (float)(-Mth.atan2(direction.y, direction.horizontalDistance()) * Mth.RAD_TO_DEG), 0);
                return;
            }
            if (!EchoClient.entranceActive(entity)) return;
            var eye = entity.getEyePosition(tick);
            var aim = EchoClient.entranceTarget(entity, tick).subtract(eye);
            float yaw = (float)(Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90;
            float pitch = (float)(-Mth.atan2(aim.y, aim.horizontalDistance()) * Mth.RAD_TO_DEG);
            float blend = EchoClient.entranceBlend(tick);
            this.detached = false;
            setPosition(eye);
            setRotation(Mth.rotLerp(blend, EchoClient.entranceYaw(), yaw), Mth.lerp(blend, EchoClient.entrancePitch(), pitch), 0);
            return;
        }
        float yaw = EchoClient.cinematicYaw(), t=EchoClient.cinematicAge()+tick;
        Vec3 front=Vec3.directionFromRotation(0,yaw);
        if(!EchoClient.fallen()) {
            float down=endlessEchoes$phase(t,0,28), kneel=endlessEchoes$phase(t,69,88), fall=endlessEchoes$phase(t,91,109);
            float sway=endlessEchoes$phase(t,32,36)*(1-endlessEchoes$phase(t,57,101))
                *net.minecraft.client.Minecraft.getInstance().options.screenEffectScale().get().floatValue();
            var start=entity.getEyePosition(tick);
            var goal=entity.position().add(front.scale(.11*kneel+.82*fall)).add(0,1.62-.63*kneel-.74*fall,0);
            var hit=level.clip(new ClipContext(start,goal,ClipContext.Block.VISUAL,ClipContext.Fluid.NONE,entity));
            detached=false;setPosition(hit.getType()==HitResult.Type.MISS?goal:hit.getLocation().lerp(start,.13));
            setRotation(yaw+4*sway*Mth.sin(t*.26f),Mth.lerp(down,EchoClient.cinematicPitch(),34)+6*sway*Mth.sin(.34f*t)+12*kneel+32*fall,
                8*sway*Mth.sin((t-32)*.22f)-5*kneel-13*fall);
            return;
        }
        var target = entity.position().add(front.scale(.22)).add(0, .26, 0);
        float pull=endlessEchoes$phase(t,112,161);
        var end = target.add(Vec3.directionFromRotation(0, yaw+63+15*pull).scale(2.15+.98*pull)).add(0, 1.12+.68*pull, 0);
        var hit = level.clip(new ClipContext(target, end, ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, entity));
        var camera = hit.getType() == HitResult.Type.MISS ? end : hit.getLocation().lerp(target, 0.12);
        var direction = target.subtract(camera);
        this.detached = true;
        setPosition(camera);
        setRotation((float)Math.toDegrees(Math.atan2(-direction.x,direction.z)), (float) (-Mth.atan2(direction.y, direction.horizontalDistance()) * Mth.RAD_TO_DEG), 0);
    }
    @org.spongepowered.asm.mixin.Unique
    private static float endlessEchoes$phase(float t,float a,float b){
        float u=Mth.clamp((t-a)/(b-a),0,1);return u*u*(3-2*u);
    }
}
