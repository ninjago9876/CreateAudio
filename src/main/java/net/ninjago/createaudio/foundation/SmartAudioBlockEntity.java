package net.ninjago.createaudio.foundation;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.AudioEngine;

import java.util.UUID;

public abstract class SmartAudioBlockEntity extends SmartBlockEntity implements IAudioObject {
    private UUID networkUUID = UUID.randomUUID();
    protected AudioEngine engine;

    public SmartAudioBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    public void onLoad() {
        super.onLoad();
        if (level instanceof ServerLevel && !level.isClientSide()) {
            engine = CreateAudio.audioEngine;
            if (engine == null) {
                throw new IllegalStateException("Audio engine is uninitialized!");
            }
            loadAudio();
            CreateAudio.audioObjectManager.add(this);
        }
    }

    @Override
    public void remove() {
        super.remove();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unloadAudio();
            CreateAudio.audioObjectManager.remove(networkUUID);
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unloadAudio();
            CreateAudio.audioObjectManager.remove(networkUUID);
        }
    }

    protected abstract void loadAudio();

    protected abstract void unloadAudio();

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        if (compound.hasUUID("AudioNetworkUUID")) {
            networkUUID = compound.getUUID("AudioNetworkUUID");
        }
        super.read(compound, registries, clientPacket);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
        compound.putUUID("AudioNetworkUUID", networkUUID);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public UUID getNetworkUUID() {
        return networkUUID;
    }
}
