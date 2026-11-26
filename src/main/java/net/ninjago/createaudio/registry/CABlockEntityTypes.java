package net.ninjago.createaudio.registry;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.content.mechanical_record_player.MechanicalRecordPlayerBlockEntity;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerBlockEntity;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerVisual;

public class CABlockEntityTypes {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final BlockEntityEntry<MechanicalSpeakerBlockEntity> MECHANICAL_SPEAKER = REGISTRATE
            .blockEntity("mechanical_speaker", MechanicalSpeakerBlockEntity::new)
            .visual(() -> MechanicalSpeakerVisual::new)
            .validBlocks(CABlocks.MECHANICAL_SPEAKER)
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
