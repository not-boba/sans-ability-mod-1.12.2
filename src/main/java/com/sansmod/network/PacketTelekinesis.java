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

    public PacketTelekinesis() {}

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
            if (player == null) return null;

            player.getServerWorld().addScheduledTask(() -> {
                Entity entity = player.getServerWorld().getEntityByID(message.targetId);
                if (!(entity instanceof EntityLivingBase) || !entity.isEntityAlive()
                        || player.getDistanceSq(entity) > 225.0D) {
                    return;
                }

                EntityLivingBase target = (EntityLivingBase) entity;
                Vec3d direction = new Vec3d(
                        target.posX - player.posX, 0.0D, target.posZ - player.posZ);

                if (direction.lengthSquared() < 1.0E-6D) {
                    Vec3d look = player.getLookVec();
                    direction = new Vec3d(look.x, 0.0D, look.z);
                }
                if (direction.lengthSquared() < 1.0E-6D) return;
                direction = direction.normalize();

                // Small, single impulse. No repeated packets and no large upward launch.
                if (message.push) {
                    target.motionX += direction.x * 0.38D;
                    target.motionZ += direction.z * 0.38D;
                    target.motionY += 0.06D;
                } else {
                    target.motionX -= direction.x * 0.28D;
                    target.motionZ -= direction.z * 0.28D;
                    target.motionY += 0.04D;
                    TelekinesisStunHandler.stun(target, 30);
                }

                target.velocityChanged = true;
                target.isAirBorne = true;
                SPacketEntityVelocity velocity = new SPacketEntityVelocity(target);
                player.getServerWorld().getMinecraftServer().getPlayerList()
                        .sendToAllTrackingEntity(target, velocity);
                player.connection.sendPacket(velocity);
            });
            return null;
        }
    }
}
