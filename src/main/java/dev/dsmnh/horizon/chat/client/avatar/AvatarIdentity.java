package dev.dsmnh.horizon.chat.client.avatar;

import java.util.UUID;

/** 聊天界面使用的玩家身份；仅保存名字与 UUID，不涉及皮肤查询。 */
public final class AvatarIdentity {
    public final UUID uuid;
    public final String name;

    public AvatarIdentity(UUID uuid, String name) { this.uuid = uuid; this.name = name; }

    public String cacheKey() {
        if (uuid != null) return uuid.toString();
        return "name:" + (name == null ? "" : name.toLowerCase(java.util.Locale.ROOT));
    }
}
