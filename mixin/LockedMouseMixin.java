package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.EchoClient;
import net.minecraft.world.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
abstract class LockedMouseMixin {
    @Inject(method = "turn", at = @At("HEAD"), cancellable = true)
    private void endlessEchoes$lockLook(double yaw, double pitch, CallbackInfo ci) {
        if (EchoClient.lookLocked((Entity)(Object)this)) ci.cancel();
    }
}
