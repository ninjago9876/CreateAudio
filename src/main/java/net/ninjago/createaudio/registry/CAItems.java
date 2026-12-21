package net.ninjago.createaudio.registry;

import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.ItemEntry;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.content.audio_cable.AudioCableItem;

public class CAItems {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final ItemEntry<AudioCableItem> AUDIO_CABLE =
            REGISTRATE.item("audio_cable", AudioCableItem::new)
                    .lang("Audio Cable")
                    .register();

    public static void register() { }
}
