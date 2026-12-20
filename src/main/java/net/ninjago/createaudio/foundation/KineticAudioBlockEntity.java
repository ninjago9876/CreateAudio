package net.ninjago.createaudio.foundation;

import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.DSPInputPortID;
import net.ninjago.createaudio.audio.DSPOutputPortID;

import java.util.List;

public abstract class KineticAudioBlockEntity extends KineticBlockEntity implements IAudioObject {
    private AudioComponent audioComponent;
    protected AudioEngine audioEngine;

    public KineticAudioBlockEntity(
            BlockEntityType<?> typeIn, BlockPos pos, BlockState state,
            List<AudioPortDescriptor.InputPortDescriptor> inputPorts,
            List<AudioPortDescriptor.OutputPortDescriptor> outputPorts
    ) {
        super(typeIn, pos, state);
        if (level instanceof ServerLevel && !level.isClientSide()) {
            audioComponent = new AudioComponent(List.copyOf(inputPorts), List.copyOf(outputPorts));
        }
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel && !level.isClientSide()) {
            audioEngine = CreateAudio.audioEngine;

            loadProcessors();

            audioComponent.init(
                audioEngine, CreateAudio.worldNetwork,
                List.of(getDSPInputPortIDs()),
                List.of(getDSPOutputPortIDs())
            );
            CreateAudio.worldNetwork.registerAudioObject(this);
            audioComponent.onLoaded();
        }
    }

    protected abstract void loadProcessors();
    protected abstract void unloadProcessors();

    protected abstract DSPInputPortID[] getDSPInputPortIDs();
    protected abstract DSPOutputPortID[] getDSPOutputPortIDs();

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.read(compound, registries, clientPacket);
        audioComponent.read(compound);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        super.write(compound, registries, clientPacket);
        audioComponent.write(compound);
    }

    @Override
    public void onChunkUnloaded() {
        if (level instanceof ServerLevel && !level.isClientSide()) {
            CreateAudio.worldNetwork.unregisterAudioObject(audioComponent.getUUID());
            audioComponent.onUnloaded();
            unloadProcessors();
        }
        super.onChunkUnloaded();
    }

    @Override
    public void remove() {
        if (level instanceof ServerLevel && !level.isClientSide()) {
            audioComponent.disconnectAll();
            CreateAudio.worldNetwork.unregisterAudioObject(audioComponent.getUUID());
            audioComponent.onUnloaded();
            unloadProcessors();
        }
        super.remove();
    }

    @Override
    public AudioComponent getAudioComponent() {
        return audioComponent;
    }
}
