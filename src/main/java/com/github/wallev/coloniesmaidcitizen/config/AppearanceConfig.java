package com.github.wallev.coloniesmaidcitizen.config;

import com.github.tartaricacid.touhoulittlemaid.entity.info.ServerCustomPackLoader;
import com.github.wallev.coloniesmaidcitizen.handler.CitizenMaidData;
import com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.minecraftforge.common.ForgeConfigSpec;

import java.util.List;

public final class AppearanceConfig {
    private static final ForgeConfigSpec.ConfigValue<List<? extends String>> EXCLUDED_MODELS;
    public static final ForgeConfigSpec SPEC;

    static {
        var builder = new ForgeConfigSpec.Builder();
        EXCLUDED_MODELS = builder.comment("Model IDs excluded from random citizen appearances. Use namespace:model or namespace:* for a whole pack. NPC Tool selection is unaffected.")
                .defineListAllowEmpty(List.of("randomModelBlacklist"), List::of, AppearanceConfig::isModelFilter);
        SPEC = builder.build();
    }

    public static CitizenMaidData chooseAppearance(RandomSource random) {
        List<? extends String> excluded = EXCLUDED_MODELS.get();
        List<String> candidates = ServerCustomPackLoader.SERVER_MAID_MODELS.getModelIdSet().stream()
                .filter(id -> !excluded.contains(id) && !excluded.contains(namespaceFilter(id)))
                .toList();
        if (candidates.isEmpty()) {
            return new CitizenMaidData(ICitizenMaid.MC_DEFAULT_CITIZEN_MAID_MODEL_ID, false);
        }
        return new CitizenMaidData(candidates.get(random.nextInt(candidates.size())), true);
    }

    private static String namespaceFilter(String id) {
        int separator = id.indexOf(':');
        return separator < 0 ? "minecraft:*" : id.substring(0, separator) + ":*";
    }

    private static boolean isModelFilter(Object value) {
        if (!(value instanceof String filter)) {
            return false;
        }
        String location = filter.endsWith(":*") ? filter.substring(0, filter.length() - 1) + "model" : filter;
        return location.indexOf(':') > 0 && ResourceLocation.tryParse(location) != null;
    }
}
