package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

final class SongRitual {
    static final int DURATION = 72;
    private static final String KEY = GeneratedMod.MOD_ID + "_first_song";

    private SongRitual() {}

    static boolean begin(ServerPlayer player, InteractionHand hand) {
        var persistent = player.getPersistentData();
        if (persistent.contains(KEY) || !player.isAlive() || player.isSpectator()) return false;
        var ritual = new CompoundTag();
        ritual.putInt("left", DURATION);
        ritual.putBoolean("offhand", hand == InteractionHand.OFF_HAND);
        persistent.put(KEY, ritual);
        player.setItemInHand(hand, ItemStack.EMPTY);
        announce(player, ritual);
        sound(player, 0);
        return true;
    }

    static void tick(ServerPlayer player) {
        var persistent = player.getPersistentData();
        if (!persistent.contains(KEY)) return;
        var ritual = persistent.getCompound(KEY);
        int left = ritual.getInt("left") - 1;
        if (left <= 0) {
            persistent.remove(KEY);
            deliver(player, ritual);
            sound(player, DURATION);
        } else {
            ritual.putInt("left", left);
            if (left % 12 == 0) announce(player, ritual);
            if (left == DURATION - 20) sound(player, 20);
        }
    }

    private static void announce(ServerPlayer player, CompoundTag ritual) {
        int elapsed = DURATION - ritual.getInt("left");
        PacketDistributor.sendToPlayersTrackingEntityAndSelf(player, new EchoNetwork.Song(player.getId(),
            player.serverLevel().getGameTime() - elapsed, elapsed, ritual.getBoolean("offhand")));
    }

    private static void deliver(ServerPlayer player, CompoundTag ritual) {
        var book = GeneratedMod.SCORE.get().getDefaultInstance();
        InteractionHand hand = ritual.getBoolean("offhand") ? InteractionHand.OFF_HAND : InteractionHand.MAIN_HAND;
        if (player.getItemInHand(hand).isEmpty()) player.setItemInHand(hand, book);
        else if (!player.addItem(book)) player.drop(book, false);
    }

    static void clonePlayer(ServerPlayer prior, ServerPlayer next) {
        if (prior.getPersistentData().contains(KEY)) next.getPersistentData().put(KEY, prior.getPersistentData().getCompound(KEY).copy());
    }

    private static void sound(ServerPlayer player, int step) {
        var level = player.serverLevel();
        var sound = switch (step) {
            case 0 -> SoundEvents.BOOK_PAGE_TURN;
            case 20 -> SoundEvents.FIRECHARGE_USE;
            default -> SoundEvents.AMETHYST_BLOCK_CHIME;
        };
        level.playSound(null, player.blockPosition(), sound, SoundSource.PLAYERS, 0.85f, step == 20 ? 1.25f : 1.0f);
    }
}
