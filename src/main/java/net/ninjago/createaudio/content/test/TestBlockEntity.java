package net.ninjago.createaudio.content.test;

import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import de.maxhenkel.voicechat.api.audiochannel.AudioPlayer;
import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.SVCPlugin;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;
import net.ninjago.createaudio.audio.processors.AudioWaveSource;
import net.ninjago.createaudio.audio.processors.BufferedAudioSupplier;
import net.ninjago.createaudio.foundation.SmartAudioBlockEntity;

import java.util.List;
import java.util.UUID;

public class TestBlockEntity extends SmartAudioBlockEntity {
    private AudioPlayer player;

    private BufferedAudioSupplier audioOutput;
    private AudioWaveSource debugSource;

    public TestBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState state) {
        super(type, pos, state);
    }

    @Override
    protected void loadAudio() {
        var svcApi = SVCPlugin.serverApi;
        if (svcApi == null) { throw new IllegalStateException("SVC server api reference is uninitialized!"); }
        LocationalAudioChannel channel = svcApi.createLocationalAudioChannel(UUID.randomUUID(),
                svcApi.fromServerLevel(((ServerLevel) level).getLevel()),
                svcApi.createPosition(
                        getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()
                )
        );
        audioOutput = new BufferedAudioSupplier(engine);
        debugSource = new AudioWaveSource(engine, 997, 0.2f);

        player = svcApi.createAudioPlayer(channel, svcApi.createEncoder(), audioOutput.getSupplier());

        engine.getGraph().addProcessor(audioOutput);
        engine.getGraph().addProcessor(debugSource);

        engine.getGraph().addLink(
                new ProcessorGraphStructure.OutputPortID(debugSource.getID(), 0),
                new ProcessorGraphStructure.InputPortID(audioOutput.getID(), 0)
        );

        engine.updateGraph();
    }

    @Override
    protected void unloadAudio() {
        if (player != null) {
            player.stopPlaying();
            player = null;
        }

        assert CreateAudio.audioEngine != null;
        AudioEngine engine = CreateAudio.audioEngine;

        engine.getGraph().removeLink(
                new ProcessorGraphStructure.InputPortID(audioOutput.getID(), 0)
        );

        engine.getGraph().removeProcessor(audioOutput.getID());
        engine.getGraph().removeProcessor(debugSource.getID());

        engine.updateGraph();

        audioOutput = null;
        debugSource = null;
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel) || level.isClientSide()) return;
        if (player != null
                && !player.isStarted()
                && audioOutput.isPrebuffered()) {
            player.startPlaying();
        }
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) { }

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
