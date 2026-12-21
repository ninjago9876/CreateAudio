package net.ninjago.createaudio.content.mechanical_speaker;

import de.maxhenkel.voicechat.api.audiochannel.AudioPlayer;
import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.SVCPlugin;
import net.ninjago.createaudio.audio.DSPInputPortID;
import net.ninjago.createaudio.audio.DSPOutputPortID;
import net.ninjago.createaudio.audio.processors.BufferedAudioSupplier;
import net.ninjago.createaudio.foundation.AudioPortDescriptor;
import net.ninjago.createaudio.foundation.KineticAudioBlockEntity;

import java.util.List;
import java.util.UUID;

public class MechanicalSpeakerBlockEntity extends KineticAudioBlockEntity {
    private AudioPlayer player;

    private BufferedAudioSupplier audioOutput;

    public long ticks = 0;

    public MechanicalSpeakerBlockEntity(BlockEntityType<?> type, BlockPos pos, BlockState blockState) {
        super(type, pos, blockState,
            List.of(
                new AudioPortDescriptor.InputPortDescriptor("input")
            ),
            List.of()
        );
    }

    @Override
    protected void loadProcessors() {
        assert level != null;
        assert SVCPlugin.serverApi != null;
        var svcApi = SVCPlugin.serverApi;
        LocationalAudioChannel channel = svcApi.createLocationalAudioChannel(UUID.randomUUID(),
                svcApi.fromServerLevel(((ServerLevel) level).getLevel()),
                svcApi.createPosition(
                        getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()
                )
        );
        audioOutput = new BufferedAudioSupplier(audioEngine);
        player = svcApi.createAudioPlayer(channel, svcApi.createEncoder(), audioOutput.getSupplier());

        audioEngine.getGraph().addProcessor(audioOutput);
        audioEngine.updateGraph();
    }

    @Override
    protected void unloadProcessors() {
        if (player == null) {
            return;
        }

        player.stopPlaying();

        audioEngine.getGraph().removeProcessor(audioOutput.getID());
        audioEngine.updateGraph();

        audioOutput = null;
        player = null;
    }

    @Override
    protected DSPInputPortID[] getDSPInputPortIDs() {
        return new DSPInputPortID[] {
            new DSPInputPortID(audioOutput.getID(), 0)
        };
    }

    @Override
    protected DSPOutputPortID[] getDSPOutputPortIDs() {
        return new DSPOutputPortID[0];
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
    }
}
