package dev.dsmnh.horizon.chat.client.avatar;

import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.client.renderer.texture.TextureManager;
import net.minecraft.util.ResourceLocation;

/** 聊天头像 GL 纹理表：只上传 Skin 已投影的 8×8 像素并按 revision 缓存，不读取或裁剪皮肤 PNG。 */
public final class AvatarTextureCache {
    private static final Map<String, ResourceLocation> READY = new ConcurrentHashMap<String, ResourceLocation>();
    private static volatile ResourceLocation defaultLocation;

    private AvatarTextureCache() {}


    /** 主线程接收 FOUND 结果；每个 revision 仅上传一次。 */
    public static void request(SkinAvatarResult result) {
        if (result == null || result.state != SkinAvatarResult.State.FOUND || result.pixels == null || result.pixels.length != 64) return;
        String revision = result.revision;
        if (revision == null || READY.containsKey(revision)) return;
        try {
            BufferedImage face = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 8; y++) for (int x = 0; x < 8; x++) face.setRGB(x, y, result.pixels[y * 8 + x]);
            DynamicTexture texture = new DynamicTexture(face);
            ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
                .getDynamicTextureLocation("horizonchat_avatar_" + revision.replaceAll("[^a-zA-Z0-9_.-]", "_"), texture);
            READY.put(revision, location);
        } catch (Throwable ignored) {}
    }

    public static ResourceLocation get(String revision) { return revision == null ? null : READY.get(revision); }


    /** 返回内置默认头像纹理；只在客户端主线程调用。 */
    public static ResourceLocation defaultTexture() {
        ResourceLocation existing = defaultLocation;
        if (existing != null) return existing;
        try {
            BufferedImage face = new BufferedImage(8, 8, BufferedImage.TYPE_INT_ARGB);
            for (int y = 0; y < 8; y++) {
                for (int x = 0; x < 8; x++) {
                    int color = 0xff8b8b8b;
                    if (y < 2) color = 0xff4b4b4b;
                    else if (y > 4 && x >= 2 && x <= 5) color = 0xffb8a88f;
                    face.setRGB(x, y, color);
                }
            }
            DynamicTexture texture = new DynamicTexture(face);
            ResourceLocation location = Minecraft.getMinecraft().getTextureManager()
                .getDynamicTextureLocation("horizonchat_avatar_default", texture);
            defaultLocation = location;
            return location;
        } catch (Throwable t) {
            return null;
        }
    }

    /** 释放所有动态纹理；只在客户端主线程调用。 */
    public static void releaseAll() {
        TextureManager manager = Minecraft.getMinecraft().getTextureManager();
        for (ResourceLocation location : new ArrayList<ResourceLocation>(READY.values())) {
            try { manager.deleteTexture(location); } catch (Throwable ignored) {}
        }
        READY.clear();
        ResourceLocation fallback = defaultLocation;
        if (fallback != null) {
            try { manager.deleteTexture(fallback); } catch (Throwable ignored) {}
        }
        defaultLocation = null;
    }
}
