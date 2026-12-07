package dev.limegradient.achievementsets.ui;

import dev.limegradient.achievementsets.AdvancementSet;
import dev.limegradient.achievementsets.AdvancementSetManager;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.ScrollableLayout;
import net.minecraft.client.gui.layouts.FrameLayout;
import net.minecraft.client.gui.layouts.LinearLayout;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.ItemStack;

import java.util.List;

public class AdvancementSetsScreen extends Screen {
    private final Screen parent;
    private LinearLayout layout;
    private ScrollableLayout scrollLayout;
    private ProgressBar bar;
    private int barY;
    private AdvancementSetManager advancementSetManager = AdvancementSetManager.getInstance();

    public AdvancementSetsScreen(Screen parent) {
        super(Component.literal("Advancement Sets"));
        this.parent = parent;
    }

    @Override
    protected void init() {
        this.barY = 20 + this.font.lineHeight + 4;
        this.layout = LinearLayout.vertical().spacing(8);
        this.layout.defaultCellSetting().alignHorizontallyCenter();

        List<AdvancementSet> sets = AdvancementSetManager.getInstance().allSets;
        for (AdvancementSet set : sets) {
            layout.addChild(new AdvancementSetButton(
                    0,
                    0,
                    new ItemStack(BuiltInRegistries.ITEM.getValue(Identifier.parse(set.icon))),
                    Component.literal(set.name),
                    button -> {
                        Minecraft.getInstance().setScreenAndShow(new AdvancementSetScreen(Minecraft.getInstance().gui.screen(), set));
                    }
            ));
        }

        this.layout.arrangeElements();
        this.scrollLayout = new ScrollableLayout(this.minecraft, this.layout, this.height - 80);
        FrameLayout.centerInRectangle(this.scrollLayout, 0, 0, this.width, this.height);
        this.scrollLayout.visitWidgets(this::addRenderableWidget);

        this.bar = new ProgressBar(
                (this.width - 200) / 2, this.barY, 200, 12, advancementSetManager.getCompletedSetsCount(advancementSetManager.allSets), advancementSetManager.allSets.size()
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

        if (this.scrollLayout != null) {
            this.scrollLayout.setMaxHeight((this.height - 60) - (this.barY + 20) - 10);
            this.scrollLayout.arrangeElements();
            FrameLayout.centerInRectangle(this.scrollLayout, 0, 0, this.width, this.height);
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
