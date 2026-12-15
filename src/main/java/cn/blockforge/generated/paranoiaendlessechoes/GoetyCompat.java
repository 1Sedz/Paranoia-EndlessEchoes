package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.CustomData;
import net.minecraft.world.level.Level;

/** The native Goety craft ritual calls Item.onCraftedBy with its caster when the altar finishes. */
final class GoetyCompat {
    private static final ResourceLocation ALTAR = ResourceLocation.fromNamespaceAndPath("goety", "dark_altar");
    private static final Map<UUID, Cast> CASTS = new HashMap<>();
    private static final Map<UUID, Cast> FINISHED = new HashMap<>();
    private record Cast(RelicKind kind, UUID score, BlockPos altar, Level level, long end) {}

    static void watchActivation(ServerPlayer player, BlockPos pos, ItemStack held) {
        if (!GeneratedMod.goety() || !BuiltInRegistries.BLOCK.getKey(player.level().getBlockState(pos).getBlock()).equals(ALTAR)) return;
        for (var kind : RelicKind.values()) if (held.is(kind.catalyst)) {
            // Never prevent Goety from handling its own recipes that use the same item.
            if (Rituals.eligible(player, kind)) {
                var altar = player.level().getBlockEntity(pos);
                if (altar == null || altar.saveWithoutMetadata(player.registryAccess()).contains("currentRitual")) return;
                if (!Trials.canEnter(player, kind)) return;
                var score = RelicMechanics.identity(RelicMechanics.score(player), true);
                CASTS.put(player.getUUID(), new Cast(kind, score, pos.immutable(), player.level(), player.level().getGameTime() + 20 * 60));
            }
            return;
        }
    }

    static void tick(ServerPlayer player) {
        var cast = FINISHED.remove(player.getUUID());
        var pending = CASTS.get(player.getUUID());
        if (pending != null && (!stillEquipped(player, pending) || pending.level.getGameTime() > pending.end)) {
            CASTS.remove(player.getUUID());
        }
        if (cast != null && stillEquipped(player, cast)) Trials.enter(player, cast.kind);
    }

    private static boolean matchesAltar(ServerPlayer caster, Cast cast) {
        var altar = cast.level.getBlockEntity(cast.altar);
        if (altar == null) return false;
        var data = altar.saveWithoutMetadata(caster.registryAccess());
        return GeneratedMod.id("echo_" + cast.kind.id).toString().equals(data.getString("currentRitual"))
            && data.hasUUID("castingPlayerId") && caster.getUUID().equals(data.getUUID("castingPlayerId"));
    }

    private static boolean stillEquipped(ServerPlayer player, Cast cast) {
        return player.level() == cast.level && cast.altar.closerToCenterThan(player.position(), 12)
            && cast.score.equals(RelicMechanics.identity(RelicMechanics.score(player), false))
            && Rituals.eligible(player, cast.kind);
    }

    static void clear(ServerPlayer player) {
        CASTS.remove(player.getUUID());
        FINISHED.remove(player.getUUID());
    }

    public static final class Invocation extends Item {
        Invocation() { super(new Properties().stacksTo(1)); }

        @Override
        public void onCraftedBy(ItemStack stack, Level level, Player player) {
            if (!(player instanceof ServerPlayer caster) || !GeneratedMod.goety()) return;
            var kind = RelicKind.byId(stack.getOrDefault(DataComponents.CUSTOM_DATA, CustomData.EMPTY).copyTag().getString("echo"));
            var cast = CASTS.remove(caster.getUUID());
            stack.setCount(0); // The ritual is a gateway, not a loot source.
            if (cast != null && kind == cast.kind && level == cast.level && level.getGameTime() <= cast.end
                && stillEquipped(caster, cast) && matchesAltar(caster, cast)) {
                FINISHED.put(caster.getUUID(), cast);
            } else if (kind != null) {
                caster.displayClientMessage(RelicMechanics.text("need_curse", kind.item().getDescription()), true);
            }
        }
    }
}
