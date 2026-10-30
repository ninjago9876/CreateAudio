package net.ninjago.createaudio.foundation;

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
}
