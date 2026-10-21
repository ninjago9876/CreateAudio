package net.ninjago.createaudio.audio;

public abstract class AudioProcessor {
    final String name;
    final long uid;

    public AudioProcessor(String name, long uid) {
        this.name = name;
        this.uid = uid;
    }

    public abstract float[][] process(long currentFrame, float[][] inputFrames);

    public abstract String[] getInputLabels();
    public abstract String[] getOutputLabels();

    public String getName() { return name; }
    public String getID() { return name + "#" + uid; }
    protected long getUID() { return uid; }
}
