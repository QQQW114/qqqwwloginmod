package com.qqqwwlogin.qqqwwloginmod;

import net.neoforged.neoforge.common.ModConfigSpec;

// 这个类专门用来定义我们的配置文件里有哪些选项
public class Config {
    public static final ModConfigSpec.Builder BUILDER = new ModConfigSpec.Builder();
    public static final ModConfigSpec SPEC;

    // 定义一个配置项：secretKey，它是一个字符串
    public static final ModConfigSpec.ConfigValue<String> SECRET_KEY;

    static {
        // 这里开始构建配置
        BUILDER.push("Client Settings"); // 创建一个分类，叫 "Client Settings"

        // 定义我们的密钥
        // .comment() 是注释，会写在配置文件里
        // .define() 是定义配置项，第一个参数是名字 "secretKey"，第二个是默认值 "" (空字符串)
        SECRET_KEY = BUILDER.comment("Your unique secret key. DO NOT SHARE IT. It will be generated automatically if empty.")
                .define("secretKey", "");

        BUILDER.pop(); // 分类结束
        SPEC = BUILDER.build(); // 完成构建
    }
}
