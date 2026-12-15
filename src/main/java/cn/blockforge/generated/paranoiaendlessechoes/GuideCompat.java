package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.logging.LogUtils;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.fml.ModList;

final class GuideCompat {
    private GuideCompat() {}

    static boolean loaded() { return ModList.get().isLoaded("patchouli"); }

    static boolean open(ServerPlayer player) {
        if (!loaded()) return false;
        try {
            var apiClass = Class.forName("vazkii.patchouli.api.PatchouliAPI");
            var methodClass = Class.forName("vazkii.patchouli.api.PatchouliAPI$IPatchouliAPI");
            var api = apiClass.getMethod("get").invoke(null);
            methodClass.getMethod("openBookGUI", ServerPlayer.class, ResourceLocation.class)
                .invoke(api, player, GeneratedMod.id("wishing_guide"));
            return true;
        } catch (ReflectiveOperationException | LinkageError failure) {
            LogUtils.getLogger().warn("Could not open the Wishing Guide", failure);
            return false;
        }
    }
}
