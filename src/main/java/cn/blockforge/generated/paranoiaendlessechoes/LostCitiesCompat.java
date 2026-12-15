package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.logging.LogUtils;
import java.util.Map;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.fml.ModList;

final class LostCitiesCompat {
    private static final String PROFILE = GeneratedMod.MOD_ID + "_persecution";
    private static boolean warned;

    @SuppressWarnings("unchecked")
    static void configure(ServerLevel overworld) {
        if (!ModList.get().isLoaded("lostcities")) return;
        try {
            var config = Class.forName("mcjty.lostcities.setup.Config");
            var active = config.getMethod("getProfileForDimension", ServerLevel.class, ResourceKey.class);
            if (active.invoke(null, overworld, Persecution.DIMENSION) != null) return;
            var profiles = (Map<String, Object>) Class.forName("mcjty.lostcities.config.ProfileSetup").getField("STANDARD_PROFILES").get(null);
            var type = Class.forName("mcjty.lostcities.config.LostCityProfile");
            var profile = type.getConstructor(String.class, boolean.class).newInstance(PROFILE, false);
            for (var field : Map.ofEntries(Map.entry("CITY_CHANCE", 1.0), Map.entry("CITY_THRESHOLD", 0f),
                    Map.entry("CITY_MINRADIUS", 96), Map.entry("CITY_MAXRADIUS", 128), Map.entry("CITY_AVOID_VOID", false),
                    Map.entry("EXPLOSION_CHANCE", 0f), Map.entry("MINI_EXPLOSION_CHANCE", 0f), Map.entry("RUIN_CHANCE", 0f),
                    Map.entry("GENERATE_SPAWNERS", false), Map.entry("GENERATE_LIGHTING", true), Map.entry("RUBBLELAYER", false),
                    Map.entry("VINE_CHANCE", 0f), Map.entry("GROUNDLEVEL", 71),
                     Map.entry("USE_AVG_HEIGHTMAP", true)).entrySet()) type.getField(field.getKey()).set(profile, field.getValue());
            profiles.put(PROFILE, profile);
            config.getMethod("registerLostCityDimension", ServerLevel.class, ResourceKey.class, String.class)
                .invoke(null, overworld, Persecution.DIMENSION, PROFILE);
        } catch (ReflectiveOperationException | RuntimeException | LinkageError ex) {
            if (!warned) LogUtils.getLogger().warn("Could not enable the optional Lost Cities profile for First Persecution", ex);
            warned = true;
        }
    }
}
