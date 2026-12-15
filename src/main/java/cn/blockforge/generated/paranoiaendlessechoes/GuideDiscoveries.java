package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;

/** Advancement IDs also serve as the discovery keys for the optional Patchouli book. */
final class GuideDiscoveries {
    private GuideDiscoveries() {}

    static void unlock(ServerPlayer player, String discovery) {
        var advancement = player.server.getAdvancements().get(GeneratedMod.id("discovery/" + discovery));
        if (advancement != null) player.getAdvancements().award(advancement, "encountered");
    }

    static void tick(ServerLevel level, ServerPlayer player, net.minecraft.nbt.CompoundTag state) {
        if (player.isSpectator() || (player.tickCount + player.getId()) % 10 != 0) return;
        if (state.getBoolean("houseBuilt") && state.contains("house")) {
            var origin = BlockPos.of(state.getLong("house"));
            var size = level.getStructureManager().get(GeneratedMod.id("building_fixed")).map(template -> template.getSize()).orElse(null);
            if (size != null) {
                var site = new AABB(origin.getX(), origin.getY(), origin.getZ(), origin.getX() + size.getX(),
                    origin.getY() + size.getY(), origin.getZ() + size.getZ());
                if (site.inflate(3, 2, 3).intersects(player.getBoundingBox())) unlock(player, "house");
            }
        }
        for (var mob : level.getEntitiesOfClass(LivingEntity.class, player.getBoundingBox().inflate(20),
            entity -> (entity instanceof EchoButterfly || entity instanceof Perpetrator) && entity.isAlive()
                && player.distanceToSqr(entity) <= 400 && player.hasLineOfSight(entity))) {
            if (mob instanceof EchoButterfly butterfly && !butterfly.melting())
                unlock(player, butterfly.golden() ? "golden_butterfly" : "butterfly");
            else if (mob instanceof Perpetrator boss && boss.intro() == 0) unlock(player, "perpetrator");
        }
    }
}
