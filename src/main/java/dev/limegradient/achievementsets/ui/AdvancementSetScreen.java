package dev.limegradient.achievementsets.ui;

import dev.limegradient.achievementsets.AdvancementSet;
import dev.limegradient.achievementsets.AdvancementSetManager;
import net.minecraft.advancements.DisplayInfo;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.GridLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

public class AdvancementSetScreen extends Screen {
    private final Screen parent;
    private ScrollableLayout advancementLayout;
    private final AdvancementSet advancementSet;
    private final AdvancementSetManager advancementSetManager = AdvancementSetManager.getInstance();
    private final int columns = 10;
    private ProgressBar bar;
    private int barY;

    public AdvancementSetScreen(Screen parent, AdvancementSet set) {
        super(Component.literal(set.name));
        this.parent = parent;
        this.advancementSet = set;
    }

    @Override
    protected void init() {
        this.barY = 20 + this.font.lineHeight + 4;
        GridLayout grid = new GridLayout().spacing(4);
        GridLayout.RowHelper rows = grid.createRowHelper(columns);
        grid.defaultCellSetting().alignHorizontallyCenter();

        for (String advancementIdentifier : this.advancementSet.advancements) {
            DisplayInfo info = advancementSetManager.getAdvancementByID(Identifier.parse(advancementIdentifier));
            if (info == null) continue;

            rows.addChild(new AdvancementIconWidget(0, 0, info, advancementSetManager.hasAdvancement(Identifier.parse(advancementIdentifier))));
        }
        grid.arrangeElements();

        this.advancementLayout = new ScrollableLayout(this.minecraft, grid, this.height - 45);
        FrameLayout.centerInRectangle(this.advancementLayout, 0, 0, this.width, this.height);
        this.advancementLayout.arrangeElements();;
        this.advancementLayout.visitWidgets(this::addRenderableWidget);

        this.bar = new ProgressBar(
                (this.width - 200) / 2, this.barY, 200, 12, advancementSetManager.getCompletedAdvancementsCount(advancementSet), advancementSet.advancements.length
        );
        this.addRenderableWidget(this.bar);

        this.repositionElements();
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float partialTick) {
        super.extractRenderState(graphics, mouseX, mouseY, partialTick);
        graphics.centeredText(this.font, this.title, this.width / 2, 20, 0xFFFFFFFF);
    }

    @Override
    protected void repositionElements() {
        this.bar.setPosition((this.width - 200) / 2, this.barY);

        if (this.advancementLayout != null) {
            this.advancementLayout.setMaxHeight((this.height - 45) - (this.barY + 20) - 10);
            this.advancementLayout.arrangeElements();
            FrameLayout.centerInRectangle(this.advancementLayout, 0, 0, this.width, this.height);
        }
    }

    @Override
    public void onClose() {
        Minecraft.getInstance().setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() {
        return false;
    }
}
