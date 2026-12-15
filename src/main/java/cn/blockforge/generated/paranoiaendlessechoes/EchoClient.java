package cn.blockforge.generated.paranoiaendlessechoes;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.logging.LogUtils;
import java.io.IOException;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.PostChain;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent;
import net.neoforged.neoforge.client.event.MovementInputUpdateEvent;
import net.neoforged.neoforge.client.event.RegisterClientReloadListenersEvent;
import net.neoforged.neoforge.client.event.RegisterKeyMappingsEvent;
import net.neoforged.neoforge.client.event.RegisterShadersEvent;
import net.neoforged.neoforge.client.event.RenderGuiEvent;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.client.event.sound.PlaySoundSourceEvent;
import net.neoforged.neoforge.client.event.sound.PlayStreamingSourceEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import org.lwjgl.glfw.GLFW;

@EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT)
public final class EchoClient {
    private static final ResourceLocation BRAIN = GeneratedMod.id("textures/gui/san_brain.png");
    private static final ResourceLocation FILTER = GeneratedMod.id("shaders/post/sanity.json");
    private static final KeyMapping GUIDE = new KeyMapping("key." + GeneratedMod.MOD_ID + ".guide", InputConstants.Type.KEYSYM,
        GLFW.GLFW_KEY_G, "key.categories." + GeneratedMod.MOD_ID);
    private static boolean equipped, failed;
    private static float sanity = 100, shown = 100;
    private static int freeze, clock, reopen, mistAge, mistReopen, effectClock;
    private static float collapseYaw, collapsePitch;
    private static EchoNetwork.Mist mist;
    private static EchoNetwork.Entrance entrance;
    private static int entranceLeft;
    private static float entranceYaw, entrancePitch;
    private static int bossMode, bossTicks;
    private static net.minecraft.client.multiplayer.ClientLevel bossLevel;
    private static float bossYaw;
    private static void acceptBoss(EchoNetwork.BossControlState state) {
        var mc = Minecraft.getInstance();
        if(state.mode()==0)DramaClient.reset();
        if(state.mode()==BossControl.SCENE)DramaClient.sceneId(state.entityId());
        if (state.mode() == BossControl.GRAB && bossMode != BossControl.GRAB && mc.player != null) {
            var attacker = mc.level == null ? null : mc.level.getEntity(state.entityId());
            bossYaw = attacker == null ? mc.player.getYRot() : attacker.getYRot();
        }
        bossMode = state.mode(); bossTicks = state.ticks(); bossLevel = mc.level;
    }
    public static boolean sideView(net.minecraft.world.entity.Entity entity) {
        return entity != null && entity == Minecraft.getInstance().player && entity.isAlive() && bossTicks > 0
            && (bossMode == BossControl.GRAB || bossMode == BossControl.LAND);
    }
    public static float bossYaw() { return bossYaw; }
    private static Perpetrator throwAttacker(net.minecraft.world.entity.Entity entity) {
        if (!(entity instanceof Player) || !entity.isAlive()) return null;
        var attackers = entity.level().getEntitiesOfClass(Perpetrator.class, entity.getBoundingBox().inflate(48, 128, 48),
            b -> b.throwTargetId() == entity.getId() && (b.move() == Perpetrator.Move.GRAB || b.move() == Perpetrator.Move.BACK_GRAB
                || b.move() == Perpetrator.Move.WIPE && (b.moveAge() < 5 || !entity.onGround())));
        return attackers.isEmpty() ? null : attackers.getFirst();
    }
    public static float throwFacing(net.minecraft.world.entity.Entity entity, float partial, float fallback) {
        var boss = throwAttacker(entity);
        if (boss == null) return fallback;
        var delta = boss.getPosition(partial).subtract(entity.getPosition(partial));
        return delta.horizontalDistanceSqr() < .0001 ? fallback : (float)Math.toDegrees(Math.atan2(-delta.x, delta.z));
    }
    public static float throwRecoil(net.minecraft.world.entity.Entity entity, float partial) {
        var boss = throwAttacker(entity);
        if (boss == null) return 0;
        float age = boss.moveAge() + partial;
        if (boss.move() == Perpetrator.Move.WIPE) return -(1 - EntranceScene.phase(age, 3, 16));
        float back = boss.move() == Perpetrator.Move.GRAB
            ? .82f * EntranceScene.phase(age, Perpetrator.GRAB_PIERCE - 1, Perpetrator.GRAB_PIERCE + 2)
                * (1 - .48f * EntranceScene.phase(age, 16, 23))
            : .28f * EntranceScene.phase(age, 6, 12);
        return Mth.lerp(EntranceScene.phase(age, Perpetrator.GRAB_KICK - 1, Perpetrator.GRAB_KICK), back, -1);
    }
    public static float rebuff(net.minecraft.world.entity.Entity entity, float partial) {
        if (entity != Minecraft.getInstance().player || bossMode != BossControl.REBUFF || bossTicks <= 0) return 0;
        return Mth.clamp((bossTicks - partial) / 4f, 0, 1);
    }
    @SubscribeEvent static void reboundHand(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        float pose = rebuff(Minecraft.getInstance().player, event.getPartialTick());
        if (pose <= 0 || event.getHand() != net.minecraft.world.InteractionHand.MAIN_HAND) return;
        var stack = event.getPoseStack();
        var player = Minecraft.getInstance().player;
        int side = player.getMainArm() == net.minecraft.world.entity.HumanoidArm.RIGHT ? 1 : -1;
        stack.translate(.20 * side * pose, -.10 * pose, .08 * pose);
        stack.mulPose(com.mojang.math.Axis.ZP.rotationDegrees(side * 38 * pose));
        stack.mulPose(com.mojang.math.Axis.XP.rotationDegrees(-32 * pose));
    }
    static float shadowAge(float partial) { return bossMode == BossControl.SHADOW && bossTicks > 0 ? 40 - bossTicks + partial : -1; }
    private static boolean bossLocked(net.minecraft.world.entity.Entity entity) {
        return entity != null && entity == Minecraft.getInstance().player && entity.isAlive() && bossTicks > 0
            && BossControl.locksInput(bossMode);
    }

    private static void acceptEntrance(EchoNetwork.Entrance packet) {
        if (packet.remaining() <= 0) { clearEntrance(true); return; }
        var player = Minecraft.getInstance().player;
        if (player == null) return;
        if (entrance == null || entrance.entityId() != packet.entityId()) {
            entranceYaw = player.getYRot(); entrancePitch = player.getXRot();
        }
        entrance = packet;
        entranceLeft = packet.remaining();
    }
    private static void clearEntrance(boolean faceBoss) {
        var mc = Minecraft.getInstance();
        if (faceBoss && entranceActive(mc.player)) {
            var aim = entranceTarget(mc.player, 0).subtract(mc.player.getEyePosition());
            mc.player.setYRot((float)(Mth.atan2(aim.z, aim.x) * Mth.RAD_TO_DEG) - 90);
            mc.player.setXRot((float)(-Mth.atan2(aim.y, aim.horizontalDistance()) * Mth.RAD_TO_DEG));
            mc.player.yRotO = mc.player.getYRot();
            mc.player.xRotO = mc.player.getXRot();
        }
        entrance = null; entranceLeft = 0;
    }
    public static boolean entranceActive(net.minecraft.world.entity.Entity player) {
        return entrance != null && entranceLeft > 0 && player != null && player == Minecraft.getInstance().player
            && player.isAlive() && Persecution.DIMENSION.equals(player.level().dimension());
    }
    public static net.minecraft.world.phys.Vec3 entranceTarget(net.minecraft.world.entity.Entity player, float partial) {
        var entity = Minecraft.getInstance().level.getEntity(entrance.entityId());
        var anchor = entity instanceof Perpetrator ? entity.getPosition(partial)
            : new net.minecraft.world.phys.Vec3(entrance.x(), entrance.y(), entrance.z());
        float age = EntranceScene.DURATION - entranceLeft + partial;
        return anchor.add(0, .10 + .98 * EntranceScene.phase(age, EntranceScene.FORM, EntranceScene.BREAK + 8), 0);
    }
    public static float entranceBlend(float partial) { return EntranceScene.phase(EntranceScene.DURATION - entranceLeft + partial, 0, 10); }
    public static float entranceYaw() { return entranceYaw; }
    public static float entrancePitch() { return entrancePitch; }
    private static final net.minecraft.core.particles.DustParticleOptions ASH = new net.minecraft.core.particles.DustParticleOptions(
        new org.joml.Vector3f(.23f, .19f, .27f), 1.15f);

    private static void acceptMist(EchoNetwork.Mist packet) {
        mist = packet;
        if (packet.exposure() < 0) mistReopen = 16;
        else if (packet.exposure() == 0 && mistAge >= Persecution.MIST_CLOSE) {
            // Folding back partway through the blink should reopen from the current position.
            mistReopen = Mth.clamp(mistAge - Persecution.MIST_CLOSE, 0, 16);
        } else if (packet.exposure() == 1) mistReopen = 0;
        mistAge = Math.max(0, packet.exposure());
    }

    public static net.minecraft.world.phys.Vec3 mistCenter() {
        var level = Minecraft.getInstance().level;
        return mist != null && level != null && Persecution.DIMENSION.equals(level.dimension())
            ? new net.minecraft.world.phys.Vec3(mist.x(), 0, mist.z()) : null;
    }

    public static boolean cinematic(net.minecraft.world.entity.Entity entity) {
        return freeze > 0 && equipped && entity == Minecraft.getInstance().player;
    }
    public static boolean lookLocked(net.minecraft.world.entity.Entity entity) {
        return cinematic(entity) || entranceActive(entity) || bossLocked(entity) && bossMode != BossControl.ROOT || sideView(entity);
    }
    public static float cinematicYaw() { return collapseYaw; }
    public static int cinematicAge() { return Sanity.FREEZE_TICKS - freeze; }
    private static int width, height, pageAge, pageReopen;
    public static float cinematicPitch(){return collapsePitch;}
    public static boolean fallen(){return cinematicAge() >= Sanity.FALL_CUT;}
    private static int exposure(){return freeze>0 ? Math.max(0, cinematicAge()-Sanity.FALL_CUT) : Math.max(mistAge,pageAge);}
    private static PostChain chain;

    private EchoClient() {}

    @EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
    static final class Setup {
        @SubscribeEvent static void setup(FMLClientSetupEvent event) {
            event.enqueueWork(() -> EchoNetwork.receiver = new EchoNetwork.Receiver() {
                @Override public void sanity(Player player, EchoNetwork.SanityState packet) { accept(player, packet); }
                @Override public void mist(EchoNetwork.Mist packet) { acceptMist(packet); }
                @Override public void entrance(EchoNetwork.Entrance packet) { acceptEntrance(packet); }
                @Override public void bossControl(EchoNetwork.BossControlState packet) { acceptBoss(packet); }
                @Override public void song(Player player, EchoNetwork.Song packet) {
                    SongVisual.accept(Minecraft.getInstance().level, packet);
                }
            });
        }

        @SubscribeEvent static void tips(net.neoforged.neoforge.client.event.RegisterClientTooltipComponentFactoriesEvent e){
            e.register(MemoryText.class,MemoryTooltip::new);
        }
        @SubscribeEvent static void colors(net.neoforged.neoforge.client.event.RegisterColorHandlersEvent.Item e){
            e.register((stack,index)->MemoryTooltip.tint(),GeneratedMod.HOUSE_RIBBON.get());
        }
        @SubscribeEvent static void keys(RegisterKeyMappingsEvent event) {
            if (GuideCompat.loaded()) event.register(GUIDE);
        }

        @SubscribeEvent static void shaders(RegisterShadersEvent event) throws IOException {
            WhisperVisual.registerShader(event);
            Descent.register(event);
        }

        @SubscribeEvent static void dimension(net.neoforged.neoforge.client.event.RegisterDimensionSpecialEffectsEvent event) {
            event.register(GeneratedMod.id("moonless"), new net.minecraft.client.renderer.DimensionSpecialEffects(Float.NaN, true,
                net.minecraft.client.renderer.DimensionSpecialEffects.SkyType.NONE, false, false) {
                @Override public net.minecraft.world.phys.Vec3 getBrightnessDependentFogColor(net.minecraft.world.phys.Vec3 color, float light) {
                    return new net.minecraft.world.phys.Vec3(0.028, 0.021, 0.035);
                }
                @Override public boolean isFoggyAt(int x, int z) { return false; }
            });
        }

        @SubscribeEvent static void reload(RegisterClientReloadListenersEvent event) {
            event.registerReloadListener((net.minecraft.server.packs.resources.ResourceManagerReloadListener) manager -> {
                if (chain != null) chain.close();
                chain = null;
                failed = false;
                WhisperVisual.invalidate();
                PerpetratorRenderer.resetMasks();
            });
        }
    }

    private static void accept(Player player, EchoNetwork.SanityState state) {
        if (freeze == 0 && state.frozen() > 0) {
            collapseYaw = player.getYRot(); collapsePitch = player.getXRot(); reopen = 0;
        }
        if (freeze > 0 && state.frozen() == 0) reopen = Mth.clamp(exposure()-Persecution.MIST_CLOSE,0,16);
        if (!equipped || state.value() == 0) shown = state.value();
        equipped = state.equipped();
        sanity = state.value();
        freeze = state.frozen();
        if (!equipped || sanity <= 0 || sanity >= 100) WhisperVisual.clear();
        if (!equipped) SanityAudio.reset(Minecraft.getInstance().getSoundManager());
    }

    @SubscribeEvent static void logout(ClientPlayerNetworkEvent.LoggingOut event) {
        equipped = false;
        freeze = reopen = mistAge = mistReopen = effectClock = 0;
        mist = null;
        clearEntrance(false);
        clock = 0;
        bossMode = bossTicks = 0;
        DramaClient.reset();
        sanity = shown = 100;
        WhisperVisual.tick(null, false, sanity, clock);
        SanityAudio.reset(Minecraft.getInstance().getSoundManager());
        SongVisual.accept(null, null);
    }

    @SubscribeEvent static void soundSource(PlaySoundSourceEvent event) {
        if (event.getChannel() instanceof SanitySoundBinding binding) binding.endlessEchoes$bind(event);
    }

    @SubscribeEvent static void streamingSource(PlayStreamingSourceEvent event) {
        if (event.getChannel() instanceof SanitySoundBinding binding) binding.endlessEchoes$bind(event);
    }

    @SubscribeEvent static void suppressQueuedInput(ClientTickEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (!hotbarLocked()) return;
        for (var key : mc.options.keyHotbarSlots) while (key.consumeClick()) { }
        while (mc.options.keyTogglePerspective.consumeClick()) { }
        while (mc.options.keySwapOffhand.consumeClick()) { }
        while (mc.options.keyPickItem.consumeClick()) { }
    }

    @SubscribeEvent static void tick(ClientTickEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) {
            SanityAudio.reset(mc.getSoundManager());
            return;
        }
        if (mc.isPaused()) return;
        if (bossLevel != mc.level) bossMode = bossTicks = 0;
        else if (bossTicks > 0 && --bossTicks == 0) bossMode = 0;
        DramaClient.tick(mc);
        ScrollBossHud.tick(mc);
        if (entrance != null) {
            if (!entranceActive(mc.player)) clearEntrance(false);
            else if (entranceLeft == 1) clearEntrance(true);
            else entranceLeft--;
        }
        // The delusion dimension uses the normal mix, not just a muted heartbeat.
        SanityAudio.tick(mc.getSoundManager(), equipped && mc.player.isAlive()
            && !Persecution.DIMENSION.equals(mc.player.level().dimension()), sanity, mc.player.getEyePosition());
        while (GuideCompat.loaded() && GUIDE.consumeClick()) {
            if (equipped) PacketDistributor.sendToServer(EchoNetwork.Guide.INSTANCE);
        }
        if (reopen > 0) reopen--;
        effectClock++;
        if(mc.player.isUsingItem()&&mc.player.getUseItem().is(GeneratedMod.HOUSE_MEMENTO.get())){
            pageAge=mc.player.getTicksUsingItem()+1;pageReopen=0;
            if(mc.level!=null&&effectClock%2==0)mistParticles(mc.level,mc.player.getEyePosition());
        }else{
            if(pageAge>0)pageReopen=Mth.clamp(pageAge-Persecution.MIST_CLOSE,0,16);
            else if(pageReopen>0)pageReopen--;
            pageAge=0;
        }
        if (mistReopen > 0) mistReopen--;
        if (mc.level == null || !Persecution.DIMENSION.equals(mc.level.dimension())) {
            mist = null;
            mistAge = mistReopen = 0;
        } else if (mist != null && mc.player.isAlive()) {
            if (mistAge > 0 && mistAge < Persecution.MIST_RETURN - 1) mistAge++;
            if (effectClock % 2 == 0) mistParticles(mc.level, mc.player.getEyePosition());
        } else {
            mistAge = mistReopen = 0;
        }
        if (equipped) {
            if (freeze > 1) freeze--;
            clock++;
            shown = sanity == 0 ? 0 : Mth.lerp(0.24f, shown, sanity);
        }
        if (freeze>1 && mc.player.isAlive()) {
            if (cinematicAge()==32) {
                var sound=mc.getSoundManager();
                sound.play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(GeneratedMod.id("sanity_break")),1,.65f));
                sound.play(SimpleSoundInstance.forUI(SoundEvent.createVariableRangeEvent(GeneratedMod.id("sanity_ring")),1,.52f));
            }
            if (fallen() && mc.level!=null && effectClock%2==0) mistParticles(mc.level,mc.player.position().add(0,.6,0));
        }
        WhisperVisual.tick(mc.level, equipped && mc.player.isAlive() && !mc.options.hideGui, sanity, clock);
    }

    @SubscribeEvent static void input(MovementInputUpdateEvent event) {
        var entity = event.getEntity();
        if (!cinematic(entity) && !entranceActive(entity) && !bossLocked(entity)) return;
        var input = event.getInput();
        input.forwardImpulse = input.leftImpulse = 0;
        input.up = input.down = input.left = input.right = input.jumping = input.shiftKeyDown = false;
        // Disable steering, but let the server's knockback carry the player through the air.
        if (bossLocked(entity) && (bossMode == BossControl.AIR_STUN || bossMode == BossControl.LAND)) return;
        if (bossLocked(entity) && bossMode != BossControl.GRAB)
            entity.setDeltaMovement(0, Math.min(0, entity.getDeltaMovement().y), 0);
        else entity.setDeltaMovement(net.minecraft.world.phys.Vec3.ZERO);
    }

    @SubscribeEvent static void interaction(net.neoforged.neoforge.client.event.InputEvent.InteractionKeyMappingTriggered event) {
        var player = Minecraft.getInstance().player;
        if (!cinematic(player) && !entranceActive(player) && !bossLocked(player)) return;
        event.setSwingHand(false);
        event.setCanceled(true);
    }

    @SubscribeEvent static void hotbarScroll(net.neoforged.neoforge.client.event.InputEvent.MouseScrollingEvent event) {
        if (lookLocked(Minecraft.getInstance().player)) event.setCanceled(true);
    }
    public static boolean hotbarLocked() {
        var player = Minecraft.getInstance().player;
        return cinematic(player) || entranceActive(player) || bossLocked(player) && bossMode != BossControl.ROOT;
    }

    @SubscribeEvent static void hideHands(net.neoforged.neoforge.client.event.RenderHandEvent event) {
        var player = Minecraft.getInstance().player;
        if (cinematic(player) || entranceActive(player)) event.setCanceled(true);
        else DramaClient.hand(event);
    }
    @SubscribeEvent static void dramaLens(net.neoforged.neoforge.client.event.ViewportEvent.ComputeFov event) {
        if(!event.usedConfiguredFov())return;
        float t=DramaClient.ending((float)event.getPartialTick());
        if(t<0)return;
        float close=DramaVisual.pulse(t,386,401,419,432)*.36f+DramaVisual.pulse(t,812,835,841,856)*.16f;
        float wide=DramaVisual.pulse(t,925,939,980,1002)*.17f+Coda.charge(t)*.13f+Coda.pin(t)*.14f;
        event.setFOV(event.getFOV()*(1-close+wide));
    }
    @SubscribeEvent static void hideDouble(net.neoforged.neoforge.client.event.RenderPlayerEvent.Pre event){
        if(event.getEntity()==Minecraft.getInstance().player&&DramaClient.ending(0)>=0)event.setCanceled(true);
    }
    @SubscribeEvent static void dramaOverlay(RenderGuiEvent.Post event) {
        if(Minecraft.getInstance().player!=null)DramaClient.hud(event.getGuiGraphics(),event.getPartialTick().getGameTimeDeltaPartialTick(true));
    }
    @SubscribeEvent static void dramaFilter(RenderGuiEvent.Pre event) {
        float t=DramaClient.ending(event.getPartialTick().getGameTimeDeltaPartialTick(true));
        if(t<Coda.GLITCH||t>=Coda.STAGE)return;
        var gui=event.getGuiGraphics();var mc=Minecraft.getInstance();
        float scale=mc.options.screenEffectScale().get().floatValue();if(scale<.01f)return;
        int w=gui.guiWidth(),h=gui.guiHeight();
        for(int i=0;i<17;i++){
            int y=(int)((i*331+(int)t*41)%h);
            int x=(int)(w*(.5+.42*Mth.sin(t*i)));
            gui.fill(x-w/5,y,x+w/5,y+1+i%3,EchoMesh.alpha(i%2==0?0xffe6ba:0x390613,scale*.38f));
        }
    }

    private static void mistParticles(net.minecraft.client.multiplayer.ClientLevel level, net.minecraft.world.phys.Vec3 eye) {
        if (pageAge==0 && freeze==0 && (mist==null||Math.hypot(eye.x - mist.x(), eye.z - mist.z()) < Persecution.RADIUS - 14)) return;
        var rng = level.random;
        for (int i = 0; i < 9; i++) {
            double span=pageAge==0 && freeze==0?23:7;
            double x = eye.x + (rng.nextDouble() - .5) * span, z = eye.z + (rng.nextDouble() - .5) * span;
            if (pageAge==0 && freeze==0&&Persecution.inside(x, z, mist.x(), mist.z(), Persecution.RADIUS)) continue;
            double y = eye.y + (rng.nextDouble() - .5) * 9;
            if (!level.getBlockState(net.minecraft.core.BlockPos.containing(x, y, z)).isAir()) continue;
            level.addParticle(i % 3 == 0 ? net.minecraft.core.particles.ParticleTypes.LARGE_SMOKE : ASH,
                x, y, z, .022, .034, -.014);
        }
    }

    @SubscribeEvent static void fog(net.neoforged.neoforge.client.event.ViewportEvent.RenderFog event) {
        var center = mistCenter();
        if (center == null || event.getType() != net.minecraft.world.level.material.FogType.NONE) return;
        var eye = event.getCamera().getPosition();
        float margin = (float) (Persecution.RADIUS - Math.hypot(eye.x - center.x, eye.z - center.z));
        if (margin > 74) return;
        float end = Mth.clamp(margin + 18f, 13f, 72f);
        event.setFarPlaneDistance(Math.min(end, event.getFarPlaneDistance()));
        event.setNearPlaneDistance(Math.min(event.getNearPlaneDistance(), event.getFarPlaneDistance() * 0.17f));
        event.setCanceled(true);
    }

    @SubscribeEvent static void renderWorld(RenderLevelStageEvent event) {
        SongVisual.render(event);
        WhisperVisual.render(event, equipped, sanity, shown, clock, freeze);
    }

    @SubscribeEvent static void filter(RenderGuiEvent.Pre event) {
        var mc = Minecraft.getInstance();
        if (failed || mc.level == null || mc.player == null || !mc.player.isAlive()) return;
        boolean collapsing = equipped && freeze > 0;
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        float loss = collapsing ? (fallen()?0:EntranceScene.phase(cinematicAge()+partial,32,40))
            : !equipped || reopen > 0 || (sanity <= 0 && Persecution.DIMENSION.equals(mc.level.dimension()))
            ? 0 : sanity <= 0 ? 1 : Mth.clamp(1 - shown / 100, 0, .999f);
        int exposure=exposure();
        float interference = exposure > 0
            ? Mth.clamp((exposure + partial) / (Persecution.MIST_CLOSE + 16), 0, 1) : 0;
        float shadow = bossMode == BossControl.SHADOW && bossTicks > 0
            ? EntranceScene.ease((40 - bossTicks + partial) / 40) : 0;
        float coda=DramaClient.ending(partial);
        if (loss < .0002f && interference == 0 && shadow == 0 && (coda<Coda.IMPACT||coda>=Coda.END)) return;
        float vertigo = collapsing ? DramaVisual.pulse(cinematicAge()+partial,32,38,55,96) : 0;
        var target = mc.getMainRenderTarget();
        try {
            if (chain == null) {
                chain = new PostChain(mc.getTextureManager(), mc.getResourceManager(), target, FILTER);
                width = height = 0;
            }
            if (width != target.width || height != target.height) {
                width = target.width;
                height = target.height;
                chain.resize(width, height);
            }
            event.getGuiGraphics().flush();
            chain.setUniform("Coda",coda);
            chain.setUniform("Loss", loss);
            chain.setUniform("Clock", (effectClock & 8191) + partial);
            chain.setUniform("Vertigo", vertigo);
            chain.setUniform("Mist", interference * interference);
            chain.setUniform("ShadowHunt", shadow);
            chain.setUniform("Disturbance", mc.options.screenEffectScale().get().floatValue());
            RenderSystem.disableDepthTest();
            RenderSystem.depthMask(false);
            chain.process(event.getPartialTick().getGameTimeDeltaPartialTick(true));
        } catch (Exception error) {
            failed = true;
            LogUtils.getLogger().error("Could not render the sanity filter", error);
        } finally {
            target.bindWrite(true);
            RenderSystem.depthMask(true);
            RenderSystem.enableDepthTest();
            RenderSystem.enableBlend();
            RenderSystem.defaultBlendFunc();
        }
    }

    @SubscribeEvent static void hud(RenderGuiEvent.Post event) {
        var mc = Minecraft.getInstance();
        if (mc.player == null) return;
        GuiGraphics gui = event.getGuiGraphics();
        float partial = event.getPartialTick().getGameTimeDeltaPartialTick(true);
        if (cinematic(mc.player)) Descent.draw(gui,cinematicAge()+partial);
        else if (!mc.options.hideGui) {
            if(equipped)drawMeter(gui);
            ScrollBossHud.draw(gui, partial);
        }
        float collapseClose = Mth.clamp((reopen - partial) / 16f, 0, 1);
        int exposure=exposure();
        float fogClose = exposure >= Persecution.MIST_CLOSE
            ? Mth.clamp((exposure - Persecution.MIST_CLOSE + partial) / 16f, 0, 1)
            : Mth.clamp((Math.max(mistReopen,pageReopen) - partial) / 16f, 0, 1);
        float close = Math.max(collapseClose, fogClose);
        if (close <= 0) return;
        int w = gui.guiWidth(), h = gui.guiHeight();
        for (int start = 0; start < w; start += 3) {
            float edge = Math.abs((start + 1.5f) * 2 / w - 1);
            int lid = Math.min((h + 1) / 2, Mth.ceil(h * 0.5f * (close + edge * edge * 0.37f * Mth.sin(close * Mth.PI))));
            gui.fill(start, 0, Math.min(w, start + 3), lid, 0xff050308);
            gui.fill(start, h - lid, Math.min(w, start + 3), h, 0xff050308);
        }
    }

    private static void drawMeter(GuiGraphics gui) {
        int x = gui.guiWidth() / 2 + 99, y = gui.guiHeight() - 22;
        if (x + 16 >= gui.guiWidth()) x = gui.guiWidth() - 19;
        RenderSystem.enableBlend();
        gui.setColor(0.30f, 0.33f, 0.37f, 0.95f);
        gui.blit(BRAIN, x, y, 0, 0, 16, 16, 16, 16);
        gui.setColor(1, 1, 1, 1);
        int rows = Mth.clamp(Math.round(sanity * 0.16f), 0, 16);
        if (rows != 0) gui.blit(BRAIN, x, y + 16 - rows, 0, 16 - rows, 16, rows, 16, 16);
    }
}
