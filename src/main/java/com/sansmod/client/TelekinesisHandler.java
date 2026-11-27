package com.sansmod.client;

import com.sansmod.network.PacketHandler;
import com.sansmod.network.PacketTelekinesis;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * Sends telekinesis input to the server for the target selected with C.
 * W pushes the target away; S pulls it toward the player.
 */
public class TelekinesisHandler {

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null || mc.isGamePaused()) {
            return;
        }

        EntityLivingBase target = KeyInputHandler.telekinesisTarget;
        if (target == null) {
            return;
        }

        if (target.world != mc.world || !target.isEntityAlive()
                || mc.player.getDistanceSq(target) > 900.0D) {
            KeyInputHandler.telekinesisTarget = null;
            return;
        }

        // These are the controls already shown to the player in KeyInputHandler.
        if (Keyboard.isKeyDown(Keyboard.KEY_W)) {
            PacketHandler.INSTANCE.sendToServer(
                    new PacketTelekinesis(target.getEntityId(), true));
        } else if (Keyboard.isKeyDown(Keyboard.KEY_S)) {
            PacketHandler.INSTANCE.sendToServer(
                    new PacketTelekinesis(target.getEntityId(), false));
        }
    }
}
