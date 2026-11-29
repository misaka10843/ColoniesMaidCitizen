package com.github.wallev.coloniesmaidcitizen.handler;

import net.minecraftforge.fml.ModList;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;

public record YsmAppearance(String modelId, String texture) {
    public static final int MAX_FIELD_LENGTH = 256;
    private static final String PREFIX = "ysm\n";

    public static boolean isSupported() {
        return hasVersion("yes_steve_model", "2.4.0") && hasVersion("touhou_little_maid", "1.2.0");
    }

    private static boolean hasVersion(String modId, String minimum) {
        return ModList.get().getModContainerById(modId)
                .map(container -> container.getModInfo().getVersion().compareTo(new DefaultArtifactVersion(minimum)) >= 0)
                .orElse(false);
    }

    public static YsmAppearance read(String appearance) {
        if (!appearance.startsWith(PREFIX)) {
            return null;
        }
        int separator = appearance.indexOf('\n', PREFIX.length());
        if (separator < 0) {
            return null;
        }
        String modelId = appearance.substring(PREFIX.length(), separator);
        String texture = appearance.substring(separator + 1);
        return validField(modelId) && validField(texture) ? new YsmAppearance(modelId, texture) : null;
    }

    public String encode() {
        return PREFIX + modelId + "\n" + texture;
    }

    public static boolean validField(String value) {
        return !value.isBlank() && value.length() <= MAX_FIELD_LENGTH
                && value.chars().noneMatch(Character::isISOControl);
    }
}
