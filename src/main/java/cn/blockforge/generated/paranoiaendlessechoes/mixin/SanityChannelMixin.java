package cn.blockforge.generated.paranoiaendlessechoes.mixin;

import cn.blockforge.generated.paranoiaendlessechoes.SanityAudio;
import cn.blockforge.generated.paranoiaendlessechoes.SanitySoundBinding;
import com.mojang.blaze3d.audio.Channel;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.event.sound.SoundEvent.SoundSourceEvent;
import org.lwjgl.openal.AL10;
import org.lwjgl.openal.AL;
import org.lwjgl.openal.EXTEfx;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Channel.class)
abstract class SanityChannelMixin implements SanitySoundBinding {
    @Shadow @Final private int source;
    @Unique private float sanity$volume = 1, sanity$pitch = 1;
    @Unique private boolean sanity$tracked, sanity$music, sanity$spatial, sanity$dirty, sanity$altered;
    @Unique private Vec3 sanity$position;
    @Unique private SanityAudio.Mix sanity$last;
    @Unique private int sanity$filter;

    @Override public void endlessEchoes$bind(SoundSourceEvent event) {
        var sound = event.getSound();
        sanity$music = sound.getSource() == SoundSource.MUSIC;
        sanity$spatial = !sound.isRelative() && sound.getAttenuation() != SoundInstance.Attenuation.NONE;
        sanity$tracked = (sanity$music || sanity$spatial) && !SanityAudio.isHeartbeat(sound.getLocation());
        sanity$position = new Vec3(sound.getX(), sound.getY(), sound.getZ());
        sanity$dirty = true;
        if (sanity$tracked) sanity$refresh();
    }

    @Inject(method = "setSelfPosition", at = @At("TAIL"))
    private void sanity$rememberPosition(Vec3 position, CallbackInfo ci) {
        sanity$position = position;
        sanity$dirty = true;
    }

    @Inject(method = "setVolume", at = @At("TAIL"))
    private void sanity$rememberVolume(float volume, CallbackInfo ci) {
        sanity$volume = volume;
        sanity$dirty = true;
        if (sanity$tracked) sanity$refresh();
    }

    @Inject(method = "setPitch", at = @At("TAIL"))
    private void sanity$rememberPitch(float pitch, CallbackInfo ci) {
        sanity$pitch = pitch;
        sanity$dirty = true;
        if (sanity$tracked) sanity$refresh();
    }

    @Inject(method = "updateStream", at = @At("HEAD"))
    private void sanity$tick(CallbackInfo ci) {
        if (sanity$tracked) sanity$refresh();
    }

    @Inject(method = "destroy", at = @At("TAIL"))
    private void sanity$destroyFilter(CallbackInfo ci) {
        if (sanity$filter != 0) {
            EXTEfx.alDeleteFilters(sanity$filter);
            sanity$filter = 0;
        }
    }

    @Unique private void sanity$refresh() {
        var mix = SanityAudio.currentMix();
        if (!sanity$dirty && mix == sanity$last) return;
        float amount = !sanity$music && sanity$spatial ? mix.proximity(sanity$position) : 0;
        boolean altered = sanity$music ? mix.music() != 1 : amount > 0;
        if (altered || sanity$altered) {
            AL10.alSourcef(source, AL10.AL_GAIN, sanity$music ? sanity$volume * mix.music()
                : amount > 0 ? mix.volume(sanity$volume, amount) : sanity$volume);
            if (!sanity$music) AL10.alSourcef(source, AL10.AL_PITCH, mix.pitch(sanity$pitch, amount, source));
            // Band restriction and fast gain flutter emulate a small, overloaded loudspeaker.
            if (amount > 0 && AL.getCapabilities().ALC_EXT_EFX) {
                if (sanity$filter == 0) {
                    sanity$filter = EXTEfx.alGenFilters();
                    if (sanity$filter != 0) EXTEfx.alFilteri(sanity$filter, EXTEfx.AL_FILTER_TYPE, EXTEfx.AL_FILTER_BANDPASS);
                }
                if (sanity$filter != 0) {
                    EXTEfx.alFilterf(sanity$filter, EXTEfx.AL_BANDPASS_GAINLF, 1 - 0.92f * amount);
                    EXTEfx.alFilterf(sanity$filter, EXTEfx.AL_BANDPASS_GAINHF, 1 - 0.80f * amount);
                    AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, sanity$filter);
                }
            } else if (sanity$filter != 0) {
                AL10.alSourcei(source, EXTEfx.AL_DIRECT_FILTER, EXTEfx.AL_FILTER_NULL);
            }
        }
        sanity$altered = altered;
        sanity$last = mix;
        sanity$dirty = false;
    }
}
