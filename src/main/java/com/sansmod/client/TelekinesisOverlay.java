package com.sansmod.client;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Gui;
import net.minecraft.client.renderer.GlStateManager;
import net.minecraft.util.ResourceLocation;
import net.minecraftforge.client.event.RenderGameOverlayEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

public class TelekinesisOverlay extends Gui {
    private static final ResourceLocation TELEKINESIS_ICON =
            new ResourceLocation("sansmod", "textures/items/gui/telecinesis.png");

    @SubscribeEvent
    public void onRenderOverlay(RenderGameOverlayEvent.Post event) {
        if (event.getType() != RenderGameOverlayEvent.ElementType.ALL) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.gameSettings.hideGUI) return;

        // Small icon beside the hotbar; sample the complete 256x256 source texture.
        int x = (mc.displayWidth / 2); // replaced below using scaled GUI resolution
        net.minecraft.client.gui.ScaledResolution resolution =
                new net.minecraft.client.gui.ScaledResolution(mc);
        int scaledWidth = resolution.getScaledWidth();
        int scaledHeight = resolution.getScaledHeight();
        int hotbarLeft = scaledWidth / 2 - 91;
        int iconSize = 16;
        int iconX = hotbarLeft - iconSize - 5;
        int iconY = scaledHeight - 22;

        mc.getTextureManager().bindTexture(TELEKINESIS_ICON);
        GlStateManager.color(1.0F, 1.0F, 1.0F, 1.0F);
        drawModalRectWithCustomSizedTexture(iconX, iconY, 0, 0,
                iconSize, iconSize, 256, 256);
    }
}
