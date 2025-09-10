package com.qqqwwlogin.qqqwwloginmod.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import com.qqqwwlogin.qqqwwloginmod.ServerKeyManager; // <-- 新增 import
import net.minecraft.network.chat.Component; // <-- 新增 import

public record PacketSendKeyToServer(String key) implements CustomPacketPayload {

    // 新增：定义数据包的编解码器
    public static final StreamCodec<FriendlyByteBuf, PacketSendKeyToServer> STREAM_CODEC =
            CustomPacketPayload.codec(PacketSendKeyToServer::write, PacketSendKeyToServer::new);

    // 构造函数，用于从缓冲区“解码”
    private PacketSendKeyToServer(FriendlyByteBuf buf) {
        this(buf.readUtf());
    }

    // write 方法，用于“编码”到缓冲区
    private void write(FriendlyByteBuf buf) {
        buf.writeUtf(this.key);
    }

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return PacketHandler.SEND_KEY_TO_SERVER_TYPE;
    }

    public static void handle(final PacketSendKeyToServer data, final IPayloadContext context) {
        context.enqueueWork(() -> {
            if (context.player() instanceof ServerPlayer player) {
                // 调用我们的验证方法
                boolean isVerified = ServerKeyManager.verifyPlayer(player, data.key());

                if (!isVerified) {
                    // 如果验证失败，踢出玩家
                    Component kickMessage = Component.literal("密钥错误，请检查配置文件密钥或联系管理重置。");
                    player.connection.disconnect(kickMessage);
                }
            }
        });
    }
}