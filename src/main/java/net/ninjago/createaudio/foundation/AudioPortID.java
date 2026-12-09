package net.ninjago.createaudio.foundation;

import java.util.UUID;

public sealed interface AudioPortID {
    UUID uuid();
    int index();

    record InputPortID(UUID uuid, int index) implements AudioPortID {}
    record OutputPortID(UUID uuid, int index) implements AudioPortID {}
}