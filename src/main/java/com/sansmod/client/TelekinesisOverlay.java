package com.sansmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TelekinesisOverlay extends Gui {

    // Actual file: assets/sansmod/textures/items/gui/telecinesis.png
    private static final ResourceLocation TELEKINESIS_ICON =
            new ResourceLocation("sansmod", "textures/items/gui/telecinesis.png");

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || KeyInputHandler.telekinesisTarget == null) {
            return;
        }

        mc.getTextureManager().bindTexture(TELEKINESIS_ICON);
        GlStateManagerHelper.resetColor();
        drawModalRectWithCustomSizedTexture(10, 10, 0, 0, 32, 32, 256, 256);
    }

    /**
     * Keep the overlay white even if another GUI renderer changed the GL color.
     */
    private static class GlStateManagerHelper {
        private static void resetColor() {
            net.minecraft.client.renderer.GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        }
    }
}
