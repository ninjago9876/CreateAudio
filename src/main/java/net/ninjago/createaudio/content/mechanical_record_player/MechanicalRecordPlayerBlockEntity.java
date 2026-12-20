package net.ninjago.createaudio.content.mechanical_record_player;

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
import net.ninjago.createaudio.audio.processors.AudioWaveSource;
import net.ninjago.createaudio.foundation.AudioComponent;
import net.ninjago.createaudio.foundation.AudioPortDescriptor;
import net.ninjago.createaudio.foundation.IAudioObject;
import net.ninjago.createaudio.foundation.WorldNetwork;

import java.util.List;

public class MechanicalRecordPlayerBlockEntity extends KineticBlockEntity implements IAudioObject {
    protected AudioComponent audioComponent;
    protected AudioEngine audioEngine;

    protected AudioWaveSource waveSource;

    public MechanicalRecordPlayerBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
        audioComponent = new AudioComponent(
            List.of(),                          // Input Port Descriptors
            List.of(                            // Output Port Descriptors
                new AudioPortDescriptor.OutputPortDescriptor("output")
            )
        );
    }

    @Override
    public AudioComponent getAudioComponent() {
        return audioComponent;
    }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            audioEngine = CreateAudio.audioEngine;

            waveSource = new AudioWaveSource(audioEngine, 440, 0.3f);

            audioComponent.init(
                audioEngine, CreateAudio.worldNetwork,
                    List.of(new DSPInputPortID[] { }),
                    List.of(new DSPOutputPortID[] {
                            new DSPOutputPortID(waveSource.getID(), 0)
                    })
            );
            CreateAudio.worldNetwork.registerAudioObject(this);
            audioComponent.onLoaded();
        }
    }

    @Override
    public void remove() {
        if (level instanceof ServerLevel && !level.isClientSide()) {
            audioComponent.disconnectAll();
            CreateAudio.worldNetwork.unregisterAudioObject(audioComponent.getUUID());
            audioComponent.onUnloaded();
        }
        super.remove();
    }

    @Override
    public void onChunkUnloaded() {
        if (level instanceof ServerLevel && !level.isClientSide()) {
            CreateAudio.worldNetwork.unregisterAudioObject(audioComponent.getUUID());
            audioComponent.onUnloaded();
        }
        super.onChunkUnloaded();
    }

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
}
