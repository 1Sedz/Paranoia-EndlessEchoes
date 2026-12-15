package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.Sanity;
import cn.blockforge.generated.paranoiaendlessechoes.EntranceScene;
import cn.blockforge.generated.paranoiaendlessechoes.BossControl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.network.protocol.game.ServerboundUseItemOnPacket;
import net.minecraft.network.protocol.game.ServerboundUseItemPacket;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ServerGamePacketListenerImpl.class)
abstract class CollapseInputMixin {
    @Shadow public ServerPlayer player;
    @Shadow public abstract void ackBlockChangesUpTo(int sequence);

    @Inject(method = "handleMovePlayer", at = @At("HEAD"), cancellable = true)
    private void endlessEchoes$lockMove(CallbackInfo ci) {
        if (player.server.isSameThread() && (Sanity.locked(player) || EntranceScene.locked(player)
            || BossControl.blocksMovementPacket(player))) ci.cancel();
    }

    @Inject(method = {"handlePlayerAction", "handleInteract", "handleAnimate", "handlePlayerCommand",
        "handleContainerClick", "handleContainerButtonClick", "handleSetCreativeModeSlot", "handlePlaceRecipe", "handlePlayerAbilities",
        "handleMoveVehicle", "handlePlayerInput", "handlePickItem", "handleSetCarriedItem"}, at = @At("HEAD"), cancellable = true)
    private void endlessEchoes$lock(CallbackInfo ci) {
        if (player.server.isSameThread() && (Sanity.locked(player) || EntranceScene.locked(player) || BossControl.locked(player))) ci.cancel();
    }

    @Inject(method={"handleSetCarriedItem","handleContainerClick","handlePickItem"},at=@At("HEAD"),cancellable=true)
    private void endlessEchoes$grip(CallbackInfo ci){if(player.server.isSameThread()&&cn.blockforge.generated.paranoiaendlessechoes.ShadowGrip.arms(player))ci.cancel();}
    @Inject(method="handlePlayerAction",at=@At("HEAD"),cancellable=true)
    private void endlessEchoes$swap(net.minecraft.network.protocol.game.ServerboundPlayerActionPacket packet,CallbackInfo ci){
        if(!player.server.isSameThread())return;
        switch(packet.getAction()){
            case SWAP_ITEM_WITH_OFFHAND,DROP_ITEM,DROP_ALL_ITEMS -> {if(cn.blockforge.generated.paranoiaendlessechoes.ShadowGrip.arms(player))ci.cancel();}
            case START_DESTROY_BLOCK,STOP_DESTROY_BLOCK -> {if(cn.blockforge.generated.paranoiaendlessechoes.ShadowGrip.blocked(player,net.minecraft.world.InteractionHand.MAIN_HAND))ci.cancel();}
            default -> {}
        }
    }
    @Inject(method = "handleUseItemOn", at = @At("HEAD"), cancellable = true)
    private void endlessEchoes$lockUseOn(ServerboundUseItemOnPacket packet, CallbackInfo ci) {
        if (player.server.isSameThread() && (Sanity.locked(player) || EntranceScene.locked(player) || BossControl.locked(player) || cn.blockforge.generated.paranoiaendlessechoes.ShadowGrip.blocked(player,packet.getHand()))) {
            ackBlockChangesUpTo(packet.getSequence());
            ci.cancel();
        }
    }

    @Inject(method = "handleUseItem", at = @At("HEAD"), cancellable = true)
    private void endlessEchoes$lockUse(ServerboundUseItemPacket packet, CallbackInfo ci) {
        if (player.server.isSameThread() && (Sanity.locked(player) || EntranceScene.locked(player) || BossControl.locked(player) || cn.blockforge.generated.paranoiaendlessechoes.ShadowGrip.blocked(player,packet.getHand()))) {
            ackBlockChangesUpTo(packet.getSequence());
            ci.cancel();
        }
    }
}
