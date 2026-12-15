package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import java.util.List;
import java.util.Set;
import net.neoforged.fml.loading.FMLLoader;
import org.objectweb.asm.tree.ClassNode;
import org.spongepowered.asm.mixin.extensibility.IMixinConfigPlugin;
import org.spongepowered.asm.mixin.extensibility.IMixinInfo;

public final class XaeroCompatPlugin implements IMixinConfigPlugin {
    @Override public boolean shouldApplyMixin(String target, String mixin) {
        // These draw-pass hooks use Xaero's private locals. Skip unverified releases.
        if (mixin.endsWith("XaeroMinimapMistMixin")) return matches("xaerominimap", "26.6.0");
        if (mixin.endsWith("XaeroWorldMapMistMixin")) return matches("xaeroworldmap", "1.47.0");
        return false;
    }

    private static boolean matches(String id, String version) {
        var list = FMLLoader.getLoadingModList();
        if (list == null) return false;
        var file = list.getModFileById(id);
        return file != null && file.getMods().stream().anyMatch(mod -> id.equals(mod.getModId()) && version.equals(mod.getVersion().toString()));
    }

    @Override public void onLoad(String name) {}
    @Override public String getRefMapperConfig() { return null; }
    @Override public void acceptTargets(Set<String> own, Set<String> other) {}
    @Override public List<String> getMixins() { return null; }
    @Override public void preApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
    @Override public void postApply(String name, ClassNode node, String mixin, IMixinInfo info) {}
}
