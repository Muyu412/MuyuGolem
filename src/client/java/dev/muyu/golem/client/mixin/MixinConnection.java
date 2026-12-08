package dev.muyu.golem.client.mixin;

import dev.muyu.golem.client.MuyuGolemClient;
import dev.muyu.golem.client.core.event.events.PacketEvent;
import dev.muyu.golem.client.utils.PacketUtils;
import io.netty.channel.ChannelFutureListener;
import io.netty.channel.ChannelHandlerContext;

import net.minecraft.network.Connection;
import net.minecraft.network.protocol.Packet;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Connection.class)
public class MixinConnection {

    @Inject(method = "channelRead0(Lio/netty/channel/ChannelHandlerContext;Lnet/minecraft/network/protocol/Packet;)V", at = @At("HEAD"), cancellable = true)
    private void channelRead0(ChannelHandlerContext ctx, Packet<?> packet, CallbackInfo ci) {
        PacketEvent.Received packetEvent = new PacketEvent.Received(packet);

        MuyuGolemClient.EVENT_BUS.post(packetEvent);

        if (packetEvent.isCancelled()) {
            ci.cancel();
        }
    }

    // SEND Listener (Outbound)
    @Inject(method = "doSendPacket", at = @At("HEAD"), cancellable = true)
    private void onSendPacket(Packet<?> packet, @Nullable ChannelFutureListener listener, boolean flush, CallbackInfo ci) {
        // System.out.println("Sending: " + packet.getClass().getSimpleName());

        if (PacketUtils.ignoredPackets.remove(packet)) {
            return;
        }

        PacketEvent.Sent packetEvent = new PacketEvent.Sent(packet);
        MuyuGolemClient.EVENT_BUS.post(packetEvent);

        if (packetEvent.isCancelled()) {
            ci.cancel();
        }
    }
}