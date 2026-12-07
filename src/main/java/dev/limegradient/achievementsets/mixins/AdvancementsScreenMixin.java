package dev.limegradient.achievementsets.mixins;

import dev.limegradient.achievementsets.ui.AdvancementSetsScreen;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.advancements.AdvancementsScreen;
import net.minecraft.network.chat.CommonComponents;
import net.minecraft.network.chat.Component;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(AdvancementsScreen.class)
public abstract class AdvancementsScreenMixin extends Screen {
    @Unique
    private Button achievementsets$setsButton;

    protected AdvancementsScreenMixin(Component title) {
        super(title);
    }

    @Inject(method = "init", at = @At("TAIL"))
    private void advancementsets$addSetsScreenButton(CallbackInfo ci) {
        this.achievementsets$setsButton = Button.builder(Component.literal("Advancement Sets"), btn -> {
            Minecraft.getInstance().setScreenAndShow(new AdvancementSetsScreen(Minecraft.getInstance().gui.screen()));
        })
        .build();
        this.addRenderableWidget(this.achievementsets$setsButton);
        this.achievementsets$place();
    }

    @Inject(method = "repositionElements", at = @At("TAIL"))
    private void achievementsets$onReposition(CallbackInfo ci) {
        this.achievementsets$place();
    }

    @Unique
    private void achievementsets$place() {
        Button sets = this.achievementsets$setsButton;
        if (sets == null) return;

        Button done = null;
        for (GuiEventListener child : this.children()) {
            if (child instanceof Button b && b != sets
                    && b.getMessage().equals(CommonComponents.GUI_DONE)) {
                done = b;
                break;
            }
        }

        if (done != null) {
            sets.setWidth(done.getWidth());
            sets.setHeight(done.getHeight());
            sets.setPosition(done.getX(), done.getY() - done.getHeight() - 4);
        } else {
            sets.setWidth(200);
            sets.setPosition(this.width / 2 - 100, this.height - 52);
        }
    }
}
