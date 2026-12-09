package net.ninjago.createaudio.foundation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;

import java.security.InvalidParameterException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

public class AudioComponent {
    private UUID networkUUID;

    private final List<AudioPortDescriptor.InputPortDescriptor> inputPortDescriptors;
    private final List<AudioPortDescriptor.OutputPortDescriptor> outputPortDescriptors;
    private AudioEngine engine;
    private WorldNetwork worldNetwork;

    private final AudioPortID.OutputPortID[] inboundConnections;
    private final List<UUID> dependentUUIDs = new ArrayList<>();

    public AudioComponent(List<AudioPortDescriptor.InputPortDescriptor> inputPorts,
                          List<AudioPortDescriptor.OutputPortDescriptor> outputPorts
    ) {
        this.inputPortDescriptors = List.copyOf(inputPorts);
        this.outputPortDescriptors = List.copyOf(outputPorts);

        inboundConnections = new AudioPortID.OutputPortID[inputPortDescriptors.size()];
    }

    public void init(AudioEngine engine, WorldNetwork worldNetwork,
                     ProcessorGraphStructure.InputPortID[] dspInputPorts,
                     ProcessorGraphStructure.OutputPortID[] dspOutputPorts
    ) {
        if (networkUUID == null) networkUUID = Mth.createInsecureUUID();
        if (dspInputPorts.length != inputPortDescriptors.size())
            throw new InvalidParameterException(
                    "Invalid dspInputPorts array length! Expected: " +
                    inputPortDescriptors.size() + ", got: " + dspInputPorts.length
            );
        if (dspOutputPorts.length != outputPortDescriptors.size())
            throw new InvalidParameterException(
                    "Invalid dspOutputPorts array length! Expected: " +
                            outputPortDescriptors.size() + ", got: " + dspOutputPorts.length
            );

        this.engine = engine;
        this.worldNetwork = worldNetwork;
    }

    public void read(CompoundTag tag) {
        if (networkUUID == null && tag.contains("NetworkUUID"))
            networkUUID = tag.getUUID("NetworkUUID");

        ListTag inboundConnectionsTag = tag.getList("InboundConnections", Tag.TAG_COMPOUND);
        for (int i = 0; i < inboundConnectionsTag.size(); i++) {
            CompoundTag sourceCompound = inboundConnectionsTag.getCompound(i);

            if (!sourceCompound.hasUUID("SourceUUID")) continue;
            UUID sourceUUID = sourceCompound.getUUID("SourceUUID");
            if (!sourceCompound.contains("OutputIndex", Tag.TAG_INT)) continue;
            int sourceOutputIndex = sourceCompound.getInt("OutputIndex");
            if (sourceOutputIndex < 0) continue;

            inboundConnections[i] = new AudioPortID.OutputPortID(sourceUUID, sourceOutputIndex);
        }

        if (tag.contains("DependentUUIDs", Tag.TAG_LIST)) {
            dependentUUIDs.clear();
            ListTag dependentUUIDsTag = tag.getList("DependentUUIDs", Tag.TAG_INT_ARRAY);
            for (Tag element : dependentUUIDsTag) {
                dependentUUIDs.add(NbtUtils.loadUUID(element));
            }
        }
    }

    public void write(CompoundTag tag) {
        if (networkUUID != null) tag.putUUID("NetworkUUID", networkUUID);

        ListTag inboundConnectionsTag = tag.getList("InboundConnections", Tag.TAG_COMPOUND);
        inboundConnectionsTag.clear();
        for (AudioPortID.OutputPortID outputPortID : inboundConnections) {
            if (outputPortID.index() < 0) continue;
            CompoundTag connectionTag = new CompoundTag();
            connectionTag.putUUID("SourceUUID", outputPortID.uuid());
            connectionTag.putInt("OutputIndex", outputPortID.index());
            inboundConnectionsTag.add(connectionTag);
        }

        ListTag dependentUUIDsTag = tag.getList("DependentUUIDs", Tag.TAG_INT_ARRAY);
        dependentUUIDsTag.clear();
        for (UUID uuid : dependentUUIDs) {
            dependentUUIDsTag.add(NbtUtils.createUUID(uuid));
        }
    }

    UUID getUUID() {
        return networkUUID;
    }

    List<AudioPortDescriptor.InputPortDescriptor> getInputPorts() {
        return List.copyOf(inputPortDescriptors);
    }
    List<AudioPortDescriptor.OutputPortDescriptor> getOutputPorts() {
        return List.copyOf(outputPortDescriptors);
    }

    void connectTo(AudioPortID.OutputPortID sourcePort, int toInputIndex) {

    }
    void disconnect(int inputIndex) {

    }

    AudioPortID.OutputPortID[] getInboundConnections() {
        return inboundConnections;
    }
}
