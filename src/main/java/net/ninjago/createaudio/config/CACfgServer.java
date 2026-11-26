package net.ninjago.createaudio.config;

import com.simibubi.create.infrastructure.config.CKinetics;
import com.simibubi.create.infrastructure.config.CServer;
import net.createmod.catnip.config.ConfigBase;
import org.jetbrains.annotations.NotNull;

public class CACfgServer extends ConfigBase {

    public final CACfgKinetics kinetics = nested(0, CACfgKinetics::new, CACfgServer.Comments.kinetics);

    @Override
    public @NotNull String getName() {
        return "server";
    }

    private static class Comments {
        static String kinetics = "Parameters for Create: Audio's kinetic mechanisms.";
    }
}
