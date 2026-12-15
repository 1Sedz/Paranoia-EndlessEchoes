package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import org.joml.Vector3f;

final class TangDao extends Item {
    private static final DustParticleOptions GOLD = new DustParticleOptions(new Vector3f(1, .67f, .15f), 1.15f);
    private static final WeakHashMap<ServerPlayer, Skill> ACTIVE = new WeakHashMap<>();
    private static final class Skill {
        final boolean blossom, aerial, cast;
        final Level level;
        final InteractionHand hand;
        final Vec3 direction;
        final Set<UUID> hit = new HashSet<>();
        final java.util.List<Vec3> trail=new java.util.ArrayList<>();
        final java.util.Map<UUID,Integer> echoes=new java.util.HashMap<>();
        int age;
        Skill(Player player, InteractionHand hand) {
            aerial = !player.onGround(); cast = aerial && player.isShiftKeyDown();
            blossom = !aerial && player.isShiftKeyDown(); level = player.level(); this.hand = hand;
            direction = aerial ? player.getLookAngle() : Vec3.directionFromRotation(0, player.getYRot());
        }
    }
    TangDao() {
        super(new Properties().stacksTo(1).setNoRepair().component(DataComponents.TOOL, SwordItem.createToolProperties())
            .attributes(SwordItem.createAttributes(Tiers.IRON, 3, -2.4f)));
    }
    @Override public void appendHoverText(ItemStack stack, TooltipContext context, java.util.List<net.minecraft.network.chat.Component> lines, net.minecraft.world.item.TooltipFlag flag) {
        lines.add(net.minecraft.network.chat.Component.translatable("dao.ground"));
        lines.add(net.minecraft.network.chat.Component.translatable("dao.air"));
    }
    @Override public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        return new InteractionResultHolder<>(activate(player, hand), player.getItemInHand(hand));
    }
    @Override public InteractionResult useOn(UseOnContext context) {
        var player = context.getPlayer();
        return player == null ? InteractionResult.PASS : activate(player, context.getHand());
    }
    @Override public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        return activate(player, hand);
    }
    private InteractionResult activate(Player player, InteractionHand hand) {
        if (player.isSpectator()) return InteractionResult.PASS;
        if (player.getCooldowns().isOnCooldown(this)) return InteractionResult.FAIL;
        if (player instanceof ServerPlayer serverPlayer) {
            if (Sanity.locked(serverPlayer) || EntranceScene.locked(serverPlayer) || BossControl.locked(serverPlayer)
                || ACTIVE.containsKey(serverPlayer)) return InteractionResult.FAIL;
            var skill = new Skill(player, hand);
            ACTIVE.put(serverPlayer, skill);
            player.getCooldowns().addCooldown(this, skill.cast ? 90 : skill.aerial ? 50 : skill.blossom ? 65 : 40);
            if (!skill.aerial) InkEcho.spawn(player,skill.blossom ? InkEcho.BLOOM : InkEcho.STEP,player.position(),skill.direction);
            else { InkEcho.spawn(player,skill.cast?InkEcho.CAST_AIM:InkEcho.FAN_AIM,player.position(),skill.direction);
                player.fallDistance=0; player.setDeltaMovement(Vec3.directionFromRotation(0,player.getYRot()).scale(-.72).add(0,.28,0)); player.hurtMarked=true; }
            serverPlayer.serverLevel().playSound(null, player.blockPosition(), SoundEvents.TRIDENT_RETURN, SoundSource.PLAYERS, .9f, 1.35f);
        }
        return InteractionResult.sidedSuccess(player.level().isClientSide);
    }
    static void tick(PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        var skill = ACTIVE.get(player);
        if (skill == null) return;
        if (!player.isAlive() || player.level() != skill.level || player.isSpectator()
            || !player.getItemInHand(skill.hand).is(GeneratedMod.TANG_DAO.get()) || Sanity.locked(player)
            || EntranceScene.locked(player) || BossControl.locked(player)) {
            ACTIVE.remove(player); return;
        }
        int t = ++skill.age;
        if (skill.aerial) {
            if(t==(skill.cast?6:3)) { swing(player,skill,1.53f); InkEcho.volley(player,skill.direction,skill.cast); ACTIVE.remove(player); }
            return;
        }
        if (!skill.blossom && t >= 3 && t <= 10 && skill.hit.isEmpty()) {
            player.invulnerableTime = Math.max(3,player.invulnerableTime);
            player.serverLevel().sendParticles(GoldButterflyParticle.TYPE.get(), player.getX(),player.getY()+.85,player.getZ(),9,.24,.41,.24,.046);
            var start = player.position();
            for (int i = 0; i < 5; i++) {
                var step=skill.direction.scale(.4);
                if(!player.level().noCollision(player,player.getBoundingBox().move(step))||player.level().noCollision(player,player.getBoundingBox().move(step.add(0,-.7,0))))break;
                player.move(MoverType.SELF,step);
            }
            var end = player.position();
            if (end.distanceToSqr(start) > .01) player.connection.teleport(end.x, end.y, end.z, player.getYRot(), player.getXRot());
            cut(player, skill, start, end.add(skill.direction.scale(.7)), .9, 36f, 0);
            if (t == 3) swing(player, skill, 1.5f);
        } else if (skill.blossom && t >= 6 && t <= 20 && t % 2 == 0) {
            int cut = (t - 6) / 2;
            var ray = skill.direction.yRot((cut % 4 - 1.5f) * .22f);
            cut(player, skill, player.position(), player.position().add(ray.scale(3.65)), .9, 24f, 28 - t);
            swing(player, skill, 1.27f + cut * .07f);
        }
        int last=skill.blossom?20:10;
        if(t%5==0&&t<=last+20)for(var p:skill.trail)
            player.serverLevel().sendParticles(GoldButterflyParticle.TYPE.get(),p.x,p.y+.1,p.z,1,.1,.06,.1,.01);
        if(t==last+20){
            for(var p:skill.trail)for(var mob:player.level().getEntitiesOfClass(LivingEntity.class,new AABB(p,p).inflate(.61,.54,.61))){
                if(mob==player||mob instanceof EchoButterfly||player.isAlliedTo(mob)||mob.isSpectator()||!player.hasLineOfSight(mob)
                    ||mob instanceof Player other&&!player.canHarmPlayer(other)||skill.echoes.putIfAbsent(mob.getUUID(),t)!=null)continue;
                strike(player,mob,10);
            }
            ACTIVE.remove(player);
        }
    }
    private static void swing(ServerPlayer player, Skill skill, float pitch) {
        player.swing(skill.hand, true);
        player.serverLevel().playSound(null, player.blockPosition(), SoundEvents.PLAYER_ATTACK_SWEEP, SoundSource.PLAYERS, .73f, pitch);
    }
    private static void cut(ServerPlayer player, Skill skill, Vec3 start, Vec3 end, double width, float damage, int root) {
        var level = player.serverLevel();
        var path = end.subtract(start);
        for (int i = 0; i <= 6; i++) {
            var p = start.lerp(end, i / 6.0).add(0, 1, 0);
            level.sendParticles(GOLD, p.x, p.y, p.z, 3, .13, .18, .13, .035);
            skill.trail.add(p.add(0,-1,0));
        }
        for (var target : level.getEntitiesOfClass(LivingEntity.class, new AABB(start, end).inflate(width + .7, 1.6, width + .7))) {
            if (target == player || !target.isAlive() || target.isSpectator() || player.isAlliedTo(target) || !player.hasLineOfSight(target)
                || target instanceof Player other && !player.canHarmPlayer(other) || Math.abs(target.getY() - start.y) > 1.5) continue;
            var center = new Vec3(target.getX(), start.y, target.getZ());
            double along = Mth.clamp(center.subtract(start).dot(path) / Math.max(.001, path.lengthSqr()), 0, 1);
            double reach = width + target.getBbWidth() * .45;
            if (center.distanceToSqr(start.add(path.scale(along))) > reach * reach || root == 0 && skill.hit.contains(target.getUUID())) continue;
            if (strike(player,target,damage) && skill.hit.add(target.getUUID()) && !(target instanceof Perpetrator))
                BossControl.root(target,player,root>0?root:18);
        }
    }
    static boolean strike(ServerPlayer player,LivingEntity target,float amount){
        var armor=target.getAttribute(net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        var id=GeneratedMod.id("dao_pierce");
        int old=target.invulnerableTime;target.invulnerableTime=0;
        if(armor!=null)armor.addTransientModifier(new net.minecraft.world.entity.ai.attributes.AttributeModifier(id,-.5,net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        try{
            if(target.hurt(player.damageSources().playerAttack(player),amount))return true;
            target.invulnerableTime=Math.max(old,target.invulnerableTime);return false;
        }finally{if(armor!=null)armor.removeModifier(id);}
    }
}
