package dev.dsmnh.horizon.chat.client.avatar;

import static org.junit.Assert.*;
import java.util.UUID;
import java.util.concurrent.TimeUnit;
import org.junit.After;
import org.junit.Test;

public class AvatarFeatureBoundaryTest {
    @After public void cleanup() { SkinAvatarBridge.resetForTests(); }
    @Test public void missingSkinClosesFeatureAndNeverSendsRequests() throws Exception {
        SkinAvatarBridge.resetForTests(); assertFalse(SkinAvatarBridge.isAvailable());
        SkinAvatarResult result = SkinAvatarBridge.resolve(UUID.fromString("11111111-2222-3333-4444-555555555555"), "Player").get(1, TimeUnit.SECONDS);
        assertEquals(SkinAvatarResult.State.UNAVAILABLE, result.state); assertNull(result.revision); assertNull(result.pixels);
        assertEquals(SkinAvatarResult.State.UNAVAILABLE, SkinAvatarBridge.peek(null, "Player").state);
    }
    @Test public void foundRejectsIncompleteProjection() {
        assertEquals(SkinAvatarResult.State.UNAVAILABLE, SkinAvatarResult.found("r", new int[63]).state);
        assertEquals(SkinAvatarResult.State.UNAVAILABLE, SkinAvatarResult.found("", new int[64]).state);
    }
}
