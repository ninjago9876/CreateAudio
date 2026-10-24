package net.ninjago.createaudio.registry;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.SingleAxisRotatingVisual;
import com.simibubi.create.content.kinetics.millstone.MillstoneBlockEntity;
import com.simibubi.create.content.kinetics.millstone.MillstoneRenderer;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntityEntry;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.content.speaker.SpeakerBlockEntity;

public class CABlockEntityTypes {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final BlockEntityEntry<SpeakerBlockEntity> SPEAKER = REGISTRATE
            .blockEntity("speaker", SpeakerBlockEntity::new)
//            .visual(() -> SingleAxisRotatingVisual.of(AllPartialModels.MILLSTONE_COG), false)
            .validBlocks(CABlocks.SPEAKER)
//            .renderer(() -> MillstoneRenderer::new)
            .register();

    public static void register() { }
}
