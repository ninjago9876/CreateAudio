package net.ninjago.createaudio;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import com.simibubi.create.foundation.item.ItemDescription;
import com.simibubi.create.foundation.item.KineticStats;
import com.simibubi.create.foundation.item.TooltipModifier;
import net.createmod.catnip.lang.FontHelper;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.CreativeModeTab;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModLoadingContext;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.config.CAConfigs;
import net.ninjago.createaudio.foundation.WorldNetwork;
import net.ninjago.createaudio.registry.CABlockEntityTypes;
import net.ninjago.createaudio.registry.CABlocks;
import net.ninjago.createaudio.registry.CACreativeModeTabs;
import net.ninjago.createaudio.registry.CAItems;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateAudio.MODID)
public class CreateAudio {
    public static final String MODID = "createaudio";
    public static final Logger LOGGER = LogUtils.getLogger();
    private static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .defaultCreativeTab((ResourceKey<CreativeModeTab>) null)
            .setTooltipModifierFactory(item ->
                    new ItemDescription.Modifier(item, FontHelper.Palette.STANDARD_CREATE)
                            .andThen(TooltipModifier.mapNull(KineticStats.create(item)))
            );

    public static AudioEngine audioEngine;
    public static WorldNetwork worldNetwork;

    public static CreateRegistrate registrate() { return REGISTRATE; }

    public CreateAudio(ModContainer modContainer) {
        var modEventBus = modContainer.getEventBus();
        assert modEventBus != null;

        ModLoadingContext modLoadingContext = ModLoadingContext.get();

        modEventBus.addListener(this::commonSetup);
        REGISTRATE.registerEventListeners(modEventBus);

        CABlocks.register();
        CABlockEntityTypes.register();
        CAItems.register();
        CACreativeModeTabs.register(modEventBus);

        NeoForge.EVENT_BUS.register(this);
        CAConfigs.register(modLoadingContext, modContainer);
    }

    private void commonSetup(final FMLCommonSetupEvent event) { }

    public static ResourceLocation asResource(String path) {
        return ResourceLocation.fromNamespaceAndPath(MODID, path);
    }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        AudioEngine engine = new AudioEngine(() -> event.getServer().isPaused());
        engine.start();
        audioEngine = engine;

        worldNetwork = new WorldNetwork();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        if (audioEngine != null) {
            audioEngine.shutdown();
            audioEngine = null;
        }
    }

    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) { }
    }
}
