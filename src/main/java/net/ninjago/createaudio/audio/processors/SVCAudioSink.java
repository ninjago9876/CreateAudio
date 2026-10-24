package net.ninjago.createaudio.audio.processors;

import de.maxhenkel.voicechat.api.audiochannel.AudioChannel;
import de.maxhenkel.voicechat.api.opus.OpusEncoder;
import net.ninjago.createaudio.audio.*;

public class SVCAudioSink extends AudioProcessor {
    final AudioChannel channel;
    final OpusEncoder encoder;

    public SVCAudioSink(AudioEngine engine, AudioChannel channel, OpusEncoder encoder) {
        super("svc_sink", engine);
        this.channel = channel;
        this.encoder = encoder;
    }

    @Override
    public void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output) {
        float[] inputSignal = input.getFrame(0);
        short[] pcm = AudioUtils.floatToPCM(inputSignal);
        byte[] opusFrame = encoder.encode(pcm);
        channel.send(opusFrame);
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
