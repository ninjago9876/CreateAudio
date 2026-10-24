package net.ninjago.createaudio;

import de.maxhenkel.voicechat.api.ForgeVoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatApi;
import de.maxhenkel.voicechat.api.VoicechatPlugin;
import de.maxhenkel.voicechat.api.VoicechatServerApi;
import de.maxhenkel.voicechat.api.events.EventRegistration;
import de.maxhenkel.voicechat.api.events.VoicechatServerStartedEvent;

@ForgeVoicechatPlugin
public class SVCPlugin implements VoicechatPlugin {
    VoicechatServerApi serverApi;

    @Override
    public String getPluginId() {
        return CreateAudio.MODID;
    }

    @Override
    public void initialize(VoicechatApi api) {
        CreateAudio.LOGGER.info("CreateAudio - SVC plugin initialized");
    }

    @Override
    public void registerEvents(EventRegistration registration) {
        registration.registerEvent(VoicechatServerStartedEvent.class, this::onServerStarted);
    }

    public void onServerStarted(VoicechatServerStartedEvent event) {
        CreateAudio.LOGGER.info("CreateAudio - SVC Server Started");
        serverApi = event.getVoicechat();
    }
}
