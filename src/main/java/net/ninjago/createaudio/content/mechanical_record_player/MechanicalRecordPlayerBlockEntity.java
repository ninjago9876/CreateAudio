package net.ninjago.createaudio.content.mechanical_record_player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.foundation.KineticAudioBlockEntity;

public class MechanicalRecordPlayerBlockEntity extends KineticAudioBlockEntity {
    public MechanicalRecordPlayerBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state);
    }

    @Override
    protected void loadAudio() {

    }

    @Override
    protected void unloadAudio() {

    }

    @Override
    public WorldInputPort[] getInputPorts() {
        return new WorldInputPort[0];
    }

    @Override
    public WorldOutputPort[] getOutputPorts() {
        return new WorldOutputPort[0];
    }
}
