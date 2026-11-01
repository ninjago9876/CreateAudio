package net.ninjago.createaudio.foundation;

import net.ninjago.createaudio.audio.ProcessorGraphStructure;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class AudioObjectManager {
    Map<UUID, IAudioObject> audioObjects = new HashMap<>();

    public void add(IAudioObject audioObject) {
        audioObjects.put(audioObject.getNetworkUUID(), audioObject);
    }

    public void remove(UUID uuid) {
        audioObjects.remove(uuid);
    }

    public IAudioObject get(UUID uuid) {
        return audioObjects.get(uuid);
    }

    public ProcessorGraphStructure.OutputPortID getRuntimeOutputPort(WorldAudioOutputPort worldPort) {
        return audioObjects.get(worldPort.uuid()).getRuntimeOutputPorts()[worldPort.index()];
    }

    public ProcessorGraphStructure.InputPortID getRuntimeInputPort(WorldAudioInputPort worldPort) {
        return audioObjects.get(worldPort.uuid()).getRuntimeInputPorts()[worldPort.index()];
    }
}
