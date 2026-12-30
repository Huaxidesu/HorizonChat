package dev.dsmnh.horizon.chat.client.avatar;

/** Skin 头像接口在 Chat 内部的不可变视图。 */
final class SkinAvatarResult {
    enum State { FOUND, MISSING, UNAVAILABLE }
    static final SkinAvatarResult UNAVAILABLE = new SkinAvatarResult(State.UNAVAILABLE, null, null);
    static final SkinAvatarResult MISSING = new SkinAvatarResult(State.MISSING, null, null);
    final State state; final String revision; final int[] pixels;

    private SkinAvatarResult(State state, String revision, int[] pixels) {
        this.state = state; this.revision = revision; this.pixels = pixels;
    }

    static SkinAvatarResult found(String revision, int[] pixels) {
        if (revision == null || revision.isEmpty() || pixels == null || pixels.length != 64) return UNAVAILABLE;
        return new SkinAvatarResult(State.FOUND, revision, pixels);
    }
}
