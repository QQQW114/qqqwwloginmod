package com.qqqwwlogin.qqqwwloginmod.command;

import com.mojang.authlib.GameProfile;
import com.mojang.brigadier.CommandDispatcher;
import com.mojang.brigadier.exceptions.CommandSyntaxException;
import com.qqqwwlogin.qqqwwloginmod.ServerKeyManager;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.GameProfileArgument;
import net.minecraft.network.chat.Component;

import java.util.Collection;
import java.util.UUID;

public class ResetKeyCommand {

    public static void register(CommandDispatcher<CommandSourceStack> dispatcher) {
        dispatcher.register(
                Commands.literal("qqqwwlogin")
                        .then(
                                Commands.literal("resetid")
                                        .requires(source -> source.hasPermission(2))
                                        // 使用 GameProfileArgument 来获取玩家，它能处理在线/离线和大小写问题
                                        .then(Commands.argument("player", GameProfileArgument.gameProfile())
                                                .executes(context -> {
                                                    // 从上下文中获取查找到的玩家档案集合
                                                    // 即便只输入一个名字，它返回的也是一个集合
                                                    Collection<GameProfile> profiles = GameProfileArgument.getGameProfiles(context, "player");
                                                    CommandSourceStack source = context.getSource();

                                                    // 通常情况下，这个集合只会有一个元素
                                                    for (GameProfile profile : profiles) {
                                                        UUID playerUUID = profile.getId();
                                                        String playerName = profile.getName(); // 这是带有正确大小写的名字

                                                        boolean success = ServerKeyManager.resetPlayerKey(playerUUID);

                                                        if (success) {
                                                            source.sendSuccess(() -> Component.literal("成功重置玩家 " + playerName + " 的密钥。"), true);
                                                        } else {
                                                            source.sendFailure(Component.literal("玩家 " + playerName + " 没有密钥记录，无需重置。"));
                                                        }
                                                    }
                                                    // 返回成功找到的玩家数量
                                                    return profiles.size();
                                                })
                                        )
                        )
        );
    }
}
