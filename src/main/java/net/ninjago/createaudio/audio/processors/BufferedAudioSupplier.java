package net.ninjago.createaudio.audio.processors;

import net.ninjago.createaudio.CreateAudio;
import net.ninjago.createaudio.audio.*;

import java.util.concurrent.ArrayBlockingQueue;
import java.util.function.Supplier;

public class BufferedAudioSupplier extends AudioProcessor {
    public static final int NUM_BUFFER_FRAMES = 10;

//    final short[][] pcmBuffer = new short[NUM_BUFFER_FRAMES][AudioEngine.FRAME_SIZE];
//    volatile int bufferHead = 0;
    ArrayBlockingQueue<short[]> pcmBuffer = new ArrayBlockingQueue<>(NUM_BUFFER_FRAMES);

    public BufferedAudioSupplier(AudioEngine engine) {
        super("svc_sink", engine);
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        float[] inputSignal = input.getFrame(0);
        short[] pcm = AudioUtils.floatToPCM(inputSignal);
        if (!pcmBuffer.offer(pcm))
            CreateAudio.LOGGER.warn("Buffer Filled! Frame dropped");
    }

    public Supplier<short[]> getSupplier() {
        return () -> {
            try {
                int queued = pcmBuffer.size();

                if (queued == 0) {
                    CreateAudio.LOGGER.warn(
                            "Audio buffer underrun imminent!"
                    );
                }

                return pcmBuffer.take();
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                return null;
            }
        };
    }

    @Override
    public String[] getInputLabels() {
        return new String[] { "in" };
    }

    @Override
    public String[] getOutputLabels() {
        return new String[0];
    }
}
