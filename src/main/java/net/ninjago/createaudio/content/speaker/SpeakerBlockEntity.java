package net.ninjago.createaudio.content.speaker;

import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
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

import java.util.List;
import java.util.UUID;

public class SpeakerBlockEntity extends SmartBlockEntity {
    private AudioPlayer player;

    private BufferedAudioSupplier svcSink;
    private AudioWaveSource debugSource;

    public SpeakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

    @Override
    public void addBehaviours(List<BlockEntityBehaviour> behaviours) { }

    @Override
    public void onLoad() {
        super.onLoad();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            AudioEngine engine = CreateAudio.audioEngine;
            assert engine != null;
            assert SVCPlugin.serverApi != null;
            var svcApi = SVCPlugin.serverApi;
            LocationalAudioChannel channel = svcApi.createLocationalAudioChannel(UUID.randomUUID(),
                    svcApi.fromServerLevel(((ServerLevel) level).getLevel()),
                    svcApi.createPosition(
                        getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()
                    )
            );
            svcSink = new BufferedAudioSupplier(engine);
            debugSource = new AudioWaveSource(engine, 997, 0.2f);

            player = svcApi.createAudioPlayer(channel, svcApi.createEncoder(), svcSink.getSupplier());

            engine.getGraph().addProcessor(svcSink);
            engine.getGraph().addProcessor(debugSource);

            engine.getGraph().addLink(
                    new ProcessorGraphStructure.OutputPortID(debugSource.getID(), 0),
                    new ProcessorGraphStructure.InputPortID(svcSink.getID(), 0)
            );

            engine.updateGraph();
        }
    }

    @Override
    public void tick() {
        super.tick();
        if (!(level instanceof ServerLevel) || level.isClientSide()) return;
        if (player != null
                && !player.isStarted()
                && svcSink.isPrebuffered()) {
            player.startPlaying();
        }
    }

    @Override
    public void remove() {
        super.remove();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unLoad();
        }
    }

    @Override
    public void onChunkUnloaded() {
        super.onChunkUnloaded();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            unLoad();
        }
    }

    void unLoad() {
        if (player == null) {
            return;
        }

        AudioEngine engine = CreateAudio.audioEngine;
        assert engine != null;

        player.stopPlaying();

        engine.getGraph().removeLink(
                new ProcessorGraphStructure.InputPortID(svcSink.getID(), 0)
        );

        engine.getGraph().removeProcessor(svcSink.getID());
        engine.getGraph().removeProcessor(debugSource.getID());

        engine.updateGraph();

        svcSink = null;
        debugSource = null;
        player = null;
    }
}
