package net.ninjago.createaudio.content.speaker;

import com.simibubi.create.content.kinetics.base.DirectionalKineticBlock;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.blockEntity.SmartBlockEntity;
import com.simibubi.create.foundation.blockEntity.behaviour.BlockEntityBehaviour;
import de.maxhenkel.voicechat.api.Position;
import de.maxhenkel.voicechat.api.audiochannel.LocationalAudioChannel;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.SVCPlugin;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.ProcessorGraphStructure;
import net.ninjago.createaudio.audio.processors.AudioDebugLog;
import net.ninjago.createaudio.audio.processors.AudioWaveSource;
import net.ninjago.createaudio.audio.processors.SVCAudioSink;

import java.util.List;
import java.util.UUID;

public class SpeakerBlockEntity extends SmartBlockEntity {
    private LocationalAudioChannel channel;

    private SVCAudioSink svcSink;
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
            channel = svcApi.createLocationalAudioChannel(UUID.randomUUID(),
                    svcApi.fromServerLevel(((ServerLevel) level).getLevel()),
                    svcApi.createPosition(
                        getBlockPos().getX(), getBlockPos().getY(), getBlockPos().getZ()
                    )
            );

            svcSink = new SVCAudioSink(engine, channel, svcApi.createEncoder());
            debugSource = new AudioWaveSource(engine, 997, 0.5f);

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
    public void remove() {
        super.remove();

        if (level instanceof ServerLevel && !level.isClientSide()) {
            AudioEngine engine = CreateAudio.audioEngine;
            assert engine != null;

            engine.getGraph().removeLink(
                    new ProcessorGraphStructure.InputPortID(svcSink.getID(), 0)
            );


            engine.getGraph().removeProcessor(svcSink.getID());
            engine.getGraph().removeProcessor(debugSource.getID());

            engine.updateGraph();

            svcSink = null;
            debugSource = null;
            channel = null;
        }
    }
}
