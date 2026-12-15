package cn.blockforge.generated.paranoiaendlessechoes;

import java.util.EnumMap;
import java.util.Map;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

@Mod(GeneratedMod.MOD_ID)
public final class GeneratedMod {
    public static final String MOD_ID = "paranoia_endless_echoes";
    private static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(MOD_ID);
    static final net.neoforged.neoforge.registries.DeferredBlock<EmbeddedDao> EMBEDDED_DAO = BLOCKS.register("embedded_dao", () ->
        new EmbeddedDao(net.minecraft.world.level.block.state.BlockBehaviour.Properties.of().noCollission().noOcclusion().strength(.8f).noLootTable()));
    private static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(MOD_ID);
    private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MOD_ID);
    public static final DeferredItem<ScoreItem> SCORE = ITEMS.register("paranoia_score", ScoreItem::new);
    public static final DeferredItem<FirstSongItem> FIRST_SONG = ITEMS.register("first_song", FirstSongItem::new);
    static final Map<RelicKind, DeferredItem<RelicItem>> RELICS = registerRelics();
    static final DeferredItem<TangDao> TANG_DAO = ITEMS.register("tang_dao", TangDao::new);
    static final DeferredItem<HouseCharm> HOUSE_MEMENTO = ITEMS.register("house_memento", HouseCharm::new);
    static final DeferredItem<HouseCharm> HOUSE_RIBBON = ITEMS.register("house_ribbon", HouseCharm::new);
    static final DeferredItem<GoetyCompat.Invocation> INVOCATION = ITEMS.register("ritual_invocation", GoetyCompat.Invocation::new);

    private static Map<RelicKind, DeferredItem<RelicItem>> registerRelics() {
        Map<RelicKind, DeferredItem<RelicItem>> result = new EnumMap<>(RelicKind.class);
        for (RelicKind kind : RelicKind.values()) result.put(kind, ITEMS.register(kind.id, () -> new RelicItem(kind)));
        return result;
    }

    public static ResourceLocation id(String name) { return ResourceLocation.fromNamespaceAndPath(MOD_ID, name); }
    static boolean goety() { return ModList.get().isLoaded("goety"); }

    // Read pre-r33 registry entries without registering duplicate items or entities.
    static void registerWithLegacyIds(DeferredRegister<?> registry, IEventBus bus) {
        for (var entry : registry.getEntries()) {
            ResourceLocation current = entry.getId();
            registry.addAlias(ResourceLocation.fromNamespaceAndPath("vocaloid_vocaloid_mod", current.getPath()), current);
        }
        registry.register(bus);
    }

    public GeneratedMod(IEventBus modBus) {
        TABS.register("echo_theater", () -> CreativeModeTab.builder()
            .title(Component.translatable("tab." + MOD_ID + ".echo_theater"))
            .icon(() -> SCORE.get().getDefaultInstance())
            .displayItems((parameters, output) -> {
                output.accept(FIRST_SONG.get());
                output.accept(SCORE.get());
                RELICS.values().forEach(item -> output.accept(item.get()));
                output.accept(TANG_DAO.get());
                output.accept(HOUSE_MEMENTO.get());
                output.accept(HOUSE_RIBBON.get());
            }).build());
        registerWithLegacyIds(BLOCKS, modBus);
        registerWithLegacyIds(ITEMS, modBus);
        TABS.register(modBus);
        Sanity.register(modBus);
        BossControl.register(modBus);
        modBus.addListener(EchoNetwork::register);
        var bus = NeoForge.EVENT_BUS;
        bus.addListener(Sanity::onTick);
        bus.addListener(Sanity::protect);
        bus.addListener(Persecution::onSpawn);
        bus.addListener(Persecution::onJoin);
        bus.addListener(Persecution::loaded);
        bus.addListener(Persecution::clearNests);
        bus.addListener(Persecution::onStart);
        bus.addListener(Persecution::logout);
        bus.addListener(PersecutionMobs::onEntityJoin);
        bus.addListener(PersecutionMobs::onAttack);
        bus.addListener(Sanity::onDamage);
        bus.addListener(PersecutionMobs::onHurt);
        bus.addListener(Perpetrator::onDamage);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST,Perpetrator::fallen);
        bus.addListener(net.neoforged.bus.api.EventPriority.HIGHEST, Perpetrator::checkPlayerSwing);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, Perpetrator::reduceDamage);
        bus.addListener(BossControl::tickMob);
        bus.addListener(TangDao::tick);
        bus.addListener(ShadowGrip::tick);
        PersecutionMobs.register(modBus);
        bus.addListener(Sanity::onClone);
        bus.addListener(Sanity::onLogin);
        bus.addListener(Sanity::onDimensionChange);
        bus.addListener(RelicMechanics::onTick);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, HouseCharm::ward);
        bus.addListener(ScoreItem::protectDrop);
        bus.addListener(ScoreItem::rescue);
        bus.addListener(net.neoforged.bus.api.EventPriority.LOWEST, Perpetrator::capThrowDamage);
        bus.addListener(RelicMechanics::onDeath);
        // The nine old relics remain registered so existing inventories survive the hiatus.
        bus.addListener(Trials::onClone);
        bus.addListener(Trials::onRespawn);
        bus.addListener(Trials::onLogout);
        bus.addListener(Trials::onBreak);
        bus.addListener(Trials::onPlace);
        bus.addListener(Trials::onExplosion);
        bus.addListener(Trials::onDrops);
        bus.addListener(Trials::onExperience);
    }
}
