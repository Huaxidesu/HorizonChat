package dev.dsmnh.horizon.chat.config;

import java.io.File;
import java.io.FileInputStream;
import java.io.InputStreamReader;
import java.io.Reader;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

/** 只读导入旧 SkinCache/config.json 的 chatAvatars 偏好；Chat 不读取皮肤缓存或查询配置。 */
final class LegacyAvatarPreferences {
    final boolean enabled; final boolean overrideNecroTempus;
    LegacyAvatarPreferences(boolean enabled, boolean overrideNecroTempus) { this.enabled = enabled; this.overrideNecroTempus = overrideNecroTempus; }

    static LegacyAvatarPreferences defaults() { return new LegacyAvatarPreferences(Config.AVATARS_ENABLED_DEFAULT, Config.AVATARS_OVERRIDE_DEFAULT); }

    static LegacyAvatarPreferences load(File chatConfigDirectory) {
        if (chatConfigDirectory == null) return defaults();
        File legacyFile = new File(chatConfigDirectory, "../../SkinCache/config.json");
        if (!legacyFile.isFile()) return defaults();
        Reader reader = null;
        try {
            reader = new InputStreamReader(new FileInputStream(legacyFile), "UTF-8");
            JsonElement root = new JsonParser().parse(reader);
            if (root == null || !root.isJsonObject()) return defaults();
            JsonElement section = root.getAsJsonObject().get("chatAvatars");
            if (section == null || !section.isJsonObject()) return defaults();
            JsonObject object = section.getAsJsonObject();
            boolean enabled = readBoolean(object, "enabled", Config.AVATARS_ENABLED_DEFAULT);
            boolean override = readBoolean(object, "overrideNecroTempus", Config.AVATARS_OVERRIDE_DEFAULT);
            return new LegacyAvatarPreferences(enabled, override);
        } catch (Throwable unreadableLegacy) {
            return defaults();
        } finally { if (reader != null) try { reader.close(); } catch (Throwable ignored) {} }
    }

    private static boolean readBoolean(JsonObject object, String key, boolean fallback) {
        try {
            JsonElement value = object.get(key);
            return value != null && value.isJsonPrimitive() ? value.getAsBoolean() : fallback;
        } catch (Throwable ignored) { return fallback; }
    }
}
