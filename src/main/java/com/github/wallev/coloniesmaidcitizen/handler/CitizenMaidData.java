package com.github.wallev.coloniesmaidcitizen.handler;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;

import static com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid.MC_ENABLED_MAID_MODEL_RENDER_TAG;
import static com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid.MC_MAID_MODEL_ID_TAG;

public record CitizenMaidData(String modelId, boolean enableModelRender) {
    public static CitizenMaidData read(CompoundTag tag) {
        if (!tag.contains(MC_MAID_MODEL_ID_TAG, Tag.TAG_STRING) || tag.getString(MC_MAID_MODEL_ID_TAG).isEmpty()) {
            return null;
        }
        return new CitizenMaidData(tag.getString(MC_MAID_MODEL_ID_TAG),
                !tag.contains(MC_ENABLED_MAID_MODEL_RENDER_TAG, Tag.TAG_BYTE)
                        || tag.getBoolean(MC_ENABLED_MAID_MODEL_RENDER_TAG));
    }

    public void write(CompoundTag tag) {
        tag.putString(MC_MAID_MODEL_ID_TAG, modelId);
        tag.putBoolean(MC_ENABLED_MAID_MODEL_RENDER_TAG, enableModelRender);
    }

    public interface Holder {
        CitizenMaidData mc$getAppearance();

        void mc$setAppearance(CitizenMaidData appearance);
    }
}
