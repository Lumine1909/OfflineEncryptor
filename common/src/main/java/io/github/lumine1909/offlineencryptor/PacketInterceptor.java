package io.github.lumine1909.offlineencryptor;

import io.netty.channel.Channel;
import io.netty.channel.ChannelDuplexHandler;
import io.netty.channel.ChannelHandlerContext;

import static io.github.lumine1909.offlineencryptor.Constants.PROTOCOL_1_20_5;
import static io.github.lumine1909.offlineencryptor.Constants.PROTOCOL_26_2;

public abstract class PacketInterceptor<C2SHello> extends ChannelDuplexHandler {

    protected final Channel channel;
    protected final NetworkHandler<C2SHello> handler;

    private C2SHello pendingHello;
    protected boolean enabled = true;
    protected String username = null;
    protected int protocolVersion = -1;

    protected PacketInterceptor(Channel channel, NetworkHandler<C2SHello> handler) {
        this.channel = channel;
        this.handler = handler;
    }

    protected boolean validate(int protocolVersion) {
        if (protocolVersion < PROTOCOL_1_20_5) {
            disable(protocolVersion);
            return false;
        }
        return true;
    }

    protected boolean validate(int protocolVersion, boolean hasEncryption) {
        if (!validate(protocolVersion)) {
            return false;
        }
        if (hasEncryption) {
            disable(protocolVersion);
            return false;
        }
        return true;
    }

    private void disable(int protocolVersion) {
        if (protocolVersion < PROTOCOL_26_2) {
            handler.uninject(channel);
        }
        enabled = false;
    }

    protected void startLogin(String username, C2SHello hello) {
        this.username = username;
        this.pendingHello = hello;
    }

    protected void continueLogin(ChannelHandlerContext ctx) {
        C2SHello hello = pendingHello;
        pendingHello = null;
        if (!channel.isActive()) {
            return;
        }
        if (hello == null) {
            // Throwing inside a scheduled task would only fail its future.
            ctx.fireExceptionCaught(new IllegalStateException("Missing pending login packet"));
            ctx.close();
            return;
        }
        ctx.fireChannelRead(hello);
    }

    public Channel getChannel() {
        return channel;
    }

    public void setProtocolVersion(int protocolVersion) {
        this.protocolVersion = protocolVersion;
    }
}