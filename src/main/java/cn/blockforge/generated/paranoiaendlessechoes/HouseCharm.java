package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.Optional;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.*;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.item.*;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.portal.DimensionTransition;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.capability.ICurioItem;

final class HouseCharm extends Item implements ICurioItem {
    static final String READY=GeneratedMod.MOD_ID+"_clef_ready";
    HouseCharm(){super(new Properties().stacksTo(1).rarity(Rarity.RARE));}
    @Override public Optional<net.minecraft.world.inventory.tooltip.TooltipComponent> getTooltipImage(ItemStack stack){
        return Optional.of(stack.is(GeneratedMod.HOUSE_MEMENTO.get())?MemoryText.PAGE:MemoryText.PENDANT);
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level,Player player,InteractionHand hand){
        if(this!=GeneratedMod.HOUSE_MEMENTO.get())return super.use(level,player,hand);
        if(player instanceof ServerPlayer p && blocked(p))return InteractionResultHolder.fail(player.getItemInHand(hand));
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(player.getItemInHand(hand));
    }
    private static boolean blocked(ServerPlayer p){return Sanity.locked(p)||EntranceScene.locked(p)||BossControl.locked(p)||!p.isAlive();}
    @Override public int getUseDuration(ItemStack stack,LivingEntity entity){return 60;}
    @Override public UseAnim getUseAnimation(ItemStack stack){return UseAnim.BOW;}
    @Override public ItemStack finishUsingItem(ItemStack stack,Level level,LivingEntity entity){
        if(this!=GeneratedMod.HOUSE_MEMENTO.get()||!(entity instanceof ServerPlayer p)||blocked(p))return stack;
        var world=p.server.overworld();
        var target=p.getRespawnDimension().equals(Level.OVERWORLD)
            ?p.findRespawnPositionAndUseSpawnBlock(true,DimensionTransition.PLACE_PORTAL_TICKET)
            :new DimensionTransition(world,p,DimensionTransition.PLACE_PORTAL_TICKET);
        var pos=target.pos();
        p.stopRiding();if(p.isFallFlying())p.stopFallFlying();
        if(world==level)p.connection.teleport(pos.x,pos.y,pos.z,target.yRot(),0);
        else if(p.changeDimension(target)==null||p.serverLevel()!=world)return stack;
        p.setDeltaMovement(Vec3.ZERO);p.hurtMarked=true;p.resetFallDistance();
        p.getAttribute(Sanity.VALUE).setBaseValue(Sanity.MAX);Sanity.remember(p,4);
        CuriosApi.getCuriosInventory(p).flatMap(inv->inv.getStacksHandler(RelicMechanics.SCORE_SLOT)).ifPresent(slots->{
            var handler=slots.getStacks();
            if(handler.getSlots()==0||!handler.getStackInSlot(0).is(GeneratedMod.SCORE.get()))return;
            var book=handler.extractItem(0,1,false);
            if(!book.isEmpty()&&!p.getInventory().add(book))p.drop(book,false);
        });
        stack.shrink(1);
        return stack;
    }
    static void ward(MobEffectEvent.Applicable e){
        if(!(e.getEntity() instanceof ServerPlayer p)||p.isSpectator()||(Sanity.memory(p)&1)==0
            ||e.getEffectInstance().getEffect().value().getCategory()!=MobEffectCategory.HARMFUL
            ||e.getResult()==MobEffectEvent.Applicable.Result.DO_NOT_APPLY||!RelicMechanics.wears(p,GeneratedMod.HOUSE_RIBBON.get()))return;
        long now=p.serverLevel().getGameTime(),ready=p.getPersistentData().getLong(READY);
        if(now>=ready){
            p.getPersistentData().putLong(READY,now+200);
            p.getCooldowns().addCooldown(GeneratedMod.HOUSE_RIBBON.get(),200);
        }else if(now>=ready-196)return;
        e.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
    }
}
