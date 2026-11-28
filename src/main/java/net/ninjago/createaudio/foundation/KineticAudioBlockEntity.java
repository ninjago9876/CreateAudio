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

public abstract class KineticAudioBlockEntity extends KineticBlockEntity implements IAudioObject {
    protected AudioEngine engine;

    WorldOutputPortID[] links;

    public KineticAudioBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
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
        }
    }

    @Override
    public void remove() {
        super.remove();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unloadAudio();
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unloadAudio();
        }
    }

    protected abstract void loadAudio();

    protected abstract void unloadAudio();

    @Override
    protected void read(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
//        if (compound.hasUUID("AudioNetworkUUID")) {
//            networkUUID = compound.getUUID("AudioNetworkUUID");
//        }
        super.read(compound, registries, clientPacket);
    }

    @Override
    protected void write(CompoundTag compound, HolderLookup.Provider registries, boolean clientPacket) {
//        compound.putUUID("AudioNetworkUUID", networkUUID);
        super.write(compound, registries, clientPacket);
    }

    @Override
    public void createLink(WorldOutputPortID fromOutputPortID, int toInputIndex) {
        if (toInputIndex < 0) return;
        if (toInputIndex >= getInputPorts().length) return;
        if (level == null) return;
        if (fromOutputPortID == null) return;
        if (!WorldNetwork.isPortValid(fromOutputPortID, level.getServer())) return;

        links[toInputIndex] = fromOutputPortID;


    }
}
