package net.ninjago.createaudio.foundation;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.nbt.Tag;
import net.minecraft.util.Mth;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.DSPInputPortID;
import net.ninjago.createaudio.audio.DSPOutputPortID;
import org.apache.commons.lang3.ArrayUtils;

import java.security.InvalidParameterException;
import java.util.*;

public class AudioComponent {
    private UUID networkUUID;

    private final List<AudioPortDescriptor.InputPortDescriptor> inputPortDescriptors;
    private final List<AudioPortDescriptor.OutputPortDescriptor> outputPortDescriptors;
    private AudioEngine engine;
    private WorldNetwork worldNetwork;

    private final AudioPortID.OutputPortID[] inboundConnections;
    private final Set<UUID> dependentUUIDs = new HashSet<>();

    private List<DSPInputPortID> dspInputPorts = List.of();
    private List<DSPOutputPortID> dspOutputPorts = List.of();

    public AudioComponent(List<AudioPortDescriptor.InputPortDescriptor> inputPorts,
                          List<AudioPortDescriptor.OutputPortDescriptor> outputPorts
    ) {
        this.inputPortDescriptors = List.copyOf(inputPorts);
        this.outputPortDescriptors = List.copyOf(outputPorts);

        inboundConnections = new AudioPortID.OutputPortID[inputPortDescriptors.size()];
    }

    public void init(AudioEngine engine, WorldNetwork worldNetwork,
                     List<DSPInputPortID> dspInputPorts,
                     List<DSPOutputPortID> dspOutputPorts
    ) {
        if (networkUUID == null) networkUUID = Mth.createInsecureUUID();

        this.dspInputPorts = List.copyOf(dspInputPorts);
        this.dspOutputPorts = List.copyOf(dspOutputPorts);

        if (dspInputPorts.size() != inputPortDescriptors.size())
            throw new InvalidParameterException(
                    "Invalid dspInputPorts array length! Expected: " +
                    inputPortDescriptors.size() + ", got: " + dspInputPorts.size()
            );
        if (dspOutputPorts.size() != outputPortDescriptors.size())
            throw new InvalidParameterException(
                    "Invalid dspOutputPorts array length! Expected: " +
                            outputPortDescriptors.size() + ", got: " + dspOutputPorts.size()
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

        if (tag.contains("DependentPorts", Tag.TAG_LIST)) {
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
            if (outputPortID == null) {
                inboundConnectionsTag.add(new CompoundTag());
                continue;
            }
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

    public UUID getUUID() {
        return networkUUID;
    }

    public List<AudioPortDescriptor.InputPortDescriptor> getInputPorts() {
        return List.copyOf(inputPortDescriptors);
    }
    public List<AudioPortDescriptor.OutputPortDescriptor> getOutputPorts() {
        return List.copyOf(outputPortDescriptors);
    }

    DSPOutputPortID getDSPOutputPort(int index) {
        return dspOutputPorts.get(index);
    }

    DSPInputPortID getDSPInputPort(int index) {
        return dspInputPorts.get(index);
    }

    private void updateInboundDSP() {
        for (DSPInputPortID dspInputPortID : dspInputPorts) {
            engine.getGraph().removeLink(dspInputPortID);
        }
        for (int targetIndex = 0; targetIndex < getInputPorts().size(); targetIndex++) {
            AudioPortID.OutputPortID sourcePortID = inboundConnections[targetIndex];
            if (sourcePortID == null) continue;

            IAudioObject sourceObject = worldNetwork.getAudioObject(sourcePortID.uuid());
            if (sourceObject == null) continue;

            DSPOutputPortID sourceDSPPort = sourceObject.getAudioComponent().getDSPOutputPort(sourcePortID.index());
            if (sourceDSPPort == null) continue;

            DSPInputPortID targetDSPPort = getDSPInputPort(targetIndex);
            if (targetDSPPort == null) continue;

            engine.getGraph().addLink(sourceDSPPort, targetDSPPort);
        }
    }

    private void updateDependentDSP() {
        for (UUID uuid : dependentUUIDs) {
            IAudioObject audioObject = worldNetwork.getAudioObject(uuid);
            audioObject.getAudioComponent().updateInboundDSP();
        }
    }

    private void registerDependent(UUID uuid) {
        dependentUUIDs.add(uuid);
    }

    private void unregisterDependent(UUID uuid) {
        dependentUUIDs.remove(uuid);
    }

    public void connectTo(AudioPortID.OutputPortID sourcePort, int targetInputIndex) {
        // TODO: Validate ports before making changes!

        IAudioObject sourceObject = worldNetwork.getAudioObject(sourcePort.uuid());
        sourceObject.getAudioComponent().registerDependent(getUUID());

        inboundConnections[targetInputIndex] = sourcePort;
        updateInboundDSP();
    }
    public void disconnect(int inputIndex) {
        // TODO: Validate target port before making changes!

        AudioPortID.OutputPortID sourcePortID = inboundConnections[inputIndex];
        if (sourcePortID == null) return;

        IAudioObject sourceObject = worldNetwork.getAudioObject(sourcePortID.uuid());
        if (sourceObject != null) {
            sourceObject.getAudioComponent().unregisterDependent(getUUID());
        }

        inboundConnections[inputIndex] = null;
        updateInboundDSP();
    }
    public void disconnectAll() {
        ArrayUtils.setAll(inboundConnections, () -> null);
        for (UUID dependentUUID : dependentUUIDs) {
            IAudioObject dependentObject = worldNetwork.getAudioObject(dependentUUID);
            if (dependentObject == null) continue;
            dependentObject.getAudioComponent().disconnectInboundFromUUID(getUUID());
        }
    }

    private void disconnectInboundFromUUID(UUID uuid) {
        for (int targetIndex = 0; targetIndex < inboundConnections.length; targetIndex++) {
            AudioPortID.OutputPortID sourcePortID = inboundConnections[targetIndex];
            if (sourcePortID.uuid() == uuid) inboundConnections[targetIndex] = null;
        }
    }

    public void onUnloaded() {
        if (!dspInputPorts.isEmpty())
            for (DSPInputPortID dspInputPort : dspInputPorts) {
                engine.getGraph().removeLink(dspInputPort);
            }
        updateDependentDSP();
        engine.updateGraph();
    }

    public void onLoaded() {
        updateInboundDSP();
        updateDependentDSP();
        engine.updateGraph();
    }

    AudioPortID.OutputPortID[] getInboundConnections() {
        return inboundConnections;
    }
}
