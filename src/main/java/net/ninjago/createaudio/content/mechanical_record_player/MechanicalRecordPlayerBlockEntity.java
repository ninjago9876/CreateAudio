package net.ninjago.createaudio.content.mechanical_record_player;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;
import net.ninjago.createaudio.foundation.SmartAudioBlockEntity;

import java.util.List;

public class MechanicalRecordPlayerBlockEntity extends SmartAudioBlockEntity {
    public MechanicalRecordPlayerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAudio() {

    }

    @Override
    protected void unloadAudio() {

    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) {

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
