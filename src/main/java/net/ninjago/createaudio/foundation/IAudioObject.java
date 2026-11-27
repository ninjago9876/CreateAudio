package net.ninjago.createaudio.foundation;

import net.ninjago.createaudio.audio.ProcessorGraphStructure;

import java.util.UUID;

public interface IAudioObject {
    UUID getNetworkUUID();

    String[] getInputPortNames();
    String[] getOutputPortNames();

    ProcessorGraphStructure.InputPortID[] getDSPInputPorts();
    ProcessorGraphStructure.OutputPortID[] getDSPOutputPorts();

    AudioObjectType getType();
}
