package cn.blockforge.generated.paranoiaendlessechoes;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.EntityRenderersEvent;

@EventBusSubscriber(modid = GeneratedMod.MOD_ID, value = Dist.CLIENT, bus = EventBusSubscriber.Bus.MOD)
final class PersecutionRenderers {
    @SubscribeEvent static void particles(net.neoforged.neoforge.client.event.RegisterParticleProvidersEvent event) {
        event.registerSpriteSet(GoldButterflyParticle.TYPE.get(), sprites -> (type, level, x, y, z, vx, vy, vz) -> {
            var particle = new Flutter(level, x, y, z, vx, vy, vz);
            particle.pickSprite(sprites);
            return particle;
        });
    }
    private static final class Flutter extends net.minecraft.client.particle.TextureSheetParticle {
        private final float phase;
        Flutter(net.minecraft.client.multiplayer.ClientLevel level, double x, double y, double z, double vx, double vy, double vz) {
            super(level, x, y, z);
            phase = random.nextFloat() * net.minecraft.util.Mth.TWO_PI;
            xd = vx; yd = vy; zd = vz;
            quadSize = .065f + .059f * random.nextFloat();
            lifetime = 10 + random.nextInt(13);
            friction = .89f;
            hasPhysics = false;
        }
        @Override public void tick() {
            super.tick();
            xd += .008 * Math.cos(phase + age * .58);
            zd += .008 * Math.sin(phase + age * .58);
            yd += .004 + .004 * Math.sin(phase + age * 1.1);
            oRoll = roll;
            roll = .37f * net.minecraft.util.Mth.sin(phase + age * .47f);
            setAlpha(Math.min(1, (lifetime - age) / 5f));
        }
        @Override public void render(com.mojang.blaze3d.vertex.VertexConsumer out, net.minecraft.client.Camera camera, float partial) {
            float flap = .9f * net.minecraft.util.Mth.sin(phase + (age + partial) * 1.45f);
            var rotation = new org.joml.Quaternionf(camera.rotation()).rotateZ(net.minecraft.util.Mth.lerp(partial, oRoll, roll)).rotateY(flap);
            renderRotatedQuad(out, camera, rotation, partial);
        }
        @Override protected int getLightColor(float partial) { return net.minecraft.client.renderer.LightTexture.FULL_BRIGHT; }
        @Override public net.minecraft.client.particle.ParticleRenderType getRenderType() {
            return net.minecraft.client.particle.ParticleRenderType.PARTICLE_SHEET_TRANSLUCENT;
        }
    }
    @SubscribeEvent static void register(EntityRenderersEvent.RegisterRenderers event) {
        event.registerEntityRenderer(PersecutionMobs.RED.get(), ButterflyRenderer::new);
        event.registerEntityRenderer(PersecutionMobs.GOLD.get(), ButterflyRenderer::new);
        event.registerEntityRenderer(PersecutionMobs.BOSS.get(), PerpetratorRenderer::new);
        event.registerEntityRenderer(PersecutionMobs.INK.get(), InkRenderer::new);
    }
}
