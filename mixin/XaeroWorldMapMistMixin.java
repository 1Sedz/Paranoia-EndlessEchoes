package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.MistMapMask;
import com.llamalad7.mixinextras.sugar.Local;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "xaero.map.gui.GuiMap", remap = false)
abstract class XaeroWorldMapMistMixin {
    @Shadow private ResourceKey<Level> lastViewedDimensionId;

    @Inject(method = "render", at = @At(value = "INVOKE", ordinal = 1,
        target = "Lxaero/map/file/MapSaveLoad;getNextToLoadByViewing()Lxaero/map/region/LeveledRegion;"), require = 0)
    private void endlessEchoes$maskFog(CallbackInfo ci, @Local(index = 119) Matrix4f matrix, @Local(index = 124) VertexConsumer buffer,
                                  @Local(index = 79) int x, @Local(index = 80) int z, @Local(index = 89) double left,
                                  @Local(index = 91) double right, @Local(index = 93) double top, @Local(index = 95) double bottom) {
        MistMapMask.draw(lastViewedDimensionId, matrix, buffer, x, z, left - 2, top - 2, right + 2, bottom + 2);
    }
}
