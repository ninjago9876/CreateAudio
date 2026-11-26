package net.ninjago.createaudio.content.mechanical_speaker;

import com.simibubi.create.content.kinetics.base.IRotate;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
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

import java.util.UUID;

public class MechanicalSpeakerBlockEntity extends KineticBlockEntity {
    private AudioPlayer player;

    private BufferedAudioSupplier audioOutput;
    private AudioWaveSource debugSource;

    public long ticks = 0;

    public MechanicalSpeakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState);
    }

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
            audioOutput = new BufferedAudioSupplier(engine);
            debugSource = new AudioWaveSource(engine, 440, 0.2f);

            player = svcApi.createAudioPlayer(channel, svcApi.createEncoder(), audioOutput.getSupplier());

            engine.getGraph().addProcessor(audioOutput);
            engine.getGraph().addProcessor(debugSource);

            engine.getGraph().addLink(
                    new ProcessorGraphStructure.OutputPortID(debugSource.getID(), 0),
                    new ProcessorGraphStructure.InputPortID(audioOutput.getID(), 0)
            );

            engine.updateGraph();
        }
    }

    @Override
    public void tick() {
        super.tick();
        ticks += 1;
        if (!(level instanceof ServerLevel) || level.isClientSide()) return;
        if (player != null
                && !player.isStarted()
                && audioOutput.isPrebuffered()) {
            player.startPlaying();
        }
        if (isSpeedRequirementFulfilled()) {
            debugSource.setFrequency(440 * getSpeed() / IRotate.SpeedLevel.MEDIUM.getSpeedValue());
            debugSource.setAmplitude(0.2f);
        } else {
            debugSource.setFrequency(100);
            debugSource.setAmplitude(0);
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
                new ProcessorGraphStructure.InputPortID(audioOutput.getID(), 0)
        );

        engine.getGraph().removeProcessor(audioOutput.getID());
        engine.getGraph().removeProcessor(debugSource.getID());

        engine.updateGraph();

        audioOutput = null;
        debugSource = null;
        player = null;
    }
}
