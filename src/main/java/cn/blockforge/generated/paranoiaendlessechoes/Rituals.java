package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.neoforged.neoforge.event.entity.player.PlayerInteractEvent;

final class Rituals {
    private static final BlockPos[] CORNERS = {new BlockPos(-2, 0, -2), new BlockPos(2, 0, -2), new BlockPos(2, 0, 2), new BlockPos(-2, 0, 2)};
    private static final Map<UUID, Channel> CHANNELS = new HashMap<>();
    private record Channel(RelicKind kind, UUID scoreId, BlockPos center, Level level, long end) {}

    static void appendHints(List<Component> tooltip, RelicKind kind) {
        if (GeneratedMod.goety()) {
            tooltip.add(RelicMechanics.text("goety_hint_structure", kind.goetyStructure()));
            tooltip.add(RelicMechanics.text("goety_hint_materials", kind.offering.getDescription(), kind.catalyst.getDescription()));
            tooltip.add(RelicMechanics.text("goety_hint_nearby"));
        } else {
            tooltip.add(RelicMechanics.text("ritual_hint_blocks", kind.focus.getName(), kind.accent.getName()));
            tooltip.add(RelicMechanics.text("ritual_hint_crystals"));
            tooltip.add(RelicMechanics.text("ritual_hint_catalyst", kind.catalyst.getDescription()));
        }
    }

    static void onClick(PlayerInteractEvent.RightClickBlock event) {
        if (event.getEntity() instanceof ServerPlayer caster) GoetyCompat.watchActivation(caster, event.getPos(), event.getItemStack());
        if (event.getHand() != InteractionHand.MAIN_HAND) return;
        var state = event.getLevel().getBlockState(event.getPos());
        if (Trials.isEcho(event.getLevel()) && (state.is(Blocks.NOTE_BLOCK) || state.is(Blocks.LODESTONE))) {
            event.setCanceled(true);
            event.setCancellationResult(InteractionResult.SUCCESS);
            if (event.getEntity() instanceof ServerPlayer player) Trials.handleClick(player, event.getPos());
            return;
        }
        if (!event.getItemStack().is(net.minecraft.world.item.Items.STICK) || !state.is(Blocks.NOTE_BLOCK)
            || !event.getLevel().dimension().equals(Level.OVERWORLD)) return;
        RelicKind chosen = null;
        for (var kind : RelicKind.values()) if (layout(event.getLevel(), event.getPos(), kind)) { chosen = kind; break; }
        if (chosen == null) return;
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.SUCCESS);
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (GeneratedMod.goety()) {
            player.displayClientMessage(RelicMechanics.text("goety_only"), true);
            return;
        }
        var score = RelicMechanics.score(player);
        if (!Trials.canEnter(player, chosen)) return;
        if (!player.getOffhandItem().is(chosen.catalyst)) {
            player.displayClientMessage(RelicMechanics.text("need_catalyst", chosen.catalyst.getDescription()), true);
            return;
        }
        if (CHANNELS.containsKey(player.getUUID())) return;
        CHANNELS.put(player.getUUID(), new Channel(chosen, RelicMechanics.identity(score, true), event.getPos().immutable(), player.level(), player.level().getGameTime() + 80));
        player.displayClientMessage(RelicMechanics.text("channel"), true);
        RelicMechanics.pulse(player, chosen, false);
    }

    static boolean eligible(ServerPlayer player, RelicKind kind) {
        var score = RelicMechanics.score(player);
        return player.level().dimension().equals(Level.OVERWORLD) && !player.isSpectator() && !Trials.hasRun(player)
            && !score.isEmpty() && RelicMechanics.relics(player).contains(kind) && !RelicMechanics.inverted(score, kind);
    }

    static boolean ready(ServerPlayer player, RelicKind kind) {
        if (eligible(player, kind)) return true;
        player.displayClientMessage(RelicMechanics.text("need_curse", kind.item().getDescription()), true);
        return false;
    }

    private static boolean layout(Level level, BlockPos center, RelicKind kind) {
        if (!level.getBlockState(center).is(Blocks.NOTE_BLOCK) || !level.getBlockState(center.below()).is(kind.focus)) return false;
        for (Direction dir : Direction.Plane.HORIZONTAL) if (!level.getBlockState(center.relative(dir, 2)).is(Blocks.AMETHYST_BLOCK)) return false;
        for (BlockPos offset : CORNERS) if (!level.getBlockState(center.offset(offset)).is(kind.accent)) return false;
        return true;
    }

    static void tick(ServerPlayer player) {
        var channel = CHANNELS.get(player.getUUID());
        if (channel == null) return;
        var score = RelicMechanics.score(player);
        ItemStack offhand = player.getOffhandItem();
        if (player.level() != channel.level || !channel.center.closerToCenterThan(player.position(), 5)
            || !layout(player.level(), channel.center, channel.kind) || !offhand.is(channel.kind.catalyst)
            || !channel.scoreId.equals(RelicMechanics.identity(score, false)) || !RelicMechanics.relics(player).contains(channel.kind)) {
            clear(player);
            player.displayClientMessage(RelicMechanics.text("interrupted"), true);
            return;
        }
        if (player.level().getGameTime() >= channel.end) {
            clear(player);
            if (Trials.enter(player, channel.kind) && !player.getAbilities().instabuild) {
                offhand.shrink(1);
                if (channel.kind.catalyst == net.minecraft.world.item.Items.HONEY_BOTTLE) {
                    var bottle = new ItemStack(net.minecraft.world.item.Items.GLASS_BOTTLE);
                    if (!player.getInventory().add(bottle)) player.drop(bottle, false);
                }
            }
        } else if (player.tickCount % 8 == 0) {
            var pos = channel.center;
            player.serverLevel().sendParticles(ParticleTypes.ENCHANT, pos.getX() + 0.5, pos.getY() + 1.1, pos.getZ() + 0.5, 18, 1.6, 0.5, 1.6, 0.15);
        }
    }

    static void clear(ServerPlayer player) { CHANNELS.remove(player.getUUID()); }
}
