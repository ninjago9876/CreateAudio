package net.ninjago.createaudio.config;

import net.createmod.catnip.config.ConfigBase;
import org.jetbrains.annotations.NotNull;

public class CACfgKinetics extends ConfigBase {

    public final CACfgStress stressValues = nested(0, CACfgStress::new, CACfgKinetics.Comments.stress);

    @Override
    public @NotNull String getName() {
        return "kinetics";
    }

    private static class Comments {
        static String stress = "Fine tune the kinetic stats of individual components.";
    }
}
