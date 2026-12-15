package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.RelicMechanics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.goal.target.TargetGoal;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TargetGoal.class)
abstract class HarmFollowMixin {
    @Shadow @Final protected Mob mob;
    @Shadow protected LivingEntity targetMob;
    @Shadow protected abstract double getFollowDistance();

    @Redirect(method = "canContinueToUse", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/ai/goal/target/TargetGoal;getFollowDistance()D"))
    private double endlessEchoes$retentionRange(TargetGoal goal) {
        LivingEntity target = mob.getTarget() != null ? mob.getTarget() : targetMob;
        return getFollowDistance() * (RelicMechanics.drawsHostiles(mob, target) ? 2.0 : 1.0);
    }
}
