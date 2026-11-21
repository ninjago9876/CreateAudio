package net.ninjago.createaudio.registry;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.content.mechanical_record_player.MechanicalRecordPlayerBlockEntity;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerBlockEntity;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerVisual;
import net.ninjago.createaudio.content.test.TestBlockEntity;

public class CABlockEntityTypes {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final BlockEntityEntry<MechanicalSpeakerBlockEntity> MECHANICAL_SPEAKER = REGISTRATE
            .blockEntity("mechanical_speaker", MechanicalSpeakerBlockEntity::new)
            .visual(() -> MechanicalSpeakerVisual::new)
            .validBlocks(CABlocks.SPEAKER)
//            .renderer(() -> MillstoneRenderer::new)
            .register();

    public static final BlockEntityEntry<TestBlockEntity> TEST = REGISTRATE
            .blockEntity("test", TestBlockEntity::new)
//            .visual(() -> MechanicalSpeakerVisual::new)
            .validBlocks(CABlocks.TEST)
//            .renderer(() -> MillstoneRenderer::new)
            .register();

    public static final BlockEntityEntry<MechanicalRecordPlayerBlockEntity> MECHANICAL_RECORD_PLAYER = REGISTRATE
            .blockEntity("mechanical_record_player", MechanicalRecordPlayerBlockEntity::new)
//            .visual(() -> MechanicalSpeakerVisual::new)
            .validBlocks(CABlocks.MECHANICAL_RECORD_PLAYER)
//            .renderer(() -> MillstoneRenderer::new)
            .register();

    public static void register() { }
}
