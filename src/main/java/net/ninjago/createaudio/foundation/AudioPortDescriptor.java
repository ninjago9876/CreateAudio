package net.ninjago.createaudio.foundation;

public sealed interface AudioPortDescriptor {
    String label();

    record InputPortDescriptor(String label) implements AudioPortDescriptor { }
    record OutputPortDescriptor(String label) implements AudioPortDescriptor { }
}
