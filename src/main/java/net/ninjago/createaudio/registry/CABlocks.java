package net.ninjago.createaudio.registry;

import com.simibubi.create.foundation.data.AssetLookup;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.tterrag.registrate.util.entry.BlockEntry;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.material.MapColor;
import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.content.mechanical_record_player.MechanicalRecordPlayerBlock;
import net.ninjago.createaudio.content.mechanical_speaker.MechanicalSpeakerBlock;
import net.ninjago.createaudio.content.test.TestBlock;

import static com.simibubi.create.foundation.data.ModelGen.customItemModel;
import static com.simibubi.create.foundation.data.TagGen.pickaxeOnly;

public class CABlocks {
    private static final CreateRegistrate REGISTRATE = CreateAudio.registrate();

    public static final BlockEntry<MechanicalSpeakerBlock> SPEAKER =
            REGISTRATE.block("mechanical_speaker", MechanicalSpeakerBlock::new)
            .properties(p -> p
                    .noOcclusion()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops())
            .transform(pickaxeOnly())
            .tag(BlockTags.NEEDS_IRON_TOOL)
            .blockstate((c, p) -> p.directionalBlock(
                    c.getEntry(),
                    AssetLookup.partialBaseModel(c, p)
            ))
            .item()
            .transform(customItemModel())
            .lang("Mechanical Speaker")
            .register();

    public static final BlockEntry<TestBlock> TEST =
            REGISTRATE.block("test", TestBlock::new)
            .properties(p -> p
                    .noOcclusion()
                    .mapColor(MapColor.METAL)
                    .strength(3.0F, 6.0F)
                    .requiresCorrectToolForDrops())
            .transform(pickaxeOnly())
            .tag(BlockTags.NEEDS_IRON_TOOL)
            .blockstate((c, p) -> p.simpleBlock(
                    c.getEntry()
            ))
            .item()
            .build()
            .lang("Test")
            .register();

    public static final BlockEntry<MechanicalRecordPlayerBlock> MECHANICAL_RECORD_PLAYER =
            REGISTRATE.block("mechanical_record_player", MechanicalRecordPlayerBlock::new)
                    .properties(p -> p
                            .noOcclusion()
                            .mapColor(MapColor.METAL)
                            .strength(3.0F, 6.0F)
                            .requiresCorrectToolForDrops())
                    .transform(pickaxeOnly())
                    .tag(BlockTags.NEEDS_IRON_TOOL)
                    .blockstate((c, p) ->
                            p.simpleBlock(c.getEntry()))
                    .item()
                    .build()
                    .lang("Mechanical Record Player")
                    .register();

    public static void register() { }
}
