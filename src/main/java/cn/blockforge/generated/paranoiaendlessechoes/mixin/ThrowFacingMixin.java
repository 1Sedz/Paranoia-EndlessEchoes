package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.EchoClient;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.entity.player.PlayerRenderer;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(PlayerRenderer.class)
abstract class ThrowFacingMixin {
    @ModifyVariable(method = "setupRotations(Lnet/minecraft/client/player/AbstractClientPlayer;Lcom/mojang/blaze3d/vertex/PoseStack;FFFF)V",
        at = @At("HEAD"), argsOnly = true, ordinal = 1)
    private float endlessEchoes$faceThrower(float bodyYaw, AbstractClientPlayer player, PoseStack stack,
                                        float age, float originalYaw, float partial, float scale) {
        return EchoClient.throwFacing(player, partial, bodyYaw);
    }
}
