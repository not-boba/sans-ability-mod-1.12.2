package com.sansmod.network;

import io.netty.buffer.ByteBuf;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityLivingBase;
import net.minecraft.entity.player.EntityPlayerMP;
import net.minecraft.network.play.server.SPacketEntityVelocity;
import net.minecraft.util.math.Vec3d;
import net.minecraftforge.fml.common.network.simpleimpl.IMessage;
import net.minecraftforge.fml.common.network.simpleimpl.IMessageHandler;
import net.minecraftforge.fml.common.network.simpleimpl.MessageContext;

public class PacketTelekinesis implements IMessage {
    private int targetId;
    private boolean push;

    public PacketTelekinesis() {
    }

    public PacketTelekinesis(int targetId, boolean push) {
        this.targetId = targetId;
        this.push = push;
    }

    @Override
    public void fromBytes(ByteBuf buf) {
        targetId = buf.readInt();
        push = buf.readBoolean();
    }

    @Override
    public void toBytes(ByteBuf buf) {
        buf.writeInt(targetId);
        buf.writeBoolean(push);
    }

    public static class Handler implements IMessageHandler<PacketTelekinesis, IMessage> {
        @Override
        public IMessage onMessage(PacketTelekinesis message, MessageContext ctx) {
            final EntityPlayerMP player = ctx.getServerHandler().player;
            if (player == null) {
                return null;
            }

            player.getServerWorld().addScheduledTask(() -> {
                Entity target = player.getServerWorld().getEntityByID(message.targetId);

                // Only affect living entities in the same server world and within range.
                if (!(target instanceof EntityLivingBase)
                        || !target.isEntityAlive()
                        || player.getDistanceSq(target) > 900.0D) {
                    return;
                }

                // Direction from player to target.
                Vec3d direction = new Vec3d(
                        target.posX - player.posX,
                        0.0D,
                        target.posZ - player.posZ
                );

                if (direction.lengthSquared() < 1.0E-6D) {
                    direction = new Vec3d(player.getLookVec().x, 0.0D, player.getLookVec().z);
                }
                if (direction.lengthSquared() < 1.0E-6D) {
                    return;
                }

                direction = direction.normalize();

                if (message.push) {
                    // Strong one-shot push away from the caster.
                    target.motionX += direction.x * 1.05D;
                    target.motionZ += direction.z * 1.05D;
                    target.motionY += 0.28D;
                    target.velocityChanged = true;
                    target.isAirBorne = true;

                    SPacketEntityVelocity velocityPacket = new SPacketEntityVelocity(target);
                    player.getServerWorld().getMinecraftServer().getPlayerList()
                            .sendToAllNearExcept(player, target.posX, target.posY, target.posZ,
                                    64.0D, player.dimension, velocityPacket);
                    player.connection.sendPacket(velocityPacket);
                } else {
                    // Pull continuously for a short moment, then immobilize for 1.5 seconds.
                    TelekinesisStunHandler.startPull((EntityLivingBase) target, player, 10, 30);
                }
            });

            return null;
        }
    }
}
