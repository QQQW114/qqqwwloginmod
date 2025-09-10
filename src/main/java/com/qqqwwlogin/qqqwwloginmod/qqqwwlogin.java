package com.qqqwwlogin.qqqwwloginmod;

import com.mojang.logging.LogUtils;
import com.qqqwwlogin.qqqwwloginmod.network.PacketHandler;
import com.qqqwwlogin.qqqwwloginmod.network.PacketSendKeyToServer; // <-- 新增 import
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent; // <-- 新增 import
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.event.ClientPlayerNetworkEvent; // <-- 新增 import
import net.neoforged.neoforge.common.NeoForge; // <-- 新增 import
import net.neoforged.neoforge.network.PacketDistributor; // <-- 新增 import
import org.slf4j.Logger;
import net.neoforged.fml.event.lifecycle.FMLDedicatedServerSetupEvent;
import com.qqqwwlogin.qqqwwloginmod.command.ResetKeyCommand; // <-- 新增 import
import net.neoforged.neoforge.event.RegisterCommandsEvent; // <-- 新增 import

import java.util.UUID;

@Mod(qqqwwlogin.MODID)
public class qqqwwlogin {
    public static final String MODID = "qqqwwlogin";
    public static final Logger LOGGER = LogUtils.getLogger(); // <-- 将 private static final 改为 public static final

    public qqqwwlogin(IEventBus modEventBus, ModContainer container) {
        container.registerConfig(ModConfig.Type.CLIENT, Config.SPEC, "qqqwwlogin-client.toml");
        modEventBus.addListener(this::clientSetup);
        modEventBus.addListener(PacketHandler::register);

        // 注册 Forge 的事件总线，我们需要用它来监听玩家登录事件
        NeoForge.EVENT_BUS.register(this);
        // 监听服务器启动事件
        modEventBus.addListener(this::serverSetup);
    }
    @SubscribeEvent
    public void onRegisterCommands(RegisterCommandsEvent event) {
        // 调用我们指令类的注册方法
        ResetKeyCommand.register(event.getDispatcher());
    }
    private void serverSetup(final FMLDedicatedServerSetupEvent event) {
        qqqwwlogin.LOGGER.info("Server setup, loading player keys...");
        ServerKeyManager.loadKeys();
    }

    private void clientSetup(final FMLClientSetupEvent event) {
        LOGGER.info("QqqwwLogin Client Setup Started.");
        String key = Config.SECRET_KEY.get();
        if (key == null || key.isEmpty()) {
            String newKey = UUID.randomUUID().toString();
            Config.SECRET_KEY.set(newKey);
            // 保存一下配置，确保新生成的 key 立刻写入文件
            Config.SPEC.save();
            LOGGER.info("No secret key found. Generated a new one.");
        } else {
            LOGGER.info("Secret key loaded successfully.");
        }
    }

    // ==================== 新增方法 开始 ====================
    /**
     * 这个方法会在客户端玩家登录服务器时被调用
     */
    @SubscribeEvent
    public void onPlayerLogin(ClientPlayerNetworkEvent.LoggingIn event) {
        // 从配置文件中获取我们的密钥
        String key = Config.SECRET_KEY.get();

        if (key != null && !key.isEmpty()) {
            LOGGER.info("Player logging in, sending secret key to server...");
            // 创建一个数据包，把密钥放进去
            PacketSendKeyToServer packet = new PacketSendKeyToServer(key);
            // 发送数据包到服务器
            PacketDistributor.sendToServer(packet);
        } else {
            // 这种情况理论上不应该发生，因为我们在 clientSetup 时已经生成了
            LOGGER.error("Secret key is empty! Cannot send to server.");
        }
    }
    // ==================== 新增方法 结束 ====================
}
