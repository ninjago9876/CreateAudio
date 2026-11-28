package net.ninjago.createaudio.foundation;

import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;

public interface IAudioObject {
    record WorldInputPort(String name, ProcessorGraphStructure.InputPortID dspPortID) { }
    record WorldInputPortID(IAudioObject.ID audioObjectID, int inputPortIndex) { }

    record WorldOutputPort(String name, ProcessorGraphStructure.OutputPortID dspPortID) { }
    record WorldOutputPortID(IAudioObject.ID audioObjectID, int outputPortIndex) { }

    sealed interface ID {
        record BlockEntityID(
                BlockPos blockPos,
                ResourceKey<Level> dimension
        ) implements ID { }
    }

    WorldInputPort[] getInputPorts();
    WorldOutputPort[] getOutputPorts();

    void createLink(WorldOutputPortID fromOutputPortID, int toInputIndex);
}
