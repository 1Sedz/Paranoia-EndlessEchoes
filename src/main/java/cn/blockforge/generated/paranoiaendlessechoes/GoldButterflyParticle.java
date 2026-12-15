package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

final class GoldButterflyParticle {
    private static final DeferredRegister<ParticleType<?>> PARTICLES = DeferredRegister.create(Registries.PARTICLE_TYPE, GeneratedMod.MOD_ID);
    static final DeferredHolder<ParticleType<?>, SimpleParticleType> TYPE = PARTICLES.register("gold_butterfly", () -> new SimpleParticleType(false));
    static void register(IEventBus bus) { PARTICLES.register(bus); }
    private GoldButterflyParticle() {}
}
