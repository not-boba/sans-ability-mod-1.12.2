package com.sansmod.network;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

import net.minecraft.entity.EntityLiving;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayer;
import net.minecraft.potion.Potion;
import net.minecraft.potion.PotionEffect;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.fml.common.eventhandler.SubscribeEvent;

/**
 * The pull action briefly disables mob AI / slows player targets.
 * Any damage immediately breaks the stun; otherwise it expires after 30 ticks.
 */
public class TelekinesisStunHandler {
    private static final Map<UUID, Integer> STUNNED = new HashMap<>();

    public static void stun(EntityLivingBase entity, int ticks) {
        STUNNED.put(entity.getUniqueID(), ticks);
        if (entity instanceof EntityLiving) {
            ((EntityLiving) entity).setNoAI(true);
        } else if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            Potion slowness = Potion.getPotionFromResourceLocation("slowness");
            Potion weakness = Potion.getPotionFromResourceLocation("weakness");
            if (slowness != null) player.addPotionEffect(new PotionEffect(slowness, ticks, 10, false, false));
            if (weakness != null) player.addPotionEffect(new PotionEffect(weakness, ticks, 10, false, false));
        }
    }

    @SubscribeEvent
    public void onLivingUpdate(LivingEvent.LivingUpdateEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        Integer ticks = STUNNED.get(entity.getUniqueID());
        if (ticks == null) return;

        if (ticks <= 1 || !entity.isEntityAlive()) {
            release(entity);
            return;
        }

        STUNNED.put(entity.getUniqueID(), ticks - 1);
        if (entity instanceof EntityLiving) {
            entity.motionX = 0.0D;
            entity.motionY = 0.0D;
            entity.motionZ = 0.0D;
        }
    }

    @SubscribeEvent
    public void onLivingHurt(LivingHurtEvent event) {
        EntityLivingBase entity = event.getEntityLiving();
        if (STUNNED.containsKey(entity.getUniqueID())) {
            release(entity);
        }
    }

    private static void release(EntityLivingBase entity) {
        STUNNED.remove(entity.getUniqueID());
        if (entity instanceof EntityLiving) {
            ((EntityLiving) entity).setNoAI(false);
        } else if (entity instanceof EntityPlayer) {
            EntityPlayer player = (EntityPlayer) entity;
            Potion slowness = Potion.getPotionFromResourceLocation("slowness");
            Potion weakness = Potion.getPotionFromResourceLocation("weakness");
            if (slowness != null) player.removePotionEffect(slowness);
            if (weakness != null) player.removePotionEffect(weakness);
        }
    }
}
