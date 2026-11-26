package net.ninjago.createaudio.registry;

import com.simibubi.create.AllBlocks;
import com.simibubi.create.AllCreativeModeTabs;
import com.simibubi.create.Create;
import com.simibubi.create.content.decoration.palettes.AllPaletteBlocks;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.ninjago.createaudio.CreateAudio;
import org.jetbrains.annotations.ApiStatus;

public class CACreativeModeTabs {
    private static final DeferredRegister<CreativeModeTab> REGISTER =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, CreateAudio.MODID);

    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> CREATIVE_TAB = REGISTER.register("base",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup.createaudio"))
                    .icon(CABlocks.MECHANICAL_SPEAKER::asStack)
                    .displayItems(((itemDisplayParameters, output) -> {
                        output.accept(CABlocks.MECHANICAL_SPEAKER.asStack());
                        output.accept(CABlocks.MECHANICAL_RECORD_PLAYER.asStack());
                    }))
                    .build());


    @ApiStatus.Internal
    public static void register(IEventBus modEventBus) {
        REGISTER.register(modEventBus);
        CreateAudio.registrate().addRawLang("itemGroup." + CreateAudio.MODID, "Create: Audio");
    }
}
