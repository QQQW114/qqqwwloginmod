package com.qqqwwlogin.qqqwwloginmod.network;

import com.qqqwwlogin.qqqwwloginmod.qqqwwlogin;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public class PacketHandler {

    // 1. 定义数据包的 ID (ResourceLocation 的创建方式也变了)
    private static final ResourceLocation SEND_KEY_ID = ResourceLocation.fromNamespaceAndPath(qqqwwlogin.MODID, "send_key_to_server");

    // 2. 定义数据包的“类型”，这是新 API 的核心。它包含了ID和编解码器(StreamCodec)
    public static final CustomPacketPayload.Type<PacketSendKeyToServer> SEND_KEY_TO_SERVER_TYPE = new CustomPacketPayload.Type<>(SEND_KEY_ID);

    public static void register(final RegisterPayloadHandlersEvent event) {
        final PayloadRegistrar registrar = event.registrar(qqqwwlogin.MODID);

        // 3. 注册我们的数据包处理器
        // registrar.c2s() 已经不存在了，现在使用 playToServer
        registrar.playToServer(
                SEND_KEY_TO_SERVER_TYPE, // 数据包的类型
                // 这是数据包的编解码器，定义了如何读写数据
                PacketSendKeyToServer.STREAM_CODEC,
                // 处理方法
                PacketSendKeyToServer::handle
        );
    }
}
