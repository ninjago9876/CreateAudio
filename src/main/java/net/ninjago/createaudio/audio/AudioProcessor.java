package net.ninjago.createaudio.audio;

public abstract class AudioProcessor {
    final String name;
    final long uid;

    public AudioProcessor(String name, AudioEngine engine) {
        this.name = name;
        this.uid = engine.allocateUID();
    }

    public abstract void process(long currentFrame, ProcessorInputMap input, ProcessorOutputBuffer output);

    public abstract String[] getInputLabels();
    public abstract String[] getOutputLabels();

    public String getName() { return name; }
    public String getID() { return name + "#" + uid; }
    protected long getUID() { return uid; }
}
