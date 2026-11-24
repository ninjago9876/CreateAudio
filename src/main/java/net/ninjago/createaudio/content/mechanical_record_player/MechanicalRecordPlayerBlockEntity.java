package net.ninjago.createaudio.content.mechanical_record_player;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;
import net.ninjago.createaudio.foundation.KineticAudioBlockEntity;
import net.ninjago.createaudio.foundation.SmartAudioBlockEntity;

import java.util.List;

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
    public String[] getInputNames() {
        return new String[0];
    }

    @Override
    public String[] getOutputNames() {
        return new String[0];
    }

    @Override
    public ProcessorGraphStructure.InputPortID[] getRuntimeInputPorts() {
        return new ProcessorGraphStructure.InputPortID[0];
    }

    @Override
    public ProcessorGraphStructure.OutputPortID[] getRuntimeOutputPorts() {
        return new ProcessorGraphStructure.OutputPortID[0];
    }
}
