package dev.dsmnh.horizon.chat.client.avatar;

import dev.dsmnh.horizon.chat.config.Config;

/** 聊天头像 UI 总开关：只有用户未关闭且检测到可用 HorizonSkin 时才开启。 */
public final class AvatarRuntime {
    private static volatile boolean initialized;

    private AvatarRuntime() {}

    public static synchronized void init() {
        if (initialized) return;
        initialized = true;
        NecroTempusCompat.init();
        // 主动探测仅用于早期记录诊断；未就绪不会锁定，后续绘制时会再次探测。
        SkinAvatarBridge.isAvailable();
    }

    public static boolean chatAvatarsEnabled() { return Config.avatarsEnabled && SkinAvatarBridge.isAvailable(); }

    public static boolean overrideNecroTempus() { return Config.avatarsOverrideNecroTempus; }

    public static boolean chatAvatarsActive() { return chatAvatarsEnabled() && NecroTempusCompat.oursShouldDraw(); }

    public static boolean tabAvatarsActive() { return chatAvatarsEnabled() && NecroTempusCompat.tabOursShouldDraw(); }

    public static void tick() { NecroTempusCompat.tick(); }
}
