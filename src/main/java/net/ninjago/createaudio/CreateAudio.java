package net.ninjago.createaudio;

import com.mojang.logging.LogUtils;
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
import net.ninjago.createaudio.audio.ProcessorGraphStructure;
import net.ninjago.createaudio.audio.processors.AudioDebugLog;
import net.ninjago.createaudio.audio.processors.AudioWaveSource;
import org.slf4j.Logger;

// The value here should match an entry in the META-INF/neoforge.mods.toml file
@Mod(CreateAudio.MODID)
public class CreateAudio {
    public static final String MODID = "createaudio";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static AudioEngine audioEngine;

    public CreateAudio(ModContainer modContainer) {
        var modEventBus = modContainer.getEventBus();

        assert modEventBus != null;
        modEventBus.addListener(this::commonSetup);

        NeoForge.EVENT_BUS.register(this);
        modContainer.registerConfig(ModConfig.Type.COMMON, Config.SPEC);
    }

    private void commonSetup(final FMLCommonSetupEvent event) { }

    @SubscribeEvent
    public void onServerStarting(ServerStartingEvent event) {
        AudioEngine engine = new AudioEngine();
        engine.start();
        audioEngine = engine;

//        AudioWaveSource source1 = new AudioWaveSource(audioEngine, 1000);
//        audioEngine.addProcessor(source1);
//
//        AudioWaveSource source2 = new AudioWaveSource(audioEngine, 2000);
//        audioEngine.addProcessor(source2);
//
//        AudioMixer mixer = new AudioMixer(audioEngine);
//        audioEngine.addProcessor(mixer);
//
//        audioEngine.createLink(new AudioProcessorLink(source1.getID(), 0, mixer.getID(), 0));
//        audioEngine.createLink(new AudioProcessorLink(source2.getID(), 0, mixer.getID(), 1));

        AudioWaveSource source = new AudioWaveSource(audioEngine, 1000);
        audioEngine.getGraph().addProcessor(source);

        AudioDebugLog debugLog = new AudioDebugLog(audioEngine);
        audioEngine.getGraph().addProcessor(debugLog);

        audioEngine.getGraph().addLink(
            new ProcessorGraphStructure.OutputPortID(source.getID(), 0),
            new ProcessorGraphStructure.InputPortID(debugLog.getID(), 0)
        );

        audioEngine.updateGraph();
    }

    @SubscribeEvent
    public void onServerStopping(ServerStoppingEvent event) {
        audioEngine.shutdown();
        audioEngine = null;
    }


    @EventBusSubscriber(modid = MODID, value = Dist.CLIENT)
    public static class ClientModEvents {
        @SubscribeEvent
        public static void onClientSetup(FMLClientSetupEvent event) { }
    }
}
