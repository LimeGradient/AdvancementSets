package dev.limegradient.achievementsets.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

public class AdvancementSetButton extends Button {
    private static final int PAD_X = 36;
    private static final int PAD_Y = 2;
    private static final int GAP = 6;
    private static final int FRAME = 26;
    private static final int ICON = 16;

    private static final int ICON_DX = 0;
    private static final int ICON_DY = 0;

    private static final Identifier FRAME_SPRITE =
            Identifier.withDefaultNamespace("advancements/task_frame_unobtained");
    private final ItemStack icon;

    public AdvancementSetButton(int x, int y, ItemStack icon, Component label, OnPress onPress) {
        super(x, y,
                300,
                PAD_Y + FRAME + PAD_Y,
                label, onPress, DEFAULT_NARRATION);
        this.icon = icon;
    }

    @Override
    public void extractContents(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        Font font = Minecraft.getInstance().font;

        this.extractDefaultSprite(graphics);

        int frameX = this.getX() + PAD_X;
        int frameY = this.getY() + (this.getHeight() - FRAME) / 2;

        graphics.blitSprite(RenderPipelines.GUI_TEXTURED, FRAME_SPRITE, frameX, frameY, FRAME, FRAME);
        graphics.item(this.icon,
                frameX + (FRAME - ICON) / 2 + ICON_DX,
                frameY + (FRAME - ICON) / 2 + ICON_DY);

        int textX = frameX + FRAME + GAP;
        int textY = this.getY() + (this.getHeight() - 8) / 2;
        graphics.text(font, this.getMessage(), textX, textY, this.active ? 0xFFFFFFFF : 0xFFA0A0A0);
    }
}
