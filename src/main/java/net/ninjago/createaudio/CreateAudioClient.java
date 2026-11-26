package net.ninjago.createaudio;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.ninjago.createaudio.registry.CABlocks;
import net.ninjago.createaudio.registry.CAPartialModels;

@Mod(value = CreateAudio.MODID, dist = Dist.CLIENT)
public class CreateAudioClient {
    public CreateAudioClient(IEventBus modEventBus) {
        modEventBus.addListener(CreateAudioClient::clientInit);
    }

    public static void clientInit(final FMLClientSetupEvent event) {
        CAPartialModels.init();
        ItemBlockRenderTypes.setRenderLayer(CABlocks.MECHANICAL_SPEAKER.get(), RenderType.CUTOUT);
    }
}
