package net.ninjago.createaudio.foundation;

import java.util.List;
import java.util.UUID;

public interface IAudioObject {
    AudioComponent getAudioComponent();

    default UUID getNetworkUUID() {
        return getAudioComponent().getUUID();
    }

    default List<AudioPortDescriptor.InputPortDescriptor> getInputPorts() {
        return getAudioComponent().getInputPorts();
    }
    default List<AudioPortDescriptor.OutputPortDescriptor> getOutputPorts() {
        return getAudioComponent().getOutputPorts();
    }

    default void connectTo(AudioPortID.OutputPortID sourcePort, int toInputIndex) {
        getAudioComponent().connectTo(sourcePort, toInputIndex);
    }
    default void disconnect(int inputIndex) {
        getAudioComponent().disconnect(inputIndex);
    }

    default AudioPortID.OutputPortID[] getInboundConnections() {
        return getAudioComponent().getInboundConnections();
    }
}
