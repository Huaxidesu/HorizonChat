package dev.dsmnh.horizon.chat.client.avatar;

import java.lang.reflect.Field;
import java.lang.reflect.Method;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.BiConsumer;

import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

/**
 * HorizonChat 对可选 HorizonSkin 头像 API 的唯一反射入口。
 *
 * <p>未安装、旧版、尚未就绪或调用异常均失败关闭；Chat 内没有自己的皮肤解析或下载后备。
 */
public final class SkinAvatarBridge {
    private static final Logger LOG = LogManager.getLogger("HorizonChat");
    private static final String API_CLASS = "dev.dsmnh.horizon.skin.avatar.AvatarApi";
    private static final int EXPECTED_API_VERSION = 1;
    private static volatile Binding binding;
    private static volatile boolean incompatible;
    private static volatile boolean absentLogged;
    private static volatile boolean readyLogged;
    private static volatile boolean failureLogged;

    private SkinAvatarBridge() {}

    private static final class Binding {
        final Method ready, peek, resolve, resultState, resultFace, faceRevision, facePixels;
        Binding(Method ready, Method peek, Method resolve, Method resultState, Method resultFace, Method faceRevision, Method facePixels) {
            this.ready = ready; this.peek = peek; this.resolve = resolve;
            this.resultState = resultState; this.resultFace = resultFace; this.faceRevision = faceRevision; this.facePixels = facePixels;
        }
    }

    private static synchronized Binding binding() {
        Binding current = binding;
        if (current != null) return current;
        if (incompatible) return null;
        try {
            Class<?> api = Class.forName(API_CLASS, true, SkinAvatarBridge.class.getClassLoader());
            Field versionField = api.getField("API_VERSION");
            int version = versionField.getInt(null);
            if (version != EXPECTED_API_VERSION) { failIncompatible("API_VERSION=" + version); return null; }
            Method ready = api.getMethod("isReady");
            Method peek = api.getMethod("peek", UUID.class, String.class);
            Method resolve = api.getMethod("resolve", UUID.class, String.class);
            Class<?> resultType = Class.forName("dev.dsmnh.horizon.skin.avatar.AvatarResult", false, api.getClassLoader());
            Class<?> faceType = Class.forName("dev.dsmnh.horizon.skin.avatar.AvatarFace", false, api.getClassLoader());
            Binding created = new Binding(ready, peek, resolve, resultType.getMethod("state"), resultType.getMethod("face"),
                faceType.getMethod("revision"), faceType.getMethod("argbPixels"));
            binding = created;
            return created;
        } catch (ClassNotFoundException absent) {
            incompatible = true;
            if (!absentLogged) { absentLogged = true; LOG.info("[HorizonChat] 未检测到兼容的 HorizonSkin 头像接口，聊天头像功能保持关闭"); }
            return null;
        } catch (Throwable badContract) {
            failIncompatible(badContract.toString()); return null;
        }
    }

    private static void failIncompatible(String reason) {
        incompatible = true;
        if (!failureLogged) { failureLogged = true; LOG.warn("[HorizonChat] HorizonSkin 头像接口不可用（" + reason + "），聊天头像功能关闭"); }
    }

    /** 安装且 API 就绪才为 true；初始化早期返回 false 不是永久停用。 */
    public static boolean isAvailable() {
        Binding b = binding();
        if (b == null) return false;
        try {
            boolean ready = Boolean.TRUE.equals(b.ready.invoke(null));
            if (ready && !readyLogged) { readyLogged = true; LOG.info("[HorizonChat] 已检测到 HorizonSkin 头像服务，聊天头像功能开启"); }
            return ready;
        } catch (Throwable error) { failIncompatible(error.toString()); return false; }
    }

    static SkinAvatarResult peek(UUID uuid, String name) {
        if (!isAvailable()) return SkinAvatarResult.UNAVAILABLE;
        try { return convert(binding().peek.invoke(null, uuid, name)); }
        catch (Throwable error) { failIncompatible(error.toString()); return SkinAvatarResult.UNAVAILABLE; }
    }

    static CompletableFuture<SkinAvatarResult> resolve(UUID uuid, String name) {
        if (!isAvailable()) return CompletableFuture.completedFuture(SkinAvatarResult.UNAVAILABLE);
        try {
            Object raw = binding().resolve.invoke(null, uuid, name);
            if (!(raw instanceof CompletableFuture<?>)) return CompletableFuture.completedFuture(SkinAvatarResult.UNAVAILABLE);
            final CompletableFuture<SkinAvatarResult> mapped = new CompletableFuture<SkinAvatarResult>();
            ((CompletableFuture<?>) raw).whenComplete(new BiConsumer<Object, Throwable>() {
                @Override public void accept(Object value, Throwable error) {
                    mapped.complete(error != null || value == null ? SkinAvatarResult.UNAVAILABLE : convert(value));
                }
            });
            return mapped;
        } catch (Throwable error) { failIncompatible(error.toString()); return CompletableFuture.completedFuture(SkinAvatarResult.UNAVAILABLE); }
    }

    private static SkinAvatarResult convert(Object raw) {
        try {
            Binding b = binding();
            if (raw == null || b == null) return SkinAvatarResult.UNAVAILABLE;
            Object state = b.resultState.invoke(raw);
            if ("MISSING".equals(String.valueOf(state))) return SkinAvatarResult.MISSING;
            if (!"FOUND".equals(String.valueOf(state))) return SkinAvatarResult.UNAVAILABLE;
            Object face = b.resultFace.invoke(raw);
            if (face == null) return SkinAvatarResult.UNAVAILABLE;
            String revision = (String) b.faceRevision.invoke(face);
            int[] pixels = (int[]) b.facePixels.invoke(face);
            return SkinAvatarResult.found(revision, pixels);
        } catch (Throwable error) { return SkinAvatarResult.UNAVAILABLE; }
    }

    /** 仅供单元测试清理探测缓存，不参与生产逻辑。 */
    static synchronized void resetForTests() { binding = null; incompatible = false; absentLogged = false; readyLogged = false; failureLogged = false; }
}
