package dev.limegradient.achievementsets.ui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.network.chat.Component;

public class ProgressBar extends AbstractWidget {
    private int value;
    private int max;

    public ProgressBar(int x, int y, int width, int height, int value, int max) {
        super(x, y, width, height, Component.empty());
        setProgress(value, max);
    }

    public void setProgress(int value, int max) {
        this.max = Math.max(1, max);
        this.value = Math.max(0, Math.min(value, this.max));
        this.setTooltip(Tooltip.create(Component.literal(this.value + " / " + this.max)));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor guiGraphicsExtractor, int mouseX, int mouseY, float partialTick) {
        int x = getX(), y = getY(), w = getWidth(), h = getHeight();

        guiGraphicsExtractor.fill(x, y, x + w, y + h, 0xFF000000);                          // border
        guiGraphicsExtractor.fill(x + 1, y + 1, x + w - 1, y + h - 1, 0xFF373737);          // background

        int filled = (int) ((w - 2) * (value / (double) max));
        if (filled > 0) {
            guiGraphicsExtractor.fill(x + 1, y + 1, x + 1 + filled, y + h - 1, 0xFF55FF55); // fill (green)
        }

        String text = (int) (100.0 * value / max) + "%";
        guiGraphicsExtractor.centeredText(Minecraft.getInstance().font, text, x + w / 2, y + (h - 8) / 2, 0xFFFFFFFF);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput narrationElementOutput) {
        narrationElementOutput.add(NarratedElementType.TITLE, Component.literal(value + " of " + max));
    }
}
