package dev.dsmnh.horizon.chat.client.avatar;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/** 一条客户端聊天行对应的头像槽位（发送者及正文中 @ 提及的在线玩家）；只保存 UI 状态。 */
public final class AvatarBinding {
    public static final class Slot {
        final AvatarIdentity identity;
        final String prefixText;
        final int visibleOffset;
        private volatile String textureRevision;
        private volatile SkinAvatarResult.State state = SkinAvatarResult.State.UNAVAILABLE;
        boolean requested;

        Slot(AvatarIdentity identity, String prefixText) { this(identity, prefixText, 0); }
        Slot(AvatarIdentity identity, String prefixText, int visibleOffset) {
            this.identity = identity;
            this.prefixText = prefixText == null ? "" : prefixText;
            this.visibleOffset = visibleOffset;
        }

        void apply(SkinAvatarResult result) {
            if (result == null) return;
            state = result.state;
            textureRevision = result.state == SkinAvatarResult.State.FOUND ? result.revision : null;
        }

        public String textureRevision() { return textureRevision; }
        public SkinAvatarResult.State state() { return state; }
        public String prefixText() { return prefixText; }
    }

    private final List<Slot> slots;
    AvatarBinding(List<Slot> slots) { this.slots = Collections.unmodifiableList(new ArrayList<Slot>(slots)); }
    public List<Slot> slots() { return slots; }
}
