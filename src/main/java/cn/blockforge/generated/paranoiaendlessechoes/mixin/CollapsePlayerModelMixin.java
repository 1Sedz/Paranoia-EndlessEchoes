package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.EchoClient;
import net.minecraft.client.model.PlayerModel;
import net.minecraft.client.model.geom.ModelPart;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(PlayerModel.class)
abstract class CollapsePlayerModelMixin {
    @Unique private boolean endlessEchoes$posed;

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("HEAD"))
    private void endlessEchoes$clearPose(LivingEntity entity, float a, float b, float age, float yaw, float pitch, CallbackInfo ci) {
        if (!endlessEchoes$posed) return;
        var m = (PlayerModel<?>)(Object)this;
        for (var part : new ModelPart[]{m.body, m.head, m.hat, m.leftArm, m.rightArm, m.leftLeg, m.rightLeg}) part.resetPose();
        endlessEchoes$posed = false;
    }

    @Inject(method = "setupAnim(Lnet/minecraft/world/entity/LivingEntity;FFFFF)V", at = @At("TAIL"))
    private void endlessEchoes$cry(LivingEntity entity, float a, float b, float age, float yaw, float pitch, CallbackInfo ci) {
        var m = (PlayerModel<?>)(Object)this;
        if(cn.blockforge.generated.paranoiaendlessechoes.DramaClient.pose(entity,m,Mth.frac(age))){endlessEchoes$posed=true;return;}
        float rebuff = EchoClient.rebuff(entity, Mth.frac(age));
        if (rebuff > 0) {
            boolean right = entity.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT;
            var arm = right ? m.rightArm : m.leftArm;
            arm.xRot -= 1.18f * rebuff;
            arm.zRot += (right ? 1 : -1) * .85f * rebuff;
            (right ? m.rightSleeve : m.leftSleeve).copyFrom(arm);
            endlessEchoes$posed = true;
        }
        if (!EchoClient.cinematic(entity)) {
            float arch = EchoClient.throwRecoil(entity, Mth.frac(age));
            float facing = EchoClient.throwFacing(entity, Mth.frac(age), Float.NaN);
            if (!Float.isNaN(facing)) {
                m.head.yRot = 0;
                m.hat.copyFrom(m.head);
                endlessEchoes$posed = true;
            }
            if (arch != 0) {
                float bend = Math.abs(arch);
                float pitchBefore = m.body.xRot;
                m.body.xRot = Mth.lerp(bend, pitchBefore, arch < 0 ? .62f : -.47f);
                float tilt = m.body.xRot - pitchBefore;
                float waistY = m.body.y + 10f;
                float waistZ = m.body.z;
                // PlayerModel parts are siblings: rotate their attachment points around the same waist.
                for (var joint : new ModelPart[]{m.body, m.head, m.rightArm, m.leftArm, m.rightLeg, m.leftLeg})
                    endlessEchoes$tiltJoint(joint, waistY, waistZ, tilt);
                m.head.xRot = Mth.lerp(bend, m.head.xRot, -.58f * Math.signum(arch));
                m.rightArm.xRot = Mth.lerp(bend, m.rightArm.xRot, .53f * Math.signum(arch));
                m.leftArm.xRot = Mth.lerp(bend, m.leftArm.xRot, .45f * Math.signum(arch));
                m.rightArm.zRot = .29f * bend; m.leftArm.zRot = -.28f * bend;
                m.rightLeg.xRot = Mth.lerp(bend, m.rightLeg.xRot, arch < 0 ? .54f : -.43f);
                m.leftLeg.xRot = Mth.lerp(bend, m.leftLeg.xRot, arch < 0 ? .36f : -.22f);
                m.hat.copyFrom(m.head); m.jacket.copyFrom(m.body);
                m.leftSleeve.copyFrom(m.leftArm); m.rightSleeve.copyFrom(m.rightArm);
                m.leftPants.copyFrom(m.leftLeg); m.rightPants.copyFrom(m.rightLeg);
                endlessEchoes$posed = true;
            }
            return;
        }
        float time = EchoClient.cinematicAge() + Mth.frac(age);
        float sit=endlessEchoes$ease((time-69)/19), fall=endlessEchoes$ease((time-91)/18);
        float inspect=endlessEchoes$ease((time-5)/26)*(1-endlessEchoes$ease((time-54)/18));
        float cover=endlessEchoes$ease((time-55)/21)*(1-fall);
        float tilt=.24f*sit+1.22f*fall+.012f*fall*Mth.sin(.14f*time);
        float hip=12+9.8f*sit, neck=hip-12*Mth.cos(tilt), z=-12*Mth.sin(tilt);
        m.body.setPos(0,neck,z);m.body.setRotation(tilt,0,0);
        m.head.setPos(0,neck-.95f*fall,z);m.head.setRotation(tilt+.47f*(1-fall),.66f*fall,0);
        m.hat.copyFrom(m.head);
        m.leftArm.setPos(5,neck+2*Mth.cos(tilt),z+2*Mth.sin(tilt));
        m.rightArm.setPos(-5,m.leftArm.y,m.leftArm.z);
        m.leftArm.setRotation(-2.48f*cover-1.45f*fall,.43f*cover-.36f*fall,-.14f);
        m.rightArm.setRotation(-1.78f*inspect+1.39f*fall,-.32f*inspect-.29f*fall,.16f);
        m.leftLeg.setPos(1.9f,hip,0);m.rightLeg.setPos(-1.9f,hip,0);
        m.leftLeg.setRotation(Mth.HALF_PI*sit,.13f*sit,0);
        m.rightLeg.setRotation(Mth.HALF_PI*sit,-.09f*sit,0);
        m.leftSleeve.copyFrom(m.leftArm); m.rightSleeve.copyFrom(m.rightArm);
        m.leftPants.copyFrom(m.leftLeg); m.rightPants.copyFrom(m.rightLeg);
        m.jacket.copyFrom(m.body);
        endlessEchoes$posed = true;
    }

    @Unique private static void endlessEchoes$tiltJoint(ModelPart joint, float waistY, float waistZ, float tilt) {
        float y = joint.y - waistY, z = joint.z - waistZ;
        float sin = Mth.sin(tilt), cos = Mth.cos(tilt);
        joint.y = waistY + y * cos - z * sin;
        joint.z = waistZ + y * sin + z * cos;
    }

    @Unique private static float endlessEchoes$ease(float t) {
        t = Mth.clamp(t, 0, 1);
        return t * t * (3 - 2 * t);
    }
}
