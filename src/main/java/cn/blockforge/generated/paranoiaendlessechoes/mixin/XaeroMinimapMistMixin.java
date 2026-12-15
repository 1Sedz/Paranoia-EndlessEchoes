package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.MistMapMask;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "xaero.common.minimap.render.MinimapFBORenderer", remap = false)
abstract class XaeroMinimapMistMixin {
    @Inject(method = "renderChunksToFBO", at = @At(value = "INVOKE", ordinal = 0,
        target = "Lnet/minecraft/client/renderer/MultiBufferSource$BufferSource;endBatch()V"), require = 0)
    private void endlessEchoes$maskFog(CallbackInfo ci, @Local(argsOnly = true, ordinal = 0) ResourceKey<Level> dimension,
                                  @Local(index = 23) PoseStack pose, @Local(index = 48) VertexConsumer buffer,
                                  @Local(index = 29) double visibleRadius, @Local(index = 31) int x, @Local(index = 32) int z) {
        double edge = visibleRadius + 4;
        MistMapMask.draw(dimension, pose.last().pose(), buffer, x, z, x - edge, z - edge, x + edge, z + edge);
    }
}
