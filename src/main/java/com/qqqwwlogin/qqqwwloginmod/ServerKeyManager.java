package com.qqqwwlogin.qqqwwloginmod;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import net.minecraft.server.level.ServerPlayer;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class ServerKeyManager {

    // 使用 GSON 库来处理 JSON
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    // 定义 JSON 文件的路径，它会生成在服务器根目录下的 config 文件夹里
    private static final Path CONFIG_PATH = Paths.get("config", qqqwwlogin.MODID + "-keys.json");
    // 使用一个 Map 来在内存中存储 UUID -> Key 的对应关系
    private static Map<String, String> playerKeys = new HashMap<>();

    // 加载文件数据到内存
    public static void loadKeys() {
        try {
            if (Files.exists(CONFIG_PATH)) {
                FileReader reader = new FileReader(CONFIG_PATH.toFile());
                Type type = new TypeToken<HashMap<String, String>>() {}.getType();
                playerKeys = GSON.fromJson(reader, type);
                reader.close();
                if (playerKeys == null) {
                    playerKeys = new HashMap<>();
                }
                qqqwwlogin.LOGGER.info("Successfully loaded {} player keys.", playerKeys.size());
            } else {
                qqqwwlogin.LOGGER.info("Key file not found, a new one will be created.");
                playerKeys = new HashMap<>();
            }
        } catch (IOException e) {
            qqqwwlogin.LOGGER.error("Failed to load player keys", e);
            playerKeys = new HashMap<>();
        }
    }

    // 保存内存数据到文件
    private static void saveKeys() {
        try (FileWriter writer = new FileWriter(CONFIG_PATH.toFile())) {
            GSON.toJson(playerKeys, writer);
        } catch (IOException e) {
            qqqwwlogin.LOGGER.error("Failed to save player keys", e);
        }
    }

    // 核心验证逻辑
    public static boolean verifyPlayer(ServerPlayer player, String receivedKey) {
        UUID playerUUID = player.getUUID();
        String uuidString = playerUUID.toString();

        // 检查 Map 中是否已有该玩家的记录
        if (playerKeys.containsKey(uuidString)) {
            // 老玩家
            String storedKey = playerKeys.get(uuidString);
            if (storedKey.equals(receivedKey)) {
                // 密钥匹配
                qqqwwlogin.LOGGER.info("Player {} ({}) successfully authenticated.", player.getName().getString(), uuidString);
                return true;
            } else {
                // 密钥不匹配
                qqqwwlogin.LOGGER.warn("Player {} ({}) failed authentication. Received key: {}, Expected key: {}",
                        player.getName().getString(), uuidString, receivedKey, storedKey);
                return false;
            }
        } else {
            // 新玩家
            playerKeys.put(uuidString, receivedKey);
            saveKeys(); // 保存新玩家的数据
            qqqwwlogin.LOGGER.info("New player {} ({}) registered with a new key.", player.getName().getString(), uuidString);
            return true;
        }
    }
    /**
     * 根据玩家UUID重置（删除）密钥记录
     * @param playerUUID 要重置的玩家的UUID
     * @return 如果找到了并成功删除了密钥，则返回 true；否则返回 false。
     */
    public static boolean resetPlayerKey(UUID playerUUID) {
        String uuidString = playerUUID.toString();
        if (playerKeys.containsKey(uuidString)) {
            playerKeys.remove(uuidString);
            saveKeys(); // 立即保存更改
            qqqwwlogin.LOGGER.info("Reset key for player UUID: {}", uuidString);
            return true;
        }
        return false; // Map中没有这个玩家的记录
    }
}
