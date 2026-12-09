package net.ninjago.createaudio.foundation;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WorldNetwork {
    private final Map<UUID, IAudioObject> audioObjects = new HashMap<>();

    public IAudioObject getAudioObject(UUID uuid) {
        return audioObjects.get(uuid);
    }

    public boolean registerAudioObject(IAudioObject audioObject) {
        if (audioObjects.containsKey(audioObject.getNetworkUUID())) return false;
        audioObjects.put(audioObject.getNetworkUUID(), audioObject);
        return true;
    }

    public boolean unregisterAudioObject(UUID uuid) {
        if (!audioObjects.containsKey(uuid)) return false;
        audioObjects.remove(uuid);
        return true;
    }
}
