package com.github.wallev.coloniesmaidcitizen.client;

import com.github.wallev.coloniesmaidcitizen.handler.ICitizenMaid;
import com.github.wallev.coloniesmaidcitizen.handler.YsmAppearance;
import com.github.wallev.coloniesmaidcitizen.network.ColoniesMaidModelMessage;
import com.github.wallev.coloniesmaidcitizen.network.NetworkHandler;
import com.minecolonies.api.entity.citizen.AbstractEntityCitizen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;

public final class CitizenYsmScreen extends Screen {
    private static final Component MODEL = Component.translatable("gui.colonies_maidcitizen.ysm.model");
    private static final Component TEXTURE = Component.translatable("gui.colonies_maidcitizen.ysm.texture");
    private final Screen parent;
    private final int citizenId;
    private String modelId = "";
    private String texture = "";
    private Button apply;

    public CitizenYsmScreen(Screen parent, AbstractEntityCitizen citizen) {
        super(Component.translatable("gui.colonies_maidcitizen.ysm.title"));
        this.parent = parent;
        this.citizenId = citizen.getId();
        YsmAppearance appearance = YsmAppearance.read(((ICitizenMaid) citizen).mc$getCitizenMaidModelId());
        if (appearance != null) {
            modelId = appearance.modelId();
            texture = appearance.texture();
        }
    }

    @Override
    protected void init() {
        int x = width / 2 - 100;
        int y = height / 2 - 50;
        EditBox modelBox = new EditBox(font, x, y + 12, 200, 20, MODEL);
        modelBox.setMaxLength(YsmAppearance.MAX_FIELD_LENGTH);
        modelBox.setValue(modelId);
        modelBox.setResponder(value -> {
            modelId = value;
            updateApply();
        });
        addRenderableWidget(modelBox);

        EditBox textureBox = new EditBox(font, x, y + 52, 200, 20, TEXTURE);
        textureBox.setMaxLength(YsmAppearance.MAX_FIELD_LENGTH);
        textureBox.setValue(texture);
        textureBox.setResponder(value -> {
            texture = value;
            updateApply();
        });
        addRenderableWidget(textureBox);

        apply = addRenderableWidget(Button.builder(CommonComponents.GUI_DONE, button -> {
            NetworkHandler.sendToServer(new ColoniesMaidModelMessage(citizenId, new YsmAppearance(modelId, texture).encode()));
            onClose();
        }).bounds(x, y + 82, 96, 20).build());
        addRenderableWidget(Button.builder(CommonComponents.GUI_CANCEL, button -> onClose())
                .bounds(x + 104, y + 82, 96, 20).build());
        updateApply();
        setInitialFocus(modelBox);
    }

    private void updateApply() {
        apply.active = YsmAppearance.validField(modelId) && YsmAppearance.validField(texture);
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        renderBackground(graphics);
        int y = height / 2 - 50;
        graphics.drawCenteredString(font, title, width / 2, y - 24, 0xFFFFFF);
        graphics.drawString(font, MODEL, width / 2 - 100, y, 0xFFFFFF);
        graphics.drawString(font, TEXTURE, width / 2 - 100, y + 40, 0xFFFFFF);
        super.render(graphics, mouseX, mouseY, partialTick);
    }

    @Override
    public void onClose() {
        minecraft.setScreen(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
