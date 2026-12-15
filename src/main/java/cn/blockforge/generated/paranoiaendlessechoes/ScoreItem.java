package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.level.Level;
import net.minecraft.world.damagesource.DamageSource;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.capability.ICurio;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

public final class ScoreItem extends Item implements ICurioItem {
    ScoreItem() { super(new Properties().stacksTo(1).fireResistant().rarity(Rarity.EPIC)); }
    @Override public boolean canBeHurtBy(ItemStack stack,DamageSource source){return false;}
    static void protectDrop(net.neoforged.neoforge.event.entity.EntityJoinLevelEvent e){
        if(e.getEntity() instanceof net.minecraft.world.entity.item.ItemEntity drop&&drop.getItem().is(GeneratedMod.SCORE.get())){
            drop.setInvulnerable(true);drop.setUnlimitedLifetime();
        }
    }
    static void rescue(net.neoforged.neoforge.event.entity.item.ItemExpireEvent e){
        if(e.getEntity().getItem().is(GeneratedMod.SCORE.get())){e.setExtraLife(6000);e.getEntity().setUnlimitedLifetime();}
    }
    @Override public boolean onEntityItemUpdate(ItemStack stack,net.minecraft.world.entity.item.ItemEntity drop){
        if(drop.level() instanceof net.minecraft.server.level.ServerLevel world){
            drop.setUnlimitedLifetime();drop.setInvulnerable(true);drop.clearFire();
            if(drop.getY()<world.getMinBuildHeight()-2){
                var at=world.getHeightmapPos(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES,world.getSharedSpawnPos());
                drop.setPos(net.minecraft.world.phys.Vec3.atBottomCenterOf(at).add(0,1,0));
                drop.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);drop.setNoGravity(true);
            }
        }
        return false;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player.isShiftKeyDown() || !GuideCompat.loaded()) return super.use(level, player, hand);
        if (player instanceof ServerPlayer serverPlayer && !GuideCompat.open(serverPlayer)) {
            return super.use(level, player, hand);
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide);
    }

    @Override
    public ICurio.DropRule getDropRule(SlotContext context, DamageSource source, int looting, boolean recentlyHit, ItemStack stack) {
        return ICurio.DropRule.ALWAYS_KEEP;
    }

    @Override
    public java.util.Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack stack){
        return java.util.Optional.of(MemoryText.SCORE);
    }
}
