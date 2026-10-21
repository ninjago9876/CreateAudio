package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;
import net.ninjago.createaudio.audio.ProcessorInputMap;
import net.ninjago.createaudio.audio.ProcessorOutputBuffer;

public class AudioWaveSource extends AudioProcessor {
    public final long FREQUENCY_HZ;

    public AudioWaveSource(AudioEngine engine, long frequency) {
        super("wave_source", engine);
        FREQUENCY_HZ = frequency;
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        long nanoSeconds = currentFrame * AudioEngine.FRAME_TIME_NS;
        double seconds = nanoSeconds / 1000_000_000.0;
        for (int n = 0; n < AudioEngine.FRAME_SIZE; n++) {
            output.getFrame(0)[n] = (float) Math.sin((seconds + (double) n / AudioEngine.SAMPLE_RATE) * 2 * Math.PI * FREQUENCY_HZ);
        }
    }

    @Override
    public String[] getInputLabels() {
        return new String[0];
    }

    @Override
    public String[] getOutputLabels() {
        return new String[] {"out"};
    }
}
