package net.ninjago.createaudio.foundation;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;

import javax.annotation.Nullable;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class WorldNetwork {
    Map<UUID, IAudioObject> audioObjects = new HashMap<>();
    Map<WorldInputPort, WorldOutputPort> objectLinks = new HashMap<>();

    @Nullable
    public IAudioObject getAudioObject(UUID uuid) {
        return audioObjects.get(uuid);
    }

    public boolean createLink(UUID fromUUID, int fromOutputIndex, UUID toUUID, int toInputIndex) {
        IAudioObject fromObject = audioObjects.get(fromUUID);
        if (fromObject == null) return false;
        IAudioObject toObject = audioObjects.get(toUUID);
        if (toObject == null) return false;

        ProcessorGraphStructure.OutputPortID[] dspOutputIDs = fromObject.getDSPOutputPorts();
        if (dspOutputIDs == null || dspOutputIDs.length <= fromOutputIndex) return false;

        ProcessorGraphStructure.InputPortID[] dspInputIDs = toObject.getDSPInputPorts();
        if (dspInputIDs == null || dspInputIDs.length <= toInputIndex) return false;

        CreateAudio.audioEngine.getGraph().addLink(dspOutputIDs[fromOutputIndex], dspInputIDs[toInputIndex]);
        CreateAudio.audioEngine.updateGraph();

        return true;
    }

    public boolean createLink(WorldOutputPort fromOutput, WorldInputPort toInput) {
        return createLink(fromOutput.uuid(), fromOutput.outputIndex(), toInput.uuid(), toInput.inputIndex());
    }
}
