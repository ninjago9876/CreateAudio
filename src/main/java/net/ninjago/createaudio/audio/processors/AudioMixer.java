package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.audio.AudioEngine;
import net.ninjago.createaudio.audio.AudioProcessor;
import net.ninjago.createaudio.audio.ProcessorInputMap;
import net.ninjago.createaudio.audio.ProcessorOutputBuffer;

public class AudioMixer extends AudioProcessor {
    public AudioMixer(AudioEngine engine) {
        super("mixer", engine);
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        assert input.length() == getInputLabels().length;
        assert output.length() == getOutputLabels().length;

        var a = input.getFrame(0);
        var b = input.getFrame(1);

        assert a.length == AudioEngine.FRAME_SIZE;
        assert b.length == AudioEngine.FRAME_SIZE;


        for (int i = 0; i < AudioEngine.FRAME_SIZE; i++) {
            output.getFrame(0)[i] = a[i] + b[i];
        }
    }

    @Override
    public String[] getInputLabels() {
        return new String[] {"a", "b"};
    }

    @Override
    public String[] getOutputLabels() {
        return new String[] {"out"};
    }
}
