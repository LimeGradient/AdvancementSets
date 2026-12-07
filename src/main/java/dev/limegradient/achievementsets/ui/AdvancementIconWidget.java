package dev.limegradient.achievementsets.ui;

import java.util.Optional;
import net.minecraft.ChatFormatting;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AdvancementIconWidget extends AbstractWidget {
    private static final int SIZE = 26;

    private final DisplayInfo info;
    private final boolean obtained;

    public AdvancementIconWidget(int x, int y, DisplayInfo info, boolean obtained) {
        super(x, y, SIZE, SIZE, info.title());
        this.info = info;
        this.obtained = obtained;

        this.setTooltip(Tooltip.create(Component.empty()
                .append(info.title().copy().withStyle(ChatFormatting.WHITE))
                .append("\n")
                .append(info.description().copy().withStyle(ChatFormatting.GRAY))));
    }

    @Override
    protected void extractWidgetRenderState(GuiGraphicsExtractor g, int mouseX, int mouseY, float partialTick) {
        String type = switch (info.type()) {
            case TASK -> "task";
            case GOAL -> "goal";
            case CHALLENGE -> "challenge";
        };
        Identifier sprite = Identifier.withDefaultNamespace(
                "advancements/" + type + "_frame_" + (obtained ? "obtained" : "unobtained"));

        g.blitSprite(RenderPipelines.GUI_TEXTURED, sprite, getX(), getY(), SIZE, SIZE);
        g.item(info.icon().create(), getX() + 5, getY() + 5);
    }

    @Override
    protected void updateWidgetNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.getMessage());
    }
}