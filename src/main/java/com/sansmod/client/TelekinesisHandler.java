package com.sansmod.client;

import com.sansmod.network.PacketHandler;
import com.sansmod.network.PacketTelekinesis;
import net.minecraft.client.Minecraft;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.scoreboard.ScorePlayerTeam;
import net.minecraft.util.text.TextFormatting;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;
import net.minecraftforge.fml.common.gameevent.TickEvent;
import org.lwjgl.input.Keyboard;

/**
 * One-shot telekinesis controls:
 * C locks a target, W pushes once, S pulls/stuns once.
 */
public class TelekinesisHandler {
    private boolean wasWDown;
    private boolean wasSDown;
    private EntityLivingBase glowingTarget;

    @SubscribeEvent
    public void onClientTick(TickEvent.ClientTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;

        Minecraft mc = Minecraft.getMinecraft();
        if (mc.player == null || mc.world == null) {
            clearGlow(mc);
            return;
        }

        EntityLivingBase target = KeyInputHandler.telekinesisTarget;
        if (target == null || target.world != mc.world || !target.isEntityAlive()
                || mc.player.getDistanceSq(target) > 900.0D) {
            KeyInputHandler.telekinesisTarget = null;
            clearGlow(mc);
            wasWDown = Keyboard.isKeyDown(Keyboard.KEY_W);
            wasSDown = Keyboard.isKeyDown(Keyboard.KEY_S);
            return;
        }

        setBlueGlow(mc, target);

        boolean wDown = Keyboard.isKeyDown(Keyboard.KEY_W);
        boolean sDown = Keyboard.isKeyDown(Keyboard.KEY_S);
        boolean wPressed = wDown && !wasWDown;
        boolean sPressed = sDown && !wasSDown;
        wasWDown = wDown;
        wasSDown = sDown;

        // Exactly one impulse per key press. Release the lock immediately afterwards.
        if (wPressed) {
            PacketHandler.INSTANCE.sendToServer(new PacketTelekinesis(target.getEntityId(), true));
            KeyInputHandler.telekinesisTarget = null;
            clearGlow(mc);
        } else if (sPressed) {
            PacketHandler.INSTANCE.sendToServer(new PacketTelekinesis(target.getEntityId(), false));
            KeyInputHandler.telekinesisTarget = null;
            clearGlow(mc);
        }
    }

    private void setBlueGlow(Minecraft mc, EntityLivingBase target) {
        if (glowingTarget != target) clearGlow(mc);
        glowingTarget = target;
        target.setGlowing(true);

        // A client-only scoreboard team colors the outline blue for the controller.
        String teamName = "sansmod_telekinesis";
        ScorePlayerTeam team = mc.world.getScoreboard().getTeam(teamName);
        if (team == null) team = mc.world.getScoreboard().createTeam(teamName);
        team.setColor(TextFormatting.BLUE);
        mc.world.getScoreboard().addPlayerToTeam(target.getCachedUniqueIdString(), teamName);
    }

    private void clearGlow(Minecraft mc) {
        if (glowingTarget != null) {
            glowingTarget.setGlowing(false);
            if (mc.world != null) {
                ScorePlayerTeam team = mc.world.getScoreboard().getTeam("sansmod_telekinesis");
                if (team != null) {
                    mc.world.getScoreboard().removePlayerFromTeam(
                            glowingTarget.getCachedUniqueIdString(), team);
                }
            }
            glowingTarget = null;
        }
    }
}
