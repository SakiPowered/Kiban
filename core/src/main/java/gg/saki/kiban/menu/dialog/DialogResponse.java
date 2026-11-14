package gg.saki.kiban.menu.dialog;

import com.github.retrooper.packetevents.protocol.nbt.NBT;
import com.github.retrooper.packetevents.protocol.nbt.NBTCompound;

/**
 * @author ROH0N
 */
public class DialogResponse {

    private final NBTCompound payload;

    public DialogResponse(NBT payload) {
        this.payload = payload instanceof NBTCompound ? (NBTCompound) payload : new NBTCompound();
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
