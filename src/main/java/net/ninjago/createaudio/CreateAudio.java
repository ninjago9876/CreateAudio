package net.ninjago.createaudio;

import com.mojang.logging.LogUtils;
import com.simibubi.create.foundation.data.CreateRegistrate;
import net.minecraft.world.item.CreativeModeTabs;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.registry.CABlockEntityTypes;
import net.ninjago.createaudio.registry.CABlocks;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateAudio.MODID)
public class CreateAudio {
    public static final String MODID = "createaudio";
    public static final Logger LOGGER = LogUtils.getLogger();
    static final CreateRegistrate REGISTRATE = CreateRegistrate.create(MODID)
            .defaultCreativeTab(CreativeModeTabs.FUNCTIONAL_BLOCKS);

    public static AudioEngine audioEngine;

    public static CreateRegistrate registrate() { return REGISTRATE; }

    public CreateAudio(ModContainer modContainer) {
        var modEventBus = modContainer.getEventBus();
        assert modEventBus != null;

        modEventBus.addListener(this::commonSetup);
        REGISTRATE.registerEventListeners(modEventBus);

        CABlocks.register();
        CABlockEntityTypes.register();

        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) { }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        AudioEngine engine = new AudioEngine(() -> event.getServer().isPaused());
        engine.start();
        audioEngine = engine;

//        AudioWaveSource source = new AudioWaveSource(audioEngine, 1000);
//        audioEngine.getGraph().addProcessor(source);

//        AudioDebugLog debugLog = new AudioDebugLog(audioEngine);
//        audioEngine.getGraph().addProcessor(debugLog);

//        audioEngine.getGraph().addLink(
//            new ProcessorGraphStructure.OutputPortID(source.getID(), 0),
//            new ProcessorGraphStructure.InputPortID(debugLog.getID(), 0)
//        );
//
//        audioEngine.updateGraph();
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
