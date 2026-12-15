package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.RandomizableContainerBlockEntity;
import net.minecraft.world.level.levelgen.Heightmap;
import net.minecraft.world.level.levelgen.structure.templatesystem.LiquidSettings;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructurePlaceSettings;

final class House {
    // Lay out one guaranteed, seed-selected site. Place only once an explorer reaches its vicinity.
    static void tick(ServerLevel level, ServerPlayer player, CompoundTag state) {
        if (player.tickCount % 40 != 0 || state.getBoolean("houseBuilt")) return;
        int cx = Mth.floor(state.getDouble("x")), cz = Mth.floor(state.getDouble("z"));
        var random = RandomSource.create(level.getSeed() ^ new BlockPos(cx, 0, cz).asLong());
        double angle = random.nextDouble() * Math.PI * 2;
        int distance = 105 + random.nextInt(82);
        int x = cx + Mth.floor(Math.cos(angle) * distance), z = cz + Mth.floor(Math.sin(angle) * distance);
        if (!Persecution.inside(player.getX(), player.getZ(), x, z, 104)) return;
        var template = level.getStructureManager().get(GeneratedMod.id("building_fixed"));
        if (template.isEmpty()) return;
        var size = template.get().getSize();
        int west = x - size.getX() / 2, north = z - size.getZ() / 2;
        for (int cx0 = west >> 4; cx0 <= (west + size.getX() - 1) >> 4; cx0++)
            for (int cz0 = north >> 4; cz0 <= (north + size.getZ() - 1) >> 4; cz0++)
                if (!level.hasChunk(cx0, cz0)) return;

        // Use the underlying terrain, not the live heightmap (which includes city roofs and trees).
        var source = level.getChunkSource();
        int[] heights = new int[25];
        int sample = 0;
        for (int dx = 0; dx < 5; dx++) for (int dz = 0; dz < 5; dz++)
            heights[sample++] = source.getGenerator().getBaseHeight(west + dx * (size.getX() - 1) / 4,
                north + dz * (size.getZ() - 1) / 4, Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, level, source.randomState());
        java.util.Arrays.sort(heights);
        int y = Mth.clamp(heights[12] - 1, level.getMinBuildHeight() + 1, level.getMaxBuildHeight() - size.getY());
        var origin = new BlockPos(west, y, north);
        var settings = new StructurePlaceSettings().setIgnoreEntities(true).setLiquidSettings(LiquidSettings.IGNORE_WATERLOGGING);
        // The imported template contains no air entries: reserve its interior before pasting.
        // Otherwise buildings occupying the same footprint can leave walls across the doors and stairwells.
        var clear = new BlockPos.MutableBlockPos();
        for (int dx = 0; dx < size.getX(); dx++) for (int dz = 0; dz < size.getZ(); dz++) {
            int wx = west + dx, wz = north + dz;
            int top = Math.min(level.getMaxBuildHeight(), Math.max(y + size.getY(), level.getHeight(Heightmap.Types.WORLD_SURFACE, wx, wz)));
            for (int wy = top - 1; wy > y; wy--) {
                clear.set(wx, wy, wz);
                if (!level.getBlockState(clear).isAir()) level.setBlock(clear, net.minecraft.world.level.block.Blocks.AIR.defaultBlockState(), 2 | 16);
            }
        }
        if (!template.get().placeInWorld(level, origin, origin, settings, random, 2)) return;
        for (int dx = 0; dx < size.getX(); dx++) for (int dz = 0; dz < size.getZ(); dz++) {
            var below = origin.offset(dx, -1, dz).mutable();
            for (int depth = 0; depth < 24 && below.getY() > level.getMinBuildHeight(); depth++) {
                if (level.getBlockState(below).isFaceSturdy(level, below, net.minecraft.core.Direction.UP)) break;
                level.setBlock(below, net.minecraft.world.level.block.Blocks.STONE_BRICKS.defaultBlockState(), 2);
                below.move(net.minecraft.core.Direction.DOWN);
            }
        }
        if (level.getBlockEntity(origin.offset(37, 69, 19)) instanceof RandomizableContainerBlockEntity chest) {
            chest.clearContent();
            chest.setLootTable(net.minecraft.resources.ResourceKey.create(net.minecraft.core.registries.Registries.LOOT_TABLE,
                GeneratedMod.id("chests/home")),random.nextLong());
            chest.setChanged();
        }
        var updated = state.copy();
        updated.putBoolean("houseBuilt", true);
        updated.putLong("house", origin.asLong());
        Persecution.save(level, updated);
    }
}
