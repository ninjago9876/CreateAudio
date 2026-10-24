package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;
import net.ninjago.createaudio.audio.ProcessorInputMap;
import net.ninjago.createaudio.audio.ProcessorOutputBuffer;

import java.util.Arrays;

public class AudioDebugLog extends AudioProcessor {
    public AudioDebugLog(AudioEngine engine) {
        super("logger", engine);
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        if (currentFrame % 100 != 0) return;
        CreateAudio.LOGGER.info("{} - {}", getID(), Arrays.toString(input.getFrame(0)));
    }

    @Override
    public String[] getInputLabels() {
        return new String[] {"in"};
    }

    @Override
    public String[] getOutputLabels() {
        return new String[0];
    }
}
