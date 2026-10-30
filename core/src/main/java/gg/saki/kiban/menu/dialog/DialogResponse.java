package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.nbt.NBT;
import com.github.retrooper.packetevents.protocol.nbt.NBTCompound;

public final class DialogResponse {

    private final NBTCompound payload;

    public DialogResponse(NBT payload) {
        this.payload = payload instanceof NBTCompound compound ? compound : new NBTCompound();
    }

    public boolean has(String key) {
        return this.payload.contains(key);
    }

    public String getText(String key) {
        return this.payload.getStringTagValueOrNull(key);
    }

    public boolean getBoolean(String key) {
        return this.payload.getBooleanOr(key, false);
    }

    public float getNumber(String key) {
        Number number = this.payload.getNumberTagValueOrNull(key);
        return number == null ? 0 : number.floatValue();
    }
}
