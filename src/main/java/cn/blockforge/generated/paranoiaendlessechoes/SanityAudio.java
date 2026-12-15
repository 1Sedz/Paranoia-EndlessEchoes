package cn.blockforge.generated.paranoiaendlessechoes;

import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.util.Mth;

public final class SanityAudio {
    private static final SoundEvent HEARTBEAT = SoundEvent.createVariableRangeEvent(GeneratedMod.id("sanity_heartbeat"));
    private static int clock;
    private static float loss, beat;
    private static SimpleSoundInstance heartbeat;

    // The game thread publishes a whole mix; OpenAL channels read it on the sound thread.
    private static volatile Mix mix = Mix.NORMAL;

    public static Mix currentMix() { return mix; }

    private SanityAudio() {}

    static void tick(SoundManager sounds, boolean enabled, float sanity, net.minecraft.world.phys.Vec3 listener) {
        if (!enabled) {
            reset(sounds);
            return;
        }
        float target = Mth.clamp(1 - sanity / Sanity.MAX, 0, 1);
        loss = Mth.lerp(0.17f, loss, target);
        if (Math.abs(loss - target) < 0.004f) loss = target;
        if (loss <= 0) {
            reset(sounds);
            return;
        }

        clock = (clock + 1) & 1023;
        float strain = loss * loss;
        float music = (1 - loss) * (1 - loss);
        if (music < 0.001f) music = 0;
        mix = new Mix(music, Mth.clamp((strain - 0.12f) / 0.88f, 0, 1), clock, listener);

        float pulse = Mth.clamp((loss - 0.09f) / 0.91f, 0, 1);
        if (pulse == 0) {
            beat = 0;
            stopHeartbeat(sounds);
            return;
        }
        beat += Mth.lerp(pulse, 62f, 143f) / 1200f;
        if (beat < 1) return;
        beat -= 1;
        stopHeartbeat(sounds);
        heartbeat = SimpleSoundInstance.forUI(HEARTBEAT, Mth.lerp(pulse, 0.91f, 1.16f), 0.80f * pulse * pulse);
        sounds.play(heartbeat);
    }

    static void reset(SoundManager sounds) {
        mix = Mix.NORMAL;
        loss = beat = 0;
        clock = 0;
        stopHeartbeat(sounds);
    }

    private static void stopHeartbeat(SoundManager sounds) {
        if (heartbeat == null) return;
        sounds.stop(heartbeat);
        heartbeat = null;
    }

    public static boolean isHeartbeat(net.minecraft.resources.ResourceLocation sound) {
        return HEARTBEAT.getLocation().equals(sound);
    }

    public record Mix(float music, float strain, int clock, net.minecraft.world.phys.Vec3 listener) {
        static final Mix NORMAL = new Mix(1, 0, 0, net.minecraft.world.phys.Vec3.ZERO);

        public float proximity(net.minecraft.world.phys.Vec3 origin) {
            if (strain == 0 || origin == null) return 0;
            float near = Mth.clamp(1 - (float) listener.distanceTo(origin) / 12f, 0, 1);
            return strain * near * near;
        }

        public float volume(float original, float amount) {
            float buzz = 0.88f + 0.12f * Mth.sin(clock * 2.13f);
            return Math.min(2.2f, original * (1 + amount * buzz * 1.35f));
        }

        public float pitch(float original, float amount, int source) {
            float phase = clock * 2.68f + (source & 7) * 0.71f;
            return original * (1 + amount * (0.09f * Mth.sin(phase) - 0.04f));
        }
    }
}
