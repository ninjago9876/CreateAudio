package net.ninjago.createaudio.registry;

import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.ninjago.createaudio.CreateAudio;

public class CAPartialModels {
    public static final PartialModel SPEAKER_MEMBRANE = block("mechanical_speaker/membrane");

    private static PartialModel block(String path) {
        return PartialModel.of(CreateAudio.asResource("block/" + path));
    }

    public static void init() {
    }
}
