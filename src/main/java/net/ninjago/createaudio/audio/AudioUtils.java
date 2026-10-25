package net.ninjago.createaudio.audio;

public class AudioUtils {
    public static short[] floatToPCM(float[] frame) {
        if (frame == null) {
            return new short[AudioEngine.FRAME_SIZE];
        }

        short[] pcm = new short[frame.length];

        for (int i = 0; i < frame.length; i++) {
            float sample = Math.max(-1.0f, Math.min(1.0f, frame[i]));
            pcm[i] = (short) (sample * Short.MAX_VALUE);
        }

        return pcm;
    }
}
