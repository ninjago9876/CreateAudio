package net.ninjago.createaudio.registry;

import com.simibubi.create.foundation.data.BlockStateGen;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.world.level.material.MapColor;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.config.CACfgStress;
import net.ninjago.createaudio.content.mechanical_record_player.MechanicalRecordPlayerBlock;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerBlock;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.axeOrPickaxe;

public class CABlocks {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final BlockEntry<MechanicalSpeakerBlock> MECHANICAL_SPEAKER =
            REGISTRATE.block("mechanical_speaker", MechanicalSpeakerBlock::new)
            .properties(p -> p
                    .noOcclusion()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops())
            .transform(axeOrPickaxe())
            .transform(CACfgStress.setImpact(4.0))
            .blockstate(BlockStateGen.directionalBlockProvider(true))
            .item()
            .transform(customItemModel())
            .lang("Mechanical Speaker")
            .register();

    public static final BlockEntry<MechanicalRecordPlayerBlock> MECHANICAL_RECORD_PLAYER =
            REGISTRATE.block("mechanical_record_player", MechanicalRecordPlayerBlock::new)
                    .properties(p -> p
                            .noOcclusion()
                            .mapColor(MapColor.METAL)
                            .strength(3.0F, 6.0F)
                            .requiresCorrectToolForDrops())
                    .transform(axeOrPickaxe())
                    .transform(CACfgStress.setImpact(4.0))
                    .blockstate(BlockStateGen.horizontalBlockProvider(true))
                    .item()
                    .transform(customItemModel())
                    .lang("Mechanical Record Player")
                    .register();

    public static void register() { }
}
