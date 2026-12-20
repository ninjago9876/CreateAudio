package net.ninjago.createaudio.foundation;

import net.ninjago.createaudio.audio.DSPInputPortID;
import net.ninjago.createaudio.audio.DSPOutputPortID;

import java.util.List;
import java.util.UUID;

public interface IAudioObject {
    AudioComponent getAudioComponent();
    default UUID getNetworkUUID() {
        return getAudioComponent().getUUID();
    }
}
