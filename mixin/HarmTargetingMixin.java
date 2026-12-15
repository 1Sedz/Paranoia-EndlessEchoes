package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.RelicMechanics;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import org.objectweb.asm.Opcodes;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(TargetingConditions.class)
abstract class HarmTargetingMixin {
    @Shadow private double range;

    @Redirect(method = "test", at = @At(value = "FIELD", target = "Lnet/minecraft/world/entity/ai/targeting/TargetingConditions;range:D", opcode = Opcodes.GETFIELD))
    private double endlessEchoes$searchRange(TargetingConditions self, LivingEntity observer, LivingEntity candidate) {
        return RelicMechanics.drawsHostiles(observer, candidate) ? range * 2 : range;
    }
}
