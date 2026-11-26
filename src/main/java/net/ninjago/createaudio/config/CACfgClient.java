package net.ninjago.createaudio.config;

import com.simibubi.create.infrastructure.config.CClient;
import net.createmod.catnip.config.ConfigBase;
import org.jetbrains.annotations.NotNull;

public class CACfgClient extends ConfigBase {
    @Override
    public @NotNull String getName() {
        return "client";
    }

    private static class Comments {
    }
}
