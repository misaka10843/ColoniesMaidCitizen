package com.github.wallev.coloniesmaidcitizen.handler;

import com.github.tartaricacid.touhoulittlemaid.api.entity.IMaid;
import com.github.tartaricacid.touhoulittlemaid.api.event.ConvertMaidEvent;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import net.minecraft.world.entity.Mob;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import org.apache.commons.lang3.StringUtils;

public class MaidModelRender {
    @SubscribeEvent
    public static void onMaidConvert(ConvertMaidEvent event) {
        if (event.getEntity() instanceof AbstractEntityCitizen citizen && citizen instanceof ICitizenMaid citizenMaid) {
            String modelId = citizenMaid.mc$getCitizenMaidModelId();
            event.setMaid(new MaidWrapper(citizen, modelId, YsmAppearance.read(modelId)));
        }
    }

    private record MaidWrapper(AbstractEntityCitizen citizen, String modelId, YsmAppearance ysm) implements IMaid {
        @Override
        public String getModelId() {
            return ysm == null ? modelId : ICitizenMaid.MC_DEFAULT_CITIZEN_MAID_MODEL_ID;
        }

        // Touhou Little Maid 1.2.0+ calls these hooks when YSM rendering is available.
        public boolean isYsmModel() {
            return ysm != null;
        }

        public String getYsmModelId() {
            return ysm == null ? StringUtils.EMPTY : ysm.modelId();
        }

        public String getYsmModelTexture() {
            return ysm == null ? StringUtils.EMPTY : ysm.texture();
        }

        @Override
        public Mob asEntity() {
            return citizen;
        }
    }
}
