package net.ninjago.createaudio.content.mechanical_record_player;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.audio.DSPInputPortID;
import net.ninjago.createaudio.audio.DSPOutputPortID;
import net.ninjago.createaudio.audio.processors.AudioWaveSource;
import net.ninjago.createaudio.foundation.AudioPortDescriptor;
import net.ninjago.createaudio.foundation.KineticAudioBlockEntity;

import java.util.List;

public class MechanicalRecordPlayerBlockEntity extends KineticAudioBlockEntity {
    protected AudioWaveSource waveSource;

    public MechanicalRecordPlayerBlockEntity(BlockEntityType<?> typeIn, BlockPos pos, BlockState state) {
        super(typeIn, pos, state,
            List.of(),
            List.of(
                new AudioPortDescriptor.OutputPortDescriptor("output")
            )
        );
    }

    @Override
    protected void loadProcessors() {
        waveSource = new AudioWaveSource(audioEngine, 1000, 0.4f);
        audioEngine.getGraph().addProcessor(waveSource);
        audioEngine.updateGraph();
    }

    @Override
    protected void unloadProcessors() {
        audioEngine.getGraph().removeProcessor(waveSource.getID());
        audioEngine.updateGraph();
        waveSource = null;
    }

    @Override
    protected DSPInputPortID[] getDSPInputPortIDs() {
        return new DSPInputPortID[0];
    }

    @Override
    protected DSPOutputPortID[] getDSPOutputPortIDs() {
        return new DSPOutputPortID[] {
            new DSPOutputPortID(waveSource.getID(), 0)
        };
    }
}
