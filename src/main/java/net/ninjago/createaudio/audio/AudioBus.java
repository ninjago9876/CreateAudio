package net.ninjago.createaudio.audio;

import java.util.Arrays;

public class AudioBus {
    float[] frame;
    float[] outFrame;

    void pushFrame(float[] frame) {
        this.frame = frame;
    }

    void propagate() {
        var tmp = frame;
        frame = outFrame;
        outFrame = tmp;
        Arrays.fill(frame, 0);
    }

    float[] getFrame() {
        return outFrame;
    }
}
